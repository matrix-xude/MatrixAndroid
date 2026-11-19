package com.xxd.compose.ui.draw

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Draw阶段页面路由
 */

@Serializable
data object DrawNavRoute : NavRoute
@Serializable
data object DrawAPIRoute : NavRoute
@Serializable
data object FoldedCardRoute : NavRoute
@Serializable
data object MyCustomViewRoute : NavRoute

// 直接内聚在当前页面文件中
val DrawNav = FeatureNavGraph {
    composable<DrawNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Draw",
            pages = listOf(
                NavTabPage("DrawAPIDemoScreen") { DrawAPIDemoScreen() },
                NavTabPage("FoldedCardDemoScreen") { FoldedCardDemoScreen() },
                NavTabPage("MyCustomViewPreview") { MyCustomViewPreview() },
            )
        )
    }
    composable<DrawAPIRoute> { _ ->
        DrawAPIDemoScreen()
    }
    composable<FoldedCardRoute> { _ ->
        FoldedCardDemoScreen()
    }
    composable<MyCustomViewRoute> { _ ->
        MyCustomViewPreview()
    }
}

val DrawGraphs: List<FeatureNavGraph> = listOf(DrawNav)
