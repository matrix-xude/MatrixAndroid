package com.xxd.compose.ui.animate.spec

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L0 AnimationSpec & TwoWayConverter 路由
 */

@Serializable
data object AnimateSpecNavRoute : NavRoute

@Serializable
data object SpringVsTweenNavRoute : NavRoute

@Serializable
data object KeyframesAndSnapNavRoute : NavRoute

@Serializable
data object CustomConverterNavRoute : NavRoute

val AnimateSpecNav = FeatureNavGraph {
    composable<AnimateSpecNavRoute> { _ ->
        NavTabContainerScreen(
            title = "L0: Spec & Converter",
            pages = listOf(
                NavTabPage("SpringVsTween") { SpringVsTweenDemo() },
                NavTabPage("KeyframesAndSnap") { KeyframesAndSnapDemo() },
                NavTabPage("CustomConverter") { CustomConverterDemo() },
            )
        )
    }
    composable<SpringVsTweenNavRoute> { _ -> SpringVsTweenDemo() }
    composable<KeyframesAndSnapNavRoute> { _ -> KeyframesAndSnapDemo() }
    composable<CustomConverterNavRoute> { _ -> CustomConverterDemo() }
}
