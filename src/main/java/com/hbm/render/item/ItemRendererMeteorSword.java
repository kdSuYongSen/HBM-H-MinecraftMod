package com.hbm.render.item;

import com.hbm.render.util.RenderItemStack;
import com.hbm.render.util.RenderMiscEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRendererMeteorSword implements IItemRenderer {
   float r;
   float g;
   float b;

   public ItemRendererMeteorSword(float r, float g, float b) {
      this.r = r;
      this.g = g;
      this.b = b;
   }

   public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
      return type != ItemRenderType.ENTITY;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      GL11.glPushMatrix();
      RenderHelper.enableGUIStandardItemLighting();
      switch (type) {
         case EQUIPPED_FIRST_PERSON:
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.5, 0.5, 0.0);
            GL11.glTranslated(-0.5, -0.5, 0.0);
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.5, 0.5, 0.0);
            GL11.glScaled(2.72, 2.72, 1.36);
            GL11.glTranslated(-0.5, -0.5, 0.25);
            break;
         case EQUIPPED:
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.2, 0.55, 0.0);
            GL11.glRotated(45.0, 0.0, 0.0, 1.0);
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-45.0, 0.0, 0.0, 1.0);
            GL11.glScaled(1.7, 1.7, 0.85);
         case INVENTORY:
      }

      if (data.length > 1 && data[1] instanceof EntityLivingBase) {
         EntityLivingBase entity = (EntityLivingBase)data[1];
         IIcon iicon = entity.getItemIcon(item, 0);
         if (iicon == null) {
            return;
         }

         Minecraft.getMinecraft().getTextureManager().bindTexture(Minecraft.getMinecraft().getTextureManager().getResourceLocation(item.getItemSpriteNumber()));
         TextureUtil.func_152777_a(false, false, 1.0F);
         Tessellator tessellator = Tessellator.instance;
         ItemRenderer.renderItemIn2D(
            tessellator, iicon.getMaxU(), iicon.getMinV(), iicon.getMinU(), iicon.getMaxV(), iicon.getIconWidth(), iicon.getIconHeight(), 0.0625F
         );
         this.renderGlint3D(tessellator, 0.0625F);
      } else {
         RenderItemStack.renderItemStackNoEffect(0, 0, 0.0F, item);
         this.renderGlintFlat();
      }

      GL11.glPopMatrix();
   }

   public void renderGlintFlat() {
      Minecraft mc = Minecraft.getMinecraft();
      mc.renderEngine.bindTexture(RenderMiscEffects.glint);
      GL11.glDepthFunc(514);
      GL11.glDisable(2896);
      GL11.glDepthMask(false);
      GL11.glEnable(3008);
      GL11.glEnable(3042);

      for (int j1 = 0; j1 < 2; j1++) {
         OpenGlHelper.glBlendFunc(772, 1, 0, 0);
         float scaleU = 0.00390625F;
         float scaleV = 0.00390625F;
         float anim = (float)(Minecraft.getSystemTime() % (3000 + j1 * 1873)) / (3000.0F + j1 * 1873) * 256.0F;
         float offsetV = 0.0F;
         Tessellator tessellator = Tessellator.instance;
         float sizeMultU = 4.0F;
         if (j1 == 1) {
            sizeMultU = -1.0F;
         }

         float in = 0.36F;
         GL11.glColor4f(this.r * in, this.g * in, this.b * in, 1.0F);
         int x = 0;
         int sizeX = 16;
         int y = 0;
         int sizeY = 16;
         int zLevel = 0;
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(x + 0, y + sizeY, zLevel, (anim + sizeY * sizeMultU) * scaleU, (offsetV + sizeY) * scaleV);
         tessellator.addVertexWithUV(x + sizeX, y + sizeY, zLevel, (anim + sizeX + sizeY * sizeMultU) * scaleU, (offsetV + sizeY) * scaleV);
         tessellator.addVertexWithUV(x + sizeX, y + 0, zLevel, (anim + sizeX) * scaleU, (offsetV + 0.0F) * scaleV);
         tessellator.addVertexWithUV(x + 0, y + 0, zLevel, (anim + 0.0F) * scaleU, (offsetV + 0.0F) * scaleV);
         tessellator.draw();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glDisable(3008);
      GL11.glEnable(2896);
      GL11.glDepthFunc(515);
   }

   public void renderGlint3D(Tessellator tessellator, float depth) {
      Minecraft mc = Minecraft.getMinecraft();
      mc.renderEngine.bindTexture(RenderMiscEffects.glint);
      GL11.glDepthFunc(514);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glBlendFunc(768, 1);
      float in = 0.36F;
      GL11.glColor4f(this.r * in, this.g * in, this.b * in, 1.0F);
      GL11.glMatrixMode(5890);
      GL11.glPushMatrix();
      float scale = 0.125F;
      GL11.glScalef(scale, scale, scale);
      float offset = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F;
      GL11.glTranslatef(offset, 0.0F, 0.0F);
      GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
      ItemRenderer.renderItemIn2D(tessellator, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, depth);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glScalef(scale, scale, scale);
      offset = (float)(Minecraft.getSystemTime() % 4873L) / 4873.0F * 8.0F;
      GL11.glTranslatef(-offset, 0.0F, 0.0F);
      GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
      ItemRenderer.renderItemIn2D(tessellator, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, depth);
      GL11.glPopMatrix();
      GL11.glMatrixMode(5888);
      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glDepthFunc(515);
   }
}
