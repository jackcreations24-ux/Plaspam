package com.zoutiw.plaspam.data.localization

import com.zoutiw.plaspam.data.model.AppLanguage

/**
 * Fonksyon ak kòd tèks tradui dinamikman selon lang itilizatè a chwazi nan Paramèt yo.
 */
object AppStrings {

    fun get(key: String, language: AppLanguage): String {
        return when (language) {
            AppLanguage.KREYOL -> kreyol[key] ?: key
            AppLanguage.FRANCAIS -> francais[key] ?: kreyol[key] ?: key
            AppLanguage.ENGLISH -> english[key] ?: kreyol[key] ?: key
            AppLanguage.ESPANOL -> espanol[key] ?: kreyol[key] ?: key
        }
    }

    private val kreyol = mapOf(
        // Navigation & Titles
        "settings_title" to "Paramèt & Preferans",
        "settings_back" to "Tounen",
        "feed_title" to "Aktyalite",
        "nav_feed_label" to "Aprann",
        "knowledge_title" to "Konesans",
        "messages_title" to "Chats",
        "nav_publish_label" to "Pibliye",
        "notifications_title" to "Notifikasyon",
        "profile_title" to "Profil",
        "search_placeholder" to "Chèche videyo, konesans, kreyatè...",
        "live_label" to "Live",

        // Sections
        "section_appearance" to "Aparans & Aksesibilite",
        "section_account" to "Kont & Konfidansyalite",
        "section_data" to "Ekonomi Done & Rezo",
        "section_video" to "Preferans Videyo",
        "section_audio" to "Preferans Odyo",
        "section_support" to "Èd, Sipò & Règleman",
        "section_about" to "Konsènan Plaspam",

        // Appearance items
        "theme_title" to "Tèm Aplikasyon an",
        "theme_system_title" to "Sistèm",
        "theme_system_desc" to "Swiv tèm aparèy ou an otomatikman",
        "theme_light_title" to "Limyè",
        "theme_light_desc" to "Mòd klè pou lajounen",
        "theme_dark_title" to "Nwa",
        "theme_dark_desc" to "Mòd nwa pou repoze je ou ak ekonomi batri",
        "language_title" to "Chanje Lang",
        "text_scale_title" to "Tay Tèks",
        "text_scale_small_label" to "Piti",
        "text_scale_small_desc" to "Pou moun ki vle plis kontni sou ekran",
        "text_scale_normal_label" to "Nòmal",
        "text_scale_normal_desc" to "Tay estanda (100%)",
        "text_scale_large_label" to "Gwo",
        "text_scale_large_desc" to "Tay rekòmande pa defo (115%)",
        "text_scale_xl_label" to "Pi Gwo",
        "text_scale_xl_desc" to "Maksimòm vizibilite pou lekti konfòtab",
        "choose_language" to "Chwazi Lang",
        "choose_theme" to "Chwazi Tèm Aplikasyon an",
        "choose_text_scale" to "Tay Tèks Aplikasyon an",
        "text_scale_hint" to "Chwazi gwosè tèks ki pi konfòtab pou lekti ou:",
        "close" to "Fèmen",
        "cancel" to "Anile",
        "understood" to "Mwen konprann",
        "agree" to "Dakò",
        "send" to "Voye",

        // Account items
        "privacy_visibility_title" to "Konfidansyalite & Vizibilite Pwofil",
        "privacy_visibility_subtitle" to "Jere vizibilite imèl, nimewo telefòn, ak kiyès ki ka wè estati aktivite w",
        "private_profile_title" to "Mòd Pwofil Prive",
        "private_profile_on" to "Pwofil ou prive: sèlman abòne ou apwouve ka wè videyo ak konesans ou",
        "private_profile_off" to "Pwofil ou piblik: tout itilizatè ka dekouvri videyo ak konesans ou",
        "discover_phone_title" to "Dekouvèt pa Nimewo Telefòn",
        "discover_phone_desc" to "Pèmèt zanmi ki gen nimewo w jwenn ou sou Plaspam",
        "show_phone_title" to "Montre Nimewo sou Pwofil Piblik",
        "show_phone_desc" to "Pa defo, nimewo telefòn ou rete kache pou tout lòt itilizatè",
        "change_phone_title" to "Chanje Nimewo Telefòn Verifye",
        "change_phone_current" to "Nimewo aktyèl: %s • Klike pou re-verifye",
        "change_phone_empty" to "Verifye oswa mete ajou nimewo telefòn kont ou",
        "biometric_title" to "Debloke lokal pa Biyometrik",
        "biometric_desc" to "Pèmèt debloke sesyon lokal la rapidman sou aparèy sa a",

        // Data saver
        "data_saver_title" to "Mòd Ekonomi Done (Data Saver)",
        "data_saver_desc" to "Redwi rezolisyon videyo ak imaj pou ekonomize megabyte sou done mobil",

        // Video items
        "video_quality_title" to "Kalisite Videyo pa Defo",
        "video_auto_label" to "Otomatik",
        "video_auto_detail" to "Ajiste selon vitès koneksyon an",
        "video_1080_detail" to "Pi bon rezolisyon posib",
        "video_720_detail" to "Ekilibre bon jan kalite ak konsomasyon",
        "video_480_detail" to "Ekonomi maksimòm done",
        "autoplay_wifi_title" to "Lekti Otomatik sou Wi-Fi Sèlman",
        "autoplay_wifi_desc" to "Videyo yo p'ap jwe otomatikman sou rezo done mobil ou",
        "mute_default_title" to "Kòmanse Videyo San Son (Bèbè)",
        "mute_default_desc" to "Videyo yo ap kòmanse san son jiskaske ou klike sou yo",

        // Audio items
        "bg_audio_title" to "Koute nan Background",
        "bg_audio_desc" to "Kontinye jwe odyo a menm lè ekran an etenn oswa ou louvri yon lòt app",
        "sound_effects_title" to "Efè Sonò nan Aplikasyon an",
        "sound_effects_desc" to "Jwe ti son lè ou like, kòmante, oswa voye yon mesaj",
        "audio_norm_title" to "Normalizasyon Son",
        "audio_norm_desc" to "Kenbe menm nivo volim ant diferan videyo pou evite son fò toudenkou",

        // Support items
        "faq_title" to "FAQ - Kesyon yo Poze Souvan",
        "faq_subtitle" to "Jwenn repons rapid sou piblikasyon, konesans, ak lajan",
        "feedback_title" to "Voye Kòmantè oswa Sijesyon (Feedback)",
        "feedback_subtitle" to "Ede ekip Plaspam la amelyore eksperyans ou",
        "privacy_policy_title" to "Règleman sou Konfidansyalite (Privacy Policy)",
        "privacy_policy_subtitle" to "Kijan nou pwoteje ak jere done ou yo",
        "terms_title" to "Kondisyon Itilizasyon & Gid Kominotè",
        "terms_subtitle" to "Règ ak angajman pou yon kominote an sante",

        // About & Version
        "about_plaspam_title" to "Konsènan Platfòm Plaspam (About)",
        "about_plaspam_subtitle" to "Misyon, ekip la, ak vizyon nou pou kreyatè yo",
        "version_number" to "Nimewo Vèsyon",
        "version_up_to_date" to "Aplikasyon an ajou",
        "version_official" to "Ofisyèl",

        // Session & Account Actions
        "lock_session_btn" to "Fèmen Sesyon Lokal (Verouye)",
        "logout_btn" to "Dekonekte nan Kont la",
        "delete_account_btn" to "Efase Kont Plaspam Mwen Pèmanan",
        "logout_confirm_title" to "Dekonekte nan Plaspam?",
        "logout_confirm_desc" to "Èske ou sèten ou vle dekonekte nan kont ou a? Tout done ou yo ak preferans ou yo an sekirite, epi ou ka rekonekte nenpòt lè avèk nimewo telefòn ou oswa kont Google ou.",
        "logout_confirm_btn" to "Dekonekte",
        "delete_account_title" to "Efase Kont Plaspam Ou?",
        "delete_account_desc" to "Aksyon sa a pèmanan. Li pral efase pwofil ou, libere @username ou an, retire nimewo telefòn ou nan dekouvèt kontak, epi fèmen sesyon w.",
        "delete_account_confirm" to "Efase Pèmanan",

        // Privacy Screen
        "privacy_screen_title" to "Konfidansyalite & Vizibilite",
        "privacy_save_apply" to "Sove & Aplike sou Pwofil",
        "privacy_strict_preset" to "Aktive Maksimòm Pwoteksyon (Kache Imèl, Telefòn & Aktivite)",
        "privacy_saved_toast" to "Paramèt konfidansyalite ou yo sove!",

        // Status Durations
        "status_duration_12h" to "12 Èdtan",
        "status_duration_24h" to "24 Èdtan",
        "status_duration_48h" to "48 Èdtan",
        "status_duration_7d" to "7 Jou",
        "status_duration_permanent" to "Pèmanan",

        // Toast feedback
        "language_changed_toast" to "Lang chanje avèk siksè"
    )

