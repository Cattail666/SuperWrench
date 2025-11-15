package org.superwrench.libs;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Objects;


public class Registry {
    public static final String modId = "adaptationsforstarrysky";
    public static final DeferredRegister<CreativeModeTab> CREATIVEMODETAB = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, modId);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(modId);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(modId);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS= DeferredRegister.create(Registries.ARMOR_MATERIAL,modId);
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, modId);
    public static final DeferredRegister<Potion> POINT = DeferredRegister.create(Registries.POTION, modId);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE,modId);
    public static final DeferredRegister<SoundEvent> SOUNDEVENT = DeferredRegister.create(Registries.SOUND_EVENT, modId);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, modId);
    public static final DeferredRegister<DataComponentType<?>> ENCHANTMENT_COMPONENTS = DeferredRegister.create(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, modId);
    public static final DeferredRegister<MenuType<?>> MENU_TYPE_DEFERRED_REGISTER = DeferredRegister.create(Registries.MENU, modId);
    public static void RegisterAll(IEventBus bus) {
        ITEMS.register(bus);
        CREATIVEMODETAB.register(bus);
        BLOCKS.register(bus);
        ARMOR_MATERIALS.register(bus);//检查新类是否注册到总线上了
        MOB_EFFECTS.register(bus);
        POINT.register(bus);
        ENTITY_TYPES.register(bus);
        SOUNDEVENT.register(bus);
        BLOCK_ENTITY_TYPES.register(bus);
        ENCHANTMENT_COMPONENTS.register(bus);
        MENU_TYPE_DEFERRED_REGISTER.register(bus);
    }


}
