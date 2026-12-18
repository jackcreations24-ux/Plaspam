package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.ui.theme.PlaspamRose

@Composable
internal fun BiometricLockedView(onUnlockBiometric: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(24.dp)
            .testTag("session_locked_card"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        com.zoutiw.plaspam.ui.theme.PlaspamBrandWordmark(
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "Biyometrik",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Sesyon Lokal Fèmen",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Sèvi ak anprent oswa rekonesans vizaj ou pou re-antre nan Plaspam.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onUnlockBiometric,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("biometric_unlock_btn"),
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Debloke ak Biyometrik", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun AuthLoadingStepView(
    onFallbackAction: (() -> Unit)? = null
) {
    var showRecovery by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(6_000L)
        showRecovery = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("auth_loading_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            com.zoutiw.plaspam.ui.theme.PlaspamLogoMark(
                size = 76.dp,
                withNeutralBadge = true,
                contentDescription = "PLASPAM",
                modifier = Modifier.testTag("auth_loading_brand_logo")
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "PLASPAM",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Espas pa mwen",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(20.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "N ap verifye sesyon sekirite Plaspam ou...",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (showRecovery && onFallbackAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                OutlinedButton(
                    onClick = onFallbackAction,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Kontinye oswa Retounen", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
internal fun AccountRestrictedStepView(
    state: AuthUiState,
    onLogout: () -> Unit
) {
    val statusTitle = when (state.accountStatus) {
        AccountStatus.SUSPENDED -> "Kont Sispann Tanporèman"
        AccountStatus.BANNED -> "Kont Bloke Pèmanan"
        AccountStatus.UNDER_REVIEW -> "Kont Anba Verifikasyon Sekirite"
        AccountStatus.ACTIVE -> "Kont Aktif"
    }
    val statusDescription = when (state.accountStatus) {
        AccountStatus.SUSPENDED ->
            "Kont Plaspam ou a sispann pa ekip moderasyon an. Ou pa ka pibliye oswa voye mesaj pandan peryòd sispansyon an."
        AccountStatus.BANNED ->
            "Kont sa a bloke pou vyolasyon kondisyon sekirite Plaspam yo."
        AccountStatus.UNDER_REVIEW ->
            "Ekip sekirite Plaspam la ap verifye kont ou an. Aksè konplè ap retabli apre verifikasyon an."
        AccountStatus.ACTIVE -> ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp)
            .testTag("account_restricted_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(PlaspamRose.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Block,
                contentDescription = null,
                tint = PlaspamRose,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = statusTitle,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = PlaspamRose,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = statusDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = PlaspamRose),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("restricted_logout_btn")
        ) {
            Text("Dekonekte Sesyon an", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onError)
        }
    }
}
