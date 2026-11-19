package com.xxd.compose.ui.scroll

import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.ui.scroll.nested.NestedNav
import com.xxd.compose.ui.scroll.refresh.RefreshNav

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Scroll 滑动相关聚合路由图
 */

val ScrollGraphs: List<FeatureNavGraph> = listOf(NestedNav, RefreshNav)
