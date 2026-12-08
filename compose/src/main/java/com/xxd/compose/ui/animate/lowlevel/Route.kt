package com.xxd.compose.ui.animate.lowlevel

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L1~L2 底层 Animation / AnimationState 帧循环路由
 */

@Serializable
data object AnimateLowLevelNavRoute : NavRoute

@Serializable
data object AnimationStateFlingNavRoute : NavRoute

@Serializable
data object DirectAnimationFrameNavRoute : NavRoute

val AnimateLowLevelNav = FeatureNavGraph {
    composable<AnimateLowLevelNavRoute> { _ ->
        NavTabContainerScreen(
            title = "L1~L2: LowLevel 帧循环",
            pages = listOf(
                NavTabPage("AnimationStateFling") { AnimationStateFlingDemo() },
                NavTabPage("DirectAnimationFrame") { DirectAnimationFrameDemo() },
            )
        )
    }
    composable<AnimationStateFlingNavRoute> { _ -> AnimationStateFlingDemo() }
    composable<DirectAnimationFrameNavRoute> { _ -> DirectAnimationFrameDemo() }
}
