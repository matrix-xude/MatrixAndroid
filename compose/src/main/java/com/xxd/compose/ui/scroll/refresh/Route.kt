package com.xxd.compose.ui.scroll.refresh

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : 下拉刷新页面路由
 */

@Serializable
data object RefreshNavRoute : NavRoute

@Serializable
data object PullToRefreshDemoRoute : NavRoute

@Serializable
data object PullToRefreshModifierDemoRoute : NavRoute

val RefreshNav = FeatureNavGraph {
    composable<RefreshNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Refresh",
            pages = listOf(
                NavTabPage("PullToRefreshDemo") { PullToRefreshDemo() },
                NavTabPage("PullToRefreshModifierDemo") { PullToRefreshModifierDemo() },
            )
        )
    }
    composable<PullToRefreshDemoRoute> { _ ->
        PullToRefreshDemo()
    }
    composable<PullToRefreshModifierDemoRoute> { _ ->
        PullToRefreshModifierDemo()
    }
}
