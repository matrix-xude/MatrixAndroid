package com.xxd.compose.ui.component.paging

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 中层：独立分页积木扩展 (Effect & Scope Extensions)
 *             解耦高层容器，可在任意原生 LazyColumn / LazyVerticalGrid 中按需组合：
 *             1. LoadMoreEffect：距底部 N 条自动触发预加载 + 防抖去重
 *             2. LazyListScope.loadMoreFooter / LazyGridScope.loadMoreFooter：自动追加状态 Footer（Grid 自动跨整行）
 *             3. PagingPlaceholderContainer：可响应 NestedScroll 的空态/错误态/加载态占位容器
 */

private const val KEY_LOAD_MORE_FOOTER = "__paging_load_more_footer__"
private const val CONTENT_TYPE_LOAD_MORE_FOOTER = "__paging_load_more_footer_type__"
private const val KEY_PAGE_PLACEHOLDER = "__paging_page_placeholder__"

@Immutable
private data class LoadMoreSnapshot(
    val lastVisibleIndex: Int,
    val totalItemsCount: Int,
    val isFullPage: Boolean,
    val hasFooter: Boolean
)

@Immutable
private data class LoadMoreEvaluation(
    val snapshot: LoadMoreSnapshot,
    val state: LoadMoreState,
    val enabled: Boolean,
    val allowNotFullPage: Boolean
)

/**
 * 为原生 [LazyListState] 挂载“距底 N 条自动触发加载更多 + 去重”能力。
 *
 * @param listState 列表滚动状态
 * @param loadMoreState 当前分页加载状态（仅在 [LoadMoreState.Idle] 时允许触发）
 * @param enabled 是否允许触发加载更多（默认 true）。例如下拉刷新期间可置为 false 禁止触发；
 *                从 false 恢复为 true 时，会立即基于当前状态与滚动位置重新评估是否需要触发
 * @param prefetchDistance 预加载阈值：距离最后一个可见条目还剩 N 条时触发（默认 3，最小为 0）
 * @param enableLoadMoreIfNotFullPage 数据不足一屏时是否允许自动触发加载更多（默认 false，对应 BRVAH 的 isEnableLoadMoreIfNotFullPage）
 * @param onLoadMore 触发加载更多回调（已做去重处理，同一数据快照下不会重复回调）
 */
@Composable
fun LoadMoreEffect(
    listState: LazyListState,
    loadMoreState: LoadMoreState,
    enabled: Boolean = true,
    prefetchDistance: Int = 3,
    enableLoadMoreIfNotFullPage: Boolean = false,
    onLoadMore: () -> Unit
) {
    LoadMoreEffectCore(
        stateKey = listState,
        loadMoreState = loadMoreState,
        enabled = enabled,
        prefetchDistance = prefetchDistance,
        enableLoadMoreIfNotFullPage = enableLoadMoreIfNotFullPage,
        onLoadMore = onLoadMore,
        snapshotProvider = {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            LoadMoreSnapshot(
                lastVisibleIndex = visibleItems.lastOrNull()?.index ?: -1,
                totalItemsCount = layoutInfo.totalItemsCount,
                isFullPage = listState.canScrollForward || listState.canScrollBackward,
                hasFooter = visibleItems.any { it.key == KEY_LOAD_MORE_FOOTER }
            )
        }
    )
}

/**
 * 为原生 [LazyGridState] 挂载“距底 N 条自动触发加载更多 + 去重”能力。
 */
@Composable
fun LoadMoreEffect(
    gridState: LazyGridState,
    loadMoreState: LoadMoreState,
    enabled: Boolean = true,
    prefetchDistance: Int = 3,
    enableLoadMoreIfNotFullPage: Boolean = false,
    onLoadMore: () -> Unit
) {
    LoadMoreEffectCore(
        stateKey = gridState,
        loadMoreState = loadMoreState,
        enabled = enabled,
        prefetchDistance = prefetchDistance,
        enableLoadMoreIfNotFullPage = enableLoadMoreIfNotFullPage,
        onLoadMore = onLoadMore,
        snapshotProvider = {
            val layoutInfo = gridState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            LoadMoreSnapshot(
                lastVisibleIndex = visibleItems.lastOrNull()?.index ?: -1,
                totalItemsCount = layoutInfo.totalItemsCount,
                isFullPage = gridState.canScrollForward || gridState.canScrollBackward,
                hasFooter = visibleItems.any { it.key == KEY_LOAD_MORE_FOOTER }
            )
        }
    )
}

