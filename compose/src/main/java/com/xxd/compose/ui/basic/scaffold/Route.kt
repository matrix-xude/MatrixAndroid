package com.xxd.compose.ui.basic.scaffold

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Material3 页面框架与导航栏（Scaffold / TopAppBar / NavigationBar / Drawer / TabRow）路由定义
 */

@Serializable
data object BasicScaffoldNavRoute : NavRoute

@Serializable
data object BasicScaffoldTopBarDemoRoute : NavRoute

@Serializable
data object BasicNavBarTabDemoRoute : NavRoute

val BasicScaffoldNav = FeatureNavGraph {
    composable<BasicScaffoldNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Basic Scaffold",
            pages = listOf(
                NavTabPage("Scaffold & TopBar") { ScaffoldAndTopBarDemoScreen() },
                NavTabPage("NavBar & Tab") { NavBarAndTabDemoScreen() },
            ),
        )
    }
    composable<BasicScaffoldTopBarDemoRoute> { _ -> ScaffoldAndTopBarDemoScreen() }
    composable<BasicNavBarTabDemoRoute> { _ -> NavBarAndTabDemoScreen() }
}
