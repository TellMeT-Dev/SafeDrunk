package com.example.safedrunk

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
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
import com.example.safedrunk.model.UserSession
import com.example.safedrunk.service.SmsSender
import com.example.safedrunk.ui.theme.SafeDrunkTheme
import com.example.safedrunk.view.AddContactScreen
import com.example.safedrunk.view.ActiveLockScreen
import com.example.safedrunk.view.ContactsScreen
import com.example.safedrunk.view.LockScreen
import com.example.safedrunk.view.LoginScreen
import com.example.safedrunk.view.MapScreen
import com.example.safedrunk.view.UnlockScreen
import com.example.safedrunk.view.openDialer
import com.example.safedrunk.viewmodel.SmsPendingEvent
import com.example.safedrunk.viewmodel.contactsViewModel
import com.example.safedrunk.viewmodel.LoginViewModel
import com.example.safedrunk.viewmodel.LockViewModel
import com.example.safedrunk.viewmodel.MapViewModel
import com.example.safedrunk.viewmodel.UnlockViewModel

enum class Screen { Login, LOCK, Active_L, Unlock, Contacts, AddContact, Map }

class MainActivity : ComponentActivity() {

    // Evento pendiente mientras esperamos que el usuario conceda el permiso SMS
    private var pendingSmsEvent: SmsPendingEvent? = null

    private val requestSmsPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                // El usuario acaba de conceder el permiso: enviamos el SMS pendiente
                pendingSmsEvent?.let { event ->
                    SmsSender.send(this, event.contact, event.startTimeMillis, event.userEmail)
                }
            }
            pendingSmsEvent = null
        }

    private fun hasLocationPermission(): Boolean =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun sendSmsOrRequestPermission(event: SmsPendingEvent) {
        if (SmsSender.hasPermission(this)) {
            SmsSender.send(this, event.contact, event.startTimeMillis, event.userEmail)
        } else {
            pendingSmsEvent = event
            requestSmsPermission.launch(Manifest.permission.SEND_SMS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeDrunkTheme {
                val context = LocalContext.current
                val loginViewModel: LoginViewModel = viewModel()
                val lockViewModel: LockViewModel = viewModel()
                val unlockViewModel: UnlockViewModel = viewModel()
                val contactsViewModel: contactsViewModel = viewModel()
                val mapViewModel: MapViewModel = viewModel()
                val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()
                val uiState by lockViewModel.uiState.collectAsStateWithLifecycle()
                val unlockState by unlockViewModel.uiState.collectAsStateWithLifecycle()
                val contactsState by contactsViewModel.uiState.collectAsStateWithLifecycle()
                val mapState by mapViewModel.uiState.collectAsStateWithLifecycle()

                // Pantalla inicial: Login si no hay sesión, LOCK si ya hay sesión
                val startScreen = if (UserSession.get(context).isLoggedIn) Screen.LOCK else Screen.Login
                var screen by rememberSaveable { mutableStateOf(startScreen) }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    lockViewModel.refreshBlockerStatus()
                }

                // Cuando el login es exitoso, ir a la pantalla principal
                LaunchedEffect(loginState.isLoggedIn) {
                    if (loginState.isLoggedIn && screen == Screen.Login) {
                        screen = Screen.LOCK
                    }
                }

                LaunchedEffect(Unit) {
                    lockViewModel.smsPending.collect { event ->
                        sendSmsOrRequestPermission(event)
                    }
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

                // Permisos de ubicación y notificaciones antes de activar el bloqueo
                val lockPermissionsLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    // Activamos aunque falte algún permiso: el seguimiento
                    // simplemente no se iniciará si no hay ubicación
                    lockViewModel.activateLock()
                }

                val onActivateClick = {
                    if (hasLocationPermission() && hasNotificationPermission()) {
                        lockViewModel.activateLock()
                    } else {
                        val permissions = buildList {
                            add(Manifest.permission.ACCESS_FINE_LOCATION)
                            add(Manifest.permission.ACCESS_COARSE_LOCATION)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        lockPermissionsLauncher.launch(permissions.toTypedArray())
                    }
                }

                when (screen) {
                    Screen.Login -> LoginScreen(
                        isLoading = loginState.isLoading,
                        errorMessage = loginState.errorMessage,
                        onLoginClick = loginViewModel::signIn
                    )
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
                        onActivateClick = onActivateClick
                    )

                    Screen.Active_L -> {
                        BackHandler(enabled = true) { }
                        ActiveLockScreen(
                            remainingText = uiState.remainingText,
                            contact = uiState.contact?.name ?: "",
                            onEmergencyClick = { context.openDialer(EmergencyNumber.NUMBER) },
                            onCallContact = { uiState.contact?.let { context.openDialer(it.phone) } },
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
                            onContactSelected = contactsViewModel::selectContact,
                            onAddContactClick = { screen = Screen.AddContact }
                        )
                    }

                    Screen.AddContact -> {
                        BackHandler(enabled = true) { screen = Screen.Contacts }
                        AddContactScreen(
                            onSaveClick = { name, phone ->
                                contactsViewModel.addContact(name, phone)
                                screen = Screen.Contacts
                            }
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
                            mapPoints = mapState.mapPoints,
                            center = mapState.center,
                            onLoadSampleClick = mapViewModel::loadSampleRoute
                        )
                    }
                }
            }
        }
    }
}
