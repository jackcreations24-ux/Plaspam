package com.zoutiw.plaspam.data.model

import java.security.MessageDigest
import java.util.Locale

enum class AccountStatus(val wireValue: String) {
    ACTIVE("active"),
    SUSPENDED("suspended"),
    BANNED("banned"),
    UNDER_REVIEW("under_review");

    companion object {
        fun fromWire(value: String?): AccountStatus {
            return entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: ACTIVE
        }
    }
}

enum class UserRole(val wireValue: String) {
    USER("user"),
    SUPER_ADMIN("super_admin"),
    MODERATOR("moderator"),
    FINANCE_MANAGER("finance_manager"),
    SUPPORT_AGENT("support_agent");

    companion object {
        fun fromWire(value: String?): UserRole {
            return entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: USER
        }
    }
}

enum class ProfileVisibilityAudience(
    val wireValue: String,
    val title: String,
    val subtitle: String
) {
    EVERYONE("EVERYONE", "Tout Moun (Piblik)", "Nenpòt itilizatè sou Plaspam ka wè enfòmasyon sa a"),
    FOLLOWERS("FOLLOWERS", "Abòne Sèlman", "Sèlman moun k ap swiv ou yo ka wè enfòmasyon sa a"),
    ONLY_ME("ONLY_ME", "Mwen Menm Sèlman (Kache)", "Enfòmasyon sa a kache pou tout lòt itilizatè");

    companion object {
        fun fromWire(value: String?): ProfileVisibilityAudience {
            return entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: ONLY_ME
        }
    }
}

enum class ActivityStatusAudience(
    val wireValue: String,
    val title: String,
    val subtitle: String
) {
    EVERYONE("EVERYONE", "Tout Moun", "Tout itilizatè ka wè lè ou anliy ak estati aktivite w"),
    FOLLOWERS("FOLLOWERS", "Abòne Sèlman", "Sèlman abòne ak zanmi ou yo ka wè estati aktivite w"),
    NOBODY("NOBODY", "Pèsonn (Kache)", "Pèsonn p'ap ka wè lè ou anliy oswa dènye fwa ou te konekte");

    companion object {
        fun fromWire(value: String?): ActivityStatusAudience {
            return entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: EVERYONE
        }
    }
}

