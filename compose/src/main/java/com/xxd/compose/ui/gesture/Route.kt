package com.xxd.compose.ui.gesture

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Gesture 手势页面路由
 */

@Serializable
data object GestureNavRoute : NavRoute

@Serializable
data object GestureEntranceRoute : NavRoute
@Serializable
data object ThreePassGestureDemo : NavRoute

val GestureNav = FeatureNavGraph {
    composable<GestureNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Gesture",
            pages = listOf(
                NavTabPage("GestureEntrance") { GestureEntrance() },
                NavTabPage("ThreePassGestureDemo") { ThreePassGestureDemo() }
            )
        )
    }
    composable<GestureEntranceRoute> { _ ->
        GestureEntrance()
    }
    composable<ThreePassGestureDemo> { _ ->
        ThreePassGestureDemo()
    }
}

val GestureGraphs: List<FeatureNavGraph> = listOf(GestureNav)
