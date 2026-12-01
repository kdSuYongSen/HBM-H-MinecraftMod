
plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

// ===== HBM: Space 移植工作区 =====
//
// 从 HBM: Space（X5645_H261）移植过来的代码在 src/spacePort/java，**不参与 build**：
// 这一簇要整体编译通过才有意义，中途放进 src/main/java 会让 ./gradlew build 一直红着。
// 编译检查用 tools/compile_spaceport.sh（普通 javac + 主 source set 的类路径），
// 整个阶段通过并跑通之后再整体挪进 src/main/java。
//
// 需要一个任务把类路径导出来给脚本用（见 Tools.kt 风格的 printSpaceClasspath）。

// ===== 产物命名 =====
//
// 需求：./gradlew build 的最终产物固定叫 HBM-H_Forge_1.0.0_MCNX.jar（名字可调）。
//
// GTNHGradle 自带的 customArchiveBaseName 只能改「基础名」，产物仍会带上版本号
// （HBM-H_Forge_1.0.0_MCNX-0.2.0-main.10+xxx.jar），达不到「固定文件名」的效果，
// 所以这里直接改 archiveFileName。
//
// 名字来自 gradle.properties 的 artifactFileName；留空就回退到插件默认的
// <modId>-<版本号>.jar，不影响原有行为。
// 允许写成 "xxx" 或 "xxx.jar" 两种形式（结尾的 .jar 会被去掉，不会出现双后缀）。
//
// 只改这四个已知的 Jar 任务，其它任务（以及发布到 maven 的坐标）保持不变：
//   reobfJar   → 最终产物，唯一不带后缀
//   jar        → -dev-preshadow 中间产物（插件给它的 classifier 就是 dev-preshadow）
//   shadowJar  → -dev 中间产物（插件给它的 classifier 是 dev）
//   sourcesJar → 源码包
val artifactFileName = providers.gradleProperty("artifactFileName").orNull?.trim().orEmpty()
    .removeSuffix(".jar")

if (artifactFileName.isNotEmpty()) {
    // 最终产物（reobf 之后，直接丢进 mods/ 用的就是这个）。
    //
    // 注意：reobfJar 的类型是 RFG 的 ReobfuscatedJar，它继承的是旧版
    // org.gradle.jvm.tasks.Jar，不是 org.gradle.api.tasks.bundling.Jar，
    // 所以不能用 tasks.named<Jar>("reobfJar")（Gradle 会报「不是给定类型的子类」），
    // 要用共同的父类 AbstractArchiveTask。
    tasks.named<org.gradle.api.tasks.bundling.AbstractArchiveTask>("reobfJar") {
        archiveFileName.set("$artifactFileName.jar")
    }

    // 中间产物与源码包：沿用插件原本的 classifier 后缀，避免和最终产物重名。
    // （插件给 jar 任务的是 dev-preshadow、给 shadowJar 的是 dev。）
    tasks.named<Jar>("jar") {
        archiveFileName.set("$artifactFileName-dev-preshadow.jar")
    }
    tasks.named<Jar>("shadowJar") {
        archiveFileName.set("$artifactFileName-dev.jar")
    }
    tasks.named<Jar>("sourcesJar") {
        archiveFileName.set("$artifactFileName-sources.jar")
    }
}

