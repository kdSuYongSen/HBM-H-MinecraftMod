// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderDysonLauncher.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonLauncher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderDysonLauncher extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      TileEntityDysonLauncher launcher = (TileEntityDysonLauncher)tileEntity;
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.dyson_spinlaunch_tex);
      SpaceResources.dyson_spinlaunch.renderPart("Launch");
      float t = launcher.lastRotation + (launcher.rotation - launcher.lastRotation) * f;
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 8.5F, 0.0F);
      GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(t, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-45.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, -8.5F, 0.0F);
      SpaceResources.dyson_spinlaunch.renderPart("The_Thing_That_Rotates");
      if (launcher.satCount > 0 && !launcher.isSpinningDown) {
         SpaceResources.dyson_spinlaunch.renderPart("Payload");
      }

      GL11.glPopMatrix();
      if (launcher.isSpinningDown) {
         float p = launcher.payloadTicks + f;
         GL11.glTranslatef(1.0F, 8.5F, 0.0F);
         GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(p * 10.0F, 0.0F, 0.0F);
         GL11.glRotatef(-45.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -8.5F, 0.0F);
         SpaceResources.dyson_spinlaunch.renderPart("Payload");
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.25, 0.25, 0.25);
            GL11.glShadeModel(7425);
            RenderDysonLauncher.this.bindTexture(SpaceResources.dyson_spinlaunch_tex);
            SpaceResources.dyson_spinlaunch.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.dyson_launcher);
   }
}
