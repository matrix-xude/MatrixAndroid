package com.xxd.compose.ui.component.pullrefresh

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import com.xxd.compose.ui.component.pullrefresh.demo.PullRefreshBasicDemoScreen
import com.xxd.compose.ui.component.pullrefresh.demo.PullRefreshCustomHeaderDemoScreen
import com.xxd.compose.ui.component.pullrefresh.demo.PullRefreshFullLinkDemoScreen
import com.xxd.compose.ui.component.pullrefresh.demo.PullRefreshModifierDemoScreen
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : PullRefresh 整体跟随下拉刷新组件页面路由
 */

@Serializable
data object PullRefreshNavRoute : NavRoute

@Serializable
data object PullRefreshBasicDemoRoute : NavRoute

@Serializable
data object PullRefreshCustomHeaderDemoRoute : NavRoute

@Serializable
data object PullRefreshModifierDemoRoute : NavRoute

@Serializable
data object PullRefreshFullLinkDemoRoute : NavRoute

val PullRefreshNav = FeatureNavGraph {
    composable<PullRefreshNavRoute> { _ ->
        NavTabContainerScreen(
            title = "PullRefresh",
            pages = listOf(
                NavTabPage("经典刷新") { PullRefreshBasicDemoScreen() },
                NavTabPage("自定义头") { PullRefreshCustomHeaderDemoScreen() },
                NavTabPage("Modifier 组合") { PullRefreshModifierDemoScreen() },
                NavTabPage("三合一联动") { PullRefreshFullLinkDemoScreen() }
            )
        )
    }
    composable<PullRefreshBasicDemoRoute> { _ ->
        PullRefreshBasicDemoScreen()
    }
    composable<PullRefreshCustomHeaderDemoRoute> { _ ->
        PullRefreshCustomHeaderDemoScreen()
    }
    composable<PullRefreshModifierDemoRoute> { _ ->
        PullRefreshModifierDemoScreen()
    }
    composable<PullRefreshFullLinkDemoRoute> { _ ->
        PullRefreshFullLinkDemoScreen()
    }
}
