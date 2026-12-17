package com.shubh.nikonaistudio.imaging

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.ColorSpace
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import com.shubh.nikonaistudio.domain.EditSettings

/**
 * AGSL real-time preview shader. It mirrors the CPU [ColorPipeline] operation
 * order and works in linear light, so the preview is a faithful guide for the
 * full-resolution export.
 *
 * The shader is drawn into a canvas that exactly matches the preview bitmap
 * aspect ratio. Canvas coordinates are normalised, then converted to preview
 * bitmap pixel coordinates for sampling.
 */
class PreviewShader(bitmap: Bitmap) {
    private val imageShader: BitmapShader = BitmapShader(
        bitmap,
        Shader.TileMode.CLAMP,
        Shader.TileMode.CLAMP,
    )

    val shader: RuntimeShader = RuntimeShader(AGSL).apply {
        // API 37+ can force sRGB shader maths even on a wide-gamut destination.
        // API 34-36 evaluates in the destination colour space; MainActivity
        // keeps the window in default (sRGB) colour mode, so the maths still
        // runs in sRGB there.
        if (Build.VERSION.SDK_INT >= 37) {
            setWorkingColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
        }
        setInputShader(INPUT_NAME, imageShader)
        setFloatUniform("imageSize", bitmap.width.toFloat(), bitmap.height.toFloat())
    }

    fun prepare(
        settings: EditSettings,
        canvasWidth: Float,
        canvasHeight: Float,
        previewLongEdge: Int,
        fullLongEdge: Int,
    ) {
        shader.setFloatUniform("canvasSize", canvasWidth, canvasHeight)
        shader.setFloatUniform("exposure", settings.exposure)
        shader.setFloatUniform("contrast", settings.contrast / 100f)
        shader.setFloatUniform("highlights", settings.highlights / 100f)
        shader.setFloatUniform("shadows", settings.shadows / 100f)
        shader.setFloatUniform("temperature", settings.temperature / 100f)
        shader.setFloatUniform("tint", settings.tint / 100f)
        shader.setFloatUniform("saturation", settings.saturation / 100f)
        shader.setFloatUniform("vibrance", settings.vibrance / 100f)
        shader.setFloatUniform("textureAmount", settings.texture / 100f)
        shader.setFloatUniform("clarityAmount", settings.clarity / 100f)
        shader.setFloatUniform("sharpeningAmount", settings.sharpening / 100f)
        shader.setFloatUniform(
            "textureRadius",
            ColorPipeline.previewRadius(
                ColorPipeline.textureRadiusFor(fullLongEdge),
                previewLongEdge,
                fullLongEdge,
            ),
        )
        shader.setFloatUniform(
            "clarityRadius",
            ColorPipeline.previewRadius(
                ColorPipeline.clarityRadiusFor(fullLongEdge),
                previewLongEdge,
                fullLongEdge,
            ),
        )
        shader.setFloatUniform(
            "sharpRadius",
            ColorPipeline.previewRadius(
                ColorPipeline.sharpRadiusFor(fullLongEdge),
                previewLongEdge,
                fullLongEdge,
            ),
        )
    }

