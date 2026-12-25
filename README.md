# Enhanced Block Entities 0.11.3+1.21.8

这是 iXce903 维护的非官方 Fabric 移植版。原作者为 [FoundationGames](https://github.com/FoundationGames/EnhancedBlockEntities)，移植与资源参考 [Mat0u5 的 Enhanced Block Entities Reloaded](https://github.com/Mat0u5/EnhancedBlockEntitiesReloaded)。2026-12-25 更新了构建、资源和发布说明。

[下载对应版本](https://github.com/iXce903/EnhancedBlockEntities/releases) · [1.21.x 分支](https://github.com/iXce903/EnhancedBlockEntities/tree/1.21.x) · [26.x 分支](https://github.com/iXce903/EnhancedBlockEntities/tree/26.x)

模组采用 [LGPL v3](LICENSE)，其中包含 [GPL v3](COPYING) 的条款。参见[版权及修改说明](NOTICE.txt)。Gradle Wrapper 单独采用 [Apache 2.0](LICENSE-Gradle.txt)。

从用户提供的 Fabric 客户端 JAR 经 Loom 重映射、Vineflower 1.11.1 反编译并修复。原作者 FoundationGames，贡献者 Mat0u5。根据恢复时的记录，原包声明 LGPLv3，见 [上游项目](https://github.com/FoundationGames/EnhancedBlockEntities)。
原始 JAR 未随仓库发布，现仅保留恢复时记录的 SHA-256 值  C0A8CD1D41F12C0E873AEB9A5EFF2E987D106047329EB92727470206A6ECEFBB。

## 开发

在 IntelliJ IDEA 中打开本目录，选择 Gradle Wrapper，使用 JDK 25 运行 Gradle。编译目标为 Java 21。
在本目录打开 PowerShell 运行以下命令。

- 构建发行包与源码包用 `.\gradlew.bat clean build`，输出目录为 build/libs。
- 启动独立开发客户端用 `.\gradlew.bat runClient`。工作目录为 run，首次启动可能需要联网下载资源。
- 生成 Minecraft 参考源码用 `.\gradlew.bat genSources`。

源码入口为 src/main/java/foundationgames/enhancedblockentities/EnhancedBlockEntities.java。资源、Mixin 配置和访问扩展文件位于 src/main/resources。
原包使用 Gradle 8.14.3、Loom 1.11.7。这里使用 Gradle 9.8.2、Loom 1.19.4、Yarn 1.21.8+build.1、Loader 0.20.1、Fabric API 0.136.1+1.21.8，开发环境包含 Sodium 0.7.3 和 Mod Menu 15.0.0。
Mixin 目标已转换到 Yarn 名称，由 Loom 在 remapJar 阶段直接重映射，无需原 refmap。修复了空枚举、泛型回调、Mixin 强转和渲染覆盖方法。反编译无法保证恢复原始注释、局部变量名或完全相同的字节码。

只安装 build/libs 下不带 -sources 后缀的 JAR，同一实例只保留一份该模组。构建无需原始 JAR 或 recovery 目录。

## 开发客户端验证

在 1.21.8 + Sodium 0.7.3 的独立单人世界中验证了床、钟、末影箱、普通箱子、潜影盒、饰纹陶罐、告示牌的显示，以及普通箱子的开关。已为四个 template_pottery_pattern 模板增加指向 #pattern 的粒子纹理引用，复测不再出现 96 条相关警告。
