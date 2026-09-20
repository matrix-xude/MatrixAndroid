package com.xxd.compose.ui.state

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotApplyResult
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 *    author : xxd
 *    date   : 2026/9/17
 *    desc   : 探寻 Jetpack Compose 的 Snapshot（快照机制）
 *
 *  ========================================================================================
 *  【Snapshot 快照机制核心概念解析】
 *
 *  1. MVCC 多版本并发控制 (Multi-Version Concurrency Control)：
 *     Compose 的状态管理（如 `mutableStateOf`、`SnapshotStateList` 等）底层完全依赖 Snapshot 系统。
 *     Snapshot 类似于数据库事务或 Git 分支，允许在特定的快照上下文中读取状态的“历史/冻结版本”，
 *     或者在隔离的快照中修改状态，而不影响全局主分支，直到显式提交 (apply)。
 *
 *  2. 只读快照 (ReadOnly Snapshot)：
 *     - 通过 `Snapshot.takeSnapshot(readObserver)` 创建。
 *     - 捕获创建时刻所有 State 对象的冻结快照版本。
 *     - 只能读取，不能修改（在只读快照内部尝试修改 State 会抛出 IllegalStateException）。
 *     - 在 `snapshot.enter { ... }` 作用域内读取任何 State，都会触发 `readObserver` 回调。
 *
 *  3. 可变快照 (Mutable Snapshot)：
 *     - 通过 `Snapshot.takeMutableSnapshot(readObserver, writeObserver)` 创建。
 *     - 允许在 `snapshot.enter { ... }` 作用域内修改 State。
 *     - **状态隔离**：在调用 `snapshot.apply()` 之前，快照内部对 State 的修改对全局/其他快照完全不可见。
 *     - **提交合并**：调用 `apply()` 时将修改合并回主版本。如果在此期间主版本已被其他快照更改过，
 *       则有可能返回 `SnapshotApplyResult.Failure` 冲突失败。
 *
 *  4. 资源释放 (dispose) - 【极重要注意事项】：
 *     - 每一个通过 `takeSnapshot` 或 `takeMutableSnapshot` 创建的快照对象，必须在用完后显式调用 `snapshot.dispose()`！
 *     - **若未调用 dispose()**：Compose 底层会一直保留该快照所持有的状态记录版本链，导致**严重内存泄漏**，
 *       并使后续的状态读取变慢，甚至引发不可预测的状态异常。
 *
 *  5. 自动管理 API (`withMutableSnapshot` / `observe`)：
 *     - Compose 提供了高阶函数自动封装了 `enter`、`apply` 以及在 `finally` 块中调用 `dispose`。
 *     - 生产代码中推荐优先使用高阶 API 来避免忘记 dispose。
 *  ========================================================================================
 */
class SnapShotDemo {

