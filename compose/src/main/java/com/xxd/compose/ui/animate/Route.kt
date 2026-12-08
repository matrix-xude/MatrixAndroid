package com.xxd.compose.ui.animate

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavEntryListScreen
import com.xxd.compose.structure.NavMenuItem
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.ui.animate.animatable.AnimateAnimatableNav
import com.xxd.compose.ui.animate.animatable.AnimateAnimatableNavRoute
import com.xxd.compose.ui.animate.beginner.AnimateBeginnerNav
import com.xxd.compose.ui.animate.beginner.AnimateBeginnerNavRoute
import com.xxd.compose.ui.animate.infinite.AnimateInfiniteNav
import com.xxd.compose.ui.animate.infinite.AnimateInfiniteNavRoute
import com.xxd.compose.ui.animate.lowlevel.AnimateLowLevelNav
import com.xxd.compose.ui.animate.lowlevel.AnimateLowLevelNavRoute
import com.xxd.compose.ui.animate.spec.AnimateSpecNav
import com.xxd.compose.ui.animate.spec.AnimateSpecNavRoute
import com.xxd.compose.ui.animate.transition.AnimateTransitionNav
import com.xxd.compose.ui.animate.transition.AnimateTransitionNavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/24
 *    desc   : Animation 相关聚合路由图（包含二级入口页面）
 */

@Serializable
data object AnimateGraphRoute : NavRoute

private val animateEntryItems = listOf(
    NavMenuItem("Beginner", AnimateBeginnerNavRoute),
    NavMenuItem("Spec & Converter (L0)", AnimateSpecNavRoute),
    NavMenuItem("Animatable 分支 (管线B)", AnimateAnimatableNavRoute),
    NavMenuItem("Transition 分支 (管线A)", AnimateTransitionNavRoute),
    NavMenuItem("Infinite 分支 (无限循环)", AnimateInfiniteNavRoute),
    NavMenuItem("LowLevel 帧循环 (L1~L2)", AnimateLowLevelNavRoute),
)

val AnimateEntryNav = FeatureNavGraph {
    composable<AnimateGraphRoute> { _ ->
        NavEntryListScreen(
            title = "Animate",
            items = animateEntryItems,
        )
    }
}

val AnimateGraphs: List<FeatureNavGraph> = listOf(
    AnimateEntryNav,
    AnimateBeginnerNav,
    AnimateSpecNav,
    AnimateAnimatableNav,
    AnimateTransitionNav,
    AnimateInfiniteNav,
    AnimateLowLevelNav,
)
