package com.xxd.compose.ui.modifier

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Modifier 自定义节点页面路由
 */

@Serializable
data object ModifierNavRoute : NavRoute

@Serializable
data object TestMyDraggableBadgeRoute : NavRoute

val ModifierNav = FeatureNavGraph {
    composable<ModifierNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Modifier",
            pages = listOf(
                NavTabPage("TestMyDraggableBadge") { TestMyDraggableBadge() }
            )
        )
    }
    composable<TestMyDraggableBadgeRoute> { _ ->
        TestMyDraggableBadge()
    }
}

val ModifierGraphs: List<FeatureNavGraph> = listOf(ModifierNav)
