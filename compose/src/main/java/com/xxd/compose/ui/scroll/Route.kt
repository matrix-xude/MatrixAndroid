package com.xxd.compose.ui.scroll

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavEntryListScreen
import com.xxd.compose.structure.NavMenuItem
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.ui.scroll.nested.NestedNav
import com.xxd.compose.ui.scroll.nested.NestedNavRoute
import com.xxd.compose.ui.scroll.refresh.RefreshNav
import com.xxd.compose.ui.scroll.refresh.RefreshNavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Scroll 滑动相关聚合路由图（包含二级入口页面）
 */

@Serializable
data object ScrollGraphRoute : NavRoute

private val scrollEntryItems = listOf(
    NavMenuItem("Nested", NestedNavRoute),
    NavMenuItem("Refresh", RefreshNavRoute),
)

val ScrollEntryNav = FeatureNavGraph {
    composable<ScrollGraphRoute> { _ ->
        NavEntryListScreen(
            title = "Scroll",
            items = scrollEntryItems,
        )
    }
}

val ScrollGraphs: List<FeatureNavGraph> = listOf(ScrollEntryNav, NestedNav, RefreshNav)
