package com.hbm.render.item;

import com.hbm.items.special.ItemHot;
import com.hbm.render.util.RenderItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRendererHot implements IItemRenderer {
   public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
      return type == ItemRenderType.INVENTORY;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      GL11.glPushMatrix();
      RenderHelper.enableGUIStandardItemLighting();
      Minecraft mc = Minecraft.getMinecraft();
      RenderItemStack.renderItem.renderItemIntoGUI(mc.fontRenderer, mc.renderEngine, item, 0, 0);
      double h = ItemHot.getHeat(item);
      if (h > 0.0) {
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, (float)h);
         RenderItem.getInstance().renderIcon(0, 0, ((ItemHot)item.getItem()).hotIcon, 16, 16);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }

      GL11.glPopMatrix();
   }
}
