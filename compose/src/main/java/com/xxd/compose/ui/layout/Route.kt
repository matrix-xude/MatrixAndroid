package com.xxd.compose.ui.layout

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Layout 阶段页面路由
 */

@Serializable
data object LayoutAPIRoute : NavRoute

@Serializable
data object MyStaggeredGridLayoutRoute : NavRoute

val LayoutNav = FeatureNavGraph {
    composable<LayoutAPIRoute> { _ ->
        LayoutAPIDemoScreen()
    }
    composable<MyStaggeredGridLayoutRoute> { _ ->
        MyStaggeredGridLayoutTest()
    }
}

val LayoutGraphs: List<FeatureNavGraph> = listOf(LayoutNav)