    /**
     * 1. 探寻只读快照 (Take ReadOnly Snapshot)
     *
     * 演示核心 API：
     * - `Snapshot.takeSnapshot { readObserver }`
     * - `snapshot.enter { ... }`
     * - `snapshot.dispose()`
     *
     * 核心含义与注意事项：
     * - 只读快照抓取创建这一刻的“快照点”。即使全局 State 随后被更改，快照内部读到的依然是旧值。
     * - 在只读快照内部写 State 会抛出 `IllegalStateException`。
     * - 离开使用后必须 `dispose()`。
     */
    fun testReadOnlySnapshot(): String {
        val sb = StringBuilder()
        sb.appendLine("=== 1. 测试只读快照 (ReadOnly Snapshot) ===")

        // 创建一个普通的可变 State
        val nameState = mutableStateOf("Android")
        sb.appendLine("初始状态: nameState = '${nameState.value}'")

        // 1. 创建只读快照，并传入读监听器 (readObserver)
        // 观察者会在 enter 块内部读取任何 State 对象时被回调，用于追踪状态依赖
        val snapshot = Snapshot.takeSnapshot { readState ->
            sb.appendLine("  [ReadObserver 触发] 监听到读取 State: $readState")
        }

        try {
            // 在全局作用域修改 State 的值（快照创建之后）
            nameState.value = "Compose"
            sb.appendLine("全局作用域修改后: nameState = '${nameState.value}'")

            // 2. 使用 snapshot.enter 切换到该只读快照的上下文环境 (执行这一步后，才替换了当前Snapshot 为 snapshot，才会有挂载 snapshot 下的监听)
            snapshot.enter {
                // 读取 nameState：依然读取到快照创建时刻的旧值 ("Android")，不受后续全局修改影响！
                sb.appendLine("  [snapshot.enter 内部] 读取 nameState = '${nameState.value}' (读到的是快照冻结值)")

                // 注意事项：在只读快照内部企图修改 State，会引发异常
                try {
                    sb.appendLine("  [snapshot.enter 内部] 尝试修改 nameState...")
                    nameState.value = "ModifiedInSnapshot"
                } catch (e: Exception) {
                    sb.appendLine("  [捕获异常] 只读快照内禁止写入: ${e.javaClass.simpleName} - ${e.message}")
                }
            }

            sb.appendLine("离开 enter 后，全局作用域 nameState 依然为: '${nameState.value}'")

        } finally {
            // 3. 极其重要：必须调用 dispose() 释放快照资源
            snapshot.dispose()
            sb.appendLine("只读快照已显式调用 snapshot.dispose()")
        }

        // 验证 dispose 后再次 enter 的行为
        // 节点 1（"Android"）虽然被标记为“可被 GC 回收”，但全局状态 GC 还没有立刻触发，该节点依然物理存在于内存链表中。
        // 这也正印证了：已 dispose() 的快照绝对不应该被再次 enter 使用。
        try {
            snapshot.enter {
                sb.appendLine("  [Dispose 后 enter] 尝试读取 nameState = '${nameState.value}'")
            }
        } catch (e: Exception) {
            sb.appendLine("Dispose 后尝试再次 enter 会抛出异常: ${e.javaClass.simpleName}")
        }

        return sb.toString()
    }

    /**
     * 2. 探寻可变快照 (Take Mutable Snapshot) 与 隔离提交 (Apply)
     *
     * 演示核心 API：
     * - `Snapshot.takeMutableSnapshot(readObserver, writeObserver)`
     * - `mutableSnapshot.enter { ... }`
     * - `mutableSnapshot.apply()`
     * - `mutableSnapshot.dispose()`
     *
     * 核心含义与注意事项：
     * - 可变快照提供隔离的“沙盒环境”。在沙盒内对 State 的修改在调用 `apply()` 之前对外部不可见。
     * - `writeObserver` 在快照内写入 State 时触发；`readObserver` 在读取 State 时触发。
     * - `apply()` 成功后，沙盒内修改的增量才会提交并同步给全局状态。
     */
    fun testMutableSnapshot(): String {
        val sb = StringBuilder()
        sb.appendLine("=== 2. 测试可变快照 (Mutable Snapshot) 与 状态隔离 ===")

        val countState = mutableStateOf(0)
        sb.appendLine("初始全局状态: countState = ${countState.value}")

        // 1. 创建可变快照，提供读/写观察者
        val mutableSnapshot = Snapshot.takeMutableSnapshot(
            readObserver = { readState ->
                sb.appendLine("  [ReadObserver] 读操作: $readState")
            },
            writeObserver = { writtenState ->
                sb.appendLine("  [WriteObserver] 写操作: $writtenState")
            }
        )

        try {
            // 2. 进入快照内部修改 State
            mutableSnapshot.enter {
                sb.appendLine("  [Snapshot 沙盒内] 将 countState 从 ${countState.value} 改为 100")
                countState.value = 100
                sb.appendLine("  [Snapshot 沙盒内] 当前 countState = ${countState.value}")
            }

            // 在未调用 apply() 提交前，全局环境看不到沙盒内的修改
            sb.appendLine("在未 apply() 之前，全局 countState = ${countState.value} (隔离机制：外部保持原值)")

            // 3. 提交沙盒内的修改到全局
            val result = mutableSnapshot.apply()
            sb.appendLine("调用 mutableSnapshot.apply() 结果: $result")

            // apply() 成功后，修改正式对全局生效
            sb.appendLine("在 apply() 成功后，全局 countState = ${countState.value}")

        } finally {
            // 4. 必须显式释放资源
            mutableSnapshot.dispose()
            sb.appendLine("可变快照已 dispose()")
        }

        return sb.toString()
    }

