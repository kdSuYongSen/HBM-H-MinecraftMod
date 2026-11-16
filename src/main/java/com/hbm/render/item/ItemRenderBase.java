package com.hbm.render.item;

import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public abstract class ItemRenderBase implements IItemRenderer {
   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      switch (type) {
         case EQUIPPED:
         case EQUIPPED_FIRST_PERSON:
         case ENTITY:
         case INVENTORY:
            return true;
         default:
            return false;
      }
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.ENTITY && (helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION);
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      GL11.glPushMatrix();
      GL11.glEnable(2884);
      GL11.glEnable(3008);
      if (type == ItemRenderType.INVENTORY) {
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glTranslated(8.0, 10.0, 0.0);
         GL11.glRotated(-30.0, 1.0, 0.0, 0.0);
         GL11.glRotated(45.0, 0.0, 1.0, 0.0);
         GL11.glScaled(-1.0, -1.0, -1.0);
         this.renderInventory();
      } else {
         if (type != ItemRenderType.ENTITY) {
            GL11.glTranslated(0.5, 0.25, 0.0);
         } else {
            GL11.glScaled(1.5, 1.5, 1.5);
         }

         GL11.glScaled(0.25, 0.25, 0.25);
         if (type != ItemRenderType.EQUIPPED) {
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         }

         this.renderNonInv();
      }

      this.renderCommon();
      this.renderCommonWithStack(item);
      GL11.glPopMatrix();
   }

   public void renderNonInv() {
   }

   public void renderInventory() {
   }

   public void renderCommon() {
   }

   public void renderCommonWithStack(ItemStack item) {
   }
}
