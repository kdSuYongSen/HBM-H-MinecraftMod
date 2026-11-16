package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineDiesel;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderDieselGen extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata()) {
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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.dieselgen_tex);
      TileEntityMachineDiesel engine = (TileEntityMachineDiesel)tile;
      ResourceManager.dieselgen.renderPart("Generator");
      if (engine.isOn && engine.hasAcceptableFuel() && engine.tank.getFill() > 0) {
         double swingSide = Math.sin(System.currentTimeMillis() / 50.0) * 0.005;
         double swingFront = Math.sin(System.currentTimeMillis() / 25.0) * 0.005;
         GL11.glTranslated(swingFront, 0.0, swingSide);
      }

      ResourceManager.dieselgen.renderPart("Engine");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_diesel);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.5, 0.0);
            double scale = 5.0;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(2.0, 2.0, 2.0);
            GL11.glShadeModel(7425);
            RenderDieselGen.this.bindTexture(ResourceManager.dieselgen_tex);
            ResourceManager.dieselgen.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
