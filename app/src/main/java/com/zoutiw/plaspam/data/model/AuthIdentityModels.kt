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
            val defaultPhoneVis = if (showPhone) {
                ProfileVisibilityAudience.EVERYONE.wireValue
            } else {
                ProfileVisibilityAudience.ONLY_ME.wireValue
            }
            val defaultEmailVis = if (showEmailVal) {
                ProfileVisibilityAudience.EVERYONE.wireValue
            } else {
                ProfileVisibilityAudience.ONLY_ME.wireValue
            }
            val defaultActivityVis = if (showActivity) {
                ActivityStatusAudience.EVERYONE.wireValue
            } else {
                ActivityStatusAudience.NOBODY.wireValue
            }
            return UserPrivacySettings(
                discoverableByPhone = (map["discoverableByPhone"] as? Boolean) ?: true,
                showPhoneNumber = showPhone,
                showEmail = showEmailVal,
                emailVisibility = ProfileVisibilityAudience.fromWire(
                    (map["emailVisibility"] as? String) ?: defaultEmailVis
                ),
                phoneVisibility = ProfileVisibilityAudience.fromWire(
                    (map["phoneVisibility"] as? String) ?: defaultPhoneVis
                ),
                showActivityStatus = showActivity,
                activityStatusVisibility = ActivityStatusAudience.fromWire(
                    (map["activityStatusVisibility"] as? String) ?: defaultActivityVis
                ),
                showLastSeen = (map["showLastSeen"] as? Boolean) ?: true,
                showBioAndDetails = (map["showBioAndDetails"] as? Boolean) ?: true
            )
        }
    }
}

data class CountryDialCode(
    val isoCode: String,
    val name: String,
    val dialCode: String,
    val flagEmoji: String,
    val minDigitsAfterCode: Int = 6,
    val maxDigitsAfterCode: Int = 12,
    val searchKeywords: String = ""
)

