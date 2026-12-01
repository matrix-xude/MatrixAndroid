package com.xxd.compose.ui.animate

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavEntryListScreen
import com.xxd.compose.structure.NavMenuItem
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.ui.animate.beginner.AnimateBeginnerNav
import com.xxd.compose.ui.animate.beginner.AnimateBeginnerNavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/24
 *    desc   : Scroll 滑动相关聚合路由图（包含二级入口页面）
 */

@Serializable
data object AnimateGraphRoute : NavRoute

private val animateEntryItems = listOf(
    NavMenuItem("Beginner", AnimateBeginnerNavRoute),
)

val AnimateEntryNav = FeatureNavGraph {
    composable<AnimateGraphRoute> { _ ->
        NavEntryListScreen(
            title = "Animate",
            items = animateEntryItems,
        )
    }
}

val AnimateGraphs: List<FeatureNavGraph> = listOf(AnimateEntryNav, AnimateBeginnerNav)