data class UserPrivacySettings(
    val discoverableByPhone: Boolean = true,
    val showPhoneNumber: Boolean = false,
    val showEmail: Boolean = false,
    val emailVisibility: ProfileVisibilityAudience = ProfileVisibilityAudience.ONLY_ME,
    val phoneVisibility: ProfileVisibilityAudience = ProfileVisibilityAudience.ONLY_ME,
    val showActivityStatus: Boolean = true,
    val activityStatusVisibility: ActivityStatusAudience = ActivityStatusAudience.EVERYONE,
    val showLastSeen: Boolean = true,
    val showBioAndDetails: Boolean = true
) {
    fun toMap(): Map<String, Any> = mapOf(
        "discoverableByPhone" to discoverableByPhone,
        "showPhoneNumber" to showPhoneNumber,
        "showEmail" to showEmail,
        "emailVisibility" to emailVisibility.wireValue,
        "phoneVisibility" to phoneVisibility.wireValue,
        "showActivityStatus" to showActivityStatus,
        "activityStatusVisibility" to activityStatusVisibility.wireValue,
        "showLastSeen" to showLastSeen,
        "showBioAndDetails" to showBioAndDetails
    )

    fun isPhoneVisibleTo(isOwner: Boolean, isFollower: Boolean = false): Boolean {
        if (!showPhoneNumber || phoneVisibility == ProfileVisibilityAudience.ONLY_ME) return false
        if (isOwner) return true
        return when (phoneVisibility) {
            ProfileVisibilityAudience.EVERYONE -> true
            ProfileVisibilityAudience.FOLLOWERS -> isFollower
            ProfileVisibilityAudience.ONLY_ME -> false
        }
    }

    fun isEmailVisibleTo(isOwner: Boolean, isFollower: Boolean = false): Boolean {
        if (!showEmail || emailVisibility == ProfileVisibilityAudience.ONLY_ME) return false
        if (isOwner) return true
        return when (emailVisibility) {
            ProfileVisibilityAudience.EVERYONE -> true
            ProfileVisibilityAudience.FOLLOWERS -> isFollower
            ProfileVisibilityAudience.ONLY_ME -> false
        }
    }

    fun isActivityStatusVisibleTo(isOwner: Boolean, isFollower: Boolean = false): Boolean {
        if (!showActivityStatus || activityStatusVisibility == ActivityStatusAudience.NOBODY) return false
        if (isOwner) return true
        return when (activityStatusVisibility) {
            ActivityStatusAudience.EVERYONE -> true
            ActivityStatusAudience.FOLLOWERS -> isFollower
            ActivityStatusAudience.NOBODY -> false
        }
    }

    companion object {
        fun fromMap(map: Map<*, *>?): UserPrivacySettings {
            if (map == null) return UserPrivacySettings()
            val showPhone = (map["showPhoneNumber"] as? Boolean) ?: false
            val showEmailVal = (map["showEmail"] as? Boolean) ?: false
            val showActivity = (map["showActivityStatus"] as? Boolean) ?: true
            val defaultPhoneVis = if (showPhone) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
            val defaultEmailVis = if (showEmailVal) ProfileVisibilityAudience.EVERYONE.wireValue else ProfileVisibilityAudience.ONLY_ME.wireValue
            val defaultActivityVis = if (showActivity) ActivityStatusAudience.EVERYONE.wireValue else ActivityStatusAudience.NOBODY.wireValue
            return UserPrivacySettings(
                discoverableByPhone = (map["discoverableByPhone"] as? Boolean) ?: true,
                showPhoneNumber = showPhone,
                showEmail = showEmailVal,
                emailVisibility = ProfileVisibilityAudience.fromWire((map["emailVisibility"] as? String) ?: defaultEmailVis),
                phoneVisibility = ProfileVisibilityAudience.fromWire((map["phoneVisibility"] as? String) ?: defaultPhoneVis),
                showActivityStatus = showActivity,
                activityStatusVisibility = ActivityStatusAudience.fromWire((map["activityStatusVisibility"] as? String) ?: defaultActivityVis),
                showLastSeen = (map["showLastSeen"] as? Boolean) ?: true,
                showBioAndDetails = (map["showBioAndDetails"] as? Boolean) ?: true
            )
        }
    }
}

object PhoneNumberValidator {
    private val E164_REGEX = Regex("^\\+[1-9][0-9]{6,14}$")

    fun formatToE164(country: CountryDialCode, rawLocalNumber: String): String {
        val trimmed = rawLocalNumber.trim()
        if (trimmed.startsWith("+")) {
            val digitsOnly = trimmed.drop(1).filter { it.isDigit() }
            return "+$digitsOnly"
        }
        val cleanLocal = trimmed.filter { it.isDigit() }.trimStart('0')
        val cleanDial = country.dialCode.filter { it.isDigit() }
        return "+$cleanDial$cleanLocal"
    }

    fun isValidForCountry(country: CountryDialCode, rawLocalNumber: String): Boolean {
        val trimmed = rawLocalNumber.trim()
        val e164 = formatToE164(country, trimmed)
        if (!E164_REGEX.matches(e164)) return false
        val dialDigits = country.dialCode.filter { it.isDigit() }
        if (!e164.drop(1).startsWith(dialDigits)) return false
        val localSubscriberDigits = e164.drop(1 + dialDigits.length)
        return localSubscriberDigits.length in country.minDigitsAfterCode..country.maxDigitsAfterCode
    }

    fun isValidE164(phone: String): Boolean = E164_REGEX.matches(phone.trim())

    fun normalizeContactPhoneToE164(rawPhone: String, defaultDialCode: String = "+509"): String? {
        val cleaned = rawPhone.trim()
        if (cleaned.isEmpty()) return null
        val hasPlus = cleaned.startsWith("+")
        val digits = cleaned.filter { it.isDigit() }
        if (digits.length < 7) return null

        val candidate = when {
            hasPlus -> "+$digits"
            cleaned.startsWith("00") && digits.length > 9 -> "+${digits.drop(2)}"
            digits.length == 8 && defaultDialCode == "+509" -> "+509$digits"
            digits.length == 10 && defaultDialCode == "+1" -> "+1$digits"
            else -> "${defaultDialCode.trim()}${digits.trimStart('0')}"
        }
        return if (E164_REGEX.matches(candidate)) candidate else null
    }