val SUPPORTED_COUNTRIES: List<CountryDialCode> = listOf(
    CountryDialCode("HT", "Ayiti", "+509", "🇭🇹", minDigitsAfterCode = 8, maxDigitsAfterCode = 8, searchKeywords = "Haiti"),
    CountryDialCode("US", "Etazini", "+1", "🇺🇸", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "United States USA"),
    CountryDialCode("CA", "Kanada", "+1", "🇨🇦", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "Canada"),
    CountryDialCode("DO", "Repiblik Dominikèn", "+1", "🇩🇴", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "Dominican Republic Republica Dominicana 809 829 849"),
    CountryDialCode("FR", "Frans", "+33", "🇫🇷", minDigitsAfterCode = 9, maxDigitsAfterCode = 9, searchKeywords = "France"),
    CountryDialCode("BR", "Brezil", "+55", "🇧🇷", minDigitsAfterCode = 10, maxDigitsAfterCode = 11, searchKeywords = "Brasil Brazil"),
    CountryDialCode("CL", "Chili", "+56", "🇨🇱", minDigitsAfterCode = 9, maxDigitsAfterCode = 9, searchKeywords = "Chile"),
    CountryDialCode("MX", "Meksik", "+52", "🇲🇽", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "Mexico México"),
    CountryDialCode("BS", "Bahamas", "+1", "🇧🇸", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "242"),
    CountryDialCode("JM", "Jamayik", "+1", "🇯🇲", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "Jamaica 876 658"),
    CountryDialCode("AF", "Afghanistan", "+93", "🇦🇫"),
    CountryDialCode("AL", "Albania", "+355", "🇦🇱"),
    CountryDialCode("DZ", "Algeria", "+213", "🇩🇿"),
    CountryDialCode("AD", "Andorra", "+376", "🇦🇩"),
    CountryDialCode("AO", "Angola", "+244", "🇦🇴"),
    CountryDialCode("AG", "Antigua & Barbuda", "+1", "🇦🇬", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "268"),
    CountryDialCode("AR", "Ajantin", "+54", "🇦🇷", searchKeywords = "Argentina"),
    CountryDialCode("AM", "Armenia", "+374", "🇦🇲"),
    CountryDialCode("AW", "Aruba", "+297", "🇦🇼"),
    CountryDialCode("AU", "Ostrali", "+61", "🇦🇺", searchKeywords = "Australia"),
    CountryDialCode("AT", "Otrich", "+43", "🇦🇹", searchKeywords = "Austria"),
    CountryDialCode("AZ", "Azerbaijan", "+994", "🇦🇿"),
    CountryDialCode("BH", "Bahrain", "+973", "🇧🇭"),
    CountryDialCode("BD", "Bangladesh", "+880", "🇧🇩"),
    CountryDialCode("BB", "Barbados", "+1", "🇧🇧", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "246"),
    CountryDialCode("BY", "Belarus", "+375", "🇧🇾"),
    CountryDialCode("BE", "Bèljik", "+32", "🇧🇪", searchKeywords = "Belgium Belgique"),
    CountryDialCode("BZ", "Belize", "+501", "🇧🇿"),
    CountryDialCode("BJ", "Bénin", "+229", "🇧🇯"),
    CountryDialCode("BM", "Bermuda", "+1", "🇧🇲", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "441"),
    CountryDialCode("BT", "Bhutan", "+975", "🇧🇹"),
    CountryDialCode("BO", "Bolivi", "+591", "🇧🇴", searchKeywords = "Bolivia"),
    CountryDialCode("BA", "Bosnia & Herzegovina", "+387", "🇧🇦"),
    CountryDialCode("BW", "Botswana", "+267", "🇧🇼"),
    CountryDialCode("BN", "Brunei", "+673", "🇧🇳"),
    CountryDialCode("BG", "Bulgaria", "+359", "🇧🇬"),
    CountryDialCode("BF", "Burkina Faso", "+226", "🇧🇫"),
    CountryDialCode("BI", "Burundi", "+257", "🇧🇮"),
    CountryDialCode("CV", "Cabo Verde", "+238", "🇨🇻"),
    CountryDialCode("KH", "Cambodia", "+855", "🇰🇭"),
    CountryDialCode("CM", "Kameroun", "+237", "🇨🇲", searchKeywords = "Cameroon Cameroun"),
    CountryDialCode("KY", "Cayman Islands", "+1", "🇰🇾", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "345"),
    CountryDialCode("CF", "Central African Republic", "+236", "🇨🇫"),
    CountryDialCode("TD", "Chad", "+235", "🇹🇩"),
    CountryDialCode("CN", "Lachin", "+86", "🇨🇳", searchKeywords = "China Chine"),
    CountryDialCode("CO", "Kolonbi", "+57", "🇨🇴", searchKeywords = "Colombia"),
    CountryDialCode("KM", "Comoros", "+269", "🇰🇲"),
    CountryDialCode("CG", "Congo - Brazzaville", "+242", "🇨🇬"),
    CountryDialCode("CD", "Congo - Kinshasa", "+243", "🇨🇩", searchKeywords = "RDC DRC"),
    CountryDialCode("CR", "Kosta Rika", "+506", "🇨🇷", searchKeywords = "Costa Rica"),
    CountryDialCode("CI", "Côte d'Ivoire", "+225", "🇨🇮"),
    CountryDialCode("HR", "Croatia", "+385", "🇭🇷"),
    CountryDialCode("CU", "Kiba", "+53", "🇨🇺", searchKeywords = "Cuba"),
    CountryDialCode("CW", "Curaçao", "+599", "🇨🇼"),
    CountryDialCode("CY", "Cyprus", "+357", "🇨🇾"),
    CountryDialCode("CZ", "Czechia", "+420", "🇨🇿"),
    CountryDialCode("DK", "Danmak", "+45", "🇩🇰", searchKeywords = "Denmark"),
    CountryDialCode("DJ", "Djibouti", "+253", "🇩🇯"),
    CountryDialCode("DM", "Dominica", "+1", "🇩🇲", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "767"),
    CountryDialCode("EC", "Ekwatè", "+593", "🇪🇨", searchKeywords = "Ecuador"),
    CountryDialCode("EG", "Ejip", "+20", "🇪🇬", searchKeywords = "Egypt"),
    CountryDialCode("SV", "El Salvador", "+503", "🇸🇻"),
    CountryDialCode("GQ", "Equatorial Guinea", "+240", "🇬🇶"),
    CountryDialCode("ER", "Eritrea", "+291", "🇪🇷"),
    CountryDialCode("EE", "Estonia", "+372", "🇪🇪"),
    CountryDialCode("SZ", "Eswatini", "+268", "🇸🇿"),
    CountryDialCode("ET", "Ethiopia", "+251", "🇪🇹"),
    CountryDialCode("FJ", "Fiji", "+679", "🇫🇯"),
    CountryDialCode("FI", "Finland", "+358", "🇫🇮"),
    CountryDialCode("GF", "Giyàn", "+594", "🇬🇫", searchKeywords = "French Guiana Guyane"),
    CountryDialCode("PF", "French Polynesia", "+689", "🇵🇫"),
    CountryDialCode("GA", "Gabon", "+241", "🇬🇦"),
    CountryDialCode("GM", "Gambia", "+220", "🇬🇲"),
    CountryDialCode("GE", "Georgia", "+995", "🇬🇪"),
    CountryDialCode("DE", "Almay", "+49", "🇩🇪", searchKeywords = "Germany Allemagne"),
    CountryDialCode("GH", "Ghana", "+233", "🇬🇭"),
    CountryDialCode("GR", "Grès", "+30", "🇬🇷", searchKeywords = "Greece"),
    CountryDialCode("GD", "Grenada", "+1", "🇬🇩", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "473"),
    CountryDialCode("GP", "Gwadloup", "+590", "🇬🇵", searchKeywords = "Guadeloupe"),
    CountryDialCode("GT", "Gwatemala", "+502", "🇬🇹", searchKeywords = "Guatemala"),
    CountryDialCode("GN", "Guinée", "+224", "🇬🇳"),
    CountryDialCode("GW", "Guinea-Bissau", "+245", "🇬🇼"),
    CountryDialCode("GY", "Guyana", "+592", "🇬🇾"),
    CountryDialCode("HN", "Ondiras", "+504", "🇭🇳", searchKeywords = "Honduras"),
    CountryDialCode("HK", "Hong Kong", "+852", "🇭🇰"),
    CountryDialCode("HU", "Hungary", "+36", "🇭🇺"),
    CountryDialCode("IS", "Iceland", "+354", "🇮🇸"),
    CountryDialCode("IN", "End", "+91", "🇮🇳", searchKeywords = "India Inde"),
    CountryDialCode("ID", "Indonesia", "+62", "🇮🇩"),
    CountryDialCode("IR", "Iran", "+98", "🇮🇷"),
    CountryDialCode("IQ", "Iraq", "+964", "🇮🇶"),
    CountryDialCode("IE", "Ireland", "+353", "🇮🇪"),
    CountryDialCode("IL", "Israel", "+972", "🇮🇱"),
    CountryDialCode("IT", "Itali", "+39", "🇮🇹", searchKeywords = "Italy Italie"),
    CountryDialCode("JP", "Japon", "+81", "🇯🇵", searchKeywords = "Japan"),
    CountryDialCode("JO", "Jordan", "+962", "🇯🇴"),
    CountryDialCode("KZ", "Kazakhstan", "+7", "🇰🇿"),
    CountryDialCode("KE", "Kenya", "+254", "🇰🇪"),
    CountryDialCode("KI", "Kiribati", "+686", "🇰🇮"),
    CountryDialCode("KW", "Kuwait", "+965", "🇰🇼"),
    CountryDialCode("KG", "Kyrgyzstan", "+996", "🇰🇬"),
    CountryDialCode("LA", "Laos", "+856", "🇱🇦"),
    CountryDialCode("LV", "Latvia", "+371", "🇱🇻"),
    CountryDialCode("LB", "Liban", "+961", "🇱🇧", searchKeywords = "Lebanon"),
    CountryDialCode("LS", "Lesotho", "+266", "🇱🇸"),
    CountryDialCode("LR", "Liberia", "+231", "🇱🇷"),
    CountryDialCode("LY", "Libya", "+218", "🇱🇾"),
    CountryDialCode("LI", "Liechtenstein", "+423", "🇱🇮"),
    CountryDialCode("LT", "Lithuania", "+370", "🇱🇹"),
    CountryDialCode("LU", "Luxembourg", "+352", "🇱🇺"),
    CountryDialCode("MO", "Macau", "+853", "🇲🇴"),
    CountryDialCode("MG", "Madagascar", "+261", "🇲🇬"),
    CountryDialCode("MW", "Malawi", "+265", "🇲🇼"),
    CountryDialCode("MY", "Malaysia", "+60", "🇲🇾"),
    CountryDialCode("MV", "Maldives", "+960", "🇲🇻"),
    CountryDialCode("ML", "Mali", "+223", "🇲🇱"),
    CountryDialCode("MT", "Malta", "+356", "🇲🇹"),
    CountryDialCode("MH", "Marshall Islands", "+692", "🇲🇭"),
    CountryDialCode("MQ", "Matinik", "+596", "🇲🇶", searchKeywords = "Martinique"),
    CountryDialCode("MR", "Mauritania", "+222", "🇲🇷"),
    CountryDialCode("MU", "Mauritius", "+230", "🇲🇺"),
    CountryDialCode("FM", "Micronesia", "+691", "🇫🇲"),
    CountryDialCode("MD", "Moldova", "+373", "🇲🇩"),
    CountryDialCode("MC", "Monaco", "+377", "🇲🇨"),
    CountryDialCode("MN", "Mongolia", "+976", "🇲🇳"),
    CountryDialCode("ME", "Montenegro", "+382", "🇲🇪"),
    CountryDialCode("MA", "Maròk", "+212", "🇲🇦", searchKeywords = "Morocco Maroc"),
    CountryDialCode("MZ", "Mozambique", "+258", "🇲🇿"),
    CountryDialCode("MM", "Myanmar", "+95", "🇲🇲"),
    CountryDialCode("NA", "Namibia", "+264", "🇳🇦"),
    CountryDialCode("NR", "Nauru", "+674", "🇳🇷"),
    CountryDialCode("NP", "Nepal", "+977", "🇳🇵"),
    CountryDialCode("NL", "Peyiba", "+31", "🇳🇱", searchKeywords = "Netherlands Pays-Bas"),
    CountryDialCode("NC", "New Caledonia", "+687", "🇳🇨"),
    CountryDialCode("NZ", "New Zealand", "+64", "🇳🇿"),
    CountryDialCode("NI", "Nikaragwa", "+505", "🇳🇮", searchKeywords = "Nicaragua"),
    CountryDialCode("NE", "Niger", "+227", "🇳🇪"),
    CountryDialCode("NG", "Nijerya", "+234", "🇳🇬", searchKeywords = "Nigeria"),
    CountryDialCode("KP", "North Korea", "+850", "🇰🇵"),
    CountryDialCode("MK", "North Macedonia", "+389", "🇲🇰"),
    CountryDialCode("NO", "Norway", "+47", "🇳🇴"),
    CountryDialCode("OM", "Oman", "+968", "🇴🇲"),
    CountryDialCode("PK", "Pakistan", "+92", "🇵🇰"),
    CountryDialCode("PW", "Palau", "+680", "🇵🇼"),
    CountryDialCode("PS", "Palestine", "+970", "🇵🇸"),
    CountryDialCode("PA", "Panama", "+507", "🇵🇦"),
    CountryDialCode("PG", "Papua New Guinea", "+675", "🇵🇬"),
    CountryDialCode("PY", "Paragwe", "+595", "🇵🇾", searchKeywords = "Paraguay"),
    CountryDialCode("PE", "Pewou", "+51", "🇵🇪", searchKeywords = "Peru Perú"),
    CountryDialCode("PH", "Philippines", "+63", "🇵🇭"),
    CountryDialCode("PL", "Poland", "+48", "🇵🇱"),
    CountryDialCode("PT", "Pòtigal", "+351", "🇵🇹", searchKeywords = "Portugal"),
    CountryDialCode("PR", "Pòtoriko", "+1", "🇵🇷", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "Puerto Rico 787 939"),
    CountryDialCode("QA", "Qatar", "+974", "🇶🇦"),
    CountryDialCode("RE", "La Réunion", "+262", "🇷🇪"),
    CountryDialCode("RO", "Romania", "+40", "🇷🇴"),
    CountryDialCode("RU", "Risi", "+7", "🇷🇺", searchKeywords = "Russia"),
    CountryDialCode("RW", "Rwanda", "+250", "🇷🇼"),
    CountryDialCode("KN", "Saint Kitts & Nevis", "+1", "🇰🇳", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "869"),
    CountryDialCode("LC", "Saint Lucia", "+1", "🇱🇨", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "758"),
    CountryDialCode("VC", "Saint Vincent & the Grenadines", "+1", "🇻🇨", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "784"),
    CountryDialCode("WS", "Samoa", "+685", "🇼🇸"),
    CountryDialCode("SM", "San Marino", "+378", "🇸🇲"),
    CountryDialCode("ST", "São Tomé & Príncipe", "+239", "🇸🇹"),
    CountryDialCode("SA", "Saudi Arabia", "+966", "🇸🇦"),
    CountryDialCode("SN", "Senegal", "+221", "🇸🇳"),
    CountryDialCode("RS", "Serbia", "+381", "🇷🇸"),
    CountryDialCode("SC", "Seychelles", "+248", "🇸🇨"),
    CountryDialCode("SL", "Sierra Leone", "+232", "🇸🇱"),
    CountryDialCode("SG", "Singapore", "+65", "🇸🇬"),
    CountryDialCode("SX", "Sint Maarten", "+1", "🇸🇽", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "721"),
    CountryDialCode("SK", "Slovakia", "+421", "🇸🇰"),
    CountryDialCode("SI", "Slovenia", "+386", "🇸🇮"),
    CountryDialCode("SB", "Solomon Islands", "+677", "🇸🇧"),
    CountryDialCode("SO", "Somalia", "+252", "🇸🇴"),
    CountryDialCode("ZA", "Lafrik di Sid", "+27", "🇿🇦", searchKeywords = "South Africa"),
    CountryDialCode("KR", "Kore di Sid", "+82", "🇰🇷", searchKeywords = "South Korea"),
    CountryDialCode("SS", "South Sudan", "+211", "🇸🇸"),
    CountryDialCode("ES", "Espay", "+34", "🇪🇸", minDigitsAfterCode = 9, maxDigitsAfterCode = 9, searchKeywords = "Spain España"),
    CountryDialCode("LK", "Sri Lanka", "+94", "🇱🇰"),
    CountryDialCode("SD", "Sudan", "+249", "🇸🇩"),
    CountryDialCode("SR", "Suriname", "+597", "🇸🇷"),
    CountryDialCode("SE", "Sweden", "+46", "🇸🇪"),
    CountryDialCode("CH", "Swis", "+41", "🇨🇭", searchKeywords = "Switzerland Suisse"),
    CountryDialCode("SY", "Syria", "+963", "🇸🇾"),
    CountryDialCode("TW", "Taiwan", "+886", "🇹🇼"),
    CountryDialCode("TJ", "Tajikistan", "+992", "🇹🇯"),
    CountryDialCode("TZ", "Tanzania", "+255", "🇹🇿"),
    CountryDialCode("TH", "Thailand", "+66", "🇹🇭"),
    CountryDialCode("TL", "Timor-Leste", "+670", "🇹🇱"),
    CountryDialCode("TG", "Togo", "+228", "🇹🇬"),
    CountryDialCode("TO", "Tonga", "+676", "🇹🇴"),
    CountryDialCode("TT", "Trinidad & Tobago", "+1", "🇹🇹", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "868"),
    CountryDialCode("TN", "Tunisia", "+216", "🇹🇳"),
    CountryDialCode("TR", "Tiki", "+90", "🇹🇷", searchKeywords = "Turkey Türkiye"),
    CountryDialCode("TM", "Turkmenistan", "+993", "🇹🇲"),
    CountryDialCode("TC", "Turks & Caicos Islands", "+1", "🇹🇨", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "649"),
    CountryDialCode("TV", "Tuvalu", "+688", "🇹🇻"),
    CountryDialCode("UG", "Uganda", "+256", "🇺🇬"),
    CountryDialCode("UA", "Ikrèn", "+380", "🇺🇦", searchKeywords = "Ukraine"),
    CountryDialCode("AE", "Emira Arab Ini", "+971", "🇦🇪", searchKeywords = "UAE Dubai"),
    CountryDialCode("GB", "Wayòm Ini", "+44", "🇬🇧", minDigitsAfterCode = 10, maxDigitsAfterCode = 10, searchKeywords = "UK United Kingdom England"),
    CountryDialCode("UY", "Irigwe", "+598", "🇺🇾", searchKeywords = "Uruguay"),
    CountryDialCode("UZ", "Uzbekistan", "+998", "🇺🇿"),
    CountryDialCode("VU", "Vanuatu", "+678", "🇻🇺"),
    CountryDialCode("VA", "Vatican City", "+379", "🇻🇦"),
    CountryDialCode("VE", "Venezwela", "+58", "🇻🇪", searchKeywords = "Venezuela"),
    CountryDialCode("VN", "Vietnam", "+84", "🇻🇳"),
    CountryDialCode("YE", "Yemen", "+967", "🇾🇪"),
    CountryDialCode("ZM", "Zambia", "+260", "🇿🇲"),
    CountryDialCode("ZW", "Zimbabwe", "+263", "🇿🇼")
)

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

    fun isValidE164(phone: String): Boolean {
        return E164_REGEX.matches(phone.trim())
    }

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
        val matched = SUPPORTED_COUNTRIES
            .map { it.dialCode }
            .distinct()
            .sortedByDescending { it.length }
            .firstOrNull { trimmed.startsWith(it) }
        return matched ?: fallbackDialCode
    }

    fun maskPhoneHint(phoneE164: String): String {
        val clean = phoneE164.trim()
        if (clean.length <= 4) return clean
        val prefix = if (clean.startsWith("+")) clean.take(4) else clean.take(2)
        val suffix = clean.takeLast(4)
        return "$prefix •••• $suffix"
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
            return Result.failure(
                IllegalArgumentException("Tanpri antre ni ansyen nimewo a ni nouvo nimewo telefòn lan.")
            )
        }

        val defaultDial = resolveDefaultDialCode(currentPhoneE164, fallbackDialCode)
        val normalizedOld = normalizeContactPhoneToE164(oldTrimmed, defaultDial)
            ?: return Result.failure(
                IllegalArgumentException("Ansyen nimewo telefòn lan pa nan yon fòma ki valab.")
            )
        val normalizedNew = normalizeContactPhoneToE164(newTrimmed, defaultDial)
            ?.takeIf { isValidE164(it) }
            ?: return Result.failure(
                IllegalArgumentException("Nouvo nimewo telefòn lan pa valab (egz: +509 3800 0000).")
            )

        val currentTrimmed = currentPhoneE164.trim()
        if (currentTrimmed.isNotEmpty()) {
            val normalizedCurrent = normalizeContactPhoneToE164(currentTrimmed, defaultDial) ?: currentTrimmed
            if (normalizedOld != normalizedCurrent) {
                return Result.failure(
                    IllegalArgumentException("Ansyen nimewo telefòn lan pa koresponn ak nimewo kont ou a.")
                )
            }
            if (normalizedNew == normalizedCurrent) {
                return Result.failure(
                    IllegalArgumentException("Nouvo nimewo telefòn lan dwe diferan de ansyen nimewo a.")
                )
            }
        } else if (normalizedOld == normalizedNew) {
            return Result.failure(
                IllegalArgumentException("Nouvo nimewo telefòn lan dwe diferan de ansyen nimewo a.")
            )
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
        "admin",
        "support",
        "plaspam",
        "growapp",
        "growap",
        "gwowap",
        "gwowup",
        "moderator",
        "system",
        "root",
        "official",
        "security",
        "help",
        "staff",
        "superadmin",
        "super_admin",
        "verified"
    )

    val PROTECTED_BRAND_ROOTS = listOf(
        "plaspam",
        "growapp",
        "growap",
        "gwowap",
        "gwowup"
    )

    val DECEPTIVE_PREFIXES = listOf(
        "admin_",
        "support_",
        "official_",
        "moderator_",
        "system_",
        "root_",
        "security_",
        "staff_",
        "help_",
        "superadmin_",
        "super_admin_",
        "verified_",
        "gwow_official",
        "gwow_admin",
        "gwow_support",
        "gwow_staff",
        "gwow_system",
        "gwow_mod",
        "gwow_team",
        "gwow_help",
        "grow_official",
        "grow_admin",
        "grow_support",
        "grow_staff",
        "grow_system"
    )

    val DECEPTIVE_SUFFIXES = listOf(
        "_admin",
        "_support",
        "_official",
        "_moderator",
        "_system",
        "_root",
        "_security",
        "_staff",
        "_help",
        "_superadmin",
        "_super_admin",
        "_verified",
        "official_gwow",
        "admin_gwow",
        "support_gwow",
        "staff_gwow",
        "system_gwow"
    )

    private val ALLOWED_CHARS_REGEX = Regex("^[a-zA-Z0-9_]+$")

    fun normalize(raw: String): String {
        return raw.trim().removePrefix("@").lowercase(Locale.US)
    }

    fun isProtectedBrandOrDeceptive(normalized: String): Boolean {
        if (normalized in RESERVED_USERNAMES) return true
        val collapsed = normalized.replace("_", "")
        if (PROTECTED_BRAND_ROOTS.any { brand -> normalized.contains(brand) || collapsed.contains(brand) }) {
            return true
        }
        if (DECEPTIVE_PREFIXES.any { prefix -> normalized.startsWith(prefix) }) {
            return true
        }
        if (DECEPTIVE_SUFFIXES.any { suffix -> normalized.endsWith(suffix) }) {
            return true
        }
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
                "Non itilizatè '@$normalized' rezève (Plaspam / GrowApp / pre-fix oswa sur-fix ofisyèl). Sèl Super Admin ki gen dwa kreye yon non itilizatè konsa."
            )
            else -> UsernameValidationResult.Valid(username = cleaned, normalizedUsername = normalized)
        }
    }
}

