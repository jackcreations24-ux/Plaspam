package com.zoutiw.plaspam.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.auth.AccountRecoveryLookupResult
import com.zoutiw.plaspam.data.remote.CloudRecoveryHandle
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme

/**
 * Full integrated Account Recovery page supporting BOTH:
 * - Unauthenticated recovery from AuthScreen via Email OR `@username` (plus optional Email+Password sign-in)
 * - Authenticated recovery management inside Settings (shows linked email & `@username` recovery handle + 1-tap reset email)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountRecoveryScreen(
    isAuthenticatedContext: Boolean,
    authenticatedEmail: String = "",
    authenticatedUsername: String = "",
    onInitiateRecovery: (emailOrUsername: String, onResult: (AccountRecoveryLookupResult) -> Unit) -> Unit,
    onSendRecoveryEmail: (email: String, onResult: (AccountRecoveryLookupResult) -> Unit) -> Unit,
    onSignInWithEmailPassword: ((email: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit)? = null,
    onContinueWithGoogle: (() -> Unit)? = null,
    onSyncRecoveryHandle: (() -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Rekiperasyon, 1 = Koneksyon Imèl + Modpas (unauth only)

    var recoveryInput by remember { mutableStateOf("") }
    var confirmEmailForUsername by remember { mutableStateOf("") }
    var matchedHandle by remember { mutableStateOf<CloudRecoveryHandle?>(null) }

    var signInEmail by remember { mutableStateOf("") }
    var signInPassword by remember { mutableStateOf("") }
    var showSignInPassword by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    LaunchedEffect(isAuthenticatedContext, authenticatedUsername) {
        if (isAuthenticatedContext && authenticatedUsername.isNotBlank()) {
            onSyncRecoveryHandle?.invoke()
        }
    }

    val cardBg = if (isDark) Color(0xFF0F172A) else MaterialTheme.colorScheme.surface
    val cardBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.35f)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("account_recovery_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isAuthenticatedContext) "Rekiperasyon Kont" else "Rekipere Kont Plaspam",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("account_recovery_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retounen",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!isAuthenticatedContext && onSignInWithEmailPassword != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF111827) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Rekipere kont", "Imèl & Modpas").forEachIndexed { index, label ->
                                val selected = activeTab == index
                                Surface(
                                    onClick = {
                                        activeTab = index
                                        errorMessage = null
                                        successMessage = null
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("recovery_tab_$index")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AccountSecuritySuccessBanner(
                    message = successMessage,
                    isDark = isDark,
                    tag = "account_recovery_success_banner"
                )
                AccountSecurityErrorBanner(
                    message = errorMessage,
                    tag = "account_recovery_error_banner"
                )

                if (isAuthenticatedContext) {
                    AuthenticatedRecoverySummaryCard(
                        authenticatedEmail = authenticatedEmail,
                        authenticatedUsername = authenticatedUsername,
                        isLoading = isLoading,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        onSendRecoveryEmail = onSendRecoveryEmail,
                        onSetLoading = { isLoading = it },
                        onError = { errorMessage = it },
                        onSuccess = { successMessage = it }
                    )
                } else if (activeTab == 0) {
                    UnauthenticatedRecoverySection(
                        recoveryInput = recoveryInput,
                        onRecoveryInputChange = { recoveryInput = it },
                        confirmEmailForUsername = confirmEmailForUsername,
                        onConfirmEmailChange = { confirmEmailForUsername = it },
                        matchedHandle = matchedHandle,
                        onMatchedHandleChange = { matchedHandle = it },
                        isLoading = isLoading,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        onInitiateRecovery = onInitiateRecovery,
                        onSendRecoveryEmail = onSendRecoveryEmail,
                        onContinueWithGoogle = onContinueWithGoogle,
                        onSetLoading = { isLoading = it },
                        onError = { errorMessage = it },
                        onSuccess = { successMessage = it }
                    )
                } else {
                    EmailPasswordSignInCard(
                        signInEmail = signInEmail,
                        onSignInEmailChange = { signInEmail = it },
                        signInPassword = signInPassword,
                        onSignInPasswordChange = { signInPassword = it },
                        showSignInPassword = showSignInPassword,
                        onToggleShowPassword = { showSignInPassword = !showSignInPassword },
                        isLoading = isLoading,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        onSignInWithEmailPassword = onSignInWithEmailPassword,
                        onSetLoading = { isLoading = it },
                        onError = { errorMessage = it }
                    )
                }
            }
        }
    }
}
