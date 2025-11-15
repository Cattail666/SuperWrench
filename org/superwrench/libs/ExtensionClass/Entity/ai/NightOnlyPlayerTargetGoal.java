package org.superwrench.libs.ExtensionClass.Entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class NightOnlyPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
    public NightOnlyPlayerTargetGoal(Mob mob) {
        super(mob, Player.class, true);
    }

    @Override
    public boolean canUse() {
        return !mob.level().isDay() && super.canUse(); // 只在夜晚攻击
    }
}
