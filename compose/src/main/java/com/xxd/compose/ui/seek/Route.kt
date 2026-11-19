package com.xxd.compose.ui.seek

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Seek 原理探索页面路由
 */

@Serializable
data object RememberSeekRoute : NavRoute

@Serializable
data object SnapShotSeekRoute : NavRoute

@Serializable
data object RecomposeSeekRoute : NavRoute

val SeekNav = FeatureNavGraph {
    composable<RememberSeekRoute> { _ ->
        RememberSeek()
    }
    composable<SnapShotSeekRoute> { _ ->
        SnapShotDemoScreen()
    }
    composable<RecomposeSeekRoute> { _ ->
        RecomposeSeekScreen()
    }
}

val SeekGraphs: List<FeatureNavGraph> = listOf(SeekNav)
