package com.xxd.compose.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * =========================================================================================
 * Compose Navigation 综合用法与原理解析 UI 演示入口
 * =========================================================================================
 *
 * 聚合以下 5 方面主题：
 * 1. 基本用法：NavController、NavHost、NavGraph 三大组件协同
 * 2. 类型安全：@Serializable 参数解析与 ViewModel SavedStateHandle.toRoute<T>()
 * 3. 路由归一化：String / Class<*> / @Serializable T 如何转化为唯一的 integer NavDestination.id
 * 4. 外部关联：DeepLink 正则匹配与跨模块路由解耦关联
 * 5. 高级特性：多 BackStack 状态恢复、Nested Graph 嵌套图、Dialog 节点与转场动画
 */
@Composable
fun NavigationDemoScreen() {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val tabTitles = listOf(
        "1. 基本组件与用法",
        "2. 类型安全 (@Serializable)",
        "3. ID 归一化原理",
        "4. DeepLink 与跨模块",
        "5. 多栈/嵌套图/Dialog"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部可滚动 Tab 栏
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth(),
                edgePadding = 12.dp
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Tab 页面切换展示
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTabIndex) {
                    0 -> NavigationBasicDemoScreen()
                    1 -> NavigationTypeSafeDemoScreen()
                    2 -> NavigationNormalizationDemoScreen()
                    3 -> NavigationDeepLinkDemoScreen()
                    4 -> NavigationAdvancedDemoScreen()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NavigationDemoScreenPreview() {
    NavigationDemoScreen()
}
