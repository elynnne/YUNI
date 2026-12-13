package com.acm431.yeditepekulup.ui.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acm431.yeditepekulup.data.firestore.retryWhileSignedIn
import com.acm431.yeditepekulup.data.model.EventComment
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.FieldError
import com.acm431.yeditepekulup.util.Validators
import com.acm431.yeditepekulup.util.toAppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Etkinlik detayındaki yorumlar (1–500 karakter; yalnızca yazar kendi yorumunu silebilir). */
class EventDetailViewModel(
    private val container: AppContainer,
    private val eventId: String
) : ViewModel() {

    private val uid: String = container.authRepository.currentUser?.uid.orEmpty()

    val comments: StateFlow<List<EventComment>?> = container.commentRepository.observeComments(eventId)
        .map<List<EventComment>, List<EventComment>?> { it }
        .retryWhileSignedIn(container.auth)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _commentText = MutableStateFlow("")
    val commentText: StateFlow<String> = _commentText.asStateFlow()

    private val _commentError = MutableStateFlow<FieldError?>(null)
    val commentError: StateFlow<FieldError?> = _commentError.asStateFlow()

    private val _sending = MutableStateFlow(false)
    val sending: StateFlow<Boolean> = _sending.asStateFlow()

    private val _deleting = MutableStateFlow<Set<String>>(emptySet())
    val deleting: StateFlow<Set<String>> = _deleting.asStateFlow()

    private val _error = MutableStateFlow<AppError?>(null)
    val error: StateFlow<AppError?> = _error.asStateFlow()

    fun isMine(comment: EventComment): Boolean = comment.authorUid == uid

    fun onCommentChange(value: String) {
        _commentText.value = value.take(Validators.MAX_COMMENT_LENGTH)
        _commentError.value = null
    }

    fun sendComment(authorName: String?) {
        if (_sending.value) return
        val text = _commentText.value
        val validation = Validators.commentError(text)
        if (validation != null) {
            _commentError.value = validation
            return
        }
        if (authorName.isNullOrBlank()) {
            _error.value = AppError.PROFILE_NOT_FOUND
            return
        }
        _sending.value = true
        viewModelScope.launch {
            try {
                container.commentRepository.addComment(eventId, uid, authorName, text)
                _commentText.value = ""
            } catch (exception: Exception) {
                _error.value = exception.toAppError()
            } finally {
                _sending.value = false
            }
        }
    }

    fun deleteComment(commentId: String) {
        if (_deleting.value.contains(commentId)) return
        _deleting.update { it + commentId }
        viewModelScope.launch {
            try {
                container.commentRepository.deleteComment(commentId)
            } catch (exception: Exception) {
                _error.value = exception.toAppError()
            } finally {
                _deleting.update { it - commentId }
            }
        }
    }

    fun dismissError() {
        _error.value = null
    }
}
