package com.xxd.compose.ui.basic.layout

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : 基础布局容器（Row / Column / Box / FlowRow）路由定义
 */

@Serializable
data object BasicLayoutNavRoute : NavRoute

@Serializable
data object BasicRowDemoRoute : NavRoute

@Serializable
data object BasicColumnDemoRoute : NavRoute

@Serializable
data object BasicBoxDemoRoute : NavRoute

@Serializable
data object BasicFlowSpacerDemoRoute : NavRoute

val BasicLayoutNav = FeatureNavGraph {
    // 带顶部横滑 Tab 的容器入口
    composable<BasicLayoutNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Basic Layout",
            pages = listOf(
                NavTabPage("Row") { RowDemoScreen() },
                NavTabPage("Column") { ColumnDemoScreen() },
                NavTabPage("Box") { BoxDemoScreen() },
                NavTabPage("Flow & Spacer") { FlowAndSpacerDemoScreen() },
            ),
        )
    }
    // 各子 Demo 独立直达路由
    composable<BasicRowDemoRoute> { _ -> RowDemoScreen() }
    composable<BasicColumnDemoRoute> { _ -> ColumnDemoScreen() }
    composable<BasicBoxDemoRoute> { _ -> BoxDemoScreen() }
    composable<BasicFlowSpacerDemoRoute> { _ -> FlowAndSpacerDemoScreen() }
}
