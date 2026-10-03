package com.xxd.compose.ui.basic

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.R
import com.xxd.compose.data.FakeData
import com.xxd.compose.ui.theme.CustomTheme
import com.xxd.compose.ui.theme.LocalCustomColors
import com.xxd.compose.ui.theme.MatrixAndroidTheme

/**
 *    author : xxd
 *    date   : 2024/1/30
 *    desc   : 类似于Android传统ViewGroup的基础组件
 */

/**
 * Row 是横向排列，x轴方向
 */
@Composable
fun RowSimple(nameList: List<String>) {
    Row(
        // Compose 官方直接提供了支持同时设置固定间距和对齐方向的重载函数
        horizontalArrangement = Arrangement.spacedBy(10.dp , alignment = Alignment.End),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(tint = Color.Red, painter = painterResource(id = R.drawable.compose_facebook), contentDescription = "")
        nameList.forEach {
            Text(text = it)
        }
    }
}

/**
 * Column 是纵向排列，y轴方向
 */
@Composable
fun ColumnSimple(nameList: List<String>) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Top) {
        nameList.forEach {
            Text(text = it, color = LocalCustomColors.current.warningColor, modifier = Modifier.padding(5.dp))
        }
    }
}

/**
 * Box 是相对排列
 */
@Composable
fun BoxSimple() {
    Box(
        modifier = Modifier
            .background(Color(0x222222FF), RoundedCornerShape(8.dp))
            .padding(10.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Icon(
            // Alignment.TopStart 把 Icon 固定到 Box 的左上角
            modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp),
            tint = Color.Red, painter = painterResource(id = R.drawable.ic_check_white_48dp), contentDescription = "",
        )
        Text(modifier = Modifier.padding(start = 10.dp, top = 60.dp),text = "高大上", color = CustomTheme.colors.successColor)
        Text(text = "牛逼大了", color = CustomTheme.colors.warningColor, fontSize = 28.sp)
    }
}

@Composable
fun UseBoxWithConstraints() {
    BoxWithConstraints {
        Log.d("xxd2", "minWidth=$minWidth,maxWidth=$maxWidth,minHeight=$minHeight,maxHeight=$maxHeight")
        if (maxWidth > 300.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_info_outline_white_48dp),
                    contentDescription = "",
                    tint = Color.Cyan
                )
                Text(text = "高端大气上档次", modifier = Modifier.padding(start = 10.dp))
            }
        } else {
            Column(horizontalAlignment = Alignment.Start) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_info_outline_white_48dp),
                    contentDescription = "",
                    tint = Color.Red
                )
                Text(text = "高端大气上档次", modifier = Modifier.padding(top = 10.dp))
            }
        }
    }
}

/**
 * 使用自定义的 LocalCustomColors
 */
@Composable
fun LocalCustomColors() {
    // 方式 1：通过自定义对象访问（推荐，最优雅，类似 MaterialTheme.colorScheme）
    val successColor = CustomTheme.colors.successColor
    val brandAccent = CustomTheme.colors.brandAccent

    // 方式 2：直接通过 LocalCustomColors.current 访问
    val warningColor = LocalCustomColors.current.warningColor

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "提交成功",
            color = successColor
        )
        Text(
            text = "品牌高亮标志",
            color = brandAccent
        )
        Text(
            text = "警告：请注意操作",
            color = warningColor
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RowTest() {
    val shotStrList = FakeData.fakeShotStrList(3)
    MatrixAndroidTheme {
        RowSimple(nameList = shotStrList)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    showBackground = true,
    showSystemUi = true // 开启系统状态栏渲染
)
@Composable
fun ColumnTest() {
    val shotStrList = FakeData.fakeShotStrList(11)
    MatrixAndroidTheme {
        ColumnSimple(nameList = shotStrList)
    }
}

@Preview(showBackground = true)
@Composable
fun BoxTest() {
    MatrixAndroidTheme {
        BoxSimple()
    }
}

@Preview(showBackground = true)
@Composable
fun UseBoxWithConstraintsTest() {
    MatrixAndroidTheme {
        Box(modifier = Modifier.width(280.dp)) {
            UseBoxWithConstraints()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LocalCustomColorsTest() {
    MatrixAndroidTheme {
        LocalCustomColors()
    }
}
















