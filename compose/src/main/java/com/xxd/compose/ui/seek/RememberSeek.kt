package com.xxd.compose.ui.seek

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.ui.theme.CustomTheme
import com.xxd.compose.ui.theme.MatrixAndroidTheme
import com.xxd.compose.util.ColorUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 *    author : xxd
 *    date   : 2026/9/15
 *    desc   : 探寻Composable 中 remember 特性及各种 remember 函数使用详解
 */

/**
 * 演示 Compose 中各种 remember 函数的用法与场景说明
 */
@Composable
fun RememberSeek() {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Compose Remember 特性与各种函数详解",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 基础原理与无参 remember
        BasicRememberDemo()

        // 1. 带 key 的 remember
        KeyedRememberDemo()

        // 2. rememberSaveable (跨配置变更/进程恢复)
        RememberSaveableDemo()

        // 3. rememberUpdatedState (捕获最新状态，防止闭包陈旧值)
        RememberUpdatedStateDemo()

        // 4. derivedStateOf + remember (派生状态与重组优化)
        DerivedStateOfDemo()

        // 5. rememberCoroutineScope (绑定 UI 生命周期的协程作用域)
        RememberCoroutineScopeDemo()

        // 6. 内置状态 remember 范式 (如 rememberScrollState)
        BuiltInRememberStateDemo()
    }
}

/**
 * 原理说明与基础 remember
 *
 * 原理说明：
 * - remember 依赖于当前 Compose 生成的 Slot，保存在 Slot 数组的某个内存中，只要 Slot 没被清理，每次进来都会从内存中获取。
 * - Slot 就是该 @Composable 的生命周期，除非离开了该 @Composable，否则一直存在。
 */
@Composable
private fun BasicRememberDemo() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "0. 基础 remember 原理",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // remember依赖于当前Compose生成的Slot，保存在Slot数组的某个内存中，只要Slot没被清理，每次进来都会从内存中获取
            // Slot 就是该@Composable的生命周期，除非离开了该@Composable，否则一直存在

            var i = remember { 1 } // remember 记录的对象是1，这个1不会变
            var count by remember { mutableIntStateOf(0) } // remember 记录的是 State,具体来说是 SnapshotMutableStateImpl，这个对象不会变，而count是 State中 value值，可能会发生变化

            Text(
                text = "常数 i (非State): $i\n状态 count (MutableState): $count",
                fontSize = 14.sp,
                color = CustomTheme.colors.warningColor,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
                    .clickable {
                        i++ // i 虽然改变了变量值，但重组时仍会从 remember 槽位拿到初始缓存值 1
                        count++ // count 改变了 State 的 value，会触发重组并正常更新显示
                    }
            )
            Text(
                text = "点击上方区域：i++ 不会使UI刷新也不变值；count++ 会改变State内部value并触发重组。",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * 1. remember(key1, key2, ...) 带 Key 依赖项的 remember
 *
 * 场景：只有当 key 发生变化（equals 比较变动）时，才会重新计算/重新创建对象，否则直接复用 Slot 中的缓存。
 */
@Composable
private fun KeyedRememberDemo() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "1. remember(key) - 按条件重新计算",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            var userId by remember { mutableIntStateOf(1001) }
            var unassociatedCount by remember { mutableIntStateOf(0) }

            // 只有 userId 发生改变时，对应的 formattedInfo 才会重新计算
            val formattedInfo = remember(userId) {
                "User#$userId 的数据 (生成时间戳: ${System.currentTimeMillis() % 10000})"
            }

            Text(text = formattedInfo, fontSize = 14.sp)
            Text(
                text = "无关重组计数器: $unassociatedCount",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { userId++ }) {
                    Text("改变 Key (userId++)")
                }
                Button(onClick = { unassociatedCount++ }) {
                    Text("触发无关重组")
                }
            }
        }
    }
}

/**
 * 自定义数据类，用于演示 rememberSaveable 结合 Saver 的情况
 */
private data class UserProfile(val name: String, val age: Int)

/**
 * 2. rememberSaveable 跨配置变更与进程恢复
 *
 * 场景：在 Activity 旋转、屏幕尺寸变化或后台系统杀死进程恢复时保持状态。
 * 原理：默认使用 SaveableStateRegistry，支持 Bundle 可存储的数据（如 Int, String 等）。复杂对象可通过 Custom Saver 存储。
 */
@Composable
private fun RememberSaveableDemo() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "2. rememberSaveable - 旋转/进程恢复保持状态",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 基础基本类型 saveable
            var textInput by rememberSaveable { mutableStateOf("") }

            // 复杂数据类型使用 listSaver 自定义 Saver
            val userProfileSaver = listSaver<UserProfile, Any>(
                save = { listOf(it.name, it.age) },
                restore = { UserProfile(it[0] as String, it[1] as Int) }
            )
            var profile by rememberSaveable(stateSaver = userProfileSaver) {
                mutableStateOf(UserProfile("Alice", 25))
            }

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("旋转屏幕后内容不会丢失") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "复杂类型保存: ${profile.name}, 年龄: ${profile.age}", fontSize = 14.sp)
            Button(
                onClick = { profile = UserProfile(profile.name, profile.age + 1) },
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text("增加年龄 (Saveable对象)")
            }
        }
    }
}

