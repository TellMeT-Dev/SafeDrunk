package com.example.safedrunk.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.safedrunk.model.contactRepository
import com.example.safedrunk.model.FirebaseRepository
import com.example.safedrunk.model.LockDuration
import com.example.safedrunk.model.LockRepository
import com.example.safedrunk.model.LockSession
import com.example.safedrunk.model.Route
import com.example.safedrunk.model.RouteRepository
import com.example.safedrunk.model.TrustedContact
import com.example.safedrunk.model.UserSession
import com.example.safedrunk.service.isBlockerServiceEnabled
import com.example.safedrunk.service.LocationTrackingService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Datos que MainActivity necesita para enviar el SMS
data class SmsPendingEvent(
    val contact: TrustedContact,
    val startTimeMillis: Long,
    val userEmail: String?
)

class LockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LockRepository.get(application)
    private val routeRepository = RouteRepository.get(application)
    private val contactRepo = contactRepository.get(application)
    private val userSession = UserSession.get(application)
    private val selectedDuration = MutableStateFlow(LockDuration.H_1)
    private val blockerEnabled = MutableStateFlow(isBlockerServiceEnabled(application))

    // Señal que MainActivity escucha para enviar el SMS
    private val _smsPending = MutableSharedFlow<SmsPendingEvent>()
    val smsPending: SharedFlow<SmsPendingEvent> = _smsPending.asSharedFlow()

    private val ticker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    val uiState: StateFlow<LockUiState> = combine(
        repository.session,
        selectedDuration,
        blockerEnabled,
        contactRepo.selected,
        ticker
    ) { values ->
        val session = values[0] as LockSession
        val duration = values[1] as LockDuration
        val enabled = values[2] as Boolean
        val contact = values[3] as TrustedContact?
        val now = values[4] as Long
        buildState(session, duration, enabled, contact, now)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = buildState(
            repository.session.value,
            selectedDuration.value,
            blockerEnabled.value,
            contactRepo.selected.value,
            System.currentTimeMillis()
        )
    )

    init {
        viewModelScope.launch {
            while (true) {
                if (repository.session.value.isExpired(System.currentTimeMillis())) {
                    repository.finish()
                    LocationTrackingService.stop(getApplication<Application>())
                }
                delay(1_000L)
            }
        }
    }

    fun selectDuration(duration: LockDuration) {
        selectedDuration.value = duration
    }

    fun activateLock() {
        if (!blockerEnabled.value) return
        val now = System.currentTimeMillis()
        repository.start(selectedDuration.value, now)

        // Cada bloqueo genera un recorrido nuevo
        routeRepository.replace(Route())

        // Iniciar el seguimiento de ubicación mientras dure el bloqueo
        LocationTrackingService.start(getApplication<Application>())

        // Subir sesión activa a Firebase
        val uid = userSession.uid
        if (uid != null) {
            val endTime = now + selectedDuration.value.millis
            FirebaseRepository.saveSessionActive(uid, now, endTime)
        }

        // Emitir señal para enviar SMS
        val contact = contactRepo.selected.value
        if (contact != null) {
            viewModelScope.launch {
                _smsPending.emit(
                    SmsPendingEvent(
                        contact = contact,
                        startTimeMillis = now,
                        userEmail = userSession.userEmail
                    )
                )
            }
        }
    }

    fun finishLock() {
        repository.finish()
        LocationTrackingService.stop(getApplication<Application>())

        // Marcar sesión inactiva en Firebase
        val uid = userSession.uid
        if (uid != null) {
            FirebaseRepository.saveSessionInactive(uid)
        }
    }

    fun refreshBlockerStatus() {
        blockerEnabled.value = isBlockerServiceEnabled(getApplication<Application>())
    }

    private fun buildState(
        session: LockSession,
        duration: LockDuration,
        blockerEnabled: Boolean,
        contact: TrustedContact?,
        now: Long
    ) = LockUiState(
        selectedDuration = duration,
        isLockActive = session.isActive && !session.isExpired(now),
        remainingMillis = session.remainingMillis(now),
        isBlockerEnabled = blockerEnabled,
        contact = contact
    )
}
