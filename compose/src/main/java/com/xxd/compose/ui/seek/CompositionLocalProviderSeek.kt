package com.xxd.compose.ui.seek

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.theme.MatrixAndroidTheme
import com.xxd.compose.util.ColorUtil

/**
 *    author : xxd
 *    date   : 2026/11/23
 *    desc   : 探寻 CompositionLocalProvider 使用与机制
 */

// -----------------------------------------------------------------------------
// CompositionLocal 定义区
// -----------------------------------------------------------------------------

/**
 * 1. 动态 CompositionLocal（compositionLocalOf）
 * - 底层使用 DynamicValueHolder(MutableState) 存储值。
 * - 值变更时，Compose 仅让真正读取了 `.current` 的 RecompositionScope 发生重组，
 *   中间层与未读取 `.current` 的兄弟节点均可跳过重组。
 * - 适用场景：频繁变化的数据（如动画状态、动态主题属性、局部交互状态等）。
 */
private val LocalDynamicCount = compositionLocalOf { 0 }

/**
 * 2. 静态 CompositionLocal（staticCompositionLocalOf）
 * - 底层使用 StaticValueHolder 直接存储值，读取 `.current` 时不追踪订阅者（读取开销更低）。
 * - 值变更时，由于无法精确追踪消费者，会导致整个 `CompositionLocalProvider` 的 content 子树全部失效重组！
 * - 适用场景：极少变化的数据（如 LocalContext、LocalDensity、全局配置、依赖注入实例等）。
 */
private val LocalStaticCount = staticCompositionLocalOf { 0 }

/**
 * 3. 用于演示作用域嵌套、就近覆盖与 provides / providesDefault 的 CompositionLocal
 */
private val LocalScopeTag = compositionLocalOf { "默认值 (defaultFactory)" }

/**
 * 用于演示 providesDefault 在上游未提供值时的兜底行为
 */
private val LocalOptionalHint = compositionLocalOf { "初始默认值 (未提供)" }

/**
 * 4. 用于演示 SnapshotMutationPolicy（相等性策略）的不可变数据类
 */
@Immutable
private data class PolicyPayload(val name: String, val version: Int)

/**
 * 默认策略：structuralEqualityPolicy() -> 通过 equals() 比较，内容相同则不触发重组
 */
private val LocalStructuralPayload = compositionLocalOf(structuralEqualityPolicy()) {
    PolicyPayload("Compose", 1)
}

/**
 * 引用策略：referentialEqualityPolicy() -> 通过 === 比较，即使内容相同只要引用不同就会触发重组
 */
private val LocalReferentialPayload = compositionLocalOf(referentialEqualityPolicy()) {
    PolicyPayload("Compose", 1)
}

// -----------------------------------------------------------------------------
// 主页面
// -----------------------------------------------------------------------------

@Composable
fun CompositionLocalProviderSeekScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "CompositionLocalProvider 使用与机制",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "说明：各节点色块均使用 ColorUtil.randomColor() 染色。触发状态变更后，【背景变色】代表发生重组，【背景色不变】代表成功跳过重组。",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )

        // 1. 核心机制对比：compositionLocalOf vs staticCompositionLocalOf
        DynamicLocalMechanismCard()
        StaticLocalMechanismCard()

        // 2. 作用域嵌套、就近覆盖与 provides / providesDefault
        ScopingAndProvidesDefaultCard()

        // 3. SnapshotMutationPolicy 相等性策略对比
        EqualityPolicyCard()

        // 4. 常见内置 CompositionLocal 演示（含 LocalContentColor 局部覆盖）
        BuiltInCompositionLocalCard()
    }
}

// -----------------------------------------------------------------------------
// 1-A. compositionLocalOf（动态精准重组机制）
// -----------------------------------------------------------------------------

@Composable
private fun DynamicLocalMechanismCard() {
    var dynamicCount by remember { mutableIntStateOf(0) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "1-A. compositionLocalOf（动态追踪，精准重组）",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "机制：内部通过 MutableState 追踪 .current 的读取点。值变化时，仅消费者重组，中间层和无关兄弟节点全部跳过。",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(onClick = { dynamicCount++ }) {
                Text("dynamicCount + 1 (当前: $dynamicCount)")
            }

            // 注意：此处 lambda 无捕获，内容可稳定复用；值变化仅更新 DynamicValueHolder 内部的 State
            CompositionLocalProvider(LocalDynamicCount provides dynamicCount) {
                DynamicMiddleLayer()
                DynamicUnrelatedSibling()
            }
        }
    }
}

