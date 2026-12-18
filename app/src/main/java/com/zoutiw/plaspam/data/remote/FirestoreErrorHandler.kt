package com.zoutiw.plaspam.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Exception, operationType: OperationType, path: String?): String {
    val auth = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }
    val currentUser = auth?.currentUser

    val providerIds = currentUser?.providerData?.map { provider -> provider.providerId } ?: emptyList()
    val rawUid = currentUser?.uid.orEmpty()
    val maskedUid = when {
        rawUid.isBlank() -> null
        rawUid.length <= 6 -> "***"
        else -> "${rawUid.take(4)}***${rawUid.takeLast(2)}"
    }

    val authInfoJson = JSONObject().apply {
        put("maskedUserId", maskedUid)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providers", JSONArray(providerIds))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", exception.message ?: exception.javaClass.simpleName)
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}
