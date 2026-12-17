package com.shubh.nikonaistudio.domain

import java.util.Locale
import kotlin.math.roundToInt

/**
 * The eleven manual controls required by the Phase 1 editor.
 *
 * The master prompt says "10 sliders" in the Phase 1 DoD, but its v1 scope
 * list names eleven parameters (exposure, contrast, highlights, shadows,
 * temperature, tint, saturation, vibrance, texture, clarity, sharpening).
 * All eleven are implemented.
 */
enum class EditGroup(val label: String) {
    LIGHT("Light"),
    COLOUR("Colour"),
    DETAIL("Detail"),
}

enum class EditParameter(
    val key: String,
    val label: String,
    val group: EditGroup,
    val min: Float,
    val max: Float,
    val step: Float,
    val unit: String,
) {
    EXPOSURE("exposure", "Exposure", EditGroup.LIGHT, EditSettings.EXPOSURE_MIN, EditSettings.EXPOSURE_MAX, 0.1f, "EV"),
    CONTRAST("contrast", "Contrast", EditGroup.LIGHT, -100f, 100f, 1f, ""),
    HIGHLIGHTS("highlights", "Highlights", EditGroup.LIGHT, -100f, 100f, 1f, ""),
    SHADOWS("shadows", "Shadows", EditGroup.LIGHT, -100f, 100f, 1f, ""),
    TEMPERATURE("temperature", "Temperature", EditGroup.COLOUR, -100f, 100f, 1f, ""),
    TINT("tint", "Tint", EditGroup.COLOUR, -100f, 100f, 1f, ""),
    SATURATION("saturation", "Saturation", EditGroup.COLOUR, -100f, 100f, 1f, ""),
    VIBRANCE("vibrance", "Vibrance", EditGroup.COLOUR, -100f, 100f, 1f, ""),
    TEXTURE("texture", "Texture", EditGroup.DETAIL, -100f, 100f, 1f, ""),
    CLARITY("clarity", "Clarity", EditGroup.DETAIL, -100f, 100f, 1f, ""),
    SHARPENING("sharpening", "Sharpening", EditGroup.DETAIL, 0f, 100f, 1f, ""),
    ;

    fun valueOf(settings: EditSettings): Float = when (this) {
        EXPOSURE -> settings.exposure
        CONTRAST -> settings.contrast
        HIGHLIGHTS -> settings.highlights
        SHADOWS -> settings.shadows
        TEMPERATURE -> settings.temperature
        TINT -> settings.tint
        SATURATION -> settings.saturation
        VIBRANCE -> settings.vibrance
        TEXTURE -> settings.texture
        CLARITY -> settings.clarity
        SHARPENING -> settings.sharpening
    }

    fun quantize(raw: Float): Float {
        val clamped = raw.coerceIn(min, max)
        val steps = ((clamped - min) / step).roundToInt()
        val snapped = (min + steps * step).coerceIn(min, max)
        return (snapped * 1000f).roundToInt() / 1000f
    }

    /** All eleven parameters share the same neutral value (zero). */
    fun reset(settings: EditSettings): EditSettings = withValue(settings, 0f)

    fun isNeutral(settings: EditSettings): Boolean = valueOf(settings) == 0f

    fun withValue(settings: EditSettings, raw: Float): EditSettings {
        val v = quantize(raw)
        return when (this) {
            EXPOSURE -> settings.copy(exposure = v)
            CONTRAST -> settings.copy(contrast = v)
            HIGHLIGHTS -> settings.copy(highlights = v)
            SHADOWS -> settings.copy(shadows = v)
            TEMPERATURE -> settings.copy(temperature = v)
            TINT -> settings.copy(tint = v)
            SATURATION -> settings.copy(saturation = v)
            VIBRANCE -> settings.copy(vibrance = v)
            TEXTURE -> settings.copy(texture = v)
            CLARITY -> settings.copy(clarity = v)
            SHARPENING -> settings.copy(sharpening = v)
        }
    }

    fun format(value: Float): String = when (this) {
        EXPOSURE -> String.format(Locale.US, "%+.1f EV", value)
        SHARPENING -> String.format(Locale.US, "%d", value.roundToInt())
        else -> String.format(Locale.US, "%+d", value.roundToInt())
    }

    companion object {
        /** Display order in the editor. */
        val ordered: List<EditParameter> = entries.toList()
    }
}
