package com.xxd.matrixandroid.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

class HiltSampleService @Inject constructor() {
    fun getInfo(): String = "Hilt DI is successfully initialized!"
}

@Module
@InstallIn(SingletonComponent::class)
object HiltSampleModule {

    @Provides
    @Singleton
    fun provideSampleMessage(): String {
        return "Hello from Hilt Dependency Injection!"
    }
}
