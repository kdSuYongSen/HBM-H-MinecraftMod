package com.hbm.render.item.block;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRenderBlock implements IItemRenderer {
   private final Block[] blocks;
   private RenderBlocks renderBlocks = new RenderBlocks();

   public ItemRenderBlock(Block... blocks) {
      this.blocks = blocks;
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glTranslatef(0.5F, 0.5F, 0.5F);
      }

      TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
      textureManager.bindTexture(textureManager.getResourceLocation(0));
      this.renderBlocks.renderBlockAsItem(this.blocks[item.getItemDamage()], 0, 1.0F);
   }
}
