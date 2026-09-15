package com.xxd.compose.ui.effect

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.ui.theme.CustomTheme
import com.xxd.compose.ui.theme.MatrixAndroidTheme

/**
 *    author : xxd
 *    date   : 2026/9/15
 *    desc   : 探寻Composable 中 remember 特性
 */

@Composable
fun RememberSeek() {

    // remember依赖于当前Compose生成的Slot，保存在Slot数组的某个内存中，只要Slot没被清理，每次进来都会从内存中获取
    // Slot 就是该@Composable的生命周期，除非离开了该@Composable，否则一直存在

    var i = remember { 1 } // remember 记录的对象是1，这个1不会变
    var count by remember { mutableIntStateOf(0) } // remember 记录的是 State,具体来说是 SnapshotMutableStateImpl，这个对象不会变，而count是 State中 value值，可能会发生变化

    Text(
        text = "i=${i}, count=${count}",
        fontSize = 25.sp,
        color = CustomTheme.colors.warningColor,
        textAlign = TextAlign.Start,
        modifier = Modifier
            .size(200.dp,300.dp)
            .padding(20.dp)
            .clickable {
                i++
                count++
            })

}

@Preview(showBackground = true)
@Composable
fun RememberSeekTest() {
    MatrixAndroidTheme {
        RememberSeek()
    }
}