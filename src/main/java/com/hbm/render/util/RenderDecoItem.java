package com.hbm.render.util;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderDecoItem extends RenderItem {
   private static final ResourceLocation RES_ITEM_GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
   private RenderBlocks renderBlocksRi = new RenderBlocks();

   public RenderDecoItem(TileEntitySpecialRenderer render) {
      this.setRenderManager(RenderManager.instance);
   }

   public byte getMiniBlockCount(ItemStack stack, byte original) {
      return 1;
   }

   public byte getMiniItemCount(ItemStack stack, byte original) {
      return 1;
   }

   public boolean shouldBob() {
      return false;
   }

   public boolean shouldSpreadItems() {
      return false;
   }

   public void renderItemIntoGUI(FontRenderer fontRenderer, TextureManager texManager, ItemStack itemStack, int x, int y, boolean renderEffect) {
      if (itemStack.getItemSpriteNumber() == 0 && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(itemStack.getItem()).getRenderType())) {
         this.renderItemIntoGUIBlock(fontRenderer, texManager, itemStack, x, y, renderEffect);
      } else {
         Item item = itemStack.getItem();
         int meta = itemStack.getItemDamage();
         ResourceLocation loc = itemStack.getItem().requiresMultipleRenderPasses()
            ? (item.getSpriteNumber() == 0 ? TextureMap.locationBlocksTexture : TextureMap.locationItemsTexture)
            : texManager.getResourceLocation(itemStack.getItemSpriteNumber());

         for (int i = 0; i < item.getRenderPasses(meta); i++) {
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            texManager.bindTexture(loc);
            IIcon icon = itemStack.getItem().requiresMultipleRenderPasses() ? item.getIcon(itemStack, i) : itemStack.getIconIndex();
            if (icon != null) {
               int color = itemStack.getItem().getColorFromItemStack(itemStack, i);
               float r = (color >> 16 & 0xFF) / 255.0F;
               float g = (color >> 8 & 0xFF) / 255.0F;
               float b = (color & 0xFF) / 255.0F;
               if (this.renderWithColor) {
                  GL11.glColor4f(r, g, b, 1.0F);
               }

               GL11.glEnable(32823);
               GL11.glPolygonOffset(-1.0F, -1.0F);
               GL11.glDisable(2896);
               GL11.glEnable(3042);
               GL11.glEnable(3008);
               this.renderIcon(x, y, icon, 16, 16);
               GL11.glDisable(3008);
               GL11.glDisable(3042);
               GL11.glEnable(2896);
               if (renderEffect && itemStack.hasEffect(i)) {
                  this.renderEffect(texManager, x, y);
               }

               GL11.glDisable(32823);
            }
         }
      }
   }

   public void renderEffect(TextureManager manager, int x, int y) {
      GL11.glDepthFunc(514);
      GL11.glDisable(2896);
      GL11.glDepthMask(false);
      manager.bindTexture(RES_ITEM_GLINT);
      GL11.glEnable(3008);
      GL11.glEnable(3042);
      GL11.glColor4f(0.5F, 0.25F, 0.8F, 1.0F);
      this.renderGlint(x, y, 16, 16);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glDisable(3008);
      GL11.glEnable(2896);
      GL11.glDepthFunc(515);
   }

   private void renderGlint(int x, int y, int w, int h) {
      for (int i = 0; i < 2; i++) {
         OpenGlHelper.glBlendFunc(772, 1, 0, 0);
         float uScale = 0.00390625F;
         float vScale = 0.00390625F;
         float u = (float)(Minecraft.getSystemTime() % (3000 + i * 1873)) / (3000.0F + i * 1873) * 256.0F;
         float v = 0.0F;
         float hScale = i < 1 ? 4.0F : -1.0F;
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(x + 0, y + h, 0.0, (u + h * hScale) * uScale, (v + h) * vScale);
         tessellator.addVertexWithUV(x + w, y + h, 0.0, (u + w + h * hScale) * uScale, (v + h) * vScale);
         tessellator.addVertexWithUV(x + w, y + 0, 0.0, (u + w) * uScale, (v + 0.0F) * vScale);
         tessellator.addVertexWithUV(x + 0, y + 0, 0.0, (u + 0.0F) * uScale, (v + 0.0F) * vScale);
         tessellator.draw();
      }
   }

   private void renderItemIntoGUIBlock(FontRenderer fontRenderer, TextureManager texManager, ItemStack itemStack, int x, int y, boolean renderEffect) {
      texManager.bindTexture(TextureMap.locationBlocksTexture);
      Block block = Block.getBlockFromItem(itemStack.getItem());
      if (block.getRenderBlockPass() != 0) {
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      } else {
         GL11.glAlphaFunc(516, 0.5F);
         GL11.glDisable(3042);
      }

      GL11.glPushMatrix();
      GL11.glTranslatef(x - 2, y + 3, this.zLevel - 3.0F);
      GL11.glScalef(10.0F, 10.0F, 10.0F);
      GL11.glTranslatef(1.0F, 0.5F, 1.0F);
      GL11.glScalef(1.0F, 1.0F, -1.0F);
      GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
      int color = itemStack.getItem().getColorFromItemStack(itemStack, 0);
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      if (this.renderWithColor) {
         GL11.glColor4f(r * 1.0F, g * 1.0F, b * 1.0F, 1.0F);
      }

      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glEnable(32823);
      GL11.glPolygonOffset(-1.0F, -1.0F);
      this.renderBlocksRi.useInventoryTint = this.renderWithColor;
      this.renderBlocksRi.renderBlockAsItem(block, itemStack.getItemDamage(), 1.0F);
      this.renderBlocksRi.useInventoryTint = true;
      GL11.glDisable(32823);
      if (block.getRenderBlockPass() == 0) {
         GL11.glAlphaFunc(516, 0.1F);
      }

      GL11.glPopMatrix();
   }
}
