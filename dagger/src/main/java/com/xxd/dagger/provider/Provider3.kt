package com.xxd.dagger.provider

import dagger.Binds
import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : @Binds：接口映射的性能优化写法
 *              如果要将具体实现映射给接口，推荐使用 @Binds 而不是 @Provides。
 */

interface UserRepo {
    fun getUserName(): String
}

class UserRepoImpl @Inject constructor() : UserRepo {
    override fun getUserName() = "Trump"
}

@Module
class UserModule {
    // @Provides 实现方式（会有多余的方法调用和类生成,注释掉后调用main方法，可以看到ksp文件夹中少了一个生成类）
    @Provides
    fun provideUserRepo(impl: UserRepoImpl): UserRepo = impl
}

@Module
abstract class UserModule2 {
    // 抽象方法：入参是实现类（必须可被 Dagger 提供），返回值是接口
    // 执行 ./gradlew :dagger:kspKotlin 后无多余类生成
    @Binds
    abstract fun bindUserRepo(impl: UserRepoImpl): UserRepo
}

@Component(modules = [UserModule2::class])
interface UserRepoBox{
    fun getUserRepo() : UserRepo
}

fun main() {
    val userRepo = DaggerUserRepoBox.create().getUserRepo()
    println(userRepo.getUserName())
}