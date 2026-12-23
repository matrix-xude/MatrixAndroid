package com.xxd.compose.ui.basic.widget

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : 核心基础组件（Text / Button / Image / Surface & Card）路由定义
 */

@Serializable
data object BasicWidgetNavRoute : NavRoute

@Serializable
data object BasicTextDemoRoute : NavRoute

@Serializable
data object BasicButtonDemoRoute : NavRoute

@Serializable
data object BasicImageIconDemoRoute : NavRoute

@Serializable
data object BasicSurfaceCardDemoRoute : NavRoute

val BasicWidgetNav = FeatureNavGraph {
    composable<BasicWidgetNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Basic Widget",
            pages = listOf(
                NavTabPage("Text") { TextDemoScreen() },
                NavTabPage("Button") { ButtonDemoScreen() },
                NavTabPage("Image & Icon") { ImageAndIconDemoScreen() },
                NavTabPage("Surface & Card") { SurfaceAndCardDemoScreen() },
            ),
        )
    }
    composable<BasicTextDemoRoute> { _ -> TextDemoScreen() }
    composable<BasicButtonDemoRoute> { _ -> ButtonDemoScreen() }
    composable<BasicImageIconDemoRoute> { _ -> ImageAndIconDemoScreen() }
    composable<BasicSurfaceCardDemoRoute> { _ -> SurfaceAndCardDemoScreen() }
}
