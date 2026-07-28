# 原版工作方块插件材料限制设计

## 目标

阻止 InfinityExpansion 注册的 Slimefun 物品被原版工作方块当作同底层材质的原版材料使用。首个启用的工作方块为原版锻造台，解决虚空锭被识别为下界合金锭的问题。

本设计保留统一扩展点，以便后续按需支持原版工作台、熔炉、高炉、烟熏炉、切石机和铁砧；它们不属于本次实现范围。

## 范围

本次修改仅影响原版 `SMITHING` 背包类型的配方结果与结果取出行为。

当锻造模板、基础物品或附加材料槽中的任一非空物品属于 InfinityExpansion 注册的 Slimefun 物品时，锻造台不得提供或交付原版锻造结果。

原版物品、其他 Slimefun 附属物品、InfinityExpansion 自定义机器及其配方不受影响。

## 架构

新增 `listeners/VanillaWorkstationListener`，集中承载 InfinityExpansion 物品对原版工作方块的限制。该监听器由 `InfinityExpansion.enable()` 注册。

监听器通过 Slimefun 的物品注册表解析输入 `ItemStack`。只有成功解析且对应 `SlimefunItem` 的插件实例为当前 InfinityExpansion 时，才将其视为受限制的插件物品。缺失元数据、空槽位或无法解析的物品均视为非插件物品并放行。

此归属判断不依赖显示名称、lore 或 Bukkit `Material`，因而可覆盖虚空锭等与原版材料共享底层材质的物品，也不会误伤其他附属物品。

## 事件处理

### 预览结果

监听 `PrepareSmithingEvent`。检查锻造台的全部输入槽；发现 InfinityExpansion 物品时调用 `setResult(null)`，使客户端不显示可取出的原版锻造结果。

### 结果取出兜底

监听 `InventoryClickEvent`。仅在顶层背包是 `SMITHING`、锻造台输入包含 InfinityExpansion 物品且操作会从结果槽取得物品时取消事件。

该兜底覆盖常规点击、Shift 点击、数字键热键等取出路径，避免因客户端同步或其他插件重新设置预览结果而绕过限制。

不移除或替换输入物品。玩家仍可自行取回材料，避免干扰物品移动和背包同步。

## 错误处理

事件处理必须先检查背包、槽位、物品与物品元数据是否存在。解析 Slimefun 物品失败时保守放行，不向服务器主线程抛出异常。

监听器只注册一次，并由 Bukkit 插件生命周期管理；不实现手动重复注册或重复解除逻辑。

## 验证

新增 MockBukkit 测试，覆盖以下情形：

1. 虚空锭作为锻造输入时，预览结果被清空。
2. 原版下界合金锭作为锻造输入时，监听器不清空已有结果。
3. 非 InfinityExpansion 的 Slimefun 物品作为输入时，监听器不清空已有结果。
4. 锻造台存在受限制输入时，点击结果槽会被取消。
5. 锻造台没有受限制输入时，结果槽点击不被监听器取消。

若当前 MockBukkit 版本不能完整构造 1.19 锻造台或 `PrepareSmithingEvent`，则保留可构造的单元测试，且以 `mvn test` 与 `mvn clean package` 成功作为最低验证；实现记录该测试框架限制。
