package org.superwrench.libs.ExtensionClass.Entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;


public class BaseBoss extends Monster {
    //主配置状态栏
    protected ServerBossEvent bossBar;
   // protected ResourceLocation bartexture;

    protected void setBossBarAndMaxBlood(BossEvent.BossBarColor bossColor, BossEvent.BossBarOverlay bossOverlay,String name) {
        this.bossBar = new ServerBossEvent(Component.translatable(name) , bossColor, bossOverlay);//translate函数只能使用小写，不能出现大写
        this.bossBar.setVisible(true);
        bossBar.setVisible(true);
    }

    protected BaseBoss(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }


    @Override
    public void tick() {
        super.tick();
        this.bossBar.setProgress(this.getHealth()/this.getMaxHealth());

    }

    @Override
    public void startSeenByPlayer(ServerPlayer serverPlayer) {
        super.startSeenByPlayer(serverPlayer);
        this.bossBar.addPlayer(serverPlayer);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);

    }

}