package com.xxd.compose.ui.component.collapsing.demo

import androidx.compose.foundation.Image
import com.xxd.compose.ui.component.collapsing.CollapsingHeaderLayout
import com.xxd.compose.ui.component.collapsing.collapsingDraggable
import com.xxd.compose.ui.component.collapsing.collapsingFadeIn
import com.xxd.compose.ui.component.collapsing.collapsingFadeOut
import com.xxd.compose.ui.component.collapsing.collapsingParallax
import com.xxd.compose.ui.component.collapsing.rememberCollapsingHeaderState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 方式一：使用高层容器 CollapsingHeaderLayout 封装的折叠示例
 *             演示 header 插槽中 默认折叠区 + .pin() 顶部常驻栏 + .sticky() 底部吸顶 TabBar 的开箱即用装配
 */

@Composable
fun CollapsingLayoutDemoScreen() {
    // 使用标准工厂方法创建 State，支持配置变更恢复；
    // 最大折叠距离由 CollapsingHeaderLayout 自动测量并同步
    val collapsingState = rememberCollapsingHeaderState()
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("景点", "攻略", "点评")

    CollapsingHeaderLayout(
        modifier = Modifier.fillMaxSize(),
        state = collapsingState,
        header = {
            // 1. 默认可折叠区：沉浸式大图头部
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clipToBounds()
                    .collapsingDraggable() // 👈 按需决定是否支持手势协同（独立中层 Modifier）
            ) {
                // 背景大图：使用中层 collapsingParallax 修饰符实现反向视差与微缩放（纯绘制阶段，零重组）
                Image(
                    painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .collapsingParallax(
                            state = collapsingState,
                            ratio = 0.45f,
                            scaleDelta = 0.05f
                        )
                )

                // 大标题：折叠到 0.65 时快速淡出
                Text(
                    text = "Exploring Parks",
                    color = Color.White,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, bottom = 24.dp)
                        .collapsingFadeOut(
                            state = collapsingState,
                            startProgress = 0f,
                            endProgress = 0.65f
                        )
                )
            }

            // 2. 顶部常驻导航栏 (.pin)：固定在顶部 y = 0，折叠快结束时渐现
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .pin() // 👈 顶部常驻吸顶，容器自动扫描其高度计入常驻下限
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Exploring Parks",
                    color = Color.White,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        // 折叠度 > 0.8 时才开始浮现出来
                        .collapsingFadeIn(
                            state = collapsingState,
                            startProgress = 0.8f,
                            endProgress = 1f
                        )
                )
                Spacer(modifier = Modifier.weight(1f))
                // 演示 State 提供的编程式展开/折叠能力（isCollapsed 内部已用 derivedStateOf，滑动期间零重组）
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            if (collapsingState.isCollapsed) {
                                collapsingState.expand()
                            } else {
                                collapsingState.collapse()
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (collapsingState.isCollapsed) "展开" else "折叠",
                        color = Color.White
                    )
                }
            }

            // 3. 底部跟随吸顶 TabBar (.sticky)：自动排在大图下方，随滑动上移到导航栏下方后吸顶
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .sticky() // 👈 底部跟随吸顶，无需手算高度与坐标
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
            // 列表内部无需打任何 offset 修饰符，高度已由 Layout 自动锁定为 (容器高度 - pin高度 - sticky高度)
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(60) { index ->
                    Text(
                        text = "[${tabs[selectedTab]}] Layout Mode Item #$index",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                    HorizontalDivider(color = Color.LightGray)
                }
            }
        }
    )
}
