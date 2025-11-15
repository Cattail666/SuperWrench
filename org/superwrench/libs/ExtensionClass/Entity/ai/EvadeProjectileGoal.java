package org.superwrench.libs.ExtensionClass.Entity.ai;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

public class EvadeProjectileGoal extends Goal {
    private final PathfinderMob mob;
    private final double evadePower;
    private final double detectionRadius;
    private final int maxProjectileAge; // 最大投射物年龄（ticks）
    private final int cooldownTicks;
    private int cooldown = 0;

    public EvadeProjectileGoal(PathfinderMob mob, double evadePower, double detectionRadius, int maxProjectileAge, int cooldownTicks) {
        this.mob = mob;
        this.evadePower = evadePower;
        this.detectionRadius = detectionRadius;
        this.maxProjectileAge = maxProjectileAge * 20;
        this.cooldownTicks = cooldownTicks;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }

        List<Entity> entities = mob.level().getEntities(mob, mob.getBoundingBox().inflate(detectionRadius));
        for (Entity e : entities) {
            if (e instanceof Projectile proj) {
                // 只考虑“年轻”的投射物（刚发射不久）
                if (proj.tickCount < maxProjectileAge) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void start() {
        double angle = mob.getRandom().nextFloat() * Math.PI * 2;
        double dx = Math.cos(angle);
        double dz = Math.sin(angle);

        Vec3 current = mob.getDeltaMovement();
        mob.setDeltaMovement(new Vec3(dx * evadePower, current.y, dz * evadePower));
        cooldown = cooldownTicks;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }
}