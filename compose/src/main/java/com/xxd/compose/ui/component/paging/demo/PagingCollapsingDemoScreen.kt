package com.xxd.compose.ui.component.paging.demo

import androidx.compose.foundation.Image
import com.xxd.compose.ui.component.paging.LoadMoreState
import com.xxd.compose.ui.component.paging.PageState
import com.xxd.compose.ui.component.paging.PagingLazyColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.R
import com.xxd.compose.ui.component.collapsing.CollapsingHeaderLayout
import com.xxd.compose.ui.component.collapsing.collapsingDraggable
import com.xxd.compose.ui.component.collapsing.collapsingFadeIn
import com.xxd.compose.ui.component.collapsing.collapsingFadeOut
import com.xxd.compose.ui.component.collapsing.collapsingParallax
import com.xxd.compose.ui.component.collapsing.rememberCollapsingHeaderState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : Demo 4：CollapsingHeaderLayout + PagingLazyColumn 联动示例
 *             重点验证：
 *             1. 正常列表下：上滑折叠吸顶 + 距底自动分页加载
 *             2. 切换到“空态 Tab”或“异常 Tab”时，占位页依然响应 NestedScroll，可流畅上滑折叠/下拉展开 Header
 */
@Composable
fun PagingCollapsingDemoScreen() {
    val scope = rememberCoroutineScope()
    val collapsingState = rememberCollapsingHeaderState()

    val tabs = listOf("正常分页", "空页面(可折叠)", "错误页(可折叠)")
    var selectedTab by remember { mutableIntStateOf(0) }

    var items by remember { mutableStateOf((1..20).map { "联动列表 Item #$it" }) }
    var loadMoreState by remember { mutableStateOf<LoadMoreState>(LoadMoreState.Idle) }

    fun loadMore() {
        if (loadMoreState == LoadMoreState.Loading) return
        loadMoreState = LoadMoreState.Loading
        scope.launch {
            delay(800)
            val start = items.size + 1
            items = items + (start until start + 15).map { "联动列表 Item #$it" }
            loadMoreState = if (items.size >= 50) LoadMoreState.NoMore else LoadMoreState.Idle
        }
    }

    val currentPageState = when (selectedTab) {
        0 -> PageState.Content
        1 -> PageState.Empty
        else -> PageState.Error("当前 Tab 加载异常（但仍支持上下拖拽折叠 Header）")
    }

    CollapsingHeaderLayout(
        modifier = Modifier.fillMaxSize(),
        state = collapsingState,
        header = {
            // 1. 视差大图 Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clipToBounds()
                    .collapsingDraggable()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .collapsingParallax(collapsingState, ratio = 0.45f, scaleDelta = 0.05f)
                )
                Text(
                    text = "折叠 + 分页联动",
                    color = Color.White,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, bottom = 18.dp)
                        .collapsingFadeOut(collapsingState, startProgress = 0f, endProgress = 0.65f)
                )
            }

            // 2. 顶部常驻导航栏 (.pin)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pin()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "折叠 + 分页联动",
                    color = Color.White,
                    fontSize = 17.sp,
                    modifier = Modifier.collapsingFadeIn(collapsingState, startProgress = 0.75f, endProgress = 1f)
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = {
                        scope.launch {
                            if (collapsingState.isCollapsed) collapsingState.expand() else collapsingState.collapse()
                        }
                    }
                ) {
                    Text(
                        text = if (collapsingState.isCollapsed) "展开" else "折叠",
                        color = Color.White
                    )
                }
            }

            // 3. 底部吸顶 TabBar (.sticky)：切换正常列表 / 空态 / 异常态，测试 NestedScroll 联动
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .sticky()
                    .collapsingDraggable()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                SecondaryTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }
            }
        },
        content = {
            PagingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                pageState = currentPageState,
                loadMoreState = loadMoreState,
                prefetchDistance = 3,
                onRetryPage = { selectedTab = 0 },
                onLoadMore = { loadMore() }
            ) {
                items(items = items, key = { it }) { item ->
                    Text(
                        text = item,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    )
}
