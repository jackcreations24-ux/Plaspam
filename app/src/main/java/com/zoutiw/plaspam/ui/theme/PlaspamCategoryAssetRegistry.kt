package com.zoutiw.plaspam.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.R

/**
 * Centralized Category Representation for Plaspam.
 * Every category is mapped to a genuine 3D Glass PNG illustration.
 */
enum class PlaspamCategory(
    val id: String,
    val canonicalTitle: String,
    @DrawableRes val drawableRes: Int,
    @DrawableRes val featuredHeroDrawableRes: Int = drawableRes
) {
    MASTERCLASS(
        id = "masterclass",
        canonicalTitle = "Konesans & Masterclass",
        drawableRes = R.drawable.ic_category_masterclass_3d,
        featuredHeroDrawableRes = R.drawable.img_featured_masterclass_cap_3d
    ),
    AI_TECH(
        id = "ai",
        canonicalTitle = "AI & Teknoloji",
        drawableRes = R.drawable.ic_category_ai_3d,
        featuredHeroDrawableRes = R.drawable.img_featured_masterclass_ai_3d
    ),
    VIDEO(
        id = "video",
        canonicalTitle = "Videyo & Media",
        drawableRes = R.drawable.ic_category_video_3d
    ),
    AUDIO(
        id = "audio",
        canonicalTitle = "Audio & Podcast",
        drawableRes = R.drawable.ic_category_audio_3d
    ),
    BUSINESS(
        id = "business",
        canonicalTitle = "SaaS & Biznis",
        drawableRes = R.drawable.ic_category_business_3d
    ),
    DESIGN(
        id = "design",
        canonicalTitle = "UI/UX & Design",
        drawableRes = R.drawable.ic_category_design_3d
    ),
    COMMUNITY(
        id = "community",
        canonicalTitle = "Kominote & Live",
        drawableRes = R.drawable.ic_category_community_3d
    ),
    GIFTS(
        id = "gifts",
        canonicalTitle = "Kado & Rekonpans",
        drawableRes = R.drawable.ic_category_gifts_3d
    ),
    SECURITY(
        id = "security",
        canonicalTitle = "Sekirite & Lisans",
        drawableRes = R.drawable.ic_category_security_3d
    ),
    GENERAL(
        id = "general",
        canonicalTitle = "Ide Itil & Jeneral",
        drawableRes = R.drawable.ic_category_general_3d
    )
}

/**
 * Central Category Asset Registry:
 * Provides robust resolution of any category name, identifier, tag, or display text
 * into its corresponding 3D Glass illustration.
 * Always guarantees a safe fallback without crashing.
 */
object PlaspamCategoryRegistry {

    fun resolve(identifierOrLabel: String?): PlaspamCategory {
        if (identifierOrLabel.isNullOrBlank()) return PlaspamCategory.GENERAL
        val query = identifierOrLabel.trim().lowercase()

        return when {
            // Masterclass & Education
            query == "masterclass" || query == "education" || query == "konesans" ||
            query.contains("masterclass") || query.contains("konesans") || query.contains("kou konplè") ||
            query.contains("edikatif") || query.contains("kou") -> PlaspamCategory.MASTERCLASS

            // AI & Technology
            query == "ai" || query == "ai_tech" || query == "tech" || query.contains("kodaj") ||
            query.contains("prompt") || query.contains("robot") || query.contains("automation") ||
            query.contains("teknoloji") || query.contains("dev") -> PlaspamCategory.AI_TECH

            // Video & Media
            query == "video" || query.contains("videyo") || query.contains("media3") ||
            query.contains("compose & media3") || query.contains("movie") || query.contains("stream") -> PlaspamCategory.VIDEO

            // Audio & Music
            query == "audio" || query.contains("podcast") || query.contains("odyo") ||
            query.contains("mizik") || query.contains("beats") || query.contains("sound") -> PlaspamCategory.AUDIO

            // SaaS & Business
            query == "business" || query == "saas" || query.contains("biznis") ||
            query.contains("monetizasyon") || query.contains("antreprenè") || query.contains("finans") -> PlaspamCategory.BUSINESS

            // Design & UI/UX
            query == "design" || query == "ui_ux" || query.contains("ui/ux") ||
            query.contains("konsepsyon") || query.contains("tokens") || query.contains("motion") -> PlaspamCategory.DESIGN

            // Gifts & Rewards
            query == "gifts" || query == "rewards" || query.contains("kado") ||
            query.contains("badj") || query.contains("diaman") || query.contains("trophy") ||
            query.contains("pk battle") -> PlaspamCategory.GIFTS

            // Community & Live
            query == "community" || query == "live" || query.contains("kominote") ||
            query.contains("gwoup") || query.contains("zanmi") || query.contains("broadcast") -> PlaspamCategory.COMMUNITY

            // Security & License
            query == "security" || query.contains("sekirite") || query.contains("lisans") ||
            query.contains("watermark") || query.contains("debloke") || query.contains("verifye") -> PlaspamCategory.SECURITY

            else -> PlaspamCategory.GENERAL
        }
    }

    @DrawableRes
    fun getDrawableForCategory(identifierOrLabel: String?): Int {
        return resolve(identifierOrLabel).drawableRes
    }

    @DrawableRes
    fun getFeaturedHeroDrawableForCategory(identifierOrLabel: String?): Int {
        return resolve(identifierOrLabel).featuredHeroDrawableRes
    }
}

/**
 * Reusable, automatic 3D Glass Category Badge.
 * Automatically looks up the registered 3D illustration and renders
 * a crisp, glossy glassmorphic badge with specular edge and preserved label.
 */
@Composable
fun PlaspamCategoryBadge(
    category: String,
    modifier: Modifier = Modifier,
    iconSize: Dp = 16.dp,
    fontSize: TextUnit = 11.sp,
    textColor: Color = if (LocalIsDarkTheme.current) Color(0xFFC7D2FE) else PlaspamGlassTokens.PrimaryIndigo,
    backgroundColor: Color = if (LocalIsDarkTheme.current) Color(0xFF1E1B4B) else Color(0xFFEEF2FF),
    borderColor: Color = if (LocalIsDarkTheme.current) Color(0xFF3730A3) else Color(0xFFDCE4FF)
) {
    val categoryItem = PlaspamCategoryRegistry.resolve(category)
    val shape = RoundedCornerShape(50.dp)

    Surface(
        shape = shape,
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Image(
                painter = painterResource(id = categoryItem.drawableRes),
                contentDescription = categoryItem.canonicalTitle,
                modifier = Modifier.size(iconSize),
                contentScale = ContentScale.Fit
            )
            Text(
                text = category,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize
                ),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
