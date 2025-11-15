package org.superwrench.libs.ExtensionClass.Entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class AvoidSunGoal extends Goal {
    private final Mob mob;
    private final double speedModifier;
    private Vec3 shelterTarget = null;
    private int shelterTime = 0; // 躲藏计时器
    private static final int MAX_SHELTER_TIME = 1200; // 躲藏最多 60 秒（1200 ticks）

    public AvoidSunGoal(Mob mob, double speed) {
        this.mob = mob;
        this.speedModifier = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!shouldAvoidSun()) {
            shelterTarget = null;
            return false;
        }

        // 如果已经在躲藏，继续躲
        if (isInShelter()) {
            return true;
        }

        // 否则寻找遮蔽点
        shelterTarget = findNearbyShelter();
        return shelterTarget != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (!shouldAvoidSun()) return false;

        if (isInShelter()) {
            // 躲藏一段时间后可尝试离开（避免永久卡住）
            shelterTime++;
            return shelterTime < MAX_SHELTER_TIME && isInShelter();
        }

        // 如果还没到遮蔽点，继续走
        return shelterTarget != null && !mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (shelterTarget != null) {
            mob.getNavigation().moveTo(shelterTarget.x, shelterTarget.y, shelterTarget.z, speedModifier);
        }
    }

    @Override
    public void tick() {
        if (isInShelter()) {
            // 面向随机方向，表现“躲藏”
            mob.getLookControl().setLookAt(
                    mob.getX() + (mob.getRandom().nextDouble() - 0.5) * 4,
                    mob.getY() + mob.getRandom().nextDouble() * 2,
                    mob.getZ() + (mob.getRandom().nextDouble() - 0.5) * 4
            );
        }
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        shelterTarget = null;
        shelterTime = 0;
    }

    private boolean shouldAvoidSun() {
        if (mob.level().isDay() && !mob.level().isRaining()) {
            BlockPos pos = mob.blockPosition();
            if (mob.level().getBrightness(LightLayer.SKY, pos) >= 14) {
                return isSkyVisible(pos);
            }
        }
        return false;
    }

    private boolean isSkyVisible(BlockPos pos) {
        for (int y = 1; y <= 16; y++) {
            BlockPos up = pos.above(y);
            if (!mob.level().isEmptyBlock(up)) {
                return false; // 有遮挡
            }
        }
        return true;
    }

    // 判断是否已在遮蔽中
    private boolean isInShelter() {
        BlockPos pos = mob.blockPosition();
        return mob.level().getBrightness(LightLayer.SKY, pos) < 12 || !isSkyVisible(pos);
    }

    // 🔍 在附近寻找遮蔽点（树下、屋檐、洞口）
    private Vec3 findNearbyShelter() {
        // 以生物为中心，螺旋搜索 8x8 区域
        for (int radius = 1; radius <= 8; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    // 只检查边缘（避免重复）
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius) continue;

                    BlockPos candidate = mob.blockPosition().offset(dx, 0, dz);
                    if (isShelteredPosition(candidate)) {
                        // 确保该位置可站立
                        if (mob.level().isEmptyBlock(candidate) &&
                                !mob.level().isEmptyBlock(candidate.below())) {
                            return new Vec3(
                                    candidate.getX() + 0.5,
                                    candidate.getY(),
                                    candidate.getZ() + 0.5
                            );
                        }
                    }
                }
            }
        }
        return null;
    }

    // 判断某位置是否“有遮蔽”
    private boolean isShelteredPosition(BlockPos pos) {
        // 条件1：天空光照 < 12（有遮挡）
        if (mob.level().getBrightness(LightLayer.SKY, pos) < 12) {
            return true;
        }
        // 条件2：头顶1~3格内有方块（如屋檐、树叶）
        for (int y = 1; y <= 3; y++) {
            if (!mob.level().isEmptyBlock(pos.above(y))) {
                return true;
            }
        }
        return false;
    }
}
