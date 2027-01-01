package com.example.model

enum class TrackAccentStyle {
    GREEN,
    ORANGE
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class AppThemeMode(val label: String) {
    PASTEL_LIGHT("Claro Pastel"),
    AURORA_PASTEL("Aurora Pastel"),
    AZUL_PROFUNDO_PASTEL("Azul Profundo Pastel"),
    INVERNO_PASTEL("Inverno Pastel"),
    CRISTAL_PASTEL("Cristal Pastel"),
    OCRE_SOLAR_PASTEL("Ocre Solar Pastel"),
    OCEANO_CRISTAL_PASTEL("Oceano Cristal Pastel"),
    AREIA_ORGANICA_PASTEL("Areia Orgânica Pastel"),
    LAVANDA_SUAVE_PASTEL("Lavanda Suave Pastel"),
    MENTA_FRESCA_PASTEL("Menta Fresca Pastel"),
    ESMERALDA_PASTEL("Esmeralda Pastel")
}

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val formatBadge: String,
    val sizeLabel: String,
    val sourceLabel: String,
    val uriString: String,
    val rawResId: Int? = null,
    val accentStyle: TrackAccentStyle = TrackAccentStyle.GREEN,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long = 0L
)

data class Playlist(
    val id: String,
    val name: String,
    val description: String,
    val trackIds: List<String>,
    val isOrange: Boolean = false
)

data class EqualizerState(
    val enabled: Boolean = true,
    val presetName: String = "Natural",
    val bandLabels: List<String> = listOf("60 Hz", "230 Hz", "910 Hz", "3,6 kHz", "14 kHz"),
    val bandLevelsDb: List<Float> = listOf(0f, 0f, 0f, 0f, 0f),
    val bassBoostStrength: Int = 280
)

enum class EqualizerPreset(
    val displayName: String,
    val bandsDb: List<Float>,
    val bassBoost: Int
) {
    NATURAL("Natural", listOf(0f, 0f, 0f, 0f, 0f), 150),
    BASS_BOOST("Graves", listOf(6.5f, 4.5f, 0.5f, -1f, 0.5f), 720),
    ACOUSTIC("Acústico", listOf(3f, 1.5f, 2f, 3.5f, 4f), 320),
    VOCAL("Voz clara", listOf(-2f, 0.5f, 4.5f, 5f, 2.5f), 100),
    LOUNGE("Lounge", listOf(4f, 2.5f, -1.5f, 2f, 3.5f), 500)
}