@Composable
private fun DynamicMiddleLayer() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "中间层 DynamicMiddleLayer（未读 .current -> 跳过重组，颜色不变）",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        DynamicConsumer()
    }
}

@Composable
private fun DynamicConsumer() {
    // 真正读取 LocalDynamicCount.current 的位置
    val count = LocalDynamicCount.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "消费者 DynamicConsumer：读取值 = $count（仅此处重组变色）",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DynamicUnrelatedSibling() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "无关兄弟 DynamicUnrelatedSibling（未读 .current -> 跳过重组，颜色不变）",
            fontSize = 12.sp
        )
    }
}

// -----------------------------------------------------------------------------
// 1-B. staticCompositionLocalOf（静态提供，整树失效重组机制）
// -----------------------------------------------------------------------------

@Composable
private fun StaticLocalMechanismCard() {
    var staticCount by remember { mutableIntStateOf(0) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "1-B. staticCompositionLocalOf（静态提供，整树重组）",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "机制：不追踪 .current 读取者（读取性能更好），但值变化会导致 Provider 的整棵 content 子树（含中间层与无关兄弟）全部强制重组！",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(onClick = { staticCount++ }) {
                Text("staticCount + 1 (当前: $staticCount)")
            }

            CompositionLocalProvider(LocalStaticCount provides staticCount) {
                StaticMiddleLayer()
                StaticUnrelatedSibling()
            }
        }
    }
}

@Composable
private fun StaticMiddleLayer() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "中间层 StaticMiddleLayer（未读 .current，但仍被迫重组变色！）",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        StaticConsumer()
    }
}

@Composable
private fun StaticConsumer() {
    val count = LocalStaticCount.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "消费者 StaticConsumer：读取值 = $count（重组变色）",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StaticUnrelatedSibling() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "无关兄弟 StaticUnrelatedSibling（未读 .current，同样被迫重组变色！）",
            fontSize = 12.sp
        )
    }
}

// -----------------------------------------------------------------------------
// 2. 作用域嵌套、就近覆盖与 provides / providesDefault
// -----------------------------------------------------------------------------