    /**
     * 3. 探寻并发冲突与提交失败 (Snapshot Conflict & Apply Result)
     *
     * 核心含义与注意事项：
     * - 当多个可变快照基于“同一个基础版本”并行修改“同一个 State”，先 `apply()` 的快照会成功更新全局版本。
     * - 后 `apply()` 的快照因为其基准版本已过期，且产生了竞态修改，其 `apply()` 会返回 `SnapshotApplyResult.Failure`。
     */
    fun testSnapshotConflict(): String {
        val sb = StringBuilder()
        sb.appendLine("=== 3. 测试快照并发冲突 (Snapshot Conflict) ===")

        val scoreState = mutableStateOf(10)
        sb.appendLine("初始全局状态: scoreState = ${scoreState.value}")

        // 基于相同时刻的基础版本，创建两个独立的并发可变快照 A 和 B
        val snapshotA = Snapshot.takeMutableSnapshot()
        val snapshotB = Snapshot.takeMutableSnapshot()

        try {
            // 快照 A 将 scoreState 改为 20
            snapshotA.enter {
                scoreState.value = 20
                sb.appendLine("  [快照 A 沙盒] 修改 scoreState = ${scoreState.value}")
            }

            // 快照 B 将 scoreState 改为 30
            snapshotB.enter {
                scoreState.value = 30
                sb.appendLine("  [快照 B 沙盒] 修改 scoreState = ${scoreState.value}")
            }

            sb.appendLine("快照 A 率先调用 apply()...")
            val resultA = snapshotA.apply()
            sb.appendLine("  快照 A apply 结果: $resultA, 当前全局 scoreState = ${scoreState.value}")

            sb.appendLine("快照 B 随后调用 apply()...")
            val resultB = snapshotB.apply()
            sb.appendLine("  快照 B apply 结果: $resultB (因版本冲突提交失败!)")
            sb.appendLine("  最终全局 scoreState 依然保持为: ${scoreState.value}")

            if (resultB is SnapshotApplyResult.Failure) {
                sb.appendLine("  [冲突原因说明] SnapshotB 修改的状态基于已过期的版本，故被提交拒绝。")
            }

        } finally {
            snapshotA.dispose()
            snapshotB.dispose()
            sb.appendLine("快照 A 和 B 均已 dispose()")
        }

        return sb.toString()
    }

    /**
     * 4. 探寻全局写入观察者 (Global Write Observer) 与 应用观察者 (Apply Observer)
     *
     * 演示核心 API：
     * - `Snapshot.registerGlobalWriteObserver { ... }`
     * - `Snapshot.registerApplyObserver { set, snapshot -> ... }`
     * - `Snapshot.sendApplyNotifications()`
     *
     * 核心含义与注意事项：
     * - Compose UI 重组引擎就是利用这些观察者机制来捕获哪些 State 发生了改变，从而精准触发对应的 Composable 重组。
     * - 观察者注册后会返回 `ObserverHandle`，不需要时必须调用 `handle.dispose()` 反注册，防止内存泄漏。
     */
    fun testGlobalObservers(): String {
        val sb = StringBuilder()
        sb.appendLine("=== 4. 测试全局观察者 (Global Write & Apply Observers) ===")

        val ageState = mutableStateOf(18)

        // 1. 注册全局写入观察者：任意 State 被写入/修改时触发
        val globalWriteHandle = Snapshot.registerGlobalWriteObserver { writtenState ->
            sb.appendLine("  [GlobalWriteObserver 收到通知] 监听到状态被写入: $writtenState")
        }

        // 2. 注册 Apply 观察者：任意快照应用提交成功时触发，给出被改变的 State 集合
        val applyHandle = Snapshot.registerApplyObserver { changedStates, snapshot ->
            sb.appendLine("  [ApplyObserver 收到通知] 快照 $snapshot 提交成功，涉及变更状态数: ${changedStates.size}")
        }

        try {
            sb.appendLine("全局直接修改 ageState = 19:")
            ageState.value = 19

            // 在全局直接修改 State 时，通知可能在后台积累；调用 sendApplyNotifications 会强制派发通知
            sb.appendLine("手动调用 Snapshot.sendApplyNotifications() 刷出通知:")
            Snapshot.sendApplyNotifications()

            sb.appendLine("\n使用 withMutableSnapshot 修改 ageState = 20:")
            Snapshot.withMutableSnapshot {
                ageState.value = 20
            }

        } finally {
            // 取消注册观察者（非常关键，避免监听器泄漏）
            globalWriteHandle.dispose()
            applyHandle.dispose()
            sb.appendLine("全局观察者 ObserverHandle 已调用 dispose() 取消注册")
        }

        return sb.toString()
    }

