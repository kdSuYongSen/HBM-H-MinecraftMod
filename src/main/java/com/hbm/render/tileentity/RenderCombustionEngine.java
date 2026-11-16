package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineCombustionEngine;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCombustionEngine extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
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

      GL11.glTranslated(-0.5, 0.0, 3.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.combustion_engine_tex);
      ResourceManager.combustion_engine.renderPart("Engine");
      TileEntityMachineCombustionEngine engine = (TileEntityMachineCombustionEngine)tile;
      Fluids.CD_Canister canister = engine.tank.getTankType().getContainer(Fluids.CD_Canister.class);
      if (canister != null) {
         int color = canister.color;
         float r = ((color & 0xFF0000) >> 16) / 256.0F;
         float g = ((color & 0xFF00) >> 8) / 256.0F;
         float b = ((color & 0xFF) >> 0) / 256.0F;
         GL11.glColor4f(r, g, b, 1.0F);
      }

      ResourceManager.combustion_engine.renderPart("Canister");
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glTranslated(1.0, 0.0, -2.6875);
      GL11.glRotated(engine.prevDoorAngle + (engine.doorAngle - engine.prevDoorAngle) * interp, 0.0, -1.0, 0.0);
      GL11.glTranslated(-1.0, 0.0, 2.6875);
      ResourceManager.combustion_engine.renderPart("Hatch");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_combustion_engine);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            GL11.glScaled(2.75, 2.75, 2.75);
         }

         @Override
         public void renderCommon() {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslated(0.0, 0.0, 2.75);
            GL11.glShadeModel(7425);
            RenderCombustionEngine.this.bindTexture(ResourceManager.combustion_engine_tex);
            ResourceManager.combustion_engine.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
