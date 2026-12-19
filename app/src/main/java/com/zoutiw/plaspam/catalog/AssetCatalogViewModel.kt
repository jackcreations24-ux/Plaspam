package com.zoutiw.plaspam.catalog

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.repository.VirtualGiftRepository

/**
 * Provides bundled 3D Emoji & Virtual Gift catalog repositories cleanly to Compose surfaces
 * without calling singleton `.getInstance(context)` directly inside screen or sheet Composables.
 */
class AssetCatalogViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext

    val emojiRepository: EmojiRepository by lazy {
        EmojiRepository.getInstance(appContext).apply {
            attachContextIfNeeded(appContext)
        }
    }

    val virtualGiftRepository: VirtualGiftRepository by lazy {
        VirtualGiftRepository.getInstance(appContext)
    }

    private val plaspamRepository: PlaspamRepository by lazy {
        PlaspamRepository.getInstance(appContext)
    }

    fun publishUsefulIdeaStatus(
        title: String,
        content: String,
        mediaUrl: String?,
        mediaType: String,
        backgroundGradientIndex: Int,
        categoryBadge: String,
        privacyAudience: String,
        fontStyleIndex: Int,
        textAlignIndex: Int
    ) {
        plaspamRepository.postUsefulIdeaAsync(
            title = title,
            content = content,
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            backgroundGradientIndex = backgroundGradientIndex,
            categoryBadge = categoryBadge,
            privacyAudience = privacyAudience,
            fontStyleIndex = fontStyleIndex,
            textAlignIndex = textAlignIndex
        )
    }
}

@Composable
internal fun rememberAssetCatalogViewModel(
    override: AssetCatalogViewModel? = null
): AssetCatalogViewModel {
    if (override != null) return override
    val owner = LocalViewModelStoreOwner.current
    if (owner != null) {
        return viewModel(viewModelStoreOwner = owner)
    }
    val app = LocalContext.current.applicationContext as Application
    return remember(app) { AssetCatalogViewModel(app) }
}
