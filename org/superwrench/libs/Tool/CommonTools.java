package org.superwrench.libs.Tool;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

public class CommonTools {
    public static void runGameCommand(Level level, String command , Boolean isop){
        if(isop){
            if(level.isClientSide()) return;
            if(level instanceof ServerLevel levelS) {
                levelS.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), command);
            }
        }else {

            if(level.isClientSide()) return;
            if(level instanceof ServerLevel levelS) {
                levelS.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSuppressedOutput(), command);
            }
        }


    }

}
