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
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

/**
 * =========================================================================================
 * 2. 类型安全 Navigation 路由与参数传递 (@Serializable)
 * =========================================================================================
 *
 * 自 Navigation 2.8.0 起，推荐使用 Kotlin Serialization (@Serializable) 定义强类型路由。
 *
 * 优势：
 * 1. 编译期类型安全，告别硬编码 String 拼写错误和类型转换异常。
 * 2. 支持复杂的自定义对象、基本数据类型及默认参数。
 * 3. ViewModel 中可通过 `SavedStateHandle.toRoute<Route>()` 优雅、自动化地还原强类型参数实体。
 */

// -----------------------------------------------------------------------------------------
// 1. 定义 @Serializable 路由对象与数据类
// -----------------------------------------------------------------------------------------

/** 无参路由（单例对象） */
@Serializable
object TypeSafeHomeRoute

/** 带参路由（Data Class）：包含 String、Int 及其默认值 */
@Serializable
data class TypeSafeDetailRoute(
    val userId: String,
    val userName: String,
    val userAge: Int = 18
)

// -----------------------------------------------------------------------------------------
// 2. ViewModel 中提取类型安全参数
// -----------------------------------------------------------------------------------------

class TypeSafeDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    // 零模板代码：直接使用 savedStateHandle.toRoute<T>() 反序列化出路由实体
    val routeData: TypeSafeDetailRoute = savedStateHandle.toRoute<TypeSafeDetailRoute>()
}

// -----------------------------------------------------------------------------------------
// 3. Compose 界面与导航配置
// -----------------------------------------------------------------------------------------

@Composable
fun NavigationTypeSafeDemoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "类型安全 Navigation (@Serializable)：",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("• 使用 @Serializable Data Class 定义带参路由实体")
                Text("• navigate(TypeSafeDetailRoute(id, name, age)) 强类型入参")
                Text("• ViewModel 通过 savedStateHandle.toRoute<T>() 自动提取参数")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val navController = rememberNavController()

        // 导航宿主，使用类型安全的 startDestination
        NavHost(
            navController = navController,
            startDestination = TypeSafeHomeRoute,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // 类型安全 composable<T> 节点定义
            composable<TypeSafeHomeRoute> {
                TypeSafeHomeScreen(navController = navController)
            }

            // 带参 composable<TypeSafeDetailRoute> 节点定义
            composable<TypeSafeDetailRoute> {
                // 也可在 Composable 中直接从 NavBackStackEntry 提取对象: it.toRoute<TypeSafeDetailRoute>()
                // 此处示例推荐写法：通过 ViewModel 结合 SavedStateHandle 提取参数
                val detailViewModel: TypeSafeDetailViewModel = viewModel()

                TypeSafeDetailScreen(
                    routeData = detailViewModel.routeData,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun TypeSafeHomeScreen(navController: NavController) {
    var userId by remember { mutableStateOf("10086") }
    var userName by remember { mutableStateOf("张三") }
    var userAgeText by remember { mutableStateOf("25") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【类型安全导航 - 输入参数】", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = userId,
            onValueChange = { userId = it },
            label = { Text("用户 ID (String)") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text("用户名 (String)") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = userAgeText,
            onValueChange = { userAgeText = it },
            label = { Text("年龄 (Int)") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val age = userAgeText.toIntOrNull() ?: 18
                // 强类型跳转！无需手动拼字符串 query
                navController.navigate(
                    TypeSafeDetailRoute(
                        userId = userId,
                        userName = userName,
                        userAge = age
                    )
                )
            }
        ) {
            Text("发送实体并跳转到详情页")
        }
    }
}

@Composable
private fun TypeSafeDetailScreen(
    routeData: TypeSafeDetailRoute,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("【类型安全导航 - 接收结果】", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("提取到的完整 Route 实体数据：", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("User ID: ${routeData.userId}")
                Text("User Name: ${routeData.userName}")
                Text("User Age: ${routeData.userAge}")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onBack) {
            Text("返回上一页")
        }
    }
}
