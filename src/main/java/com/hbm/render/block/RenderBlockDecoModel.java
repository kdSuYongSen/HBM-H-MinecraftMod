package com.hbm.render.block;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderBlockDecoModel implements ISimpleBlockRenderingHandler {
   private int renderID;
   private IModelCustom model;

   public RenderBlockDecoModel(int renderType, IModelCustom IModelCustom) {
      this.renderID = renderType;
      this.model = IModelCustom;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(0, metadata);
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      GL11.glTranslated(0.0, 0.1, 0.0);
      GL11.glScaled(1.2, 1.2, 1.2);
      tessellator.startDrawingQuads();
      ObjUtil.renderWithIcon((HFRWavefrontObject)this.model, iicon, tessellator, 0.0F, false);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      int meta = world.getBlockMetadata(x, y, z);
      IIcon iicon = block.getIcon(0, meta & 3);
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      float rotation = 0.0F;
      switch (meta >> 2) {
         case 1:
            break;
         case 2:
            rotation = (float) (Math.PI * 3.0 / 2.0);
            break;
         case 3:
            rotation = (float) (Math.PI / 2);
            break;
         default:
            rotation = (float) Math.PI;
      }

      tessellator.addTranslation(x + 0.5F, y + 0.5F, z + 0.5F);
      ObjUtil.renderWithIcon((HFRWavefrontObject)this.model, iicon, tessellator, rotation, true);
      tessellator.addTranslation(-x - 0.5F, -y - 0.5F, -z - 0.5F);
      return false;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return this.renderID;
   }
}
