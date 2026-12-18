package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.zoutiw.plaspam.auth.PasswordActionResult
import com.zoutiw.plaspam.auth.evaluatePasswordStrength
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamAmber
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald

/**
 * Full integrated in-app Create / Change Password screen inside Settings (ZERO popups or dialogs).
 * Backed directly by Firebase Auth `EmailAuthProvider` (`linkWithCredential` / `updatePassword`)
 * with live strength validation and inline Google re-authentication if required by Firebase.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountPasswordScreen(
    accountEmail: String,
    username: String,
    hasPasswordAuth: Boolean,
    onCreatePassword: (newPassword: String, confirmPassword: String, onResult: (PasswordActionResult) -> Unit) -> Unit,
    onChangePassword: (currentPassword: String, newPassword: String, confirmPassword: String, onResult: (PasswordActionResult) -> Unit) -> Unit,
    onReauthenticateWithGoogleIdToken: (idToken: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onOpenAccountRecovery: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrentPassword by remember { mutableStateOf(false) }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    var isSubmitting by remember { mutableStateOf(false) }
    var isReauthenticating by remember { mutableStateOf(false) }
    var requiresRecentLogin by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    val strength = remember(newPassword) { evaluatePasswordStrength(newPassword) }
    val animatedStrength by animateFloatAsState(
        targetValue = if (newPassword.isEmpty()) 0f else strength.progressFraction,
        label = "password_strength_progress"
    )
    val strengthColor = when {
        strength.satisfiedRulesCount <= 2 -> MaterialTheme.colorScheme.error
        strength.satisfiedRulesCount == 3 -> PlaspamAmber
        else -> PlaspamEmerald
    }
    val passwordsMatch = confirmPassword.isNotEmpty() && newPassword == confirmPassword
    val canSubmit = !isSubmitting &&
        !isReauthenticating &&
        strength.isAcceptable &&
        passwordsMatch &&
        (!hasPasswordAuth || currentPassword.isNotBlank())

    val cardBg = if (isDark) Color(0xFF0F172A) else MaterialTheme.colorScheme.surface
    val cardBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.35f)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("account_password_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (hasPasswordAuth) "Chanje Modpas Kont lan" else "Kreye Modpas Kont lan",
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
                            .testTag("account_password_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retounen nan Paramèt",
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
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasPasswordAuth) PlaspamEmerald.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (hasPasswordAuth) Icons.Default.Shield else Icons.Default.Key,
                                contentDescription = null,
                                tint = if (hasPasswordAuth) PlaspamEmerald else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (hasPasswordAuth) "Pwoteksyon pa modpas aktive" else "Kreye yon modpas pou kont ou",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = accountEmail.ifBlank { "Imèl kont ou a" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (username.isNotBlank()) {
                                Text(
                                    text = "@${username.removePrefix("@")}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                AccountSecuritySuccessBanner(
                    message = successMessage,
                    isDark = isDark,
                    tag = "account_password_success_banner"
                )
                AccountSecurityErrorBanner(
                    message = errorMessage,
                    tag = "account_password_error_banner"
                )
                AccountPasswordReauthCard(
                    visible = requiresRecentLogin,
                    isDark = isDark,
                    isReauthenticating = isReauthenticating,
                    credentialManager = credentialManager,
                    coroutineScope = coroutineScope,
                    onSetReauthenticating = { isReauthenticating = it },
                    onError = { errorMessage = it },
                    onReauthSuccess = { requiresRecentLogin = false },
                    onReauthenticateWithGoogleIdToken = onReauthenticateWithGoogleIdToken
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (hasPasswordAuth) {
                            OutlinedTextField(
                                value = currentPassword,
                                onValueChange = {
                                    currentPassword = it
                                    errorMessage = null
                                },
                                label = { Text("Modpas aktyèl ou a") },
                                singleLine = true,
                                visualTransformation = if (showCurrentPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                trailingIcon = {
                                    IconButton(onClick = { showCurrentPassword = !showCurrentPassword }) {
                                        Icon(
                                            imageVector = if (showCurrentPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = if (showCurrentPassword) "Kache modpas" else "Montre modpas"
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_current_password_input")
                            )
                        }

                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text(if (hasPasswordAuth) "Nouvo modpas" else "Modpas ou vle kreye a") },
                            singleLine = true,
                            visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                    Icon(
                                        imageVector = if (showNewPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showNewPassword) "Kache modpas" else "Montre modpas"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_new_password_input")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Fòs modpas la",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (newPassword.isEmpty()) "—" else strength.strengthLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (newPassword.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else strengthColor,
                                    modifier = Modifier.testTag("account_password_strength_label")
                                )
                            }
                            LinearProgressIndicator(
                                progress = { animatedStrength },
                                color = strengthColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            PasswordRuleRow(label = "Omwen 8 karaktè", satisfied = strength.hasMinLength)
                            PasswordRuleRow(label = "Omwen yon lèt miniskil (a-z)", satisfied = strength.hasLowercase)
                            PasswordRuleRow(label = "Yon lèt majiskil (A-Z) oswa yon chif (0-9)", satisfied = strength.hasUppercase || strength.hasDigit)
                            PasswordRuleRow(label = "Karaktè espesyal rekòmande (!@#\$%)", satisfied = strength.hasSpecialChar)
                        }

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                errorMessage = null
                            },
                            label = { Text("Konfime nouvo modpas la") },
                            singleLine = true,
                            isError = confirmPassword.isNotEmpty() && !passwordsMatch,
                            supportingText = {
                                if (confirmPassword.isNotEmpty() && !passwordsMatch) {
                                    Text("De modpas yo pa koresponn.")
                                }
                            },
                            visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                    Icon(
                                        imageVector = if (showConfirmPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showConfirmPassword) "Kache modpas" else "Montre modpas"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_confirm_password_input")
                        )

                        Button(
                            onClick = {
                                if (!canSubmit) return@Button
                                isSubmitting = true
                                errorMessage = null
                                successMessage = null
                                val handleResult: (PasswordActionResult) -> Unit = { res ->
                                    isSubmitting = false
                                    when (res) {
                                        is PasswordActionResult.Success -> {
                                            requiresRecentLogin = false
                                            currentPassword = ""
                                            newPassword = ""
                                            confirmPassword = ""
                                            successMessage = res.message
                                            Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                                        }
                                        PasswordActionResult.RequiresRecentLogin -> {
                                            requiresRecentLogin = true
                                        }
                                        is PasswordActionResult.Error -> {
                                            errorMessage = res.message
                                        }
                                    }
                                }
                                if (hasPasswordAuth) {
                                    onChangePassword(currentPassword, newPassword, confirmPassword, handleResult)
                                } else {
                                    onCreatePassword(newPassword, confirmPassword, handleResult)
                                }
                            },
                            enabled = canSubmit,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("account_password_submit_btn")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ap anrejistre...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (hasPasswordAuth) "Mete modpas la ajou" else "Kreye modpas kont lan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onOpenAccountRecovery,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("account_password_open_recovery_btn")
                ) {
                    Text(
                        text = "Jere rekiperasyon kont lan (Imèl ak @username)",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
