package com.shubh.nikonaistudio.data

import com.shubh.nikonaistudio.domain.EditHistory
import com.shubh.nikonaistudio.domain.EditSettings

/**
 * JSON operation-stack codec. Every history state is stored as an "edit"
 * operation containing the complete recipe; replaying the stack reproduces the
 * current edit without storing any bitmap snapshots.
 */
object HistoryCodec {
    fun encode(history: EditHistory): String {
        val operations = history.states.map { settings ->
            linkedMapOf(
                "op" to "edit",
                "settings" to encodeSettings(settings),
            )
        }
        val root = linkedMapOf(
            "version" to EditHistory.FORMAT_VERSION,
            "cursor" to history.cursor,
            "operations" to operations,
        )
        return MiniJson.write(root)
    }

    fun decode(raw: String?): EditHistory {
        if (raw.isNullOrBlank()) return EditHistory.default()
        return runCatching {
            val root = MiniJson.parse(raw) as? Map<*, *> ?: return EditHistory.default()
            val operations = root["operations"] as? List<*> ?: return EditHistory.default()
            val states = ArrayList<EditSettings>(operations.size)
            for (entry in operations) {
                val operation = entry as? Map<*, *> ?: continue
                if (operation["op"] != "edit") continue
                val settings = operation["settings"] as? Map<*, *> ?: continue
                states += decodeSettings(settings)
            }
            val cursor = (root["cursor"] as? Number)?.toInt() ?: states.lastIndex
            EditHistory.fromParts(states, cursor)
        }.getOrElse { EditHistory.default() }
    }

    private fun encodeSettings(settings: EditSettings): Map<String, Double> = linkedMapOf(
        "exposure" to settings.exposure.toDouble(),
        "contrast" to settings.contrast.toDouble(),
        "highlights" to settings.highlights.toDouble(),
        "shadows" to settings.shadows.toDouble(),
        "temperature" to settings.temperature.toDouble(),
        "tint" to settings.tint.toDouble(),
        "saturation" to settings.saturation.toDouble(),
        "vibrance" to settings.vibrance.toDouble(),
        "texture" to settings.texture.toDouble(),
        "clarity" to settings.clarity.toDouble(),
        "sharpening" to settings.sharpening.toDouble(),
    )

    private fun decodeSettings(json: Map<*, *>): EditSettings = EditSettings(
        exposure = json.floatOrZero("exposure"),
        contrast = json.floatOrZero("contrast"),
        highlights = json.floatOrZero("highlights"),
        shadows = json.floatOrZero("shadows"),
        temperature = json.floatOrZero("temperature"),
        tint = json.floatOrZero("tint"),
        saturation = json.floatOrZero("saturation"),
        vibrance = json.floatOrZero("vibrance"),
        texture = json.floatOrZero("texture"),
        clarity = json.floatOrZero("clarity"),
        sharpening = json.floatOrZero("sharpening"),
    ).clamped()

    private fun Map<*, *>.floatOrZero(key: String): Float {
        val value = (this[key] as? Number)?.toDouble() ?: 0.0
        return if (value.isFinite()) value.toFloat() else 0f
    }
}
