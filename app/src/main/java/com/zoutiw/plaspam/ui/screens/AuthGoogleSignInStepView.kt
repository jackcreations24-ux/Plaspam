package com.zoutiw.plaspam.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.auth.onGoogleSignInClicked
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.util.DeviceCountryDetector
import kotlinx.coroutines.launch

@Composable
internal fun PlaspamGoogleSignInStepView(
    state: AuthUiState,
    onBack: () -> Unit,
    onSelectCountry: (CountryDialCode) -> Unit,
    onDetectCountryWithLocation: (() -> Unit)?,
    onLocationPermissionDenied: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onGoogleSignInStarted: () -> Unit,
    onGoogleSignInEnded: () -> Unit,
    onOpenAccountRecovery: () -> Unit,
    authViewModel: AuthViewModel?,
    settingsManager: SettingsManager?
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val appSettings by (settingsManager?.settings ?: kotlinx.coroutines.flow.flowOf(null))
        .collectAsState(initial = null)
    var selectedLangCode by remember {
        mutableStateOf(
            appSettings?.language?.code
                ?: authViewModel?.getWelcomeLanguageCode()
                ?: "ht"
        )
    }
    LaunchedEffect(appSettings?.language?.code) {
        appSettings?.language?.code?.let { selectedLangCode = it }
    }
    val currentLanguage = remember(selectedLangCode) {
        APP_LANGUAGES.firstOrNull { it.code.equals(selectedLangCode, ignoreCase = true) }
            ?: APP_LANGUAGES.first()
    }

    var showLanguageSheet by remember { mutableStateOf(false) }
    var showCountryBottomSheet by remember { mutableStateOf(false) }
    var countryRequiredError by remember { mutableStateOf(false) }
    var showCountryRequiredDialog by remember { mutableStateOf(false) }

    var localCountryOverride by remember { mutableStateOf<CountryDialCode?>(null) }
    var localAutoDetected by remember { mutableStateOf(false) }
    var localDetecting by remember { mutableStateOf(false) }
    var localLocationNote by remember { mutableStateOf<String?>(null) }

    val effectiveCountry = state.optionalSelectedCountry ?: localCountryOverride
    val effectiveAutoDetected = if (onDetectCountryWithLocation != null) {
        state.isCountryAutoDetected
    } else {
        state.isCountryAutoDetected || localAutoDetected
    }
    val effectiveDetecting = state.isDetectingCountry || localDetecting
    val effectiveLocationMessage = state.countryLocationMessage ?: localLocationNote

    LaunchedEffect(effectiveCountry) {
        if (effectiveCountry != null) {
            countryRequiredError = false
            showCountryRequiredDialog = false
        }
    }

    fun runLocationDetection() {
        if (onDetectCountryWithLocation != null) {
            onDetectCountryWithLocation()
            return
        }
        coroutineScope.launch {
            localDetecting = true
            when (val result = DeviceCountryDetector.detectCountryFromDeviceLocation(context)) {
                is DeviceCountryDetector.DetectionResult.Detected -> {
                    localCountryOverride = result.country
                    localAutoDetected = true
                    localLocationNote = "Peyi ou detekte otomatikman: ${result.country.flagEmoji} ${result.country.name}"
                    countryRequiredError = false
                    showCountryRequiredDialog = false
                    onSelectCountry(result.country)
                }
                DeviceCountryDetector.DetectionResult.PermissionRequired -> {
                    localLocationNote = "Pèmèt lokalizasyon aparèy la pou detekte peyi w otomatikman, oswa chwazi l manyèlman."
                }
                DeviceCountryDetector.DetectionResult.Unavailable -> {
                    localLocationNote = "Nou pa t ka detekte peyi a otomatikman. Tanpri chwazi peyi ou manyèlman nan lis la."
                }
            }
            localDetecting = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runLocationDetection()
        } else {
            localAutoDetected = false
            localLocationNote = "Lokalizasyon pa aktive. Ou ka chwazi peyi ou manyèlman nan lis la."
            onLocationPermissionDenied()
        }
    }

    LaunchedEffect(Unit) {
        if (effectiveCountry == null && DeviceCountryDetector.hasCoarseLocationPermission(context)) {
            runLocationDetection()
        }
    }

    if (showLanguageSheet) {
        LanguagePickerBottomSheet(
            languages = APP_LANGUAGES,
            selectedLanguageCode = selectedLangCode,
            onSelectLanguage = { chosen ->
                selectedLangCode = chosen.code
                authViewModel?.setWelcomeLanguageCode(chosen.code)
                val matched = AppLanguage.entries.find { it.code.equals(chosen.code, ignoreCase = true) }
                    ?: AppLanguage.KREYOL
                settingsManager?.setLanguage(matched)
                showLanguageSheet = false
            },
            onDismiss = { showLanguageSheet = false }
        )
    }

    if (showCountryRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showCountryRequiredDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Chwazi peyi ou",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Tanpri chwazi peyi ou anvan ou kontinye ak Google. Ou ka chwazi l nan lis la oswa pèmèt lokalizasyon pou nou detekte l otomatikman.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCountryRequiredDialog = false
                        showCountryBottomSheet = true
                    },
                    modifier = Modifier.testTag("country_required_pick_btn")
                ) {
                    Text("Chwazi peyi", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCountryRequiredDialog = false
                        if (DeviceCountryDetector.hasCoarseLocationPermission(context)) {
                            runLocationDetection()
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    modifier = Modifier.testTag("country_required_detect_btn")
                ) {
                    Text("Detekte otomatikman", fontWeight = FontWeight.SemiBold)
                }
            },
            modifier = Modifier.testTag("country_required_dialog")
        )
    }

    if (showCountryBottomSheet) {
        CountryPickerBottomSheet(
            countries = SUPPORTED_COUNTRIES,
            selectedCountry = effectiveCountry,
            onSelectCountry = { country ->
                localCountryOverride = country
                localAutoDetected = false
                localLocationNote = null
                countryRequiredError = false
                showCountryRequiredDialog = false
                onSelectCountry(country)
                showCountryBottomSheet = false
            },
            onDismiss = { showCountryBottomSheet = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("plaspam_sign_in_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("sign_in_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retounen",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                com.zoutiw.plaspam.ui.theme.PlaspamBrandWordmark(fontSize = 20.sp)
            }

            Surface(
                onClick = { showLanguageSheet = true },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("auth_language_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Chanje lang",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = currentLanguage.label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        com.zoutiw.plaspam.ui.theme.PlaspamLogoMark(
            size = 76.dp,
            withNeutralBadge = true,
            contentDescription = "PLASPAM — Espas pa mwen",
            modifier = Modifier.testTag("auth_signin_brand_logo")
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Konekte sou Plaspam",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Konekte rapid epi an sekirite ak kont Google ou pou jwenn kominote w la.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        AuthCountrySelectorCard(
            effectiveCountry = effectiveCountry,
            effectiveAutoDetected = effectiveAutoDetected,
            effectiveDetecting = effectiveDetecting,
            effectiveLocationMessage = effectiveLocationMessage,
            countryRequiredError = countryRequiredError,
            onOpenCountryPicker = {
                countryRequiredError = false
                showCountryBottomSheet = true
            },
            onRequestLocationDetection = {
                if (DeviceCountryDetector.hasCoarseLocationPermission(context)) {
                    runLocationDetection()
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        AuthGoogleContinueButton(
            isGoogleLoading = state.isGoogleLoading,
            isLoading = state.isLoading,
            onClick = {
                if (!state.isGoogleLoading && !state.isLoading) {
                    if (effectiveCountry == null) {
                        countryRequiredError = true
                        showCountryRequiredDialog = true
                        return@AuthGoogleContinueButton
                    }
                    onGoogleSignInStarted()
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            onGoogleSignInEnded()
                            onAuthSuccess()
                        },
                        onAuthError = { errorMsg ->
                            onGoogleSignInEnded()
                            onAuthError(errorMsg)
                        },
                        scope = coroutineScope,
                        onAuthCancelled = {
                            onGoogleSignInEnded()
                        }
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(
            onClick = onOpenAccountRecovery,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("open_account_recovery_btn")
        ) {
            Text(
                text = "Ou pèdi aksè nan kont ou? Rekipere ak imèl oswa @username",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
