package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineSatLink;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class RenderSatLink extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      TileEntityMachineSatLink link = (TileEntityMachineSatLink)tile;
      ForgeDirection dir = ForgeDirection.getOrientation(tile.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
      GL11.glTranslated((dir.offsetX + rot.offsetX) * 0.5, 0.0, (dir.offsetZ + rot.offsetZ) * 0.5);
      float r = link.prevRot + (link.rot - link.prevRot) * interp;
      float l = link.prevLift + (link.lift - link.prevLift) * interp;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.satlink_tex);
      ResourceManager.satlink.renderPart("Base");
      GL11.glRotated(r, 0.0, 1.0, 0.0);
      ResourceManager.satlink.renderPart("Rotor");
      GL11.glTranslated(0.0, 7.375, 0.0);
      GL11.glRotated(l, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -7.375, 0.0);
      ResourceManager.satlink.renderPart("Dish");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_satlink);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderSatLink.this.bindTexture(ResourceManager.satlink_tex);
            ResourceManager.satlink.renderPart("Base");
            GL11.glRotated(15.0, 0.0, 1.0, 0.0);
            ResourceManager.satlink.renderPart("Rotor");
            GL11.glTranslated(0.0, 7.375, 0.0);
            GL11.glRotated(-45.0, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.0, -7.375, 0.0);
            ResourceManager.satlink.renderPart("Dish");
            GL11.glShadeModel(7424);
         }
      };
   }
}
