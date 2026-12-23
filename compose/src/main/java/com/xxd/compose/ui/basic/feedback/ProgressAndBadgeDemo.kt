package com.xxd.compose.ui.basic.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : LinearProgressIndicator、CircularProgressIndicator 与 BadgedBox / Badge 演示
 */

@Composable
fun ProgressAndBadgeDemoScreen() {
    var progress by remember { mutableFloatStateOf(0.6f) }
    var unreadCount by remember { mutableIntStateOf(5) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. 确定进度指示器（Determinate）
        DemoSectionCard(
            title = "1. 确定进度（Linear / CircularProgressIndicator）",
            description = "Material3 推荐使用 progress = { value } lambda 重载，避免每帧触发外层重组。",
        ) {
            Text(
                text = "当前进度：${(progress * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Slider(
                value = progress,
                onValueChange = { progress = it },
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(48.dp),
                )
                CircularProgressIndicator(
                    progress = { progress },
                    strokeWidth = 6.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp),
                )
            }
        }

        // 2. 不确定加载动画（Indeterminate）
        DemoSectionCard(
            title = "2. 不确定加载态（Indeterminate）",
            description = "不传 progress 参数即可展示无限循环加载动画，适用于未知耗时的网络请求。",
        ) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(36.dp))
            }
        }

        // 3. BadgedBox + Badge 角标
        DemoSectionCard(
            title = "3. BadgedBox & Badge（小红点 / 数字角标）",
            description = "Badge() 无内容时显示小红点；传入 Text 后自动扩展为胶囊数字角标。",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 小红点模式
                BadgedBox(badge = { Badge() }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "通知",
                        modifier = Modifier.size(28.dp),
                    )
                }

                // 数字角标模式（count > 0 才显示）
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge {
                                Text(if (unreadCount > 99) "99+" else "$unreadCount")
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "邮件",
                        modifier = Modifier.size(28.dp),
                    )
                }

                // 固定 99+ 演示
                BadgedBox(badge = { Badge { Text("99+") } }) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "购物车",
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { unreadCount++ }) {
                    Text("未读 +1")
                }
                OutlinedButton(onClick = { unreadCount = 0 }) {
                    Text("清空未读")
                }
            }
        }
    }
}
