package org.superwrench.libs.ExtensionClass.Screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.adaptation.Ui.Menu.Hurricablock_menu;

public class CommonScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    public M MainMune;

    //该menu为客户端menu，所以需要menu里的数据需要使用DataSlot创建数据，然后set方法会自动发送数据包到客户端
    public CommonScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.MainMune = menu;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float v, int i, int i1) {

    }

    @Override
    protected void init() {
        super.init();
    }


    //默认从左往，并且从左上角0，0位置来裁剪，图片。
    public void renderColProcessBar(GuiGraphics guiGraphics ,ResourceLocation slotBarTexture, ResourceLocation slotCoverTexture, int inScreenX , int inScreenY,int startU, int startV, int endU, int endV, float percent, int offset){
        int energy_percent_new = (int)(percent * 100);
        //offset是你设置的图片的v(注意不是你画的图片的v，是你调用该函数时输入的starV)和遮盖条v之间的差距，这里offset起到制作精确计算能量百分比的作用，如果加上offset能量条将会更加精确
        if(offset == 0){
            guiGraphics.blit(slotBarTexture, inScreenX, inScreenY,startU, startV,endU,endV);
            guiGraphics.blit(slotCoverTexture, inScreenX, inScreenY, startU,startV, endU, endV-(endV*energy_percent_new)/100);

        }else if(offset > 0){
            guiGraphics.blit(slotBarTexture, inScreenX, inScreenY,startU, startV,endU,endV);
            int voffset = endV-offset;
            guiGraphics.blit(slotCoverTexture, inScreenX, inScreenY, startU,startV, endU, (voffset)-((voffset-offset)*energy_percent_new)/100);
        }
    }
    //默认从左往右
    public void renderRowProcessBar(GuiGraphics guiGraphics ,ResourceLocation slotBarTexture, ResourceLocation RateBarTexture, int thisBarWidth, int thisBarHeight, int inScreenX , int inScreenY, float percent){
        //doing..
    }


}
