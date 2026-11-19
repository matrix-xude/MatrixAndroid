package com.xxd.compose.ui.component.collapsing

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Collapsing 折叠组件页面路由
 */

@Serializable
data object NestedScrollDemoRoute : NavRoute

val CollapsingNav = FeatureNavGraph {
    composable<NestedScrollDemoRoute> { _ ->
        NestedScrollDemoScreen()
    }
}

val CollapsingGraphs: List<FeatureNavGraph> = listOf(CollapsingNav)
