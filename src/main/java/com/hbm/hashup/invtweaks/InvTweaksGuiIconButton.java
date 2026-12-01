package com.hbm.hashup.invtweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class InvTweaksGuiIconButton extends InvTweaksGuiTooltipButton {
   protected InvTweaksConfigManager cfgManager;
   private boolean useCustomTexture;
   private static ResourceLocation resourceButtonCustom = new ResourceLocation("inventorytweaks", "textures/gui/button10px.png");
   private static ResourceLocation resourceButtonDefault = new ResourceLocation("textures/gui/widgets.png");

   public InvTweaksGuiIconButton(
      InvTweaksConfigManager cfgManager, int id, int x, int y, int w, int h, String displayString, String tooltip, boolean useCustomTexture
   ) {
      super(id, x, y, w, h, displayString, tooltip);
      this.cfgManager = cfgManager;
      this.useCustomTexture = useCustomTexture;
   }

   @Override
   public void drawButton(Minecraft minecraft, int i, int j) {
      super.drawButton(minecraft, i, j);
      int k = this.getHoverState(this.isMouseOverButton(i, j));
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (this.useCustomTexture) {
         minecraft.getTextureManager().bindTexture(resourceButtonCustom);
         this.drawTexturedModalRect(this.xPosition, this.yPosition, (k - 1) * 10, 0, this.width, this.height);
      } else {
         minecraft.getTextureManager().bindTexture(resourceButtonDefault);
         this.drawTexturedModalRect(this.xPosition, this.yPosition, 1, 46 + k * 20 + 1, this.width / 2, this.height / 2);
         this.drawTexturedModalRect(
            this.xPosition,
            this.yPosition + this.height / 2,
            1,
            46 + k * 20 + 20 - this.height / 2 - 1,
            this.width / 2,
            this.height / 2
         );
         this.drawTexturedModalRect(
            this.xPosition + this.width / 2,
            this.yPosition,
            200 - this.width / 2 - 1,
            46 + k * 20 + 1,
            this.width / 2,
            this.height / 2
         );
         this.drawTexturedModalRect(
            this.xPosition + this.width / 2,
            this.yPosition + this.height / 2,
            200 - this.width / 2 - 1,
            46 + k * 20 + 19 - this.height / 2,
            this.width / 2,
            this.height / 2
         );
      }
   }
}
