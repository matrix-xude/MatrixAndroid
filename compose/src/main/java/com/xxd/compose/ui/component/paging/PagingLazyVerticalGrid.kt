package com.xxd.compose.ui.component.paging

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 高层：开箱即用的分页网格容器 (Convenience Layout)
 *             复用同一套底层状态机与中层积木，Footer 自动占满整行 (GridItemSpan(maxLineSpan))
 */

@Composable
fun PagingLazyVerticalGrid(
    columns: GridCells,
    modifier: Modifier = Modifier,
    pageState: PageState = PageState.Content,
    loadMoreState: LoadMoreState = LoadMoreState.Idle,
    loadMoreEnabled: Boolean = true,
    gridState: LazyGridState = rememberLazyGridState(),
    prefetchDistance: Int = 4,
    enableLoadMoreIfNotFullPage: Boolean = false,
    showNoMoreWhenNotFullPage: Boolean = false,
    onRetryPage: (() -> Unit)? = null,
    onLoadMore: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    loadingContent: (@Composable () -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
    errorContent: (@Composable (message: String?, onRetry: (() -> Unit)?) -> Unit)? = null,
    footerLoadingContent: (@Composable () -> Unit)? = null,
    footerErrorContent: (@Composable (message: String?, onRetry: (() -> Unit)?) -> Unit)? = null,
    footerNoMoreContent: (@Composable () -> Unit)? = null,
    content: LazyGridScope.() -> Unit
) {
    val uiConfig = LocalPagingUiConfig.current

    when (pageState) {
        PageState.Loading -> {
            PagingPlaceholderContainer(modifier = modifier) {
                (loadingContent ?: uiConfig.pageLoading).invoke()
            }
        }

        PageState.Empty -> {
            PagingPlaceholderContainer(modifier = modifier) {
                (emptyContent ?: uiConfig.pageEmpty).invoke()
            }
        }

        is PageState.Error -> {
            PagingPlaceholderContainer(modifier = modifier) {
                (errorContent ?: uiConfig.pageError).invoke(pageState.message, onRetryPage)
            }
        }

        PageState.Content -> {
            if (onLoadMore != null) {
                LoadMoreEffect(
                    gridState = gridState,
                    loadMoreState = loadMoreState,
                    enabled = loadMoreEnabled,
                    prefetchDistance = prefetchDistance,
                    enableLoadMoreIfNotFullPage = enableLoadMoreIfNotFullPage,
                    onLoadMore = onLoadMore
                )
            }

            val isFullPage by remember(gridState) {
                derivedStateOf { gridState.canScrollForward || gridState.canScrollBackward }
            }

            LazyVerticalGrid(
                columns = columns,
                modifier = modifier,
                state = gridState,
                contentPadding = contentPadding,
                verticalArrangement = verticalArrangement,
                horizontalArrangement = horizontalArrangement
            ) {
                content()
                loadMoreFooter(
                    state = loadMoreState,
                    onRetry = if (loadMoreEnabled) onLoadMore else null,
                    showNoMore = showNoMoreWhenNotFullPage || isFullPage,
                    loadingContent = footerLoadingContent,
                    errorContent = footerErrorContent,
                    noMoreContent = footerNoMoreContent
                )
            }
        }
    }
}
