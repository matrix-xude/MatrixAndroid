package com.xxd.compose.ui.scroll.nested

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : 嵌套滑动页面路由
 */

@Serializable
data object NestedNavRoute : NavRoute

@Serializable
data object MySimpleNestScrollRoute : NavRoute

@Serializable
data object ParallaxCoordinatorLayoutRoute : NavRoute

val NestedNav = FeatureNavGraph {
    composable<NestedNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Nested",
            pages = listOf(
                NavTabPage("MySimpleNestScroll") { MySimpleNestScroll() },
                NavTabPage("ParallaxCoordinatorLayoutSample") { ParallaxCoordinatorLayoutSample() },
            )
        )
    }
    composable<MySimpleNestScrollRoute> { _ ->
        MySimpleNestScroll()
    }
    composable<ParallaxCoordinatorLayoutRoute> { _ ->
        ParallaxCoordinatorLayoutSample()
    }
}
