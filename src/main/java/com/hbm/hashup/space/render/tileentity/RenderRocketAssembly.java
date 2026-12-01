// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderRocketAssembly.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.render.util.SpaceMissilePronter;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineRocketAssembly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderRocketAssembly extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float f) {
      if (tileentity instanceof TileEntityMachineRocketAssembly) {
         TileEntityMachineRocketAssembly te = (TileEntityMachineRocketAssembly)tileentity;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y - 2.0, z + 0.5);
         GL11.glEnable(2896);
         GL11.glEnable(2884);
         switch (te.getBlockMetadata()) {
            case 2:
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 3:
               GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 4:
               GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 5:
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         }

         this.bindTexture(SpaceResources.rocket_assembly_tex);
         SpaceResources.rocket_assembly.renderPart("Base");
         if (te.rocket != null && te.rocket.extraIssues.size() == 0) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 2.95F, 0.0F);
            if (te.rocket.stages.size() > 0) {
               RocketStruct.RocketStage stage = te.rocket.stages.get(0);
               if (stage.thruster != null) {
                  GL11.glTranslated(0.0, -stage.thruster.height, 0.0);
               }
            }

            SpaceMissilePronter.prontRocket(te.rocket, Minecraft.getMinecraft().getTextureManager(), false);
            GL11.glPopMatrix();
            this.bindTexture(SpaceResources.rocket_assembly_tex);

            for (int i = 0; i < te.rocket.stages.size(); i++) {
               RocketStruct.RocketStage stage = te.rocket.stages.get(i);
               RocketStruct.RocketStage nextStage = i < te.rocket.stages.size() - 1 ? te.rocket.stages.get(i + 1) : null;
               double targetHeight = 0.0;
               if (stage.fuselage != null) {
                  targetHeight += stage.fuselage.height * stage.getStack();
               }

               if (nextStage != null && nextStage.thruster != null) {
                  targetHeight += nextStage.thruster.height;
               }

               while (targetHeight > 1.0) {
                  GL11.glTranslated(0.0, 1.0, 0.0);
                  SpaceResources.rocket_assembly.renderPart("Support");
                  targetHeight--;
               }

               GL11.glTranslated(0.0, targetHeight, 0.0);
               SpaceResources.rocket_assembly.renderPart("Level");
            }
         }

         GL11.glPopMatrix();
      }
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            GL11.glScaled(2.0, 2.0, 2.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.55, 0.55, 0.55);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderRocketAssembly.this.bindTexture(SpaceResources.rocket_assembly_tex);
            SpaceResources.rocket_assembly.renderPart("Base");
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_rocket_assembly);
   }
}
