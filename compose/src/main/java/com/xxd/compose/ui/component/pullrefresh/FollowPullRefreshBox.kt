@file:OptIn(ExperimentalMaterial3Api::class)

package com.xxd.compose.ui.component.pullrefresh

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 高层：开箱即用的“整体跟随下移式”下拉刷新容器 (Convenience Layout)
 *             复用 Material3 官方 PullToRefreshState + Modifier.pullToRefresh 的嵌套滚动与物理回弹，
 *             配合中层 followPullContent / followPullHeader 实现类似 SmartRefreshLayout 的经典下拉刷新体验
 */

/**
 * 整体跟随下移式下拉刷新容器。
 *
 * @param isRefreshing 当前是否处于刷新中状态
 * @param onRefresh 达到阈值松手后的刷新回调
 * @param modifier 外部修饰符
 * @param state Material3 官方下拉刷新状态，默认通过 [rememberPullToRefreshState] 创建
 * @param enabled 是否启用下拉刷新
 * @param threshold 触发刷新的下拉阈值高度（默认 [PullRefreshDefaults.Threshold]）
 * @param maxPullFraction 最大视觉阻尼下拉倍率（默认 [PullRefreshDefaults.MaxPullFraction]）
 * @param header 单页自定义刷新头插槽；为 null 时依次回退至 [LocalPullRefreshUiConfig] 全局配置与 [PullRefreshDefaults.ClassicHeader]
 * @param content 可滚动内容插槽（如 LazyColumn、PagingLazyColumn、CollapsingHeaderLayout 等）
 */
@Composable
fun FollowPullRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: PullToRefreshState = rememberPullToRefreshState(),
    enabled: Boolean = true,
    threshold: Dp = PullRefreshDefaults.Threshold,
    maxPullFraction: Float = PullRefreshDefaults.MaxPullFraction,
    header: (@Composable (state: PullToRefreshState, isRefreshing: Boolean) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val uiConfig = LocalPullRefreshUiConfig.current

    Box(
        modifier = modifier
            .clipToBounds()
            .pullToRefresh(
                isRefreshing = isRefreshing,
                state = state,
                enabled = enabled,
                threshold = threshold,
                onRefresh = onRefresh
            )
    ) {
        // 1. 内容区域：随下拉整体同步下移
        Box(
            modifier = Modifier
                .fillMaxSize()
                .followPullContent(
                    state = state,
                    threshold = threshold,
                    maxPullFraction = maxPullFraction
                ),
            content = content
        )

        // 2. 刷新头区域：紧贴内容顶部，从容器外侧平滑下移露出
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .followPullHeader(
                    state = state,
                    threshold = threshold,
                    maxPullFraction = maxPullFraction
                ),
            contentAlignment = Alignment.Center
        ) {
            (header ?: uiConfig.header).invoke(state, isRefreshing)
        }
    }
}
