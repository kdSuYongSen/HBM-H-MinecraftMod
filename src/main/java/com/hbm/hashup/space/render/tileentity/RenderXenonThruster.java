// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderXenonThruster.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityXenonThruster;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderXenonThruster extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      if (te instanceof TileEntityXenonThruster) {
         TileEntityXenonThruster rocket = (TileEntityXenonThruster)te;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y - 1.0, z + 0.5);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         switch (te.getBlockMetadata() - 10) {
            case 2:
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 3:
               GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 4:
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 5:
               GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
         }

         GL11.glTranslated(0.0, 0.0, -0.5);
         float trailStretch = te.getWorldObj().rand.nextFloat();
         trailStretch = 1.2F - trailStretch * trailStretch * 0.2F;
         trailStretch *= rocket.thrustAmount;
         GL11.glShadeModel(7425);
         this.bindTexture(SpaceResources.xenon_thruster_tex);
         SpaceResources.xenon_thruster.renderPart("Thruster");
         if (trailStretch > 0.0F) {
            GL11.glColor4d(1.0, 1.0, 1.0, rocket.thrustAmount);
            GL11.glDisable(2884);
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glPushAttrib(64);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GL11.glDepthMask(false);
            GL11.glTranslatef(0.0F, 0.0F, -1.0F);
            GL11.glScalef(1.0F, 1.0F, trailStretch);
            GL11.glTranslatef(0.0F, 0.0F, 1.0F);
            this.bindTexture(SpaceResources.xenon_exhaust_tex);
            SpaceResources.xenon_thruster.renderPart("Exhaust");
            GL11.glDepthMask(true);
            GL11.glPopAttrib();
            GL11.glEnable(2896);
            GL11.glEnable(2884);
            GL11.glDisable(3042);
            GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
         }

         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_xenon_thruster);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(4.0, 4.0, 4.0);
         }

         @Override
         public void renderCommon() {
            GL11.glShadeModel(7425);
            RenderXenonThruster.this.bindTexture(SpaceResources.xenon_thruster_tex);
            SpaceResources.xenon_thruster.renderPart("Thruster");
            GL11.glShadeModel(7424);
         }
      };
   }
}
