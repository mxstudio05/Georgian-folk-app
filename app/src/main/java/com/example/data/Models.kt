package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_SUPER_ADMIN_EMAIL = "hdmaxo05@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class UserRole(val key: String, val labelKa: String, val descriptionKa: String) {
    SUPER_ADMIN(
        "super_admin",
        "სუპერ ადმინისტრატორი",
        "სრული კონტროლი, როლების მინიჭება, სისტემური პარამეტრები"
    ),
    ADMIN(
        "admin",
        "ადმინისტრატორი",
        "კატალოგის სრული მართვა, განაცხადების დამტკიცება, წაშლა"
    ),
    EDITOR(
        "editor",
        "რედაქტორი",
        "ანსამბლების, მედიისა და ღონისძიებების დამატება და რედაქტირება"
    ),
    ENSEMBLE_REP(
        "ensemble_rep",
        "ანსამბლის წარმომადგენელი",
        "საკუთარი ანსამბლის პროფილისა და მედიის განახლება"
    ),
    USER(
        "user",
        "მომხმარებელი",
        "კატალოგის ნახვა, საყვარელები, განაცხადების გაგზავნა"
    );

    fun canEditCatalog(): Boolean = this == SUPER_ADMIN || this == ADMIN || this == EDITOR
    fun canModerate(): Boolean = this == SUPER_ADMIN || this == ADMIN
    fun canManageRoles(): Boolean = this == SUPER_ADMIN

    companion object {
        fun fromKey(raw: String?): UserRole =
            entries.firstOrNull { it.key == raw } ?: USER
    }
}

enum class AccountType(val key: String, val labelKa: String) {
    USER("user", "ჩვეულებრივი მომხმარებელი"),
    ENSEMBLE_REP("ensemble_rep", "ანსამბლის წარმომადგენელი"),
    CHOREOGRAPHER("choreographer", "ქორეოგრაფი"),
    ORGANIZATION_REP("organization_rep", "ორგანიზაციის წარმომადგენელი");

    companion object {
        fun fromKey(raw: String?): AccountType =
            entries.firstOrNull { it.key == raw } ?: USER
    }
}

enum class SubmissionStatus(val key: String, val labelKa: String) {
    PENDING("pending", "მოლოდინში"),
    IN_REVIEW("in_review", "განხილვაში"),
    NEEDS_INFO("needs_info", "დასაზუსტებელი"),
    APPROVED("approved", "დამტკიცებული"),
    REJECTED("rejected", "უარყოფილი");

    fun isTerminal(): Boolean = this == APPROVED || this == REJECTED

    companion object {
        fun fromKey(raw: String?): SubmissionStatus =
            entries.firstOrNull { it.key == raw } ?: PENDING
    }
}

enum class SubmissionType(val key: String, val labelKa: String) {
    NEW_ENSEMBLE("new_ensemble", "ახალი ანსამბლი"),
    CORRECTION("correction", "მონაცემების შესწორება"),
    MESSAGE("message", "შეტყობინება ადმინისტრაციას");

    companion object {
        fun fromKey(raw: String?): SubmissionType =
            entries.firstOrNull { it.key == raw } ?: NEW_ENSEMBLE
    }
}

