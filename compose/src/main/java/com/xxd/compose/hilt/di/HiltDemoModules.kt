package com.xxd.compose.hilt.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Qualifier
import javax.inject.Singleton

// ==========================================
// 1. Qualifiers 与 接口定义
// ==========================================

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class LocalRepo

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RemoteRepo

interface UserRepository {
    fun getUserName(): String
}

class LocalUserRepository @Inject constructor() : UserRepository {
    override fun getUserName(): String = "Local User (Offline Cache)"
}

class RemoteUserRepository @Inject constructor() : UserRepository {
    override fun getUserName(): String = "Remote User (Cloud Sync)"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @LocalRepo
    @Singleton
    abstract fun bindLocalUserRepository(impl: LocalUserRepository): UserRepository

    @Binds
    @RemoteRepo
    @Singleton
    abstract fun bindRemoteUserRepository(impl: RemoteUserRepository): UserRepository
}

// ==========================================
// 2. 作用域生命周期测试管理器
// ==========================================

@Singleton
class SingletonManager @Inject constructor() {
    val instanceId: Int = System.identityHashCode(this)
}

@ActivityRetainedScoped
class ActivityRetainedManager @Inject constructor() {
    val instanceId: Int = System.identityHashCode(this)
}

@ViewModelScoped
class ViewModelScopedManager @Inject constructor() {
    val instanceId: Int = System.identityHashCode(this)
}

class UnscopedManager @Inject constructor() {
    val instanceId: Int = System.identityHashCode(this)
}

// ==========================================
// 3. EntryPoint 显式入口支持
// ==========================================

@Singleton
class AnalyticsLogger @Inject constructor() {
    fun log(tag: String, message: String): String = "[$tag] $message (Logger ID: ${System.identityHashCode(this)})"
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface CustomHiltEntryPoint {
    fun getAnalyticsLogger(): AnalyticsLogger
}

// ==========================================
// 4. 辅助注入 Repository
// ==========================================

@Singleton
class ItemDetailRepository @Inject constructor() {
    fun fetchDetail(id: String): String = "Detail data for Item #$id (Fetched via Hilt Repository)"
}
