package com.xxd.compose.mvi

/**
 *    author : xxd
 *    date   : 2026/10/7
 *    desc   : MVI 模式在 Compose 中的核心实现
 */
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/** 1. 状态标记接口：必须是不可变数据类 (data class) */
interface UiState

/** 2. 用户意图标记接口：View -> ViewModel (sealed interface) */
interface UiIntent

/** 3. 单次副作用标记接口：ViewModel -> View (sealed interface) */
interface UiEffect

/**
 * MVI 统一基础 ViewModel
 */
abstract class BaseViewModel<S : UiState, I : UiIntent, E : UiEffect>(
    initialState: S
) : ViewModel() {

    // --- State: 唯一可信数据源 ---
    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    protected val currentState: S
        get() = _uiState.value

    protected fun setState(reducer: S.() -> S) {
        _uiState.update(reducer)
    }

    // --- Effect: 永不挂起的单次副作用管道 （这里是单对单的模式，如果需要广播，即多个View监听同一ViewModel中的Effect，可以考虑使用SharedFlow）---
    private val _effectChannel = Channel<E>(
        capacity = Channel.BUFFERED,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effectFlow: Flow<E> = _effectChannel.receiveAsFlow()

    protected fun sendEffect(effect: E) {
        // trySend 是同步非挂起操作，在 DROP_OLDEST 下永远成功，不阻塞当前协程/线程
        _effectChannel.trySend(effect)
    }

    /**
     * 很多开源 MVI 框架之所以写成 _intentFlow + collect，
     * 初衷是为了支持 Flow 的高级变换操作符（比如针对搜索输入做 debounce(300)、针对连续点击做 conflate()、或者针对分页做 flatMapLatest）。
     */
/*    // --- Intent: View -> ViewModel 意图处理管道 ---
    // 使用 extraBufferCapacity 允许 UI 侧同步调用非挂起派发
    private val _intentFlow = MutableSharedFlow<I>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    init {
        // 在 viewModelScope 内部监听并顺序处理 Intent
        viewModelScope.launch {
            _intentFlow.collect { intent ->
                handleIntent(intent)
            }
        }
    }

    *//** View 调用该方法派发意图：同步非挂起，零心智负担 *//*
    fun sendIntent(intent: I) {
        _intentFlow.tryEmit(intent)
    }*/

    // 不需要 _intentFlow，直接普通方法派发，减少协程挂起，更加轻量
    fun sendIntent(intent: I) {
        handleIntent(intent)
    }

    /** 子类实现具体的 Intent 分发逻辑 */
    protected abstract fun handleIntent(intent: I)
}


/**
 * 安全消费单次副作用：
 * 1. 挂靠在 repeatOnLifecycle(STARTED)，后台自动暂停，回到前台立即消费
 * 2. 消费一次即从 Channel 出队，彻底解决屏幕旋转/重组导致的二次弹窗与重复跳转
 */
@Composable
fun <E : UiEffect> CollectEffect(
    effectFlow: Flow<E>,
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    coroutineContext: CoroutineContext = EmptyCoroutineContext,
    onEffect: suspend (effect: E) -> Unit
) {
    LaunchedEffect(effectFlow, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(minActiveState) {
            withContext(coroutineContext) {
                effectFlow.collect { effect ->
                    onEffect(effect)
                }
            }
        }
    }
}