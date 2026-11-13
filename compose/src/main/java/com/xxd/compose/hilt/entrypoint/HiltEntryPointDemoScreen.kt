package com.xxd.compose.hilt.entrypoint

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xxd.compose.hilt.di.CustomHiltEntryPoint
import dagger.hilt.android.EntryPointAccessors

@Composable
fun HiltEntryPointDemoScreen() {
    val context = LocalContext.current.applicationContext
    var logText by remember { mutableStateOf("点击按钮尝试显式获取 @EntryPoint 依赖") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "5. @EntryPoint 非 Hilt 直接管理对象的依赖注入",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = logText)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val entryPoint = EntryPointAccessors.fromApplication(
                            context,
                            CustomHiltEntryPoint::class.java
                        )
                        val logger = entryPoint.getAnalyticsLogger()
                        logText = logger.log("EntryPointDemo", "成功通过 EntryPointAccessors 获取依赖服务！")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("获取 EntryPoint 依赖并日志处理")
                }
            }
        }
    }
}
