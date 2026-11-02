package com.xxd.compose.navigation

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

/**
 * =========================================================================================
 * 4. DeepLink 正则匹配原理 & 跨模块路由关联
 * =========================================================================================
 *
 * 一、 DeepLink 关联机制与匹配原理：
 * 1. 声明节点时注册 `deepLinks = listOf(navDeepLink { uriPattern = "matrix://user/{userId}?from={from}" })`
 * 2. Navigation 在初始化阶段，会将 uriPattern 编译转化为标准的正则表达式 `Pattern`。
 * 3. 当外部传入 Uri（例如通过 Intent、Web 或系统的 PendingIntent）调用 `navController.navigate(deepLinkUri)` 时：
 *    - 遍历 NavGraph 中的节点，尝试用正则表达式匹配该 Uri。
 *    - 正则匹配成功后，捕获 URL 中的路径参数和 Query 参数，填充进 Bundle。
 *    - 提炼出匹配节点的整型 `NavDestination.id`，执行入栈跳转，并自动构建 DeepLink 返回栈上下文！
 *
 * 二、 跨模块 (Multi-Module) 调用关联：
 * 1. 在组件化项目中，若 Module A 需要跳转到 Module B 的页面，不能直接硬编码 Module B 的内部类。
 * 2. 解耦方案：将路由定义实体（如 `@Serializable data class SharedProfileRoute(val id: String)`）
 *    或者深链接 URL 字符串契约定义在公共基础模块（如 `:common`）。
 * 3. 其它模块均依赖 `:common`，直接调用 `navController.navigate(SharedProfileRoute("123"))`，
 *    底层会自动通过相同全限定类名转换并识别到唯一的 integer `NavDestination.id`。
 */

// 模拟共享在 :common 模块中的路由契约
@Serializable
object DeepLinkHomeRoute

@Serializable
data class DeepLinkUserRoute(
    val userId: String,
    val from: String = "app_internal"
)

@Composable
fun NavigationDeepLinkDemoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "DeepLink & 跨模块关联原理：",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("• 外部 DeepLink 传入 Uri -> 正则表达式匹配 -> 提取参数 Bundle 并识别目标整型 ID")
                Text("• 跨模块调用 -> 路由实体下沉至 :common 共享契约 -> 统一解耦关联到 ID")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = DeepLinkHomeRoute,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            composable<DeepLinkHomeRoute> {
                DeepLinkMainContentScreen(navController = navController)
            }

            // 支持 DeepLink 的节点注册：绑定 URI Scheme
            composable<DeepLinkUserRoute>(
                deepLinks = listOf(
                    navDeepLink<DeepLinkUserRoute>(basePath = "matrix://user")
                )
            ) { backStackEntry ->
                val userRoute = backStackEntry.toRoute<DeepLinkUserRoute>()
                DeepLinkUserDetailScreen(
                    userRoute = userRoute,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun DeepLinkMainContentScreen(navController: NavController) {
    var userIdInput by remember { mutableStateOf("999") }
    var sourceInput by remember { mutableStateOf("push_notification") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【DeepLink 测试与跨模块触发】", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = userIdInput,
            onValueChange = { userIdInput = it },
            label = { Text("User ID") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = sourceInput,
            onValueChange = { sourceInput = it },
            label = { Text("来源 (from)") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 方式 1：直接通过下沉到 :common 模块的实体对象跳转（跨模块直接关联到 id）
        Button(
            onClick = {
                navController.navigate(DeepLinkUserRoute(userId = userIdInput, from = sourceInput))
            }
        ) {
            Text("1. 共享实体跳转 (类型安全关联)")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 方式 2：使用 DeepLink Uri 正则表达式匹配跳转
        OutlinedButton(
            onClick = {
                val deepLinkUri = Uri.parse("matrix://user/$userIdInput?from=$sourceInput")
                navController.navigate(deepLinkUri)
            }
        ) {
            Text("2. 模拟 DeepLink Uri 正则匹配跳转")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 方式 3：模拟外部隐式 Intent 打开 Scheme
        OutlinedButton(
            onClick = {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("matrix://user/$userIdInput?from=external_intent")
                )
                // 此处模拟外部唤起触发
                navController.handleDeepLink(intent)
            }
        ) {
            Text("3. 模拟外部 Intent handleDeepLink 唤起")
        }
    }
}

@Composable
private fun DeepLinkUserDetailScreen(
    userRoute: DeepLinkUserRoute,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【DeepLink 目标节点匹配成功！】", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("正则表达式匹配与参数提取结果：", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("UserId (路径捕获参数): ${userRoute.userId}")
                Text("From (Query 捕获参数): ${userRoute.from}")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onBack) {
            Text("返回主页")
        }
    }
}
