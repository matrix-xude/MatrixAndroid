package com.xxd.compose.ui.animate.beginner

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/24
 *    desc   : 入门级动画路由
 */

@Serializable
data object AnimateBeginnerNavRoute : NavRoute

@Serializable
data object SimpleStateAnimationNavRoute : NavRoute

@Serializable
data object VisibilityAnimationNavRoute : NavRoute

@Serializable
data object MultiPropertyAnimationNavRoute : NavRoute

@Serializable
data object BounceClickAnimationNavRoute : NavRoute


val AnimateBeginnerNav = FeatureNavGraph {
    composable<AnimateBeginnerNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Beginner",
            pages = listOf(
                NavTabPage("SimpleStateAnimation") { SimpleStateAnimation() },
                NavTabPage("VisibilityAnimation") { VisibilityAnimation() },
                NavTabPage("MultiPropertyAnimation") { MultiPropertyAnimation() },
                NavTabPage("BounceClickAnimation") { BounceClickAnimation() }
            )
        )
    }
    composable<SimpleStateAnimationNavRoute> { _ ->
        SimpleStateAnimation()
    }
    composable<VisibilityAnimationNavRoute> { _ ->
        VisibilityAnimation()
    }
    composable<MultiPropertyAnimationNavRoute> { _ ->
        MultiPropertyAnimation()
    }
    composable<BounceClickAnimationNavRoute> { _ ->
        BounceClickAnimation()
    }
}
