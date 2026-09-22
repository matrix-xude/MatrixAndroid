package com.xxd.compose.activitys

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.xxd.compose.ui.layout.MyStaggeredGridLayoutTest
import com.xxd.compose.ui.seek.SeekRecomposeScreen
import com.xxd.compose.ui.theme.MatrixAndroidTheme

/**
 *    author : xxd
 *    date   : 2026/9/20
 *    desc   : 专门测试 compose 中自己写的瀑布流
 */
class StaggeredGridActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MatrixAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MyStaggeredGridLayoutTest(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}