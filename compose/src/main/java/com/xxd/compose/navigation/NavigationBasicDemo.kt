package com.xxd.compose.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

/**
 * =========================================================================================
 * 1. Navigation 基本用法与三大核心组件解析
 * =========================================================================================
 *
 * 三大核心组件及其分工：
 *
 * 1. [NavController] (导航控制器):
 *    - 职责：导航状态的总管，管理应用返回栈 (BackStack)，负责触发页面跳转 (`navigate`)、出栈 (`popBackStack`)、
 *      保存/恢复返回栈状态等核心逻辑。
 *    - 创建方式：在 Compose 中通常通过 `rememberNavController()` 创建并持有其单例引用。
 *
 * 2. [NavHost] (导航宿主容器):
 *    - 职责：一个 Compose UI 容器组件，将 [NavController] 与 [NavGraph] 绑定在一起。
 *      它作为 UI 渲染的视口，监听 [NavController] 栈顶节点的变化，自动切换渲染当前页面。
 *
 * 3. [NavGraph] (导航图/节点定义):
 *    - 职责：由多个 `composable()` / `dialog()` 等路由节点组合构成的节点图树，定义了页面与 Route 的映射关系。
 *    - 构建方式：在 [NavHost] 的 lambda 闭包内，通过 `composable("route_name") { ... }` 声明节点。
 */
@Composable
fun     NavigationBasicDemoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 原理解析说明卡片
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "三大核心组件分工说明：",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("• NavController：控制返回栈与跳转指令 (navigate/popBackStack)")
                Text("• NavHost：Compose UI 渲染容器，展示当前栈顶节点")
                Text("• NavGraph：路由定义树，将 Route 映射到具体的 Composable 视图")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 实例化 NavController
        val navController = rememberNavController()

        // 导航宿主容器与导航图配置
        NavHost(
            navController = navController,
            startDestination = "basic_home",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // 声明节点 1: 首页
            composable("basic_home") {
                BasicHomeScreen(navController = navController)
            }

            // 声明节点 2: 详情页
            composable("basic_detail") {
                BasicDetailScreen(navController = navController)
            }

            // 声明节点 3: 设置页
            composable("basic_settings") {
                BasicSettingsScreen(navController = navController)
            }
        }
    }
}

@Composable
private fun BasicHomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【页面 1：首页 (basic_home)】", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // 跳转到详情页
            navController.navigate("basic_detail")
        }) {
            Text("跳转到详情页 (navigate)")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(onClick = {
            // 跳转到设置页
            navController.navigate("basic_settings")
        }) {
            Text("跳转到设置页 (navigate)")
        }
    }
}

@Composable
private fun BasicDetailScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【页面 2：详情页 (basic_detail)】", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // 出栈并返回上一页
            navController.popBackStack()
        }) {
            Text("返回上一页 (popBackStack)")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(onClick = {
            // 跳转到设置页，并弹出 basic_home 之前的所有页面
            navController.navigate("basic_settings") {
                popUpTo("basic_home") {
                    inclusive = false
                }
            }
        }) {
            Text("跳转设置页并清栈至首页 (popUpTo)")
        }
    }
}

@Composable
private fun BasicSettingsScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【页面 3：设置页 (basic_settings)】", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            navController.popBackStack()
        }) {
            Text("返回上一页 (popBackStack)")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(onClick = {
            // 直接回退到首页
            navController.popBackStack("basic_home", inclusive = false)
        }) {
            Text("直接返回首页 (popBackStack to basic_home)")
        }
    }
}
