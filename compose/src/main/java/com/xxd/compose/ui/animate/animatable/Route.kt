package com.xxd.compose.ui.animate.animatable

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 B：Animatable + MutatorMutex 分支路由
 */

@Serializable
data object AnimateAnimatableNavRoute : NavRoute

@Serializable
data object AnimateAsStateNavRoute : NavRoute

@Serializable
data object AnimateContentSizeNavRoute : NavRoute

@Serializable
data object LazyAnimateItemNavRoute : NavRoute

@Serializable
data object CoroutineChoreographyNavRoute : NavRoute

@Serializable
data object GestureFlingNavRoute : NavRoute

val AnimateAnimatableNav = FeatureNavGraph {
    composable<AnimateAnimatableNavRoute> { _ ->
        NavTabContainerScreen(
            title = "L3: Animatable 分支",
            pages = listOf(
                NavTabPage("AnimateAsState") { AnimateAsStateDemo() },
                NavTabPage("AnimateContentSize") { AnimateContentSizeDemo() },
                NavTabPage("LazyAnimateItem") { LazyAnimateItemDemo() },
                NavTabPage("CoroutineChoreography") { CoroutineChoreographyDemo() },
                NavTabPage("GestureFling") { GestureFlingDemo() },
            )
        )
    }
    composable<AnimateAsStateNavRoute> { _ -> AnimateAsStateDemo() }
    composable<AnimateContentSizeNavRoute> { _ -> AnimateContentSizeDemo() }
    composable<LazyAnimateItemNavRoute> { _ -> LazyAnimateItemDemo() }
    composable<CoroutineChoreographyNavRoute> { _ -> CoroutineChoreographyDemo() }
    composable<GestureFlingNavRoute> { _ -> GestureFlingDemo() }
}
