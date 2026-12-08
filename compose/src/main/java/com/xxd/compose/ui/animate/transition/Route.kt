package com.xxd.compose.ui.animate.transition

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 A：Transition<S> 单主时钟状态机分支路由
 */

@Serializable
data object AnimateTransitionNavRoute : NavRoute

@Serializable
data object UpdateAndSeekableNavRoute : NavRoute

@Serializable
data object AnimatedVisibilityNavRoute : NavRoute

@Serializable
data object AnimatedContentAndCrossfadeNavRoute : NavRoute

@Serializable
data object SharedElementNavRoute : NavRoute

val AnimateTransitionNav = FeatureNavGraph {
    composable<AnimateTransitionNavRoute> { _ ->
        NavTabContainerScreen(
            title = "L3: Transition 分支",
            pages = listOf(
                NavTabPage("UpdateAndSeekable") { UpdateAndSeekableDemo() },
                NavTabPage("AnimatedVisibility") { AnimatedVisibilityDemo() },
                NavTabPage("AnimatedContent & Crossfade") { AnimatedContentAndCrossfadeDemo() },
                NavTabPage("SharedElement") { SharedElementDemo() },
            )
        )
    }
    composable<UpdateAndSeekableNavRoute> { _ -> UpdateAndSeekableDemo() }
    composable<AnimatedVisibilityNavRoute> { _ -> AnimatedVisibilityDemo() }
    composable<AnimatedContentAndCrossfadeNavRoute> { _ -> AnimatedContentAndCrossfadeDemo() }
    composable<SharedElementNavRoute> { _ -> SharedElementDemo() }
}
