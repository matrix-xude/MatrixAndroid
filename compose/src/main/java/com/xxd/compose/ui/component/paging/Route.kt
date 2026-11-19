package com.xxd.compose.ui.component.paging

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import com.xxd.compose.ui.component.paging.demo.PagingCollapsingDemoScreen
import com.xxd.compose.ui.component.paging.demo.PagingColumnDemoScreen
import com.xxd.compose.ui.component.paging.demo.PagingGridCustomFooterDemoScreen
import com.xxd.compose.ui.component.paging.demo.PagingModifierDemoScreen
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : Paging 列表状态与分页组件页面路由
 */

@Serializable
data object PagingNavRoute : NavRoute

@Serializable
data object PagingColumnDemoRoute : NavRoute

@Serializable
data object PagingGridDemoRoute : NavRoute

@Serializable
data object PagingModifierDemoRoute : NavRoute

@Serializable
data object PagingCollapsingDemoRoute : NavRoute

val PagingNav = FeatureNavGraph {
    composable<PagingNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Paging",
            pages = listOf(
                NavTabPage("Column") { PagingColumnDemoScreen() },
                NavTabPage("Grid/自定义") { PagingGridCustomFooterDemoScreen() },
                NavTabPage("中层组合") { PagingModifierDemoScreen() },
                NavTabPage("折叠联动") { PagingCollapsingDemoScreen() }
            )
        )
    }
    composable<PagingColumnDemoRoute> { _ ->
        PagingColumnDemoScreen()
    }
    composable<PagingGridDemoRoute> { _ ->
        PagingGridCustomFooterDemoScreen()
    }
    composable<PagingModifierDemoRoute> { _ ->
        PagingModifierDemoScreen()
    }
    composable<PagingCollapsingDemoRoute> { _ ->
        PagingCollapsingDemoScreen()
    }
}