data class DiscoveredContact(
    val uid: String,
    val contactNameInPhone: String,
    val username: String,
    val displayName: String,
    val profilePhoto: String,
    val isVerified: Boolean
)

enum class UserReportReason(
    val wireValue: String,
    val title: String,
    val subtitle: String
) {
    SPAM(
        wireValue = "spam",
        title = "Spam oswa Kont Otomatik",
        subtitle = "Kont k ap voye lyen sispèk, piblisite fòse oswa aktivite robo"
    ),
    HARASSMENT(
        wireValue = "harassment",
        title = "Asèlman oswa Entimidasyon",
        subtitle = "Menase, joure oswa atake yon moun sou platfòm nan"
    ),
    HATE_SPEECH(
        wireValue = "hate_speech",
        title = "Diskou Rayisman oswa Vyolans",
        subtitle = "Kontni ki ankouraje vyolans, diskriminasyon oswa rayisman"
    ),
    IMPERSONATION(
        wireValue = "impersonation",
        title = "Usurpasyon Idantite / Fo Kont",
        subtitle = "Fè pase pou yon lòt kreyatè oswa yon kont ofisyèl Plaspam"
    ),
    MISINFORMATION(
        wireValue = "misinformation",
        title = "Enfòmasyon Fo oswa Konplo (Scam)",
        subtitle = "Fwòd finansye, fo pwomès, oswa enfòmasyon danjere"
    ),
    INAPPROPRIATE_CONTENT(
        wireValue = "inappropriate_content",
        title = "Kontni Enapwopriye oswa Sansib",
        subtitle = "Foto, videyo oswa biyografi ki vyole règ kominote a"
    ),
    OTHER(
        wireValue = "other",
        title = "Lòt Rezon Sekirite",
        subtitle = "Yon lòt pwoblèm ki mande revizyon ekip moderasyon an"
    );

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

