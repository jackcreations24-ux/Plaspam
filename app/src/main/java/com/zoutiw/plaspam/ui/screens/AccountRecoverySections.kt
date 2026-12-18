package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.zoutiw.plaspam.auth.AccountRecoveryLookupResult
import com.zoutiw.plaspam.data.remote.CloudRecoveryHandle
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald

@Composable
internal fun AuthenticatedRecoverySummaryCard(
    authenticatedEmail: String,
    authenticatedUsername: String,
    isLoading: Boolean,
    cardBg: Color,
    cardBorder: Color,
    onSendRecoveryEmail: (email: String, onResult: (AccountRecoveryLookupResult) -> Unit) -> Unit,
    onSetLoading: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    onSuccess: (String?) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rekiperasyon aktif sou kont ou",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ou ka rekipere kont ou nenpòt lè avèk imèl ou oswa @username ou.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = cardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Imèl rekiperasyon",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = authenticatedEmail.ifBlank { "Pa konfigire" },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AlternateEmail,
                    contentDescription = null,
                    tint = PlaspamEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Non itilizatè rekiperasyon",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (authenticatedUsername.isNotBlank()) {
                            "@${authenticatedUsername.removePrefix("@")} • Senkronize ak endis pwoteje"
                        } else {
                            "Pa konfigire"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Button(
                onClick = {
                    if (isLoading || authenticatedEmail.isBlank()) return@Button
                    onSetLoading(true)
                    onError(null)
                    onSuccess(null)
                    onSendRecoveryEmail(authenticatedEmail) { result ->
                        onSetLoading(false)
                        when (result) {
                            is AccountRecoveryLookupResult.ResetEmailSent -> onSuccess(result.message)
                            is AccountRecoveryLookupResult.Error -> onError(result.message)
                            else -> Unit
                        }
                    }
                },
                enabled = !isLoading && authenticatedEmail.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_send_recovery_email_btn")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Voye lyen reyinisyalizasyon nan imèl mwen", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun UnauthenticatedRecoverySection(
    recoveryInput: String,
    onRecoveryInputChange: (String) -> Unit,
    confirmEmailForUsername: String,
    onConfirmEmailChange: (String) -> Unit,
    matchedHandle: CloudRecoveryHandle?,
    onMatchedHandleChange: (CloudRecoveryHandle?) -> Unit,
    isLoading: Boolean,
    cardBg: Color,
    cardBorder: Color,
    onInitiateRecovery: (emailOrUsername: String, onResult: (AccountRecoveryLookupResult) -> Unit) -> Unit,
    onSendRecoveryEmail: (email: String, onResult: (AccountRecoveryLookupResult) -> Unit) -> Unit,
    onContinueWithGoogle: (() -> Unit)?,
    onSetLoading: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    onSuccess: (String?) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Jwenn kont ou ak imèl oswa @username",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Antre adrès imèl ou pou resevwa yon lyen rekiperasyon dirèkteman, oswa antre @username ou pou idantifye imèl ki lye ak kont ou a.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = recoveryInput,
                onValueChange = {
                    onRecoveryInputChange(it)
                    onError(null)
                    onSuccess(null)
                },
                label = { Text("Adrès imèl oswa @username") },
                placeholder = { Text("egz: non@gmail.com oswa @jean_ht") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recovery_identifier_input")
            )

            Button(
                onClick = {
                    if (isLoading || recoveryInput.isBlank()) return@Button
                    onSetLoading(true)
                    onError(null)
                    onSuccess(null)
                    onMatchedHandleChange(null)
                    onInitiateRecovery(recoveryInput) { result ->
                        onSetLoading(false)
                        when (result) {
                            is AccountRecoveryLookupResult.ResetEmailSent -> onSuccess(result.message)
                            is AccountRecoveryLookupResult.UsernameHandleFound -> onMatchedHandleChange(result.handle)
                            is AccountRecoveryLookupResult.NotFound -> onError(result.message)
                            is AccountRecoveryLookupResult.Error -> onError(result.message)
                        }
                    }
                },
                enabled = !isLoading && recoveryInput.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("recovery_submit_btn")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Kontinye rekiperasyon an", fontWeight = FontWeight.Bold)
            }
        }
    }

    AnimatedVisibility(visible = matchedHandle != null) {
        if (matchedHandle != null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recovery_username_found_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Kont @${matchedHandle.normalizedUsername} jwenn",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Imèl rekiperasyon ki asosye ak kont sa a: ${matchedHandle.maskedEmailHint}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    val methodsLabel = buildList {
                        if (matchedHandle.hasGoogleAuth) add("Google")
                        if (matchedHandle.hasPasswordAuth) add("Modpas Plaspam")
                    }.joinToString(" • ").ifBlank { "Google" }
                    Text(
                        text = "Metòd koneksyon aktif: $methodsLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = confirmEmailForUsername,
                        onValueChange = {
                            onConfirmEmailChange(it)
                            onError(null)
                        },
                        label = { Text("Konfime imèl konplè w la pou resevwa lyen an") },
                        placeholder = { Text(matchedHandle.maskedEmailHint) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recovery_confirm_email_input")
                    )

                    Button(
                        onClick = {
                            if (isLoading || confirmEmailForUsername.isBlank()) return@Button
                            onSetLoading(true)
                            onError(null)
                            onSuccess(null)
                            onSendRecoveryEmail(confirmEmailForUsername) { res ->
                                onSetLoading(false)
                                when (res) {
                                    is AccountRecoveryLookupResult.ResetEmailSent -> onSuccess(res.message)
                                    is AccountRecoveryLookupResult.Error -> onError(res.message)
                                    else -> Unit
                                }
                            }
                        },
                        enabled = !isLoading && confirmEmailForUsername.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("recovery_send_reset_after_username_btn")
                    ) {
                        Text("Voye lyen rekiperasyon nan imèl sa a", fontWeight = FontWeight.Bold)
                    }

                    if (onContinueWithGoogle != null) {
                        OutlinedButton(
                            onClick = onContinueWithGoogle,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("recovery_continue_google_btn")
                        ) {
                            Text("Oswa rekonekte dirèkteman ak Google", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun EmailPasswordSignInCard(
    signInEmail: String,
    onSignInEmailChange: (String) -> Unit,
    signInPassword: String,
    onSignInPasswordChange: (String) -> Unit,
    showSignInPassword: Boolean,
    onToggleShowPassword: () -> Unit,
    isLoading: Boolean,
    cardBg: Color,
    cardBorder: Color,
    onSignInWithEmailPassword: ((email: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit)?,
    onSetLoading: (Boolean) -> Unit,
    onError: (String?) -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Konekte ak Imèl ak Modpas",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Si ou te deja kreye yon modpas nan Paramèt Plaspam ou a, ou ka konekte dirèkteman isit la.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = signInEmail,
                onValueChange = {
                    onSignInEmailChange(it)
                    onError(null)
                },
                label = { Text("Adrès imèl") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recovery_signin_email_input")
            )
            OutlinedTextField(
                value = signInPassword,
                onValueChange = {
                    onSignInPasswordChange(it)
                    onError(null)
                },
                label = { Text("Modpas") },
                singleLine = true,
                visualTransformation = if (showSignInPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = onToggleShowPassword) {
                        Icon(
                            imageVector = if (showSignInPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showSignInPassword) "Kache modpas" else "Montre modpas"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recovery_signin_password_input")
            )
            Button(
                onClick = {
                    if (isLoading || signInEmail.isBlank() || signInPassword.isBlank()) return@Button
                    onSetLoading(true)
                    onError(null)
                    onSignInWithEmailPassword?.invoke(signInEmail, signInPassword) { res ->
                        onSetLoading(false)
                        res.onFailure { err ->
                            onError(err.localizedMessage ?: "Koneksyon echwe. Verifye imèl ou ak modpas ou.")
                        }.onSuccess {
                            Toast.makeText(context, "Koneksyon reyisi!", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                enabled = !isLoading && signInEmail.isNotBlank() && signInPassword.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("recovery_signin_submit_btn")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Konekte nan kont mwen", fontWeight = FontWeight.Bold)
            }
        }
    }
}
