package com.xxd.compose.ui.basic.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Material3 TextField、OutlinedTextField 与无样式 BasicTextField 演示
 */

@Composable
fun TextFieldDemoScreen() {
    val focusManager = LocalFocusManager.current

    var filledText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var submitHint by remember { mutableStateOf("") }

    // 简单邮箱校验：非空且不含 '@' 时展示错误态
    val isEmailError = emailText.isNotEmpty() && !emailText.contains("@")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. TextField（Filled 填充风格）
        DemoSectionCard(
            title = "1. TextField（Material3 填充输入框）",
            description = "演示 label、placeholder、prefix、suffix、trailingIcon 清除按钮与字数限制。",
        ) {
            TextField(
                value = filledText,
                onValueChange = { if (it.length <= 20) filledText = it },
                label = { Text("昵称") },
                placeholder = { Text("请输入不超过 20 字的昵称") },
                prefix = { Text("@") },
                trailingIcon = {
                    if (filledText.isNotEmpty()) {
                        IconButton(onClick = { filledText = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "清除")
                        }
                    }
                },
                supportingText = { Text("${filledText.length} / 20") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // 2. OutlinedTextField（描边风格 + 校验错误态）
        DemoSectionCard(
            title = "2. OutlinedTextField（描边输入框 + isError 校验）",
            description = "带 leadingIcon、supportingText 错误提示与 KeyboardOptions（Email / Done）。",
        ) {
            OutlinedTextField(
                value = emailText,
                onValueChange = { emailText = it },
                label = { Text("邮箱地址") },
                placeholder = { Text("example@domain.com") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                isError = isEmailError,
                supportingText = {
                    if (isEmailError) {
                        Text("邮箱格式不正确，必须包含 @")
                    } else {
                        Text("用于接收通知邮件")
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        submitHint = "提交邮箱：$emailText"
                        focusManager.clearFocus()
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            if (submitHint.isNotEmpty()) {
                Text(
                    text = submitHint,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // 3. 密码输入框（PasswordVisualTransformation）
        DemoSectionCard(
            title = "3. 密码输入框（VisualTransformation 切换可见性）",
            description = "通过 visualTransformation 控制明文/密文切换，配合 trailingIcon 眼睛图标。",
        ) {
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("密码") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "切换密码可见性",
                        )
                    }
                },
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // 4. BasicTextField（完全自定义紧凑搜索框）
        DemoSectionCard(
            title = "4. BasicTextField（无默认内边距，适合高度定制搜索栏）",
            description = "TextField/OutlinedTextField 内置最小高度 56.dp；需要紧凑自定义外观时可使用 BasicTextField + decorationBox。",
        ) {
            BasicTextField(
                value = searchText,
                onValueChange = { searchText = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(24.dp),
                            )
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchText.isEmpty()) {
                                Text(
                                    text = "自定义胶囊搜索框...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            innerTextField()
                        }
                    }
                },
            )
        }
    }
}
