package com.xxd.compose.ui.state

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.util.ColorUtil

/**
 *    author : xxd
 *    date   : 2026/9/20
 *    desc   : 探寻重组 - 测试 compose 重组与跳过（Skipping）机制
 */
class SeekRecompose {

    fun onMethodReferenceClick() {
        // 用于测试方法引用的示例方法
    }
}

// -----------------------------------------------------------------------------
// 数据类型定义（包含 Stable、Unstable、@Stable、@Immutable 等不同稳定性类型）
// -----------------------------------------------------------------------------

/**
 * 稳定数据类：属性全为 val 且全为基本类型，编译器判定为 Stable
 */
data class StableData(val id: Int, val title: String)

/**
 * 非稳定数据类：包含 var 属性或标准集合接口 List<T>，传统模式下编译器判定为 Unstable
 */
data class UnstableData(var id: Int, val tags: List<String>)

/**
 * 使用 @Stable 显式标记的类：内部虽然有 var 属性，但承诺通过状态控制，编译器视为 Stable
 */
@Stable
class ExplicitStableData(var count: Int, val list: List<String>)

/**
 * 使用 @Immutable 显式标记的数据类：承诺创建后不可变，编译器视为 Immutable (Stable)
 */
@Immutable
data class ExplicitImmutableData(val tags: List<String>)

// -----------------------------------------------------------------------------
// Compose 重组测试主界面
// -----------------------------------------------------------------------------

@Composable
fun SeekRecomposeScreen(modifier: Modifier = Modifier) {
    // 1. 父组件状态：用于触发父组件重组
    var parentTrigger by remember { mutableIntStateOf(0) }

    // 2. 稳定数据状态
    val stableData = remember { StableData(1, "稳定数据") }

    // 3. 非稳定数据状态
    var unstableData by remember { mutableStateOf(UnstableData(100, listOf("Compose", "Kotlin"))) }

    // 4. 显式 @Stable 数据状态
    val explicitStableData = remember { ExplicitStableData(200, listOf("Android", "Jetpack")) }

    // 5. 捕获在 Lambda 中的稳定状态与非稳定状态
    val stableCapturedValue = remember { "稳定捕获值" }

    // 6. 延迟状态读取：状态在父组件中声明，但仅在子组件 Lambda 中读取
    var deferredCount by remember { mutableIntStateOf(0) }

    // 7. 派生状态：只有 parentTrigger > 5 的条件变更时才改变
    val isMoreThan5 by remember { derivedStateOf { parentTrigger > 5 } }

    // 8. 辅助类实例，用于测试方法引用
    val helperInstance = remember { SeekRecompose() }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // -----------------------------------------------------------------------------
        // 顶部固定控制面板（固定在页面顶部，不随下方列表滚动）
        // -----------------------------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Compose 重组与跳过测试面板",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "说明：每个测试用例均使用了 ColorUtil.randomColor() 设置背景。当父组件发生重组时，如果子组件【未跳过】重组，背景颜色会刷新改变；若【成功跳过】重组，背景颜色将保持不变。",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline
            )

            // 控制按钮区
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
                        .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "控制台 (当前父重组次数触发值: $parentTrigger)", fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { parentTrigger++ }) {
                            Text("1. 触发父重组")
                        }
                        Button(onClick = {
                            unstableData = unstableData.copy(id = unstableData.id + 1)
                        }) {
                            Text("2. 修改 Unstable")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { deferredCount++ }) {
                            Text("3. 修改延迟状态 ($deferredCount)")
                        }
                    }
                }
            }

            HorizontalDivider()
        }

        // -----------------------------------------------------------------------------
        // 下方可滚动测试条目区域
        // -----------------------------------------------------------------------------
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. 普通稳定性参数
            Test1_StableParam(data = stableData)

            // 2. 非稳定性参数
            Test2_UnstableParam(data = unstableData)

            // 3. @Stable / @Immutable 显式标注
            Test3_ExplicitStableParam(data = explicitStableData)
            Test3_2_ExplicitImmutableParam(data = remember { ExplicitImmutableData(listOf("TagA", "TagB")) })

            // 4. 无参数 Composable
            Test4_ZeroParam()

            // 5. Lambda: 无捕获 (Static Lambda)
            Test5_LambdaNoCapture(onClick = { /* 无捕获 Lambda */ })

            // 6. Lambda: 捕获稳定参数
            Test6_LambdaCaptureStable(onClick = {
                // 捕获外部 stableCapturedValue 变量
                println("点击了捕获稳定参数的 Lambda: $stableCapturedValue")
            })

            // 7. Lambda: 捕获非稳定性参数
            Test7_LambdaCaptureUnstable(onClick = {
                // 捕获非稳定类型的 unstableData 变量
                println("点击了捕获非稳定参数的 Lambda: ${unstableData.id}")
            })

            // 8. Lambda: 方法引用 (Method Reference)
            Test8_MethodReference(onClick = helperInstance::onMethodReferenceClick)

            // 9. 延迟状态读取 (State Read Deferral)
            Test9_DeferredStateRead(countProvider = { deferredCount })

            // 10. Inline Composable 作用域提升
            Test10_InlineScopeDemo {
                // 在 inline 域中读取 parentTrigger 状态，重组作用域会提升到外层父组件
                Text(
                    text = "Inline Block 内读取 parentTrigger = $parentTrigger (重组作用域提升至父组件)",
                    fontSize = 12.sp
                )
            }

            // 11. derivedStateOf 派生状态跳过
            Test11_DerivedState(isMoreThan5 = isMoreThan5)

            // 12. 强跳过模式 (Strong Skipping Mode) 行为测试
            Test12_StrongSkippingDemo(unstableData = unstableData)
        }
    }
}

