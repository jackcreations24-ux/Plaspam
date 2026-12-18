package com.zoutiw.plaspam.auth

import android.util.Patterns
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.zoutiw.plaspam.data.remote.CloudRecoveryHandle
import com.zoutiw.plaspam.data.remote.PlaspamContactsAndRecoveryRepository
import com.zoutiw.plaspam.data.remote.maskEmailForRecovery
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await

data class PasswordStrengthEvaluation(
    val hasMinLength: Boolean,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean,
    val hasDigit: Boolean,
    val hasSpecialChar: Boolean
) {
    val satisfiedRulesCount: Int
        get() = listOf(hasMinLength, hasUppercase, hasLowercase, hasDigit, hasSpecialChar).count { it }

    val progressFraction: Float
        get() = (satisfiedRulesCount / 5f).coerceIn(0f, 1f)

    val isAcceptable: Boolean
        get() = hasMinLength && hasLowercase && (hasUppercase || hasDigit)

    val strengthLabel: String
        get() = when (satisfiedRulesCount) {
            0, 1 -> "Trè fèb"
            2 -> "Fèb"
            3 -> "Mwayen"
            4 -> "Solid"
            else -> "Trè solid"
        }
}

fun evaluatePasswordStrength(password: String): PasswordStrengthEvaluation {
    return PasswordStrengthEvaluation(
        hasMinLength = password.length >= 8,
        hasUppercase = password.any { it.isUpperCase() },
        hasLowercase = password.any { it.isLowerCase() },
        hasDigit = password.any { it.isDigit() },
        hasSpecialChar = password.any { !it.isLetterOrDigit() }
    )
}

fun isValidEmailFormat(raw: String): Boolean {
    val clean = raw.trim()
    if (clean.isBlank() || clean.length > 254 || !clean.contains("@")) return false
    return try {
        Patterns.EMAIL_ADDRESS?.matcher(clean)?.matches()
            ?: Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(clean)
    } catch (_: Throwable) {
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(clean)
    }
}

sealed class PasswordActionResult {
    data class Success(val message: String) : PasswordActionResult()
    data object RequiresRecentLogin : PasswordActionResult()
    data class Error(val message: String) : PasswordActionResult()
}

sealed class AccountRecoveryLookupResult {
    data class ResetEmailSent(val maskedHint: String, val message: String) : AccountRecoveryLookupResult()
    data class UsernameHandleFound(val handle: CloudRecoveryHandle) : AccountRecoveryLookupResult()
    data class NotFound(val message: String) : AccountRecoveryLookupResult()
    data class Error(val message: String) : AccountRecoveryLookupResult()
}

/**
 * Handles Firebase Auth password creation/update (`EmailAuthProvider`) and
 * privacy-preserving account recovery via Email or `@username`.
 * Never stores plaintext passwords anywhere in Firestore or local preferences.
 */
