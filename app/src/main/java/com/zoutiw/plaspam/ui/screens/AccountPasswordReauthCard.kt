package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.ui.theme.PlaspamAmber
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun AccountSecuritySuccessBanner(
    message: String?,
    isDark: Boolean,
    tag: String
) {
    AnimatedVisibility(visible = !message.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PlaspamEmerald.copy(alpha = if (isDark) 0.18f else 0.12f),
            border = BorderStroke(1.dp, PlaspamEmerald.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PlaspamEmerald,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
internal fun AccountSecurityErrorBanner(
    message: String?,
    tag: String
) {
    AnimatedVisibility(visible = !message.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
internal fun AccountPasswordReauthCard(
    visible: Boolean,
    isDark: Boolean,
    isReauthenticating: Boolean,
    credentialManager: CredentialManager?,
    coroutineScope: CoroutineScope,
    onSetReauthenticating: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    onReauthSuccess: () -> Unit,
    onReauthenticateWithGoogleIdToken: (idToken: String, onResult: (Result<Unit>) -> Unit) -> Unit
) {
    val context = LocalContext.current
    AnimatedVisibility(visible = visible) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PlaspamAmber.copy(alpha = if (isDark) 0.16f else 0.12f),
            border = BorderStroke(1.dp, PlaspamAmber.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("account_password_reauth_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Konfimasyon sekirite nesesè",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pou pwoteje kont ou, Firebase mande yon konfimasyon Google resan anvan ou lye oswa chanje modpas la.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        if (isReauthenticating) return@OutlinedButton
                        onSetReauthenticating(true)
                        onError(null)
                        coroutineScope.launch {
                            try {
                                val webClientId = context.getString(R.string.default_web_client_id)
                                val option = GetSignInWithGoogleOption.Builder(webClientId).build()
                                val request = GetCredentialRequest.Builder()
                                    .addCredentialOption(option)
                                    .build()
                                val cm = credentialManager
                                if (cm == null) {
                                    onSetReauthenticating(false)
                                    onError("Sèvis Google Sign-In pa disponib sou aparèy sa a.")
                                    return@launch
                                }
                                val response = cm.getCredential(context, request)
                                val credential = response.credential
                                if (credential is CustomCredential &&
                                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                ) {
                                    val googleToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                                    onReauthenticateWithGoogleIdToken(googleToken) { res ->
                                        onSetReauthenticating(false)
                                        if (res.isSuccess) {
                                            onReauthSuccess()
                                            Toast.makeText(
                                                context,
                                                "Sesyon konfime! Kounye a peze bouton an pou anrejistre modpas la.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            onError("Konfimasyon Google echwe. Tanpri eseye ankò.")
                                        }
                                    }
                                } else {
                                    onSetReauthenticating(false)
                                    onError("Kalite kredennsyèl Google sa a pa sipòte.")
                                }
                            } catch (_: Exception) {
                                onSetReauthenticating(false)
                                onError("Konfimasyon anile oswa echwe. Tanpri eseye ankò.")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("account_password_google_reauth_btn")
                ) {
                    if (isReauthenticating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Konfime sesyon an ak Google", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun PasswordRuleRow(
    label: String,
    satisfied: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (satisfied) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (satisfied) PlaspamEmerald else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
            color = if (satisfied) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
