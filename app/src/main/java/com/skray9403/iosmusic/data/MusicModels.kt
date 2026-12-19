package com.skray9403.iosmusic.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.skray9403.iosmusic.R

@DrawableRes
fun coverResForSeed(seed: Int): Int {
    val covers = intArrayOf(
        R.drawable.cover_velvet_horizon,
        R.drawable.cover_neon_rain,
        R.drawable.cover_subsurface_bloom,
        R.drawable.cover_acid_pulse,
        R.drawable.cover_orbital_drift
    )
    val idx = ((seed % covers.size) + covers.size) % covers.size
    return covers[idx]
}

data class LyricLine(
    val startSec: Float,
    val endSec: Float,
    val words: List<String>
)

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val year: Int,
    val genre: String,
    val durationSec: Int,
    val explicit: Boolean,
    val quality: String,
    val dolbyAtmos: Boolean,
    val seed: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val lyrics: List<LyricLine>
)

data class AlbumItem(
    val id: String,
    val title: String,
    val artist: String,
    val year: Int,
    val genre: String,
    val subtitle: String,
    val editorialNote: String,
    val seed: Int,
    val tintColor: Color,
    val darkWash: Color,
    val trackIds: List<String>,
    val isArtistPin: Boolean = false
)

data class ArtistItem(
    val id: String,
    val name: String,
    val latestReleaseTitle: String,
    val latestReleaseDate: String,
    val latestReleaseSongs: String,
    val hasUpcomingConcerts: Boolean,
    val seed: Int,
    val heroTint: Color,
    val darkWash: Color,
    val topTrackIds: List<String>
)

data class RadioShow(
    val id: String,
    val station: String,
    val schedule: String,
    val title: String,
    val subtitle: String,
    val seed: Int,
    val cardColor: Color
)

enum class NowPlayingSubView { ARTWORK, LYRICS, QUEUE }

object AppleMusicCatalog {
    val appleRed = Color(0xFFFA243C)

    private val defaultLyrics = listOf(
        LyricLine(0f, 3.8f, listOf("Midnight", "glass", "on", "the", "boulevard")),
        LyricLine(3.8f, 7.6f, listOf("Neon", "dripping", "down", "the", "windshield")),
        LyricLine(7.6f, 11.4f, listOf("Every", "signal", "in", "the", "static", "glows")),
        LyricLine(11.4f, 15.2f, listOf("Pulling", "closer", "through", "the", "afterglow")),
        LyricLine(15.2f, 19.4f, listOf("Hold", "the", "frequency", "until", "the", "morning")),
        LyricLine(19.4f, 23.6f, listOf("Velvet", "horizon", "fading", "into", "gold")),
        LyricLine(23.6f, 28.0f, listOf("We", "were", "made", "for", "the", "quiet", "rush")),
        LyricLine(28.0f, 32.5f, listOf("Lost", "inside", "the", "refraction", "of", "the", "night"))
    )

