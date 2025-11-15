package org.superwrench.libs.ExtensionClass.Block.Blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public abstract class CommonBlockEntity extends BlockEntity implements MenuProvider {

    protected SimpleContainer Comtainer_slot_number;
    protected ContainerLevelAccess containerLevelAccess;

    {
        assert this.level != null;
        containerLevelAccess = ContainerLevelAccess.create(this.level, this.worldPosition);
    }

    public CommonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("标题");
    }


    //创建服务端菜单
    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return null;
    }

    //创建完服务端菜单后发送该方块的部分数据到客户端，然后客户端再初始化，在初始化时可以通过FriendlyByteBuf读取这里发送的数据保存到服务端菜单中，比如BlockPos
    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        MenuProvider.super.writeClientSideData(menu, buffer);
    }

    public void setSimpleContainer(int num) {
        this.Comtainer_slot_number = new SimpleContainer(num);
    }
    public void setContainerLevelAccess(ContainerLevelAccess containerLevelAccess) {
        this.containerLevelAccess = containerLevelAccess;
    }

}
