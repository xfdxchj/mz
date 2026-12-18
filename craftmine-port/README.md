# craftmine-port — Minecraft 25w14craftmine 移植工作区

Minecraft 25w14craftmine（2025 愚人节快照，基于 1.21.5）+ NeoForge 0.25w14craftmine.5-beta 的模组移植项目。
本目录放在 `xfdxchj/mz` 仓库的 `craftmine-port` 分支，与主仓库的 RPG Maker MZ 工程无关。

## 目标

1. 将以下模组及必要前置完整移植到 25w14craftmine + NeoForge：
   - 神化 Apotheosis：Placebo、Apothic Attributes、Apothic Enchanting、Apothic Spawners、Patchouli、Curios、GatewaysToEternity
   - 暮色森林 The Twilight Forest
2. **本轮不移植 Tinkers' Construct（匠魂）**。Mantle 随匠魂排除，除非后续确认其他目标模组存在直接依赖。
3. 服务器侧核心整合 Mod 属于后续独立工作，不计入本轮模组移植验收。

## 当前状态（2026-12-19）

- 已完成：25w14craftmine + NeoForge 0.25w14craftmine.5-beta 开发环境搭通；MDK 示例工程编译成功；**Placebo 已移植并能编译、打包、进游戏加载**。
- 进行中：Apothic Attributes 首轮 CI 暴露 45 个跨版本 API 编译错误，已提交第一批迁移修复，尚未获得修复后的 CI 结果。Apothic Enchanting / Spawners 已完成首轮构建配置迁移；Curios 已切换到固定 commit 的上游 1.21.5 源码并改造为 ModDevGradle 单模块构建；Patchouli、Gateways、Twilight Forest、Apotheosis 已开始调整目标版本和依赖，但尚未通过编译验证。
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