/**
 * 3. rememberUpdatedState 捕获最新状态
 *
 * 场景：在 LaunchedEffect、DisposableEffect 或高阶回调等长生命周期的闭包中，
 * 如果引用了某个会随重组发生改变的值，但又不希望重启 Effect 时，使用 rememberUpdatedState 来确保闭包内读取的是最新值。
 */
@Composable
private fun RememberUpdatedStateDemo() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "3. rememberUpdatedState - 避免闭包捕获旧值",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            var count by remember { mutableIntStateOf(0) }
            // 保持对最新 count 的引用
            val latestCount by rememberUpdatedState(count)

            var effectLog by remember { mutableStateOf("等待效应启动...") }

            // Effect 仅启动一次（Unit 作为 key），但后台轮询时能通过 latestCount 读取到最新更新的 count
            LaunchedEffect(Unit) {
                while (true) {
                    delay(2.seconds)
                    effectLog = "LaunchedEffect 轮询(不重启): 读取到的 latestCount = $latestCount"
                    Log.d("RememberSeek", effectLog)
                }
            }

            Text(text = "当前实际 Count: $count", fontSize = 14.sp)
            Text(
                text = effectLog,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { count++ }) {
                Text("增加 Count (无需重启Effect)")
            }
        }
    }
}

/**
 * 4. derivedStateOf + remember 派生状态与降低频繁重组
 *
 * 场景：当某个状态（如 Scroll Offset、输入框文本）变化非常频繁，但我们只关心它的派生判断结果（如 scrollOffset > 100px），
 * 使用 derivedStateOf 可以使仅在该派生结果（Boolean / Int 结论）改变时才触发依赖方的重组，大大优化性能。
 */
@Composable
private fun DerivedStateOfDemo() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "4. derivedStateOf - 派生状态与性能优化",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            var countA by remember { mutableIntStateOf(0) }
            var countB by remember { mutableIntStateOf(0) }

            // 派生状态：只有当 countA + countB > 5 的布尔值结果发生变化时，才会引发依赖此状态的重组
            val isSumGreaterThanFive by remember {
                derivedStateOf { (countA + countB) > 5 }
            }

            Text(text = "Count A: $countA, Count B: $countB", fontSize = 14.sp)
            Text(
                text = "派生结果 (Sum > 5): $isSumGreaterThanFive",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSumGreaterThanFive) Color(0xFF2E7D32) else Color.Red
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { countA++ }) { Text("A + 1") }
                Button(onClick = { countB++ }) { Text("B + 1") }
            }
        }
    }
}

/**
 * 5. rememberCoroutineScope 绑定 UI 生命周期的协程作用域
 *
 * 场景：在 Compose UI 交互回调（如 onClick）中启动协程。
 * 特点：返回与当前 Composable 节点生命周期绑定的 CoroutineScope，当 Composable 离开 Composition 树时，该 Scope 会自动取消其中的协程。
 */
@Composable
private fun RememberCoroutineScopeDemo() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "5. rememberCoroutineScope - 交互回调启动协程",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 获取绑定当前生命周期的 CoroutineScope
            val scope = rememberCoroutineScope()
            var statusText by remember { mutableStateOf("未触发") }

            Text(text = "协程执行状态: $statusText", fontSize = 14.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                scope.launch {
                    statusText = "协程已启动，模拟耗时任务..."
                    delay(1500.milliseconds)
                    statusText = "任务完成！(时间: ${System.currentTimeMillis() % 10000})"
                }
            }) {
                Text("点击在 Scope 中 launch 协程")
            }
        }
    }
}

/**
 * 6. 常见的内置 rememberXxx 范式
 *
 * 场景：Compose 中用来提升和持有系统各种 UI 状态的助手函数（如 ScrollState、LazyListState、DrawerState 等）。
 * 内部实现本质上就是 rememberSaveable { ScrollState(...) } 等组合。
 */
@Composable
private fun BuiltInRememberStateDemo() {
    // 示例：rememberScrollState 内置了 rememberSaveable + ScrollState.Saver
    // 绑定到下方独立的内部可滚动 Column 中，用于实时观察其滚动位置变化
    val demoScrollState = rememberScrollState()
    val scrollOffset by remember {
        derivedStateOf { demoScrollState.value }
    }
    val canScrollForward by remember {
        derivedStateOf { demoScrollState.canScrollForward }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "6. 内置 rememberXxx 范式",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "常见内置 remember 函数示例:\n" +
                        "• rememberScrollState() / rememberLazyListState()\n" +
                        "• rememberPagerState() / rememberDrawerState()\n\n" +
                        "绑定下方内部可滚动区域实时检测：\n" +
                        "• 当前 offset: $scrollOffset px\n" +
                        "• 是否还能继续向下滚动 (canScrollForward): $canScrollForward",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 将 demoScrollState 实际绑定到一个具有固定高度的可滚动容器上
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .verticalScroll(demoScrollState)
                    .padding(8.dp)
            ) {
                repeat(8) { index ->
                    Text(
                        text = "滚动容器内部 Item #$index (请上下滑动此框)",
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RememberSeekTest() {
    MatrixAndroidTheme {
        RememberSeek()
    }
}
