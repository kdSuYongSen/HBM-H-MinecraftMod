package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineTurbofan;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderTurbofan extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      TileEntityMachineTurbofan turbo = (TileEntityMachineTurbofan)tileEntity;
      float spin = turbo.lastSpin + (turbo.spin - turbo.lastSpin) * interp;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.turbofan_tex);
      ResourceManager.turbofan.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotated(spin, 0.0, 0.0, -1.0);
      GL11.glTranslated(0.0, -1.5, 0.0);
      ResourceManager.turbofan.renderPart("Blades");
      GL11.glPopMatrix();
      if (turbo.afterburner == 0) {
         this.bindTexture(ResourceManager.turbofan_back_tex);
      } else {
         this.bindTexture(ResourceManager.turbofan_afterburner_tex);
      }

      ResourceManager.turbofan.renderPart("Afterburner");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_turbofan);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glScaled(2.25, 2.25, 2.25);
         }

         @Override
         public void renderCommon() {
            GL11.glShadeModel(7425);
            RenderTurbofan.this.bindTexture(ResourceManager.turbofan_tex);
            ResourceManager.turbofan.renderPart("Body");
            ResourceManager.turbofan.renderPart("Blades");
            RenderTurbofan.this.bindTexture(ResourceManager.turbofan_back_tex);
            ResourceManager.turbofan.renderPart("Afterburner");
            GL11.glShadeModel(7424);
         }
      };
   }
}
