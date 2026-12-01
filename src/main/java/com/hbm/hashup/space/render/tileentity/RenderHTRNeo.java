// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderHTRNeo.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTRNeo;
import com.hbm.util.Clock;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderHTRNeo extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      if (tile instanceof TileEntityMachineHTRNeo) {
         TileEntityMachineHTRNeo rocket = (TileEntityMachineHTRNeo)tile;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y - 2.0, z + 0.5);
         GL11.glEnable(2896);
         switch (tile.getBlockMetadata() - 10) {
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

         float rot = rocket.prevRotor + (rocket.rotor - rocket.prevRotor) * interp;
         GL11.glShadeModel(7425);
         this.bindTexture(SpaceResources.htrf4_neo_tex);
         SpaceResources.htrf4_neo.renderOnly(new String[]{"Base", "Engine"});
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 2.5F, 0.0F);
         GL11.glRotatef(rot, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, -2.5F, 0.0F);
         SpaceResources.htrf4_neo.renderOnly(new String[]{"Rotor", "Rotor2"});
         GL11.glPopMatrix();
         float trailStretch = tile.getWorldObj().rand.nextFloat();
         trailStretch = 1.2F - trailStretch * trailStretch * 0.1F;
         trailStretch *= rocket.thrustAmount;
         if (trailStretch > 0.0F) {
            GL11.glColor4d(rocket.plasmaR, rocket.plasmaG, rocket.plasmaB, rocket.thrustAmount);
            GL11.glDisable(2884);
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glPushAttrib(64);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GL11.glDepthMask(false);
            GL11.glTranslatef(0.0F, 0.0F, 12.0F);
            GL11.glScalef(1.0F, 1.0F, trailStretch);
            GL11.glTranslatef(0.0F, 0.0F, -12.0F);
            this.bindTexture(SpaceResources.htrf4_exhaust_tex);
            SpaceResources.htrf4_neo.renderPart("Exhaust");
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            long time = Clock.get_ms();
            double sparkleSpin = time / 250.0 % 1.0;
            GL11.glBlendFunc(770, 1);
            GL11.glColor4d(rocket.plasmaR * 2.0F, rocket.plasmaG * 2.0F, rocket.plasmaB * 2.0F, rocket.thrustAmount * 0.75);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslated(0.0, sparkleSpin, 0.0);
            this.bindTexture(ResourceManager.fusion_plasma_sparkle_tex);
            SpaceResources.htrf4_neo.renderPart("Exhaust");
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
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
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_htrf4neo);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            GL11.glScaled(1.5, 1.5, 1.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderHTRNeo.this.bindTexture(SpaceResources.htrf4_neo_tex);
            SpaceResources.htrf4_neo.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
