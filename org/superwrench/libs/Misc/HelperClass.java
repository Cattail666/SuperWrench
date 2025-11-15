package org.superwrench.libs.Misc;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import org.superwrench.libs.ExtensionClass.Item.MutibleTool;

import java.util.ArrayList;
import java.util.function.Supplier;

public class HelperClass {
    public static Supplier<Item> GetListItem(ArrayList<Supplier<? extends Item>> list, Supplier<? extends Block> block) {
        // 返回一个延迟执行的 Supplier，只在需要时才进行比较
        return () -> {
            // 延迟执行：只在调用 get() 时才执行
            Block targetBlock = block.get();
            ResourceLocation mainBlockPath = BuiltInRegistries.BLOCK.getKey(targetBlock);
            String path = mainBlockPath.getPath();

            for (Supplier<? extends Item> itemSupplier : list) {
                Item item = itemSupplier.get();
                ResourceLocation mainItemPath = BuiltInRegistries.ITEM.getKey(item);
                if (path.equals(mainItemPath.getPath())) {
                    return (BlockItem) item;
                }
            }
            return null; // 或者抛出异常
        };
    }
    @FunctionalInterface
    public interface MutibleFunction<T> {
        T create(Tier tier, Item.Properties properties, MutibleTool.ToolType... types);
    }
}
