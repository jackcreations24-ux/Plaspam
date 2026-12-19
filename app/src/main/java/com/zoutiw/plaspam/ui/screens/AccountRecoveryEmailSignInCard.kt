package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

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
