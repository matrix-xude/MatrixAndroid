package com.xxd.compose.ui.component.collapsing.demo

import androidx.compose.foundation.Image
import com.xxd.compose.ui.component.collapsing.collapsingDraggable
import com.xxd.compose.ui.component.collapsing.collapsingFadeIn
import com.xxd.compose.ui.component.collapsing.collapsingFadeOut
import com.xxd.compose.ui.component.collapsing.collapsingOffset
import com.xxd.compose.ui.component.collapsing.collapsingParallax
import com.xxd.compose.ui.component.collapsing.collapsingSticky
import com.xxd.compose.ui.component.collapsing.rememberCollapsingHeaderState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.R
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : 方式二：脱离 CollapsingHeaderLayout 高层容器，
 *             直接通过底层 CollapsingHeaderState + 中层语义化 Modifier 自由拼装复杂交互：
 *             - 全程使用 Dp 参数，无需接触 LocalDensity / toPx() / 内部边界方法
 *             - 顶部渐现导航栏（常驻）
 *             - 沉浸式视差 Banner（collapsingParallax + collapsingDraggable）
 *             - 位于 Banner 下方、上滑到导航栏下方后条件吸顶的 TabBar（collapsingSticky）
 *             - 跟随联动的内容列表（collapsingOffset）
 */
@Composable
fun CollapsingModifierDemoScreen() {
    val coroutineScope = rememberCoroutineScope()

    val toolbarHeight = 48.dp
    val bannerHeight = 220.dp
    val tabBarHeight = 48.dp
    // 最大可折叠距离：Banner 从完整高度折叠至 Toolbar 高度，TabBar 紧贴 Toolbar 下方吸顶
    val maxScrollOffset = bannerHeight - toolbarHeight

    // 自由组合模式直接传入 Dp 即可，内部自动完成密度换算与边界同步
    val state = rememberCollapsingHeaderState(maxOffset = maxScrollOffset)

    // 官方推荐的副作用监听方式：通过 snapshotFlow + distinctUntilChanged 监听进度百分比，避免高频重组
    var progressPercent by remember { mutableIntStateOf(0) }
    LaunchedEffect(state) {
        snapshotFlow { (state.progress * 100).roundToInt() }
            .distinctUntilChanged()
            .collect { progressPercent = it }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("概览", "评价", "周边")

    // 不使用 CollapsingHeaderLayout，直接用标准 Box + state.nestedScrollConnection 自由组装
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .nestedScroll(state.nestedScrollConnection)
    ) {
        // 1. 内容列表：通过 padding(top = 吸顶总高度) 锁定折叠态下的精确视口高度，
        //    再通过 collapsingOffset(state, initialOffset = maxScrollOffset) 在展开态下移至 Banner + TabBar 下方，
        //    这样折叠到顶时 translationY 恰好归 0，底部严丝合缝无留白
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = toolbarHeight + tabBarHeight)
                .collapsingOffset(state, initialOffset = maxScrollOffset)
        ) {
            items(50) { index ->
                Text(
                    text = "[${tabs[selectedTab]}] Modifier Mode Item #$index",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = Color.LightGray)
            }
        }

        // 2. 沉浸式 Banner：外层 collapsingOffset 随折叠上移，内部图片通过 collapsingParallax 做反向视差
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .collapsingOffset(state)
                .clipToBounds()
                .collapsingDraggable() // 独立中层手势修饰符，Banner 区域可直接拖拽/Fling
        ) {
            Image(
                painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .collapsingParallax(
                        state = state,
                        ratio = 0.5f,
                        scaleDelta = 0.08f
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 16.dp)
                    .collapsingFadeOut(state, startProgress = 0f, endProgress = 0.6f)
            ) {
                Text(
                    text = "Modifier 自由组合",
                    color = Color.White,
                    fontSize = 24.sp
                )
                Text(
                    text = "支持 Banner 下方 TabBar 条件吸顶",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
        }

        // 3. 条件吸顶 TabBar：初始摆在 Banner 底部 (y = bannerHeight)，
        //    随折叠上移到 Toolbar 下方 (y = toolbarHeight) 后停住吸顶
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = bannerHeight)
                .height(tabBarHeight)
                .collapsingSticky(
                    state = state,
                    initialTop = bannerHeight,
                    stickyTop = toolbarHeight
                )
                .collapsingDraggable() // 同时验证多元素挂载 collapsingDraggable 互不冲突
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

        // 4. 顶部常驻导航栏：背景色与标题随折叠进度渐现
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(toolbarHeight)
        ) {
            // 渐现背景层（纯绘制阶段更新 alpha）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = state.progress }
                    .background(MaterialTheme.colorScheme.primary)
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "自由组合 ($progressPercent%)",
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.collapsingFadeIn(state, startProgress = 0.5f, endProgress = 1f)
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            if (state.isCollapsed) state.expand() else state.collapse()
                        }
                    }
                ) {
                    Text(
                        text = if (state.isCollapsed) "展开" else "折叠",
                        color = Color.White
                    )
                }
            }
        }
    }
}
