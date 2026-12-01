// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderHTR3.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTR3;
import com.hbm.hashup.space.util.SpaceMath;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderHTR3 extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      if (tile instanceof TileEntityMachineHTR3) {
         TileEntityMachineHTR3 rocket = (TileEntityMachineHTR3)tile;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y - 3.0, z + 0.5);
         GL11.glEnable(2884);
         GL11.glEnable(2896);
         GL11.glShadeModel(7425);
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

         double t = rocket.lastTime + (rocket.time - rocket.lastTime) * interp;
         double swayTimer = t / 3.0 % (Math.PI * 4);
         double sway = (Math.sin(swayTimer) + Math.sin(swayTimer * 2.0) + Math.sin(swayTimer * 4.0) + 2.23255) * 0.5;
         double bellTimer = t / 5.0 % (Math.PI * 4);
         double h = (Math.sin(bellTimer + Math.PI) + Math.sin(bellTimer * 1.5)) / 1.90596;
         double v = (Math.sin(bellTimer) + Math.sin(bellTimer * 1.5)) / 1.90596;
         double pistonTimer = t / 5.0 % (Math.PI * 2);
         double piston = SpaceMath.sps(pistonTimer);
         double rotorTimer = t / 5.0 % (Math.PI * 16);
         double rotor = (SpaceMath.sps(rotorTimer) + rotorTimer / 2.0 - 1.0) / 25.1327412287;
         double turbine = t % 100.0 / 100.0;
         this.bindTexture(ResourceManager.lpw2_tex);
         SpaceResources.htr3.renderPart("Center");
         SpaceResources.htr3.renderOnly(new String[]{"PipeL1", "PipeL2", "PipeR1", "PipeR2"});
         renderMainAssembly(sway, h, v, piston, rotor, turbine);
         double coverTimer = t / 5.0 % (Math.PI * 4);
         double cover = (Math.sin(coverTimer) + Math.sin(coverTimer * 2.0) + Math.sin(coverTimer * 4.0)) * 0.5;
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.0, -cover * 0.125);
         SpaceResources.htr3.renderOnly(new String[]{"CoverTop", "CoverBottom"});
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.0, 3.5);
         GL11.glScaled(1.0, 1.0, (3.0 + cover * 0.125) / 3.0);
         GL11.glTranslated(0.0, 0.0, -3.5);
         SpaceResources.htr3.renderOnly(new String[]{"SuspensionBottom", "SuspensionTop"});
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }

   public static void renderMainAssembly(double sway, double h, double v, double piston, double rotor, double turbine) {
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -sway * 0.125);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, piston * 0.375 + 0.375);
      SpaceResources.htr3.renderPart("Piston");
      GL11.glPopMatrix();
      renderBell(h, v);
      GL11.glPopMatrix();
      renderShroud(h, v);
   }

   public static void renderBell(double h, double v) {
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 3.5, -1.0);
      double magnitude = 2.0;
      GL11.glRotated(v * magnitude, 0.0, 1.0, 0.0);
      GL11.glRotated(h * magnitude, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.5, 1.0);
      SpaceResources.htr3.renderPart("Engine");
      GL11.glPopMatrix();
   }

   public static void renderShroud(double h, double v) {
      double magnitude = 0.125;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, -h * magnitude, 0.0);
      SpaceResources.htr3.renderPart("ShroudH");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(v * magnitude, 0.0, 0.0);
      SpaceResources.htr3.renderPart("ShroudV");
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_htr3);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(2.5, 2.5, 2.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderHTR3.this.bindTexture(ResourceManager.lpw2_tex);
            SpaceResources.htr3.renderAllExcept(new String[]{"ExhaustVacuum"});
            GL11.glShadeModel(7424);
         }
      };
   }
}
