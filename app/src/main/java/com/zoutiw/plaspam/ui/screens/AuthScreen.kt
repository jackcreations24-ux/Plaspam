package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import com.zoutiw.plaspam.util.ProfilePhotoManager
import com.zoutiw.plaspam.util.ProfilePhotoSetupSheet
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.auth.UsernameAvailabilityState
import com.zoutiw.plaspam.auth.attemptAutoSignIn
import com.zoutiw.plaspam.auth.onGoogleSignInClicked
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamAmber
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.ui.theme.PlaspamSecondaryAccent
import com.zoutiw.plaspam.ui.theme.PlaspamSubtleSurface
import com.zoutiw.plaspam.ui.theme.PlaspamWhiteBackground
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.DeviceCountryDetector
import kotlinx.coroutines.launch

internal data class WelcomeLanguageOption(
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
                "en", "es", "pt", "de", "it", "nl", "ru", "ro", "pl", "uk", "el", "cs", "sv", "no", "da", "fi", "hu" -> "."
                "fr" -> "."
                "zh-CN", "zh-TW", "ja" -> "。"
                "ar", "fa", "ur" -> "."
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
                "ko" -> ""
                "hi" -> ""
                "tr" -> ""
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

internal val WELCOME_LANGUAGES = listOf(
    WelcomeLanguageOption(
        code = "ht",
        label = "Kreyòl Ayisyen",
        subtitle = "Haitian Creole",
        welcomeTitle = "Byenvini sou Plaspam",
        readPrefix = "Li ",
        privacyPolicyLabel = "politik ak konfidansyalite",
        line1Suffix = " nou an.",
        line2Text = "Klike pou \"Asepte epi kontinye\"",
        line3Prefix = "pou aksepte ",
        middleText = " nou an. Klike pou \"Asepte epi kontinye\" pou aksepte ",
        termsOfServiceLabel = "règ ak kondisyon sèvis yo.",
        acceptButtonLabel = "Asepte epi kontinye"
    ),
    WelcomeLanguageOption(
        code = "fr",
        label = "Français",
        subtitle = "French",
        welcomeTitle = "Bienvenue sur Plaspam",
        readPrefix = "Veuillez lire notre ",
        privacyPolicyLabel = "politique de confidentialité",
        line1Suffix = ".",
        line2Text = "Cliquez sur « Accepter et continuer »",
        line3Prefix = "pour accepter les ",
        middleText = ". Appuyez sur « Accepter et continuer » pour accepter les ",
        termsOfServiceLabel = "conditions d'utilisation.",
        acceptButtonLabel = "Accepter et continuer"
    ),
    WelcomeLanguageOption(
        code = "en",
        label = "English",
        subtitle = "English",
        welcomeTitle = "Welcome to Plaspam",
        readPrefix = "Read our ",
        privacyPolicyLabel = "Privacy Policy",
        line1Suffix = ".",
        line2Text = "Click \"Agree and continue\"",
        line3Prefix = "to accept the ",
        middleText = ". Tap \"Agree and continue\" to accept the ",
        termsOfServiceLabel = "Terms of Service.",
        acceptButtonLabel = "Agree and continue"
    ),
    WelcomeLanguageOption(
        code = "es",
        label = "Español",
        subtitle = "Spanish",
        welcomeTitle = "Te damos la bienvenida a Plaspam",
        readPrefix = "Lee nuestra ",
        privacyPolicyLabel = "Política de privacidad",
        line1Suffix = ".",
        line2Text = "Haz clic en \"Aceptar y continuar\"",
        line3Prefix = "para aceptar las ",
        middleText = ". Toca \"Aceptar y continuar\" para aceptar las ",
        termsOfServiceLabel = "Condiciones del servicio.",
        acceptButtonLabel = "Aceptar y continuar"
    ),
    WelcomeLanguageOption(
        code = "pt",
        label = "Português",
        subtitle = "Portuguese",
        welcomeTitle = "Bem-vindo ao Plaspam",
        readPrefix = "Leia nossa ",
        privacyPolicyLabel = "Política de Privacidade",
        line1Suffix = ".",
        line2Text = "Clique em \"Concordar e continuar\"",
        line3Prefix = "para aceitar os ",
        middleText = ". Toque em \"Concordar e continuar\" para aceitar os ",
        termsOfServiceLabel = "Termos de Serviço.",
        acceptButtonLabel = "Concordar e continuar"
    ),
    WelcomeLanguageOption("de", "Deutsch", "German", "Willkommen bei Plaspam", "Lesen Sie unsere ", "Datenschutzrichtlinie", ". Tippen Sie auf „Zustimmen und fortfahren“, um die ", "Nutzungsbedingungen zu akzeptieren.", "Zustimmen und fortfahren"),
    WelcomeLanguageOption("it", "Italiano", "Italian", "Benvenuto su Plaspam", "Leggi la nostra ", "Informativa sulla privacy", ". Tocca \"Accetta e continua\" per accettare i ", "Termini di servizio.", "Accetta e continua"),
    WelcomeLanguageOption("nl", "Nederlands", "Dutch", "Welkom bij Plaspam", "Lees ons ", "Privacybeleid", ". Tik op 'Akkoord en doorgaan' om de ", "Servicevoorwaarden te accepteren.", "Akkoord en doorgaan"),
    WelcomeLanguageOption("ru", "Русский", "Russian", "Добро пожаловать в Plaspam", "Ознакомьтесь с нашей ", "Политикой конфиденциальности", ". Нажмите «Принять и продолжить», чтобы принять ", "Условия использования.", "Принять и продолжить"),
    WelcomeLanguageOption("ar", "العربية", "Arabic", "مرحباً بك في Plaspam", "اقرأ ", "سياسة الخصوصية", ". اضغط على \"الموافقة والمتابعة\" لقبول ", "شروط الخدمة.", "الموافقة والمتابعة"),
    WelcomeLanguageOption("zh-CN", "中文 (简体)", "Chinese Simplified", "欢迎使用 Plaspam", "请阅读我们的", "隐私政策", "。点击“同意并继续”即表示您接受", "服务条款。", "同意并继续"),
    WelcomeLanguageOption("zh-TW", "中文 (繁體)", "Chinese Traditional", "歡迎使用 Plaspam", "請閱讀我們的", "隱私權政策", "。點選「同意並繼續」即表示您接受", "服務條款。", "同意並繼續"),
    WelcomeLanguageOption("ja", "日本語", "Japanese", "Plaspamへようこそ", "当社の", "プライバシーポリシー", "をお読みください。「同意して続行」をタップすると", "利用規約に同意したことになります。", "同意して続行"),
    WelcomeLanguageOption("ko", "한국어", "Korean", "Plaspam에 오신 것을 환영합니다", "당사의 ", "개인정보 처리방침", "을 읽어보세요. '동의 및 계속'을 탭하면 ", "서비스 약관에 동의하게 됩니다.", "동의 및 계속"),
    WelcomeLanguageOption("hi", "हिन्दी", "Hindi", "Plaspam में आपका स्वागत है", "हमारी ", "गोपनीयता नीति", " पढ़ें। ", "सेवा की शर्तों को स्वीकार करने के लिए \"सहमत हों और जारी रखें\" पर टैप करें।", "सहमत हों और जारी रखें"),
    WelcomeLanguageOption("bn", "বাংলা", "Bengali"),
    WelcomeLanguageOption("pa", "ਪੰਜਾਬੀ", "Punjabi"),
    WelcomeLanguageOption("tr", "Türkçe", "Turkish", "Plaspam'e Hoş Geldiniz", "Lütfen ", "Gizlilik Politikamızı", " okuyun. ", "Hizmet Şartları'nı kabul etmek için \"Kabul et ve devam et\"e dokunun.", "Kabul et ve devam et"),
    WelcomeLanguageOption("vi", "Tiếng Việt", "Vietnamese"),
    WelcomeLanguageOption("th", "ไทย", "Thai"),
    WelcomeLanguageOption("id", "Bahasa Indonesia", "Indonesian"),
    WelcomeLanguageOption("ms", "Bahasa Melayu", "Malay"),
    WelcomeLanguageOption("tl", "Filipino", "Tagalog"),
    WelcomeLanguageOption("sw", "Kiswahili", "Swahili"),
    WelcomeLanguageOption("yo", "Yorùbá", "Yoruba"),
    WelcomeLanguageOption("ig", "Igbo", "Igbo"),
    WelcomeLanguageOption("ha", "Hausa", "Hausa"),
    WelcomeLanguageOption("am", "አማርኛ", "Amharic"),
    WelcomeLanguageOption("zu", "isiZulu", "Zulu"),
    WelcomeLanguageOption("xh", "isiXhosa", "Xhosa"),
    WelcomeLanguageOption("af", "Afrikaans", "Afrikaans"),
    WelcomeLanguageOption("pl", "Polski", "Polish"),
    WelcomeLanguageOption("uk", "Українська", "Ukrainian"),
    WelcomeLanguageOption("ro", "Română", "Romanian"),
    WelcomeLanguageOption("el", "Ελληνικά", "Greek"),
    WelcomeLanguageOption("cs", "Čeština", "Czech"),
    WelcomeLanguageOption("sv", "Svenska", "Swedish"),
    WelcomeLanguageOption("no", "Norsk", "Norwegian"),
    WelcomeLanguageOption("da", "Dansk", "Danish"),
    WelcomeLanguageOption("fi", "Suomi", "Finnish"),
    WelcomeLanguageOption("hu", "Magyar", "Hungarian"),
    WelcomeLanguageOption("he", "עברית", "Hebrew"),
    WelcomeLanguageOption("fa", "فارسی", "Persian"),
    WelcomeLanguageOption("ur", "اردو", "Urdu"),
    WelcomeLanguageOption("ta", "தமிழ்", "Tamil"),
    WelcomeLanguageOption("te", "తెలుగు", "Telugu"),
    WelcomeLanguageOption("mr", "मराठी", "Marathi"),
    WelcomeLanguageOption("gu", "ગુજરાતી", "Gujarati"),
    WelcomeLanguageOption("kn", "ಕನ್ನಡ", "Kannada"),
    WelcomeLanguageOption("ml", "മലയാളം", "Malayalam"),
    WelcomeLanguageOption("ne", "नेपाली", "Nepali"),
    WelcomeLanguageOption("si", "සිංහල", "Sinhala"),
    WelcomeLanguageOption("my", "မြန်မာ", "Burmese"),
    WelcomeLanguageOption("km", "ខ្មែរ", "Khmer")
)

@Composable
fun AuthScreen(
    state: AuthUiState,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onUnlockBiometric: () -> Unit,
    authViewModel: AuthViewModel? = null,
    activity: Activity? = null,
    settingsManager: com.zoutiw.plaspam.data.settings.SettingsManager? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedActivity = activity ?: (context as? Activity)
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val canNavigateBack = state.step in setOf(
        AuthStep.PHONE_INPUT,
        AuthStep.OTP_VERIFY,
        AuthStep.PROFILE_SETUP,
        AuthStep.CONTACT_DISCOVERY
    )
    BackHandler(enabled = canNavigateBack && !state.isSessionLockedLocally) {
        authViewModel?.navigateBackInAuthFlow()
    }

    LaunchedEffect(Unit) {
        if (!state.isSessionLockedLocally && state.step == AuthStep.WELCOME) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {},
                scope = coroutineScope
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("auth_form_card")
    ) {
        if (state.isSessionLockedLocally) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                BiometricLockedView(onUnlockBiometric = onUnlockBiometric)
            }
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = true)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(160))
                    },
                    label = "auth_step_transition",
                    modifier = Modifier.fillMaxSize()
                ) { currentStep ->
                    when (currentStep) {
                        AuthStep.LOADING -> AuthLoadingStepView(
                            onFallbackAction = {
                                authViewModel?.navigateBackInAuthFlow() ?: onAuthError("Tanpri rekonekte pou w kontinye.")
                            }
                        )
                        AuthStep.WELCOME, AuthStep.UNAUTHENTICATED -> WelcomeStepView(
                            isLoading = state.isLoading,
                            onStartPhoneAuth = { authViewModel?.startPhoneRegistrationFlow() },
                            onAuthSuccess = onAuthSuccess,
                            onAuthError = onAuthError,
                            settingsManager = settingsManager
                        )
                        AuthStep.PHONE_INPUT -> GoogleSignInCountryStepView(
                            state = state,
                            onBack = { authViewModel?.navigateBackInAuthFlow() },
                            onSelectCountry = { authViewModel?.selectCountry(it) },
                            onClearCountry = { authViewModel?.clearOptionalCountry() },
                            onDetectCountryWithLocation = authViewModel?.let { vm ->
                                { vm.detectCountryFromDeviceLocation(context) }
                            },
                            onLocationPermissionDenied = {
                                authViewModel?.onLocationPermissionDenied()
                            },
                            onAuthSuccess = onAuthSuccess,
                            onAuthError = onAuthError,
                            onGoogleSignInStarted = { authViewModel?.setGoogleLoading(true) },
                            onGoogleSignInEnded = { authViewModel?.setGoogleLoading(false) }
                        )
                        AuthStep.OTP_VERIFY -> OtpVerificationStepView(
                            state = state,
                            onBack = { authViewModel?.navigateBackInAuthFlow() },
                            onOtpChanged = { authViewModel?.onOtpInputChanged(it) },
                            onVerifyClicked = { authViewModel?.verifyOtpCode() },
                            onResendClicked = {
                                if (resolvedActivity != null) {
                                    authViewModel?.requestPhoneVerificationCode(resolvedActivity, isResend = true)
                                }
                            }
                        )
                        AuthStep.USERNAME_SETUP -> UsernameSetupStepView(
                            state = state,
                            onUsernameChanged = { authViewModel?.onUsernameInputChanged(it) },
                            onSubmitUsername = { authViewModel?.submitUniqueUsername() },
                            onLogout = { authViewModel?.logout(context) }
                        )
                        AuthStep.PROFILE_SETUP -> ProfileSetupStepView(
                            state = state,
                            onBack = { authViewModel?.navigateBackInAuthFlow() },
                            onDisplayNameChanged = { authViewModel?.onDisplayNameChanged(it) },
                            onBioChanged = { authViewModel?.onBioInputChanged(it) },
                            onPhotoSelected = { authViewModel?.onProfilePhotoSelected(it) },
                            onPrivacyChanged = { discoverable, showPhone ->
                                authViewModel?.onPrivacyToggleChanged(discoverable, showPhone)
                            },
                            onSubmitProfile = { authViewModel?.submitProfileSetup() }
                        )
                        AuthStep.CONTACT_DISCOVERY -> ContactDiscoveryStepView(
                            state = state,
                            onRunContactDiscovery = { authViewModel?.runOptionalContactDiscovery(context) },
                            onFinishOnboarding = { authViewModel?.finishOnboardingToMainApp() }
                        )
                        AuthStep.ACCOUNT_RESTRICTED -> AccountRestrictedStepView(
                            state = state,
                            onLogout = { authViewModel?.logout(context) }
                        )
                        AuthStep.AUTHENTICATED -> AuthLoadingStepView()
                    }
                }
            }

            AnimatedVisibility(visible = !state.infoMessage.isNullOrBlank()) {
                Text(
                    text = state.infoMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("auth_info_banner")
                )
            }

            AnimatedVisibility(visible = !state.errorMessage.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("auth_error_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Erè",
                        tint = PlaspamRose,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = PlaspamRose,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.testTag("auth_error_text")
                    )
                }
            }
        }
    }
}

