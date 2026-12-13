package com.acm431.yeditepekulup.ui.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acm431.yeditepekulup.data.firestore.retryWhileSignedIn
import com.acm431.yeditepekulup.data.firestore.withFreshTokenOnDenied
import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.data.model.ClubMembership
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.data.model.Suggestion
import com.acm431.yeditepekulup.data.model.UserProfile
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.AppException
import com.acm431.yeditepekulup.util.DateUtils
import com.acm431.yeditepekulup.util.FieldError
import com.acm431.yeditepekulup.util.Validators
import com.acm431.yeditepekulup.util.toAppError
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Öğrenci arayüzündeki tüm AppDialog durumları (ViewModel'de tutulur). */
sealed interface StudentDialog {
    data class ClubJoinSent(val clubId: String) : StudentDialog
    data class ConfirmWithdrawClub(val clubId: String) : StudentDialog
    data class ClubWithdrawn(val clubId: String, val fromPendingList: Boolean) : StudentDialog
    data class ConfirmLeaveClub(val clubId: String) : StudentDialog
    data class LeftClub(val clubId: String) : StudentDialog
    data class AcceptedToClub(val clubId: String) : StudentDialog
    data class EventJoinSent(val eventTitle: String) : StudentDialog
    data class ConfirmWithdrawEvent(val requestId: String, val eventTitle: String) : StudentDialog
    data class EventWithdrawn(val eventTitle: String) : StudentDialog
    data object SuggestionSent : StudentDialog
    data object ConfirmLogout : StudentDialog
    data class Error(val error: AppError) : StudentDialog
}

enum class SuggestionField { TOPIC, IDEA, DESCRIPTION }

data class SuggestionFormState(
    val clubId: String? = null,
    val idea: String = "",
    val description: String = "",
    val errors: Map<SuggestionField, FieldError> = emptyMap(),
    val sending: Boolean = false
)

class StudentViewModel(private val container: AppContainer) : ViewModel() {

    private val uid: String = container.authRepository.currentUser?.uid.orEmpty()
    val currentUid: String get() = uid

    /** Giriş yapan öğrencinin profili (null = yükleniyor). */
    val profile: StateFlow<UserProfile?> = container.userRepository.observeProfile(uid)
        .retryWhileSignedIn(container.auth)
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** null = yükleniyor; boş liste = gerçekten veri yok. */
    val clubs: StateFlow<List<Club>?> = container.clubRepository.observeClubs()
        .map<List<Club>, List<Club>?> { it }
        .retryWhileSignedIn(container.auth)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val clubMap: StateFlow<Map<String, Club>> = clubs
        .map { list -> list.orEmpty().associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val events: StateFlow<List<ClubEvent>?> = container.eventRepository.observeEvents()
        .map<List<ClubEvent>, List<ClubEvent>?> { it }
        .retryWhileSignedIn(container.auth)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val myMemberships: StateFlow<List<ClubMembership>?> = container.membershipRepository.observeMyMemberships(uid)
        .map<List<ClubMembership>, List<ClubMembership>?> { it }
        .retryWhileSignedIn(container.auth)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val myRequests: StateFlow<List<ParticipationRequest>?> = container.participationRepository.observeMyRequests(uid)
        .map<List<ParticipationRequest>, List<ParticipationRequest>?> { it }
        .retryWhileSignedIn(container.auth)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val suggestions: StateFlow<List<Suggestion>?> = container.suggestionRepository.observeSuggestions()
        .map<List<Suggestion>, List<Suggestion>?> { it }
        .retryWhileSignedIn(container.auth)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val reminders: StateFlow<Set<String>> = container.preferences.remindersFlow(uid)
        .stateIn(viewModelScope, SharingStarted.Eagerly, container.preferences.reminders(uid))

    /**
     * Her 30 saniyede bir güncellenen "şimdi". Etkinliğin günü/saati geçtiği anda
     * hiçbir manuel işlem gerekmeden "Tarihi Geçmiş" durumuna geçmesini sağlar.
     */
    val now: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(NOW_TICK_MS)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, System.currentTimeMillis())

    private val _dialog = MutableStateFlow<StudentDialog?>(null)
    val dialog: StateFlow<StudentDialog?> = _dialog.asStateFlow()

    /** Devam eden işlemlerin anahtarları (ör. "club_photography_club"); ilgili butonda yükleniyor gösterilir. */
    private val _busy = MutableStateFlow<Set<String>>(emptySet())
    val busy: StateFlow<Set<String>> = _busy.asStateFlow()

    private val _suggestionForm = MutableStateFlow(SuggestionFormState())
    val suggestionForm: StateFlow<SuggestionFormState> = _suggestionForm.asStateFlow()

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut.asStateFlow()

    init {
        watchMembershipApprovals()
    }

    /** Bekleyen bir üyelik onaylandığında "Kulübe kabul edildin" dialoğunu gösterir. */
    private fun watchMembershipApprovals() {
        viewModelScope.launch {
            var previous: Map<String, RequestStatus>? = null
            myMemberships.filterNotNull().collect { list ->
                val current = list.associate { it.clubId to it.status }
                val before = previous
                if (before != null) {
                    val accepted = list.firstOrNull { membership ->
                        membership.status == RequestStatus.APPROVED && before[membership.clubId] == RequestStatus.PENDING
                    }
                    if (accepted != null && _dialog.value == null) {
                        _dialog.value = StudentDialog.AcceptedToClub(accepted.clubId)
                    }
                }
                previous = current
            }
        }
    }

    fun dismissDialog() {
        _dialog.value = null
    }

    fun membershipFor(clubId: String): ClubMembership? =
        myMemberships.value.orEmpty().firstOrNull { it.clubId == clubId }

    fun requestFor(eventId: String): ParticipationRequest? =
        myRequests.value.orEmpty().firstOrNull { it.eventId == eventId }

    /**
     * Tek seferlik yazma işlemlerini çalıştırır. İzin hatasında (kimlik jetonu henüz e-posta doğrulamasını
     * içermiyorsa) jeton yenilenip işlem bir kez tekrar denenir; kalıcı hatalar AppDialog ile gösterilir.
     */
    private fun runBusy(key: String, block: suspend () -> Unit) {
        if (_busy.value.contains(key)) return
        _busy.update { it + key }
        viewModelScope.launch {
            try {
                container.auth.withFreshTokenOnDenied { block() }
            } catch (error: Exception) {
                _dialog.value = StudentDialog.Error(error.toAppError())
            } finally {
                _busy.update { it - key }
            }
        }
    }

    private fun requireProfile(): UserProfile =
        profile.value ?: throw AppException(AppError.PROFILE_NOT_FOUND)

    // ------------------------------------------------------------------
    // Kulüp üyelikleri
    // ------------------------------------------------------------------
    fun joinClub(clubId: String) = runBusy(clubKey(clubId)) {
        val club = clubMap.value[clubId] ?: throw AppException(AppError.EVENT_NOT_FOUND)
        container.membershipRepository.requestToJoin(club, requireProfile())
        _dialog.value = StudentDialog.ClubJoinSent(clubId)
    }

    fun requestWithdrawClub(clubId: String) {
        _dialog.value = StudentDialog.ConfirmWithdrawClub(clubId)
    }

    fun confirmWithdrawClub(clubId: String) {
        _dialog.value = null
        runBusy(clubKey(clubId)) {
            container.membershipRepository.withdraw(clubId, uid)
            _dialog.value = StudentDialog.ClubWithdrawn(clubId, fromPendingList = false)
        }
    }

    /** Kulüplerim > Bekleyenler > "Geri çek": onay sormadan anında iptal. */
    fun withdrawClubImmediately(clubId: String) = runBusy(clubKey(clubId)) {
        container.membershipRepository.withdraw(clubId, uid)
        _dialog.value = StudentDialog.ClubWithdrawn(clubId, fromPendingList = true)
    }

    fun requestLeaveClub(clubId: String) {
        _dialog.value = StudentDialog.ConfirmLeaveClub(clubId)
    }

    fun confirmLeaveClub(clubId: String) {
        _dialog.value = null
        runBusy(clubKey(clubId)) {
            container.membershipRepository.leave(clubId, uid)
            _dialog.value = StudentDialog.LeftClub(clubId)
        }
    }

    // ------------------------------------------------------------------
    // Etkinlik başvuruları
    // ------------------------------------------------------------------
    fun joinEvent(event: ClubEvent) = runBusy(eventKey(event.id)) {
        if (DateUtils.isEventExpired(event)) throw AppException(AppError.EVENT_EXPIRED)
        container.participationRepository.requestToJoin(event, requireProfile())
        _dialog.value = StudentDialog.EventJoinSent(event.title)
    }

    fun requestWithdrawEvent(request: ParticipationRequest) {
        if (DateUtils.isEventExpired(request.eventDate, request.eventTime)) {
            _dialog.value = StudentDialog.Error(AppError.EVENT_EXPIRED)
            return
        }
        _dialog.value = StudentDialog.ConfirmWithdrawEvent(request.id, request.eventTitle)
    }

    fun confirmWithdrawEvent(requestId: String) {
        _dialog.value = null
        val request = myRequests.value.orEmpty().firstOrNull { it.id == requestId } ?: return
        runBusy(eventKey(request.eventId)) {
            container.participationRepository.withdraw(request)
            _dialog.value = StudentDialog.EventWithdrawn(request.eventTitle)
        }
    }

    /** "Hatırlat": yalnızca bu cihazda, kullanıcıya özel SharedPreferences kaydı (push bildirimi planlanmaz). */
    fun toggleReminder(eventId: String) {
        container.preferences.toggleReminder(uid, eventId)
    }

    // ------------------------------------------------------------------
    // Öneriler
    // ------------------------------------------------------------------
    fun onSuggestionClubChange(clubId: String) =
        _suggestionForm.update { it.copy(clubId = clubId, errors = it.errors - SuggestionField.TOPIC) }

    fun onSuggestionIdeaChange(value: String) =
        _suggestionForm.update { it.copy(idea = value, errors = it.errors - SuggestionField.IDEA) }

    fun onSuggestionDescriptionChange(value: String) =
        _suggestionForm.update { it.copy(description = value, errors = it.errors - SuggestionField.DESCRIPTION) }

    fun submitSuggestion() {
        val form = _suggestionForm.value
        if (form.sending) return
        val ideaLength = form.idea.trim().length
        val errors = buildMap<SuggestionField, FieldError> {
            if (form.clubId == null) put(SuggestionField.TOPIC, FieldError.TOPIC_REQUIRED)
            if (ideaLength < 3 || ideaLength > 120) put(SuggestionField.IDEA, FieldError.IDEA_REQUIRED)
            if (form.description.trim().length > Validators.MAX_DESCRIPTION_LENGTH) {
                put(SuggestionField.DESCRIPTION, FieldError.DESCRIPTION_TOO_LONG)
            }
        }
        if (errors.isNotEmpty()) {
            _suggestionForm.update { it.copy(errors = errors) }
            return
        }
        _suggestionForm.update { it.copy(sending = true) }
        viewModelScope.launch {
            try {
                val club = form.clubId?.let { clubMap.value[it] } ?: throw AppException(AppError.EVENT_NOT_FOUND)
                container.suggestionRepository.createSuggestion(club, form.idea, form.description, requireProfile())
                _suggestionForm.value = SuggestionFormState()
                _dialog.value = StudentDialog.SuggestionSent
            } catch (error: Exception) {
                _suggestionForm.update { it.copy(sending = false) }
                _dialog.value = StudentDialog.Error(error.toAppError())
            }
        }
    }

    fun toggleSupport(suggestion: Suggestion) = runBusy("suggestion_${suggestion.id}") {
        val support = !suggestion.isSupportedBy(uid)
        container.suggestionRepository.setSupport(suggestion.id, uid, support)
    }

    // ------------------------------------------------------------------
    // Çıkış
    // ------------------------------------------------------------------
    fun requestLogout() {
        _dialog.value = StudentDialog.ConfirmLogout
    }

    /** Onaylanınca FirebaseAuth.signOut() -> kalıcı oturum sona erer. */
    fun confirmLogout() {
        _dialog.value = null
        container.authRepository.signOut()
        _loggedOut.value = true
    }

    companion object {
        private const val NOW_TICK_MS = 30_000L
        fun clubKey(clubId: String) = "club_$clubId"
        fun eventKey(eventId: String) = "event_$eventId"
    }
}
