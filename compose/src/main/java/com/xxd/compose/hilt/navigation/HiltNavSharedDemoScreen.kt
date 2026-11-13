package com.xxd.compose.hilt.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SharedNavViewModel @Inject constructor() : ViewModel() {
    private val _sharedData = MutableStateFlow("Initial Shared Data")
    val sharedData: StateFlow<String> = _sharedData.asStateFlow()

    fun updateData(newData: String) {
        _sharedData.value = newData
    }
}

@Composable
fun HiltNavSharedDemoScreen() {
    val subNavController = rememberNavController()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "4. Navigation 路由嵌套共享 hiltViewModel()",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        NavHost(
            navController = subNavController,
            startDestination = "page_a",
            modifier = Modifier.fillMaxSize()
        ) {
            composable("page_a") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    subNavController.getBackStackEntry("page_a")
                }
                val viewModel: SharedNavViewModel = hiltViewModel(parentEntry)
                SharedPageA(viewModel = viewModel, onNext = { subNavController.navigate("page_b") })
            }
            composable("page_b") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    subNavController.getBackStackEntry("page_a")
                }
                val viewModel: SharedNavViewModel = hiltViewModel(parentEntry)
                SharedPageB(viewModel = viewModel, onBack = { subNavController.popBackStack() })
            }
        }
    }
}

@Composable
fun SharedPageA(viewModel: SharedNavViewModel, onNext: () -> Unit) {
    val data by viewModel.sharedData.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "【Page A】共享数据: $data")
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = data,
                onValueChange = { viewModel.updateData(it) },
                label = { Text("修改共享数据") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text("前往 Page B 验证修改")
            }
        }
    }
}

@Composable
fun SharedPageB(viewModel: SharedNavViewModel, onBack: () -> Unit) {
    val data by viewModel.sharedData.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "【Page B】共享数据: $data")
            OutlinedTextField(
                value = data,
                onValueChange = { viewModel.updateData(it) },
                label = { Text("修改共享数据") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("返回 Page A")
            }
        }
    }
}
