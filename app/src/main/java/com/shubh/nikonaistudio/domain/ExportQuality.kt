package com.shubh.nikonaistudio.domain

/** JPEG export qualities allowed by the master prompt. Default is 95. */
enum class ExportQuality(val value: Int, val label: String) {
    Q90(90, "90"),
    Q95(95, "95"),
    Q100(100, "100"),
    ;

    companion object {
        val DEFAULT: ExportQuality = Q95

        fun fromValue(value: Int): ExportQuality =
            entries.firstOrNull { it.value == value } ?: DEFAULT
    }
}
