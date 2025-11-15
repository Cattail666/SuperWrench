package org.superwrench.libs.ExtensionClass.Item;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

public class MyPotionItem extends PotionItem {
    private final Holder<Potion> potionHolder;

    public MyPotionItem(Properties properties, Holder<Potion> potionHolder) {
        super(properties);
        this.potionHolder = potionHolder;
    }

    @Override
    public ItemStack getDefaultInstance() {
        return setPotionContents(new ItemStack(this));
    }

    private ItemStack setPotionContents(ItemStack stack) {
        if (stack.get(DataComponents.POTION_CONTENTS) == null) {
            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potionHolder));
        }
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // 确保药水内容正确，然后调用父类方法
        ItemStack stack = setPotionContents(player.getItemInHand(hand).copy());
        player.setItemInHand(hand, stack);
        return super.use(level, player, hand);
    }
}