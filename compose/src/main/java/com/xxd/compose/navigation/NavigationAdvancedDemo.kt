package com.xxd.compose.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.dialog
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

/**
 * =========================================================================================
 * 5. Navigation 高级特性 (多返回栈、嵌套导航图、Dialog 节点与转场动画)
 * =========================================================================================
 *
 * 重点高级特性解析：
 *
 * 1. 多返回栈 (Multiple Back Stacks)：
 *    - 底部导航栏 Tab 切换时，必须设置：
 *      • popUpTo(navController.graph.findStartDestination().id) { saveState = true }
 *      • launchSingleTop = true
 *      • restoreState = true
 *    - 效果：完美保持每个 Tab 内部的页面深层返回栈状态与滚动记录！
 *
 * 2. 嵌套导航图 (Nested Graph)：
 *    - 借助 `navigation<ParentRoute>(startDestination = ChildRoute)`
 *    - 优点：将大型应用的登录流、支付流、设置流等拆分为相互独立的子图逻辑。
 *
 * 3. 对话框节点 (Dialog Destination)：
 *    - `dialog<DialogRoute> { ... }`
 *    - 弹窗页面独立作为返回栈节点，按返回键或非焦点区域点击时自动出栈。
 *
 * 4. 转场动画 (Transition Animation)：
 *    - `composable<Route>(enterTransition = ..., exitTransition = ...)`
 */

// -----------------------------------------------------------------------------------------
// 1. 路由定义
// -----------------------------------------------------------------------------------------

// 底部 Tab 路由
@Serializable object AdvTabHomeRoute
@Serializable object AdvTabSettingsRoute
@Serializable object AdvTabProfileRoute

// 嵌套图与 Dialog 路由
@Serializable object AdvNestedFlowParentRoute
@Serializable object AdvNestedStep1Route
@Serializable object AdvNestedStep2Route
@Serializable object AdvDialogNoticeRoute

// Tab 项结构定义
private data class AdvTabItem<T : Any>(
    val title: String,
    val icon: ImageVector,
    val route: T
)

@Composable
fun NavigationAdvancedDemoScreen() {
    val navController = rememberNavController()

    val tabs = listOf(
        AdvTabItem("首页", Icons.Default.Home, AdvTabHomeRoute),
        AdvTabItem("设置", Icons.Default.Settings, AdvTabSettingsRoute),
        AdvTabItem("我的", Icons.Default.Person, AdvTabProfileRoute)
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            NavigationBar {
                tabs.forEach { tab ->
                    // 判断当前节点是否属于该 Tab
                    val isSelected = currentDestination?.route?.contains(tab.route::class.simpleName ?: "") == true

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            // 多返回栈保存与恢复核心代码！
                            navController.navigate(tab.route) {
                                // 弹出到起始节点，避免产生大量重复返回栈
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // 避免在栈顶重复创建相同节点
                                launchSingleTop = true
                                // 恢复先前保存的返回栈状态
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AdvTabHomeRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab 1: 首页
            composable<AdvTabHomeRoute>(
                enterTransition = { slideInHorizontally { -it } + fadeIn() },
                exitTransition = { slideOutHorizontally { it } + fadeOut() }
            ) {
                AdvTabHomeScreen(navController = navController)
            }

            // Tab 2: 设置页
            composable<AdvTabSettingsRoute> {
                AdvTabSettingsScreen(navController = navController)
            }

            // Tab 3: 个人中心
            composable<AdvTabProfileRoute> {
                AdvTabProfileScreen(navController = navController)
            }

            // 嵌套导航图：包含 Step1 与 Step2 子节点
            navigation<AdvNestedFlowParentRoute>(
                startDestination = AdvNestedStep1Route
            ) {
                composable<AdvNestedStep1Route> {
                    AdvNestedStep1Screen(navController = navController)
                }
                composable<AdvNestedStep2Route> {
                    AdvNestedStep2Screen(navController = navController)
                }
            }

            // Dialog 弹窗节点定义
            dialog<AdvDialogNoticeRoute> {
                AdvNoticeDialogContent(
                    onDismiss = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun AdvTabHomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【Tab 1: 首页】", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // 跳转进入嵌套流程 (Nested Graph)
            navController.navigate(AdvNestedStep1Route)
        }) {
            Text("进入嵌套流程子图 (Nested Graph)")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(onClick = {
            // 打开 Dialog 路由节点
            navController.navigate(AdvDialogNoticeRoute)
        }) {
            Text("以 Dialog 路由节点弹出通知")
        }
    }
}

@Composable
private fun AdvTabSettingsScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【Tab 2: 设置页】", style = MaterialTheme.typography.titleLarge)
        Text("支持多栈独立保留，切换 BottomTab 不会丢失内部状态。")
    }
}

@Composable
private fun AdvTabProfileScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【Tab 3: 个人中心】", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun AdvNestedStep1Screen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【嵌套子图 - 步骤 1】", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            navController.navigate(AdvNestedStep2Route)
        }) {
            Text("进入嵌套步骤 2")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(onClick = {
            navController.popBackStack()
        }) {
            Text("退出嵌套子图")
        }
    }
}

@Composable
private fun AdvNestedStep2Screen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【嵌套子图 - 步骤 2】", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // 直接弹出嵌套图，返回主 Tab
            navController.popBackStack<AdvNestedStep1Route>(inclusive = true)
        }) {
            Text("完成并退出整个嵌套流程")
        }
    }
}

@Composable
private fun AdvNoticeDialogContent(onDismiss: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("【Dialog 路由节点】", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("这个弹窗是一个真正的 Navigation 路由节点！具有独立的生命周期和出栈逻辑。")
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onDismiss) {
                Text("关闭弹窗 (popBackStack)")
            }
        }
    }
}
