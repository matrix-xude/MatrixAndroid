package com.xxd.compose.ui.scroll.nested

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : 嵌套滑动页面路由
 */

@Serializable
data object MySimpleNestScrollRoute : NavRoute

@Serializable
data object ParallaxCoordinatorLayoutRoute : NavRoute

val NestedNav = FeatureNavGraph {
    composable<MySimpleNestScrollRoute> { _ ->
        MySimpleNestScroll()
    }
    composable<ParallaxCoordinatorLayoutRoute> { _ ->
        ParallaxCoordinatorLayoutSample()
    }
}
