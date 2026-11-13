package com.xxd.compose.hilt

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.xxd.compose.hilt.assist.HiltAssistedDemoScreen
import com.xxd.compose.hilt.basic.HiltBasicDemoScreen
import com.xxd.compose.hilt.entrypoint.HiltEntryPointDemoScreen
import com.xxd.compose.hilt.navigation.HiltNavSharedDemoScreen
import com.xxd.compose.hilt.scoped.HiltScopeDemoScreen
import com.xxd.compose.hilt.viewmodel.HiltViewModelDemoScreen

data class HiltMenuItem(
    val title: String,
    val description: String,
    val route: String
)

val hiltDemoMenuList = listOf(
    HiltMenuItem("1. Hilt 基础注入与 @Binds", "展示构造注入、@Binds 及 Qualifier 限定符映射", "hilt_basic"),
    HiltMenuItem("2. @HiltViewModel 与 StateFlow", "展示 Compose 中的 hiltViewModel() 及数据响应流", "hilt_viewmodel"),
    HiltMenuItem("3. 作用域生命周期对比", "比较 Singleton / ViewModelScoped / 无作用域 ID", "hilt_scoped"),
    HiltMenuItem("4. Navigation 路由共享 ViewModel", "在 Compose NavBackStack 间共享同一 ViewModel", "hilt_nav_shared"),
    HiltMenuItem("5. @EntryPoint 显式注入", "非 Hilt 管理类中通过 EntryPointAccessors 提取依赖", "hilt_entrypoint"),
    HiltMenuItem("6. @AssistedInject 动态参数注入", "展示为 Hilt ViewModel 动态传递运行时参数", "hilt_assisted")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiltDemoScreen(
    onBackToMain: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "hilt_menu"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentRoute) {
                            "hilt_basic" -> "Hilt 基础注入"
                            "hilt_viewmodel" -> "HiltViewModel"
                            "hilt_scoped" -> "作用域生命周期"
                            "hilt_nav_shared" -> "Navigation 共享 VM"
                            "hilt_entrypoint" -> "EntryPoint 显式注入"
                            "hilt_assisted" -> "AssistedInject 辅助注入"
                            else -> "Hilt Compose Demos"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentRoute == "hilt_menu") {
                                onBackToMain()
                            } else {
                                navController.popBackStack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "hilt_menu",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("hilt_menu") {
                HiltDemoMenuListScreen(
                    onItemClick = { route -> navController.navigate(route) }
                )
            }
            composable("hilt_basic") {
                HiltBasicDemoScreen()
            }
            composable("hilt_viewmodel") {
                HiltViewModelDemoScreen()
            }
            composable("hilt_scoped") {
                HiltScopeDemoScreen()
            }
            composable("hilt_nav_shared") {
                HiltNavSharedDemoScreen()
            }
            composable("hilt_entrypoint") {
                HiltEntryPointDemoScreen()
            }
            composable("hilt_assisted") {
                HiltAssistedDemoScreen()
            }
        }
    }
}

@Composable
fun HiltDemoMenuListScreen(
    onItemClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(hiltDemoMenuList) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onItemClick(item.route) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
