package com.zoutiw.plaspam.data.local

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

internal object ChatAndroidNotificationBridge {

    fun syncConversationMuteWithPhoneSettings(
        context: Context,
        conversationId: String,
        conversationTitle: String = "Konvèsasyon Plaspam",
        defaultMuted: Boolean = false
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        var currentConfig = ChatNotificationMuteStoreDelegate.getConversationMuteConfig(context, key, defaultMuted)
        val channelId = ChatNotificationMuteStoreDelegate.getChannelIdForConversation(key)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        var isChannelBlockedInSystem = false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
            val existingChannel = try {
                notificationManager.getNotificationChannel(channelId)
            } catch (_: Exception) {
                null
            }

            if (existingChannel == null) {
                syncAndroidNotificationChannel(context, key, conversationTitle, currentConfig)
            } else {
                val channelImportance = existingChannel.importance
                val channelSound = existingChannel.sound
                val channelVibrate = existingChannel.shouldVibrate()
                isChannelBlockedInSystem = channelImportance == NotificationManager.IMPORTANCE_NONE

                val channelIsSilentInOs =
                    channelImportance == NotificationManager.IMPORTANCE_NONE ||
                        channelImportance <= NotificationManager.IMPORTANCE_LOW ||
                        channelSound == null

                val prefsInitialized = ChatNotificationMuteStoreDelegate.isMutePrefsInitialized(context, key)

                if (prefsInitialized && isChannelBlockedInSystem && !currentConfig.isCurrentlyActive()) {
                    currentConfig = ConversationMuteConfig(
                        isMuted = true,
                        muteUntilTimestamp = -1L,
                        durationCode = "ALWAYS",
                        showSilentVisualNotification = false,
                        vibrateEnabled = channelVibrate
                    )
                    ChatNotificationMuteStoreDelegate.persistMuteConfigInternal(context, key, currentConfig)
                } else if (prefsInitialized && !channelIsSilentInOs && currentConfig.isCurrentlyActive()) {
                    syncAndroidNotificationChannel(context, key, conversationTitle, currentConfig)
                }
            }
        }

