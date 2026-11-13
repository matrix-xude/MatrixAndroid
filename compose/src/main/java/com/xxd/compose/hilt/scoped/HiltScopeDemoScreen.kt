package com.xxd.compose.hilt.scoped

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.xxd.compose.hilt.di.ActivityRetainedManager
import com.xxd.compose.hilt.di.SingletonManager
import com.xxd.compose.hilt.di.UnscopedManager
import com.xxd.compose.hilt.di.ViewModelScopedManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ScopeTestViewModel @Inject constructor(
    val singletonManager: SingletonManager,
    val activityRetainedManager: ActivityRetainedManager,
    val viewModelScopedManager: ViewModelScopedManager,
    val unscopedManager1: UnscopedManager,
    val unscopedManager2: UnscopedManager
) : ViewModel()

@Composable
fun HiltScopeDemoScreen(
    viewModel: ScopeTestViewModel = hiltViewModel()
) {
    var recomposeCount by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "3. Hilt 作用域生命周期对比测试",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "【@Singleton 实例 ID】: ${viewModel.singletonManager.instanceId}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "【@ActivityRetainedScoped 实例 ID】: ${viewModel.activityRetainedManager.instanceId}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "【@ViewModelScoped 实例 ID】: ${viewModel.viewModelScopedManager.instanceId}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "【无作用域 实例 1 ID】: ${viewModel.unscopedManager1.instanceId}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "【无作用域 实例 2 ID】: ${viewModel.unscopedManager2.instanceId}")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "重构触发计数: $recomposeCount (观察示例 ID 是否保持稳定)")

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { recomposeCount++ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("触发重构 Recompose")
                }
            }
        }
    }
}
