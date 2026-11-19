package com.xxd.compose.navigation

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Navigation 示例页面路由
 */

@Serializable
data object NavigationNavRoute : NavRoute

@Serializable
data object NavigationDemoRoute : NavRoute

val NavigationNav = FeatureNavGraph {
    composable<NavigationNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Navigation",
            pages = listOf(
                NavTabPage("NavigationDemoScreen") { NavigationDemoScreen() }
            )
        )
    }
    composable<NavigationDemoRoute> { _ ->
        NavigationDemoScreen()
    }
}

val NavigationGraphs: List<FeatureNavGraph> = listOf(NavigationNav)
