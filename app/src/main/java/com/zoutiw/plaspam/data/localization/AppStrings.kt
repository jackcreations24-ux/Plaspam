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
        "knowledge_title" to "Konesans",
        "messages_title" to "Mesaj",
        "notifications_title" to "Notifikasyon",
        "profile_title" to "Profil",

        // Sections
        "section_appearance" to "Aparans & Aksesibilite",
        "section_account" to "Kont & Konfidansyalite",
        "section_data" to "Ekonomi Done & Rezo",
        "section_video" to "Preferans Videyo",
        "section_audio" to "Preferans Odyo",
        "section_support" to "Èd, Sipò & Règleman",
        "section_about" to "Konsènan Gwow",

        // Appearance items
        "theme_title" to "Tèm Aplikasyon an",
        "language_title" to "Chanje Lang",
        "text_scale_title" to "Tay Tèks",
        "choose_language" to "Chwazi Lang",
        "choose_theme" to "Chwazi Tèm Aplikasyon an",
        "choose_text_scale" to "Tay Tèks Aplikasyon an",
        "text_scale_hint" to "Chwazi gwosè tèks ki pi konfòtab pou lekti ou:",
        "close" to "Fèmen",

        // Account items
        "private_profile_title" to "Mòd Pwofil Prive",
        "private_profile_on" to "Pwofil ou prive: sèlman abòne ou apwouve ka wè videyo ak konesans ou",
        "private_profile_off" to "Pwofil ou piblik: tout itilizatè ka dekouvri videyo ak konesans ou",

        // Data saver
        "data_saver_title" to "Mòd Ekonomi Done (Data Saver)",
        "data_saver_desc" to "Redwi rezolisyon videyo ak imaj pou ekonomize megabyte sou done mobil",

        // Video items
        "video_quality_title" to "Kalisite Videyo pa Defo",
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
        "feedback_subtitle" to "Ede ekip Gwow la amelyore eksperyans ou",
        "privacy_policy_title" to "Règleman sou Konfidansyalite (Privacy Policy)",
        "privacy_policy_subtitle" to "Kijan nou pwoteje ak jere done ou yo",
        "terms_title" to "Kondisyon Itilizasyon & Gid Kominotè",
        "terms_subtitle" to "Règ ak angajman pou yon kominote an sante",

        // About & Version
        "about_gwow_title" to "Konsènan Platfòm Gwow (About)",
        "about_gwow_subtitle" to "Misyon, ekip la, ak vizyon nou pou kreyatè yo",
        "version_number" to "Nimewo Vèsyon",
        "version_up_to_date" to "Aplikasyon an ajou",
        "version_official" to "Ofisyèl",

        // Session Actions
        "lock_session_btn" to "Fèmen Sesyon Lokal (Verouye)",
        "logout_btn" to "Dekonekte nan Kont la",

        // Toast feedback
        "language_changed_toast" to "Lang chanje avèk siksè"
    )

    private val francais = mapOf(
        // Navigation & Titles
        "settings_title" to "Paramètres & Préférences",
        "settings_back" to "Retour",
        "feed_title" to "Actualités",
        "knowledge_title" to "Connaissances",
        "messages_title" to "Messages",
        "notifications_title" to "Notifications",
        "profile_title" to "Profil",

        // Sections
        "section_appearance" to "Apparence & Accessibilité",
        "section_account" to "Compte & Confidentialité",
        "section_data" to "Économie de Données & Réseau",
        "section_video" to "Préférences Vidéo",
        "section_audio" to "Préférences Audio",
        "section_support" to "Aide, Assistance & Règles",
        "section_about" to "À propos de Gwow",

        // Appearance items
        "theme_title" to "Thème de l'Application",
        "language_title" to "Changer la Langue",
        "text_scale_title" to "Taille du Texte",
        "choose_language" to "Choisir la Langue",
        "choose_theme" to "Choisir le Thème",
        "choose_text_scale" to "Taille du Texte de l'Application",
        "text_scale_hint" to "Sélectionnez une taille adaptée pour un confort de lecture optimal :",
        "close" to "Fermer",

        // Account items
        "private_profile_title" to "Mode Profil Privé",
        "private_profile_on" to "Votre profil est privé : seuls les abonnés approuvés voient vos publications",
        "private_profile_off" to "Votre profil est public : tous les membres peuvent découvrir vos contenus",

        // Data saver
        "data_saver_title" to "Économiseur de Données",
        "data_saver_desc" to "Réduit la qualité des vidéos et des images sur réseau mobile",

        // Video items
        "video_quality_title" to "Qualité Vidéo par Défaut",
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
        "feedback_subtitle" to "Aidez l'équipe Gwow à améliorer votre expérience",
        "privacy_policy_title" to "Politique de Confidentialité",
        "privacy_policy_subtitle" to "Comment nous protégeons et gérons vos données personnelles",
        "terms_title" to "Conditions d'Utilisation & Règles",
        "terms_subtitle" to "Directives pour garantir une communauté saine et respectueuse",

        // About & Version
        "about_gwow_title" to "À propos de Gwow",
        "about_gwow_subtitle" to "Notre mission, nos équipes et la vision pour les créateurs",
        "version_number" to "Numéro de Version",
        "version_up_to_date" to "Application à jour",
        "version_official" to "Officiel",

        // Session Actions
        "lock_session_btn" to "Verrouiller la Session Locale",
        "logout_btn" to "Se Déconnecter du Compte",

        // Toast feedback
        "language_changed_toast" to "Langue modifiée avec succès"
    )

    private val english = mapOf(
        // Navigation & Titles
        "settings_title" to "Settings & Preferences",
        "settings_back" to "Back",
        "feed_title" to "Feed",
        "knowledge_title" to "Knowledge",
        "messages_title" to "Messages",
        "notifications_title" to "Notifications",
        "profile_title" to "Profile",

        // Sections
        "section_appearance" to "Appearance & Accessibility",
        "section_account" to "Account & Privacy",
        "section_data" to "Data Saver & Network",
        "section_video" to "Video Preferences",
        "section_audio" to "Audio Preferences",
        "section_support" to "Help, Support & Policies",
        "section_about" to "About Gwow",

        // Appearance items
        "theme_title" to "App Theme",
        "language_title" to "Change Language",
        "text_scale_title" to "Text Size",
        "choose_language" to "Choose Language",
        "choose_theme" to "Choose App Theme",
        "choose_text_scale" to "App Text Size",
        "text_scale_hint" to "Select a text size comfortable for your daily reading:",
        "close" to "Close",

        // Account items
        "private_profile_title" to "Private Profile Mode",
        "private_profile_on" to "Your profile is private: only approved followers can see your content",
        "private_profile_off" to "Your profile is public: all users can discover your knowledge & videos",

        // Data saver
        "data_saver_title" to "Data Saver Mode",
        "data_saver_desc" to "Reduces video and photo resolution to save mobile cellular data",

        // Video items
        "video_quality_title" to "Default Video Quality",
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
        "feedback_subtitle" to "Help the Gwow team craft a better platform for you",
        "privacy_policy_title" to "Privacy Policy",
        "privacy_policy_subtitle" to "How we protect and secure your personal data",
        "terms_title" to "Terms of Service & Community Guidelines",
        "terms_subtitle" to "Community standards and creator platform commitments",

        // About & Version
        "about_gwow_title" to "About Gwow Platform",
        "about_gwow_subtitle" to "Our mission, founding vision, and creator empowerment",
        "version_number" to "Version Number",
        "version_up_to_date" to "App is up to date",
        "version_official" to "Official",

        // Session Actions
        "lock_session_btn" to "Lock Local Session",
        "logout_btn" to "Log Out of Account",

        // Toast feedback
        "language_changed_toast" to "Language changed successfully"
    )

    private val espanol = mapOf(
        // Navigation & Titles
        "settings_title" to "Ajustes y Preferencias",
        "settings_back" to "Volver",
        "feed_title" to "Noticias",
        "knowledge_title" to "Conocimientos",
        "messages_title" to "Mensajes",
        "notifications_title" to "Notificaciones",
        "profile_title" to "Perfil",

        // Sections
        "section_appearance" to "Apariencia y Accesibilidad",
        "section_account" to "Cuenta y Privacidad",
        "section_data" to "Ahorro de Datos y Red",
        "section_video" to "Preferencias de Video",
        "section_audio" to "Preferencias de Audio",
        "section_support" to "Ayuda, Soporte y Políticas",
        "section_about" to "Acerca de Gwow",

        // Appearance items
        "theme_title" to "Tema de la Aplicación",
        "language_title" to "Cambiar Idioma",
        "text_scale_title" to "Tamaño del Texto",
        "choose_language" to "Seleccionar Idioma",
        "choose_theme" to "Seleccionar Tema",
        "choose_text_scale" to "Tamaño del Texto de la App",
        "text_scale_hint" to "Elige un tamaño cómodo para una mejor lectura diaria:",
        "close" to "Cerrar",

        // Account items
        "private_profile_title" to "Modo Perfil Privado",
        "private_profile_on" to "Tu perfil es privado: sólo tus seguidores aprobados verán tu contenido",
        "private_profile_off" to "Tu perfil es público: todos los usuarios pueden descubrir tus videos",

        // Data saver
        "data_saver_title" to "Modo Ahorro de Datos",
        "data_saver_desc" to "Reduce la resolución de videos e imágenes para ahorrar datos móviles",

        // Video items
        "video_quality_title" to "Calidad de Video por Defecto",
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
        "feedback_subtitle" to "Ayuda al equipo de Gwow a mejorar tu experiencia",
        "privacy_policy_title" to "Política de Privacidad",
        "privacy_policy_subtitle" to "Cómo cuidamos y protegemos tus datos personales",
        "terms_title" to "Términos de Servicio y Normas",
        "terms_subtitle" to "Reglas y estándares para una comunidad positiva",

        // About & Version
        "about_gwow_title" to "Acerca de Gwow",
        "about_gwow_subtitle" to "Nuestra misión y visión para los creadores digitales",
        "version_number" to "Número de Versión",
        "version_up_to_date" to "La aplicación está actualizada",
        "version_official" to "Oficial",

        // Session Actions
        "lock_session_btn" to "Bloquear Sesión Local",
        "logout_btn" to "Cerrar Sesión de la Cuenta",

        // Toast feedback
        "language_changed_toast" to "Idioma cambiado con éxito"
    )
}
