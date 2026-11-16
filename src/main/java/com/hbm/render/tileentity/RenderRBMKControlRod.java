package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlManual;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderRBMKControlRod extends TileEntitySpecialRenderer {
   private ResourceLocation[] textures = new ResourceLocation[]{
      new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control_red.png"),
      new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control_yellow.png"),
      new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control_green.png"),
      new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control_blue.png"),
      new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control_purple.png")
   };
   private ResourceLocation textureStandard = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control.png");
   private ResourceLocation textureAuto = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control_auto.png");

   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float i) {
      GL11.glPushMatrix();
      TileEntityRBMKControl control = (TileEntityRBMKControl)te;
      int offset = 1;
      int o = 1;

      while (o < 16 && te.getWorldObj().getBlock(te.xCoord, te.yCoord + o, te.zCoord) == te.getBlockType()) {
         offset = o++;
      }

      GL11.glTranslated(x + 0.5, y + offset, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      o = control.getWorldObj().getLightBrightnessForSkyBlocks(control.xCoord, control.yCoord + offset + 1, control.zCoord, 0);
      int lX = o % 65536;
      int lY = o / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX / 1.0F, lY / 1.0F);
      ResourceLocation texture = this.textureAuto;
      if (control instanceof TileEntityRBMKControlManual) {
         TileEntityRBMKControlManual crm = (TileEntityRBMKControlManual)control;
         if (crm.color == null) {
            texture = this.textureStandard;
         } else {
            texture = this.textures[crm.color.ordinal()];
         }
      }

      this.bindTexture(texture);
      double level = control.lastLevel + (control.level - control.lastLevel) * i;
      GL11.glTranslated(0.0, level, 0.0);
      ResourceManager.rbmk_rods_vbo.renderPart("Lid");
      GL11.glPopMatrix();
   }
}
