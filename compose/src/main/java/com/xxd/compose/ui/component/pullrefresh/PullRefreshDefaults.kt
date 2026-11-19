@file:OptIn(ExperimentalMaterial3Api::class)

package com.xxd.compose.ui.component.pullrefresh

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 默认经典下拉刷新头与全局覆写配置：
 *             优先级：单页 header 参数覆写 > LocalPullRefreshUiConfig 全局覆写 > PullRefreshDefaults.ClassicHeader
 */

/**
 * 全局下拉刷新头配置，可通过 `CompositionLocalProvider(LocalPullRefreshUiConfig provides ...)` 统一覆写。
 */
@Immutable
class PullRefreshUiConfig(
    val header: @Composable (state: PullToRefreshState, isRefreshing: Boolean) -> Unit = { state, isRefreshing ->
        PullRefreshDefaults.ClassicHeader(state = state, isRefreshing = isRefreshing)
    }
)

/**
 * 全局刷新头 UI 配置入口：未覆写时默认采用 [PullRefreshDefaults.ClassicHeader]
 */
val LocalPullRefreshUiConfig = staticCompositionLocalOf { PullRefreshUiConfig() }

/**
 * 下拉刷新默认参数与 Material3 经典刷新头实现
 */
object PullRefreshDefaults {

    /** 默认触发刷新的下拉阈值高度 */
    val Threshold: Dp = 72.dp

    /** 默认最大视觉阻尼下拉倍率（相对于 [Threshold]） */
    const val MaxPullFraction: Float = 1.6f

    /**
     * 经典三态刷新头（下拉刷新 → 释放立即刷新 → 正在刷新...）。
     * 内部通过 derivedStateOf 收敛阈值翻转，拉动过程中不会每帧触发文本重组。
     */
    @Composable
    fun ClassicHeader(
        state: PullToRefreshState,
        isRefreshing: Boolean,
        modifier: Modifier = Modifier,
        pullText: String = "下拉刷新",
        releaseText: String = "释放立即刷新",
        refreshingText: String = "正在刷新..."
    ) {
        // 将高频变化的 distanceFraction 收敛为低频布尔值，仅在越过 1f 阈值瞬间触发重组
        val isReadyToRefresh by remember(state) {
            derivedStateOf { state.distanceFraction >= 1f }
        }
        val arrowRotation by animateFloatAsState(
            targetValue = if (isReadyToRefresh) 180f else 0f,
            label = "PullRefreshArrowRotation"
        )

        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(Threshold),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer { rotationZ = arrowRotation }
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isRefreshing -> refreshingText
                    isReadyToRefresh -> releaseText
                    else -> pullText
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