    private val francais = mapOf(
        // Navigation & Titles
        "settings_title" to "Paramètres & Préférences",
        "settings_back" to "Retour",
        "feed_title" to "Actualités",
        "nav_feed_label" to "Accueil",
        "knowledge_title" to "Connaissances",
        "messages_title" to "Messages",
        "nav_publish_label" to "Publier",
        "notifications_title" to "Notifications",
        "profile_title" to "Profil",
        "search_placeholder" to "Rechercher vidéos, cours, créateurs...",
        "live_label" to "Live",

        // Sections
        "section_appearance" to "Apparence & Accessibilité",
        "section_account" to "Compte & Confidentialité",
        "section_data" to "Économie de Données & Réseau",
        "section_video" to "Préférences Vidéo",
        "section_audio" to "Préférences Audio",
        "section_support" to "Aide, Assistance & Règles",
        "section_about" to "À propos de Plaspam",

        // Appearance items
        "theme_title" to "Thème de l'Application",
        "theme_system_title" to "Système",
        "theme_system_desc" to "Suit automatiquement le thème de votre appareil",
        "theme_light_title" to "Clair",
        "theme_light_desc" to "Mode lumineux pour la journée",
        "theme_dark_title" to "Sombre",
        "theme_dark_desc" to "Mode sombre pour reposer vos yeux et économiser la batterie",
        "language_title" to "Changer la Langue",
        "text_scale_title" to "Taille du Texte",
        "text_scale_small_label" to "Petit",
        "text_scale_small_desc" to "Pour afficher plus de contenu à l'écran",
        "text_scale_normal_label" to "Normal",
        "text_scale_normal_desc" to "Taille standard (100%)",
        "text_scale_large_label" to "Grand",
        "text_scale_large_desc" to "Taille recommandée pour le confort (115%)",
        "text_scale_xl_label" to "Très Grand",
        "text_scale_xl_desc" to "Lisibilité maximale",
        "choose_language" to "Choisir la Langue",
        "choose_theme" to "Choisir le Thème",
        "choose_text_scale" to "Taille du Texte de l'Application",
        "text_scale_hint" to "Sélectionnez une taille adaptée pour un confort de lecture optimal :",
        "close" to "Fermer",
        "cancel" to "Annuler",
        "understood" to "J'ai compris",
        "agree" to "D'accord",
        "send" to "Envoyer",

        // Account items
        "privacy_visibility_title" to "Confidentialité & Visibilité du Profil",
        "privacy_visibility_subtitle" to "Gérez la visibilité de votre e-mail, téléphone et statut d'activité",
        "private_profile_title" to "Mode Profil Privé",
        "private_profile_on" to "Votre profil est privé : seuls les abonnés approuvés voient vos publications",
        "private_profile_off" to "Votre profil est public : tous les membres peuvent découvrir vos contenus",
        "discover_phone_title" to "Découverte par Numéro",
        "discover_phone_desc" to "Permet aux amis ayant votre numéro de vous trouver sur Plaspam",
        "show_phone_title" to "Afficher le Numéro sur le Profil",
        "show_phone_desc" to "Par défaut, votre numéro reste masqué aux autres utilisateurs",
        "change_phone_title" to "Changer le Numéro Vérifié",
        "change_phone_current" to "Numéro actuel : %s • Toucher pour revérifier",
        "change_phone_empty" to "Vérifier ou mettre à jour le numéro du compte",
        "biometric_title" to "Déverrouillage Biométrique",
        "biometric_desc" to "Déverrouillez rapidement votre session locale sur cet appareil",

        // Data saver
        "data_saver_title" to "Économiseur de Données",
        "data_saver_desc" to "Réduit la qualité des vidéos et des images sur réseau mobile",

        // Video items
        "video_quality_title" to "Qualité Vidéo par Défaut",
        "video_auto_label" to "Automatique",
        "video_auto_detail" to "S'ajuste selon la vitesse de connexion",
        "video_1080_detail" to "Meilleure résolution disponible",
        "video_720_detail" to "Équilibre qualité et consommation",
        "video_480_detail" to "Économie maximale de données",
        "autoplay_wifi_title" to "Lecture Auto sur Wi-Fi Uniquement",
        "autoplay_wifi_desc" to "Les vidéos ne se liront pas automatiquement sur les données mobiles",
        "mute_default_title" to "Démarrer Vidéos en Muet",
        "mute_default_desc" to "Les vidéos démarrent sans le son jusqu'à ce que vous cliquiez dessus",

        // Audio items
        "bg_audio_title" to "Écoute en Arrière-Plan",
        "bg_audio_desc" to "Continue la lecture audio même avec l'écran éteint ou sur une autre appli",
        "sound_effects_title" to "Effets Sonores dans l'App",
        "sound_effects_desc" to "Joue un son léger lors d'un like, commentaire ou envoi de message",
        "audio_norm_title" to "Normalisation Audio",
        "audio_norm_desc" to "Harmonise le volume sonore entre les différentes vidéos",

        // Support items
        "faq_title" to "FAQ - Questions Fréquentes",
        "faq_subtitle" to "Réponses immédiates sur vos cours, vos revenus et la plateforme",
        "feedback_title" to "Envoyer un Commentaire (Feedback)",
        "feedback_subtitle" to "Aidez l'équipe Plaspam à améliorer votre expérience",
        "privacy_policy_title" to "Politique de Confidentialité",
        "privacy_policy_subtitle" to "Comment nous protégeons et gérons vos données personnelles",
        "terms_title" to "Conditions d'Utilisation & Règles",
        "terms_subtitle" to "Directives pour garantir une communauté saine et respectueuse",

        // About & Version
        "about_plaspam_title" to "À propos de Plaspam",
        "about_plaspam_subtitle" to "Notre mission, nos équipes et la vision pour les créateurs",
        "version_number" to "Numéro de Version",
        "version_up_to_date" to "Application à jour",
        "version_official" to "Officiel",

        // Session & Account Actions
        "lock_session_btn" to "Verrouiller la Session Locale",
        "logout_btn" to "Se Déconnecter du Compte",
        "delete_account_btn" to "Supprimer Mon Compte Plaspam Définitivement",
        "logout_confirm_title" to "Se déconnecter de Plaspam ?",
        "logout_confirm_desc" to "Vos données et préférences restent en sécurité. Vous pourrez vous reconnecter à tout moment avec votre téléphone ou votre compte Google.",
        "logout_confirm_btn" to "Se déconnecter",
        "delete_account_title" to "Supprimer Votre Compte ?",
        "delete_account_desc" to "Cette action est définitive. Elle supprimera votre profil, libérera votre @nom et fermera votre session.",
        "delete_account_confirm" to "Supprimer Définitivement",

        // Privacy Screen
        "privacy_screen_title" to "Confidentialité & Visibilité",
        "privacy_save_apply" to "Enregistrer & Appliquer",
        "privacy_strict_preset" to "Protection Maximale (Masquer E-mail, Téléphone & Activité)",
        "privacy_saved_toast" to "Paramètres de confidentialité enregistrés !",

        // Status Durations
        "status_duration_12h" to "12 Heures",
        "status_duration_24h" to "24 Heures",
        "status_duration_48h" to "48 Heures",
        "status_duration_7d" to "7 Jours",
        "status_duration_permanent" to "Permanent",

        // Toast feedback
        "language_changed_toast" to "Langue modifiée avec succès"
    )

