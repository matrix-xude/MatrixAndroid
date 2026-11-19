package com.xxd.compose.ui.lazy

import androidx.navigation.compose.composable
import com.xxd.compose.data.FakeData
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Lazy 列表页面路由
 */

@Serializable
data object ExpandableLazyColumnRoute : NavRoute

val LazyNav = FeatureNavGraph {
    composable<ExpandableLazyColumnRoute> { _ ->
        ExpandableLazyColumn(title = "展开测试", list = FakeData.fakeSimpleList(20))
    }
}

val LazyGraphs: List<FeatureNavGraph> = listOf(LazyNav)
