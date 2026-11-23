package com.xxd.compose.ui.seek

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Seek 原理探索页面路由
 */

@Serializable
data object SeekNavRoute : NavRoute

@Serializable
data object RememberSeekRoute : NavRoute

@Serializable
data object SnapShotSeekRoute : NavRoute

@Serializable
data object RecomposeSeekRoute : NavRoute

@Serializable
data object CompositionLocalProviderSeekRoute : NavRoute

val SeekNav = FeatureNavGraph {
    composable<SeekNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Seek",
            pages = listOf(
                NavTabPage("RememberSeek") { RememberSeek() },
                NavTabPage("SnapShotDemoScreen") { SnapShotDemoScreen() },
                NavTabPage("RecomposeSeekScreen") { RecomposeSeekScreen() },
                NavTabPage("CompositionLocalProviderSeek") { CompositionLocalProviderSeekScreen() },
            )
        )
    }
    composable<RememberSeekRoute> { _ ->
        RememberSeek()
    }
    composable<SnapShotSeekRoute> { _ ->
        SnapShotDemoScreen()
    }
    composable<RecomposeSeekRoute> { _ ->
        RecomposeSeekScreen()
    }
    composable<CompositionLocalProviderSeekRoute> { _ ->
        CompositionLocalProviderSeekScreen()
    }
}

val SeekGraphs: List<FeatureNavGraph> = listOf(SeekNav)
