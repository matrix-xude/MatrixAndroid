package com.xxd.compose.hilt.basic

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.xxd.compose.hilt.di.LocalRepo
import com.xxd.compose.hilt.di.RemoteRepo
import com.xxd.compose.hilt.di.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BasicHiltViewModel @Inject constructor(
    @LocalRepo private val localRepo: UserRepository,
    @RemoteRepo private val remoteRepo: UserRepository
) : ViewModel() {

    fun getLocalUser(): String = localRepo.getUserName()
    fun getRemoteUser(): String = remoteRepo.getUserName()
}

@Composable
fun HiltBasicDemoScreen(
    viewModel: BasicHiltViewModel = hiltViewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "1. Hilt 基础注入与 @Binds + Qualifier 演示",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "【@LocalRepo 限定符注入】",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(text = viewModel.getLocalUser())

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "【@RemoteRepo 限定符注入】",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(text = viewModel.getRemoteUser())
            }
        }
    }
}
