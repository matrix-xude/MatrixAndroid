package com.xxd.compose.ui.basic

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavEntryListScreen
import com.xxd.compose.structure.NavMenuItem
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.ui.basic.feedback.BasicFeedbackNav
import com.xxd.compose.ui.basic.feedback.BasicFeedbackNavRoute
import com.xxd.compose.ui.basic.input.BasicInputNav
import com.xxd.compose.ui.basic.input.BasicInputNavRoute
import com.xxd.compose.ui.basic.layout.BasicLayoutNav
import com.xxd.compose.ui.basic.layout.BasicLayoutNavRoute
import com.xxd.compose.ui.basic.scaffold.BasicScaffoldNav
import com.xxd.compose.ui.basic.scaffold.BasicScaffoldNavRoute
import com.xxd.compose.ui.basic.widget.BasicWidgetNav
import com.xxd.compose.ui.basic.widget.BasicWidgetNavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Compose 基础组件与 Material3 常用组件聚合路由图（包含二级入口页面）
 */

@Serializable
data object BasicGraphRoute : NavRoute

// 二级入口菜单列表，按组件职责划分为 5 大分类
private val basicEntryItems = listOf(
    NavMenuItem("Layout (Row / Column / Box / Flow)", BasicLayoutNavRoute),
    NavMenuItem("Widget (Text / Button / Image / Card)", BasicWidgetNavRoute),
    NavMenuItem("Input (TextField / Switch / Slider / Chip)", BasicInputNavRoute),
    NavMenuItem("Feedback (Progress / Dialog / Sheet / Snackbar)", BasicFeedbackNavRoute),
    NavMenuItem("Scaffold (TopAppBar / NavBar / Drawer / Tab)", BasicScaffoldNavRoute),
)

val BasicEntryNav = FeatureNavGraph {
    composable<BasicGraphRoute> { _ ->
        NavEntryListScreen(
            title = "Basic Components",
            items = basicEntryItems,
        )
    }
}

// 聚合当前二级入口与全部子模块的 FeatureNavGraph，供 MainActivity 统一注册
val BasicGraphs: List<FeatureNavGraph> = listOf(
    BasicEntryNav,
    BasicLayoutNav,
    BasicWidgetNav,
    BasicInputNav,
    BasicFeedbackNav,
    BasicScaffoldNav,
)
