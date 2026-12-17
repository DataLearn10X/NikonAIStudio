package com.shubh.nikonaistudio.domain

/**
 * Non-destructive edit recipe for the v1 working space (sRGB, 8-bit).
 *
 * Ranges:
 * - exposure is in EV, -2.0 .. +2.0
 * - sharpening is 0 .. 100 (amount only; radius stays fixed)
 * - every other slider is -100 .. +100
 *
 * The operation order is fixed by the pipeline and must not depend on the
 * order in which the user moved the sliders:
 * white balance -> exposure -> highlights/shadows -> contrast ->
 * colour (saturation/vibrance) -> detail (texture/clarity/sharpening).
 */
data class EditSettings(
    val exposure: Float = 0f,
    val contrast: Float = 0f,
    val highlights: Float = 0f,
    val shadows: Float = 0f,
    val temperature: Float = 0f,
    val tint: Float = 0f,
    val saturation: Float = 0f,
    val vibrance: Float = 0f,
    val texture: Float = 0f,
    val clarity: Float = 0f,
    val sharpening: Float = 0f,
) {
    val isDefault: Boolean get() = this == DEFAULT

    fun clamped(): EditSettings = copy(
        exposure = exposure.coerceIn(EXPOSURE_MIN, EXPOSURE_MAX),
        contrast = contrast.coerceIn(-100f, 100f),
        highlights = highlights.coerceIn(-100f, 100f),
        shadows = shadows.coerceIn(-100f, 100f),
        temperature = temperature.coerceIn(-100f, 100f),
        tint = tint.coerceIn(-100f, 100f),
        saturation = saturation.coerceIn(-100f, 100f),
        vibrance = vibrance.coerceIn(-100f, 100f),
        texture = texture.coerceIn(-100f, 100f),
        clarity = clarity.coerceIn(-100f, 100f),
        sharpening = sharpening.coerceIn(0f, 100f),
    )

    companion object {
        const val EXPOSURE_MIN = -2f
        const val EXPOSURE_MAX = 2f

        val DEFAULT = EditSettings()
    }
}
