package com.xxd.compose.ui.basic.input

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Checkbox、TriStateCheckbox、RadioButton 与 Switch 选择控件演示
 */

@Composable
fun SelectionDemoScreen() {
    // 1. 三态全选示例数据
    val subChecked = remember { mutableStateListOf(true, false, true) }
    val subLabels = remember { listOf("推送通知", "邮件提醒", "短信提醒") }
    // 根据子项状态推导父级三态：全选 / 全不选 / 半选（Indeterminate）
    val parentState = when {
        subChecked.all { it } -> ToggleableState.On
        subChecked.none { it } -> ToggleableState.Off
        else -> ToggleableState.Indeterminate
    }

    // 2. 单选分组
    val radioOptions = remember { listOf("跟随系统", "浅色主题", "深色主题") }
    var selectedRadio by remember { mutableStateOf(radioOptions.first()) }

    // 3. Switch 开关
    var normalSwitch by remember { mutableStateOf(true) }
    var iconSwitch by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Checkbox & TriStateCheckbox
        DemoSectionCard(
            title = "1. Checkbox & TriStateCheckbox（全选 / 半选联动）",
            description = "TriStateCheckbox 支持 On / Off / Indeterminate 三种状态，适合父子节点多选场景。",
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val target = parentState != ToggleableState.On
                        for (i in subChecked.indices) subChecked[i] = target
                    },
            ) {
                TriStateCheckbox(
                    state = parentState,
                    onClick = {
                        val target = parentState != ToggleableState.On
                        for (i in subChecked.indices) subChecked[i] = target
                    },
                )
                Text("全选通知方式", style = MaterialTheme.typography.titleSmall)
            }

            Column(modifier = Modifier.padding(start = 24.dp)) {
                subLabels.forEachIndexed { index, label ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { subChecked[index] = !subChecked[index] },
                    ) {
                        Checkbox(
                            checked = subChecked[index],
                            onCheckedChange = { subChecked[index] = it },
                        )
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // 2. RadioButton 单选分组
        DemoSectionCard(
            title = "2. RadioButton（单选分组 + selectableGroup 无障碍语义）",
            description = "将一整行用 Modifier.selectable(..., role = Role.RadioButton) 包裹，可扩大点击热区并优化无障碍体验。",
        ) {
            Column(modifier = Modifier.selectableGroup()) {
                radioOptions.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (option == selectedRadio),
                                onClick = { selectedRadio = option },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // 点击事件交给整行 selectable 统一处理，此处 onClick 传 null
                        RadioButton(
                            selected = (option == selectedRadio),
                            onClick = null,
                        )
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                    }
                }
            }
            Text(
                text = "当前选中：$selectedRadio",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        // 3. Switch 开关
        DemoSectionCard(
            title = "3. Switch（标准开关 & 自定义 thumbContent 图标）",
            description = "Material3 Switch 支持通过 thumbContent 在滑块圆点内部嵌入状态图标。",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("标准 Switch（${if (normalSwitch) "开" else "关"}）")
                Switch(
                    checked = normalSwitch,
                    onCheckedChange = { normalSwitch = it },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("带图标 Switch（${if (iconSwitch) "开" else "关"}）")
                Switch(
                    checked = iconSwitch,
                    onCheckedChange = { iconSwitch = it },
                    thumbContent = {
                        Icon(
                            imageVector = if (iconSwitch) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    },
                )
            }
        }
    }
}