    private val english = mapOf(
        // Navigation & Titles
        "settings_title" to "Settings & Preferences",
        "settings_back" to "Back",
        "feed_title" to "Feed",
        "nav_feed_label" to "Feed",
        "knowledge_title" to "Knowledge",
        "messages_title" to "Chats",
        "nav_publish_label" to "Publish",
        "notifications_title" to "Notifications",
        "profile_title" to "Profile",
        "search_placeholder" to "Search videos, courses, creators...",
        "live_label" to "Live",

        // Sections
        "section_appearance" to "Appearance & Accessibility",
        "section_account" to "Account & Privacy",
        "section_data" to "Data Saver & Network",
        "section_video" to "Video Preferences",
        "section_audio" to "Audio Preferences",
        "section_support" to "Help, Support & Policies",
        "section_about" to "About Plaspam",

        // Appearance items
        "theme_title" to "App Theme",
        "theme_system_title" to "System",
        "theme_system_desc" to "Follow your device appearance automatically",
        "theme_light_title" to "Light",
        "theme_light_desc" to "Bright mode for daytime viewing",
        "theme_dark_title" to "Dark",
        "theme_dark_desc" to "Dark mode for eye comfort and battery savings",
        "language_title" to "Change Language",
        "text_scale_title" to "Text Size",
        "text_scale_small_label" to "Small",
        "text_scale_small_desc" to "Show more content on screen",
        "text_scale_normal_label" to "Normal",
        "text_scale_normal_desc" to "Standard size (100%)",
        "text_scale_large_label" to "Large",
        "text_scale_large_desc" to "Recommended reading size (115%)",
        "text_scale_xl_label" to "Extra Large",
        "text_scale_xl_desc" to "Maximum visibility for comfortable reading",
        "choose_language" to "Choose Language",
        "choose_theme" to "Choose App Theme",
        "choose_text_scale" to "App Text Size",
        "text_scale_hint" to "Select a text size comfortable for your daily reading:",
        "close" to "Close",
        "cancel" to "Cancel",
        "understood" to "Got it",
        "agree" to "Agree",
        "send" to "Send",

        // Account items
        "privacy_visibility_title" to "Profile Privacy & Visibility",
        "privacy_visibility_subtitle" to "Manage visibility of your email, phone number, and activity status",
        "private_profile_title" to "Private Profile Mode",
        "private_profile_on" to "Your profile is private: only approved followers can see your content",
        "private_profile_off" to "Your profile is public: all users can discover your knowledge & videos",
        "discover_phone_title" to "Phone Number Discovery",
        "discover_phone_desc" to "Allow friends with your phone number to find you on Plaspam",
        "show_phone_title" to "Show Phone on Public Profile",
        "show_phone_desc" to "By default, your phone number remains hidden from other users",
        "change_phone_title" to "Change Verified Phone Number",
        "change_phone_current" to "Current number: %s • Tap to re-verify",
        "change_phone_empty" to "Verify or update your account phone number",
        "biometric_title" to "Biometric Unlock",
        "biometric_desc" to "Quickly unlock your local session on this device",

        // Data saver
        "data_saver_title" to "Data Saver Mode",
        "data_saver_desc" to "Reduces video and photo resolution to save mobile cellular data",

        // Video items
        "video_quality_title" to "Default Video Quality",
        "video_auto_label" to "Automatic",
        "video_auto_detail" to "Adjusts based on your connection speed",
        "video_1080_detail" to "Highest available resolution",
        "video_720_detail" to "Balanced quality and data usage",
        "video_480_detail" to "Maximum data savings",
        "autoplay_wifi_title" to "Autoplay on Wi-Fi Only",
        "autoplay_wifi_desc" to "Videos will not autoplay automatically over mobile cellular data",
        "mute_default_title" to "Start Videos Muted",
        "mute_default_desc" to "Videos start without audio until you tap on them",

        // Audio items
        "bg_audio_title" to "Background Audio Playback",
        "bg_audio_desc" to "Keep audio playing even when the screen is locked or switching apps",
        "sound_effects_title" to "In-App Sound Effects",
        "sound_effects_desc" to "Play subtle feedback sounds on like, comment, and message sent",
        "audio_norm_title" to "Audio Normalization",
        "audio_norm_desc" to "Maintains balanced volume levels across different creator videos",

        // Support items
        "faq_title" to "FAQ - Frequently Asked Questions",
        "faq_subtitle" to "Quick answers regarding workshops, payouts, and security",
        "feedback_title" to "Send Feedback & Suggestions",
        "feedback_subtitle" to "Help the Plaspam team craft a better platform for you",
        "privacy_policy_title" to "Privacy Policy",
        "privacy_policy_subtitle" to "How we protect and manage your personal data",
        "terms_title" to "Terms of Service & Community Guidelines",
        "terms_subtitle" to "Community standards and creator platform commitments",

        // About & Version
        "about_plaspam_title" to "About Plaspam Platform",
        "about_plaspam_subtitle" to "Our mission, founding vision, and creator empowerment",
        "version_number" to "Version Number",
        "version_up_to_date" to "App is up to date",
        "version_official" to "Official",

        // Session & Account Actions
        "lock_session_btn" to "Lock Local Session",
        "logout_btn" to "Log Out of Account",
        "delete_account_btn" to "Permanently Delete My Plaspam Account",
        "logout_confirm_title" to "Log Out of Plaspam?",
        "logout_confirm_desc" to "Your data and preferences stay safe, and you can sign back in anytime using your phone number or Google account.",
        "logout_confirm_btn" to "Log Out",
        "delete_account_title" to "Delete Your Plaspam Account?",
        "delete_account_desc" to "This action is permanent. It deletes your profile, releases your @username, and signs you out.",
        "delete_account_confirm" to "Delete Permanently",

        // Privacy Screen
        "privacy_screen_title" to "Privacy & Visibility",
        "privacy_save_apply" to "Save & Apply to Profile",
        "privacy_strict_preset" to "Enable Maximum Privacy (Hide Email, Phone & Activity)",
        "privacy_saved_toast" to "Privacy settings saved!",

        // Status Durations
        "status_duration_12h" to "12 Hours",
        "status_duration_24h" to "24 Hours",
        "status_duration_48h" to "48 Hours",
        "status_duration_7d" to "7 Days",
        "status_duration_permanent" to "Permanent",

        // Toast feedback
        "language_changed_toast" to "Language changed successfully"
    )

