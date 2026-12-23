package com.xxd.compose.ui.basic.widget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Material3 各类 Button、IconButton 与 FloatingActionButton 演示
 */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ButtonDemoScreen() {
    var clickCount by remember { mutableIntStateOf(0) }
    var buttonsEnabled by remember { mutableStateOf(true) }
    var liked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 顶部状态反馈条
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "累计点击次数：$clickCount",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enabled", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(checked = buttonsEnabled, onCheckedChange = { buttonsEnabled = it })
            }
        }

        // 1. Material3 五种标准强调级别按钮
        DemoSectionCard(
            title = "1. 5 种标准 Button（按视觉层级由高到低）",
            description = "Button（主操作）> FilledTonalButton > ElevatedButton > OutlinedButton > TextButton（次要操作）。",
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Text("Button")
                }
                FilledTonalButton(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Text("FilledTonal")
                }
                ElevatedButton(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Text("Elevated")
                }
                OutlinedButton(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Text("Outlined")
                }
                TextButton(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Text("TextButton")
                }
            }
        }

        // 2. 自定义外观（图标、圆角、配色、边框、内边距）
        DemoSectionCard(
            title = "2. 自定义样式（shape / colors / border / contentPadding）",
            description = "Button 内部是 RowScope，可直接放置 Icon + Spacer + Text。",
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { clickCount++ },
                    enabled = buttonsEnabled,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00897B),
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text("带图标发送")
                }

                OutlinedButton(
                    onClick = { clickCount++ },
                    enabled = buttonsEnabled,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("自定义红框按钮")
                }
            }
        }

        // 3. 图标按钮系列
        DemoSectionCard(
            title = "3. IconButton 系列（普通 / 填充 / 描边 / 切换态）",
            description = "适合工具栏或紧凑操作区，IconToggleButton 自带 checked 选中切换状态。",
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
                FilledIconButton(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                OutlinedIconButton(onClick = { clickCount++ }, enabled = buttonsEnabled) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
                IconToggleButton(
                    checked = liked,
                    onCheckedChange = { liked = it },
                    enabled = buttonsEnabled,
                ) {
                    Icon(
                        imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (liked) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(if (liked) "已收藏" else "未收藏", style = MaterialTheme.typography.bodySmall)
            }
        }

        // 4. FloatingActionButton 悬浮按钮系列
        DemoSectionCard(
            title = "4. FloatingActionButton（Small / Normal / Large / Extended）",
            description = "用于页面主悬浮操作，ExtendedFloatingActionButton 支持图标+文案并可折叠展开。",
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                SmallFloatingActionButton(onClick = { clickCount++ }) {
                    Icon(Icons.Default.Add, contentDescription = "Small FAB")
                }
                FloatingActionButton(onClick = { clickCount++ }) {
                    Icon(Icons.Default.Edit, contentDescription = "FAB")
                }
                LargeFloatingActionButton(onClick = { clickCount++ }) {
                    Icon(Icons.Default.Add, contentDescription = "Large FAB", modifier = Modifier.size(32.dp))
                }
                ExtendedFloatingActionButton(
                    onClick = { clickCount++ },
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    text = { Text("新建笔记") },
                )
            }
        }
    }
}
