package com.xxd.compose.ui.basic.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Slider 连续/离散滑块与 RangeSlider 区间滑块演示
 */

@Composable
fun SliderDemoScreen() {
    var continuousValue by remember { mutableFloatStateOf(0.4f) }
    var discreteValue by remember { mutableFloatStateOf(20f) }
    var priceRange by remember { mutableStateOf(200f..800f) }
    var finishedHint by remember { mutableStateOf("拖动松手后触发 onValueChangeFinished") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. 连续滑块
        DemoSectionCard(
            title = "1. Slider（连续值 0f..1f）",
            description = "适用于音量、亮度等连续调节；可在 onValueChangeFinished 中再提交网络请求避免频繁触发。",
        ) {
            Text(
                text = "当前进度：${(continuousValue * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Slider(
                value = continuousValue,
                onValueChange = { continuousValue = it },
                onValueChangeFinished = {
                    finishedHint = "松手确认值：${(continuousValue * 100).roundToInt()}%"
                },
            )
            Text(text = finishedHint, style = MaterialTheme.typography.bodySmall)
        }

        // 2. 离散步进滑块
        DemoSectionCard(
            title = "2. Slider（离散步进 steps）",
            description = "steps 表示起点与终点之间额外的刻度点数（不含两端），例如 0..100 步长 20 时 steps = 4。",
        ) {
            Text(
                text = "当前挡位：${discreteValue.roundToInt()}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Slider(
                value = discreteValue,
                onValueChange = { discreteValue = it },
                valueRange = 0f..100f,
                steps = 4, // 刻度：0, 20, 40, 60, 80, 100
            )
        }

        // 3. RangeSlider 双端区间滑块
        DemoSectionCard(
            title = "3. RangeSlider（双滑块区间选择）",
            description = "常用于价格筛选、时间范围过滤等双端点区间选择场景。",
        ) {
            Text(
                text = "价格区间：¥${priceRange.start.roundToInt()} - ¥${priceRange.endInclusive.roundToInt()}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            RangeSlider(
                value = priceRange,
                onValueChange = { priceRange = it },
                valueRange = 0f..1000f,
                steps = 9,
            )
        }
    }
}
