package com.xxd.compose.navigation

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Navigation 示例页面路由
 */

@Serializable
data object NavigationDemoRoute : NavRoute

val NavigationNav = FeatureNavGraph {
    composable<NavigationDemoRoute> { _ ->
        NavigationDemoScreen()
    }
}

val NavigationGraphs: List<FeatureNavGraph> = listOf(NavigationNav)
