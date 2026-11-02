package com.xxd.compose.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer

/**
 * =========================================================================================
 * 3. Navigation 路由与参数归一化原理解析 (Normalization to Integer ID)
 * =========================================================================================
 *
 * 核心原理剖析：
 *
 * 问：为何 Navigation 底层节点 [NavDestination.id] 是一个 Int 整数？
 * 答：Navigation 框架继承了 Android 原生 View 体系（如 XML navigation 的 R.id.xxx）的核心机制，
 *     在内部均以唯一的整型 ID 进行高效节点寻址与栈匹配。
 *
 * 不同的路由定义是如何归一化为唯一整型 ID 的：
 *
 * 1. 字符串 Route ("home", "user/{id}")：
 *    - 归一化公式：NavDestination.createRoute(route).hashCode()
 *    - createRouteInternal 生成前缀字符串："android-app://androidx.navigation/" + route
 *    - 对此 Pattern 字符串求 hashCode()，即为该节点的 integer NavDestination.id。
 *
 * 2. 类型安全 Route (@Serializable 泛型 T / Class<*>)：
 *    - 归一化公式：从 KClass / Serializer 提取全限定类名 (FQN) 和参数结构，生成标准的 URL-style Pattern 字符串。
 *    - 例如 `com.xxd.compose.navigation.NormDetailRoute/{id}`
 *    - 接着使用相同的 createRoute(pattern).hashCode() 公式计算获得 integer NavDestination.id！
 *
 * 结论：
 * 无论是 String、Class<*> 还是 @Serializable Data Class，最终都被归一化为了唯一的整型 NavDestination.id。
 */

// 测试用的 Route 实体
@Serializable
object NormHomeRoute

@Serializable
data class NormDetailRoute(val id: String)

@OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
@Composable
fun NavigationNormalizationDemoScreen() {
    val navController = rememberNavController()

    // 计算演示中的各个 route 归一化得到的整数 ID
    val stringRoute = "norm_home"
    val stringRoutePattern = NavDestination.createRoute(stringRoute)
    val stringRouteId = stringRoutePattern.hashCode()

    // 类型安全路由的类名与序列化模式演示
    val objectRouteFqn = NormHomeRoute::class.qualifiedName ?: ""
    val objectRoutePattern = NavDestination.createRoute(objectRouteFqn)
    val objectRouteId = objectRoutePattern.hashCode()

    val classRouteSerializer = serializer<NormDetailRoute>()
    val classRouteDescriptorName = classRouteSerializer.descriptor.serialName
    // 带有参数字段的自动 Pattern 预处理：例如 "fqn/{id}"
    val classRoutePatternString = "$classRouteDescriptorName/{id}"
    val classRouteFullPattern = NavDestination.createRoute(classRoutePatternString)
    val classRouteId = classRouteFullPattern.hashCode()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "路由归一化 (Normalization) 归纳：",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("无论使用 String、Class<*> 还是 @Serializable T，Navigation 底层都会：")
                Text("1. 转换为统一格式的 Route Pattern 字符串")
                Text("2. 使用 `NavDestination.createRoute(pattern).hashCode()`")
                Text("3. 生成唯一的整型 NavDestination.id 用于内部高效寻址")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. 字符串 Route 归一化计算演示
        NormalizationItemCard(
            title = "1. 字符串 Route (String)",
            routeInput = "\"norm_home\"",
            generatedPattern = stringRoutePattern,
            calculatedId = stringRouteId,
            hexId = "0x" + Integer.toHexString(stringRouteId).uppercase()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. @Serializable Object 单例路由归一化计算演示
        NormalizationItemCard(
            title = "2. 类型安全 Route (Object 单例)",
            routeInput = "NormHomeRoute (Object)",
            generatedPattern = objectRoutePattern,
            calculatedId = objectRouteId,
            hexId = "0x" + Integer.toHexString(objectRouteId).uppercase()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. @Serializable Data Class 带参路由归一化计算演示
        NormalizationItemCard(
            title = "3. 类型安全 Route (Data Class 带参)",
            routeInput = "NormDetailRoute(val id: String)",
            generatedPattern = classRouteFullPattern,
            calculatedId = classRouteId,
            hexId = "0x" + Integer.toHexString(classRouteId).uppercase()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 在实际的 NavHost 验证
        NavHost(
            navController = navController,
            startDestination = stringRoute,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            composable(stringRoute) {
                val currentDestination = navController.currentDestination
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "NavHost 实际节点与计算 ID 校验结果：",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("当前 NavDestination.id: ${currentDestination?.id}")
                        Text("前文计算的 stringRouteId: $stringRouteId")
                        Text(
                            text = if (currentDestination?.id == stringRouteId) "✅ 完全匹配！证明计算规则一致" else "❌ 不匹配",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NormalizationItemCard(
    title: String,
    routeInput: String,
    generatedPattern: String,
    calculatedId: Int,
    hexId: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(4.dp))

            Text("输入路由定义: $routeInput", style = MaterialTheme.typography.bodySmall)
            Text(
                "归一化 Pattern: $generatedPattern",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
            Text(
                "算出的整型 ID (HashCode): $calculatedId ($hexId)",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
