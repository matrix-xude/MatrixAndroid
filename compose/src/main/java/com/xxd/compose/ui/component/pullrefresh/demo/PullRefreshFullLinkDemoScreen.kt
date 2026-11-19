@file:OptIn(ExperimentalMaterial3Api::class)

package com.xxd.compose.ui.component.pullrefresh.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import com.xxd.compose.ui.component.paging.LoadMoreState
import com.xxd.compose.ui.component.paging.PageState
import com.xxd.compose.ui.component.paging.PagingLazyColumn
import com.xxd.compose.ui.component.pullrefresh.FollowPullRefreshBox
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : Demo 4：三合一终极联动示例
 *             FollowPullRefreshBox + CollapsingHeaderLayout + PagingLazyColumn
 *             完整验证嵌套滚动链条：
 *             - 上滑：先折叠 Header → 再滚动列表 → 距底 N 条自动分页加载
 *             - 下拉：先列表回顶 → 再展开 Header → 完全展开后触发整体跟随下拉刷新
 *             - 空态下同样完整支持折叠展开与下拉刷新
 */
@Composable
fun PullRefreshFullLinkDemoScreen() {
    val scope = rememberCoroutineScope()
    val collapsingState = rememberCollapsingHeaderState()

    val tabs = listOf("正常分页", "空页面(支持刷新)")
    var selectedTab by remember { mutableIntStateOf(0) }

    var isRefreshing by remember { mutableStateOf(false) }
    var refreshRound by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf((1..20).map { "三合一联动 · 第 0 轮 · #$it" }) }
    var loadMoreState by remember { mutableStateOf<LoadMoreState>(LoadMoreState.Idle) }

    fun refresh() {
        if (isRefreshing) return
        isRefreshing = true
        scope.launch {
            delay(3000)
            refreshRound++
            items = (1..20).map { "三合一联动 · 第 $refreshRound 轮 · #$it" }
            loadMoreState = LoadMoreState.Idle
            selectedTab = 0
            isRefreshing = false
        }
    }

    fun loadMore() {
        if (loadMoreState == LoadMoreState.Loading) return
        loadMoreState = LoadMoreState.Loading
        scope.launch {
            delay(2000)
            val start = items.size + 1
            items = items + (start until start + 15).map { "三合一联动 · 第 $refreshRound 轮 · #$it" }
            loadMoreState = if (items.size >= 50) LoadMoreState.NoMore else LoadMoreState.Idle
        }
    }

    FollowPullRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { refresh() },
        modifier = Modifier.fillMaxSize()
    ) {
        CollapsingHeaderLayout(
            modifier = Modifier.fillMaxSize(),
            state = collapsingState,
            header = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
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
                        text = "下拉刷新 + 折叠 + 分页",
                        color = Color.White,
                        fontSize = 22.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 16.dp)
                            .collapsingFadeOut(collapsingState, startProgress = 0f, endProgress = 0.65f)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .pin()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "三合一联动 (第 $refreshRound 次刷新)",
                        color = Color.White,
                        fontSize = 16.sp,
                        modifier = Modifier.collapsingFadeIn(collapsingState, startProgress = 0.75f, endProgress = 1f)
                    )
                }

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
                                text = { Text(title) }
                            )
                        }
                    }
                }
            },
            content = {
                PagingLazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    pageState = if (selectedTab == 0) PageState.Content else PageState.Empty,
                    loadMoreState = loadMoreState,
                    // 下拉刷新期间自动禁止触发上拉加载更多，刷新结束后自动恢复并重新评估当前位置
                    loadMoreEnabled = !isRefreshing,
                    prefetchDistance = 3,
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
}