    val tracks: List<Track> = listOf(
        Track(
            id = "t1",
            title = "The Mirror",
            artist = "Polo & Pan",
            album = "Music, Fashion, Film",
            year = 2026,
            genre = "Pop",
            durationSec = 234,
            explicit = false,
            quality = "Lossless",
            dolbyAtmos = true,
            seed = 0,
            primaryColor = Color(0xFF3A2438),
            secondaryColor = Color(0xFF8C3B5E),
            accentColor = Color(0xFFFA243C),
            lyrics = defaultLyrics
        ),
        Track(
            id = "t2",
            title = "Rock Music",
            artist = "Charli xcx",
            album = "Music, Fashion, Film",
            year = 2026,
            genre = "Pop",
            durationSec = 198,
            explicit = true,
            quality = "Hi-Res Lossless",
            dolbyAtmos = true,
            seed = 1,
            primaryColor = Color(0xFF1A2538),
            secondaryColor = Color(0xFF3B668C),
            accentColor = Color(0xFF5AC8FA),
            lyrics = defaultLyrics
        ),
        Track(
            id = "t3",
            title = "Wicked Games",
            artist = "The Weeknd",
            album = "Hurry Up Tomorrow",
            year = 2026,
            genre = "R&B/Soul",
            durationSec = 325,
            explicit = true,
            quality = "Lossless",
            dolbyAtmos = true,
            seed = 2,
            primaryColor = Color(0xFF2B2428),
            secondaryColor = Color(0xFF6B4C58),
            accentColor = Color(0xFFFF375F),
            lyrics = defaultLyrics
        ),
        Track(
            id = "t4",
            title = "Espresso",
            artist = "Sabrina Carpenter",
            album = "Short n' Sweet",
            year = 2025,
            genre = "Pop",
            durationSec = 175,
            explicit = true,
            quality = "Lossless",
            dolbyAtmos = true,
            seed = 3,
            primaryColor = Color(0xFF3D1D1E),
            secondaryColor = Color(0xFF8F3E40),
            accentColor = Color(0xFFFF9F0A),
            lyrics = defaultLyrics
        ),
        Track(
            id = "t5",
            title = "Summertime Sadness",
            artist = "Lana Del Rey",
            album = "Born To Die",
            year = 2012,
            genre = "Alternative",
            durationSec = 265,
            explicit = false,
            quality = "Lossless",
            dolbyAtmos = false,
            seed = 4,
            primaryColor = Color(0xFF1C222B),
            secondaryColor = Color(0xFF435060),
            accentColor = Color(0xFF64D2FF),
            lyrics = defaultLyrics
        ),
        Track(
            id = "t6",
            title = "Nights",
            artist = "Frank Ocean",
            album = "Blonde",
            year = 2016,
            genre = "R&B/Soul",
            durationSec = 307,
            explicit = true,
            quality = "Hi-Res Lossless",
            dolbyAtmos = true,
            seed = 1,
            primaryColor = Color(0xFF192634),
            secondaryColor = Color(0xFF2E4D6B),
            accentColor = Color(0xFF32D74B),
            lyrics = defaultLyrics
        ),
        Track(
            id = "t7",
            title = "Video Games",
            artist = "Lana Del Rey",
            album = "Born To Die",
            year = 2012,
            genre = "Alternative",
            durationSec = 282,
            explicit = false,
            quality = "Lossless",
            dolbyAtmos = false,
            seed = 0,
            primaryColor = Color(0xFF2C2333),
            secondaryColor = Color(0xFF5D466E),
            accentColor = Color(0xFFBF5AF2),
            lyrics = defaultLyrics
        ),
        Track(
            id = "t8",
            title = "Happiness",
            artist = "The 1975",
            album = "Being Funny in a Foreign Language",
            year = 2022,
            genre = "Alternative",
            durationSec = 303,
            explicit = false,
            quality = "Lossless",
            dolbyAtmos = true,
            seed = 2,
            primaryColor = Color(0xFF232528),
            secondaryColor = Color(0xFF52565E),
            accentColor = Color(0xFFFA243C),
            lyrics = defaultLyrics
        )
    )

