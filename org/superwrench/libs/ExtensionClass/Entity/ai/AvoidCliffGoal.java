package org.superwrench.libs.ExtensionClass.Entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;

import java.util.EnumSet;

public class AvoidCliffGoal extends Goal {
    private final Mob mob;
    private final int lookAheadBlocks; // 向前探测多少格
    private BlockPos retreatTarget = null;

    public AvoidCliffGoal(Mob mob, int lookAhead) {
        this.mob = mob;
        this.lookAheadBlocks = Math.max(1, lookAhead);
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public AvoidCliffGoal(Mob mob) {
        this(mob, 2); // 默认探测前方 2 格
    }

    @Override
    public boolean canUse() {
        // 只有在生物正在移动（有路径）时才检查悬崖
        Path path = mob.getNavigation().getPath();
        if (path == null || path.isDone()) {
            return false;
        }

        // 检查前方几个路径点是否安全
        if (isPathLeadingToCliff(path)) {
            // 找一个后方安全点
            retreatTarget = findRetreatPosition();
            return retreatTarget != null;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (retreatTarget != null) {
            mob.getNavigation().moveTo(retreatTarget.getX() + 0.5, retreatTarget.getY(), retreatTarget.getZ() + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        retreatTarget = null;
    }

    // 检查路径前方是否通向悬崖
    private boolean isPathLeadingToCliff(Path path) {
        // 检查接下来的几个节点
        int nodeCount = Math.min(lookAheadBlocks + 1, path.getNodeCount());
        for (int i = 0; i < nodeCount; i++) {
            var node = path.getNode(i);
            BlockPos pos = new BlockPos(node.x, node.y, node.z);

            // 检查该位置下方是否有支撑（至少 1 格实心方块）
            if (!hasSupportBelow(pos, 1)) {
                return true; // 发现悬崖！
            }
        }
        return false;
    }

    // 在生物后方找一个安全点（用于后退）
    private BlockPos findRetreatPosition() {
        BlockPos current = mob.blockPosition();
        // 尝试后退 1~2 格（朝向反方向）
        double dx = mob.getX() - mob.xo; // 当前移动方向
        double dz = mob.getZ() - mob.zo;

        if (dx == 0 && dz == 0) {
            // 如果没动，随机选一个方向后退
            dx = mob.getRandom().nextBoolean() ? 1 : -1;
            dz = mob.getRandom().nextBoolean() ? 1 : -1;
        }

        // 反方向
        dx = -dx;
        dz = -dz;

        for (int dist = 1; dist <= 3; dist++) {
            BlockPos candidate = current.offset(
                    (int) Math.signum(dx) * dist,
                    0,
                    (int) Math.signum(dz) * dist
            );
            if (isSafeGround(candidate)) {
                return candidate;
            }
        }

        // 如果后方没路，尝试左右
        int[][] offsets = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        for (int[] off : offsets) {
            BlockPos candidate = current.offset(off[0], 0, off[1]);
            if (isSafeGround(candidate)) {
                return candidate;
            }
        }

        return null;
    }

    // 检查脚下是否有足够支撑（防止站在草/栅栏上掉下去）
    private boolean hasSupportBelow(BlockPos pos, int depth) {
        for (int i = 1; i <= depth; i++) {
            BlockPos below = pos.below(i);
            if (mob.level().getBlockState(below).isSolidRender(mob.level(), below)) {
                return true;
            }
        }
        return false;
    }

    // 检查是否为安全地面（可站立 + 有支撑）
    private boolean isSafeGround(BlockPos pos) {
        return mob.level().isEmptyBlock(pos) && hasSupportBelow(pos, 1);
    }
}
