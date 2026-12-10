package com.zoutiw.plaspam.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Shared runtime permission utilities implementing Android best practices:
 * - Just-in-time permission checks without upfront prompts
 * - Safe Activity unwrapping for rationale checks
 * - Recovery path to App Details Settings when permanently denied
 */
object RuntimePermissionUtils {

    fun hasPermission(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun hasAllPermissions(context: Context, vararg permissions: String): Boolean =
        permissions.all { hasPermission(context, it) }

    tailrec fun findActivity(context: Context?): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> findActivity(context.baseContext)
        else -> null
    }

    fun shouldShowPermissionRationale(context: Context, permission: String): Boolean {
        val activity = findActivity(context) ?: return false
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    fun isPermissionPermanentlyDenied(
        context: Context,
        permission: String,
        hasPromptedBefore: Boolean
    ): Boolean {
        if (!hasPromptedBefore || hasPermission(context, permission)) return false
        val activity = findActivity(context) ?: return false
        return !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    fun openAppPermissionSettings(context: Context): Boolean {
        return try {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).apply {
                if (findActivity(context) == null) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
