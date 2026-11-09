# 复合工程 build-logic

## Gradle 的多层类加载器体系
Gradle 运行时有着非常严格的层次划分。插件要生效，承载插件的 ClassLoader 必须在脚本执行前就准备就绪：
```plantuml
[Gradle 运行时核心 ClassLoader]
             ▲
             │
[Included Builds / 组合构建 ClassLoader]  <-- build-logic 处于这一层！
             ▲
             │
[Root Project & 子模块构建脚本 ClassLoader]  <-- 主工程的所有 module 在这一层！
```

## build-logic 中的 Plugin
为什么 build-logic 不需要发布 Maven，但是在主工程中可以直接引用 build-logic 的 Plugin？
在主工程的 settings.gradle.kts 中，配置了：

```kotlin
includeBuild("build-logic") // 复合构建（Composite Build）
```
+ 优先编译：Gradle 启动的第一阶段，会把 build-logic 当作一个完全独立的工程优先编译。
+ 直接注入 Plugin Registry：gradlePlugin { ... id = "matrix.android.module" } 声明了插件元数据。 Gradle 的 pluginManagement 会直接建立内存映射：当主工程查找 matrix.android.module 时，发现来自 includeBuild("build-logic")，直接把编译好的 .class 路径桥接进主工程脚本的 Classpath，完全跳过 Maven 解析阶段。

## `kotlin-dsl`
kotlin-dsl 是 Gradle 专门为开发 Gradle 插件与构建逻辑提供的官方内置元插件。
1. 自动引入 Gradle 核心 API 与 Kotlin 运行时
   ○ 等效于自动添加了 dependencies { compileOnly(gradleApi()); compileOnly(gradleKotlinDsl()) }。
   ○ 你无需手动配置 Gradle 相关依赖，直接就能继承 DefaultTask、调用 Property<T>、使用 Project。
2. 生成类型安全的类型访问器（Type-Safe Model Accessors）
   ○ 自动扫描项目中的任务、扩展属性、依赖配置，生成类型安全的扩展函数，让你的 .gradle.kts 能享受到 IDE 补全与静态检查（例如 tasks.register<MyTask>("foo")、java { ... }）。
3. 配置特定编译器选项以保证 Gradle 运行时兼容
   ○ 启用了 sam-with-receiver 等针对 Gradle 闭包和 Lambda 的 Kotlin 编译器插件。
   ○ 锁定了编译级别与 Gradle 运行时 JVM 的兼容配置。
4. 自动应用 java-gradle-plugin 插件
   ○ 启用插件开发所需的功能（如自动生成 META-INF/gradle-plugins/*.properties 文件，用于映射插件 ID）。

如果不使用`kotlin-dsl`，需要手动添加（缺少部分DSL补齐功能）：
```kotlin
plugins {
    kotlin("jvm") // 使用你在 toml 中声明的普通 Kotlin 版本
    `java-gradle-plugin`
}

dependencies {
    compileOnly(gradleApi())
}
```