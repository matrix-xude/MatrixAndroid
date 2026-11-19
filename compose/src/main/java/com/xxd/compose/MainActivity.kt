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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xxd.compose.hilt.HiltDemoRoute
import com.xxd.compose.hilt.HiltGraphs
import com.xxd.compose.navigation.NavigationDemoRoute
import com.xxd.compose.navigation.NavigationGraphs
import com.xxd.compose.structure.AppNavigator
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavigationCommand
import com.xxd.compose.theme.MatrixAndroidTheme
import com.xxd.compose.ui.component.collapsing.CollapsingGraphs
import com.xxd.compose.ui.component.collapsing.NestedScrollDemoRoute
import com.xxd.compose.ui.draw.DrawAPIRoute
import com.xxd.compose.ui.draw.DrawGraphs
import com.xxd.compose.ui.draw.FoldedCardRoute
import com.xxd.compose.ui.draw.MyCustomViewRoute
import com.xxd.compose.ui.effect.CountDownTextDemoRoute
import com.xxd.compose.ui.effect.EffectGraphs
import com.xxd.compose.ui.effect.SideEffectAPIRoute
import com.xxd.compose.ui.gesture.GestureEntranceRoute
import com.xxd.compose.ui.gesture.GestureGraphs
import com.xxd.compose.ui.layout.LayoutAPIRoute
import com.xxd.compose.ui.layout.LayoutGraphs
import com.xxd.compose.ui.layout.MyStaggeredGridLayoutRoute
import com.xxd.compose.ui.lazy.ExpandableLazyColumnRoute
import com.xxd.compose.ui.lazy.LazyGraphs
import com.xxd.compose.ui.modifier.ModifierGraphs
import com.xxd.compose.ui.modifier.TestMyDraggableBadgeRoute
import com.xxd.compose.ui.scroll.ScrollGraphs
import com.xxd.compose.ui.scroll.nested.MySimpleNestScrollRoute
import com.xxd.compose.ui.scroll.nested.ParallaxCoordinatorLayoutRoute
import com.xxd.compose.ui.scroll.refresh.PullToRefreshDemoRoute
import com.xxd.compose.ui.scroll.refresh.PullToRefreshModifierDemoRoute
import com.xxd.compose.ui.seek.RecomposeSeekRoute
import com.xxd.compose.ui.seek.RememberSeekRoute
import com.xxd.compose.ui.seek.SeekGraphs
import com.xxd.compose.ui.seek.SnapShotSeekRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavRoute

data class NavMenuItem(
    val title: String,
    val route: NavRoute,
)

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

private val featureNavGraphs: List<FeatureNavGraph> = buildList {
    addAll(HiltGraphs)
    addAll(NavigationGraphs)
    addAll(SeekGraphs)
    addAll(LazyGraphs)
    addAll(LayoutGraphs)
    addAll(DrawGraphs)
    addAll(GestureGraphs)
    addAll(ModifierGraphs)
    addAll(CollapsingGraphs)
    addAll(ScrollGraphs)
    addAll(EffectGraphs)
}

val list = listOf(
    NavMenuItem("HiltDemo", HiltDemoRoute),
    NavMenuItem("NavigationDemo", NavigationDemoRoute),
    NavMenuItem("RememberSeek", RememberSeekRoute),
    NavMenuItem("SnapShotSeek", SnapShotSeekRoute),
    NavMenuItem("RecomposeSeek", RecomposeSeekRoute),
    NavMenuItem("ExpandableLazyColumn", ExpandableLazyColumnRoute),
    NavMenuItem("LayoutAPI", LayoutAPIRoute),
    NavMenuItem("MyStaggeredGridLayout", MyStaggeredGridLayoutRoute),
    NavMenuItem("DrawAPI", DrawAPIRoute),
    NavMenuItem("MyCustomView", MyCustomViewRoute),
    NavMenuItem("FoldedCard3D", FoldedCardRoute),
    NavMenuItem("GestureEntrance", GestureEntranceRoute),
    NavMenuItem("TestMyDraggableBadge", TestMyDraggableBadgeRoute),
    NavMenuItem("MySimpleNestScroll", MySimpleNestScrollRoute),
    NavMenuItem("ParallaxCoordinatorLayoutSample", ParallaxCoordinatorLayoutRoute),
    NavMenuItem("NestScrollDemoScreen", NestedScrollDemoRoute),
    NavMenuItem("PullToRefreshDemo", PullToRefreshDemoRoute),
    NavMenuItem("PullToRefreshModifierDemo", PullToRefreshModifierDemoRoute),
    NavMenuItem("SideEffectAPIScreen", SideEffectAPIRoute),
    NavMenuItem("CountDownTextDemo", CountDownTextDemoRoute),
)

@Composable
fun Greeting() {
    val navController = rememberNavController()
    val lifecycleOwner = LocalLifecycleOwner.current

    // 集中订阅全局导航指令
    LaunchedEffect(navController, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            AppNavigator.commands.collect { command ->
                when (command) {
                    is NavigationCommand.NavigateTo -> {
                        navController.navigate(command.route) {
                            launchSingleTop = command.singleTop
                            command.popUpToRoute?.let { popUpToRoute ->
                                popUpTo(popUpToRoute) {
                                    inclusive = command.inclusive
                                }
                            }
                        }
                    }

                    NavigationCommand.NavigateUp -> {
                        navController.navigateUp()
                    }

                    is NavigationCommand.PopBackWithResult -> {
                        navController.previousBackStackEntry?.savedStateHandle?.let { handle ->
                            command.results.forEach { (key, value) ->
                                handle[key] = value
                            }
                        }
                        navController.popBackStack()
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = HomeRoute
    ) {
        composable<HomeRoute> {
            HomeScreen(
                items = list,
                onItemClick = { item ->
                    AppNavigator.navigateTo(item.route)
                }
            )
        }
        // 集中注册各模块分散定义的 FeatureNavGraph
        featureNavGraphs.forEach { graph ->
            with(graph) {
                register(navController)
            }
        }
    }
}

@Composable
fun HomeScreen(
    items: List<NavMenuItem>,
    onItemClick: (NavMenuItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(items) { item ->
            CustomText(text = item.title) {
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