@Composable
private fun BiometricLockedView(onUnlockBiometric: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(24.dp)
            .testTag("session_locked_card"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
private fun AuthLoadingStepView(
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
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "N ap verifye sesyon sekirite Plaspam ou...",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (showRecovery && onFallbackAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                OutlinedButton(onClick = onFallbackAction) {
                    Text("Kontinye oswa Retounen", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeStepView(
    isLoading: Boolean = false,
    onStartPhoneAuth: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    settingsManager: com.zoutiw.plaspam.data.settings.SettingsManager? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val sessionPersistence = remember(context) { com.zoutiw.plaspam.auth.SessionPersistenceManager(context) }
    val effectiveSettingsManager = settingsManager ?: remember(context) { com.zoutiw.plaspam.data.settings.SettingsManager(context) }

    var moreMenuExpanded by remember { mutableStateOf(false) }
    var selectedLangCode by rememberSaveable { mutableStateOf(sessionPersistence.getWelcomeLanguageCode()) }
    var showLanguageBottomSheet by remember { mutableStateOf(false) }
    var legalDialogType by remember { mutableStateOf<String?>(null) }

    // Senkwonize reyaktivman ak SettingsManager lè lang la chanje nan Paramèt & Preferans
    val appSettings by effectiveSettingsManager.settings.collectAsState()
    LaunchedEffect(appSettings.language) {
        val currentCode = effectiveSettingsManager.getLanguageCode()
        if (selectedLangCode != currentCode) {
            selectedLangCode = currentCode
        }
    }

    val currentLang = remember(selectedLangCode) {
        WELCOME_LANGUAGES.firstOrNull { it.code.equals(selectedLangCode, ignoreCase = true) } ?: WELCOME_LANGUAGES.first()
    }

    if (showLanguageBottomSheet) {
        LanguagePickerBottomSheet(
            languages = WELCOME_LANGUAGES,
            selectedLanguageCode = selectedLangCode,
            onSelectLanguage = { lang ->
                selectedLangCode = lang.code
                sessionPersistence.saveWelcomeLanguageCode(lang.code)
                effectiveSettingsManager.setLanguageCode(lang.code)
                showLanguageBottomSheet = false
            },
            onDismiss = { showLanguageBottomSheet = false }
        )
    }

    if (legalDialogType != null) {
        val isPrivacy = legalDialogType == "privacy"
        AlertDialog(
            onDismissRequest = { legalDialogType = null },
            title = {
                Text(
                    text = if (isPrivacy) "Politik ak Konfidansyalite" else "Tèm Kondisyon Sèvis",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = if (isPrivacy) {
                        "Plaspam pwoteje done pèsonèl ou ak vi prive ou. Koneksyon an fèt an sekirite dirèkteman ak kont Google ou. Si w chwazi pèmèt lokalizasyon pou detekte peyi w otomatikman, se sèlman non peyi a ki itilize pou pèsonalize eksperyans lokal ou — pozisyon egzak aparèy ou pa janm estoke ni pataje."
                    } else {
                        "Lè w itilize Plaspam, ou angaje w pou respekte kominote a, pa kreye fo kont, epi pa pibliye kontni ki vyole règ sekirite platfòm nan. Chak kont konekte an sekirite ak Google epi asosye ak yon @username inik."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { legalDialogType = null }) {
                    Text("Mwen Konprann", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("welcome_step_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. HEADER: Menu (...) vetikal sèlman (san logo ni tit app la nan header a)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Box {
                IconButton(
                    onClick = { moreMenuExpanded = true },
                    modifier = Modifier.testTag("welcome_more_menu_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = moreMenuExpanded,
                    onDismissRequest = { moreMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Èd & Sipò") },
                        onClick = {
                            moreMenuExpanded = false
                            legalDialogType = "terms"
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Politik ak Konfidansyalite") },
                        onClick = {
                            moreMenuExpanded = false
                            legalDialogType = "privacy"
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Kontinye ak Google") },
                        onClick = {
                            moreMenuExpanded = false
                            onStartPhoneAuth()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 2. LOGO AK TI DESEN ANIME (Animated Hero Illustration)
        WelcomeAnimatedIllustration(
            modifier = Modifier
                .size(220.dp)
                .testTag("welcome_animated_illustration")
        )

        Spacer(modifier = Modifier.weight(1f))

        // 3. PRÈSKE NAN PATI ANBA:
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentLang.welcomeTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Deskripsyon an 3 liy aliyen an sant (position centered) anba tit byenvini an
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("welcome_legal_description_container"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Liy 1: Li [politik ak konfidansyalite] nou an.
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentLang.readPrefix,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currentLang.privacyPolicyLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { legalDialogType = "privacy" }
                            .testTag("privacy_policy_text_btn")
                    )
                    if (currentLang.resolvedLine1Suffix.isNotBlank()) {
                        Text(
                            text = currentLang.resolvedLine1Suffix,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.5.dp))

                // Liy 2: Klike pou "Asepte epi kontinye"
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentLang.resolvedLine2Text,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("welcome_accept_instruction_text")
                    )
                }

                Spacer(modifier = Modifier.height(2.5.dp))

                // Liy 3: pou aksepte [règ ak kondisyon sèvis yo.]
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (currentLang.resolvedLine3Prefix.isNotBlank()) {
                        Text(
                            text = currentLang.resolvedLine3Prefix,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = currentLang.termsOfServiceLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { legalDialogType = "terms" }
                            .testTag("terms_of_service_text_btn")
                    )
                    if (currentLang.resolvedLine3Suffix.isNotBlank()) {
                        Text(
                            text = currentLang.resolvedLine3Suffix,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bouton pou chanje lang la anba tèks politik/tèm nan
            TextButton(
                onClick = { showLanguageBottomSheet = true },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("welcome_language_selector_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = "Lang",
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = currentLang.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bouton "Asepte epi kontinye"
            Button(
                onClick = onStartPhoneAuth,
                enabled = !isLoading,
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = if (isLoading) MaterialTheme.colorScheme.primary.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    disabledContentColor = if (isLoading) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("welcome_phone_continue_btn")
            ) {
                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(20.dp)
                                .testTag("welcome_continue_loading_spinner"),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.4.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Tanpri tann...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                } else {
                    Text(
                        text = currentLang.acceptButtonLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeAnimatedIllustration(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_illustration")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = PlaspamEmerald
    val accentColor = PlaspamAmber

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.minDimension <= 1f) return@Canvas
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = (size.minDimension * 0.38f).coerceAtLeast(1f)
            val glowRadius = (baseRadius * 1.25f * pulseScale).coerceAtLeast(1f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.16f),
                        primaryColor.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )

            drawCircle(
                color = primaryColor.copy(alpha = 0.18f),
                radius = baseRadius * 0.95f * pulseScale,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            drawCircle(
                color = secondaryColor.copy(alpha = 0.22f),
                radius = baseRadius * 0.72f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            drawCircle(
                color = secondaryColor,
                radius = 5.dp.toPx(),
                center = Offset(center.x - baseRadius * 0.78f, center.y - baseRadius * 0.45f + floatOffset)
            )
            drawCircle(
                color = accentColor,
                radius = 6.dp.toPx(),
                center = Offset(center.x + baseRadius * 0.82f, center.y - baseRadius * 0.30f - floatOffset)
            )
            drawCircle(
                color = primaryColor,
                radius = 4.5.dp.toPx(),
                center = Offset(center.x + baseRadius * 0.65f, center.y + baseRadius * 0.62f + floatOffset)
            )
        }

        Box(
            modifier = Modifier
                .offset(y = floatOffset.dp)
                .size(76.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(primaryColor, primaryColor.copy(alpha = 0.82f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "P",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 40.sp
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 24.dp, y = (28 - floatOffset * 0.6f).dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(secondaryColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ChatBubbleOutline,
                contentDescription = null,
                tint = secondaryColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-24).dp, y = (-26 + floatOffset * 0.6f).dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun GoogleSignInCountryStepView(
    state: AuthUiState,
    onBack: () -> Unit,
    onSelectCountry: (CountryDialCode) -> Unit,
    onClearCountry: () -> Unit,
    onDetectCountryWithLocation: (() -> Unit)?,
    onLocationPermissionDenied: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onGoogleSignInStarted: () -> Unit = {},
    onGoogleSignInEnded: () -> Unit = {}
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    var showCountryBottomSheet by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var countryRequiredError by remember { mutableStateOf(false) }
    var showCountryRequiredDialog by remember { mutableStateOf(false) }

    // Local fallback mirrors for standalone/test composition when no AuthViewModel is attached
    var localCountryOverride by remember { mutableStateOf<CountryDialCode?>(null) }
    var localAutoDetected by remember { mutableStateOf(false) }
    var localDetecting by remember { mutableStateOf(false) }
    var localLocationNote by remember { mutableStateOf<String?>(null) }

    val effectiveCountry = state.optionalSelectedCountry ?: localCountryOverride
    val effectiveAutoDetected = if (onDetectCountryWithLocation != null) {
        state.isCountryAutoDetected
    } else {
        state.isCountryAutoDetected || localAutoDetected
    }
    val effectiveDetecting = state.isDetectingCountry || localDetecting
    val effectiveLocationMessage = state.countryLocationMessage ?: localLocationNote

    LaunchedEffect(effectiveCountry) {
        if (effectiveCountry != null) {
            countryRequiredError = false
            showCountryRequiredDialog = false
        }
    }

    fun runLocationDetection() {
        if (onDetectCountryWithLocation != null) {
            onDetectCountryWithLocation()
            return
        }
        coroutineScope.launch {
            localDetecting = true
            when (val result = DeviceCountryDetector.detectCountryFromDeviceLocation(context)) {
                is DeviceCountryDetector.DetectionResult.Detected -> {
                    localCountryOverride = result.country
                    localAutoDetected = true
                    localLocationNote = "Peyi ou detekte otomatikman: ${result.country.flagEmoji} ${result.country.name}"
                    countryRequiredError = false
                    showCountryRequiredDialog = false
                    onSelectCountry(result.country)
                }
                DeviceCountryDetector.DetectionResult.PermissionRequired -> {
                    localLocationNote = "Pèmèt lokalizasyon aparèy la pou detekte peyi w otomatikman, oswa chwazi l manyèlman."
                }
                DeviceCountryDetector.DetectionResult.Unavailable -> {
                    localLocationNote = "Nou pa t ka detekte peyi a otomatikman. Tanpri chwazi peyi ou manyèlman nan lis la."
                }
            }
            localDetecting = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runLocationDetection()
        } else {
            localAutoDetected = false
            localLocationNote = "Lokalizasyon pa aktive. Ou ka chwazi peyi ou manyèlman nan lis la."
            onLocationPermissionDenied()
        }
    }

    // Si itilizatè a te deja otorize lokalizasyon an, detekte peyi a otomatikman san entèripsyon
    LaunchedEffect(Unit) {
        if (effectiveCountry == null && DeviceCountryDetector.hasCoarseLocationPermission(context)) {
            runLocationDetection()
        }
    }

    if (showCountryRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showCountryRequiredDialog = false },
            containerColor = PlaspamGlassTokens.PrimaryBackground,
            title = {
                Text(
                    text = "Chwazi peyi ou",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PlaspamGlassTokens.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Tanpri chwazi peyi ou anvan ou kontinye ak Google. Ou ka chwazi l nan lis la oswa pèmèt lokalizasyon pou nou detekte l otomatikman.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlaspamGlassTokens.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCountryRequiredDialog = false
                        showCountryBottomSheet = true
                    },
                    modifier = Modifier.testTag("country_required_pick_btn")
                ) {
                    Text(
                        text = "Chwazi peyi",
                        fontWeight = FontWeight.Bold,
                        color = PlaspamGlassTokens.PrimaryIndigo
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCountryRequiredDialog = false
                        if (DeviceCountryDetector.hasCoarseLocationPermission(context)) {
                            runLocationDetection()
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    modifier = Modifier.testTag("country_required_detect_btn")
                ) {
                    Text(
                        text = "Detekte otomatikman",
                        fontWeight = FontWeight.SemiBold,
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            },
            modifier = Modifier.testTag("country_required_dialog")
        )
    }

    if (showCountryBottomSheet) {
        CountryPickerBottomSheet(
            countries = SUPPORTED_COUNTRIES,
            selectedCountry = effectiveCountry,
            onSelectCountry = { country ->
                localCountryOverride = country
                localAutoDetected = false
                localLocationNote = null
                countryRequiredError = false
                showCountryRequiredDialog = false
                onSelectCountry(country)
                showCountryBottomSheet = false
            },
            onDismiss = { showCountryBottomSheet = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("phone_input_step_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("phone_step_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retounen",
                    tint = PlaspamGlassTokens.TextPrimary
                )
            }

            Box {
                IconButton(onClick = { moreMenuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = moreMenuExpanded,
                    onDismissRequest = { moreMenuExpanded = false },
                    containerColor = PlaspamGlassTokens.PrimaryWhite
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Detekte peyi m otomatikman",
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        },
                        onClick = {
                            moreMenuExpanded = false
                            if (DeviceCountryDetector.hasCoarseLocationPermission(context)) {
                                runLocationDetection()
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Chwazi yon peyi",
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        },
                        onClick = {
                            moreMenuExpanded = false
                            showCountryBottomSheet = true
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Badge sekirite ak idantite Google
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            PlaspamGlassTokens.PrimaryIndigo.copy(alpha = if (isDark) 0.24f else 0.14f),
                            PlaspamSecondaryAccent.copy(alpha = if (isDark) 0.20f else 0.12f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.35f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = "Koneksyon sekirize",
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tit klè pou koneksyon Google sèlman
        Text(
            text = "Konekte ak kont Google ou",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            ),
            color = PlaspamGlassTokens.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Eksplikasyon klè sou kijan koneksyon Google ak peyi/lokalizasyon an mache (ranplase enfòmasyon SMS yo)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .plaspamWhiteGlassCard(cornerRadius = 18.dp, elevation = 3.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("auth_how_it_works_card"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Kijan koneksyon an mache",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = PlaspamGlassTokens.PrimaryIndigo
            )
            Text(
                text = "Koneksyon sou Plaspam fèt dirèkteman epi an sekirite ak kont Google ou — rapid, senp, san w pa bezwen antre nimewo telefòn ni tann kòd verifikasyon.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                color = PlaspamGlassTokens.TextPrimary
            )
            Text(
                text = "Ou ka pèmèt lokalizasyon aparèy la pou Plaspam detekte peyi w otomatikman epi pèsonalize kontni kominote w la, oswa chwazi peyi w manyèlman nan lis la.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                color = PlaspamGlassTokens.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Kat Seleksyon Peyi + Deteksyon Otomatik pa Lokalizasyon
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 4.dp)
                .padding(16.dp)
                .testTag("optional_country_card"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = if (countryRequiredError && effectiveCountry == null) PlaspamRose else PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Peyi ou",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                }

                // Afiche badge la sèlman lè peyi a detekte otomatikman (pa di ni opsyonèl ni obligatwa)
                if (effectiveAutoDetected) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PlaspamEmerald.copy(alpha = if (isDark) 0.20f else 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Detekte otomatikman",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = PlaspamEmerald
                        )
                    }
                }
            }

            // Bouton pou chwazi / chanje peyi manyèlman
            Surface(
                onClick = {
                    countryRequiredError = false
                    showCountryBottomSheet = true
                },
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) Color(0xFF0F172A) else PlaspamGlassTokens.SecondaryPearl,
                border = BorderStroke(
                    width = if (countryRequiredError && effectiveCountry == null) 1.5.dp else 1.dp,
                    color = when {
                        countryRequiredError && effectiveCountry == null -> PlaspamRose
                        effectiveCountry != null -> PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.55f)
                        else -> PlaspamGlassTokens.CoolBorder
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("country_selector_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (effectiveCountry != null) {
                            Text(
                                text = effectiveCountry.flagEmoji,
                                fontSize = 22.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = effectiveCountry.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Klike pou chanje peyi a",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = PlaspamGlassTokens.TextSecondary
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = if (countryRequiredError) PlaspamRose else PlaspamGlassTokens.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Chwazi peyi ou",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = if (countryRequiredError) PlaspamRose else PlaspamGlassTokens.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "Chwazi peyi",
                        tint = if (countryRequiredError && effectiveCountry == null) PlaspamRose else PlaspamGlassTokens.PrimaryIndigo
                    )
                }
            }

            AnimatedVisibility(visible = countryRequiredError && effectiveCountry == null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.testTag("country_required_error_text")
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Atansyon",
                        tint = PlaspamRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Tanpri chwazi peyi ou anvan ou kontinye ak Google.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = PlaspamRose
                    )
                }
            }

            // Bouton pou mande pèmisyon lokalizasyon epi detekte peyi a otomatikman
            OutlinedButton(
                onClick = {
                    if (DeviceCountryDetector.hasCoarseLocationPermission(context)) {
                        runLocationDetection()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                enabled = !effectiveDetecting,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.55f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = if (isDark) 0.14f else 0.07f),
                    contentColor = PlaspamGlassTokens.PrimaryIndigo
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("detect_country_location_btn")
            ) {
                if (effectiveDetecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = PlaspamGlassTokens.PrimaryIndigo,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "N ap detekte peyi w...",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Lokalize aparèy la",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (effectiveCountry != null && effectiveAutoDetected) {
                            "Re-detekte peyi m ak lokalizasyon"
                        } else {
                            "Pèmèt lokalizasyon pou detekte peyi m"
                        },
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!effectiveLocationMessage.isNullOrBlank()) {
                Text(
                    text = effectiveLocationMessage,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (effectiveAutoDetected) PlaspamEmerald else PlaspamGlassTokens.TextSecondary,
                    modifier = Modifier.testTag("country_location_status_text")
                )
            } else {
                Text(
                    text = "Pozisyon egzak ou pa janm estoke — se sèlman peyi a ki detekte.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Sèl bouton koneksyon an: Kontinye ak Google (mande peyi a si itilizatè a poko chwazi l)
        Surface(
            onClick = {
                if (!state.isGoogleLoading && !state.isLoading) {
                    if (effectiveCountry == null) {
                        countryRequiredError = true
                        showCountryRequiredDialog = true
                        return@Surface
                    }
                    onGoogleSignInStarted()
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            onGoogleSignInEnded()
                            onAuthSuccess()
                        },
                        onAuthError = { errorMsg ->
                            onGoogleSignInEnded()
                            onAuthError(errorMsg)
                        },
                        scope = coroutineScope,
                        onAuthCancelled = {
                            onGoogleSignInEnded()
                        }
                    )
                }
            },
            enabled = !state.isGoogleLoading && !state.isLoading,
            shape = RoundedCornerShape(26.dp),
            color = if (isDark) {
                if (state.isGoogleLoading) Color(0xFF0F172A).copy(alpha = 0.85f) else Color(0xFF0F172A)
            } else {
                if (state.isGoogleLoading) Color.White.copy(alpha = 0.9f) else Color.White
            },
            border = BorderStroke(
                1.3.dp,
                Brush.linearGradient(
                    listOf(
                        Color(0xFF4285F4).copy(alpha = if (isDark) 0.72f else 0.45f),
                        Color(0xFF34A853).copy(alpha = if (isDark) 0.62f else 0.35f),
                        Color(0xFFFBBC05).copy(alpha = if (isDark) 0.62f else 0.35f),
                        Color(0xFFEA4335).copy(alpha = if (isDark) 0.72f else 0.45f)
                    )
                )
            ),
            shadowElevation = if (isDark || state.isGoogleLoading) 1.dp else 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .height(54.dp)
                .testTag("google_continue_phone_screen_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (state.isGoogleLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(20.dp)
                            .testTag("google_button_loading_spinner"),
                        color = Color(0xFF4285F4),
                        strokeWidth = 2.4.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Koneksyon Google ap fèt...",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        color = if (isDark) Color(0xFFF8FAFC) else Color(0xFF1F1F1F)
                    )
                } else {
                    Google3DGlassDiamondIcon(modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Kontinye ak Google",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = if (isDark) Color(0xFFF8FAFC) else Color(0xFF1F1F1F)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

/**
 * Bèl icon Google 3D ak koulè natirèl ofisyèl, stil 3D kristal klere kou diaman 4K
 */
@Composable
fun Google3DGlassDiamondIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(30.dp)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = Color(0x334285F4),
                spotColor = Color(0x3334A853)
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFF9FAFB),
                        Color(0xFFEDF2F7)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color(0xFF4285F4).copy(alpha = 0.40f),
                        Color(0xFF34A853).copy(alpha = 0.35f),
                        Color(0xFFFBBC05).copy(alpha = 0.35f),
                        Color(0xFFEA4335).copy(alpha = 0.40f),
                        Color.White.copy(alpha = 0.85f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(70f, 70f)
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_google_logo),
            contentDescription = "Google",
            modifier = Modifier.size(18.dp)
        )

        // Refleksyon 3D vè diaman ak reyon limyè klere
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.minDimension <= 1f) return@Canvas
            val glowRadius = (size.width * 0.45f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.70f),
                        Color.White.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.30f, size.height * 0.28f),
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = Offset(size.width * 0.30f, size.height * 0.28f)
            )

            // Pwen etensèl diaman (sparkle)
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = 1.3.dp.toPx(),
                center = Offset(size.width * 0.26f, size.height * 0.24f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountryPickerBottomSheet(
    countries: List<CountryDialCode>,
    selectedCountry: CountryDialCode?,
    onSelectCountry: (CountryDialCode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filteredCountries = remember(countries, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            countries
        } else {
            countries.filter { country ->
                country.name.contains(q, ignoreCase = true) ||
                        country.dialCode.contains(q, ignoreCase = true) ||
                        country.isoCode.contains(q, ignoreCase = true) ||
                        country.searchKeywords.contains(q, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PlaspamGlassTokens.CoolBorder,
                                PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.65f),
                                PlaspamGlassTokens.CoolBorder
                            )
                        )
                    )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .background(PlaspamGlassTokens.PrimaryBackground)
                .navigationBarsPadding()
                .testTag("country_picker_dialog")
        ) {
            // Header konfòm ak sistèm UI Plaspam la
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Chwazi yon peyi",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Ba rechèch konfòm ak sistèm UI Plaspam la
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
                    .plaspam3DFrostedWhitePill(cornerRadius = 18.dp, elevation = 3.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Chèche yon peyi",
                            color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.75f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = PlaspamIndigoPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Efase",
                                    tint = PlaspamGlassTokens.TextSecondary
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("country_search_input")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Lis peyi senp san background ki leve kò a
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filteredCountries,
                    key = { "${it.isoCode}_${it.dialCode}" }
                ) { country ->
                    val isSelected = selectedCountry != null && country.isoCode == selectedCountry.isoCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCountry(country) }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = country.flagEmoji,
                                fontSize = 22.sp
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Text(
                                text = country.name,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected) {
                                    PlaspamIndigoPrimary
                                } else {
                                    PlaspamGlassTokens.TextPrimary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Peyi chwazi",
                                tint = PlaspamIndigoPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LanguagePickerBottomSheet(
    languages: List<WelcomeLanguageOption>,
    selectedLanguageCode: String,
    onSelectLanguage: (WelcomeLanguageOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filteredLanguages = remember(languages, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            languages
        } else {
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
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PlaspamGlassTokens.CoolBorder,
                                PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.65f),
                                PlaspamGlassTokens.CoolBorder
                            )
                        )
                    )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .background(PlaspamGlassTokens.PrimaryBackground)
                .navigationBarsPadding()
                .testTag("language_picker_sheet")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Chwazi lang aplikasyon an",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
                    .plaspam3DFrostedWhitePill(cornerRadius = 18.dp, elevation = 3.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Chèche yon lang",
                            color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.75f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = PlaspamIndigoPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Efase",
                                    tint = PlaspamGlassTokens.TextSecondary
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("language_search_input")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filteredLanguages,
                    key = { it.code }
                ) { lang ->
                    val isSelected = lang.code == selectedLanguageCode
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
                                color = if (isSelected) {
                                    PlaspamIndigoPrimary
                                } else {
                                    PlaspamGlassTokens.TextPrimary
                                }
                            )
                            Text(
                                text = lang.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = PlaspamIndigoPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun OtpVerificationStepView(
    state: AuthUiState,
    onBack: () -> Unit,
    onOtpChanged: (String) -> Unit,
    onVerifyClicked: () -> Unit,
    onResendClicked: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("otp_verify_step_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("otp_step_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retounen"
                )
            }
            Text(
                text = "N ap verifye nimewo w la",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 48.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Antre kòd 6 chif nou voye pa SMS nan ${state.phoneNumberE164.ifBlank { "nimewo telefòn ou" }}.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        BasicTextField(
            value = state.otpInput,
            onValueChange = onOtpChanged,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onVerifyClicked() }),
            modifier = Modifier
                .focusRequester(focusRequester)
                .testTag("otp_code_input"),
            decorationBox = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(6) { index ->
                        val char = state.otpInput.getOrNull(index)?.toString().orEmpty()
                        val isFocused = state.otpInput.length == index
                        val lineColor = when {
                            state.isOtpLockedOut -> PlaspamRose
                            isFocused -> MaterialTheme.colorScheme.primary
                            char.isNotEmpty() -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        }
                        Column(
                            modifier = Modifier.width(38.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = char.ifEmpty { "•" },
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (char.isEmpty()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            HorizontalDivider(
                                thickness = if (isFocused) 2.5.dp else 1.5.dp,
                                color = lineColor
                            )
                        }
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.otpAttemptCount > 0) {
            Text(
                text = "Tantativ: ${state.otpAttemptCount}/5",
                style = MaterialTheme.typography.labelSmall,
                color = if (state.isOtpLockedOut) PlaspamRose else PlaspamAmber
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        TextButton(
            onClick = onResendClicked,
            enabled = state.resendCountdownSeconds == 0 && !state.isLoading,
            modifier = Modifier.testTag("resend_otp_btn")
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (state.resendCountdownSeconds > 0) {
                    "Mande yon lòt kòd nan ${state.resendCountdownSeconds}s"
                } else {
                    "Ou pa resevwa kòd la? Renvoye SMS"
                },
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onVerifyClicked,
            enabled = !state.isLoading && !state.isOtpLockedOut && state.otpInput.length == 6,
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = if (state.isLoading) MaterialTheme.colorScheme.primary.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                disabledContentColor = if (state.isLoading) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("verify_otp_btn")
        ) {
            if (state.isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(20.dp)
                            .testTag("verify_otp_loading_spinner"),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.4.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "N ap verifye kòd la...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            } else {
                Text("Verifye Kòd la", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun UsernameSetupStepView(
    state: AuthUiState,
    onUsernameChanged: (String) -> Unit,
    onSubmitUsername: () -> Unit,
    onLogout: () -> Unit
) {
    val statusColor = when (state.usernameAvailability) {
        UsernameAvailabilityState.AVAILABLE -> PlaspamEmerald
        UsernameAvailabilityState.TAKEN, UsernameAvailabilityState.INVALID -> PlaspamRose
        UsernameAvailabilityState.CHECKING -> PlaspamAmber
        UsernameAvailabilityState.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("username_setup_step_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AlternateEmail,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Chwazi Non Itilizatè Inik Ou",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Chak kont Plaspam dwe gen yon @username inik.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = state.usernameInput,
            onValueChange = onUsernameChanged,
            label = { Text("Non itilizatè inik") },
            placeholder = { Text("egz. jean_kreyol") },
            prefix = {
                Text(
                    text = "@",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                when (state.usernameAvailability) {
                    UsernameAvailabilityState.CHECKING -> CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    UsernameAvailabilityState.AVAILABLE -> Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Disponib",
                        tint = PlaspamEmerald
                    )
                    UsernameAvailabilityState.TAKEN, UsernameAvailabilityState.INVALID -> Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Pa valab",
                        tint = PlaspamRose
                    )
                    UsernameAvailabilityState.IDLE -> {}
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmitUsername() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("username_input")
        )

        if (!state.usernameFeedbackMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.usernameFeedbackMessage,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = statusColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_availability_feedback")
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onSubmitUsername,
            enabled = !state.isLoading &&
                    state.usernameInput.length >= 3 &&
                    state.usernameAvailability != UsernameAvailabilityState.TAKEN &&
                    state.usernameAvailability != UsernameAvailabilityState.INVALID &&
                    state.usernameAvailability != UsernameAvailabilityState.CHECKING,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_username_btn")
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Rezève @${state.usernameInput.ifBlank { "username" }}", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onLogout,
            modifier = Modifier.testTag("username_step_logout_btn")
        ) {
            Text("Chanje Kont / Dekonekte", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileSetupStepView(
    state: AuthUiState,
    onBack: () -> Unit,
    onDisplayNameChanged: (String) -> Unit,
    onBioChanged: (String) -> Unit,
    onPhotoSelected: (String) -> Unit,
    onPrivacyChanged: (Boolean, Boolean) -> Unit,
    onSubmitProfile: () -> Unit
) {
    val context = LocalContext.current
    var showPhotoSetupSheet by remember { mutableStateOf(false) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val persisted = ProfilePhotoManager.persistPickedUriToInternalStorage(
                context = context,
                sourceUri = uri,
                uid = state.currentUserId
            )
            onPhotoSelected(persisted)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .testTag("profile_setup_step_view"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("profile_step_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retounen"
                    )
                }
                Text(
                    text = "Konplete Pwofil Plaspam Ou",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3D Avatar Orb with unified Profile Photo Setup (works identically for Google & Phone users)
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .plaspam3DGlassOrb(elevation = 6.dp, isActive = true)
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White,
                                PlaspamGlassTokens.PrimaryIndigo,
                                PlaspamGlassTokens.SecondaryViolet
                            )
                        ),
                        shape = CircleShape
                    )
                    .padding(4.dp)
                    .clip(CircleShape)
                    .clickable { showPhotoSetupSheet = true }
                    .testTag("pick_avatar_btn"),
                contentAlignment = Alignment.Center
            ) {
                if (state.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = state.photoUrl,
                        contentDescription = "Foto Pwofil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Chwazi Foto Pwofil",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Chanje Foto",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                        .clickable { showPhotoSetupSheet = true }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("open_photo_setup_options_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Konfigire Foto Pwofil",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PlaspamGlassTokens.PrimaryIndigo
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("quick_gallery_pick_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Galri",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = state.displayName,
            onValueChange = onDisplayNameChanged,
            label = { Text("Non konplè") },
            placeholder = { Text("egz. Sarah Jean-Louis") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("display_name_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.bioInput,
            onValueChange = onBioChanged,
            label = { Text("Biyografi") },
            placeholder = { Text("Kreyatè kontni edikatif & teknoloji sou Plaspam...") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bio_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = "Paramèt Konfidansyalite Telefòn",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dekouvri m pa nimewo telefòn",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "Pèmèt zanmi ki gen nimewo w jwenn pwofil ou.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.privacySettings.discoverableByPhone,
                    onCheckedChange = {
                        onPrivacyChanged(it, state.privacySettings.showPhoneNumber)
                    },
                    modifier = Modifier.testTag("discoverable_by_phone_switch")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Afiche nimewo telefòn sou pwofil",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "Pa defo, nimewo w rete prive pou tout moun.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.privacySettings.showPhoneNumber,
                    onCheckedChange = {
                        onPrivacyChanged(state.privacySettings.discoverableByPhone, it)
                    },
                    modifier = Modifier.testTag("show_phone_number_switch")
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onSubmitProfile,
                enabled = !state.isLoading && state.displayName.trim().length >= 2,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_profile_btn")
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Anrejistre Pwofil & Kontinye", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showPhotoSetupSheet) {
            ProfilePhotoSetupSheet(
                currentPhotoUrl = state.photoUrl,
                currentUid = state.currentUserId,
                onPhotoSelected = { selectedUri ->
                    onPhotoSelected(selectedUri)
                },
                onDismiss = { showPhotoSetupSheet = false }
            )
        }
    }
}

@Composable
private fun ContactDiscoveryStepView(
    state: AuthUiState,
    onRunContactDiscovery: () -> Unit,
    onFinishOnboarding: () -> Unit
) {
    val context = LocalContext.current
    var permissionDeniedMessage by remember { mutableStateOf<String?>(null) }
    var showContactConsentDialog by remember { mutableStateOf(false) }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMessage = null
            onRunContactDiscovery()
        } else {
            permissionDeniedMessage = "Otorizasyon kontak refize. Ou ka kontinye itilize Plaspam nòmalman san senkronize kontak."
        }
    }

    if (showContactConsentDialog) {
        AlertDialog(
            onDismissRequest = { showContactConsentDialog = false },
            title = {
                Text(
                    text = "Konsantman Dekouvèt Kontak",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Pou jwenn zanmi w yo ki deja sou Plaspam, aplikasyon an ap li nimewo kontak telefòn ou yo epi konvèti yo lokalman an kòd chifre SHA-256 anvan l verifye korespondans yo. Plaspam pa estoke lis kontak ou an klè, e ou ka sote etap sa a nenpòt lè."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showContactConsentDialog = false
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    modifier = Modifier.testTag("confirm_contact_discovery_consent_btn")
                ) {
                    Text("Aksepte epi Kontinye")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showContactConsentDialog = false },
                    modifier = Modifier.testTag("cancel_contact_discovery_consent_btn")
                ) {
                    Text("Pa kounye a")
                }
            },
            modifier = Modifier.testTag("contact_discovery_consent_dialog")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("contact_discovery_step_view"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Contacts,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Jwenn Zanmi W sou Plaspam",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Jwenn zanmi w yo ki deja sou Plaspam an tout sekirite.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (state.discoveredContacts.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kontak sou Plaspam (${state.discoveredContacts.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Men moun ki deja sou platfòm lan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                state.discoveredContacts.take(8).forEach { contact ->
                    var isFollowing by remember(contact.uid) { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile Avatar
                        if (contact.profilePhoto.isNotBlank()) {
                            AsyncImage(
                                model = contact.profilePhoto,
                                contentDescription = "Avatar ${contact.displayName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                                    .testTag("discovered_contact_avatar_${contact.uid}")
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .testTag("discovered_contact_avatar_fallback_${contact.uid}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contact.displayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = contact.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (contact.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = "Verifye",
                                        tint = PlaspamEmerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "@${contact.username} • Nan kontak ou: ${contact.contactNameInPhone}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { isFollowing = !isFollowing },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("discovered_contact_follow_btn_${contact.uid}")
                        ) {
                            Text(
                                text = if (isFollowing) "Swiv" else "Swiv (+)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isFollowing) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            // Empty state for discovered contacts (explaining phone switch recovery & sync)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .border(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Okenn nouvo kontak jwenn sou Plaspam",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Si ou te deja sou aplikasyon an ak yon lòt telefòn, ou pa bezwen enkyete w! Lè w konekte ak menm nimewo a, tout kontak ak done w yo retounen pwòp otomatikman.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (!permissionDeniedMessage.isNullOrBlank()) {
            Text(
                text = permissionDeniedMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = PlaspamAmber,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val alreadyGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_CONTACTS
                ) == PackageManager.PERMISSION_GRANTED
                if (alreadyGranted) {
                    onRunContactDiscovery()
                } else {
                    showContactConsentDialog = true
                }
            },
            enabled = !state.isDiscoveringContacts,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("enable_contact_discovery_btn")
        ) {
            if (state.isDiscoveringContacts) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Aktive Dekouvèt Kontak", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onFinishOnboarding,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("skip_contact_discovery_btn")
        ) {
            Text(
                text = if (state.discoveredContacts.isNotEmpty()) "Antre nan Plaspam" else "Sote pou kounye a",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AccountRestrictedStepView(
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
            Text("Dekonekte Sesyon an", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    var isLoading by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { errorMsg ->
                    isLoading = false
                    onAuthError(errorMsg)
                },
                scope = coroutineScope,
                onAuthCancelled = { isLoading = false }
            )
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("google_sign_in_btn")
        ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Google Sign-In",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Kontinye ak Google", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
