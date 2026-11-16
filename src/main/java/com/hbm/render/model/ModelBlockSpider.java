package com.hbm.render.model;

import com.hbm.main.ResourceManager;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelBlockSpider extends ModelBase {
   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      int blockId = entity.getDataWatcher().getWatchableObjectInt(12);
      Block block = Block.getBlockById(blockId);
      if (block != null) {
         float rot = -(MathHelper.cos(limbSwing * 0.6662F * 2.0F + 0.0F) * 0.4F) * limbSwingAmount * 57.3F;
         int meta = entity.getDataWatcher().getWatchableObjectInt(13);
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 0.0F, -1.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, -1.5F, 0.0F);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, rot * 0.005, 0.0);
         GL11.glRotatef(rot, 0.0F, 1.0F, 0.0F);
         ResourceManager.spider.renderPart("Leg1");
         ResourceManager.spider.renderPart("Leg3");
         ResourceManager.spider.renderPart("Leg5");
         ResourceManager.spider.renderPart("Leg7");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, rot * -0.005, 0.0);
         GL11.glRotatef(rot, 0.0F, -1.0F, 0.0F);
         ResourceManager.spider.renderPart("Leg2");
         ResourceManager.spider.renderPart("Leg4");
         ResourceManager.spider.renderPart("Leg6");
         ResourceManager.spider.renderPart("Leg8");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.locationBlocksTexture);
         GL11.glTranslated(0.0, 0.75, 0.0);
         RenderBlocks.getInstance().renderBlockAsItem(block, meta, entity.getBrightness(scaleFactor));
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }
   }
}
