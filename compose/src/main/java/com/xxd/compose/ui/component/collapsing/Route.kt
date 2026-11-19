package com.xxd.compose.ui.component.collapsing

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import com.xxd.compose.ui.component.collapsing.demo.CollapsingLayoutDemoScreen
import com.xxd.compose.ui.component.collapsing.demo.CollapsingModifierDemoScreen
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Collapsing 折叠组件页面路由
 */

@Serializable
data object CollapsingNavRoute : NavRoute

@Serializable
data object CollapsingLayoutDemoRoute : NavRoute

@Serializable
data object CollapsingModifierDemoRoute : NavRoute

val CollapsingNav = FeatureNavGraph {
    composable<CollapsingNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Collapsing",
            pages = listOf(
                NavTabPage("Layout 封装") { CollapsingLayoutDemoScreen() },
                NavTabPage("Modifier 组合") { CollapsingModifierDemoScreen() }
            )
        )
    }
    composable<CollapsingLayoutDemoRoute> { _ ->
        CollapsingLayoutDemoScreen()
    }
    composable<CollapsingModifierDemoRoute> { _ ->
        CollapsingModifierDemoScreen()
    }
}