    val albums: List<AlbumItem> = listOf(
        AlbumItem(
            id = "a1",
            title = "Music, Fashion, Film",
            artist = "Charli xcx",
            year = 2026,
            genre = "Pop",
            subtitle = "Pop · 2026 · Dolby Atmos · Lossless",
            editorialNote = "\"We're so inspired/Basically all the time,\" Charli xcx declares on \"Rock Music,\" the opening track of her shimmering 2026 club-pop opus.",
            seed = 0,
            tintColor = Color(0xFFD8D6D2),
            darkWash = Color(0xFF1F1F24),
            trackIds = listOf("t1", "t2", "t4", "t6", "t8")
        ),
        AlbumItem(
            id = "a2",
            title = "Why Not More?",
            artist = "Coco Jones",
            year = 2026,
            genre = "R&B/Soul",
            subtitle = "R&B/Soul · 2026 · Dolby Atmos",
            editorialNote = "Lush late-night harmonies and crisp analog drums frame a confident, cinematic R&B statement.",
            seed = 1,
            tintColor = Color(0xFF2D4F85),
            darkWash = Color(0xFF121C2E),
            trackIds = listOf("t3", "t6", "t1", "t5")
        ),
        AlbumItem(
            id = "a3",
            title = "R&B Now",
            artist = "Apple Music R&B",
            year = 2026,
            genre = "R&B/Soul",
            subtitle = "Updated Weekly · Spatial Audio",
            editorialNote = "The songs shaping contemporary R&B right now—velvet vocals, nocturnal synths, and lossless depth.",
            seed = 2,
            tintColor = Color(0xFFB8324F),
            darkWash = Color(0xFF2B111A),
            trackIds = listOf("t3", "t4", "t6", "t2")
        ),
        AlbumItem(
            id = "a4",
            title = "MIKE",
            artist = "MIKE",
            year = 2026,
            genre = "Hip-Hop",
            subtitle = "Pinned Artist",
            editorialNote = "Warm lo-fi soul loops and introspective verses from New York's underground vanguard.",
            seed = 4,
            tintColor = Color(0xFF2B2B30),
            darkWash = Color(0xFF111114),
            trackIds = listOf("t6", "t3", "t8"),
            isArtistPin = true
        ),
        AlbumItem(
            id = "a5",
            title = "Like A Ribbon",
            artist = "John Glacier",
            year = 2025,
            genre = "Electronic",
            subtitle = "Electronic · 2025 · Lossless",
            editorialNote = "Hypnotic UK post-club textures woven with dry wit and minimal percussion.",
            seed = 3,
            tintColor = Color(0xFFD6A827),
            darkWash = Color(0xFF2B230A),
            trackIds = listOf("t2", "t5", "t7", "t1")
        ),
        AlbumItem(
            id = "a6",
            title = "Earcandy",
            artist = "PinkPantheress",
            year = 2026,
            genre = "Pop",
            subtitle = "Pop · 2026 · Dolby Atmos",
            editorialNote = "Breezy 2-step rhythms and crystalline hooks built for golden-hour headphones.",
            seed = 0,
            tintColor = Color(0xFFD98BA8),
            darkWash = Color(0xFF2B1722),
            trackIds = listOf("t4", "t1", "t2", "t7")
        ),
        AlbumItem(
            id = "a7",
            title = "Jupiter",
            artist = "Nao",
            year = 2025,
            genre = "R&B/Soul",
            subtitle = "R&B/Soul · 2025 · Dolby Atmos · Lossless",
            editorialNote = "Radiant alt-R&B grooves and soaring falsetto arrangements glowing with warmth.",
            seed = 2,
            tintColor = Color(0xFFD93B3B),
            darkWash = Color(0xFF2B1114),
            trackIds = listOf("t3", "t6", "t4", "t8")
        )
    )

    // 1:1 Pinned 3x2 Library order matching 1000142481.jpg:
    // Row 1: Why Not More? | R&B Now | MIKE (circular)
    // Row 2: Like A Ribbon | Earcandy | Jupiter
    val pinnedLibraryItems: List<AlbumItem>
        get() = listOf("a2", "a3", "a4", "a5", "a6", "a7").mapNotNull { id ->
            albums.firstOrNull { it.id == id }
        }

    val artists: List<ArtistItem> = listOf(
        ArtistItem(
            id = "ar1",
            name = "The Weeknd",
            latestReleaseTitle = "Hurry Up Tomorrow (Video Album)",
            latestReleaseDate = "FEB 11, 2026",
            latestReleaseSongs = "22 songs",
            hasUpcomingConcerts = true,
            seed = 2,
            heroTint = Color(0xFF4A4046),
            darkWash = Color(0xFF1E1A1E),
            topTrackIds = listOf("t3", "t6", "t1", "t8")
        ),
        ArtistItem(
            id = "ar2",
            name = "Sabrina Carpenter",
            latestReleaseTitle = "Bring Your Love - Single",
            latestReleaseDate = "APR 20, 2026",
            latestReleaseSongs = "1 song",
            hasUpcomingConcerts = false,
            seed = 3,
            heroTint = Color(0xFF5E2B2E),
            darkWash = Color(0xFF261214),
            topTrackIds = listOf("t4", "t1", "t2", "t7")
        ),
        ArtistItem(
            id = "ar3",
            name = "Lana Del Rey",
            latestReleaseTitle = "First Light - Single",
            latestReleaseDate = "APR 18, 2026",
            latestReleaseSongs = "1 song",
            hasUpcomingConcerts = false,
            seed = 4,
            heroTint = Color(0xFF23252A),
            darkWash = Color(0xFF0E0F12),
            topTrackIds = listOf("t5", "t7", "t8", "t3")
        )
    )

