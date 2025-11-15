package org.superwrench.libs.Tool;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.apache.commons.lang3.ObjectUtils;
import org.jetbrains.annotations.NotNull;
import org.superwrench.libs.ExtensionClass.Item.MutibleTool;
import org.superwrench.libs.ExtensionClass.Item.MyPotionItem;
import org.superwrench.libs.Misc.HelperClass.MutibleFunction;
import org.superwrench.libs.Registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;


public class Registrar {

    public static Supplier<CreativeModeTab> NewCreateTab(String tabName, Supplier<Item> icon, ArrayList<Supplier<? extends Item>> list) {
        String registryName = tabName.toLowerCase(Locale.ROOT);
        Supplier<CreativeModeTab> tabSupplier = Registry.CREATIVEMODETAB.register(registryName,
                () -> CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup." + Registry.modId + "." + tabName))
                        .icon(() -> new ItemStack(icon.get()))
                        .displayItems((params, output) -> {

                            for (Supplier<? extends Item> item : list) {
                                output.accept(item.get());
                            }
                        })
                        .build()
        );

        return tabSupplier;
    }

    public static <T extends Item> Supplier<T> NewItem(String ItemName, Function<Item.Properties, T> Factory, Item.Properties properties, ArrayList<Supplier<? extends Item>> list) {
        Supplier<T> tmp = Registry.ITEMS.registerItem(ItemName, Factory, properties);
        list.add(tmp);//如果想要添加额外数据请使用DataCompnent;数据组件具有方便的同步函数，避免重复制造复杂的同步函数
        return tmp;

    }

    //该函数几乎已经弃用，因为基本上所有的属性储存都可以是用数据组件来做，因为它更加完善
    public static <T extends Item> Supplier<T> NewItem(String name, Supplier<T> factory, ArrayList<Supplier<? extends Item>> list) {//用于防止需要传入一个带有额外属性的参数
        Supplier<T> tmp = Registry.ITEMS.register(name, factory);
        list.add(tmp);
        return tmp;
    }

    public static <B extends Block> Supplier<B> NewBlock(String name,
                                                               Function<BlockBehaviour.Properties, B> factory,
                                                               BlockBehaviour.Properties pros,
                                                               ArrayList<Supplier<? extends Item>> list) {

        Supplier<B> block = Registry.BLOCKS.registerBlock(
                name,
                factory,
                pros
        );
        Supplier<BlockItem> tmp = Registry.ITEMS.registerSimpleBlockItem(name, block, new Item.Properties());
        list.add(tmp);
        return block;
    }

    //该函数几乎已经弃用，因为基本上所有的属性储存都可以是用数据附件来做，因为它更加完善
    public static <B extends Block> Supplier<B> NewBlock(String name,
                                                         Supplier<B> factory,
                                                         ArrayList<Supplier<? extends Item>> list) {//该函数为了防止需要传入额外的参数，使用registerblock貌似只能传入一个方块属性

        Supplier<B> block = Registry.BLOCKS.register(
                name,
                factory
        );
        Supplier<BlockItem> tmp = Registry.ITEMS.registerSimpleBlockItem(name, block, new Item.Properties());
        list.add(tmp);
        return block;
    }

    public static ArrayList<Supplier<? extends Block>> NewAllvariantblocks(
            String baseName,
            BlockBehaviour.Properties props,
            ArrayList<Supplier<? extends Item>> itemList,
            Supplier<Block> block
    ) {
        ArrayList<Supplier<? extends Block>> variants = new ArrayList<>();

        // 楼梯
        Supplier<StairBlock> stairs = NewBlock(baseName + "stairs",
                p -> new StairBlock(block.get().defaultBlockState(), p),
                props,
                itemList);
        variants.add(stairs);
        // 半砖
        Supplier<SlabBlock> slab = NewBlock(baseName + "slab",
                SlabBlock::new,
                props,
                itemList);
        variants.add(slab);

        // 墙（可选：只对石类或砖类材料适用）
        Supplier<WallBlock> wall = NewBlock(baseName + "wall",
                WallBlock::new,
                props,
                itemList);
        variants.add(wall);

        // 压力板（可选）
        Supplier<PressurePlateBlock> pressurePlate = NewBlock(baseName + "pressure_plate",
                p -> new PressurePlateBlock(BlockSetType.STONE, p),
                props,
                itemList);
        variants.add(pressurePlate);

        // 按钮（可选）
        Supplier<ButtonBlock> button = NewBlock(baseName + "button",
                p -> new ButtonBlock(BlockSetType.STONE, 20, p),
                props,
                itemList);
        variants.add(button);


        return variants;
    }

