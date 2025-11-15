package org.superwrench.libs.ExtensionClass.Entity.attributesBuild;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

public class builder {
    public static AttributeSupplier.Builder setBaseBossAttribute(float maxBlood, float move_speed, float attack_damage, float follow_range, float armor_value){
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxBlood)          // 200 血（100颗心）
                .add(Attributes.MOVEMENT_SPEED, move_speed)       // 移动速度
                .add(Attributes.FOLLOW_RANGE, follow_range)         // 追踪距离
                .add(Attributes.ATTACK_DAMAGE, attack_damage)        // 攻击伤害
                .add(Attributes.ARMOR,armor_value);
    }
    public static AttributeSupplier.Builder setBaseAttribute(float maxBlood, float move_speed, float attack_damage, float armor_value){
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxBlood)
                .add(Attributes.MOVEMENT_SPEED, move_speed)
                .add(Attributes.ATTACK_DAMAGE, attack_damage)
                .add(Attributes.ARMOR,armor_value);
    }
    public static AttributeSupplier.Builder setAnimalAttribute(float maxBlood, float move_speed,float armor_value){
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxBlood)
                .add(Attributes.MOVEMENT_SPEED, move_speed)
                .add(Attributes.ARMOR,armor_value);
    }
    public static AttributeSupplier.Builder setSimpleAttribute(float maxBlood, float move_speed){
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxBlood)
                .add(Attributes.MOVEMENT_SPEED, move_speed);
    }

}
