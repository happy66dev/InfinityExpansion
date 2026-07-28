package io.github.mooy1.infinityexpansion.listeners;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SmithingInventory;

import io.github.mooy1.infinityexpansion.InfinityExpansion;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;

/**
 * 集中限制无尽贪婪物品在原版工作方块中的使用喵~
 * 当前仅处理 1.19 原版锻造台，后续可在此扩展其他工作方块喵~
 */
public final class VanillaBlockRestrictions implements Listener {

    // 原版 1.19 锻造台的底料输入槽位喵~
    private static final int BASE_INPUT_SLOT = 0;
    // 原版 1.19 锻造台的附加材料输入槽位喵~
    private static final int ADDITION_INPUT_SLOT = 1;

    /**
     * 在原版锻造台生成结果前检查两个输入槽喵~
     * 输入为本插件物品时清空结果，避免底层材质被误当成原版材料喵~
     *
     * @param prepareSmithingEvent 原版锻造台的结果预览事件喵~
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPrepareSmithing(PrepareSmithingEvent prepareSmithingEvent) {
        // 获取本次锻造所使用的原版锻造台背包喵~
        SmithingInventory smithingInventory = prepareSmithingEvent.getInventory();

        // 检查底料或附加材料是否属于无尽贪婪喵~
        if (isInfinityExpansionItem(smithingInventory.getItem(BASE_INPUT_SLOT))
                || isInfinityExpansionItem(smithingInventory.getItem(ADDITION_INPUT_SLOT))) {
            // 锻造预览事件不可取消，因此清空结果以禁止原版锻造喵~
            prepareSmithingEvent.setResult(null);
        }
    }

    /**
     * 判断物品是否为当前插件注册的 Slimefun 物品喵~
     *
     * @param itemStack 需要验证归属的物品堆叠喵~
     * @return 物品属于无尽贪婪时返回 true，否则返回 false 喵~
     */
    private boolean isInfinityExpansionItem(ItemStack itemStack) {
        // 喵~防御：空槽位不能解析为 Slimefun 物品，直接放行喵~
        if (itemStack == null) {
            return false;
        }

        // 喵~防御：空气物品不含有效材料，直接放行喵~
        if (itemStack.getType() == Material.AIR) {
            return false;
        }

        // 使用 Slimefun 注册表解析物品，原版物品会得到 null 喵~
        SlimefunItem slimefunItem = SlimefunItem.getByItem(itemStack);

        // 喵~防御：无法解析的物品不是本插件注册物品，保守放行喵~
        if (slimefunItem == null) {
            return false;
        }

        // 仅限制由当前插件实例注册的物品，避免影响其他附属或原版物品喵~
        return slimefunItem.getAddon() instanceof InfinityExpansion;
    }
}
