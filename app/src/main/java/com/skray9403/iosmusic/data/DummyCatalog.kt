package com.skray9403.iosmusic.data

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.skray9403.iosmusic.R

enum class AppMode { APPLE_MUSIC, SPOTIFY }
enum class NowPlayingSubView { ARTWORK, LYRICS, QUEUE }
enum class WindowSizeClass { COMPACT, MEDIUM, EXPANDED }

@Immutable
data class LyricLine(
    val timeSec: Int,
    val text: String,
    val translation: String
)

@Immutable
data class DummyTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSec: Int,
    val explicit: Boolean,
    val quality: String,
    val seed: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val miniTint: Color,
    val lyrics: List<LyricLine>
)

@Immutable
data class DummyPlaylist(
    val id: String,
    val title: String,
    val description: String,
    val tintColor: Color,
    val seed: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val trackIds: List<String>
)

object DummyCatalog {
    val tracks: List<DummyTrack> = listOf(
        DummyTrack(
            id = "t1",
            title = "Golden Silence",
            artist = "Vera Sloane",
            album = "Neon Rain",
            durationSec = 212,
            explicit = true,
            quality = "Dolby Atmos",
            seed = 0,
            primaryColor = Color(0xFF281231),
            secondaryColor = Color(0xFF6B1E57),
            accentColor = Color(0xFFFF4D94),
            miniTint = Color(0xFF3D2238),
            lyrics = listOf(
                LyricLine(0, "Streetlights blur across the midnight rain", "Lumières floues sous la pluie de minuit"),
                LyricLine(28, "Reflections humming softly down the lane", "Reflets murmurant doucement dans la rue"),
                LyricLine(56, "Hold the silence till the morning breaks", "Garde le silence jusqu’à l’aube"),
                LyricLine(88, "Every frequency is wide awake", "Chaque fréquence est bien éveillée"),
                LyricLine(122, "Drift away into the amber glow", "Dérive dans la lueur ambrée"),
                LyricLine(158, "Golden silence everywhere we go", "Silence doré partout où nous allons")
            )
        ),
        DummyTrack(
            id = "t2",
            title = "Velvet Horizon",
            artist = "Kairo & The Echoes",
            album = "Dusk Sessions",
            durationSec = 196,
            explicit = false,
            quality = "Lossless",
            seed = 1,
            primaryColor = Color(0xFF331B12),
            secondaryColor = Color(0xFF8C4827),
            accentColor = Color(0xFFFFB067),
            miniTint = Color(0xFF4A2A1C),
            lyrics = listOf(
                LyricLine(0, "Warm static rolling off the desert hills", "Statique chaude sur les collines du désert"),
                LyricLine(32, "Chasing shadows while the skyline stills", "Poursuivre les ombres quand l’horizon s’apaise"),
                LyricLine(66, "Velvet horizon pulling us in close", "Horizon de velours qui nous rapproche"),
                LyricLine(102, "Turn the dial up to the coast", "Monte le volume jusqu’à la côte"),
                LyricLine(140, "Nothing left to hurry anymore", "Plus rien ne presse désormais")
            )
        ),
        DummyTrack(
            id = "t3",
            title = "Subsurface Bloom",
            artist = "Mina Sato",
            album = "Glass Gardens",
            durationSec = 234,
            explicit = false,
            quality = "Hi-Res Lossless",
            seed = 2,
            primaryColor = Color(0xFF0D2830),
            secondaryColor = Color(0xFF1A6A72),
            accentColor = Color(0xFF6CF2E8),
            miniTint = Color(0xFF193B42),
            lyrics = listOf(
                LyricLine(0, "Glass petals floating under cyan tide", "Pétales de verre sous la marée cyan"),
                LyricLine(36, "Quiet pulses where the currents hide", "Impulsions calmes où se cachent les courants"),
                LyricLine(74, "Subsurface bloom in slow-motion light", "Floraison sous-marine en lumière lente"),
                LyricLine(114, "Breathing color through the silver night", "Respirer la couleur dans la nuit d’argent"),
                LyricLine(160, "Let the rhythm carry every wave", "Laisse le rythme porter chaque vague")
            )
        ),
        DummyTrack(
            id = "t4",
            title = "Orbital Drift",
            artist = "Nolan Vance",
            album = "Low Earth",
            durationSec = 204,
            explicit = true,
            quality = "Dolby Atmos",
            seed = 3,
            primaryColor = Color(0xFF151836),
            secondaryColor = Color(0xFF3E3B8C),
            accentColor = Color(0xFF9F8CFF),
            miniTint = Color(0xFF23284B),
            lyrics = listOf(
                LyricLine(0, "Zero gravity above the city grid", "Apesanteur au-dessus de la ville"),
                LyricLine(34, "Signals bouncing off the satellite lid", "Signaux rebondissant sur le satellite"),
                LyricLine(70, "Orbital drift in stereo delay", "Dérive orbitale en écho stéréo"),
                LyricLine(112, "Watch the violet skyline fade away", "Regarde l’horizon violet s’effacer"),
                LyricLine(156, "Floating weightless till the break of day", "Flotter sans poids jusqu’au lever du jour")
            )
        )
    )

