package com.xxd.compose.ui.effect

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xxd.compose.util.ColorUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/**
 *    author : xxd
 *    date   : 2026/10/20
 *    desc   : 倒计时处理器
 */

// 倒计时冷流
fun countDownFlow(
    totalSeconds: Int,
    periodMillis: Long = 1000L,
): Flow<Int> = flow {
    // 使用 TimeSource.Monotonic 获取一个单调时间源，可以规避 NTP 和改系统时钟的影响
    val mark = TimeSource.Monotonic.markNow()
    // 将毫秒转换为 Duration，统一使用Duration，计算精度高，且方便
    val period = periodMillis.milliseconds
    var targetElapsed = 0.milliseconds


    for (remaining in totalSeconds downTo 0) {
        emit(remaining)
        if (remaining == 0) break

        targetElapsed += period
        val currentElapsed = mark.elapsedNow()
        val delayDuration = targetElapsed - currentElapsed

        // 动态计算本次需要真正 delay 的时长，规避累积误差
        if (delayDuration.isPositive()) {
            delay(delayDuration)
        }
    }
}.conflate() // 等价于 .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    .flowOn(Dispatchers.Default)


// 倒计时管理器：实现 View 级别独立解耦、易于单元测试
class CountdownManager(
    totalSeconds: Int,
    externalScope: CoroutineScope
) {
    // 结合 countDownFlow（具备 TimeSource.Monotonic 单调时间源与误差补偿机制）
    // 通过 stateIn(SharingStarted.Lazily) 转为热流，实现 View 级解耦、后台继续计时、前台无缝恢复
    val countdownState: StateFlow<Int> = countDownFlow(totalSeconds)
        .stateIn(
            scope = externalScope,
            started = SharingStarted.Lazily, // 使用 SharingStarted.Lazily 保证：即使 UI 离开（订阅者变0），后台倒计时依然继续运行
            initialValue = totalSeconds
        )
}


// 倒计时展示文字
@Composable
fun CountDownTextDemo() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ColorUtil.randomColor())
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        val flow = remember { countDownFlow(10) }

        // 用法1：collectAsStateWithLifecycle 可以在生命周期外取消collect,但是每次进入生命周期都会重新开启倒计时
        val state = flow.collectAsStateWithLifecycle(10)
        OutlinedCard {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                text = "倒计时1：${state.value}s",
                fontWeight = FontWeight.Bold
            )
        }

        // 用法2 ：直接使用 State + LaunchedEffect, 不会重新计时，但是在界面处于后台，依然执行
        var countDown by remember { mutableIntStateOf(10) }
        LaunchedEffect(flow) {
            flow.collect {
                countDown = it
            }
        }
        OutlinedCard {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                text = "倒计时2：${countDown}s",
                fontWeight = FontWeight.Bold
            )
        }

        // 用法3：使用 CountdownManager（独立解耦 + countDownFlow高精度单调时钟防漂移 + stateIn(Lazily)热流）
        val scope = rememberCoroutineScope()
        val manager = remember { CountdownManager(10, scope) }
        val hotState = manager.countdownState.collectAsStateWithLifecycle()
        OutlinedCard {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                text = "倒计时3（独立Manager+高精度HotFlow）：${hotState.value}s",
                fontWeight = FontWeight.Bold
            )
        }
    }

}