package com.xxd.compose.ui.effect

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : SideEffect 副作用页面路由
 */

@Serializable
data object SideEffectAPIRoute : NavRoute

@Serializable
data object CountDownTextDemoRoute : NavRoute

val EffectNav = FeatureNavGraph {
    composable<SideEffectAPIRoute> { _ ->
        SideEffectAPIScreen()
    }
    composable<CountDownTextDemoRoute> { _ ->
        CountDownTextDemo()
    }
}

val EffectGraphs: List<FeatureNavGraph> = listOf(EffectNav)
