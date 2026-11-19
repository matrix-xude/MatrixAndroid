package com.xxd.compose.structure

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : 分级导航通用入口列表页 & Nav 页面切换容器
 */

/**
 * 入口列表菜单项（用于一级 Graph 入口或二级 Nav 入口）
 */
data class NavMenuItem(
    val title: String,
    val route: NavRoute,
)

/**
 * Nav 容器内的单个可切换页面描述
 */
data class NavTabPage(
    val title: String,
    val content: @Composable () -> Unit,
)

/**
 * 通用的入口列表页（LazyColumn 点击进入下一级页面），内部自行消耗状态栏高度
 */
@Composable
fun NavEntryListScreen(
    title: String,
    items: List<NavMenuItem>,
    onItemClick: (NavMenuItem) -> Unit = { AppNavigator.navigateTo(it.route) },
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )
        HorizontalDivider()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(items) { item ->
                Text(
                    modifier = Modifier
                        .padding(top = 10.dp, start = 10.dp)
                        .clip(RoundedCornerShape(CornerSize(50)))
                        .clickable { onItemClick(item) }
                        .background(Color.Cyan)
                        .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    color = Color.Black,
                    text = item.title,
                )
            }
        }
    }
}

/**
 * 通用的 Nav 页面容器：
 * 1. 顶部居中标题
 * 2. 标题下方横滑 LazyRow，点击切换注入的页面
 * 3. 下方展示当前选中的具体 Content
 * 4. 内部自行消耗状态栏高度（未封装在 MainActivity 中，方便外部直达全屏/沉浸式页面）
 */
@Composable
fun NavTabContainerScreen(
    title: String,
    pages: List<NavTabPage>,
    initialIndex: Int = 0,
) {
    var selectedIndex by rememberSaveable {
        mutableIntStateOf(initialIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // 1. 顶部居中标题
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        // 2. 横滑 LazyRow 切换页面
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(pages) { index, page ->
                val isSelected = index == selectedIndex
                val bgColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
                val textColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = page.title,
                    color = textColor,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .clip(RoundedCornerShape(CornerSize(50)))
                        .background(bgColor)
                        .clickable { selectedIndex = index }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        HorizontalDivider()

        // 3. 具体 Content 区域
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            key(selectedIndex) {
                pages.getOrNull(selectedIndex)?.content?.invoke()
            }
        }
    }
}
