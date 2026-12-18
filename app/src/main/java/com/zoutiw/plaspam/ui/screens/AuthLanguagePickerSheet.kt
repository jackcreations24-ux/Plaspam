package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal data class AppLanguageOption(
    val code: String,
    val label: String,
    val subtitle: String,
    val welcomeTitle: String = "Byenvini sou Plaspam",
    val readPrefix: String = "Li ",
    val privacyPolicyLabel: String = "politik ak konfidansyalite",
    val middleText: String = " nou an. Klike pou \"Asepte epi kontinye\" pou aksepte ",
    val termsOfServiceLabel: String = "règ ak kondisyon sèvis yo.",
    val acceptButtonLabel: String = "Asepte epi kontinye",
    val line1Suffix: String = "",
    val line2Text: String = "",
    val line3Prefix: String = "",
    val line3Suffix: String = ""
) {
    val resolvedLine1Suffix: String
        get() {
            if (line1Suffix.isNotBlank()) return line1Suffix
            return when (code) {
                "ht" -> " nou an."
                "en", "es", "pt", "de", "it", "nl", "ru", "ro", "pl", "uk", "el", "cs", "sv", "no", "da", "fi", "hu", "fr", "ar", "fa", "ur" -> "."
                "zh-CN", "zh-TW", "ja" -> "。"
                else -> {
                    val dot = middleText.indexOfAny(charArrayOf('.', '。'))
                    if (dot >= 0) middleText.substring(0, dot + 1).trim() else ""
                }
            }
        }

    val resolvedLine2Text: String
        get() {
            if (line2Text.isNotBlank()) return line2Text
            return when (code) {
                "ht" -> "Klike pou \"$acceptButtonLabel\""
                "fr" -> "Cliquez sur « $acceptButtonLabel »"
                "en" -> "Click \"$acceptButtonLabel\""
                "es" -> "Haz clic en \"$acceptButtonLabel\""
                "pt" -> "Clique em \"$acceptButtonLabel\""
                "de" -> "Tippen Sie auf „$acceptButtonLabel“"
                "it" -> "Tocca \"$acceptButtonLabel\""
                "nl" -> "Tik op '$acceptButtonLabel'"
                "ru" -> "Нажмите «$acceptButtonLabel»"
                "ar" -> "اضغط على \"$acceptButtonLabel\""
                "zh-CN", "zh-TW" -> "点击“$acceptButtonLabel”"
                "ja" -> "「$acceptButtonLabel」をタップすると"
                "ko" -> "'$acceptButtonLabel'을 탭하면"
                "hi" -> "\"$acceptButtonLabel\" पर टैप करें"
                "tr" -> "\"$acceptButtonLabel\"e dokunun"
                else -> "Klike pou \"$acceptButtonLabel\""
            }
        }

    val resolvedLine3Prefix: String
        get() {
            if (line3Prefix.isNotBlank()) return line3Prefix
            return when (code) {
                "ht" -> "pou aksepte "
                "fr" -> "pour accepter les "
                "en" -> "to accept the "
                "es" -> "para aceptar las "
                "pt" -> "para aceitar os "
                "de" -> "um die "
                "it" -> "per accettare i "
                "nl" -> "om de "
                "ru" -> "чтобы принять "
                "ar" -> "لقبول "
                "zh-CN", "zh-TW" -> "即表示您接受"
                "ko", "hi", "tr" -> ""
                else -> "pou aksepte "
            }
        }

    val resolvedLine3Suffix: String
        get() {
            if (line3Suffix.isNotBlank()) return line3Suffix
            return when (code) {
                "ko" -> "에 동의하게 됩니다."
                "hi" -> " को स्वीकार करने के लिए।"
                "tr" -> " kabul etmek için."
                else -> ""
            }
        }
}

