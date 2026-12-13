package com.acm431.yeditepekulup.ui.president

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acm431.yeditepekulup.data.firestore.retryWhileSignedIn
import com.acm431.yeditepekulup.data.firestore.withFreshTokenOnDenied
import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.data.model.ClubMembership
import com.acm431.yeditepekulup.data.model.EventDraft
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.data.model.Suggestion
import com.acm431.yeditepekulup.data.model.UserProfile
import com.acm431.yeditepekulup.data.repository.StatusChangeResult
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.DateUtils
import com.acm431.yeditepekulup.util.FieldError
import com.acm431.yeditepekulup.util.Validators
import com.acm431.yeditepekulup.util.toAppError
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Kulüp başkanı arayüzündeki AppDialog durumları. */
sealed interface PresidentDialog {
    data class ConfirmDeleteEvent(val eventId: String, val title: String) : PresidentDialog
    data class EventDeleted(val title: String) : PresidentDialog
    data class EventSaved(val title: String, val created: Boolean) : PresidentDialog
    data object ConfirmLogout : PresidentDialog
    data class Error(val error: AppError) : PresidentDialog
}

enum class EventFormField { TITLE, DESCRIPTION, DATE, TIME, LOCATION, CAPACITY }

/** İstekler ekranının sekmesi; ViewModel'de tutulur ki profil kutuları doğrudan doğru sekmeyi açabilsin. */
enum class RequestsTab { EVENT_REQUESTS, MEMBERSHIPS }

/** İstekler ekranındaki durum filtresi. */
enum class RequestsStatusFilter { PENDING, ALL, APPROVED, REJECTED }

/**
 * Başkanın dokunduğu isteğin iyimser (optimistic) durumu: sunucu onayı gelene kadar liste [to] durumunu gösterir.
 * Sunucudaki durum [from] değerinden farklılaştığı anda (onay geldi ya da başka biri değiştirdi) kayıt silinir.
 */
private data class PendingChange(val from: RequestStatus, val to: RequestStatus)

