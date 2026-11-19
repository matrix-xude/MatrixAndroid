package com.xxd.compose.ui.effect

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : SideEffect 副作用页面路由
 */

@Serializable
data object EffectNavRoute : NavRoute

@Serializable
data object SideEffectAPIRoute : NavRoute

@Serializable
data object CountDownTextDemoRoute : NavRoute

val EffectNav = FeatureNavGraph {
    composable<EffectNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Effect",
            pages = listOf(
                NavTabPage("SideEffectAPIScreen") { SideEffectAPIScreen() },
                NavTabPage("CountDownTextDemo") { CountDownTextDemo() },
            )
        )
    }
    composable<SideEffectAPIRoute> { _ ->
        SideEffectAPIScreen()
    }
    composable<CountDownTextDemoRoute> { _ ->
        CountDownTextDemo()
    }
}

val EffectGraphs: List<FeatureNavGraph> = listOf(EffectNav)