    val playlists: List<DummyPlaylist> = listOf(
        DummyPlaylist("pl1", "On Repeat", "Songs you love right now · Made for you", Color(0xFF5A2661), 0, tracks[0].primaryColor, tracks[0].secondaryColor, tracks[0].accentColor, listOf("t1", "t2", "t3", "t4", "t1", "t3")),
        DummyPlaylist("pl2", "Late Night Drives", "Nocturnal synthwave & grooves", Color(0xFF1B3F47), 2, tracks[2].primaryColor, tracks[2].secondaryColor, tracks[2].accentColor, listOf("t3", "t4", "t1", "t2", "t4", "t2")),
        DummyPlaylist("pl3", "Amber Acoustics", "Warm sunset sessions in Lossless", Color(0xFF59331D), 1, tracks[1].primaryColor, tracks[1].secondaryColor, tracks[1].accentColor, listOf("t2", "t1", "t4", "t3", "t2", "t1")),
        DummyPlaylist("pl4", "Deep Focus Orbit", "Minimal electronic textures", Color(0xFF252B54), 3, tracks[3].primaryColor, tracks[3].secondaryColor, tracks[3].accentColor, listOf("t4", "t3", "t2", "t1", "t3", "t4")),
        DummyPlaylist("pl5", "Acid Pulse", "High-energy hyperpop club anthems", Color(0xFF8ACE00), 4, Color(0xFF8ACE00), Color(0xFFA2E815), Color(0xFF141A00), listOf("t1", "t4", "t2", "t3", "t1", "t2"))
    )

    fun trackById(id: String): DummyTrack = tracks.firstOrNull { it.id == id } ?: tracks.first()
}

class MusicPlayerState {
    var appMode by mutableStateOf(AppMode.APPLE_MUSIC)
    var activeTab by mutableStateOf("home")
    var selectedChip by mutableStateOf("All")
    var activePlaylistId by mutableStateOf<String?>(null)
    var trackIndex by mutableIntStateOf(0)
    var isPlaying by mutableStateOf(true)
    var progressSec by mutableFloatStateOf(64f)
    var volume by mutableFloatStateOf(0.72f)
    var shuffle by mutableStateOf(false)
    var repeat by mutableStateOf(false)
    var autoPlay by mutableStateOf(true)
    var autoMix by mutableStateOf(true)
    var singActive by mutableStateOf(false)
    var showTranslation by mutableStateOf(true)
    var appleFullArt by mutableStateOf(true)
    var appleAccentBlue by mutableStateOf(false)
    var nowPlayingExpanded by mutableStateOf(false)
    var npSubView by mutableStateOf(NowPlayingSubView.ARTWORK)
    var searchQuery by mutableStateOf("")
    var sheetTrackId by mutableStateOf<String?>(null)
    var menuAnchorYPx by mutableFloatStateOf(420f)
    var isDarkMode by mutableStateOf(true)
    var showAirPlayPopover by mutableStateOf(false)
    var selectedOutput by mutableStateOf("iPhone Speaker")
    var spotifyCanvasMode by mutableStateOf(false)
    var showProfileMenu by mutableStateOf(false)

    val likedIds = mutableStateListOf("t1", "t3")
    val queueIds = mutableStateListOf("t2", "t3", "t4")

    val currentTrack: DummyTrack get() = DummyCatalog.tracks[trackIndex]
    val appleAccent: Color get() = if (appleAccentBlue) Color(0xFF0A84FF) else Color(0xFFFA243C)

    fun nextTrack(dir: Int = 1) {
        val size = DummyCatalog.tracks.size
        trackIndex = ((trackIndex + dir) % size + size) % size
        progressSec = 18f
        isPlaying = true
    }

    fun selectTrack(id: String) {
        val idx = DummyCatalog.tracks.indexOfFirst { it.id == id }
        if (idx >= 0) {
            trackIndex = idx
            progressSec = 24f
            isPlaying = true
        }
    }

    fun toggleLike(id: String) {
        if (likedIds.contains(id)) likedIds.remove(id) else likedIds.add(id)
    }

    fun isLiked(id: String): Boolean = likedIds.contains(id)

    fun queueNext(id: String) {
        queueIds.add(0, id)
    }

    fun queueLater(id: String) {
        queueIds.add(id)
    }
}

fun formatTime(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}


@DrawableRes
fun coverResForSeed(seed: Int): Int = when (seed % 5) {
    0 -> R.drawable.cover_neon_rain
    1 -> R.drawable.cover_velvet_horizon
    2 -> R.drawable.cover_subsurface_bloom
    3 -> R.drawable.cover_orbital_drift
    else -> R.drawable.cover_acid_pulse
}
