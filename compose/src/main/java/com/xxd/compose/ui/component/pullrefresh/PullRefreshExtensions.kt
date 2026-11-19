@file:OptIn(ExperimentalMaterial3Api::class)

package com.xxd.compose.ui.component.pullrefresh

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 中层：整体跟随下拉刷新的语义化修饰符 (Modifier Extensions)
 *             底层直接复用 Material3 官方 PullToRefreshState 与 Modifier.pullToRefresh，
 *             中层仅在绘制阶段 (graphicsLayer) 映射位移动效，滑动期间零重组：
 *             1. followPullContent()：驱动列表/内容随下拉同步下移
 *             2. followPullHeader()：驱动刷新头紧贴内容顶部，从容器外侧平滑下移露出
 */

/**
 * 驱动内容区随 [PullToRefreshState] 整体下移（绘制阶段执行，零重组）。
 *
 * @param state Material3 官方下拉刷新状态
 * @param threshold 触发刷新的下拉阈值（需与 `Modifier.pullToRefresh(threshold = ...)` 保持一致）
 * @param maxPullFraction 最大视觉下拉倍率上限（防止极端过拉时内容偏移过远）
 */
fun Modifier.followPullContent(
    state: PullToRefreshState,
    threshold: Dp = PullRefreshDefaults.Threshold,
    maxPullFraction: Float = PullRefreshDefaults.MaxPullFraction
): Modifier = graphicsLayer {
    val fraction = state.distanceFraction.coerceIn(0f, maxPullFraction)
    translationY = fraction * threshold.toPx()
}

/**
 * 驱动刷新头紧贴内容顶部随下拉平滑露出（绘制阶段执行，零重组）。
 * 初始静止时（`distanceFraction == 0f`）位于容器顶部外侧 `-size.height`，
 * 配合外层 `clipToBounds()` 彻底隐藏；拉动至阈值时正好完全展示。
 *
 * @param state Material3 官方下拉刷新状态
 * @param threshold 触发刷新的下拉阈值
 * @param maxPullFraction 最大视觉下拉倍率上限
 */
fun Modifier.followPullHeader(
    state: PullToRefreshState,
    threshold: Dp = PullRefreshDefaults.Threshold,
    maxPullFraction: Float = PullRefreshDefaults.MaxPullFraction
): Modifier = graphicsLayer {
    val fraction = state.distanceFraction.coerceIn(0f, maxPullFraction)
    val pullOffsetPx = fraction * threshold.toPx()
    translationY = pullOffsetPx - size.height
    // 静止归零时直接置透明，避免亚像素抗锯齿残留 1px 边缘
    alpha = if (pullOffsetPx > 0.5f) 1f else 0f
}
