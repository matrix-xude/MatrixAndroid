package com.xxd.compose.hilt.assist

import android.app.Activity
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xxd.compose.hilt.di.ItemDetailRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.components.ActivityComponent

class DynamicDetailViewModel @AssistedInject constructor(
    private val repository: ItemDetailRepository,
    @Assisted val itemId: String
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(itemId: String): DynamicDetailViewModel
    }

    @Suppress("UNCHECKED_CAST")
    companion object {
        fun provideFactory(
            assistedFactory: Factory,
            itemId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return assistedFactory.create(itemId) as T
            }
        }
    }

    fun getDetail(): String = repository.fetchDetail(itemId)
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface AssistedViewModelEntryPoint {
    fun getDynamicDetailViewModelFactory(): DynamicDetailViewModel.Factory
}

@Composable
fun HiltAssistedDemoScreen() {
    var inputId by remember { mutableStateOf("10086") }
    var currentId by remember { mutableStateOf("10086") }

    val context = LocalContext.current
    val activity = context as? Activity

    val assistedFactory = remember(activity) {
        activity?.let {
            EntryPointAccessors.fromActivity(
                it,
                AssistedViewModelEntryPoint::class.java
            ).getDynamicDetailViewModelFactory()
        }
    }

    val detailViewModel: DynamicDetailViewModel? = if (assistedFactory != null) {
        viewModel(
            key = currentId,
            factory = DynamicDetailViewModel.provideFactory(assistedFactory, currentId)
        )
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "6. @AssistedInject 动态运行时参数注入",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = inputId,
                    onValueChange = { inputId = it },
                    label = { Text("输入动态 Item ID") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { currentId = inputId },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("以 ID=$inputId 触发辅助注入加载")
                }

                Spacer(modifier = Modifier.height(16.dp))

                val resultText = detailViewModel?.getDetail() ?: "未找到 Activity 宿主环境"
                Text(
                    text = "【参数响应结果】:\n$resultText",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