@Composable
private fun ScopingAndProvidesDefaultCard() {
    var outerThemeIndex by remember { mutableIntStateOf(0) }
    val outerValue = if (outerThemeIndex % 2 == 0) "外层作用域 A" else "外层作用域 B"

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "2. 作用域嵌套、就近覆盖与 providesDefault",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "机制：CompositionLocal 按组件树自上而下隐式传递（避免逐层透传）。内层 provides 会就近覆盖外层；providesDefault 仅在上游尚未提供值时生效。",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(onClick = { outerThemeIndex++ }) {
                Text("切换外层值 (当前: $outerValue)")
            }

            // ① 顶层无 Provider：读取 defaultFactory 默认值
            ScopeBadge(
                label = "① 无 Provider 区域",
                value = LocalScopeTag.current,
                borderColor = Color.Gray
            )

            // ② 外层 Provider
            CompositionLocalProvider(LocalScopeTag provides outerValue) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScopeBadge(
                        label = "② 外层 Provider 内",
                        value = LocalScopeTag.current,
                        borderColor = MaterialTheme.colorScheme.primary
                    )

                    // ③ 内层嵌套 provides：就近覆盖
                    CompositionLocalProvider(LocalScopeTag provides "内层就近覆盖值") {
                        ScopeBadge(
                            label = "③ 内层 provides 覆盖",
                            value = LocalScopeTag.current,
                            borderColor = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    // ④ providesDefault 对比：
                    // - LocalScopeTag 上游已提供 -> providesDefault 不覆盖，仍保留 outerValue
                    // - LocalOptionalHint 上游未提供 -> providesDefault 生效
                    CompositionLocalProvider(
                        LocalScopeTag providesDefault "providesDefault 尝试覆盖（无效）",
                        LocalOptionalHint providesDefault "providesDefault 兜底值（生效）"
                    ) {
                        ScopeBadge(
                            label = "④ providesDefault（上游已提供 LocalScopeTag）",
                            value = LocalScopeTag.current,
                            borderColor = Color(0xFF2E7D32)
                        )
                        ScopeBadge(
                            label = "④ providesDefault（上游未提供 LocalOptionalHint）",
                            value = LocalOptionalHint.current,
                            borderColor = Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeBadge(label: String, value: String, borderColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .padding(8.dp)
    ) {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
        Text(text = "读取结果: $value", fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// -----------------------------------------------------------------------------
// 3. SnapshotMutationPolicy 相等性策略对比
// -----------------------------------------------------------------------------

@Composable
private fun EqualityPolicyCard() {
    // 外层 State 使用 referentialEqualityPolicy，确保「同内容新实例」能真正写入新引用并传递给下方的 Provider
    var payload by remember {
        mutableStateOf(PolicyPayload("Compose", 1), policy = referentialEqualityPolicy())
    }
    var actionCount by remember { mutableIntStateOf(0) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "3. compositionLocalOf 相等性策略 (Policy) 对比",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "compositionLocalOf 默认使用 structuralEqualityPolicy()（equals 比较）。切换为 referentialEqualityPolicy() 后，即使内容相同但新实例引用不同也会触发消费端重组。",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "已操作次数: $actionCount | 当前实例 hashCode: ${System.identityHashCode(payload)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        // 创建内容完全相同的新对象（equals == true，但 === 为 false）
                        payload = PolicyPayload(payload.name, payload.version)
                        actionCount++
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("同内容新实例", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        // 修改内容（equals == false 且 === 为 false）
                        payload = payload.copy(version = payload.version + 1)
                        actionCount++
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("修改 version + 1", fontSize = 12.sp)
                }
            }

            CompositionLocalProvider(
                LocalStructuralPayload provides payload,
                LocalReferentialPayload provides payload
            ) {
                StructuralPolicyConsumer()
                ReferentialPolicyConsumer()
            }
        }
    }
}

@Composable
private fun StructuralPolicyConsumer() {
    val data = LocalStructuralPayload.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "structuralEqualityPolicy 消费者：${data.name} v${data.version}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "点击「同内容新实例」时 equals 为 true -> 跳过重组（颜色不变）",
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ReferentialPolicyConsumer() {
    val data = LocalReferentialPayload.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "referentialEqualityPolicy 消费者：${data.name} v${data.version}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "点击「同内容新实例」时引用变化 -> 触发重组（颜色变化）",
            fontSize = 11.sp
        )
    }
}

// -----------------------------------------------------------------------------
// 4. 常见内置 CompositionLocal 实测与局部样式覆盖
// -----------------------------------------------------------------------------

@Composable
private fun BuiltInCompositionLocalCard() {
    val context = LocalContext.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val configuration = LocalConfiguration.current

    val colorChoices = remember {
        listOf(
            "蓝色" to Color(0xFF1565C0),
            "红色" to Color(0xFFC62828),
            "绿色" to Color(0xFF2E7D32)
        )
    }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    val (colorName, selectedColor) = colorChoices[selectedColorIndex]

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "4. 内置 CompositionLocal 读取与局部覆盖",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                text = "• LocalContext: ${context.javaClass.simpleName}\n" +
                        "• LocalDensity: density=${density.density}, fontScale=${density.fontScale}\n" +
                        "• LocalLayoutDirection: $layoutDirection\n" +
                        "• LocalConfiguration: ${configuration.screenWidthDp}dp × ${configuration.screenHeightDp}dp",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Text(
                text = "Material3 经典用法：通过 LocalContentColor 局部隐式下发文字颜色",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colorChoices.forEachIndexed { index, (name, _) ->
                    OutlinedButton(onClick = { selectedColorIndex = index }) {
                        Text(name, fontSize = 12.sp)
                    }
                }
            }

            CompositionLocalProvider(LocalContentColor provides selectedColor) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, selectedColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "当前局部 LocalContentColor：$colorName",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "子树内的 Text 无需显式传 color 参数，自动读取 LocalContentColor.current 生效。",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CompositionLocalProviderSeekPreview() {
    MatrixAndroidTheme {
        CompositionLocalProviderSeekScreen()
    }
}