    public static Supplier<SwordItem> NewSword(String name, Tier tier, Item.Properties properties,
                                               float attackDamage, float attackSpeed, ArrayList<Supplier<? extends Item>> list) {
        Supplier<SwordItem> s = Registry.ITEMS.register(name, () -> new SwordItem(
                tier,
                properties.attributes(SwordItem.createAttributes(tier, attackDamage, attackSpeed))
        ));
        list.add(s);
        return s;
    }

    public static Supplier<AxeItem> NewAxe(String name, Tier tier, Item.Properties properties,
                                           float attackDamage, float attackSpeed, ArrayList<Supplier<? extends Item>> list) {
        Supplier<AxeItem> s = Registry.ITEMS.register(name, () -> new AxeItem(
                tier,
                properties.attributes(AxeItem.createAttributes(tier, attackDamage, attackSpeed))
        ));
        list.add(s);
        return s;
    }

    public static @NotNull Supplier<PickaxeItem> NewPickaxe(String name, Tier tier, Item.Properties properties,
                                                            float attackDamage, float attackSpeed, ArrayList<Supplier<? extends Item>> list) {
        Supplier<PickaxeItem> s = Registry.ITEMS.register(name, () -> new PickaxeItem(
                tier,
                properties.attributes(PickaxeItem.createAttributes(tier, attackDamage, attackSpeed))
        ));
        list.add(s);
        return s;
    }

    public static @NotNull Supplier<ShovelItem> NewShovel(String name, Tier tier, Item.Properties properties,
                                                          float attackDamage, float attackSpeed, @NotNull ArrayList<Supplier<? extends Item>> list) {
        Supplier<ShovelItem> s = Registry.ITEMS.register(name, () -> new ShovelItem(
                tier,
                properties.attributes(ShovelItem.createAttributes(tier, attackDamage, attackSpeed))
        ));
        list.add(s);
        return s;
    }

    public static @NotNull Supplier<HoeItem> NewHoe(String name, Tier tier, Item.Properties properties,
                                                    float attackDamage, float attackSpeed, ArrayList<Supplier<? extends Item>> list) {
        Supplier<HoeItem> s = Registry.ITEMS.register(name, () -> new HoeItem(
                tier,
                properties.attributes(HoeItem.createAttributes(tier, attackDamage, attackSpeed))
        ));
        list.add(s);
        return s;
    }

    public static <T extends Item> Supplier<T> NewMutibleTool(String name, Tier tier, Item.Properties properties, MutibleFunction<T> Factory, ArrayList<Supplier<? extends Item>> list, MutibleTool.ToolType... type) {
        Function<Item.Properties, T> func = (properties1) -> Factory.create(tier, properties1, type);
        Supplier<T> item = Registry.ITEMS.registerItem(name, func, properties);
        list.add(item);
        return item;
    }

