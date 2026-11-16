package com.hbm.render.item;

import com.hbm.render.util.RenderItemStack;
import com.hbm.render.util.RenderMiscEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRenderTransformer implements IItemRenderer {
   double[] rtp;
   double[] ttp;
   double[] stp;
   double[] rfp;
   double[] tfp;
   double[] sfp;
   double[] rir;
   double[] tir;
   double[] sir;

   public ItemRenderTransformer(double[] rtp, double[] ttp, double[] stp, double[] rfp, double[] tfp, double[] sfp, double[] rir, double[] tir, double[] sir) {
      this.rtp = rtp;
      this.ttp = ttp;
      this.stp = stp;
      this.rfp = rfp;
      this.tfp = tfp;
      this.sfp = sfp;
      this.rir = rir;
      this.tir = tir;
      this.sir = sir;
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return type != ItemRenderType.ENTITY;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      switch (type) {
         case EQUIPPED_FIRST_PERSON:
            GL11.glRotated(this.rfp[1], 0.0, 1.0, 0.0);
            GL11.glRotated(this.rfp[2], 0.0, 0.0, 1.0);
            GL11.glRotated(this.rfp[0], 1.0, 0.0, 0.0);
            GL11.glTranslated(0.5, 0.5, 0.0);
            GL11.glTranslated(-0.5, -0.5, 0.0);
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.5, 0.5, 0.0);
            GL11.glScaled(this.sfp[0] * 2.0, this.sfp[1] * 2.0, this.sfp[2] * 2.0);
            GL11.glTranslated(-0.5, -0.5, 0.25);
            break;
         case EQUIPPED:
            GL11.glRotated(this.rtp[1], 0.0, 1.0, 0.0);
            GL11.glRotated(this.rtp[2], 0.0, 0.0, 1.0);
            GL11.glRotated(this.rtp[0], 1.0, 0.0, 0.0);
            GL11.glTranslated(this.ttp[0], this.ttp[1], this.ttp[2]);
            GL11.glRotated(45.0, 0.0, 0.0, 1.0);
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-45.0, 0.0, 0.0, 1.0);
            GL11.glScaled(this.stp[0], this.stp[1], this.stp[2]);
            break;
         case INVENTORY:
            GL11.glRotated(this.rir[0], 1.0, 0.0, 0.0);
            GL11.glRotated(this.rir[1], 0.0, 1.0, 0.0);
            GL11.glRotated(this.rir[2], 0.0, 0.0, 1.0);
            GL11.glTranslated(this.tir[0] * 0.0625, this.tir[1] * 0.0625, this.tir[2] * 0.0625);
            GL11.glTranslated(8.0, 8.0, 0.0);
            GL11.glScaled(this.sir[0], this.sir[1], this.sir[2]);
            GL11.glTranslated(-8.0, -8.0, 0.0);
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
         if (item.hasEffect()) {
            this.renderGlint3D(tessellator, 0.0625F);
         }
      } else {
         RenderItemStack.renderItemStackNoEffect(0, 0, 0.0F, item);
         if (item.hasEffect()) {
            this.renderGlintFlat();
         }
      }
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

         float in = 0.76F;
         GL11.glColor4f(0.5F * in, 0.25F * in, 0.8F * in, 1.0F);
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
      float in = 0.76F;
      GL11.glColor4f(0.5F * in, 0.25F * in, 0.8F * in, 1.0F);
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