    fun resolveDefaultDialCode(currentE164: String, fallbackDialCode: String = "+509"): String {
        val trimmed = currentE164.trim()
        if (!trimmed.startsWith("+")) return fallbackDialCode
        return SUPPORTED_COUNTRIES
            .map { it.dialCode }
            .distinct()
            .sortedByDescending { it.length }
            .firstOrNull { trimmed.startsWith(it) }
            ?: fallbackDialCode
    }

    fun maskPhoneHint(phoneE164: String): String {
        val clean = phoneE164.trim()
        if (clean.length <= 4) return clean
        val prefix = if (clean.startsWith("+")) clean.take(4) else clean.take(2)
        return "$prefix •••• ${clean.takeLast(4)}"
    }

    fun validateAndNormalizePhoneChange(
        currentPhoneE164: String,
        oldPhoneRaw: String,
        newPhoneRaw: String,
        fallbackDialCode: String = "+509"
    ): Result<String> {
        val oldTrimmed = oldPhoneRaw.trim()
        val newTrimmed = newPhoneRaw.trim()
        if (oldTrimmed.isEmpty() || newTrimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Tanpri antre ni ansyen nimewo a ni nouvo nimewo telefòn lan."))
        }
        val defaultDial = resolveDefaultDialCode(currentPhoneE164, fallbackDialCode)
        val normalizedOld = normalizeContactPhoneToE164(oldTrimmed, defaultDial)
            ?: return Result.failure(IllegalArgumentException("Ansyen nimewo telefòn lan pa nan yon fòma ki valab."))
        val normalizedNew = normalizeContactPhoneToE164(newTrimmed, defaultDial)
            ?.takeIf { isValidE164(it) }
            ?: return Result.failure(IllegalArgumentException("Nouvo nimewo telefòn lan pa valab (egz: +509 3800 0000)."))

        val currentTrimmed = currentPhoneE164.trim()
        if (currentTrimmed.isNotEmpty()) {
            val normalizedCurrent = normalizeContactPhoneToE164(currentTrimmed, defaultDial) ?: currentTrimmed
            if (normalizedOld != normalizedCurrent) {
                return Result.failure(IllegalArgumentException("Ansyen nimewo telefòn lan pa koresponn ak nimewo kont ou a."))
            }
            if (normalizedNew == normalizedCurrent) {
                return Result.failure(IllegalArgumentException("Nouvo nimewo telefòn lan dwe diferan de ansyen nimewo a."))
            }
        } else if (normalizedOld == normalizedNew) {
            return Result.failure(IllegalArgumentException("Nouvo nimewo telefòn lan dwe diferan de ansyen nimewo a."))
        }
        return Result.success(normalizedNew)
    }

