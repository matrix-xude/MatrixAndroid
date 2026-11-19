package com.xxd.compose.hilt

import androidx.navigation.compose.composable
import com.xxd.compose.structure.AppNavigator
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Hilt 模块页面路由
 */

@Serializable
data object HiltNavRoute : NavRoute

@Serializable
data object HiltDemoRoute : NavRoute

val HiltNav = FeatureNavGraph {
    composable<HiltNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Hilt",
            pages = listOf(
                NavTabPage("HiltDemoScreen") {
                    HiltDemoScreen(onBackToMain = { AppNavigator.navigateUp() })
                }
            )
        )
    }
    composable<HiltDemoRoute> { _ ->
        HiltDemoScreen(onBackToMain = { AppNavigator.navigateUp() })
    }
}

val HiltGraphs: List<FeatureNavGraph> = listOf(HiltNav)
