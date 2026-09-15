package com.xxd.compose.ui.lazy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateBounds
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.common.util.toast.ToastUtil
import com.xxd.compose.data.FakeData
import com.xxd.compose.data.SimpleItem
import com.xxd.compose.ui.theme.CustomTheme
import com.xxd.compose.ui.theme.MatrixAndroidTheme

/**
 *    author : xxd
 *    date   : 2026/9/15
 *    desc   :  一个可以展开、收起的LazyColumn，带有动画
 */

@Composable
fun ExpandableLazyColumn(title: String, list: List<SimpleItem> = emptyList()) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(0.dp)
    ) {
        var isExpanded by remember { mutableStateOf(true) }

        LazyColumn(
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        tint = Color.Red,
                        imageVector = Icons.Default.Home,
                        contentDescription = "",
                        modifier = Modifier.size(25.dp)
                    )
                    Icon(
                        tint = Color.Red,
                        imageVector = Icons.Outlined.Home,
                        contentDescription = "",
                        modifier = Modifier.size(25.dp)
                    )
                    Text(text = title, fontSize = 30.sp, color = MaterialTheme.colorScheme.primary)
                    Icon(
                        tint = Color.Blue,
                        imageVector = if (isExpanded) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = "",
                        modifier = Modifier
                            .size(35.dp)
                            .clickable(onClick = { isExpanded = !isExpanded })
                    )
                }
            }
            if (isExpanded) {
                items(items = list, key = { it.id }) {
                    // 根据 boolean 值执行整个LazyColumn展开/折叠动画
                    SimpleListItem(it, Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
fun SimpleListItem(item: SimpleItem, modifier: Modifier) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp)
            .background(color = Color(0xFFAFFFFF), shape = RoundedCornerShape(10.dp))
            .clickable(onClick = {isExpanded = !isExpanded})
            .padding(5.dp)

    ) {
        Text(text = item.name, fontSize = 20.sp, color = CustomTheme.colors.successColor)

        // 根据 boolean 值执行单个条目展开/折叠动画
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Text(text = item.desc, fontSize = 15.sp, color = CustomTheme.colors.warningColor)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpandableLazyColumnTest() {
    MatrixAndroidTheme {
        ExpandableLazyColumn("动态列表", list = FakeData.fakeSimpleList(20))
    }
}