package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.util.RenderDecoItem;
import com.hbm.tileentity.machine.TileEntityMachineOreSlopper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderOreSlopper extends TileEntitySpecialRenderer implements IItemRendererProvider {
   private RenderItem itemRenderer = new RenderDecoItem(this);

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityMachineOreSlopper slopper = (TileEntityMachineOreSlopper)tile;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.ore_slopper_tex);
      ResourceManager.ore_slopper.renderPart("Base");
      GL11.glPushMatrix();
      double slide = slopper.prevSlider + (slopper.slider - slopper.prevSlider) * interp;
      GL11.glTranslated(0.0, 0.0, slide * -3.0);
      ResourceManager.ore_slopper.renderPart("Slider");
      GL11.glPushMatrix();
      double extend = (slopper.prevBucket + (slopper.bucket - slopper.prevBucket) * interp) * 1.5;
      GL11.glTranslated(0.0, -MathHelper.clamp_double(extend - 0.25, 0.0, 1.25), 0.0);
      ResourceManager.ore_slopper.renderPart("Hydraulics");
      GL11.glTranslated(0.0, -MathHelper.clamp_double(extend, 0.0, 1.25), 0.0);
      ResourceManager.ore_slopper.renderPart("Bucket");
      if (slopper.animation == TileEntityMachineOreSlopper.SlopperAnimation.LIFTING) {
         GL11.glTranslated(0.0625, 4.3125, 2.0);
         GL11.glEnable(2896);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         ItemStack stack = new ItemStack(ModItems.bedrock_ore, 1, 0);
         EntityItem item = new EntityItem(null, 0.0, 0.0, 0.0, stack);
         item.getEntityItem().stackSize = 1;
         item.hoverStart = 0.0F;
         RenderItem.renderInFrame = true;
         GL11.glScaled(1.75, 1.75, 1.75);
         this.itemRenderer.doRender(item, 0.0, 0.0, 0.0, 0.0F, 0.0F);
         RenderItem.renderInFrame = false;
         this.bindTexture(ResourceManager.ore_slopper_tex);
      }

      GL11.glPopMatrix();
      GL11.glPopMatrix();
      double blades = slopper.prevBlades + (slopper.blades - slopper.prevBlades) * interp;
      GL11.glPushMatrix();
      GL11.glTranslated(0.375, 2.75, 0.0);
      GL11.glRotated(blades, 0.0, 0.0, 1.0);
      GL11.glTranslated(-0.375, -2.75, 0.0);
      ResourceManager.ore_slopper.renderPart("BladesLeft");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(-0.375, 2.75, 0.0);
      GL11.glRotated(-blades, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.375, -2.75, 0.0);
      ResourceManager.ore_slopper.renderPart("BladesRight");
      GL11.glPopMatrix();
      double fan = slopper.prevFan + (slopper.fan - slopper.prevFan) * interp;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.875, -1.0);
      GL11.glRotated(-fan, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.875, 1.0);
      ResourceManager.ore_slopper.renderPart("Fan");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_ore_slopper);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(3.75, 3.75, 3.75);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glShadeModel(7425);
            RenderOreSlopper.this.bindTexture(ResourceManager.ore_slopper_tex);
            ResourceManager.ore_slopper.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
