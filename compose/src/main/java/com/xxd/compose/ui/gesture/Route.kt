package com.xxd.compose.ui.gesture

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Gesture 手势页面路由
 */

@Serializable
data object GestureEntranceRoute : NavRoute

val GestureNav = FeatureNavGraph {
    composable<GestureEntranceRoute> { _ ->
        GestureEntrance()
    }
}

val GestureGraphs: List<FeatureNavGraph> = listOf(GestureNav)
