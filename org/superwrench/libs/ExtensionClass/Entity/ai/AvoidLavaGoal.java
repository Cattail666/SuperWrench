package org.superwrench.libs.ExtensionClass.Entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class AvoidLavaGoal extends Goal {
    private final Mob mob;
    private final double speedModifier;
    private final int detectionRadius;
    private Vec3 panicTarget = null;

    public AvoidLavaGoal(Mob mob, double speed, int radius) {
        this.mob = mob;
        this.speedModifier = speed;
        this.detectionRadius = Math.max(1, radius);
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public AvoidLavaGoal(Mob mob, double speed) {
        this(mob, speed, 4);
    }

    @Override
    public boolean canUse() {
        return detectLavaNearby();
    }

    @Override
    public boolean canContinueToUse() {
        // 只要还在岩浆附近，就持续逃跑！
        return detectLavaNearby() && !mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        panicTarget = findSafePanicTarget();
        if (panicTarget != null) {
            mob.getNavigation().moveTo(panicTarget.x, panicTarget.y, panicTarget.z, speedModifier);
        }
    }

    @Override
    public void tick() {
        // 如果路径失效（比如被卡住），重新寻路
        if (mob.getNavigation().isDone() && detectLavaNearby()) {
            start();
        }
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
    }

    private boolean detectLavaNearby() {
        BlockPos center = mob.blockPosition();
        int r = this.detectionRadius;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (mob.level().getBlockState(center.offset(dx, dy, dz)).is(Blocks.LAVA)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private Vec3 findSafePanicTarget() {
        float angle = mob.getRandom().nextFloat() * ((float) Math.PI * 2F);
        float distance = 12.0F + mob.getRandom().nextFloat() * 12.0F; // 12~24

        for (int attempt = 0; attempt < 4; attempt++) {
            double x = mob.getX() + (double) (Mth.cos(angle) * distance);
            double z = mob.getZ() + (double) (Mth.sin(angle) * distance);
            double y = mob.getY();

            BlockPos targetPos = new BlockPos((int) x, (int) y, (int) z);
            if (!isLavaNearby(targetPos, 6)) { // 目标点周围6格无岩浆才安全
                if (y < mob.level().getMinBuildHeight()) y = mob.level().getMinBuildHeight();
                return new Vec3(x, y, z);
            }
            distance += 8.0F; // 再往外跑
        }

        // 实在找不到，就跑最远
        double x = mob.getX() + (double) (Mth.cos(angle) * 40.0F);
        double z = mob.getZ() + (double) (Mth.sin(angle) * 40.0F);
        double y = Math.max(mob.getY(), mob.level().getMinBuildHeight());
        return new Vec3(x, y, z);
    }

    private boolean isLavaNearby(BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (mob.level().getBlockState(center.offset(dx, dy, dz)).is(Blocks.LAVA)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}