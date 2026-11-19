package com.xxd.compose.ui.scroll.refresh

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : 下拉刷新页面路由
 */

@Serializable
data object PullToRefreshDemoRoute : NavRoute

@Serializable
data object PullToRefreshModifierDemoRoute : NavRoute

val RefreshNav = FeatureNavGraph {
    composable<PullToRefreshDemoRoute> { _ ->
        PullToRefreshDemo()
    }
    composable<PullToRefreshModifierDemoRoute> { _ ->
        PullToRefreshModifierDemo()
    }
}
