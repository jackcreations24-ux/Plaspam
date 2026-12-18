package com.zoutiw.plaspam

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.fragment.app.FragmentActivity
import com.zoutiw.plaspam.data.model.ThemeMode
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import com.zoutiw.plaspam.util.PlaspamDeepLinkTarget
import com.zoutiw.plaspam.util.PlaspamShareLinks

class MainActivity : FragmentActivity() {
    private var pendingDeepLinkConversationId by mutableStateOf<String?>(null)
    private var pendingDeepLinkTarget by mutableStateOf<PlaspamDeepLinkTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Plaspam)
        super.onCreate(savedInstanceState)
        pendingDeepLinkConversationId = intent?.getStringExtra("extra_open_conversation_id")
            ?.takeIf { it.isNotBlank() }
        pendingDeepLinkTarget = PlaspamShareLinks.parseDeepLink(intent?.data)
        (application as? PlaspamApplication)?.ensureFirebaseInitialized()
            ?: runCatching { com.google.firebase.FirebaseApp.initializeApp(applicationContext) }
        runCatching {
            enableEdgeToEdge()
        }.onFailure { t ->
            android.util.Log.w("MainActivity", "enableEdgeToEdge failed", t)
        }
        setContent {
            val context = applicationContext
            val settingsManager = remember { SettingsManager.getInstance(context) }
            val settings by settingsManager.settings.collectAsState()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            val currentDensity = LocalDensity.current
            val customDensity = remember(currentDensity, settings.textScale) {
                val safeDensity = currentDensity.density.takeIf { it.isFinite() && it > 0f } ?: 1f
                val safeFontScale = (currentDensity.fontScale * settings.textScale.scale)
                    .takeIf { it.isFinite() && it > 0f }
                    ?.coerceIn(0.75f, 2.0f) ?: 1f
                Density(density = safeDensity, fontScale = safeFontScale)
            }

            CompositionLocalProvider(
                LocalDensity provides customDensity,
                LocalAppLanguage provides settings.language
            ) {
                PlaspamTheme(darkTheme = isDarkTheme) {
                    PlaspamMainApp(
                        activity = this,
                        isDarkTheme = isDarkTheme,
                        settingsManager = settingsManager,
                        appSettings = settings,
                        pendingDeepLinkConversationId = pendingDeepLinkConversationId,
                        onConsumeDeepLinkConversation = { pendingDeepLinkConversationId = null },
                        pendingDeepLinkTarget = pendingDeepLinkTarget,
                        onConsumeDeepLinkTarget = { pendingDeepLinkTarget = null },
                        onToggleDarkTheme = {
                            val newMode = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                            settingsManager.setThemeMode(newMode)
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra("extra_open_conversation_id")
            ?.takeIf { it.isNotBlank() }
            ?.let { convId ->
                pendingDeepLinkConversationId = convId
            }
        PlaspamShareLinks.parseDeepLink(intent.data)?.let { target ->
            pendingDeepLinkTarget = target
        }
    }
}
