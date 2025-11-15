package org.superwrench.libs.Misc;

import net.minecraft.world.food.FoodProperties;

public class FoodPropertiesBuilder {
    public static FoodProperties.Builder NewFoodProperties(int nutrition){
        return new FoodProperties.Builder().nutrition(nutrition);
    }
}
