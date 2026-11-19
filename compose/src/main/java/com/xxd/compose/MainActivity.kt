package com.xxd.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xxd.compose.data.FakeData
import com.xxd.compose.hilt.HiltDemoScreen
import com.xxd.compose.navigation.NavigationDemoScreen
import com.xxd.compose.theme.MatrixAndroidTheme
import com.xxd.compose.ui.draw.DrawAPIDemoScreen
import com.xxd.compose.ui.draw.FoldedCardDemoScreen
import com.xxd.compose.ui.draw.MyCustomViewPreview
import com.xxd.compose.ui.effect.CountDownTextDemo
import com.xxd.compose.ui.effect.SideEffectAPIScreen
import com.xxd.compose.ui.gesture.GestureEntrance
import com.xxd.compose.ui.layout.LayoutAPIDemoScreen
import com.xxd.compose.ui.layout.MyStaggeredGridLayoutTest
import com.xxd.compose.ui.lazy.ExpandableLazyColumn
import com.xxd.compose.ui.scroll.nested.ParallaxCoordinatorLayoutSample
import com.xxd.compose.ui.modifier.TestMyDraggableBadge
import com.xxd.compose.ui.component.collapsing.NestedScrollDemoScreen
import com.xxd.compose.ui.scroll.refresh.PullToRefreshModifierDemo
import com.xxd.compose.ui.scroll.refresh.PullToRefreshDemo
import com.xxd.compose.ui.scroll.nested.MySimpleNestScroll
import com.xxd.compose.ui.seek.RecomposeSeekScreen
import com.xxd.compose.ui.seek.RememberSeek
import com.xxd.compose.ui.seek.SnapShotDemoScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 现代做法：一行代码开启全屏边缘到边缘绘制，由 Compose Insets 处理内边距
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MatrixAndroidTheme {
                Box(
                    modifier = Modifier
                        .padding()
                        .background(color = MaterialTheme.colorScheme.background)
                        .navigationBarsPadding()  // 消耗掉底部导航栏的高度（不处理状态栏高度，让页面内部自己决定是否消耗状态栏高度）
                ) {
                    Greeting()
                }
            }
        }
    }

}

val list = listOf(
    "HiltDemo",
    "NavigationDemo",
    "RememberSeek",
    "SnapShotSeek",
    "RecomposeSeek",
    "ExpandableLazyColumn",
    "LayoutAPI",
    "MyStaggeredGridLayout",
    "DrawAPI",
    "MyCustomView",
    "FoldedCard3D",
    "GestureEntrance",
    "TestMyDraggableBadge",
    "MySimpleNestScroll",
    "ParallaxCoordinatorLayoutSample",
    "NestScrollDemoScreen",
    "PullToRefreshDemo",
    "PullToRefreshModifierDemo",
    "SideEffectAPIScreen",
    "CountDownTextDemo",
)

@Composable
fun Greeting() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                items = list,
                onItemClick = { route ->
                    navController.navigate(route)
                }
            )
        }
        composable("RememberSeek") {
            RememberSeek()
        }
        composable("SnapShotSeek") {
            SnapShotDemoScreen()
        }
        composable("RecomposeSeek") {
            RecomposeSeekScreen()
        }
        composable("ExpandableLazyColumn") {
            ExpandableLazyColumn(title = "展开测试", list = FakeData.fakeSimpleList(20))
        }
        composable("LayoutAPI") {
            LayoutAPIDemoScreen()
        }
        composable("MyStaggeredGridLayout") {
            MyStaggeredGridLayoutTest()
        }
        composable("DrawAPI") {
            DrawAPIDemoScreen()
        }
        composable("MyCustomView") {
            MyCustomViewPreview()
        }
        composable("FoldedCard3D") {
            FoldedCardDemoScreen()
        }
        composable("GestureEntrance") {
            GestureEntrance()
        }
        composable("TestMyDraggableBadge") {
            TestMyDraggableBadge()
        }
        composable("MySimpleNestScroll") {
            MySimpleNestScroll()
        }
        composable("ParallaxCoordinatorLayoutSample") {
            ParallaxCoordinatorLayoutSample()
        }
        composable("NestScrollDemoScreen") {
            NestedScrollDemoScreen()
        }
        composable("PullToRefreshDemo") {
            PullToRefreshDemo()
        }
        composable("PullToRefreshModifierDemo") {
            PullToRefreshModifierDemo()
        }
        composable("SideEffectAPIScreen") {
            SideEffectAPIScreen()
        }
        composable("CountDownTextDemo") {
            CountDownTextDemo()
        }
        composable("NavigationDemo") {
            NavigationDemoScreen()
        }
        composable("HiltDemo") {
            HiltDemoScreen(onBackToMain = { navController.popBackStack() })
        }
    }
}

@Composable
fun HomeScreen(
    items: List<String>,
    onItemClick: (String) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(items) { item ->
            CustomText(text = item) {
                onItemClick(item)
            }
        }
    }
}

@Composable
private fun CustomText(text: String, block: () -> Unit) {
    Text(
        modifier = Modifier.custom(block),
        color = Color.Black,
        text = text,
    )
}

private fun Modifier.custom(block: () -> Unit) =
    this
        .padding(top = 10.dp, start = 10.dp)
        .clickable(onClick = block)
        .clip(RoundedCornerShape(CornerSize(50)))
        .background(Color.Cyan)
        .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp)

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MatrixAndroidTheme {
        Greeting()
    }
}