class PlaspamAccountSecurityDelegate(
    private val auth: FirebaseAuth?,
    private val recoveryRepository: PlaspamContactsAndRecoveryRepository?
) {

    fun hasPasswordProvider(): Boolean {
        val user = auth?.currentUser ?: return false
        return user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
    }

    fun hasGoogleProvider(): Boolean {
        val user = auth?.currentUser ?: return false
        return user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
    }

    fun currentEmail(): String {
        val user = auth?.currentUser ?: return ""
        return user.email?.trim().orEmpty().ifBlank {
            user.providerData.firstOrNull { !it.email.isNullOrBlank() }?.email?.trim().orEmpty()
        }
    }

    suspend fun syncCurrentUserRecoveryHandle(username: String): Result<Unit> {
        val email = currentEmail()
        val cleanUsername = username.trim().removePrefix("@")
        if (email.isBlank() || cleanUsername.length < 3 || recoveryRepository == null) {
            return Result.success(Unit)
        }
        return recoveryRepository.upsertRecoveryHandle(
            username = cleanUsername,
            email = email,
            hasPasswordAuth = hasPasswordProvider(),
            hasGoogleAuth = hasGoogleProvider()
        )
    }

    /**
     * Links an Email/Password credential to the currently authenticated user (Create Password mode).
     */
    suspend fun createPassword(
        newPassword: String,
        confirmPassword: String,
        username: String
    ): PasswordActionResult {
        val user = auth?.currentUser
            ?: return PasswordActionResult.Error("Ou dwe konekte nan kont ou anvan ou kreye yon modpas.")
        val email = currentEmail()
        if (!isValidEmailFormat(email)) {
            return PasswordActionResult.Error("Kont ou a pa gen yon adrès imèl valab ki asosye avè l.")
        }
        val strength = evaluatePasswordStrength(newPassword)
        if (!strength.isAcceptable) {
            return PasswordActionResult.Error(
                "Modpas la dwe gen omwen 8 karaktè ak lèt miniskil plis yon lèt majiskil oswa yon chif."
            )
        }
        if (newPassword != confirmPassword) {
            return PasswordActionResult.Error("De modpas ou antre yo pa koresponn.")
        }

        return try {
            val credential = EmailAuthProvider.getCredential(email, newPassword)
            user.linkWithCredential(credential).await()
            user.reload().await()
            if (username.isNotBlank()) {
                recoveryRepository?.upsertRecoveryHandle(
                    username = username,
                    email = email,
                    hasPasswordAuth = true,
                    hasGoogleAuth = hasGoogleProvider()
                )
            }
            PasswordActionResult.Success("Modpas kont ou a kreye avèk siksè! Ou ka itilize l pou sekirite ak rekiperasyon kont ou.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            PasswordActionResult.RequiresRecentLogin
        } catch (e: FirebaseAuthWeakPasswordException) {
            PasswordActionResult.Error("Modpas la twò fèb. Chwazi yon modpas ki pi solid.")
        } catch (e: FirebaseAuthUserCollisionException) {
            PasswordActionResult.Error("Yon modpas deja lye ak imèl sa a. Itilize opsyon chanje modpas la.")
        } catch (e: FirebaseNetworkException) {
            PasswordActionResult.Error("Koneksyon entènèt la pa estab. Verifye rezo w epi eseye ankò.")
        } catch (e: Exception) {
            PasswordActionResult.Error(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Nou pa t kapab kreye modpas la kounye a. Tanpri eseye ankò."
            )
        }
    }

    /**
     * Re-authenticates with current password and updates to a new password (Update Password mode).
     */
    suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        username: String
    ): PasswordActionResult {
        val user = auth?.currentUser
            ?: return PasswordActionResult.Error("Ou dwe konekte nan kont ou anvan ou modifye modpas la.")
        val email = currentEmail()
        if (!isValidEmailFormat(email)) {
            return PasswordActionResult.Error("Adrès imèl kont ou a pa disponib.")
        }
        if (currentPassword.isBlank()) {
            return PasswordActionResult.Error("Tanpri antre modpas aktyèl ou a.")
        }
        val strength = evaluatePasswordStrength(newPassword)
        if (!strength.isAcceptable) {
            return PasswordActionResult.Error(
                "Nouvo modpas la dwe gen omwen 8 karaktè ak lèt miniskil plis yon lèt majiskil oswa yon chif."
            )
        }
        if (newPassword != confirmPassword) {
            return PasswordActionResult.Error("Nouvo modpas la ak konfimasyon an pa koresponn.")
        }
        if (currentPassword == newPassword) {
            return PasswordActionResult.Error("Nouvo modpas la dwe diferan de modpas aktyèl la.")
        }

        return try {
            val currentCred = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(currentCred).await()
            user.updatePassword(newPassword).await()
            if (username.isNotBlank()) {
                recoveryRepository?.upsertRecoveryHandle(
                    username = username,
                    email = email,
                    hasPasswordAuth = true,
                    hasGoogleAuth = hasGoogleProvider()
                )
            }
            PasswordActionResult.Success("Modpas ou a mete ajou avèk siksè!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            PasswordActionResult.RequiresRecentLogin
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            PasswordActionResult.Error("Modpas aktyèl ou antre a pa kòrèk.")
        } catch (e: FirebaseAuthWeakPasswordException) {
            PasswordActionResult.Error("Nouvo modpas la twò fèb. Chwazi yon modpas ki pi solid.")
        } catch (e: FirebaseNetworkException) {
            PasswordActionResult.Error("Koneksyon entènèt la pa estab. Verifye rezo w epi eseye ankò.")
        } catch (e: Exception) {
            PasswordActionResult.Error(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Nou pa t kapab chanje modpas la kounye a."
            )
        }
    }

    suspend fun reauthenticateWithGoogleIdToken(idToken: String): Result<Unit> {
        val user = auth?.currentUser
            ?: return Result.failure(IllegalStateException("Pa gen sesyon aktif."))
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            user.reauthenticate(credential).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Unified recovery entry point accepting either an Email address or a `@username`.
     * - Email: dispatches Firebase `sendPasswordResetEmail` with anti-enumeration copy.
     * - `@username`: queries `/recovery_handles/{normalizedUsername}` (point lookup only)
     *   to surface the masked email hint and guide secure recovery without leaking raw PII.
     */
    suspend fun initiateRecoveryByEmailOrUsername(rawInput: String): AccountRecoveryLookupResult {
        val clean = rawInput.trim()
        if (clean.isBlank()) {
            return AccountRecoveryLookupResult.Error("Tanpri antre adrès imèl ou oswa @username ou.")
        }

        // Detect email vs @username
        val looksLikeEmail = clean.contains("@") && !clean.startsWith("@") && clean.indexOf('.') > clean.indexOf('@')
        if (looksLikeEmail) {
            return sendRecoveryEmail(clean)
        }

        // Username path
        val repo = recoveryRepository
            ?: return AccountRecoveryLookupResult.Error("Sèvis rekiperasyon an pa disponib kounye a.")
        val lookup = repo.lookupRecoveryHandleByUsername(clean)
        return lookup.fold(
            onSuccess = { handle ->
                if (handle == null) {
                    AccountRecoveryLookupResult.NotFound(
                        "Nou pa jwenn yon endis rekiperasyon pou @${clean.removePrefix("@").lowercase()}. Eseye antre adrès imèl ou dirèkteman oswa konekte ak Google."
                    )
                } else {
                    AccountRecoveryLookupResult.UsernameHandleFound(handle)
                }
            },
            onFailure = { err ->
                AccountRecoveryLookupResult.Error(
                    err.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Nou pa t kapab chèche @username sa a. Verifye koneksyon w epi eseye ankò."
                )
            }
        )
    }

    /**
     * Dispatches Firebase Auth password reset email with privacy-safe neutral confirmation.
     */
    suspend fun sendRecoveryEmail(rawEmail: String): AccountRecoveryLookupResult {
        val cleanEmail = rawEmail.trim().lowercase()
        if (!isValidEmailFormat(cleanEmail)) {
            return AccountRecoveryLookupResult.Error("Tanpri antre yon adrès imèl ki valab (egz: non@egzanp.com).")
        }
        val firebaseAuth = auth
            ?: return AccountRecoveryLookupResult.Error("Sèvis otantifikasyon an pa disponib kounye a.")
        return try {
            firebaseAuth.sendPasswordResetEmail(cleanEmail).await()
            val masked = maskEmailForRecovery(cleanEmail)
            AccountRecoveryLookupResult.ResetEmailSent(
                maskedHint = masked,
                message = "Si yon kont Plaspam egziste ak imèl sa a ($masked), nou voye yon lyen rekiperasyon an sekirite nan bwat resepsyon ou. Verifye katab Spam lan tou."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseTooManyRequestsException) {
            AccountRecoveryLookupResult.Error("Twòp demann rekiperasyon. Tanpri tann kèk minit anvan ou eseye ankò.")
        } catch (e: FirebaseNetworkException) {
            AccountRecoveryLookupResult.Error("Pa gen koneksyon entènèt ki estab. Verifye rezo w epi eseye ankò.")
        } catch (e: Exception) {
            // Preserve anti-enumeration: even if user-not-found is returned by SDK, show neutral message
            val msg = e.message.orEmpty()
            if (msg.contains("USER_NOT_FOUND", ignoreCase = true) ||
                msg.contains("no user record", ignoreCase = true)
            ) {
                val masked = maskEmailForRecovery(cleanEmail)
                AccountRecoveryLookupResult.ResetEmailSent(
                    maskedHint = masked,
                    message = "Si yon kont Plaspam egziste ak imèl sa a ($masked), nou voye yon lyen rekiperasyon an sekirite nan bwat resepsyon ou."
                )
            } else {
                AccountRecoveryLookupResult.Error(
                    "Nou pa t kapab voye imèl rekiperasyon an kounye a. Tanpri eseye ankò."
                )
            }
        }
    }

    /**
     * Signs in an existing user who created a password via Email + Password.
     */
    suspend fun signInWithEmailAndPassword(rawEmail: String, password: String): Result<Unit> {
        val cleanEmail = rawEmail.trim().lowercase()
        if (!isValidEmailFormat(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Tanpri antre yon adrès imèl ki valab."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Tanpri antre modpas ou a."))
        }
        val firebaseAuth = auth
            ?: return Result.failure(IllegalStateException("Sèvis otantifikasyon an pa disponib."))
        return try {
            firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(IllegalArgumentException("Imèl la oswa modpas la pa kòrèk. Verifye enfòmasyon w yo oswa itilize rekiperasyon kont lan."))
        } catch (e: FirebaseTooManyRequestsException) {
            Result.failure(IllegalStateException("Twòp tantativ koneksyon. Tann kèk minit anvan ou eseye ankò."))
        } catch (e: FirebaseNetworkException) {
            Result.failure(IllegalStateException("Erè koneksyon entènèt. Verifye rezo w epi eseye ankò."))
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Koneksyon ak imèl/modpas echwe. Eseye ankò oswa kontinye ak Google."
                )
            )
        }
    }
}
