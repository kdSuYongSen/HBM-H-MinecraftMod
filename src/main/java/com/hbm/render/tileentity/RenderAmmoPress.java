package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineAmmoPress;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderAmmoPress extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      TileEntityMachineAmmoPress tile = (TileEntityMachineAmmoPress)tileEntity;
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

      float press = tile.prevPress + (tile.press - tile.prevPress) * f;
      float lift = tile.prevLift + (tile.lift - tile.prevLift) * f;
      this.bindTexture(ResourceManager.ammo_press_tex);
      ResourceManager.ammo_press.renderPart("Frame");
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, -press * 0.25F, 0.0F);
      ResourceManager.ammo_press.renderPart("Press");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, lift * 0.5F - 0.5F, 0.0F);
      ResourceManager.ammo_press.renderPart("Shells");
      if (tile.animState == TileEntityMachineAmmoPress.AnimationState.RETRACTING || tile.animState == TileEntityMachineAmmoPress.AnimationState.LOWERING) {
         ResourceManager.ammo_press.renderPart("Bullets");
      }

      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_ammo_press);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.5, 0.0);
            GL11.glScaled(5.0, 5.0, 5.0);
         }

         @Override
         public void renderCommon() {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            RenderAmmoPress.this.bindTexture(ResourceManager.ammo_press_tex);
            ResourceManager.ammo_press.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
