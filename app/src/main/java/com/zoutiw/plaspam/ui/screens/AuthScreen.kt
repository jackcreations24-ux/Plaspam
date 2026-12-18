package com.zoutiw.plaspam.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.auth.attemptAutoSignIn
import com.zoutiw.plaspam.data.settings.SettingsManager

@Composable
fun AuthScreen(
    state: AuthUiState,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onUnlockBiometric: () -> Unit,
    authViewModel: AuthViewModel? = null,
    activity: Activity? = null,
    settingsManager: SettingsManager? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val canNavigateBack = state.step in setOf(
        AuthStep.SIGN_IN,
        AuthStep.ACCOUNT_RECOVERY,
        AuthStep.PROFILE_SETUP
    )
    BackHandler(enabled = canNavigateBack && !state.isSessionLockedLocally) {
        authViewModel?.navigateBackInAuthFlow()
    }

    LaunchedEffect(Unit) {
        if (!state.isSessionLockedLocally && (state.step == AuthStep.WELCOME || state.step == AuthStep.SIGN_IN)) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {},
                scope = coroutineScope
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("auth_form_card")
    ) {
        if (state.isSessionLockedLocally) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                BiometricLockedView(onUnlockBiometric = onUnlockBiometric)
            }
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = true)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(160))
                    },
                    label = "auth_step_transition",
                    modifier = Modifier.fillMaxSize()
                ) { currentStep ->
                    when (currentStep) {
                        AuthStep.LOADING -> AuthLoadingStepView(
                            onFallbackAction = {
                                authViewModel?.navigateBackInAuthFlow()
                                    ?: onAuthError("Tanpri rekonekte pou w kontinye.")
                            }
                        )
                        AuthStep.WELCOME -> WelcomeStepView(
                            isLoading = state.isLoading,
                            onContinueToSignIn = { authViewModel?.proceedFromWelcomeToSignIn() },
                            settingsManager = settingsManager
                        )
                        AuthStep.SIGN_IN -> PlaspamGoogleSignInStepView(
                            state = state,
                            onBack = { authViewModel?.navigateBackInAuthFlow() },
                            onSelectCountry = { authViewModel?.selectCountry(it) },
                            onDetectCountryWithLocation = authViewModel?.let { vm ->
                                { vm.detectCountryFromDeviceLocation(context) }
                            },
                            onLocationPermissionDenied = { authViewModel?.onLocationPermissionDenied() },
                            onAuthSuccess = onAuthSuccess,
                            onAuthError = onAuthError,
                            onGoogleSignInStarted = { authViewModel?.setGoogleLoading(true) },
                            onGoogleSignInEnded = { authViewModel?.setGoogleLoading(false) },
                            onOpenAccountRecovery = { authViewModel?.startAccountRecoveryFlow() },
                            authViewModel = authViewModel,
                            settingsManager = settingsManager
                        )
                        AuthStep.ACCOUNT_RECOVERY -> AccountRecoveryScreen(
                            isAuthenticatedContext = false,
                            onInitiateRecovery = { identifier, onResult ->
                                authViewModel?.initiateAccountRecovery(identifier, onResult)
                            },
                            onSendRecoveryEmail = { email, onResult ->
                                authViewModel?.sendRecoveryEmail(email, onResult)
                            },
                            onSignInWithEmailPassword = { email, password, onResult ->
                                authViewModel?.signInWithEmailPassword(email, password) { res ->
                                    if (res.isSuccess) {
                                        onAuthSuccess()
                                    }
                                    onResult(res)
                                }
                            },
                            onContinueWithGoogle = { authViewModel?.navigateBackInAuthFlow() },
                            onBack = { authViewModel?.navigateBackInAuthFlow() }
                        )
                        AuthStep.USERNAME_SETUP -> UsernameSetupStepView(
                            state = state,
                            onUsernameChanged = { authViewModel?.onUsernameInputChanged(it) },
                            onSubmitUsername = { authViewModel?.submitUniqueUsername() },
                            onLogout = { authViewModel?.logout(context) }
                        )
                        AuthStep.PROFILE_SETUP -> ProfileSetupStepView(
                            state = state,
                            onBack = { authViewModel?.navigateBackInAuthFlow() },
                            onDisplayNameChanged = { authViewModel?.onDisplayNameChanged(it) },
                            onBioChanged = { authViewModel?.onBioInputChanged(it) },
                            onPhotoSelected = { authViewModel?.onProfilePhotoSelected(it) },
                            onSubmitProfile = { authViewModel?.submitProfileSetup() }
                        )
                        AuthStep.ACCOUNT_RESTRICTED -> AccountRestrictedStepView(
                            state = state,
                            onLogout = { authViewModel?.logout(context) }
                        )
                        AuthStep.AUTHENTICATED -> AuthLoadingStepView()
                    }
                }
            }

            AnimatedVisibility(visible = !state.infoMessage.isNullOrBlank()) {
                Text(
                    text = state.infoMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("auth_info_banner")
                )
            }

            AnimatedVisibility(visible = !state.errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("auth_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Erè",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = state.errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.testTag("auth_error_text")
                        )
                    }
                }
            }
        }
    }
}