enum class EnsembleSortOption(val labelKa: String) {
    POPULAR("პოპულარული"),
    NEWEST("ახლად დამატებული"),
    NAME_ASC("სახელით (ა–ჰ)"),
    OLDEST_FOUNDED("დაარსების წლით")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val accountType: String = AccountType.USER.key,
    val assignedRole: String = UserRole.USER.key,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoleAssignment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = UserRole.USER.key,
    val assignedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteEnsemble(
    @DocumentId val id: String = "",
    val ensembleId: String = "",
    val ensembleName: String = "",
    val regionName: String = "",
    val categoryName: String = "",
    val coverImage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Region(
    @DocumentId val id: String = "",
    val name: String = "",
    val shortDescription: String = "",
    val coverImage: String = "",
    val cities: List<String> = emptyList(),
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EnsembleCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconKey: String = "dance",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Ensemble(
    @DocumentId val id: String = "",
    val name: String = "",
    val logoKey: String = "",
    val coverImage: String = "",
    val galleryImages: List<String> = emptyList(),
    val shortDescription: String = "",
    val history: String = "",
    val foundedYear: Long = 2000L,
    val regionId: String = "",
    val regionName: String = "",
    val city: String = "",
    val address: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val leaderName: String = "",
    val chiefChoreographer: String = "",
    val choreographers: List<String> = emptyList(),
    val musicalDirector: String = "",
    val memberCount: Long = 0L,
    val ageGroups: List<String> = emptyList(),
    val contactPerson: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val website: String = "",
    val facebookUrl: String = "",
    val instagramUrl: String = "",
    val tiktokUrl: String = "",
    val youtubeUrl: String = "",
    val videoLinks: List<String> = emptyList(),
    val achievements: List<String> = emptyList(),
    val awards: List<String> = emptyList(),
    val festivals: List<String> = emptyList(),
    val organizationId: String = "",
    val popularityScore: Long = 0L,
    val publicationStatus: String = "published",
    val verified: Boolean = false,
    val featured: Boolean = false,
    val demoRecord: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Choreographer(
    @DocumentId val id: String = "",
    val fullName: String = "",
    val photoUrl: String = "",
    val specialty: String = "",
    val biography: String = "",
    val workplace: String = "",
    val regionName: String = "",
    val city: String = "",
    val experienceYears: Long = 0L,
    val linkedEnsembles: List<String> = emptyList(),
    val awards: List<String> = emptyList(),
    val galleryImages: List<String> = emptyList(),
    val videoLinks: List<String> = emptyList(),
    val contactPublic: Boolean = false,
    val contactPhone: String = "",
    val contactEmail: String = "",
    val publicationStatus: String = "published",
    val verified: Boolean = false,
    val featured: Boolean = false,
    val demoRecord: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Organization(
    @DocumentId val id: String = "",
    val name: String = "",
    val organizationType: String = "",
    val description: String = "",
    val regionName: String = "",
    val city: String = "",
    val address: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val website: String = "",
    val coverImage: String = "",
    val galleryImages: List<String> = emptyList(),
    val linkedEnsembles: List<String> = emptyList(),
    val publicationStatus: String = "published",
    val verified: Boolean = false,
    val demoRecord: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FolkloreEvent(
    @DocumentId val id: String = "",
    val title: String = "",
    val eventType: String = "",
    val posterImage: String = "",
    val description: String = "",
    val eventDate: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val venue: String = "",
    val regionName: String = "",
    val city: String = "",
    val organizer: String = "",
    val participatingEnsembles: List<String> = emptyList(),
    val contactInfo: String = "",
    val registrationUrl: String = "",
    val galleryImages: List<String> = emptyList(),
    val videoLinks: List<String> = emptyList(),
    val publicationStatus: String = "published",
    val demoRecord: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MediaItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val mediaType: String = "photo_album",
    val category: String = "",
    val description: String = "",
    val coverImage: String = "",
    val imageUrls: List<String> = emptyList(),
    val youtubeUrl: String = "",
    val linkedEnsembleName: String = "",
    val linkedEventTitle: String = "",
    val publicationStatus: String = "published",
    val demoRecord: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Submission(
    @DocumentId val id: String = "",
    val submitterId: String = "",
    val submitterName: String = "",
    val submitterEmail: String = "",
    val submissionType: String = SubmissionType.NEW_ENSEMBLE.key,
    val status: String = SubmissionStatus.PENDING.key,
    val ensembleName: String = "",
    val regionId: String = "",
    val regionName: String = "",
    val city: String = "",
    val address: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val foundedYear: Long = 2000L,
    val memberCount: Long = 0L,
    val leaderName: String = "",
    val chiefChoreographer: String = "",
    val musicalDirector: String = "",
    val contactPerson: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val description: String = "",
    val socialLink: String = "",
    val reviewNote: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformSetting(
    @DocumentId val id: String = "",
    val heroTitle: String = "FOLKLORE GEORGIA",
    val heroSlogan: String = "ქართული ფოლკლორი ერთ სივრცეში",
    val announcement: String = "",
    val demoNoticeVisible: Boolean = true,
    val submissionsOpen: Boolean = true,
    val publicReadable: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NewsArticle(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val body: String = "",
    val tag: String = "",
    val coverImage: String = "",
    val publishedDate: String = "",
    val publicationStatus: String = "published",
    val demoRecord: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun extractYouTubeVideoId(url: String): String? {
    val trimmed = url.trim()
    if (trimmed.isBlank()) return null
    val patterns = listOf(
        Regex("(?:youtube\\.com/watch\\?v=|youtu\\.be/|youtube\\.com/embed/|youtube\\.com/shorts/)([a-zA-Z0-9_-]{11})")
    )
    for (pattern in patterns) {
        val match = pattern.find(trimmed)
        if (match != null) return match.groupValues[1]
    }
    if (trimmed.matches(Regex("^[a-zA-Z0-9_-]{11}$"))) return trimmed
    return null
}

fun splitCommaList(raw: String, maxItems: Int): List<String> =
    raw.split(",", ";", "\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(maxItems)
