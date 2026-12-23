package com.xxd.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xxd.compose.hilt.HiltGraphs
import com.xxd.compose.hilt.HiltNavRoute
import com.xxd.compose.mvi.MviGraphs
import com.xxd.compose.mvi.MviNavRoute
import com.xxd.compose.navigation.NavigationGraphs
import com.xxd.compose.navigation.NavigationNavRoute
import com.xxd.compose.structure.AppNavigator
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavEntryListScreen
import com.xxd.compose.structure.NavMenuItem
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavigationCommand
import com.xxd.compose.theme.MatrixAndroidTheme
import com.xxd.compose.ui.animate.AnimateGraphRoute
import com.xxd.compose.ui.animate.AnimateGraphs
import com.xxd.compose.ui.basic.BasicGraphRoute
import com.xxd.compose.ui.basic.BasicGraphs
import com.xxd.compose.ui.beginner.BeginnerGraphs
import com.xxd.compose.ui.beginner.BeginnerNavRoute
import com.xxd.compose.ui.component.ComponentGraphRoute
import com.xxd.compose.ui.component.ComponentGraphs
import com.xxd.compose.ui.draw.DrawGraphs
import com.xxd.compose.ui.draw.DrawNavRoute
import com.xxd.compose.ui.effect.EffectGraphs
import com.xxd.compose.ui.effect.EffectNavRoute
import com.xxd.compose.ui.gesture.GestureGraphs
import com.xxd.compose.ui.gesture.GestureNavRoute
import com.xxd.compose.ui.layout.LayoutGraphs
import com.xxd.compose.ui.layout.LayoutNavRoute
import com.xxd.compose.ui.lazy.LazyGraphs
import com.xxd.compose.ui.lazy.LazyNavRoute
import com.xxd.compose.ui.modifier.ModifierGraphs
import com.xxd.compose.ui.modifier.ModifierNavRoute
import com.xxd.compose.ui.scroll.ScrollGraphRoute
import com.xxd.compose.ui.scroll.ScrollGraphs
import com.xxd.compose.ui.seek.SeekGraphs
import com.xxd.compose.ui.seek.SeekNavRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavRoute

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
    addAll(MviGraphs)
    addAll(NavigationGraphs)
    addAll(BasicGraphs)
    addAll(BeginnerGraphs)
    addAll(SeekGraphs)
    addAll(LazyGraphs)
    addAll(LayoutGraphs)
    addAll(DrawGraphs)
    addAll(GestureGraphs)
    addAll(ModifierGraphs)
    addAll(ComponentGraphs)
    addAll(ScrollGraphs)
    addAll(EffectGraphs)
    addAll(AnimateGraphs)
}

// 一级页面入口（对应各个 Graphs；单 Nav 直接进 Nav 页，多 Nav 如 Scroll 先进入二级入口页）
val homeEntries = listOf(
    NavMenuItem("Basic(基础组件)", BasicGraphRoute),
    NavMenuItem("Beginner", BeginnerNavRoute),
    NavMenuItem("Seek", SeekNavRoute),
    NavMenuItem("Layout阶段", LayoutNavRoute),
    NavMenuItem("Draw阶段", DrawNavRoute),
    NavMenuItem("Effect(副作用)", EffectNavRoute),
    NavMenuItem("Modifier", ModifierNavRoute),
    NavMenuItem("Gesture", GestureNavRoute),
    NavMenuItem("Scroll", ScrollGraphRoute),
    NavMenuItem("Lazy", LazyNavRoute),
    NavMenuItem("Hilt", HiltNavRoute),
    NavMenuItem("Navigation", NavigationNavRoute),
    NavMenuItem("MVI", MviNavRoute),
    NavMenuItem("Component(自定义组件)", ComponentGraphRoute),
    NavMenuItem("Animate(动画)", AnimateGraphRoute),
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
                items = homeEntries,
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
    NavEntryListScreen(
        title = "Compose",
        items = items,
        onItemClick = onItemClick,
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MatrixAndroidTheme {
        Greeting()
    }
}
