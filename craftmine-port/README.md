# craftmine-port — Minecraft 25w14craftmine 移植工作区

Minecraft 25w14craftmine（2025 愚人节快照，基于 1.21.5）+ NeoForge 0.25w14craftmine.5-beta 的模组移植项目。
本目录放在 `xfdxchj/mz` 仓库的 `craftmine-port` 分支，与主仓库的 RPG Maker MZ 工程无关。

## 目标

1. 把 3 个内容模组及其前置移植到 25w14craftmine：
   - 暮色森林 The Twilight Forest（原 1.21.1 Fabric/NeoForge 分支）
   - 神化 Apotheosis（原 1.21.1 NeoForge）+ 前置 Placebo、Apothic Attributes、Apothic Enchanting、Apothic Spawners、Patchouli、Curios（可选还有 GatewaysToEternity）
   - 匠魂 Tinkers' Construct（原 1.20.1 Forge）+ 前置 Mantle（原 1.20.1 Forge）
2. 服务器这边另做核心整合 mod（改动原版维度/内容，并接入上面这些模组）。

## 当前状态（2026-12-18）

- 已完成：25w14craftmine + NeoForge 0.25w14craftmine.5-beta 开发环境搭通；MDK 示例工程编译成功；**Placebo 已移植并能编译、打包、进游戏加载**。
- 进行中：Apothic Attributes 的 6 处 API 编译问题已完成源码修改，尚待本地 Gradle 编译确认；其余目标模组尚未完成。
- 本次移植范围：除 Tinkers' Construct 外，完成 Placebo、Apothic Attributes、Apothic Enchanting、Apothic Spawners、Apotheosis、Patchouli、Curios、GatewaysToEternity、Twilight Forest。Mantle 仅在非匠魂目标模组确有依赖时才纳入。
- 另发现 2 个已在 NeoForge 关闭的 25w14craftmine 上游 bug（黑块渲染、进矿洞断线），修复方案见 `docs/已知上游问题与修复.md`，计划用一个独立修复 mod 解决。

## 目录

| 路径 | 内容 |
|---|---|
| `docs/改造方案.md` | 整个移植方案、开发环境、构建/测试步骤、已验证成功流程 |
| `docs/需求与玩法设计.md` | 用户原始需求 + 已确认的设计决定 |
| `docs/移植进度.md` | 各模组当前进度、Placebo 改动清单、待办 |
| `docs/API迁移笔记.md` | 25w14craftmine / NeoForge 21.5 API 差异笔记（移植时直接查） |
| `docs/已知上游问题与修复.md` | #2246 黑块 + #2105 修复， #2166 进矿洞断线 + 修复思路 |
| `source/` | 11 个模组源码（已含本机修改，不含 .git/build）；Placebo 是已移植状态 |
| `patches/placebo-port.patch` | Placebo 移植改动的完整 git diff |
| `patches/apothic-attributes-build.patch` | Apothic Attributes 构建配置改动 |
| `reference/stage0/` | 已跑通的最小 NeoForge ModDevGradle 工程（目标版本 25w14craftmine） |
| `tools/launch-neoforge.ps1` | 启动本机 NeoForge 25w14craftmine 客户端的脚本 |
| `tools/fix-mod-versions.ps1` | 批量改 jar 内 neoforge.mods.toml 版本约束的脚本（试验用） |

## 快速开始

```powershell
# 编译某个模组（以 placebo 为例）
cd <repo>\source\placebo
.\gradlew.bat compileJava --console=plain

# 打包并发布到本地 maven（供 Apothic 系列依赖）
.\gradlew.bat jar publishToMavenLocal --console=plain
```

- 要求：JDK 21、Gradle 9.2.1（wrapper 已指向）。如果所在网络需要代理，请通过当前机器的环境变量或用户级 Gradle 配置设置，不要把本机代理地址写进项目 `gradle.properties`。
- 本机路径（仅供对照，换机器按自己的路径改）：源码在 `D:\MineCraft\ports\src\`，游戏在 `D:\MineCraft\.minecraft\versions\neoforge-0.25w14craftmine.5-beta\`，测试 mods 目录是同目录下 `mods\`。