    private val espanol = mapOf(
        // Navigation & Titles
        "settings_title" to "Ajustes y Preferencias",
        "settings_back" to "Volver",
        "feed_title" to "Noticias",
        "nav_feed_label" to "Inicio",
        "knowledge_title" to "Conocimientos",
        "messages_title" to "Chats",
        "nav_publish_label" to "Publicar",
        "notifications_title" to "Notificaciones",
        "profile_title" to "Perfil",
        "search_placeholder" to "Buscar videos, cursos, creadores...",
        "live_label" to "Live",

        // Sections
        "section_appearance" to "Apariencia y Accesibilidad",
        "section_account" to "Cuenta y Privacidad",
        "section_data" to "Ahorro de Datos y Red",
        "section_video" to "Preferencias de Video",
        "section_audio" to "Preferencias de Audio",
        "section_support" to "Ayuda, Soporte y Políticas",
        "section_about" to "Acerca de Plaspam",

        // Appearance items
        "theme_title" to "Tema de la Aplicación",
        "theme_system_title" to "Sistema",
        "theme_system_desc" to "Seguir automáticamente el tema de tu dispositivo",
        "theme_light_title" to "Claro",
        "theme_light_desc" to "Modo luminoso para uso diurno",
        "theme_dark_title" to "Oscuro",
        "theme_dark_desc" to "Modo oscuro para cuidar tu vista y ahorrar batería",
        "language_title" to "Cambiar Idioma",
        "text_scale_title" to "Tamaño del Texto",
        "text_scale_small_label" to "Pequeño",
        "text_scale_small_desc" to "Mostrar más contenido en pantalla",
        "text_scale_normal_label" to "Normal",
        "text_scale_normal_desc" to "Tamaño estándar (100%)",
        "text_scale_large_label" to "Grande",
        "text_scale_large_desc" to "Tamaño recomendado (115%)",
        "text_scale_xl_label" to "Extra Grande",
        "text_scale_xl_desc" to "Máxima visibilidad para una lectura cómoda",
        "choose_language" to "Seleccionar Idioma",
        "choose_theme" to "Seleccionar Tema",
        "choose_text_scale" to "Tamaño del Texto de la App",
        "text_scale_hint" to "Elige un tamaño cómodo para una mejor lectura diaria:",
        "close" to "Cerrar",
        "cancel" to "Cancelar",
        "understood" to "Entendido",
        "agree" to "De acuerdo",
        "send" to "Enviar",

        // Account items
        "privacy_visibility_title" to "Privacidad y Visibilidad del Perfil",
        "privacy_visibility_subtitle" to "Controla la visibilidad de tu correo, teléfono y estado de actividad",
        "private_profile_title" to "Modo Perfil Privado",
        "private_profile_on" to "Tu perfil es privado: sólo tus seguidores aprobados verán tu contenido",
        "private_profile_off" to "Tu perfil es público: todos los usuarios pueden descubrir tus videos",
        "discover_phone_title" to "Descubrimiento por Teléfono",
        "discover_phone_desc" to "Permite que amigos con tu número te encuentren en Plaspam",
        "show_phone_title" to "Mostrar Teléfono en Perfil Público",
        "show_phone_desc" to "Por defecto, tu número permanece oculto para otros usuarios",
        "change_phone_title" to "Cambiar Número Verificado",
        "change_phone_current" to "Número actual: %s • Toca para verificar",
        "change_phone_empty" to "Verificar o actualizar el número de tu cuenta",
        "biometric_title" to "Desbloqueo Biométrico",
        "biometric_desc" to "Desbloquea rápidamente tu sesión local en este dispositivo",

        // Data saver
        "data_saver_title" to "Modo Ahorro de Datos",
        "data_saver_desc" to "Reduce la resolución de videos e imágenes para ahorrar datos móviles",

        // Video items
        "video_quality_title" to "Calidad de Video por Defecto",
        "video_auto_label" to "Automático",
        "video_auto_detail" to "Se ajusta según la velocidad de tu conexión",
        "video_1080_detail" to "Máxima resolución disponible",
        "video_720_detail" to "Equilibrio entre calidad y consumo",
        "video_480_detail" to "Máximo ahorro de datos",
        "autoplay_wifi_title" to "Reproducción Automática sólo en Wi-Fi",
        "autoplay_wifi_desc" to "Los videos no se reproducirán automáticamente con datos móviles",
        "mute_default_title" to "Iniciar Videos Silenciados",
        "mute_default_desc" to "Los videos inician sin audio hasta que toques para activar",

        // Audio items
        "bg_audio_title" to "Reproducción en Segundo Plano",
        "bg_audio_desc" to "Continúa escuchando el audio incluso con la pantalla apagada",
        "sound_effects_title" to "Efectos de Sonido en la App",
        "sound_effects_desc" to "Sonidos sutiles al dar like, comentar o enviar mensajes",
        "audio_norm_title" to "Normalización de Audio",
        "audio_norm_desc" to "Mantiene un volumen nivelado entre videos diferentes",

        // Support items
        "faq_title" to "Preguntas Frecuentes (FAQ)",
        "faq_subtitle" to "Respuestas rápidas sobre cursos, cobros y la plataforma",
        "feedback_title" to "Enviar Comentarios y Sugerencias",
        "feedback_subtitle" to "Ayuda al equipo de Plaspam a mejorar tu experiencia",
        "privacy_policy_title" to "Política de Privacidad",
        "privacy_policy_subtitle" to "Cómo cuidamos y protegemos tus datos personales",
        "terms_title" to "Términos de Servicio y Normas",
        "terms_subtitle" to "Reglas y estándares para una comunidad positiva",

        // About & Version
        "about_plaspam_title" to "Acerca de Plaspam",
        "about_plaspam_subtitle" to "Nuestra misión y visión para los creadores digitales",
        "version_number" to "Número de Versión",
        "version_up_to_date" to "La aplicación está actualizada",
        "version_official" to "Oficial",

        // Session & Account Actions
        "lock_session_btn" to "Bloquear Sesión Local",
        "logout_btn" to "Cerrar Sesión de la Cuenta",
        "delete_account_btn" to "Eliminar Mi Cuenta de Plaspam Permanentemente",
        "logout_confirm_title" to "¿Cerrar sesión en Plaspam?",
        "logout_confirm_desc" to "Tus datos y preferencias siguen seguros. Puedes volver a iniciar sesión en cualquier momento.",
        "logout_confirm_btn" to "Cerrar Sesión",
        "delete_account_title" to "¿Eliminar Tu Cuenta de Plaspam?",
        "delete_account_desc" to "Esta acción es permanente. Eliminará tu perfil, liberará tu @usuario y cerrará tu sesión.",
        "delete_account_confirm" to "Eliminar Permanentemente",

        // Privacy Screen
        "privacy_screen_title" to "Privacidad y Visibilidad",
        "privacy_save_apply" to "Guardar y Aplicar al Perfil",
        "privacy_strict_preset" to "Activar Máxima Privacidad (Ocultar Correo, Teléfono y Actividad)",
        "privacy_saved_toast" to "¡Configuración de privacidad guardada!",

        // Status Durations
        "status_duration_12h" to "12 Horas",
        "status_duration_24h" to "24 Horas",
        "status_duration_48h" to "48 Horas",
        "status_duration_7d" to "7 Días",
        "status_duration_permanent" to "Permanente",

        // Toast feedback
        "language_changed_toast" to "Idioma cambiado con éxito"
    )
}