// 内嵌 CoreTweaks / Neodymium 的多个 Mixin 配置需要在 MANIFEST 的 MixinConfigs 里一并注册，
// 否则 Mixin 引擎只会加载 mixins.hbmhashup.json，第三方组件的注入不会生效。
//
// 这里在【配置阶段】声明式追加，而不是用 doFirst 在执行阶段"抢跑"：
//   * GTNH 约定插件（ToolchainModule#apply）在 apply 时就注册了
//     tasks.named("jar", Jar).configure { ... MixinConfigs = "mixins.<modid>.json" ... }；
//   * 脚本体里的 configure 动作注册在它之后，任务实现化时先执行插件的动作、再执行我们的，
//     所以这里读到 attributes["MixinConfigs"] 时默认值已经就位（不再需要 ?: 兜底硬编码）；
//   * 值在配置阶段就确定，对配置缓存（--configuration-cache）友好，也不依赖执行顺序。
//
// 每个块里的列表都用字面量内联，不捕获脚本成员，避免配置缓存序列化失败。
tasks.named<Jar>("jar") {
    val existing = manifest.attributes["MixinConfigs"] as? String ?: "mixins.hbmhashup.json"
    val combined = (
        existing.split(",") + listOf(
            "coretweaks.mixin.json",
            "coretweaks-init.mixin.json",
            "coretweaks-preinit.mixin.json",
            "neodymium.mixin.json",
            "neodymium-init.mixin.json",
            "mixins.hbmhashup.nei.json",
        )
    ).map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(",")
    manifest.attributes["MixinConfigs"] = combined
    // 本模组自己的访问转换器（META-INF/hbmhashup_at.cfg）：Space 移植的生物渲染要读写 MC 私有字段
    manifest.attributes["FMLAT"] = "hbmhashup_at.cfg"
}

// shadowJar 会重新打包 MANIFEST（并把 jar 的 manifest 继承过来），这里显式写一份最终值，
// 免得依赖"继承发生在什么时候、谁覆盖谁"。同理，未继承到默认值时就按约定兜底。
tasks.named<Jar>("shadowJar") {
    val existing = manifest.attributes["MixinConfigs"] as? String ?: "mixins.hbmhashup.json"
    val combined = (
        existing.split(",") + listOf(
            "coretweaks.mixin.json",
            "coretweaks-init.mixin.json",
            "coretweaks-preinit.mixin.json",
            "neodymium.mixin.json",
            "neodymium-init.mixin.json",
            "mixins.hbmhashup.nei.json",
        )
    ).map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(",")
    manifest.attributes["MixinConfigs"] = combined
    // 本模组自己的访问转换器（META-INF/hbmhashup_at.cfg）：Space 移植的生物渲染要读写 MC 私有字段
    manifest.attributes["FMLAT"] = "hbmhashup_at.cfg"
}

// 把主 source set 的编译类路径导出成文件，供 tools/compile_spaceport.sh 调用 javac 时使用。
// （移植中的代码不参与 build，只在独立 javac 调用里检查。）
tasks.register("printSpaceClasspath") {
    val cp = sourceSets.main.get().compileClasspath
    val out = layout.buildDirectory.file("spaceport-classpath.txt")
    val classesDir = sourceSets.main.get().output.classesDirs
    doLast {
        val entries = cp.files.map { it.absolutePath } + classesDir.files.map { it.absolutePath }
        out.get().asFile.writeText(entries.joinToString(System.getProperty("path.separator")))
        logger.lifecycle("类路径已写入 " + out.get().asFile.absolutePath + "（" + entries.size + " 项）")
    }
}
java {
    toolchain {
        // 如果命令行传了 -PjavaVersion=25，就用 25；否则兜底为项目默认版本
        val targetVersion = project.findProperty("javaVersion")?.toString()?.toIntOrNull() ?: 25
        languageVersion.set(JavaLanguageVersion.of(targetVersion))
    }
}

// FML 1.7.10 读不了 joml 1.10.8 根目录的 module-info.class（GTNHLib 0.11.48 要求的版本），
// 客户端会直接 LoaderException 起不来；而 FPLib 的 DepLoader 每次启动按 sha512 校验，
// 会把手工处理过的 jar 重新下载回来。所以跑客户端前统一"消毒"一次（详见 tools/sanitize_fplib_libs.py）。
val sanitizeFplibLibs by tasks.registering(Exec::class) {
    group = "hbmhashup"
    description = "去掉 run/client/falsepattern 下 jar 的 module-info.class 并关闭 FPLib 运行时下载"
    commandLine("python", file("tools/sanitize_fplib_libs.py").absolutePath)
    isIgnoreExitValue = true
}

tasks.matching { it.name.startsWith("runClient") }.configureEach {
    dependsOn(sanitizeFplibLibs)
}