    /**
     * 5. 探寻 Compose 推荐的高阶便捷 API
     *
     * 演示核心 API：
     * - `Snapshot.withMutableSnapshot { ... }`
     * - `Snapshot.observe(readObserver, writeObserver) { ... }`
     *
     * 核心含义：
     * - `withMutableSnapshot`: 内部自动处理创建可变快照、enter 执行、apply 提交以及在 try-finally 中 dispose。
     * - `observe`: 临时为当前代码块绑定读/写观察者，代码块执行完毕后自动恢复先前的观察者配置。
     */
    fun testConvenienceApis(): String {
        val sb = StringBuilder()
        sb.appendLine("=== 5. 测试高阶便捷 API (withMutableSnapshot & observe) ===")

        val titleState = mutableStateOf("Version-1")

        // 1. withMutableSnapshot 自动管理可变快照生命周期
        val returnValue = Snapshot.withMutableSnapshot {
            titleState.value = "Version-2"
            "Block 内部返回值: titleState已更新为 ${titleState.value}"
        }
        sb.appendLine("withMutableSnapshot 自动提交结束:")
        sb.appendLine("  返回值: '$returnValue'")
        sb.appendLine("  全局 titleState = '${titleState.value}'")

        // 2. observe 简洁地监听指定代码块内部的读写
        sb.appendLine("\n执行 Snapshot.observe {}：")
        Snapshot.observe(
            readObserver = { sb.appendLine("  [observe-Read] 读取了状态: $it") },
            writeObserver = { sb.appendLine("  [observe-Write] 写入了状态: $it") }
        ) {
            sb.appendLine("  [observe 块内部] 读取当前 titleState = '${titleState.value}'")
            titleState.value = "Version-3"
        }
        sb.appendLine("observe 代码块执行结束，全局 titleState = '${titleState.value}'")

        return sb.toString()
    }
}

/**
 * 方便在 App 界面或 Compose Preview 中可视化操作和验证 SnapShot 机制的 UI 界面
 */
@Composable
fun SnapShotDemoScreen() {
    val demo = remember { SnapShotDemo() }
    var logText by remember { mutableStateOf("点击下方按钮运行 SnapShot 快照机制测试代码...") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Compose Snapshot 快照机制探寻",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 日志展示区
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E1E1E)
            )
        ) {
            Text(
                text = logText,
                color = Color(0xFF00FF66),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(scrollState)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))

        // 操作按钮区
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { logText = demo.testReadOnlySnapshot() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("1.只读快照", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { logText = demo.testMutableSnapshot() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("2.可变快照", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { logText = demo.testSnapshotConflict() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("3.并发冲突", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { logText = demo.testGlobalObservers() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("4.全局观察者", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { logText = demo.testConvenienceApis() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("5.高阶 API", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val sb = StringBuilder()
                        sb.append(demo.testReadOnlySnapshot()).append("\n")
                        sb.append(demo.testMutableSnapshot()).append("\n")
                        sb.append(demo.testSnapshotConflict()).append("\n")
                        sb.append(demo.testGlobalObservers()).append("\n")
                        sb.append(demo.testConvenienceApis())
                        logText = sb.toString()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("运行全部测试", fontSize = 12.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SnapShotDemoScreenPreview() {
    Surface(modifier = Modifier.fillMaxSize()) {
        SnapShotDemoScreen()
    }
}