    companion object {
        private const val INPUT_NAME = "src"

        /**
         * Kept in sync with [ColorPipeline]. AGSL has no loops with dynamic
         * bounds here, so the eight ring samples are unrolled.
         */
        private val AGSL = """
            uniform shader src;
            uniform float2 imageSize;
            uniform float2 canvasSize;
            uniform float exposure;
            uniform float contrast;
            uniform float highlights;
            uniform float shadows;
            uniform float temperature;
            uniform float tint;
            uniform float saturation;
            uniform float vibrance;
            uniform float textureAmount;
            uniform float clarityAmount;
            uniform float sharpeningAmount;
            uniform float textureRadius;
            uniform float clarityRadius;
            uniform float sharpRadius;

            float3 srgbToLinear(float3 c) {
                float3 safe = clamp(c, 0.0, 1.0);
                float3 low = safe / 12.92;
                float3 high = pow((safe + 0.055) / 1.055, float3(2.4));
                return mix(low, high, step(float3(0.04045), safe));
            }

            float3 linearToSrgb(float3 c) {
                float3 safe = clamp(c, 0.0, 1.0);
                float3 low = safe * 12.92;
                float3 high = 1.055 * pow(safe, float3(1.0 / 2.4)) - 0.055;
                return mix(low, high, step(float3(0.0031308), safe));
            }

            float lumaOf(float3 c) {
                return dot(c, float3(0.2126, 0.7152, 0.0722));
            }

            float lumaAt(float2 p) {
                float2 safe = clamp(
                    p,
                    float2(0.5, 0.5),
                    imageSize - float2(0.5, 0.5)
                );
                half4 texel = src.eval(safe);
                return lumaOf(srgbToLinear(float3(texel.rgb)));
            }

            float smoothStepSafe(float edge0, float edge1, float value) {
                float t = clamp((value - edge0) / (edge1 - edge0), 0.0, 1.0);
                return t * t * (3.0 - 2.0 * t);
            }

            half4 main(float2 coord) {
                float2 uv = coord / canvasSize;
                float2 p = clamp(
                    uv * imageSize,
                    float2(0.5, 0.5),
                    imageSize - float2(0.5, 0.5)
                );
                half4 texel = src.eval(p);
                float alpha = float(texel.a);
                float3 c = srgbToLinear(float3(texel.rgb));
                float originalLuma = lumaOf(c);

                // 1. White balance.
                c.r *= 1.0 + 0.18 * temperature + 0.05 * tint;
                c.g *= 1.0 - 0.06 * tint;
                c.b *= 1.0 - 0.18 * temperature + 0.03 * tint;

                // 2. Exposure in EV.
                c *= pow(2.0, exposure);

                // 3. Highlights / shadows.
                float toneLuma = lumaOf(c);
                float highlightMask = smoothStepSafe(0.40, 1.0, toneLuma);
                float shadowMask = 1.0 - smoothStepSafe(0.0, 0.60, toneLuma);
                float toneGain =
                    (1.0 + highlights * 0.35 * highlightMask) *
                    (1.0 + shadows * 0.50 * shadowMask);
                c *= toneGain;

                // 4. Contrast around linear mid-grey.
                c = (c - 0.18) * (1.0 + contrast * 0.6) + 0.18;

                // 5. Saturation + vibrance.
                float colourLuma = lumaOf(c);
                float maxChannel = max(c.r, max(c.g, c.b));
                float minChannel = min(c.r, min(c.g, c.b));
                float currentSaturation = 0.0;
                if (maxChannel > 0.0001) {
                    currentSaturation = clamp((maxChannel - minChannel) / maxChannel, 0.0, 1.0);
                }
                float saturationFactor = 1.0 + saturation * 0.5;
                if (saturation < 0.0) {
                    saturationFactor = 1.0 + saturation;
                }
                float colourFactor =
                    saturationFactor *
                    (1.0 + vibrance * 0.6 * (1.0 - currentSaturation));
                c = colourLuma + (c - colourLuma) * colourFactor;

                // 6. Detail, measured on the original linear image.
                if (textureAmount != 0.0 || clarityAmount != 0.0 || sharpeningAmount != 0.0) {
                    float midtoneMask =
                        smoothStepSafe(0.01, 0.22, originalLuma) *
                        (1.0 - smoothStepSafe(0.65, 0.98, originalLuma));
                    float detail = 0.0;

                    if (textureAmount != 0.0) {
                        float average = 0.0;
                        average += lumaAt(p + float2(textureRadius, 0.0));
                        average += lumaAt(p + float2(0.70710678, 0.70710678) * textureRadius);
                        average += lumaAt(p + float2(0.0, textureRadius));
                        average += lumaAt(p + float2(-0.70710678, 0.70710678) * textureRadius);
                        average += lumaAt(p + float2(-textureRadius, 0.0));
                        average += lumaAt(p + float2(-0.70710678, -0.70710678) * textureRadius);
                        average += lumaAt(p + float2(0.0, -textureRadius));
                        average += lumaAt(p + float2(0.70710678, -0.70710678) * textureRadius);
                        detail += textureAmount * 0.80 * (originalLuma - average / 8.0);
                    }

                    if (clarityAmount != 0.0) {
                        float average = 0.0;
                        average += lumaAt(p + float2(clarityRadius, 0.0));
                        average += lumaAt(p + float2(0.70710678, 0.70710678) * clarityRadius);
                        average += lumaAt(p + float2(0.0, clarityRadius));
                        average += lumaAt(p + float2(-0.70710678, 0.70710678) * clarityRadius);
                        average += lumaAt(p + float2(-clarityRadius, 0.0));
                        average += lumaAt(p + float2(-0.70710678, -0.70710678) * clarityRadius);
                        average += lumaAt(p + float2(0.0, -clarityRadius));
                        average += lumaAt(p + float2(0.70710678, -0.70710678) * clarityRadius);
                        detail += clarityAmount * 1.10 * (originalLuma - average / 8.0) * midtoneMask;
                    }

                    if (sharpeningAmount != 0.0) {
                        float average = 0.0;
                        average += lumaAt(p + float2(sharpRadius, 0.0));
                        average += lumaAt(p + float2(-sharpRadius, 0.0));
                        average += lumaAt(p + float2(0.0, sharpRadius));
                        average += lumaAt(p + float2(0.0, -sharpRadius));
                        detail += sharpeningAmount * 0.90 * (originalLuma - average / 4.0);
                    }

                    c += detail;
                }

                float3 outSrgb = linearToSrgb(c);
                half a = half(alpha);
                return half4(half3(outSrgb) * a, a);
            }
        """.trimIndent()
    }
}
