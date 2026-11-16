package com.hbm.render.tileentity;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderBombMultiLarge extends TileEntitySpecialRenderer {
   private static final ResourceLocation bombModel = new ResourceLocation("hbm", "models/BombGenericLarge.obj");
   private IModelCustom bombModelC = AdvancedModelLoader.loadModel(bombModel);
   private ResourceLocation bombTexture = new ResourceLocation("hbm", "textures/models/BombGenericLargeLayout.png");

   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      switch (tileEntity.getBlockMetadata()) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      this.bindTexture(this.bombTexture);
      this.bombModelC.renderAll();
      GL11.glPopMatrix();
   }
}