        val syncState = getPhoneNotificationSyncState(
            context = context,
            conversationId = key,
            conversationTitle = conversationTitle,
            defaultMuted = defaultMuted
        )
        return currentConfig to syncState
    }

    fun getPhoneNotificationSyncState(
        context: Context,
        conversationId: String,
        conversationTitle: String = "Konvèsasyon Plaspam",
        defaultMuted: Boolean = false
    ): PhoneNotificationSyncState {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val config = ChatNotificationMuteStoreDelegate.getConversationMuteConfig(context, key, defaultMuted)
        val isConvMuted = config.isCurrentlyActive()
        val channelId = ChatNotificationMuteStoreDelegate.getChannelIdForConversation(key)

        val appNotificationsEnabled = try {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        } catch (_: Exception) {
            true
        }

        val postNotifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMode = try {
            audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        } catch (_: Exception) {
            AudioManager.RINGER_MODE_NORMAL
        }
        val ringerLabel = when (ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Mòd Silans telefòn"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrasyon sèlman"
            else -> "Son aktif"
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val isDndActive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && notificationManager != null) {
            try {
                val filter = notificationManager.currentInterruptionFilter
                filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
                    filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }

        var isChannelBlocked = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
            try {
                val ch = notificationManager.getNotificationChannel(channelId)
                if (ch != null) {
                    isChannelBlocked = ch.importance == NotificationManager.IMPORTANCE_NONE
                }
            } catch (_: Exception) {}
        }

        val effectiveMuted = isConvMuted ||
            isChannelBlocked ||
            !appNotificationsEnabled ||
            isDndActive ||
            ringerMode == AudioManager.RINGER_MODE_SILENT

        val summary = when {
            !appNotificationsEnabled -> "Notifikasyon bloke nan paramèt telefòn nan"
            isDndActive -> "Mòd 'Pa Deranje' (DND) telefòn nan aktif"
            isChannelBlocked -> "Kanal chat la bloke nan paramèt Android"
            isConvMuted -> "${config.formattedStatusLabel()} • Senkronize ak Android"
            ringerMode == AudioManager.RINGER_MODE_SILENT -> "Telefòn nan sou mòd Silans • Son koupe"
            ringerMode == AudioManager.RINGER_MODE_VIBRATE -> "Telefòn nan sou mòd Vibrasyon • Senkronize"
            else -> "Notifikasyon & son aktif • Senkronize ak telefòn"
        }

        return PhoneNotificationSyncState(
            appNotificationsEnabled = appNotificationsEnabled,
            postNotificationsPermissionGranted = postNotifGranted,
            phoneRingerMode = ringerMode,
            phoneRingerLabel = ringerLabel,
            isDoNotDisturbActive = isDndActive,
            channelId = channelId,
            isChannelBlockedInSystem = isChannelBlocked,
            isConversationMuted = isConvMuted,
            effectiveMuted = effectiveMuted,
            syncSummaryLabel = summary
        )
    }

    fun openSystemNotificationSettingsForConversation(
        context: Context,
        conversationId: String,
        conversationTitle: String
    ) {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val config = ChatNotificationMuteStoreDelegate.getConversationMuteConfig(context, key)
        syncAndroidNotificationChannel(context, key, conversationTitle, config)
        val channelId = ChatNotificationMuteStoreDelegate.getChannelIdForConversation(key)

        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } else {
                    Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {}
        }
    }

    fun dispatchIncomingChatNotificationIfAllowed(
        context: Context,
        conversationId: String,
        senderName: String,
        messagePreview: String
    ): Boolean {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val (config, phoneState) = syncConversationMuteWithPhoneSettings(
            context = context,
            conversationId = key,
            conversationTitle = senderName
        )

        if (!phoneState.appNotificationsEnabled || !phoneState.postNotificationsPermissionGranted || phoneState.isChannelBlockedInSystem) {
            return false
        }

        val isMutedNow = config.isCurrentlyActive()
        if (isMutedNow && !config.showSilentVisualNotification) {
            return false
        }

        val channelId = ChatNotificationMuteStoreDelegate.getChannelIdForConversation(key)
        try {
            val priority = if (isMutedNow) {
                NotificationCompat.PRIORITY_LOW
            } else {
                NotificationCompat.PRIORITY_HIGH
            }
            val launchIntent = Intent(context, com.zoutiw.plaspam.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("extra_open_conversation_id", key)
            }
            val contentPendingIntent = PendingIntent.getActivity(
                context,
                key.hashCode(),
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(com.zoutiw.plaspam.R.drawable.ic_notification_plaspam)
                .setColor(ContextCompat.getColor(context, com.zoutiw.plaspam.R.color.plaspam_brand_blue))
                .setContentTitle(senderName)
                .setContentText(messagePreview)
                .setPriority(priority)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .setSilent(isMutedNow || phoneState.isDoNotDisturbActive || phoneState.phoneRingerMode == AudioManager.RINGER_MODE_SILENT)

            if (isMutedNow && !config.vibrateEnabled) {
                builder.setVibrate(longArrayOf(0L))
            }

            NotificationManagerCompat.from(context).notify(key.hashCode(), builder.build())
            return true
        } catch (_: SecurityException) {
            return false
        } catch (_: Exception) {
            return false
        }
    }

    fun syncAndroidNotificationChannel(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        config: ConversationMuteConfig
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val key = conversationId.ifBlank { "global_chat_draft" }
        val safeId = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val channelId = ChatNotificationMuteStoreDelegate.getChannelIdForConversation(key, config)
        val isMutedActive = config.isCurrentlyActive()

        try {
            val allVariants = listOf(
                "plaspam_chat_conv_${safeId}_active",
                "plaspam_chat_conv_${safeId}_silent",
                "plaspam_chat_conv_${safeId}_muted"
            )
            allVariants.filter { it != channelId }.forEach { staleId ->
                try {
                    notificationManager.deleteNotificationChannel(staleId)
                } catch (_: Exception) {}
            }

            val importance = when {
                !isMutedActive -> NotificationManager.IMPORTANCE_HIGH
                config.showSilentVisualNotification -> NotificationManager.IMPORTANCE_LOW
                else -> NotificationManager.IMPORTANCE_MIN
            }

            val channelName = "Chat: ${conversationTitle.ifBlank { "Konvèsasyon Prive" }}"
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = if (isMutedActive) {
                    "Notifikasyon an silans (${config.formattedStatusLabel()})"
                } else {
                    "Notifikasyon konvèsasyon prive Plaspam"
                }
                if (isMutedActive) {
                    setSound(null, null)
                    enableVibration(config.vibrateEnabled)
                    if (!config.vibrateEnabled) {
                        vibrationPattern = longArrayOf(0L)
                    }
                } else {
                    val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val audioAttrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setSound(defaultSoundUri, audioAttrs)
                    enableVibration(true)
                }
            }
            notificationManager.createNotificationChannel(channel)
        } catch (_: Exception) {}
    }
}
