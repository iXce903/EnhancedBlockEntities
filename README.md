# Enhanced Block Entities · Fabric 26.x

这是 iXce903 维护的非官方 Fabric 移植版。原作者为 [FoundationGames](https://github.com/FoundationGames/EnhancedBlockEntities)，移植与资源参考 [Mat0u5 的 Enhanced Block Entities Reloaded](https://github.com/Mat0u5/EnhancedBlockEntitiesReloaded)。2026-12-25 更新了构建、资源和发布说明。

[下载对应版本](https://github.com/iXce903/EnhancedBlockEntities/releases) · [1.21.x 分支](https://github.com/iXce903/EnhancedBlockEntities/tree/1.21.x) · [26.x 分支](https://github.com/iXce903/EnhancedBlockEntities/tree/26.x)

模组采用 [LGPL v3](LICENSE)，其中包含 [GPL v3](COPYING) 的条款。参见[版权及修改说明](NOTICE.txt)。Gradle Wrapper 单独采用 [Apache 2.0](LICENSE-Gradle.txt)。

本分支只构建 26.1.2、26.2、26.3、26.4.1。1.21.8 项目保留在 1.21.x 分支。四个版本共享 src/main，versions 下只维护依赖版本。Stonecutter 0.10 以 26.4.1 为编辑版本，按条件处理区块重建、渲染状态、物品模型注册和配置界面差异。

## 构建

使用 JDK 25，在项目根目录运行以下命令。

```powershell
.\gradlew.bat build
```

构建结果汇总到 build/libs，每个目标各有一个模组 JAR 和一个源码 JAR。单独构建时可用 `.\gradlew.bat :26.3:build`，输出位于 versions/26.3/build/libs。

首次构建需要联网。Gradle 按 dependencies.json 下载 Mod Menu 和 Sodium 到 deps，校验 SHA-512。两者仅供编译和可选兼容测试使用。客户端需要 Fabric Loader 0.20.1 或更高版本及对应游戏版本的 Fabric API，无需 MatLib。请勿同时安装其他使用 enhancedblockentities ID 的版本。

## 功能和验证

箱子、告示牌、钟、潜影盒和饰纹陶罐使用动态模型。26.1.2 同时提供床优化，26.2 起床已使用原版方块模型，配置页隐藏相关选项。配置文件沿用 config/enhanced_bes.properties。

verification/run.py 使用本机 Gradle 缓存、Minecraft 游戏库和资源，在 build/checks 下创建隔离客户端和临时超平坦世界。可通过 MC_ROOT 指向本机游戏目录。测试检查配置页、模型注册、箱盖模型、方块实体放置和资源重载。测试使用离线账号，不验证在线服务。测试程序只在独立探针模组中运行。

```powershell
python verification/run.py --all
$env:EBE_SODIUM = '1'
python verification/run.py --all
```

## 来源

本项目是 [FoundationGames 的 Enhanced Block Entities](https://github.com/FoundationGames/EnhancedBlockEntities) 的非官方移植。26.x 渲染、模型、资源及界面适配基于 [Mat0u5 的 Enhanced Block Entities Reloaded 0.13.3](https://github.com/Mat0u5/EnhancedBlockEntitiesReloaded/tree/f5412251a2c394268034350cd84fb64547b75f8e)，遵循 [LGPL v3](LICENSE)。

本分支保留 Fabric 客户端入口和原配置格式，移除跨加载器代码及 MatLib 依赖，改用 Fabric 生命周期事件。为方块图集分配独立的纹理路径，补充陶罐纹样粒子材质，资源重载时仅刷新当前注册的渲染器。
