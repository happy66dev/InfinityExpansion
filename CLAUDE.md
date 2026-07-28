# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目定位

InfinityExpansion 是 Slimefun 的魔改附属插件，为游戏后期提供无尽锭及其关联的装备、机器、存储与发电内容。当前版本为 `UNOFFICIAL`，构建产物为 `target/InfinityExpansion-UNOFFICIAL.jar`。

README 提供构建下载地址、资源包链接及反馈渠道；变更说明可参考上游官方版介绍页。

## 构建与测试

项目使用 Maven，编译目标为 Java 16；GitHub Actions 与 JitPack 均使用 Java 17，因此本地开发使用 JDK 17。

```bash
# 清理并编译、执行测试、生成 shaded 插件 jar
mvn clean package

# 仅编译主代码
mvn compile

# 执行全部测试
mvn test

# 执行指定测试类
mvn -Dtest=测试类名 test

# 执行指定测试方法
mvn -Dtest=测试类名#测试方法名 test
```

`pom.xml` 已配置 JUnit Jupiter 5 与 MockBukkit 1.19，但当前仓库没有 `src/test/`，所以 `mvn test` 暂无测试用例可执行。CI 在推送或向 `master` 发起 PR 时运行 `mvn package`；提交信息以 `[CI skip]` 开头会跳过该工作流。

`maven-shade-plugin` 会将 `InfinityLib` 打入插件 jar，并把其包名从 `io.github.mooy1.infinitylib` 重定位到 `io.github.mooy1.infinityexpansion.infinitylib`。不要直接依赖未重定位的运行时类名。

## 架构

插件入口是 `io.github.mooy1.infinityexpansion.InfinityExpansion`，继承 InfinityLib 的 `AbstractAddon`。`enable()` 负责完成以下启动流程：

1. 配置 bStats 指标与符合条件的 GuizhanBuilds 自动更新。
2. 检测可选依赖 LiteXpansion；其 `options.nerf-other-addons` 会影响本插件发电机效率。
3. 注册 `/infinityexpansion` 附属命令的子命令：`GiveRecipe`、`SetData`、`PrintItem`、`UpgradeItem`。
4. 按依赖顺序调用各内容注册器的 `setup()`，随后配置 Wiki JSON，并按 `balance-options.enable-researches` 决定是否注册研究解锁。

主要代码以 Slimefun 物品领域划分：

- `categories/`：物品分类页和物品组。
- `commands/`：附属命令实现。
- `items/materials/`：基础材料、奇点、漏网等配方物品。
- `items/machines/`：资源合成、地质采矿、奇点构建等机器；`abstracts/AbstractEnergyCrafter` 是能源机器共用抽象。
- `items/quarries/`：矿机与振荡器。
- `items/gear/`：无尽工具、盔甲、弓、矩阵和连锁挖矿符文。
- `items/blocks/`：无尽工作台、高级铁砧及漏网底座。
- `items/storage/`：存储单元、锻造台、缓存及存档兼容修复。
- `items/generators/`：发电机与无尽反应堆。
- `items/mobdata/`：生物数据卡、灌注器和模拟室。
- `items/Researches`、`items/SlimefunExtension`：研究解锁与对 Slimefun 原有内容的扩展。
- `utils/Util`：跨领域通用工具。

新增内容通常应归入对应物品领域，在该领域的聚合注册器中创建并注册，并确保入口的注册顺序满足其配方、分类或其他物品引用关系。

## 依赖与资源配置

运行时依赖为 Spigot API 1.19、happy66dev 分叉的 Slimefun4（JitPack 坐标 `com.github.happy66dev:Slimefun4:happy-SNAPSHOT`）、GuizhanLibPlugin 与 InfinityLib。Spigot、Slimefun、GuizhanLibPlugin 和 Lombok 均为 `provided`；只有 InfinityLib 会被 shade 进最终 jar。

`src/main/resources` 中的资源通过 Maven filtering 处理。插件运行配置决定自动更新和研究功能，修改默认配置时应同步考虑 `InfinityExpansion.enable()` 中的读取键。

`lombok.config` 启用了 fluent accessor 和链式 setter：Lombok 生成的 getter 不带 `get` 前缀，setter 返回当前对象。阅读或新增使用 Lombok 的数据对象时应遵循此约定。
