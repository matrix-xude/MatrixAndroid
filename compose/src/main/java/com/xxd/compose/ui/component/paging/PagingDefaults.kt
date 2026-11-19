package com.xxd.compose.ui.component.paging

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 默认 Material3 占位页与分页 Footer 样式，支持全局与单页两级覆写：
 *             优先级：单页参数覆写 > LocalPagingUiConfig 全局覆写 > PagingDefaults 默认实现
 */

/**
 * 全局分页组件 UI 配置，可通过 `CompositionLocalProvider(LocalPagingUiConfig provides ...)` 统一覆写。
 */
@Immutable
class PagingUiConfig(
    val pageLoading: @Composable () -> Unit = { PagingDefaults.PageLoading() },
    val pageEmpty: @Composable () -> Unit = { PagingDefaults.PageEmpty() },
    val pageError: @Composable (message: String?, onRetry: (() -> Unit)?) -> Unit = { msg, retry ->
        PagingDefaults.PageError(message = msg, onRetry = retry)
    },
    val footerLoading: @Composable () -> Unit = { PagingDefaults.FooterLoading() },
    val footerError: @Composable (message: String?, onRetry: (() -> Unit)?) -> Unit = { msg, retry ->
        PagingDefaults.FooterError(message = msg, onRetry = retry)
    },
    val footerNoMore: @Composable () -> Unit = { PagingDefaults.FooterNoMore() }
)

/**
 * 全局 UI 配置入口：未覆写时默认采用 [PagingDefaults] 的 Material3 样式
 */
val LocalPagingUiConfig = staticCompositionLocalOf { PagingUiConfig() }

/**
 * 基于 Material3 内置组件与 Icon 的默认分页 UI 实现
 */
object PagingDefaults {

    /** 默认首屏加载中占位页 */
    @Composable
    fun PageLoading(
        modifier: Modifier = Modifier,
        text: String = "加载中..."
    ) {
        Column(
            modifier = modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(36.dp), strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    /** 默认空数据占位页 */
    @Composable
    fun PageEmpty(
        modifier: Modifier = Modifier,
        text: String = "暂无数据"
    ) {
        Column(
            modifier = modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    /** 默认首屏错误占位页 */
    @Composable
    fun PageError(
        modifier: Modifier = Modifier,
        message: String? = null,
        retryText: String = "点击重试",
        onRetry: (() -> Unit)? = null
    ) {
        Column(
            modifier = modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message?.takeIf { it.isNotBlank() } ?: "加载失败，请稍后重试",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = retryText)
                }
            }
        }
    }

    /** 默认底部加载中 Footer */
    @Composable
    fun FooterLoading(
        modifier: Modifier = Modifier,
        text: String = "正在加载更多..."
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    /** 默认底部加载失败 Footer（支持整行点击重试） */
    @Composable
    fun FooterError(
        modifier: Modifier = Modifier,
        message: String? = null,
        onRetry: (() -> Unit)? = null
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .let { if (onRetry != null) it.clickable(onClick = onRetry) else it }
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message?.takeIf { it.isNotBlank() } ?: "加载失败，点击重试",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    /** 默认底部没有更多数据 Footer */
    @Composable
    fun FooterNoMore(
        modifier: Modifier = Modifier,
        text: String = "— 已经到底了 —"
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
