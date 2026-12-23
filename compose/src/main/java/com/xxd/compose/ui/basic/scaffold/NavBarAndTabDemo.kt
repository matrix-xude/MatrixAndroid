package com.xxd.compose.ui.basic.scaffold

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : NavigationBar 底部导航、ModalNavigationDrawer 侧滑抽屉与 PrimaryTabRow / SecondaryScrollableTabRow 演示
 */

private data class BottomNavTab(
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavBarAndTabDemoScreen() {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val bottomTabs = remember {
        listOf(
            BottomNavTab("首页", Icons.Default.Home),
            BottomNavTab("发现", Icons.Default.Explore, badgeCount = 3),
            BottomNavTab("我的", Icons.Default.Person),
        )
    }
    var selectedBottomIndex by remember { mutableIntStateOf(0) }

    val primaryTabs = remember { listOf("推荐", "关注", "热门") }
    var selectedPrimaryTab by remember { mutableIntStateOf(0) }

    val scrollableTabs = remember { listOf("Android", "Kotlin", "Compose", "Coroutines", "Hilt", "Material3", "Gradle") }
    var selectedScrollableTab by remember { mutableIntStateOf(0) }

    var drawerSelectedIndex by remember { mutableIntStateOf(0) }
    val drawerItems = remember {
        listOf(
            "首页概览" to Icons.Default.Home,
            "探索发现" to Icons.Default.Explore,
            "系统设置" to Icons.Default.Settings,
        )
    }

    // ModalNavigationDrawer 作为外层容器，支持从屏幕左边缘右滑或代码触发打开抽屉
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(windowInsets = WindowInsets(0, 0, 0, 0)) {
                Text(
                    text = "ModalNavigationDrawer",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                )
                HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))
                drawerItems.forEachIndexed { index, (title, icon) ->
                    NavigationDrawerItem(
                        label = { Text(title) },
                        icon = { Icon(icon, contentDescription = null) },
                        selected = index == drawerSelectedIndex,
                        onClick = {
                            drawerSelectedIndex = index
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                }
            }
        },
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                // Material3 标准底部导航栏，支持与 BadgedBox 组合显示未读角标
                NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                    bottomTabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedBottomIndex == index,
                            onClick = { selectedBottomIndex = index },
                            label = { Text(tab.label) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (tab.badgeCount > 0) {
                                            Badge { Text("${tab.badgeCount}") }
                                        }
                                    },
                                ) {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                        )
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1. PrimaryTabRow（固定等宽一级 Tab）
                PrimaryTabRow(selectedTabIndex = selectedPrimaryTab) {
                    primaryTabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedPrimaryTab == index,
                            onClick = { selectedPrimaryTab = index },
                            text = { Text(title) },
                        )
                    }
                }

                // 2. SecondaryScrollableTabRow（可横向滚动的二级分类 Tab）
                SecondaryScrollableTabRow(
                    selectedTabIndex = selectedScrollableTab,
                    edgePadding = 12.dp,
                ) {
                    scrollableTabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedScrollableTab == index,
                            onClick = { selectedScrollableTab = index },
                            text = { Text(title) },
                        )
                    }
                }

                // 3. 当前组合状态展示 & 抽屉触发按钮
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "底部栏：${bottomTabs[selectedBottomIndex].label}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "PrimaryTab：${primaryTabs[selectedPrimaryTab]}  |  ScrollableTab：${scrollableTabs[selectedScrollableTab]}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "侧滑抽屉选中：${drawerItems[drawerSelectedIndex].first}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = null)
                            Text(" 打开侧滑抽屉（或左边缘右滑）")
                        }
                    }
                }
            }
        }
    }
}