    fun sha256Hex(e164Phone: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(e164Phone.trim().toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

sealed class UsernameValidationResult {
    data class Valid(val username: String, val normalizedUsername: String) : UsernameValidationResult()
    data class Invalid(val message: String) : UsernameValidationResult()
}

object UsernameValidator {
    val RESERVED_USERNAMES = setOf(
        "admin", "support", "plaspam", "plaspamapp", "moderator", "system",
        "root", "official", "security", "help", "staff", "superadmin",
        "super_admin", "verified"
    )

    val PROTECTED_BRAND_ROOTS = listOf("plaspam", "plaspamapp")

    val DECEPTIVE_PREFIXES = listOf(
        "admin_", "support_", "official_", "moderator_", "system_", "root_",
        "security_", "staff_", "help_", "superadmin_", "super_admin_", "verified_",
        "plaspam_official", "plaspam_admin", "plaspam_support", "plaspam_staff",
        "plaspam_system", "plaspam_mod", "plaspam_team", "plaspam_help"
    )

    val DECEPTIVE_SUFFIXES = listOf(
        "_admin", "_support", "_official", "_moderator", "_system", "_root",
        "_security", "_staff", "_help", "_superadmin", "_super_admin", "_verified",
        "official_plaspam", "admin_plaspam", "support_plaspam", "staff_plaspam", "system_plaspam"
    )

    private val ALLOWED_CHARS_REGEX = Regex("^[a-zA-Z0-9_]+$")

    fun normalize(raw: String): String = raw.trim().removePrefix("@").lowercase(Locale.US)

    fun isProtectedBrandOrDeceptive(normalized: String): Boolean {
        if (normalized in RESERVED_USERNAMES) return true
        val collapsed = normalized.replace("_", "")
        if (PROTECTED_BRAND_ROOTS.any { brand -> normalized.contains(brand) || collapsed.contains(brand) }) return true
        if (DECEPTIVE_PREFIXES.any { prefix -> normalized.startsWith(prefix) }) return true
        if (DECEPTIVE_SUFFIXES.any { suffix -> normalized.endsWith(suffix) }) return true
        return false
    }

    fun validate(raw: String, userRole: UserRole = UserRole.USER): UsernameValidationResult {
        val cleaned = raw.trim().removePrefix("@")
        val normalized = cleaned.lowercase(Locale.US)
        val isSuperAdmin = userRole == UserRole.SUPER_ADMIN
        return when {
            cleaned.isEmpty() -> UsernameValidationResult.Invalid("Non itilizatè a obligatwa.")
            cleaned.length < 3 -> UsernameValidationResult.Invalid("Non itilizatè a dwe gen omwen 3 karaktè.")
            cleaned.length > 24 -> UsernameValidationResult.Invalid("Non itilizatè a pa dwe depase 24 karaktè.")
            !ALLOWED_CHARS_REGEX.matches(cleaned) -> UsernameValidationResult.Invalid(
                "Sèlman lèt (a-z), chif (0-9), ak tirè anba (_) ki otorize."
            )
            !isSuperAdmin && isProtectedBrandOrDeceptive(normalized) -> UsernameValidationResult.Invalid(
                "Non itilizatè '@$normalized' rezève (Plaspam / pre-fix oswa sur-fix ofisyèl). Sèl Super Admin ki gen dwa kreye yon non itilizatè konsa."
            )
            else -> UsernameValidationResult.Valid(username = cleaned, normalizedUsername = normalized)
        }
    }
}

enum class UserReportReason(
    val wireValue: String,
    val title: String,
    val subtitle: String
) {
    SPAM("spam", "Spam oswa Kont Otomatik", "Kont k ap voye lyen sispèk, piblisite fòse oswa aktivite robo"),
    HARASSMENT("harassment", "Asèlman oswa Entimidasyon", "Menase, joure oswa atake yon moun sou platfòm nan"),
    HATE_SPEECH("hate_speech", "Diskou Rayisman oswa Vyolans", "Kontni ki ankouraje vyolans, diskriminasyon oswa rayisman"),
    IMPERSONATION("impersonation", "Usurpasyon Idantite / Fo Kont", "Fè pase pou yon lòt kreyatè oswa yon kont ofisyèl Plaspam"),
    MISINFORMATION("misinformation", "Enfòmasyon Fo oswa Konplo (Scam)", "Fwòd finansye, fo pwomès, oswa enfòmasyon danjere"),
    INAPPROPRIATE_CONTENT("inappropriate_content", "Kontni Enapwopriye oswa Sansib", "Foto, videyo oswa biyografi ki vyole règ kominote a"),
    OTHER("other", "Lòt Rezon Sekirite", "Yon lòt pwoblèm ki mande revizyon ekip moderasyon an");

    companion object {
        fun fromWire(value: String?): UserReportReason {
            return entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: SPAM
        }
    }
}

data class BlockedUserRecord(
    val blockedUid: String,
    val blockedUsername: String,
    val blockedDisplayName: String,
    val blockedAvatarUrl: String = "",
    val reason: String = "Bloke pa itilizatè",
    val blockedAtMs: Long = System.currentTimeMillis()
)

data class UserModerationReport(
    val reportId: String,
    val reporterUid: String,
    val reportedUid: String,
    val reportedUsername: String,
    val reportedDisplayName: String = "",
    val reason: UserReportReason,
    val details: String = "",
    val alsoBlocked: Boolean = false,
    val status: String = "pending",
    val createdAtMs: Long = System.currentTimeMillis()
)
