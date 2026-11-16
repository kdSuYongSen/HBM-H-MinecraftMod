package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineSuperComputer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderSuperComputer extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      TileEntityMachineSuperComputer computer = (TileEntityMachineSuperComputer)tileEntity;
      this.bindTexture(ResourceManager.supercomputer_tex);
      ResourceManager.supercomputer.renderPart("Computer");
      if (!computer.didProcess) {
         GL11.glColor3f(0.0F, 0.0F, 0.0F);
      }

      float scroll = (float)(tileEntity.getWorldObj().getTotalWorldTime() % 20L) + interp;
      scroll /= 20.0F;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glDisable(2896);
      GL11.glPushAttrib(64);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      this.bindTexture(ResourceManager.supercomputer_scan_tex);
      GL11.glTranslatef(-scroll, 0.0F, 0.0F);
      ResourceManager.supercomputer.renderPart("Lights");
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_supercomputer);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.5, 0.0);
            GL11.glScaled(2.5, 2.5, 2.5);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glTranslated(-2.0, 0.0, 0.0);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glShadeModel(7425);
            RenderSuperComputer.this.bindTexture(ResourceManager.supercomputer_tex);
            ResourceManager.supercomputer.renderPart("Computer");
            RenderSuperComputer.this.bindTexture(ResourceManager.supercomputer_scan_tex);
            ResourceManager.supercomputer.renderPart("Lights");
            GL11.glShadeModel(7424);
         }
      };
   }
}
