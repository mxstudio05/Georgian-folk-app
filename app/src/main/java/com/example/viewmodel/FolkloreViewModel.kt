package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountType
import com.example.data.AuditLog
import com.example.data.BOOTSTRAPPED_SUPER_ADMIN_EMAIL
import com.example.data.Choreographer
import com.example.data.Ensemble
import com.example.data.EnsembleCategory
import com.example.data.EnsembleSortOption
import com.example.data.FavoriteEnsemble
import com.example.data.FolkloreEvent
import com.example.data.FolkloreRepository
import com.example.data.MediaItem
import com.example.data.NewsArticle
import com.example.data.Organization
import com.example.data.PlatformSetting
import com.example.data.Region
import com.example.data.RoleAssignment
import com.example.data.Submission
import com.example.data.SubmissionStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.friendlyFirestoreErrorMessage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogFilterState(
    val query: String = "",
    val selectedRegionId: String? = null,
    val selectedCity: String? = null,
    val selectedCategoryId: String? = null,
    val verifiedOnly: Boolean = false,
    val hideDemo: Boolean = false,
    val sortOption: EnsembleSortOption = EnsembleSortOption.POPULAR,
    val pageSize: Int = 10
)

@OptIn(ExperimentalCoroutinesApi::class)
class FolkloreViewModel(
    private val repository: FolkloreRepository,
    val currentUserId: String
) : ViewModel() {

    private val _darkTheme = MutableStateFlow(true)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _catalogFilter = MutableStateFlow(CatalogFilterState())
    val catalogFilter: StateFlow<CatalogFilterState> = _catalogFilter.asStateFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val _bootstrappedAdmin: Boolean = run {
        val user = Firebase.auth.currentUser
        user != null && user.isEmailVerified && user.email.equals(BOOTSTRAPPED_SUPER_ADMIN_EMAIL, ignoreCase = true)
    }

    private fun <T> Flow<T>.toSafeUiState(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreErrorMessage(firestoreError ?: error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val userProfile: StateFlow<UserProfile?> = repository.observeOwnProfile()
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val ownRoleAssignment: StateFlow<RoleAssignment?> = repository.observeOwnRoleAssignment()
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeRole: StateFlow<UserRole> = combine(ownRoleAssignment, userProfile) { assignment, profile ->
        when {
            _bootstrappedAdmin -> UserRole.SUPER_ADMIN
            assignment != null -> UserRole.fromKey(assignment.role)
            profile != null -> UserRole.fromKey(profile.assignedRole)
            else -> UserRole.USER
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        if (_bootstrappedAdmin) UserRole.SUPER_ADMIN else UserRole.USER
    )

    val homeSettings: StateFlow<PlatformSetting> = repository.observeHomeSettings()
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(PlatformSetting())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlatformSetting())

    val regionsState: StateFlow<UiState<List<Region>>> = activeRole
        .flatMapLatest { role -> repository.observeRegions(includeInactive = role.canModerate()) }
        .toSafeUiState()

    val categoriesState: StateFlow<UiState<List<EnsembleCategory>>> = activeRole
        .flatMapLatest { role -> repository.observeCategories(includeInactive = role.canModerate()) }
        .toSafeUiState()

    val ensemblesState: StateFlow<UiState<List<Ensemble>>> = activeRole
        .flatMapLatest { role -> repository.observeEnsembles(includeAllStatuses = role.canEditCatalog()) }
        .toSafeUiState()

    val choreographersState: StateFlow<UiState<List<Choreographer>>> = activeRole
        .flatMapLatest { role -> repository.observeChoreographers(includeAllStatuses = role.canEditCatalog()) }
        .toSafeUiState()

    val organizationsState: StateFlow<UiState<List<Organization>>> = activeRole
        .flatMapLatest { role -> repository.observeOrganizations(includeAllStatuses = role.canEditCatalog()) }
        .toSafeUiState()

    val eventsState: StateFlow<UiState<List<FolkloreEvent>>> = activeRole
        .flatMapLatest { role -> repository.observeEvents(includeAllStatuses = role.canEditCatalog()) }
        .toSafeUiState()

    val mediaItemsState: StateFlow<UiState<List<MediaItem>>> = activeRole
        .flatMapLatest { role -> repository.observeMediaItems(includeAllStatuses = role.canEditCatalog()) }
        .toSafeUiState()

    val newsState: StateFlow<UiState<List<NewsArticle>>> = activeRole
        .flatMapLatest { role -> repository.observeNewsArticles(includeAllStatuses = role.canEditCatalog()) }
        .toSafeUiState()

    val favorites: StateFlow<List<FavoriteEnsemble>> = repository.observeFavorites()
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val favoriteIds: StateFlow<Set<String>> = favorites
        .map { list -> list.map { it.ensembleId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val ownSubmissions: StateFlow<List<Submission>> = repository.observeOwnSubmissions()
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Admin-only streams gated strictly behind role.canModerate() so regular users NEVER trigger unauthorized queries
    val adminSubmissions: StateFlow<List<Submission>> = activeRole
        .flatMapLatest { role ->
            if (role.canModerate()) repository.observeAllSubmissionsForAdmin() else flowOf(emptyList())
        }
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminUsers: StateFlow<List<UserProfile>> = activeRole
        .flatMapLatest { role ->
            if (role.canModerate()) repository.observeAllUsersForAdmin() else flowOf(emptyList())
        }
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminRoleAssignments: StateFlow<List<RoleAssignment>> = activeRole
        .flatMapLatest { role ->
            if (role.canModerate()) repository.observeRoleAssignmentsForAdmin() else flowOf(emptyList())
        }
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAuditLogs: StateFlow<List<AuditLog>> = activeRole
        .flatMapLatest { role ->
            if (role.canModerate()) repository.observeAuditLogsForAdmin() else flowOf(emptyList())
        }
        .catch { error ->
            val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fe == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Convenience published lists for public views
    val publishedEnsembles: StateFlow<List<Ensemble>> = ensemblesState
        .map { st -> (st as? UiState.Success)?.data?.filter { it.publicationStatus == "published" }.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredEnsembles: StateFlow<List<Ensemble>> = combine(publishedEnsembles, _catalogFilter) { list, filter ->
        val q = filter.query.trim().lowercase()
        val matched = list.filter { e ->
            val matchesQuery = q.isEmpty() ||
                e.name.lowercase().contains(q) ||
                e.regionName.lowercase().contains(q) ||
                e.city.lowercase().contains(q) ||
                e.categoryName.lowercase().contains(q) ||
                e.chiefChoreographer.lowercase().contains(q) ||
                e.leaderName.lowercase().contains(q) ||
                e.musicalDirector.lowercase().contains(q) ||
                e.choreographers.any { it.lowercase().contains(q) }
            val matchesRegion = filter.selectedRegionId == null || e.regionId == filter.selectedRegionId
            val matchesCity = filter.selectedCity == null || e.city.equals(filter.selectedCity, ignoreCase = true)
            val matchesCategory = filter.selectedCategoryId == null || e.categoryId == filter.selectedCategoryId
            val matchesVerified = !filter.verifiedOnly || e.verified
            val matchesDemo = !filter.hideDemo || !e.demoRecord
            matchesQuery && matchesRegion && matchesCity && matchesCategory && matchesVerified && matchesDemo
        }
        when (filter.sortOption) {
            EnsembleSortOption.POPULAR -> matched.sortedWith(
                compareByDescending<Ensemble> { it.featured }.thenByDescending { it.popularityScore }
            )
            EnsembleSortOption.NEWEST -> matched.sortedByDescending { it.createdAt?.seconds ?: 0L }
            EnsembleSortOption.NAME_ASC -> matched.sortedBy { it.name }
            EnsembleSortOption.OLDEST_FOUNDED -> matched.sortedBy { it.foundedYear }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            if (_bootstrappedAdmin) {
                repository.seedInitialDataIfNeeded(forceDemoSeed = false)
            }
        }
    }

    fun toggleTheme() {
        _darkTheme.value = !_darkTheme.value
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setGlobalSearchQuery(q: String) {
        _globalSearchQuery.value = q
    }

    fun updateCatalogFilter(transform: (CatalogFilterState) -> CatalogFilterState) {
        _catalogFilter.value = transform(_catalogFilter.value)
    }

    fun applyQuickCatalogFilter(
        query: String = "",
        regionId: String? = null,
        categoryId: String? = null,
        city: String? = null
    ) {
        _catalogFilter.value = CatalogFilterState(
            query = query,
            selectedRegionId = regionId,
            selectedCategoryId = categoryId,
            selectedCity = city
        )
    }

    fun loadMoreCatalogItems() {
        _catalogFilter.value = _catalogFilter.value.copy(pageSize = _catalogFilter.value.pageSize + 10)
    }

    private fun runMutation(
        successMessage: String,
        onSuccess: () -> Unit = {},
        block: suspend () -> Result<*>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                _snackbarMessage.value = successMessage
                onSuccess()
            }.onFailure { err ->
                _snackbarMessage.value = friendlyFirestoreErrorMessage(err)
            }
        }
    }

    fun toggleFavorite(ensemble: Ensemble) {
        val wasFav = ensemble.id in favoriteIds.value
        viewModelScope.launch {
            val res = repository.toggleFavorite(ensemble, wasFav)
            res.onSuccess { added ->
                _snackbarMessage.value = if (added) {
                    "დაემატა საყვარელ ანსამბლებში"
                } else {
                    "წაიშალა საყვარელებიდან"
                }
            }.onFailure {
                _snackbarMessage.value = friendlyFirestoreErrorMessage(it)
            }
        }
    }

    fun updateProfile(
        displayName: String,
        phone: String,
        city: String,
        bio: String,
        photoUrl: String,
        accountType: AccountType,
        onDone: () -> Unit = {}
    ) = runMutation("პროფილი წარმატებით განახლდა", onDone) {
        repository.updateOwnProfile(displayName, phone, city, bio, photoUrl, accountType)
    }

    fun submitRequest(submission: Submission, onDone: () -> Unit = {}) =
        runMutation("განაცხადი გაგზავნილია განსახილველად", onDone) {
            repository.createSubmission(submission)
        }

    fun moderateSubmission(
        submission: Submission,
        newStatus: SubmissionStatus,
        reviewNote: String,
        publishToCatalog: Boolean,
        onDone: () -> Unit = {}
    ) = runMutation(
        if (publishToCatalog && newStatus == SubmissionStatus.APPROVED) {
            "განაცხადი დამტკიცდა და ანსამბლი გამოქვეყნდა კატალოგში"
        } else {
            "განაცხადის სტატუსი განახლდა: ${newStatus.labelKa}"
        },
        onDone
    ) {
        repository.moderateSubmission(submission, newStatus, reviewNote, publishToCatalog)
    }

    fun deleteSubmission(id: String, title: String) =
        runMutation("განაცხადი წაიშალა") { repository.deleteSubmission(id, title) }

    fun saveEnsemble(existingId: String?, ensemble: Ensemble, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "ანსამბლი დაემატა" else "ანსამბლი განახლდა",
            onDone
        ) { repository.saveEnsemble(existingId, ensemble) }

    fun deleteEnsemble(id: String, name: String) =
        runMutation("ანსამბლი წაიშალა") { repository.deleteEnsemble(id, name) }

    fun saveChoreographer(existingId: String?, item: Choreographer, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "პროფილი დაემატა" else "პროფილი განახლდა",
            onDone
        ) { repository.saveChoreographer(existingId, item) }

    fun deleteChoreographer(id: String, name: String) =
        runMutation("ქორეოგრაფის პროფილი წაიშალა") { repository.deleteChoreographer(id, name) }

    fun saveOrganization(existingId: String?, item: Organization, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "ორგანიზაცია დაემატა" else "ორგანიზაცია განახლდა",
            onDone
        ) { repository.saveOrganization(existingId, item) }

    fun deleteOrganization(id: String, name: String) =
        runMutation("ორგანიზაცია წაიშალა") { repository.deleteOrganization(id, name) }

    fun saveEvent(existingId: String?, item: FolkloreEvent, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "ღონისძიება დაემატა" else "ღონისძიება განახლდა",
            onDone
        ) { repository.saveEvent(existingId, item) }

    fun deleteEvent(id: String, title: String) =
        runMutation("ღონისძიება წაიშალა") { repository.deleteEvent(id, title) }

    fun saveMediaItem(existingId: String?, item: MediaItem, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "მედია ჩანაწერი დაემატა" else "მედია განახლდა",
            onDone
        ) { repository.saveMediaItem(existingId, item) }

    fun deleteMediaItem(id: String, title: String) =
        runMutation("მედია ჩანაწერი წაიშალა") { repository.deleteMediaItem(id, title) }

    fun saveRegion(existingId: String?, item: Region, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "რეგიონი დაემატა" else "რეგიონი განახლდა",
            onDone
        ) { repository.saveRegion(existingId, item) }

    fun deleteRegion(id: String, name: String) =
        runMutation("რეგიონი წაიშალა") { repository.deleteRegion(id, name) }

    fun saveCategory(existingId: String?, item: EnsembleCategory, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "კატეგორია დაემატა" else "კატეგორია განახლდა",
            onDone
        ) { repository.saveCategory(existingId, item) }

    fun deleteCategory(id: String, name: String) =
        runMutation("კატეგორია წაიშალა") { repository.deleteCategory(id, name) }

    fun saveNewsArticle(existingId: String?, item: NewsArticle, onDone: () -> Unit = {}) =
        runMutation(
            if (existingId.isNullOrBlank()) "სტატია დაემატა" else "სტატია განახლდა",
            onDone
        ) { repository.saveNewsArticle(existingId, item) }

    fun deleteNewsArticle(id: String, title: String) =
        runMutation("სტატია წაიშალა") { repository.deleteNewsArticle(id, title) }

    fun saveHomeSettings(
        heroTitle: String,
        heroSlogan: String,
        announcement: String,
        demoNoticeVisible: Boolean,
        submissionsOpen: Boolean,
        onDone: () -> Unit = {}
    ) = runMutation("სისტემური პარამეტრები შენახულია", onDone) {
        repository.saveHomeSettings(heroTitle, heroSlogan, announcement, demoNoticeVisible, submissionsOpen)
    }

    fun assignRole(targetUid: String, email: String, newRole: UserRole) =
        runMutation("როლი მიენიჭა: ${newRole.labelKa}") {
            repository.assignUserRole(targetUid, email, newRole)
        }

    fun seedDemoCatalog() = runMutation("საწყისი რეგიონები, კატეგორიები და დემო მონაცემები ჩაიტვირთა") {
        repository.seedInitialDataIfNeeded(forceDemoSeed = true)
    }
}
