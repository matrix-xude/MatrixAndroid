package com.xxd.compose.ui.animate.infinite

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 InfiniteTransition 无限帧循环分支路由
 */

@Serializable
data object AnimateInfiniteNavRoute : NavRoute

@Serializable
data object PulseAndRotateNavRoute : NavRoute

@Serializable
data object ShimmerSkeletonNavRoute : NavRoute

val AnimateInfiniteNav = FeatureNavGraph {
    composable<AnimateInfiniteNavRoute> { _ ->
        NavTabContainerScreen(
            title = "L3: Infinite 分支",
            pages = listOf(
                NavTabPage("PulseAndRotate") { PulseAndRotateDemo() },
                NavTabPage("ShimmerSkeleton") { ShimmerSkeletonDemo() },
            )
        )
    }
    composable<PulseAndRotateNavRoute> { _ -> PulseAndRotateDemo() }
    composable<ShimmerSkeletonNavRoute> { _ -> ShimmerSkeletonDemo() }
}
