plugins {
    id("matrix.android.module")
    id("matrix.android.common")
    id("matrix.android.router")
    id("com.xxd.gradle.plugin") version "1.0.0"
}

myConfig{
    inputPath.set("config.json")
    // 这样可以返回到上级目录
//    inputPath.set("../config.json")
}

android {
    defaultConfig {
        // AndroidCommonPlugin中自动配置applicationId,这里再赋值即可覆写
//        applicationId = "com.xxd.view3"
    }

}

dependencies {
    implementation(libs.photoview)
}

/**
 * 编写 Task 主要有三种常见方式：基础 Ad-hoc Task、基于已有类型配置的 Task 以及 自定义强类型 Task 类。
 */

// 1. 基础 Ad-hoc Task
tasks.register("my-hello"){
    group = "custom" // 显式指定分组，方便在面板中查找
    description = "演示的task"

    // 把逻辑直接写在包体里,哪怕不运行该任务，逻辑也会被无条件执行：
    //无论你在命令行运行 ./gradlew help、./gradlew assemble 还是触发 Android Studio 的 Project Sync，只要 Gradle 解析到该模块的 build.gradle，包体里的代码就会立即运行
    println("写在task非闭包中的print")

    doFirst {
        println("Task 即将开始...")
    }

    doLast { // doLast 闭包会调用后才执行，写在外部同步时就会运行）
        println("$description, Hello from Kotlin DSL!")
    }
}

// 2. 基于已有类型配置的 Task
tasks.register<Delete>("my-clean") {
    group = "custom"
    description = "自己写的清理build目录的任务"

    delete(project.layout.buildDirectory)
}

// 3. 自定义强类型 Task 类
abstract class CustomTask : DefaultTask() {
    @get:Input
    abstract val greeting: Property<String>

    @TaskAction
    fun execute() {
        println("${greeting.get()} from CustomTask!")
    }
}

tasks.register<CustomTask>("greet") {
    group = "custom"
    description = "自定义强类型 Task 类"

    greeting.set("Hello World") // 这里可以赋值
}
