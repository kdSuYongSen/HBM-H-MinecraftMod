package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityBlastDoor;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderBlastDoor extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      this.renderDoor((TileEntityBlastDoor)tileEntity, x, y, z, f);
   }

   public void renderDoor(TileEntityBlastDoor tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      if (tileEntity.getBlockMetadata() == 2) {
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      double timer;
      if (tileEntity.state == 0) {
         timer = getAnimationFromSysTime(5000L);
      } else if (tileEntity.state == 2) {
         timer = 0.0;
      } else if (tileEntity.isOpening) {
         timer = getAnimationFromSysTime(tileEntity.sysTime + 5000L - System.currentTimeMillis());
      } else {
         timer = getAnimationFromSysTime(System.currentTimeMillis() - tileEntity.sysTime);
      }

      this.bindTexture(ResourceManager.blast_door_base_tex);
      ResourceManager.blast_door_base.renderAll();
      GL11.glTranslated(0.0, 3.0, 0.0);
      this.bindTexture(ResourceManager.blast_door_block_tex);
      ResourceManager.blast_door_block.renderAll();
      GL11.glTranslated(0.0, -timer, 0.0);
      GL11.glTranslated(0.0, 2.0, 0.0);
      this.bindTexture(ResourceManager.blast_door_tooth_tex);
      ResourceManager.blast_door_tooth.renderAll();
      if (timer > 1.0) {
         this.bindTexture(ResourceManager.blast_door_slider_tex);
         ResourceManager.blast_door_slider.renderAll();
      }

      if (timer > 2.0) {
         GL11.glTranslated(0.0, 1.0, 0.0);
         this.bindTexture(ResourceManager.blast_door_slider_tex);
         ResourceManager.blast_door_slider.renderAll();
      }

      if (timer > 3.0) {
         GL11.glTranslated(0.0, 1.0, 0.0);
         this.bindTexture(ResourceManager.blast_door_slider_tex);
         ResourceManager.blast_door_slider.renderAll();
      }

      if (timer > 4.0) {
         GL11.glTranslated(0.0, 1.0, 0.0);
         this.bindTexture(ResourceManager.blast_door_slider_tex);
         ResourceManager.blast_door_slider.renderAll();
      }

      GL11.glPopMatrix();
   }

   private static double getAnimationFromSysTime(long time) {
      double duration = 5000.0;
      double extend = 5.0;
      return Math.max(Math.min((double)time, duration) / duration * extend, 0.0);
   }
}
