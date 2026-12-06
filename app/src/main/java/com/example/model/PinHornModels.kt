package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val username: String? = null,
    val photoUrl: String? = null,
    val bio: String? = null,
    val safeModeEnabled: Boolean = true,
    val allowAdult18Plus: Boolean = false,
    val ageVerified18Plus: Boolean = false,
    val devModerationAlertsEnabled: Boolean = true,
    val darkThemeMode: String = "system",
    val hasSeededStarterPins: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Board(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String? = null,
    val coverDrawableKey: String? = null,
    val secretBoard: Boolean = false,
    val pinCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedPin(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pinId: String = "",
    val boardId: String = "",
    val title: String = "",
    val authorName: String = "",
    val imageSourceType: String = "drawable",
    val imageRef: String = "",
    val aspectRatio: Double = 0.75,
    val sensitive: Boolean = false,
    val adult18Plus: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Pin(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val title: String = "",
    val description: String = "",
    val category: String = "Untuk Anda",
    val tags: List<String> = emptyList(),
    val imageSourceType: String = "drawable",
    val imageRef: String = "",
    val accentColorHex: String? = null,
    val aspectRatio: Double = 0.75,
    val sensitive: Boolean = false,
    val adult18Plus: Boolean = false,
    val moderationStatus: String = "active",
    val reportCount: Long = 0L,
    val saveCount: Long = 0L,
    @ServerTimestamp val lastReportedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PinReport(
    @DocumentId val id: String = "",
    val pinId: String = "",
    val pinTitle: String = "",
    val pinAuthorId: String = "",
    val pinImageSourceType: String = "drawable",
    val pinImageRef: String = "",
    val reporterId: String = "",
    val reporterEmail: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "pending",
    val reviewedByEmail: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationLog(
    @DocumentId val id: String = "",
    val pinId: String = "",
    val pinTitle: String = "",
    val action: String = "auto_quarantined",
    val actorId: String = "",
    val actorEmail: String = "",
    val reason: String = "",
    val readByDev: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object PinCategories {
    val all = listOf(
        "Semua",
        "Arsitektur",
        "Fashion",
        "Interior",
        "Desain Grafis",
        "Dark Art",
        "Fotografi",
        "Ilustrasi",
        "18+ Dewasa"
    )

    val uploadCategories = listOf(
        "Arsitektur",
        "Fashion",
        "Interior",
        "Desain Grafis",
        "Dark Art",
        "Fotografi",
        "Ilustrasi"
    )
}

object ReportReasons {
    val options = listOf(
        "Konten Sensitif Tanpa Label",
        "Spoiler / Horor Mengganggu",
        "Konten 18+ Tanpa Verifikasi",
        "Spam atau Menyesatkan",
        "Pelanggaran Hak Cipta",
        "Lainnya"
    )
}

data class StarterPinSeed(
    val docId: String,
    val title: String,
    val description: String,
    val category: String,
    val tags: List<String>,
    val imageSourceType: String,
    val imageRef: String,
    val accentColorHex: String,
    val aspectRatio: Double,
    val sensitive: Boolean,
    val adult18Plus: Boolean,
    val authorName: String
)

object StarterPinCatalog {
    val seeds = listOf(
        StarterPinSeed(
            docId = "starter_arch_01",
            title = "Vila Beton & Kolam Refleksi Senja",
            description = "Eksplorasi arsitektur brutalist hangat dengan dinding travertine, bayangan pohon zaitun, dan kolam tenang di halaman dalam.",
            category = "Arsitektur",
            tags = listOf("arsitektur", "minimalis", "vila", "brutalist"),
            imageSourceType = "drawable",
            imageRef = "pin_art_architecture_1796542589222",
            accentColorHex = "#C49A6C",
            aspectRatio = 0.75,
            sensitive = false,
            adult18Plus = false,
            authorName = "Studio Nirmala"
        ),
        StarterPinSeed(
            docId = "starter_dark_02",
            title = "Menara Gotik di Bawah Bulan Merah",
            description = "Ilustrasi dark fantasy bernuansa atmosferik dengan siluet katedral gotik dan kabut malam pekat. Ditandai sensitif untuk Safe Mode.",
            category = "Dark Art",
            tags = listOf("darkart", "gotik", "bulanmerah", "ilustrasi"),
            imageSourceType = "drawable",
            imageRef = "pin_art_dark_gothic_1796542590554",
            accentColorHex = "#8B1A1A",
            aspectRatio = 0.75,
            sensitive = true,
            adult18Plus = false,
            authorName = "Nocturne Atelier"
        ),
        StarterPinSeed(
            docId = "starter_fashion_03",
            title = "Lookbook Mantel Wol & Rajut Krem",
            description = "Siluet editorial musim gugur memadukan mantel charcoal terstruktur dengan sweater rajut hangat dan pencahayaan studio lembut.",
            category = "Fashion",
            tags = listOf("fashion", "editorial", "minimalis", "lookbook"),
            imageSourceType = "drawable",
            imageRef = "pin_art_fashion_1796542589958",
            accentColorHex = "#4A4845",
            aspectRatio = 0.75,
            sensitive = false,
            adult18Plus = false,
            authorName = "Klara Mode"
        ),
        StarterPinSeed(
            docId = "starter_interior_04",
            title = "Ruang Tamu Japandi Kayu Ek",
            description = "Sudut santai bernuansa alami dengan kursi lounge kayu ek, vas keramik pahatan tangan, dan tirai linen tipis.",
            category = "Interior",
            tags = listOf("interior", "japandi", "kayu", "estetik"),
            imageSourceType = "drawable",
            imageRef = "pin_art_interior_1796542591310",
            accentColorHex = "#D2BFA3",
            aspectRatio = 1.28,
            sensitive = false,
            adult18Plus = false,
            authorName = "Rumah Teduh"
        ),
        StarterPinSeed(
            docId = "starter_graphic_05",
            title = "Poster Geometri Bauhaus Merah",
            description = "Komposisi tipografi dan bentuk geometris kontras tinggi terinspirasi poster pameran seni modern Swiss-Bauhaus.",
            category = "Desain Grafis",
            tags = listOf("bauhaus", "poster", "grafis", "merah"),
            imageSourceType = "drawable",
            imageRef = "pin_vec_bauhaus",
            accentColorHex = "#E60023",
            aspectRatio = 0.72,
            sensitive = false,
            adult18Plus = false,
            authorName = "Raka Visual"
        ),
        StarterPinSeed(
            docId = "starter_illus_06",
            title = "Siluet Botani Tengah Malam",
            description = "Kajian ilustrasi flora malam dengan gradasi zamrud tua dan aksen garis emas minimalis untuk sampul buku.",
            category = "Ilustrasi",
            tags = listOf("botani", "ilustrasi", "alam", "minimalis"),
            imageSourceType = "drawable",
            imageRef = "pin_vec_botanical",
            accentColorHex = "#1E4D3B",
            aspectRatio = 0.82,
            sensitive = false,
            adult18Plus = false,
            authorName = "Daun Studio"
        ),
        StarterPinSeed(
            docId = "starter_adult_07",
            title = "Koleksi Noir 18+: Topeng Ritual Kaca",
            description = "Karya seni konseptual bertema horor psikologis dewasa (18+) dengan kontras bayangan tajam dan simbolisme gelap. Membutuhkan verifikasi 18+ dan Safe Mode OFF untuk tampilan penuh.",
            category = "Dark Art",
            tags = listOf("noir", "horor", "18plus", "konseptual"),
            imageSourceType = "drawable",
            imageRef = "pin_vec_horror_mask",
            accentColorHex = "#6B0F1A",
            aspectRatio = 0.70,
            sensitive = true,
            adult18Plus = true,
            authorName = "Obsidian Lab"
        ),
        StarterPinSeed(
            docId = "starter_photo_08",
            title = "Cakrawala Neon Cyberpunk Dusk",
            description = "Eksperimen fotografi malam dengan palet magenta elektrik dan biru kobalt di atas atap kota metropolitan.",
            category = "Fotografi",
            tags = listOf("cyberpunk", "neon", "fotografi", "malam"),
            imageSourceType = "drawable",
            imageRef = "pin_vec_cyber_neon",
            accentColorHex = "#6C2BD9",
            aspectRatio = 1.0,
            sensitive = false,
            adult18Plus = false,
            authorName = "Lensa Senja"
        ),
        StarterPinSeed(
            docId = "starter_spoiler_09",
            title = "Spoiler Bab Akhir: Gerhana Merah",
            description = "Ilustrasi adegan klimaks bertema spoiler cerita misteri dengan nuansa horor ringan dan gerhana merah menyala.",
            category = "Ilustrasi",
            tags = listOf("spoiler", "gerhana", "misteri", "horor"),
            imageSourceType = "drawable",
            imageRef = "pin_vec_crimson_eclipse",
            accentColorHex = "#9E1B32",
            aspectRatio = 0.78,
            sensitive = true,
            adult18Plus = false,
            authorName = "Arsip Kisah"
        ),
        StarterPinSeed(
            docId = "starter_adult_10",
            title = "Editorial Tanduk Merah 18+ Avant-Garde",
            description = "Eksplorasi seni kontemporer dewasa 18+ bertema tanduk simbolis, estetika gelap avant-garde, dan komposisi merah kirmizi.",
            category = "Dark Art",
            tags = listOf("tanduk", "18plus", "avantgarde", "darkart"),
            imageSourceType = "drawable",
            imageRef = "pin_vec_horned_crest",
            accentColorHex = "#C8102E",
            aspectRatio = 0.68,
            sensitive = true,
            adult18Plus = true,
            authorName = "PinHorn Collective"
        )
    )
}
