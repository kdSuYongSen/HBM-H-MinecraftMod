package com.hbm.render.tileentity;

import com.hbm.items.ModItems;
import com.hbm.render.model.ModelGun;
import com.hbm.render.model.ModelStatue;
import com.hbm.render.util.RenderDecoItem;
import com.hbm.tileentity.deco.TileEntityDecoBlockAltF;
import com.hbm.tileentity.deco.TileEntityDecoBlockAltG;
import com.hbm.tileentity.deco.TileEntityDecoBlockAltW;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderDecoBlockAlt extends TileEntitySpecialRenderer {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/models/ModelStatue.png");
   private static final ResourceLocation gunTexture = new ResourceLocation("hbm:textures/models/ModelGun.png");
   private ModelStatue model;
   private ModelGun gun;
   private RenderItem itemRenderer;
   private RenderManager renderManager = RenderManager.instance;

   public RenderDecoBlockAlt() {
      this.model = new ModelStatue();
      this.gun = new ModelGun();
   }

   public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float f) {
      this.itemRenderer = new RenderDecoItem(this);
      this.itemRenderer.setRenderManager(this.renderManager);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      switch (tileentity.getBlockMetadata()) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      EntityItem watch = new EntityItem(null, 0.0, 0.0, 0.0, new ItemStack(ModItems.watch));
      this.bindTexture(texture);
      RenderItem.renderInFrame = true;
      this.model.renderModel(0.0625F);
      float g = 0.0625F;
      float q = g * 2.0F + 0.020833334F;
      GL11.glTranslatef(0.0F, -2.0F * g, q);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      if (tileentity instanceof TileEntityDecoBlockAltW || tileentity instanceof TileEntityDecoBlockAltF) {
         this.itemRenderer.doRender(watch, 0.0, 0.0, 0.0, 0.0F, 0.0F);
      }

      RenderItem.renderInFrame = false;
      GL11.glTranslatef(0.0F, 2.0F * g, -q);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glTranslatef(-g * 20.0F, g * 4.0F, g * 11.0F);
      GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
      this.bindTexture(gunTexture);
      if (tileentity instanceof TileEntityDecoBlockAltG || tileentity instanceof TileEntityDecoBlockAltF) {
         this.gun.renderModel(0.0625F);
      }

      GL11.glPopMatrix();
   }
}
