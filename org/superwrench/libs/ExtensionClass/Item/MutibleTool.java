package org.superwrench.libs.ExtensionClass.Item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Optional;

public class MutibleTool extends TieredItem implements IItemExtension, IBlockExtension{
    // 定义可选的工具功能类型
    public enum ToolType {
        PICKAXE, AXE, SHOVEL, HOE, SWORD
    }

    private final EnumSet<ToolType> toolTypes;

    public MutibleTool(Tier tier, Properties properties, ToolType... types) {
        super(tier, applyToolComponent(properties, tier, types));
        this.toolTypes = EnumSet.noneOf(ToolType.class);
        for (ToolType t : types) this.toolTypes.add(t);
    }

    private static Properties applyToolComponent(Properties props, Tier tier, ToolType... types) {
        ArrayList<Rule> rules = new ArrayList<>();

        for (ToolType type : types) {
            switch (type) {
                case PICKAXE -> rules.add(new Rule(
                        BuiltInRegistries.BLOCK.getOrCreateTag(BlockTags.MINEABLE_WITH_PICKAXE),
                        Optional.of(tier.getSpeed()), Optional.of(true)));
                case AXE -> rules.add(new Rule(
                        BuiltInRegistries.BLOCK.getOrCreateTag(BlockTags.MINEABLE_WITH_AXE),
                        Optional.of(tier.getSpeed()), Optional.of(true)));
                case SHOVEL -> rules.add(new Rule(
                        BuiltInRegistries.BLOCK.getOrCreateTag(BlockTags.MINEABLE_WITH_SHOVEL),
                        Optional.of(tier.getSpeed()), Optional.of(true)));
                case HOE -> rules.add(new Rule(
                        BuiltInRegistries.BLOCK.getOrCreateTag(BlockTags.MINEABLE_WITH_HOE),
                        Optional.of(tier.getSpeed()), Optional.of(true)));
                default -> {}
            }
        }

        return props.component(DataComponents.TOOL, new Tool(rules, 1.0f, 1));
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        if (toolTypes.contains(ToolType.AXE) && (
                ability == ItemAbilities.AXE_DIG ||
                        ability == ItemAbilities.AXE_STRIP ||
                        ability == ItemAbilities.AXE_SCRAPE ||
                        ability == ItemAbilities.AXE_WAX_OFF
        )) return true;

        if (toolTypes.contains(ToolType.PICKAXE) && ability == ItemAbilities.PICKAXE_DIG) return true;
        if (toolTypes.contains(ToolType.SHOVEL) && ability == ItemAbilities.SHOVEL_DIG) return true;
        if (toolTypes.contains(ToolType.HOE) && ability == ItemAbilities.HOE_DIG) return true;
        if (toolTypes.contains(ToolType.SWORD) && ability == ItemAbilities.SWORD_DIG) return true;

        return false;
    }
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        BlockState modifiedState = null;
        net.minecraft.sounds.SoundEvent sound = null;
        int particleEvent = 0;

        // 检查各种工具能力并获取对应的修改状态
        if (toolTypes.contains(ToolType.AXE)) {
            if ((modifiedState = getToolModifiedState(state, context, ItemAbilities.AXE_STRIP, false)) != null) {
                sound = SoundEvents.AXE_STRIP;
            } else if ((modifiedState = getToolModifiedState(state, context, ItemAbilities.AXE_SCRAPE, false)) != null) {
                sound = SoundEvents.AXE_SCRAPE;
                particleEvent = 3005;
            } else if ((modifiedState = getToolModifiedState(state, context, ItemAbilities.AXE_WAX_OFF, false)) != null) {
                sound = SoundEvents.AXE_WAX_OFF;
                particleEvent = 3004;
            }
        }

        if (modifiedState == null && toolTypes.contains(ToolType.SHOVEL)) {
            modifiedState = handlePathCreation(state, context, false);
            if (modifiedState != null) {
                sound = SoundEvents.SHOVEL_FLATTEN;
            }
        }

        if (modifiedState == null && toolTypes.contains(ToolType.HOE)) {
            modifiedState = handleTilling(state, context, false);
            if (modifiedState != null) {
                sound = SoundEvents.HOE_TILL;
            }
        }

        // 如果找到了有效的修改状态，应用它
        if (modifiedState != null) {
            if (!level.isClientSide) {
                level.setBlock(pos, modifiedState, 11);

                if (sound != null) {
                    level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
                }

                if (particleEvent != 0) {
                    level.levelEvent(player, particleEvent, pos, 0);
                }

                if (player != null) {
                    EquipmentSlot slot = context.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    context.getItemInHand().hurtAndBreak(1, player, slot);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return InteractionResult.PASS;
    }
    //这个函数为了硬编码匹配锄头的能力，原因：getToolmodifystate不能处理泥巴类，只能处理木头类
    private BlockState handleTilling(BlockState state, UseOnContext context, boolean simulate) {
        Block block = state.getBlock();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        // 检查上方是否有阻挡
        if (level.getBlockState(pos.above()).isAir()) {
            if (block == Blocks.GRASS_BLOCK) {
                return Blocks.FARMLAND.defaultBlockState();
            } else if (block == Blocks.DIRT) {
                return Blocks.FARMLAND.defaultBlockState();
            } else if (block == Blocks.DIRT_PATH) {
                return Blocks.FARMLAND.defaultBlockState();
            } else if (block == Blocks.COARSE_DIRT) {
                return Blocks.DIRT.defaultBlockState();
            } else if (block == Blocks.ROOTED_DIRT) {
                if (!simulate && !level.isClientSide) {
                    Block.popResourceFromFace(level, pos, context.getClickedFace(), new ItemStack(Items.HANGING_ROOTS));
                }
                return Blocks.DIRT.defaultBlockState();
            }
        }

        return null;
    }
    // 专门处理锹功能的方法
    private BlockState handlePathCreation(BlockState state, UseOnContext context, boolean simulate) {
        Block block = state.getBlock();
        if (block == Blocks.GRASS_BLOCK ||
                block == Blocks.DIRT ||
                block == Blocks.COARSE_DIRT ||
                block == Blocks.ROOTED_DIRT ||
                block == Blocks.PODZOL ||
                block == Blocks.MYCELIUM) {
            return Blocks.DIRT_PATH.defaultBlockState();
        }
        return null;
    }


}
