package com.xxd.compose.ui.component

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavEntryListScreen
import com.xxd.compose.structure.NavMenuItem
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.ui.component.collapsing.CollapsingNav
import com.xxd.compose.ui.component.collapsing.CollapsingNavRoute
import com.xxd.compose.ui.component.paging.PagingNav
import com.xxd.compose.ui.component.paging.PagingNavRoute
import com.xxd.compose.ui.component.pullrefresh.PullRefreshNav
import com.xxd.compose.ui.component.pullrefresh.PullRefreshNavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Component 组件聚合路由图（包含二级入口页面）
 */

@Serializable
data object ComponentGraphRoute : NavRoute

private val componentEntryItems = listOf(
    NavMenuItem("Collapsing", CollapsingNavRoute),
    NavMenuItem("Paging", PagingNavRoute),
    NavMenuItem("PullRefresh", PullRefreshNavRoute),
)

val ComponentEntryNav = FeatureNavGraph {
    composable<ComponentGraphRoute> { _ ->
        NavEntryListScreen(
            title = "Component",
            items = componentEntryItems,
        )
    }
}

val ComponentGraphs: List<FeatureNavGraph> = listOf(ComponentEntryNav, CollapsingNav, PagingNav, PullRefreshNav)
