package com.xxd.compose.activitys

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.xxd.compose.ui.seek.RememberSeek
import com.xxd.compose.ui.theme.MatrixAndroidTheme

/**
 *    author : xxd
 *    date   : 2024/3/6
 *    desc   : 通用测试
 */
class SecondActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        // 现代做法：一行代码开启全屏边缘到边缘绘制，由 Compose Insets 处理内边距
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MatrixAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        RememberSeek()
                    }
                }
            }
        }
    }

}
















