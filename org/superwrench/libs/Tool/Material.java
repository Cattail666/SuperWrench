package org.superwrench.libs.Tool;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.SimpleTier;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class Material {
    public static Supplier<Tier> NewTier(TagKey<Block> incorrectBlocksForDrops, int durability, float speed, float damage, int enchantability, Supplier<Ingredient> repairMaterial) {
        return () -> new SimpleTier(incorrectBlocksForDrops, durability, speed, damage,
                enchantability, repairMaterial);
    }

    public static Supplier<ArmorMaterial> NewArmorMaterial(String name, int boots, int leg, int chestplate, int helmet, int body, int enchantmentValue, Holder<SoundEvent> equipSound, Supplier<Ingredient> repairIngredient, float toughness, float knockbackResistance, String modid) {
        return () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.BOOTS, boots);
            map.put(ArmorItem.Type.LEGGINGS, leg);
            map.put(ArmorItem.Type.CHESTPLATE, chestplate);
            map.put(ArmorItem.Type.HELMET, helmet);
            map.put(ArmorItem.Type.BODY, body);
        }),
                enchantmentValue, equipSound, repairIngredient,
                List.of(
                        // 创建一个新的盔甲纹理，该纹理将位于：
                        // - 'assets/mod_id/textures/models/armor/copper_layer_1.png' 用于外层纹理
                        // - 'assets/mod_id/textures/models/armor/copper_layer_2.png' 用于内层纹理（仅护腿）
                        new ArmorMaterial.Layer(
                                ResourceLocation.fromNamespaceAndPath(modid, name)
                        ),
                        // 创建一个新的盔甲纹理，该纹理将在前一个纹理之上渲染，位于：
                        // - 'assets/mod_id/textures/models/armor/copper_layer_1_overlay.png' 用于外层纹理
                        // - 'assets/mod_id/textures/models/armor/copper_layer_2_overlay.png' 用于内层纹理（仅护腿）
                        // 'true' 表示该盔甲材料可染色；但是，该物品也必须添加到 'minecraft:dyeable' 标签中
                        new ArmorMaterial.Layer(
                                ResourceLocation.fromNamespaceAndPath(modid, name), "_overlay", true
                        )
                ), toughness, knockbackResistance);

    }
}