@Composable
private fun LoadMoreEffectCore(
    stateKey: Any,
    loadMoreState: LoadMoreState,
    enabled: Boolean,
    prefetchDistance: Int,
    enableLoadMoreIfNotFullPage: Boolean,
    onLoadMore: () -> Unit,
    snapshotProvider: () -> LoadMoreSnapshot
) {
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    val currentLoadMoreState by rememberUpdatedState(loadMoreState)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentEnableNotFullPage by rememberUpdatedState(enableLoadMoreIfNotFullPage)
    val safePrefetch = prefetchDistance.coerceAtLeast(0)

    // 记录上一次已触发回调时的 totalItemsCount，防止同一页数据未变前重复触发
    val triggerGuard = remember(stateKey) { LoadMoreTriggerGuard() }

    LaunchedEffect(stateKey, safePrefetch) {
        snapshotFlow {
            LoadMoreEvaluation(
                snapshot = snapshotProvider(),
                state = currentLoadMoreState,
                enabled = currentEnabled,
                allowNotFullPage = currentEnableNotFullPage
            )
        }
            .distinctUntilChanged()
            .collect { eval ->
                // 禁用期间（如下拉刷新中、多选编辑态）直接拦截并重置守卫，
                // 确保恢复 enabled = true 后（即便刷新后条数与刷新前相同）能立即按当前状态重新评估
                if (!eval.enabled) {
                    triggerGuard.reset()
                    return@collect
                }

                // 仅在 Idle 态评估；非 Idle（Loading / Error / NoMore）期间不重置守卫，
                // 防止接口返回 0 条数据且误切回 Idle 时因守卫被清空而陷入死循环
                if (eval.state != LoadMoreState.Idle) return@collect

                // 修复点：若 state 已切回 Idle 但 Footer 仍停留在当前可见列表（尚未完成移除测量），
                // 跳过该过渡帧，防止 totalItemsCount 临时多 1 导致误判解锁或误触发
                if (eval.snapshot.hasFooter) return@collect

                // 仅当 Idle 且真实数据总量发生变化（加载出新页或下拉刷新重置）时解除旧快照锁定
                if (eval.snapshot.totalItemsCount != triggerGuard.lastTriggeredTotalCount) {
                    triggerGuard.reset()
                }

                if (eval.snapshot.totalItemsCount <= 0 || eval.snapshot.lastVisibleIndex < 0) return@collect
                if (!eval.allowNotFullPage && !eval.snapshot.isFullPage) return@collect

                val thresholdIndex = (eval.snapshot.totalItemsCount - 1 - safePrefetch).coerceAtLeast(0)
                if (eval.snapshot.lastVisibleIndex >= thresholdIndex &&
                    triggerGuard.tryLock(eval.snapshot.totalItemsCount)
                ) {
                    currentOnLoadMore()
                }
            }
    }
}

private class LoadMoreTriggerGuard {
    var lastTriggeredTotalCount: Int = -1
        private set

    fun tryLock(totalCount: Int): Boolean {
        if (lastTriggeredTotalCount == totalCount) return false
        lastTriggeredTotalCount = totalCount
        return true
    }

    fun reset() {
        lastTriggeredTotalCount = -1
    }
}

/**
 * 在原生 [LazyColumn] 末尾追加分页 Footer（仅在非 Idle 状态渲染，不占用 Idle 时的条目计数）。
 * 覆写优先级：参数传入 > [LocalPagingUiConfig] 全局配置 > [PagingDefaults] 默认 Material3 样式。
 */
fun LazyListScope.loadMoreFooter(
    state: LoadMoreState,
    onRetry: (() -> Unit)? = null,
    showNoMore: Boolean = true,
    loadingContent: (@Composable () -> Unit)? = null,
    errorContent: (@Composable (message: String?, onRetry: (() -> Unit)?) -> Unit)? = null,
    noMoreContent: (@Composable () -> Unit)? = null
) {
    if (state == LoadMoreState.Idle) return
    if (state == LoadMoreState.NoMore && !showNoMore) return

    item(key = KEY_LOAD_MORE_FOOTER, contentType = CONTENT_TYPE_LOAD_MORE_FOOTER) {
        LoadMoreFooterContent(
            state = state,
            onRetry = onRetry,
            loadingContent = loadingContent,
            errorContent = errorContent,
            noMoreContent = noMoreContent
        )
    }
}

/**
 * 在原生 [LazyVerticalGrid] 末尾追加分页 Footer，自动占满整行（`GridItemSpan(maxLineSpan)`）。
 */
fun LazyGridScope.loadMoreFooter(
    state: LoadMoreState,
    onRetry: (() -> Unit)? = null,
    showNoMore: Boolean = true,
    loadingContent: (@Composable () -> Unit)? = null,
    errorContent: (@Composable (message: String?, onRetry: (() -> Unit)?) -> Unit)? = null,
    noMoreContent: (@Composable () -> Unit)? = null
) {
    if (state == LoadMoreState.Idle) return
    if (state == LoadMoreState.NoMore && !showNoMore) return

    item(
        key = KEY_LOAD_MORE_FOOTER,
        span = { GridItemSpan(maxLineSpan) },
        contentType = CONTENT_TYPE_LOAD_MORE_FOOTER
    ) {
        LoadMoreFooterContent(
            state = state,
            onRetry = onRetry,
            loadingContent = loadingContent,
            errorContent = errorContent,
            noMoreContent = noMoreContent
        )
    }
}

@Composable
private fun LoadMoreFooterContent(
    state: LoadMoreState,
    onRetry: (() -> Unit)?,
    loadingContent: (@Composable () -> Unit)?,
    errorContent: (@Composable (message: String?, onRetry: (() -> Unit)?) -> Unit)?,
    noMoreContent: (@Composable () -> Unit)?
) {
    val uiConfig = LocalPagingUiConfig.current
    when (state) {
        LoadMoreState.Idle -> Unit
        LoadMoreState.Loading -> {
            (loadingContent ?: uiConfig.footerLoading).invoke()
        }

        is LoadMoreState.Error -> {
            (errorContent ?: uiConfig.footerError).invoke(state.message, onRetry)
        }

        LoadMoreState.NoMore -> {
            (noMoreContent ?: uiConfig.footerNoMore).invoke()
        }
    }
}

/**
 * 支持响应 NestedScroll 的整页占位容器。
 * 内部通过单条目 [LazyColumn] + `fillParentMaxSize()` 承载空态/错误态/加载态，
 * 确保外层套有 PullToRefresh 或 CollapsingHeaderLayout 时，在占位页上滑动依然能正常派发嵌套滚动。
 */
@Composable
fun PagingPlaceholderContainer(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable () -> Unit
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = KEY_PAGE_PLACEHOLDER) {
            Box(
                modifier = Modifier.fillParentMaxSize(),
                contentAlignment = contentAlignment
            ) {
                content()
            }
        }
    }
}
