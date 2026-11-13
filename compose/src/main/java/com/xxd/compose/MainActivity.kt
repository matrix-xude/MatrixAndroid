package com.xxd.compose

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.xxd.compose.activitys.FirstActivity
import com.xxd.compose.activitys.SecondActivity
import com.xxd.compose.activitys.ThirdActivity
import com.xxd.compose.data.FakeData
import com.xxd.compose.navigation.NavigationDemoScreen
import com.xxd.compose.ui.draw.DrawAPIDemoScreen
import com.xxd.compose.ui.draw.FoldedCardDemoScreen
import com.xxd.compose.ui.draw.MyCustomViewPreview
import com.xxd.compose.ui.effect.CountDownTextDemo
import com.xxd.compose.ui.effect.SideEffectAPIScreen
import com.xxd.compose.ui.layout.LayoutAPIDemoScreen
import com.xxd.compose.ui.layout.MyStaggeredGridLayoutTest
import com.xxd.compose.ui.lazy.ExpandableLazyColumn
import com.xxd.compose.ui.modifier.GestureEntrance
import com.xxd.compose.ui.modifier.MySimpleNestScroll
import com.xxd.compose.ui.modifier.ParallaxCoordinatorLayoutSample
import com.xxd.compose.ui.modifier.TestMyDraggableBadge
import com.xxd.compose.ui.modifier.nest.NestScrollDemoScreen
import com.xxd.compose.ui.modifier.nest.PullToRefreshModifierDemo
import com.xxd.compose.ui.modifier.nest.PullToRefreshNestScrollDemoScreen
import com.xxd.compose.ui.seek.RecomposeSeekScreen
import com.xxd.compose.ui.seek.RememberSeek
import com.xxd.compose.ui.seek.SnapShotDemoScreen
import com.xxd.compose.ui.theme.MatrixAndroidTheme
import com.xxd.compose.hilt.HiltDemoScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 现代做法：一行代码开启全屏边缘到边缘绘制，由 Compose Insets 处理内边距
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MatrixAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // A surface container using the 'background' color from the theme
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Greeting()
                    }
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
    "PullToRefreshNestScrollDemoScreen",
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
            MyStaggeredGridLayoutTest(modifier = Modifier)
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
            NestScrollDemoScreen()
        }
        composable("PullToRefreshNestScrollDemoScreen") {
            PullToRefreshNestScrollDemoScreen()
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
        item {
            CustomText(text = "First Activity") {
                context.startActivity(Intent(context, FirstActivity::class.java))
            }
        }
        item {
            CustomText(text = "Second Activity") {
                context.startActivity(Intent(context, SecondActivity::class.java))
            }
        }
        item {
            CustomText(text = "Third Activity") {
                context.startActivity(Intent(context, ThirdActivity::class.java))
            }
        }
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
