package com.xxd.compose.mvi

import androidx.navigation.compose.composable
import com.xxd.compose.mvi.usercase.LoginScreen
import com.xxd.compose.structure.AppNavigator
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : MVI 示例页面路由
 */

@Serializable
data object MviNavRoute : NavRoute

@Serializable
data object LoginRoute : NavRoute

val MviNav = FeatureNavGraph {
    composable<MviNavRoute> { _ ->
        NavTabContainerScreen(
            title = "MVI",
            pages = listOf(
                NavTabPage("LoginScreen") {
                    LoginScreen(
                        onNavigateHome = { token ->
                            AppNavigator.popBackWithResult("token", token)
                        }
                    )
                }
            )
        )
    }
    composable<LoginRoute> { _ ->
        LoginScreen(
            onNavigateHome = { token ->
                AppNavigator.popBackWithResult("token", token)
            }
        )
    }
}

val MviGraphs: List<FeatureNavGraph> = listOf(MviNav)