    val radioShows: List<RadioShow> = listOf(
        RadioShow(
            id = "r1",
            station = "Music 1",
            schedule = "LIVE · 15:00–17:00",
            title = "The Dotty Show",
            subtitle = "Bellah joins Dotty's UK R&B celebration to talk 'Adultsville.'",
            seed = 3,
            cardColor = Color(0xFFE6B422)
        ),
        RadioShow(
            id = "r2",
            station = "Music Hits",
            schedule = "LIVE · 17:00–19:00",
            title = "Midnight Refraction",
            subtitle = "Songs you know and love in Spatial Audio.",
            seed = 1,
            cardColor = Color(0xFF28558A)
        )
    )

    fun trackById(id: String): Track = tracks.firstOrNull { it.id == id } ?: tracks.first()
}

enum class ContextMenuKind {
    LIBRARY,
    ALBUM,
    TRACK,
    ARTIST,
    NOW_PLAYING
}

data class ContextMenuRequest(
    val kind: ContextMenuKind,
    val anchorX: Float? = null,
    val anchorY: Float? = null,
    val track: Track? = null,
    val album: AlbumItem? = null,
    val artist: ArtistItem? = null
)

class AppleMusicState {
    var darkTheme by mutableStateOf(false) // Defaults to crisp iOS 26 Light Mode (toggleable in Profile)
    var activeTab by mutableStateOf("library") // home, new, radio, library, search
    var activeAlbumId by mutableStateOf<String?>(null)
    var activeArtistId by mutableStateOf<String?>(null)
    var bottomChromeCollapsed by mutableStateOf(false)

    var currentTrackId by mutableStateOf("t1")
    var isPlaying by mutableStateOf(true)
    var progressSec by mutableFloatStateOf(4.2f)
    var volume by mutableFloatStateOf(0.72f)
    var vocalLevel by mutableFloatStateOf(0.75f)
    var showSingSlider by mutableStateOf(false)

    var nowPlayingExpanded by mutableStateOf(false)
    var npSubView by mutableStateOf(NowPlayingSubView.ARTWORK)
    var showAirPlayPopover by mutableStateOf(false)
    var showProfileSheet by mutableStateOf(false)

    var contextMenuRequest by mutableStateOf<ContextMenuRequest?>(null)
    var contextMenuTrack by mutableStateOf<Track?>(null)
    var contextMenuAlbum by mutableStateOf<AlbumItem?>(null)

    fun openContextMenu(
        kind: ContextMenuKind,
        anchorX: Float? = null,
        anchorY: Float? = null,
        track: Track? = null,
        album: AlbumItem? = null,
        artist: ArtistItem? = null
    ) {
        contextMenuTrack = track
        contextMenuAlbum = album
        contextMenuRequest = ContextMenuRequest(
            kind = kind,
            anchorX = anchorX,
            anchorY = anchorY,
            track = track,
            album = album,
            artist = artist
        )
    }

    fun dismissContextMenu() {
        contextMenuRequest = null
        contextMenuTrack = null
        contextMenuAlbum = null
    }
    var toastMessage by mutableStateOf<String?>(null)

    var searchQuery by mutableStateOf("")
    var shuffleEnabled by mutableStateOf(false)
    var repeatMode by mutableIntStateOf(0)

    val favoriteTrackIds = mutableStateListOf("t1", "t3", "t4")
    val queueTrackIds = mutableStateListOf("t2", "t3", "t4", "t5", "t6", "t7", "t8")

    val currentTrack: Track
        get() = AppleMusicCatalog.trackById(currentTrackId)

    fun playTrack(track: Track) {
        currentTrackId = track.id
        progressSec = 0f
        isPlaying = true
    }

    fun nextTrack(delta: Int) {
        val list = AppleMusicCatalog.tracks
        val idx = list.indexOfFirst { it.id == currentTrackId }.coerceAtLeast(0)
        val next = list[((idx + delta) % list.size + list.size) % list.size]
        playTrack(next)
    }

    fun toggleFavorite(trackId: String) {
        if (favoriteTrackIds.contains(trackId)) {
            favoriteTrackIds.remove(trackId)
            toastMessage = "Removed from Favorites"
        } else {
            favoriteTrackIds.add(trackId)
            toastMessage = "Favorited"
        }
    }

    fun playNext(track: Track) {
        queueTrackIds.remove(track.id)
        queueTrackIds.add(0, track.id)
        toastMessage = "Playing Next"
    }

    fun playAfter(track: Track) {
        queueTrackIds.remove(track.id)
        queueTrackIds.add(track.id)
        toastMessage = "Playing Later"
    }
}

fun formatTime(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}