data class EventFormState(
    val editingEventId: String? = null,
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val capacity: String = "",
    val approvedCount: Long = 0L,
    val errors: Map<EventFormField, FieldError> = emptyMap(),
    val saving: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class PresidentViewModel(private val container: AppContainer) : ViewModel() {

    private val uid: String = container.authRepository.currentUser?.uid.orEmpty()

    val profile: StateFlow<UserProfile?> = container.userRepository.observeProfile(uid)
        .retryWhileSignedIn(container.auth)
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val managedClubId = profile.map { it?.managedClubId }.distinctUntilChanged()

    val club: StateFlow<Club?> = managedClubId
        .flatMapLatest { clubId ->
            if (clubId == null) flowOf(null)
            else container.clubRepository.observeClub(clubId)
                .retryWhileSignedIn(container.auth)
                .catch { emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val events: StateFlow<List<ClubEvent>?> = managedClubId
        .flatMapLatest { clubId ->
            if (clubId == null) flowOf(null)
            else container.eventRepository.observeClubEvents(clubId)
                .map<List<ClubEvent>, List<ClubEvent>?> { it }
                .retryWhileSignedIn(container.auth)
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val serverEventRequests: StateFlow<List<ParticipationRequest>?> = managedClubId
        .flatMapLatest { clubId ->
            if (clubId == null) flowOf(null)
            else container.participationRepository.observeClubRequests(clubId)
                .map<List<ParticipationRequest>, List<ParticipationRequest>?> { it }
                .retryWhileSignedIn(container.auth)
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val serverMemberships: StateFlow<List<ClubMembership>?> = managedClubId
        .flatMapLatest { clubId ->
            if (clubId == null) flowOf(null)
            else container.membershipRepository.observeClubMemberships(clubId)
                .map<List<ClubMembership>, List<ClubMembership>?> { it }
                .retryWhileSignedIn(container.auth)
                .catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val requestChanges = MutableStateFlow<Map<String, PendingChange>>(emptyMap())
    private val hiddenRequestIds = MutableStateFlow<Set<String>>(emptySet())
    private val membershipChanges = MutableStateFlow<Map<String, PendingChange>>(emptyMap())
    private val hiddenMembershipIds = MutableStateFlow<Set<String>>(emptySet())

    /**
     * Gerçek zamanlı katılım istekleri + iyimser güncellemeler: Onayla/Reddet'e basıldığı anda istek
     * "Bekleyen" listesinden düşer; sunucu yanıtı gelince gerçek veri devralır. Artık var olmayan
     * (geri çekilmiş) istekler anında gizlenir.
     */
    val eventRequests: StateFlow<List<ParticipationRequest>?> =
        combine(serverEventRequests, requestChanges, hiddenRequestIds) { list, changes, hidden ->
            list?.filter { it.id !in hidden }?.map { request ->
                val change = changes[request.id]
                if (change != null && change.from == request.status) request.copy(status = change.to) else request
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val memberships: StateFlow<List<ClubMembership>?> =
        combine(serverMemberships, membershipChanges, hiddenMembershipIds) { list, changes, hidden ->
            list?.filter { it.id !in hidden }?.map { membership ->
                val change = changes[membership.id]
                if (change != null && change.from == membership.status) membership.copy(status = change.to) else membership
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val suggestions: StateFlow<List<Suggestion>?> = container.suggestionRepository.observeSuggestions()
        .map<List<Suggestion>, List<Suggestion>?> { it }
        .retryWhileSignedIn(container.auth)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val now: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(NOW_TICK_MS)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, System.currentTimeMillis())

    private val _dialog = MutableStateFlow<PresidentDialog?>(null)
    val dialog: StateFlow<PresidentDialog?> = _dialog.asStateFlow()

    private val _busy = MutableStateFlow<Set<String>>(emptySet())
    val busy: StateFlow<Set<String>> = _busy.asStateFlow()

    private val _form = MutableStateFlow(EventFormState())
    val form: StateFlow<EventFormState> = _form.asStateFlow()

    /** Form başarıyla kaydedilince true olur; form ekranı bunu görüp geri döner. */
    private val _formCompleted = MutableStateFlow(false)
    val formCompleted: StateFlow<Boolean> = _formCompleted.asStateFlow()

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut.asStateFlow()

    private val _requestsTab = MutableStateFlow(RequestsTab.EVENT_REQUESTS)
    val requestsTab: StateFlow<RequestsTab> = _requestsTab.asStateFlow()

    private val _requestsStatusFilter = MutableStateFlow(RequestsStatusFilter.PENDING)
    val requestsStatusFilter: StateFlow<RequestsStatusFilter> = _requestsStatusFilter.asStateFlow()

    init {
        // Sunucu iyimser durumu yakaladığında (veya belge kaybolduğunda) geçici kayıtları temizle.
        viewModelScope.launch {
            serverEventRequests.collect { list ->
                val current = list.orEmpty().associateBy { it.id }
                requestChanges.update { changes ->
                    changes.filter { (id, change) -> current[id]?.status == change.from }
                }
                hiddenRequestIds.update { hidden -> hidden.filter { it in current }.toSet() }
            }
        }
        viewModelScope.launch {
            serverMemberships.collect { list ->
                val current = list.orEmpty().associateBy { it.id }
                membershipChanges.update { changes ->
                    changes.filter { (id, change) -> current[id]?.status == change.from }
                }
                hiddenMembershipIds.update { hidden -> hidden.filter { it in current }.toSet() }
            }
        }
    }

    fun selectRequestsTab(tab: RequestsTab) {
        _requestsTab.value = tab
    }

    fun selectRequestsStatusFilter(filter: RequestsStatusFilter) {
        _requestsStatusFilter.value = filter
    }

    /** Profil kutularından İstekler ekranını belirli sekme ve "Bekleyen" filtresiyle açmak için. */
    fun showRequests(tab: RequestsTab, filter: RequestsStatusFilter) {
        _requestsTab.value = tab
        _requestsStatusFilter.value = filter
    }

    fun dismissDialog() {
        _dialog.value = null
    }

    private fun runBusy(key: String, block: suspend () -> Unit) {
        if (_busy.value.contains(key)) return
        _busy.update { it + key }
        viewModelScope.launch {
            try {
                block()
            } catch (error: Exception) {
                _dialog.value = PresidentDialog.Error(error.toAppError())
            } finally {
                _busy.update { it - key }
            }
        }
    }

    // ------------------------------------------------------------------
    // Etkinlik katılım istekleri (Transaction ile approvedCount)
    // ------------------------------------------------------------------
    fun approveEventRequest(request: ParticipationRequest) = changeEventRequest(request, RequestStatus.APPROVED)

    fun rejectEventRequest(request: ParticipationRequest) = changeEventRequest(request, RequestStatus.REJECTED)

    private fun changeEventRequest(request: ParticipationRequest, target: RequestStatus) {
        val key = requestKey(request.id)
        if (_busy.value.contains(key) || request.status == target) return
        _busy.update { it + key }
        requestChanges.update { it + (request.id to PendingChange(from = request.status, to = target)) }
        viewModelScope.launch {
            try {
                val result = container.auth.withFreshTokenOnDenied {
                    container.participationRepository.setStatus(request, target)
                }
                if (result == StatusChangeResult.GONE) {
                    requestChanges.update { it - request.id }
                    hiddenRequestIds.update { it + request.id }
                }
            } catch (error: Exception) {
                requestChanges.update { it - request.id }
                _dialog.value = PresidentDialog.Error(error.toAppError())
            } finally {
                _busy.update { it - key }
            }
        }
    }

    // ------------------------------------------------------------------
    // Kulüp üyelikleri (Transaction ile memberCount)
    // ------------------------------------------------------------------
    fun approveMembership(membership: ClubMembership) = changeMembership(membership, RequestStatus.APPROVED)

    fun rejectMembership(membership: ClubMembership) = changeMembership(membership, RequestStatus.REJECTED)

    private fun changeMembership(membership: ClubMembership, target: RequestStatus) {
        val key = membershipKey(membership.id)
        if (_busy.value.contains(key) || membership.status == target) return
        _busy.update { it + key }
        membershipChanges.update { it + (membership.id to PendingChange(from = membership.status, to = target)) }
        viewModelScope.launch {
            try {
                val result = container.auth.withFreshTokenOnDenied {
                    container.membershipRepository.setStatus(membership, target)
                }
                if (result == StatusChangeResult.GONE) {
                    membershipChanges.update { it - membership.id }
                    hiddenMembershipIds.update { it + membership.id }
                }
            } catch (error: Exception) {
                membershipChanges.update { it - membership.id }
                _dialog.value = PresidentDialog.Error(error.toAppError())
            } finally {
                _busy.update { it - key }
            }
        }
    }

    // ------------------------------------------------------------------
    // Etkinlik silme
    // ------------------------------------------------------------------
    fun requestDeleteEvent(event: ClubEvent) {
        _dialog.value = PresidentDialog.ConfirmDeleteEvent(event.id, event.title)
    }

    fun confirmDeleteEvent(eventId: String, title: String) {
        _dialog.value = null
        val clubId = profile.value?.managedClubId ?: return
        runBusy(eventKey(eventId)) {
            container.auth.withFreshTokenOnDenied {
                container.eventRepository.deleteEventWithRequests(eventId, clubId)
            }
            _dialog.value = PresidentDialog.EventDeleted(title)
        }
    }

    // ------------------------------------------------------------------
    // Etkinlik oluştur / düzenle formu
    // ------------------------------------------------------------------
    fun startEventForm(eventId: String?) {
        _formCompleted.value = false
        val existing = eventId?.let { id -> events.value.orEmpty().firstOrNull { it.id == id } }
        _form.value = if (existing == null) {
            EventFormState()
        } else {
            EventFormState(
                editingEventId = existing.id,
                title = existing.title,
                description = existing.description,
                date = existing.date,
                time = existing.startTime,
                location = existing.location,
                capacity = existing.capacity.toString(),
                approvedCount = existing.approvedCount
            )
        }
    }

    fun onFormTitleChange(value: String) =
        _form.update { it.copy(title = value, errors = it.errors - EventFormField.TITLE) }

    fun onFormDescriptionChange(value: String) =
        _form.update { it.copy(description = value, errors = it.errors - EventFormField.DESCRIPTION) }

    fun onFormDateChange(value: String) =
        _form.update { it.copy(date = value, errors = it.errors - EventFormField.DATE - EventFormField.TIME) }

    fun onFormTimeChange(value: String) =
        _form.update { it.copy(time = value, errors = it.errors - EventFormField.TIME) }

    fun onFormLocationChange(value: String) =
        _form.update { it.copy(location = value, errors = it.errors - EventFormField.LOCATION) }

    fun onFormCapacityChange(value: String) =
        _form.update { it.copy(capacity = value.filter { ch -> ch.isDigit() }.take(4), errors = it.errors - EventFormField.CAPACITY) }

    fun consumeFormCompleted() {
        _formCompleted.value = false
    }

    fun saveEvent() {
        val state = _form.value
        if (state.saving) return
        val title = state.title.trim()
        val description = state.description.trim()
        val location = state.location.trim()
        val capacity = state.capacity.toLongOrNull()
        val errors = buildMap<EventFormField, FieldError> {
            if (title.length < 3 || title.length > 120) put(EventFormField.TITLE, FieldError.TITLE)
            if (description.isEmpty()) put(EventFormField.DESCRIPTION, FieldError.DESCRIPTION_REQUIRED)
            if (state.date.isBlank()) put(EventFormField.DATE, FieldError.DATE_REQUIRED)
            if (state.time.isBlank()) put(EventFormField.TIME, FieldError.TIME_REQUIRED)
            if (state.date.isNotBlank() && state.time.isNotBlank() &&
                DateUtils.isEventExpired(state.date, state.time)
            ) {
                put(EventFormField.TIME, FieldError.PAST_DATETIME)
            }
            if (location.length < 2) put(EventFormField.LOCATION, FieldError.LOCATION_REQUIRED)
            when {
                capacity == null || capacity < 1L || capacity > Validators.MAX_CAPACITY ->
                    put(EventFormField.CAPACITY, FieldError.CAPACITY_INVALID)
                capacity < state.approvedCount ->
                    put(EventFormField.CAPACITY, FieldError.CAPACITY_BELOW_APPROVED)
            }
        }
        if (errors.isNotEmpty() || capacity == null) {
            _form.update { it.copy(errors = errors) }
            return
        }
        val currentProfile = profile.value
        val clubId = currentProfile?.managedClubId
        if (clubId == null) {
            _dialog.value = PresidentDialog.Error(AppError.PERMISSION_DENIED)
            return
        }
        val draft = EventDraft(
            title = title,
            description = description,
            date = state.date,
            startTime = state.time,
            location = location,
            capacity = capacity
        )
        _form.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                val editingId = state.editingEventId
                if (editingId == null) {
                    val clubName = club.value?.name ?: clubId
                    container.eventRepository.createEvent(clubId, clubName, uid, draft)
                } else {
                    container.eventRepository.updateEvent(editingId, draft)
                }
                _form.value = EventFormState()
                _formCompleted.value = true
                _dialog.value = PresidentDialog.EventSaved(title, created = editingId == null)
            } catch (error: Exception) {
                _form.update { it.copy(saving = false) }
                _dialog.value = PresidentDialog.Error(error.toAppError())
            }
        }
    }

    // ------------------------------------------------------------------
    // Çıkış
    // ------------------------------------------------------------------
    fun requestLogout() {
        _dialog.value = PresidentDialog.ConfirmLogout
    }

    fun confirmLogout() {
        _dialog.value = null
        container.authRepository.signOut()
        _loggedOut.value = true
    }

    companion object {
        private const val NOW_TICK_MS = 30_000L
        fun requestKey(id: String) = "request_$id"
        fun membershipKey(id: String) = "membership_$id"
        fun eventKey(id: String) = "event_$id"
    }
}
