package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PinHornRepository
import com.example.model.Board
import com.example.model.ModerationLog
import com.example.model.Pin
import com.example.model.PinReport
import com.example.model.SavedPin
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PinHornViewModel(
    private val repository: PinHornRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val isDeveloperAdmin: Boolean
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private fun <T> Flow<T>.toUiStateFlow(
        tag: String,
        fallbackError: String
    ): StateFlow<UiState<T>> = this
        .map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "$tag stream error", rootError)
            emit(UiState.Error(rootError.message ?: fallbackError))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("UserProfile", "Gagal memuat profil akun.")

    val activePinsState: StateFlow<UiState<List<Pin>>> =
        repository.observeActivePins()
            .toUiStateFlow("ActivePins", "Gagal memuat galeri inspirasi.")

    val myCreatedPinsState: StateFlow<UiState<List<Pin>>> =
        repository.observeMyCreatedPins(currentUserId)
            .toUiStateFlow("MyPins", "Gagal memuat pin buatan Anda.")

    val boardsState: StateFlow<UiState<List<Board>>> =
        repository.observeBoards(currentUserId)
            .toUiStateFlow("Boards", "Gagal memuat papan koleksi.")

    val savedPinsState: StateFlow<UiState<List<SavedPin>>> =
        repository.observeSavedPins(currentUserId)
            .toUiStateFlow("SavedPins", "Gagal memuat pin tersimpan.")

    val adminReportsState: StateFlow<UiState<List<PinReport>>> =
        if (isDeveloperAdmin) {
            repository.observeAllReportsForAdmin()
                .toUiStateFlow("AdminReports", "Gagal memuat log laporan.")
        } else {
            flowOf<UiState<List<PinReport>>>(UiState.Success(emptyList())).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )
        }

    val adminLogsState: StateFlow<UiState<List<ModerationLog>>> =
        if (isDeveloperAdmin) {
            repository.observeModerationLogsForAdmin()
                .toUiStateFlow("AdminLogs", "Gagal memuat log moderasi.")
        } else {
            flowOf<UiState<List<ModerationLog>>>(UiState.Success(emptyList())).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )
        }

    val adminAllPinsState: StateFlow<UiState<List<Pin>>> =
        if (isDeveloperAdmin) {
            repository.observeAllPinsForAdmin()
                .toUiStateFlow("AdminPins", "Gagal memuat daftar pin moderasi.")
        } else {
            flowOf<UiState<List<Pin>>>(UiState.Success(emptyList())).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )
        }

    val filteredFeedPins: StateFlow<List<Pin>> = combine(
        activePinsState,
        userProfileState,
        selectedCategory
    ) { pinsUi, profileUi, category ->
        val pins = (pinsUi as? UiState.Success)?.data ?: emptyList()
        val allow18Plus = (profileUi as? UiState.Success)?.data?.allowAdult18Plus ?: false
        pins.filter { pin ->
            val passes18Plus = allow18Plus || !pin.adult18Plus
            val passesCategory = when (category) {
                "Semua" -> true
                "18+ Dewasa" -> pin.adult18Plus
                else -> pin.category.equals(category, ignoreCase = true)
            }
            passes18Plus && passesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val filteredSearchPins: StateFlow<List<Pin>> = combine(
        activePinsState,
        userProfileState,
        searchQuery
    ) { pinsUi, profileUi, query ->
        val pins = (pinsUi as? UiState.Success)?.data ?: emptyList()
        val allow18Plus = (profileUi as? UiState.Success)?.data?.allowAdult18Plus ?: false
        val q = query.trim().lowercase()
        pins.filter { pin ->
            val passes18Plus = allow18Plus || !pin.adult18Plus
            val matchesQuery = if (q.isEmpty()) {
                true
            } else {
                pin.title.lowercase().contains(q) ||
                    pin.description.lowercase().contains(q) ||
                    pin.category.lowercase().contains(q) ||
                    pin.authorName.lowercase().contains(q) ||
                    pin.tags.any { tag -> tag.lowercase().contains(q) }
            }
            passes18Plus && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    fun bootstrapProfile(user: FirebaseUser) {
        viewModelScope.launch {
            repository.ensureUserProfileAndStarterData(user)
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal menyiapkan profil.")
                }
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSafeMode(enabled: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateUserPreferences(safeModeEnabled = enabled)
                .onSuccess {
                    _snackbarEvents.tryEmit(
                        if (enabled) "Safe Mode diaktifkan. Konten sensitif disamarkan."
                        else "Safe Mode dinonaktifkan untuk akun ini."
                    )
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal memperbarui Safe Mode.")
                }
            _isBusy.value = false
        }
    }

    fun setAdult18Plus(enabled: Boolean, verifiedNow: Boolean = false) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateUserPreferences(
                allowAdult18Plus = enabled,
                ageVerified18Plus = if (verifiedNow) true else null
            )
                .onSuccess {
                    _snackbarEvents.tryEmit(
                        if (enabled) "Fitur konten 18+ diaktifkan."
                        else "Fitur konten 18+ dinonaktifkan."
                    )
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal memperbarui filter 18+.")
                }
            _isBusy.value = false
        }
    }

    fun setDarkThemeMode(mode: String) {
        viewModelScope.launch {
            repository.updateUserPreferences(darkThemeMode = mode)
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal mengganti tema.")
                }
        }
    }

    fun setDevModerationAlerts(enabled: Boolean) {
        if (!isDeveloperAdmin) return
        viewModelScope.launch {
            repository.updateUserPreferences(devModerationAlertsEnabled = enabled)
                .onSuccess {
                    _snackbarEvents.tryEmit(
                        if (enabled) "Notifikasi log moderasi diaktifkan."
                        else "Notifikasi log moderasi dimatikan."
                    )
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal mengubah notifikasi.")
                }
        }
    }

    fun updateProfileInfo(displayName: String, bio: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateUserPreferences(displayName = displayName, bio = bio)
                .onSuccess { _snackbarEvents.tryEmit("Profil diperbarui.") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal memperbarui profil.")
                }
            _isBusy.value = false
        }
    }

    fun createBoard(title: String, description: String, secretBoard: Boolean, onCreated: (Board) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createBoard(title, description, secretBoard)
                .onSuccess { board ->
                    _snackbarEvents.tryEmit("Papan \"${board.title}\" dibuat.")
                    onCreated(board)
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal membuat papan.")
                }
            _isBusy.value = false
        }
    }

    fun savePinToBoard(pin: Pin, board: Board) {
        viewModelScope.launch {
            repository.savePinToBoard(pin, board)
                .onSuccess {
                    _snackbarEvents.tryEmit("Disimpan ke \"${board.title}\".")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal menyimpan pin.")
                }
        }
    }

    fun removeSavedPin(savedPin: SavedPin) {
        viewModelScope.launch {
            repository.removeSavedPin(savedPin)
                .onSuccess {
                    _snackbarEvents.tryEmit("Pin dihapus dari papan.")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal menghapus pin tersimpan.")
                }
        }
    }

    fun uploadPin(
        context: Context,
        imageUri: Uri,
        title: String,
        description: String,
        category: String,
        tagsRaw: String,
        sensitive: Boolean,
        adult18Plus: Boolean,
        authorName: String,
        authorPhotoUrl: String?,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createPinFromPhotoPicker(
                context = context,
                imageUri = imageUri,
                title = title,
                description = description,
                category = category,
                tagsRaw = tagsRaw,
                sensitive = sensitive,
                adult18Plus = adult18Plus,
                authorName = authorName,
                authorPhotoUrl = authorPhotoUrl
            )
                .onSuccess { pinId ->
                    _snackbarEvents.tryEmit("Pin berhasil dipublikasikan ke galeri!")
                    onSuccess(pinId)
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal mengunggah pin.")
                }
            _isBusy.value = false
        }
    }

    fun reportAndQuarantinePin(
        pin: Pin,
        reason: String,
        details: String,
        onReported: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.reportAndQuarantinePin(pin, reason, details)
                .onSuccess {
                    _snackbarEvents.tryEmit("Laporan dikirim. Pin disembunyikan sementara untuk tinjauan.")
                    onReported()
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal mengirim laporan.")
                }
            _isBusy.value = false
        }
    }

    fun restorePin(pinId: String, pinTitle: String, reportId: String?) {
        if (!isDeveloperAdmin) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.restoreQuarantinedPin(pinId, pinTitle, reportId)
                .onSuccess { _snackbarEvents.tryEmit("Pin dipulihkan ke galeri publik.") }
                .onFailure { err -> _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal memulihkan pin.") }
            _isBusy.value = false
        }
    }

    fun deletePinPermanently(pinId: String, pinTitle: String, reportId: String?) {
        if (!isDeveloperAdmin) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.permanentlyDeletePin(pinId, pinTitle, reportId)
                .onSuccess { _snackbarEvents.tryEmit("Pin dihapus permanen.") }
                .onFailure { err -> _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal menghapus pin.") }
            _isBusy.value = false
        }
    }

    fun markLogAsRead(logId: String) {
        if (!isDeveloperAdmin) return
        viewModelScope.launch {
            repository.markModerationLogRead(logId)
        }
    }

    private companion object {
        const val TAG = "PinHornVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
