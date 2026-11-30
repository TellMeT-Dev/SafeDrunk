package com.example.safedrunk

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safedrunk.model.EmergencyNumber
import com.example.safedrunk.ui.theme.SafeDrunkTheme
import com.example.safedrunk.view.ActiveLockScreen
import com.example.safedrunk.view.ContactsScreen
import com.example.safedrunk.view.LockScreen
import com.example.safedrunk.view.MapScreen
import com.example.safedrunk.view.UnlockScreen
import com.example.safedrunk.view.openDialer
import com.example.safedrunk.viewmodel.contactsViewModel
import com.example.safedrunk.viewmodel.LockViewModel
import com.example.safedrunk.viewmodel.MapViewModel
import com.example.safedrunk.viewmodel.UnlockViewModel

enum class Screen { LOCK, Active_L, Unlock, Contacts, Map }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeDrunkTheme {
                val context = LocalContext.current
                val lockViewModel: LockViewModel = viewModel()
                val unlockViewModel: UnlockViewModel = viewModel()
                val contactsViewModel: contactsViewModel = viewModel()
                val mapViewModel: MapViewModel = viewModel()
                val uiState by lockViewModel.uiState.collectAsStateWithLifecycle()
                val unlockState by unlockViewModel.uiState.collectAsStateWithLifecycle()
                val contactsState by contactsViewModel.uiState.collectAsStateWithLifecycle()
                val mapState by mapViewModel.uiState.collectAsStateWithLifecycle()
                var screen by rememberSaveable { mutableStateOf(Screen.LOCK) }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    lockViewModel.refreshBlockerStatus()
                }

                LaunchedEffect(unlockState.isSolved) {
                    if (unlockState.isSolved) {
                        lockViewModel.finishLock()
                        unlockViewModel.reset()
                    }
                }

                LaunchedEffect(uiState.isLockActive) {
                    val configScreens = screen == Screen.LOCK || screen == Screen.Contacts || screen == Screen.Map
                    if (uiState.isLockActive && configScreens) {
                        screen = Screen.Active_L
                    } else if (!uiState.isLockActive && (screen == Screen.Active_L || screen == Screen.Unlock)) {
                        screen = Screen.LOCK
                    }
                }

                when (screen) {
                    Screen.LOCK -> LockScreen(
                        selectedDuration = uiState.selectedDuration,
                        onDurationSelected = lockViewModel::selectDuration,
                        isBlockerEnabled = uiState.isBlockerEnabled,
                        onOpenAccessibilitySettings = {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        },
                        contact = uiState.contact,
                        onChangeContact = { screen = Screen.Contacts },
                        onViewRouteClick = { screen = Screen.Map },
                        onActivateClick = lockViewModel::activateLock
                    )

                    Screen.Active_L -> {
                        BackHandler(enabled = true) { }   // "atrás" no hace nada
                        ActiveLockScreen(
                            remainingText = uiState.remainingText,
                            contact = uiState.contact.name,
                            onEmergencyClick = { context.openDialer(EmergencyNumber.NUMBER) },
                            onCallContact = { context.openDialer(uiState.contact.phone) },
                            onActivateClick = { screen = Screen.Unlock }
                        )
                    }

                    Screen.Unlock -> {
                        BackHandler(enabled = true) { screen = Screen.Active_L }
                        UnlockScreen(
                            challengeText = unlockState.challenge.text,
                            input = unlockState.input,
                            hasError = unlockState.hasError,
                            onDigitClick = unlockViewModel::onDigit,
                            onDeleteClick = unlockViewModel::onDelete,
                            onConfirmClick = unlockViewModel::onConfirm
                        )
                    }

                    Screen.Contacts -> {
                        BackHandler(enabled = true) { screen = Screen.LOCK }
                        ContactsScreen(
                            contacts = contactsState.contacts,
                            selected = contactsState.selected,
                            onContactSelected = contactsViewModel::selectContact
                        )
                    }

                    Screen.Map -> {
                        BackHandler(enabled = true) { screen = Screen.LOCK }
                        MapScreen(
                            periodText = mapState.periodText,
                            distanceText = mapState.distanceText,
                            durationText = mapState.durationText,
                            pointCount = mapState.pointCount,
                            positions = mapState.positions,
                            onLoadSampleClick = mapViewModel::loadSampleRoute
                        )
                    }
                }
            }
        }
    }
}