    public static Supplier<ArmorItem> NewSimpleArmor(String name, Supplier<ArmorMaterial> ArmorMaterial, ArmorItem.Type type, int dur, ArrayList<Supplier<? extends Item>> list) {

        Holder<ArmorMaterial> Amrm = Registry.ARMOR_MATERIALS.register(name + "material", ArmorMaterial);
        Supplier<ArmorItem> Amr = Registry.ITEMS.register(name, () -> new ArmorItem(Amrm, type, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(dur))));
        list.add(Amr);                                             //可以复制这段辅助构造Supplier
        return Amr;
        //创建盔甲纹理时，最好在原版盔甲纹理之上工作，看看哪个部分放在哪里。
    }

    public static Supplier<ArmorItem> NewArmor(String name, Supplier<ArmorMaterial> ArmorMaterial, Supplier<ArmorItem> armoritem, ArrayList<Supplier<? extends Item>> list) {

        Holder<ArmorMaterial> Amrm = Registry.ARMOR_MATERIALS.register(name + "material", ArmorMaterial);
        Supplier<ArmorItem> Amr = Registry.ITEMS.register(name, armoritem);
        list.add(Amr);
        return Amr;
        //创建盔甲纹理时，最好在原版盔甲纹理之上工作，看看哪个部分放在哪里。
    }

    public static Holder<MobEffect> NewEffect(String name, Supplier<? extends MobEffect> YourMobEffect) {
        Holder<MobEffect> MY_EFFECT = Registry.MOB_EFFECTS.register(name, YourMobEffect); // 红色粒子
        return MY_EFFECT;
    }

    public static @NotNull Holder<Potion> NewPotion(String name, Holder<MobEffect> YourPotion, int dur, int leve, ArrayList<Supplier<? extends Item>> list) {
        Holder<Potion> pot = Registry.POINT.register(name, () -> new Potion(new MobEffectInstance(YourPotion, dur, leve - 1)));
        Supplier<PotionItem> potbot = Registry.ITEMS.register(name, () -> new MyPotionItem(new Item.Properties().stacksTo(1).craftRemainder(Items.GLASS_BOTTLE), pot));
        list.add(potbot);
        return pot;
    }

    public static <T extends LivingEntity> Supplier<EntityType<T>> NewLivingEntity(String name, Supplier<EntityType<T>> sup) {

        return Registry.ENTITY_TYPES.register(name, sup);
    }
    public static DeferredHolder<SoundEvent, SoundEvent> NewSound(String namespace, String name,float range){
       ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
       return Registry.SOUNDEVENT.register(name , () -> SoundEvent.createFixedRangeEvent(id, range));
       //return Registry.SOUNDEVENT.register(name , () -> SoundEvent.createVariableRangeEvent(id));

    }
    public static DeferredHolder<SoundEvent, SoundEvent> NewSound(String namespace, String name){
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        //return Registry.SOUNDEVENT.register(name , () -> SoundEvent.createFixedRangeEvent(id, range));
        return Registry.SOUNDEVENT.register(name , () -> SoundEvent.createVariableRangeEvent(id));

    }

    public static Supplier<Item> NewCD(String namespace , String name , ArrayList<Supplier<? extends Item>> list){
        ResourceKey<JukeboxSong> res = ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(namespace, name));
        Supplier<Item> i = Registry.ITEMS.register(name, ()-> new Item(new Item.Properties().jukeboxPlayable(res).stacksTo(1)));
        list.add(i);
        return i;
    }
    public static <T extends BlockEntity> @NotNull Supplier<BlockEntityType<T>> NewBlockEtity(String name, BlockEntityType.BlockEntitySupplier<T> BlockEntityFactory, Supplier<? extends Block>... someblock){
        Supplier<BlockEntityType<T>> i = Registry.BLOCK_ENTITY_TYPES.register(name, () -> BlockEntityType.Builder.of(BlockEntityFactory,Arrays.stream(someblock)
                .map(Supplier::get)
                .toArray(Block[]::new)).build(null));
        return i;
    }
    public static <T> DeferredHolder<DataComponentType<?> , DataComponentType<T>> NewEnchantment(String name , Codec<T> codec){
        DeferredHolder<DataComponentType<?> , DataComponentType<T>> enchant = Registry.ENCHANTMENT_COMPONENTS.register(name , () -> DataComponentType.<T>builder().persistent(codec).build());
        return enchant;
    }
    public static <T extends AbstractContainerMenu> Supplier<MenuType<T>> NewMenu(String name, IContainerFactory<T> factory){
        return Registry.MENU_TYPE_DEFERRED_REGISTER.register(name , () -> IMenuTypeExtension.create(factory));
    }

}