internal val APP_LANGUAGES = listOf(
    AppLanguageOption("ht", "Kreyòl Ayisyen", "Haitian Creole", "Byenvini sou Plaspam", "Li ", "politik ak konfidansyalite", " nou an. Klike pou \"Asepte epi kontinye\" pou aksepte ", "règ ak kondisyon sèvis yo.", "Asepte epi kontinye", " nou an.", "Klike pou \"Asepte epi kontinye\"", "pou aksepte "),
    AppLanguageOption("fr", "Français", "French", "Bienvenue sur Plaspam", "Veuillez lire notre ", "politique de confidentialité", ". Appuyez sur « Accepter et continuer » pour accepter les ", "conditions d'utilisation.", "Accepter et continuer", ".", "Cliquez sur « Accepter et continuer »", "pour accepter les "),
    AppLanguageOption("en", "English", "English", "Welcome to Plaspam", "Read our ", "Privacy Policy", ". Tap \"Agree and continue\" to accept the ", "Terms of Service.", "Agree and continue", ".", "Click \"Agree and continue\"", "to accept the "),
    AppLanguageOption("es", "Español", "Spanish", "Te damos la bienvenida a Plaspam", "Lee nuestra ", "Política de privacidad", ". Toca \"Aceptar y continuar\" para aceptar las ", "Condiciones del servicio.", "Aceptar y continuar", ".", "Haz clic en \"Aceptar y continuar\"", "para aceptar las "),
    AppLanguageOption("pt", "Português", "Portuguese", "Bem-vindo ao Plaspam", "Leia nossa ", "Política de Privacidade", ". Toque em \"Concordar e continuar\" para aceitar os ", "Termos de Serviço.", "Concordar e continuar", ".", "Clique em \"Concordar e continuar\"", "para aceitar os "),
    AppLanguageOption("de", "Deutsch", "German", "Willkommen bei Plaspam", "Lesen Sie unsere ", "Datenschutzrichtlinie", ". Tippen Sie auf „Zustimmen und fortfahren“, um die ", "Nutzungsbedingungen zu akzeptieren.", "Zustimmen und fortfahren"),
    AppLanguageOption("it", "Italiano", "Italian", "Benvenuto su Plaspam", "Leggi la nostra ", "Informativa sulla privacy", ". Tocca \"Accetta e continua\" per accettare i ", "Termini di servizio.", "Accetta e continua"),
    AppLanguageOption("nl", "Nederlands", "Dutch", "Welkom bij Plaspam", "Lees ons ", "Privacybeleid", ". Tik op 'Akkoord en doorgaan' om de ", "Servicevoorwaarden te accepteren.", "Akkoord en doorgaan"),
    AppLanguageOption("ru", "Русский", "Russian", "Добро пожаловать в Plaspam", "Ознакомьтесь с нашей ", "Политикой конфиденциальности", ". Нажмите «Принять и продолжить», чтобы принять ", "Условия использования.", "Принять и продолжить"),
    AppLanguageOption("ar", "العربية", "Arabic", "مرحباً بك في Plaspam", "اقرأ ", "سياسة الخصوصية", ". اضغط على \"الموافقة والمتابعة\" لقبول ", "شروط الخدمة.", "الموافقة والمتابعة"),
    AppLanguageOption("zh-CN", "中文 (简体)", "Chinese Simplified", "欢迎使用 Plaspam", "请阅读我们的", "隐私政策", "。点击“同意并继续”即表示您接受", "服务条款。", "同意并继续"),
    AppLanguageOption("zh-TW", "中文 (繁體)", "Chinese Traditional", "歡迎使用 Plaspam", "請閱讀我們的", "隱私權政策", "。點選「同意並繼續」即表示您接受", "服務條款。", "同意并继续"),
    AppLanguageOption("ja", "日本語", "Japanese", "Plaspamへようこそ", "当社の", "プライバシーポリシー", "をお読みください。「同意して続行」をタップすると", "利用規約に同意したことになります。", "同意して続行"),
    AppLanguageOption("ko", "한국어", "Korean", "Plaspam에 오신 것을 환영합니다", "당사의 ", "개인정보 처리방침", "을 읽어보세요. '동의 및 계속'을 탭하면 ", "서비스 약관에 동의하게 됩니다.", "동의 및 계속"),
    AppLanguageOption("hi", "हिन्दी", "Hindi", "Plaspam में आपका स्वागत है", "हमारी ", "गोपनीयता नीति", " पढ़ें। ", "सेवा की शर्तों को स्वीकार करने के लिए \"सहमत हों और जारी रखें\" पर टैप करें।", "सहमत हों और जारी रखें"),
    AppLanguageOption("bn", "বাংলা", "Bengali"),
    AppLanguageOption("pa", "ਪੰਜਾਬੀ", "Punjabi"),
    AppLanguageOption("tr", "Türkçe", "Turkish", "Plaspam'e Hoş Geldiniz", "Lütfen ", "Gizlilik Politikamızı", " okuyun. ", "Hizmet Şartları'nı kabul etmek için \"Kabul et ve devam et\"e dokunun.", "Kabul et ve devam et"),
    AppLanguageOption("vi", "Tiếng Việt", "Vietnamese"),
    AppLanguageOption("th", "ไทย", "Thai"),
    AppLanguageOption("id", "Bahasa Indonesia", "Indonesian"),
    AppLanguageOption("ms", "Bahasa Melayu", "Malay"),
    AppLanguageOption("tl", "Filipino", "Tagalog"),
    AppLanguageOption("sw", "Kiswahili", "Swahili"),
    AppLanguageOption("yo", "Yorùbá", "Yoruba"),
    AppLanguageOption("ig", "Igbo", "Igbo"),
    AppLanguageOption("ha", "Hausa", "Hausa"),
    AppLanguageOption("am", "አማርኛ", "Amharic"),
    AppLanguageOption("zu", "isiZulu", "Zulu"),
    AppLanguageOption("xh", "isiXhosa", "Xhosa"),
    AppLanguageOption("af", "Afrikaans", "Afrikaans"),
    AppLanguageOption("pl", "Polski", "Polish"),
    AppLanguageOption("uk", "Українська", "Ukrainian"),
    AppLanguageOption("ro", "Română", "Romanian"),
    AppLanguageOption("el", "Ελληνικά", "Greek"),
    AppLanguageOption("cs", "Čeština", "Czech"),
    AppLanguageOption("sv", "Svenska", "Swedish"),
    AppLanguageOption("no", "Norsk", "Norwegian"),
    AppLanguageOption("da", "Dansk", "Danish"),
    AppLanguageOption("fi", "Suomi", "Finnish"),
    AppLanguageOption("hu", "Magyar", "Hungarian"),
    AppLanguageOption("he", "עברית", "Hebrew"),
    AppLanguageOption("fa", "فارسی", "Persian"),
    AppLanguageOption("ur", "اردو", "Urdu"),
    AppLanguageOption("ta", "தமிழ்", "Tamil"),
    AppLanguageOption("te", "తెలుగు", "Telugu"),
    AppLanguageOption("mr", "मराठी", "Marathi"),
    AppLanguageOption("gu", "ગુજરાતી", "Gujarati"),
    AppLanguageOption("kn", "ಕನ್ನಡ", "Kannada"),
    AppLanguageOption("ml", "മലയാളം", "Malayalam"),
    AppLanguageOption("ne", "नेपाली", "Nepali"),
    AppLanguageOption("si", "සිංහල", "Sinhala"),
    AppLanguageOption("my", "မြန်မာ", "Burmese"),
    AppLanguageOption("km", "ខ្មែរ", "Khmer")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LanguagePickerBottomSheet(
    languages: List<AppLanguageOption>,
    selectedLanguageCode: String,
    onSelectLanguage: (AppLanguageOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filteredLanguages = remember(languages, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) languages else {
            languages.filter { lang ->
                lang.label.contains(q, ignoreCase = true) ||
                    lang.subtitle.contains(q, ignoreCase = true) ||
                    lang.code.contains(q, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .navigationBarsPadding()
                .testTag("language_picker_sheet")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Chwazi lang aplikasyon an",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Chèche yon lang", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Efase",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("language_search_input")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = filteredLanguages, key = { it.code }) { lang ->
                    val isSelected = lang.code.equals(selectedLanguageCode, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLanguage(lang) }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lang.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Lang chwazi",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