// -----------------------------------------------------------------------------
// 各测试用例 Composable 实现
// -----------------------------------------------------------------------------

/**
 * 用例 1: 普通稳定性参数 (Stable Parameter)
 * - 参数: StableData (纯 val 基础类型 data class)
 * - 现象: 当父组件重组且传入的 stableData 未变时，该组件【跳过】重组，背景色保持不变。
 */
@Composable
fun Test1_StableParam(data: StableData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 1: 普通稳定性参数 (Stable Parameter)", fontWeight = FontWeight.Bold)
        Text("数据: title=${data.title}, id=${data.id}")
        Text(
            "结论: 稳定参数未改变时，父重组可【跳过】(背景色不变)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 2: 非稳定性参数 (Unstable Parameter)
 * - 参数: UnstableData (包含 var 或 List<T>)
 * - 现象:
 *   - 传统 Compose 跳过规则: 参数含有 Unstable 类型 -> 【无法跳过】重组 (背景色随父重组改变)。
 *   - 强跳过模式 (Strong Skipping Mode): 参数类型即便 Unstable，只要 equals() 为 true -> 可【跳过】重组。
 */
@Composable
fun Test2_UnstableParam(data: UnstableData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 2: 非稳定性参数 (Unstable Parameter)", fontWeight = FontWeight.Bold)
        Text("数据: id=${data.id}, tags=${data.tags}")
        Text(
            "结论: 普通模式下父重组【无法跳过】；强跳过模式下若 equals 相等则【可跳过】",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 3: @Stable / @Immutable 显式标注
 * - 参数: ExplicitStableData (标注了 @Stable 的类型)
 * - 现象: 显式告诉编译器该对象是安全的，父重组时只要引用/状态未变，该组件【跳过】重组。
 */
@Composable
fun Test3_ExplicitStableParam(data: ExplicitStableData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 3-1: @Stable 显式标注类型", fontWeight = FontWeight.Bold)
        Text("数据: count=${data.count}, list=${data.list}")
        Text(
            "结论: @Stable 显式标记后，父重组可【跳过】(背景色不变)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 3-2: @Immutable 显式标注
 * - 参数: ExplicitImmutableData (标注了 @Immutable 的类型)
 * - 现象: 即使包含 List，声明为 @Immutable 后编译器视为可跳过，父重组时该组件【跳过】重组。
 */
@Composable
fun Test3_2_ExplicitImmutableParam(data: ExplicitImmutableData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 3-2: @Immutable 显式标注类型", fontWeight = FontWeight.Bold)
        Text("数据: tags=${data.tags}")
        Text(
            "结论: @Immutable 显式标记后，父重组可【跳过】(背景色不变)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 4: 无参数 Composable (Zero Parameter)
 * - 参数: 无
 * - 现象: 无参数视为输入完全稳定，父组件重组时该组件【跳过】重组。
 */
@Composable
fun Test4_ZeroParam() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 4: 无参数 Composable (Zero Parameter)", fontWeight = FontWeight.Bold)
        Text(
            "结论: 无参数组件在父重组时可【跳过】(背景色不变)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 5: Lambda 表达式 - 无捕获 (Static Lambda)
 * - 参数: onClick: () -> Unit (未捕获外部变量)
 * - 现象: 编译器优化为静态单例/缓存，Lambda 引用保持恒定，子组件【跳过】重组。
 */
@Composable
fun Test5_LambdaNoCapture(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 5: 无捕获的 Lambda 表达式", fontWeight = FontWeight.Bold)
        Text(
            "结论: 无捕获的 Lambda 引用恒定，父重组可【跳过】(背景色不变)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 6: Lambda 表达式 - 捕获稳定参数
 * - 参数: onClick: () -> Unit (捕获了稳定变量/状态)
 * - 现象: 编译器自动生成 remember 包装该 Lambda。捕获变量未变时 Lambda 引用不变，子组件【跳过】重组。
 */
@Composable
fun Test6_LambdaCaptureStable(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 6: 捕获稳定参数的 Lambda 表达式", fontWeight = FontWeight.Bold)
        Text(
            "结论: 捕获稳定变量时编译器自动 remember，捕获值不变时可【跳过】",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 7: Lambda 表达式 - 捕获非稳定性参数
 * - 参数: onClick: () -> Unit (捕获了 Unstable 变量)
 * - 现象:
 *   - 传统模式: 捕获了 Unstable 变量，无法自动 remember，每次父重组重新生成 Lambda 实例，子组件【无法跳过】重组。
 *   - 强跳过模式: 强跳过模式下所有捕获 Lambda 都会被自动 remember 记住，捕获对象不变则【可跳过】。
 */
@Composable
fun Test7_LambdaCaptureUnstable(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 7: 捕获非稳定性参数的 Lambda 表达式", fontWeight = FontWeight.Bold)
        Text(
            "结论: 普通模式下【无法跳过】；强跳过模式下所有 Lambda 自动 remember 可【跳过】",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 8: Lambda 表达式 - 方法引用 (Method Reference)
 * - 参数: onClick: () -> Unit (传入 instance::method，如 helperInstance::onMethodReferenceClick)
 * - 现象:
 *   - 传统 Compose 模式: 方法引用 (instance::method) 不会被编译器自动 remember，每次父重组都会创建新的闭包实例，导致接收参数的子组件【无法跳过】重组。
 *   - 强跳过模式 (Strong Skipping Mode): 强跳过模式下，方法引用会被编译器自动转换为 remember(instance) { instance::method }。只要绑定的实例 (instance) 保持不变，方法引用闭包就会被缓存，子组件【可以跳过】重组。
 */
@Composable
fun Test8_MethodReference(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 8: 方法引用 (Method Reference - instance::method)", fontWeight = FontWeight.Bold)
        Text(
            "结论: 普通模式下未被 remember，每次生成新实例导致【无法跳过】；强跳过模式下编译器自动 remember(instance)，实例未变时【可跳过】",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 9: 延迟状态读取 (State Read Deferral)
 * - 参数: countProvider: () -> Int
 * - 现象: 将 State 的读取推迟到子组件内执行。点击“修改延迟状态”时，父组件完全【不发生重组】，仅该子组件【发生重组】。
 */
@Composable
fun Test9_DeferredStateRead(countProvider: () -> Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 9: 延迟状态读取 (State Read Deferral)", fontWeight = FontWeight.Bold)
        Text("当前读取的延迟状态值: ${countProvider()}")
        Text(
            "结论: 状态读取延迟到子组件内部，数值更新时父组件不重组，仅子组件局部重组",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 10: Inline Composable 重组作用域提升 (Inline Composable Scope Elevation)
 * - 特点: inline @Composable 函数不具备重组作用域
 * - 现象: 在 inline block 中直接读取 State，会导致重组范围“扩散/提升”到包含该 inline 函数的最近外层非 inline Composable (父组件)。
 */
@Composable
inline fun Test10_InlineScopeDemo(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 10: Inline Composable 作用域提升", fontWeight = FontWeight.Bold)
        content()
        Text(
            "结论: inline 函数不生成 RecompositionScope，内部读取 State 会触发父组件重组",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 11: derivedStateOf 派生状态跳过
 * - 参数: isMoreThan5: Boolean
 * - 现象: 当 parentTrigger 从 1 变到 5 时，isMoreThan5 计算结果始终为 false。因此传入的参数未改变，子组件【跳过】重组。
 */
@Composable
fun Test11_DerivedState(isMoreThan5: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 11: derivedStateOf 派生状态", fontWeight = FontWeight.Bold)
        Text("parentTrigger > 5 结果: $isMoreThan5")
        Text(
            "结论: 频繁变更的状态经 derivedStateOf 过滤后，计算结果未变时子组件可【跳过】",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

/**
 * 用例 12: 强跳过模式演示 (Strong Skipping Mode)
 * - 场景: 传入非稳定性参数 (UnstableData)
 * - 现象对比说明:
 *   - 传统 Compose 跳过机制 (Standard Mode):
 *     1. 只要参数类型是 Unstable (如 var 字段、Standard List 接口)，编译器直接放弃 Skip 优化 -> 强制重组。
 *     2. 捕获 Unstable 对象的 Lambda 无法被 remember 记住 -> 每次生成新实例。
 *   - 强跳过模式 (Strong Skipping Mode, Kotlin 2.0+ / Compose Compiler 1.5.4+ 默认可开启):
 *     1. 参数即使是 Unstable 类型，若 equals() 返回 true，依然可以【跳过重组】！
 *     2. 所有捕获变量的 Lambda 都会被自动用 remember 包装！
 */
@Composable
fun Test12_StrongSkippingDemo(unstableData: UnstableData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text("用例 12: 强跳过模式 (Strong Skipping Mode) 行为测试", fontWeight = FontWeight.Bold)
        Text("参数: UnstableData(id=${unstableData.id}, tags=${unstableData.tags})")
        Text(
            "结论: 在开启 Strong Skipping 后，Unstable 参数对象若 equals 相等亦可【跳过】重组",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )
    }
}
