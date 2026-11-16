package com.hbm.render.util;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class RenderBlocksNT extends RenderBlocks {
   public static final RenderBlocksNT INSTANCE = new RenderBlocksNT();

   public RenderBlocksNT(IBlockAccess world) {
      super(world);
   }

   public RenderBlocksNT() {
   }

   public RenderBlocksNT setWorld(IBlockAccess world) {
      this.blockAccess = world;
      this.field_152631_f = false;
      this.flipTexture = false;
      return this;
   }

   public static void renderStandardInventoryBlock(Block block, int meta, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 0, meta));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 1, meta));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 2, meta));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 3, meta));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 4, meta));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 5, meta));
      tessellator.draw();
   }

   public void renderFaceZNeg(Block block, double x, double y, double z, IIcon icon) {
      Tessellator tessellator = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         icon = this.overrideBlockTexture;
      }

      double minU = icon.getInterpolatedU(16.0 - this.renderMinX * 16.0);
      double maxU = icon.getInterpolatedU(16.0 - this.renderMaxX * 16.0);
      if (this.field_152631_f) {
         minU = icon.getInterpolatedU(this.renderMinX * 16.0);
         maxU = icon.getInterpolatedU(this.renderMaxX * 16.0);
      }

      double maxV = icon.getInterpolatedV(16.0 - this.renderMaxY * 16.0);
      double minV = icon.getInterpolatedV(16.0 - this.renderMinY * 16.0);
      if (this.flipTexture) {
         double minU2 = maxU;
         maxU = minU;
         minU = minU2;
      }

      if (this.renderMinX < 0.0 || this.renderMaxX > 1.0) {
         maxU = icon.getMinU();
         minU = icon.getMaxU();
      }

      if (this.renderMinY < 0.0 || this.renderMaxY > 1.0) {
         maxV = icon.getMinV();
         minV = icon.getMaxV();
      }

      double minU2 = minU;
      double maxU2 = maxU;
      double maxV2 = maxV;
      double minV2 = minV;
      if (this.uvRotateEast == 2) {
         maxU = icon.getInterpolatedU(this.renderMinY * 16.0);
         minU = icon.getInterpolatedU(this.renderMaxY * 16.0);
         maxV = icon.getInterpolatedV(16.0 - this.renderMinX * 16.0);
         minV = icon.getInterpolatedV(16.0 - this.renderMaxX * 16.0);
         maxV2 = maxV;
         minV2 = minV;
         minU2 = maxU;
         maxU2 = minU;
         maxV = minV;
         minV = maxV;
      } else if (this.uvRotateEast == 1) {
         maxU = icon.getInterpolatedU(16.0 - this.renderMaxY * 16.0);
         minU = icon.getInterpolatedU(16.0 - this.renderMinY * 16.0);
         maxV = icon.getInterpolatedV(this.renderMaxX * 16.0);
         minV = icon.getInterpolatedV(this.renderMinX * 16.0);
         minU2 = minU;
         maxU2 = maxU;
         maxU = minU;
         minU = maxU;
         maxV2 = minV;
         minV2 = maxV;
      } else if (this.uvRotateEast == 3) {
         maxU = icon.getInterpolatedU(16.0 - this.renderMinX * 16.0);
         minU = icon.getInterpolatedU(16.0 - this.renderMaxX * 16.0);
         maxV = icon.getInterpolatedV(this.renderMaxY * 16.0);
         minV = icon.getInterpolatedV(this.renderMinY * 16.0);
         minU2 = minU;
         maxU2 = maxU;
         maxV2 = maxV;
         minV2 = minV;
      }

      double minX = x + this.renderMinX;
      double maxX = x + this.renderMaxX;
      double minY = y + this.renderMinY;
      double maxY = y + this.renderMaxY;
      double minZ = z + this.renderMinZ;
      if (this.renderFromInside) {
         minX = x + this.renderMaxX;
         maxX = x + this.renderMinX;
      }

      if (this.enableAO) {
         tessellator.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         tessellator.setBrightness(this.brightnessTopLeft);
         tessellator.addVertexWithUV(minX, maxY, minZ, minU2, maxV2);
         tessellator.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         tessellator.setBrightness(this.brightnessBottomLeft);
         tessellator.addVertexWithUV(maxX, maxY, minZ, maxU, maxV);
         tessellator.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         tessellator.setBrightness(this.brightnessBottomRight);
         tessellator.addVertexWithUV(maxX, minY, minZ, maxU2, minV2);
         tessellator.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         tessellator.setBrightness(this.brightnessTopRight);
         tessellator.addVertexWithUV(minX, minY, minZ, minU, minV);
      } else {
         tessellator.addVertexWithUV(minX, maxY, minZ, minU2, maxV2);
         tessellator.addVertexWithUV(maxX, maxY, minZ, maxU, maxV);
         tessellator.addVertexWithUV(maxX, minY, minZ, maxU2, minV2);
         tessellator.addVertexWithUV(minX, minY, minZ, minU, minV);
      }
   }

   public void renderFaceXPos(Block block, double x, double y, double z, IIcon icon) {
      Tessellator tessellator = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         icon = this.overrideBlockTexture;
      }

      double minU = icon.getInterpolatedU(16.0 - this.renderMinZ * 16.0);
      double maxU = icon.getInterpolatedU(16.0 - this.renderMaxZ * 16.0);
      if (this.field_152631_f) {
         minU = icon.getInterpolatedU(this.renderMinZ * 16.0);
         maxU = icon.getInterpolatedU(this.renderMaxZ * 16.0);
      }

      double maxV = icon.getInterpolatedV(16.0 - this.renderMaxY * 16.0);
      double minV = icon.getInterpolatedV(16.0 - this.renderMinY * 16.0);
      if (this.flipTexture) {
         double minU2 = maxU;
         maxU = minU;
         minU = minU2;
      }

      if (this.renderMinZ < 0.0 || this.renderMaxZ > 1.0) {
         maxU = icon.getMinU();
         minU = icon.getMaxU();
      }

      if (this.renderMinY < 0.0 || this.renderMaxY > 1.0) {
         maxV = icon.getMinV();
         minV = icon.getMaxV();
      }

      double minU2 = minU;
      double maxU2 = maxU;
      double maxV2 = maxV;
      double minV2 = minV;
      if (this.uvRotateSouth == 2) {
         maxU = icon.getInterpolatedU(this.renderMinY * 16.0);
         maxV = icon.getInterpolatedV(16.0 - this.renderMinZ * 16.0);
         minU = icon.getInterpolatedU(this.renderMaxY * 16.0);
         minV = icon.getInterpolatedV(16.0 - this.renderMaxZ * 16.0);
         maxV2 = maxV;
         minV2 = minV;
         minU2 = maxU;
         maxU2 = minU;
         maxV = minV;
         minV = maxV;
      } else if (this.uvRotateSouth == 1) {
         maxU = icon.getInterpolatedU(16.0 - this.renderMaxY * 16.0);
         maxV = icon.getInterpolatedV(this.renderMaxZ * 16.0);
         minU = icon.getInterpolatedU(16.0 - this.renderMinY * 16.0);
         minV = icon.getInterpolatedV(this.renderMinZ * 16.0);
         minU2 = minU;
         maxU2 = maxU;
         maxU = minU;
         minU = maxU;
         maxV2 = minV;
         minV2 = maxV;
      } else if (this.uvRotateSouth == 3) {
         maxU = icon.getInterpolatedU(16.0 - this.renderMinZ * 16.0);
         minU = icon.getInterpolatedU(16.0 - this.renderMaxZ * 16.0);
         maxV = icon.getInterpolatedV(this.renderMaxY * 16.0);
         minV = icon.getInterpolatedV(this.renderMinY * 16.0);
         minU2 = minU;
         maxU2 = maxU;
         maxV2 = maxV;
         minV2 = minV;
      }

      double maxX = x + this.renderMaxX;
      double minY = y + this.renderMinY;
      double maxY = y + this.renderMaxY;
      double minZ = z + this.renderMinZ;
      double maxZ = z + this.renderMaxZ;
      if (this.renderFromInside) {
         minZ = z + this.renderMaxZ;
         maxZ = z + this.renderMinZ;
      }

      if (this.enableAO) {
         tessellator.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         tessellator.setBrightness(this.brightnessTopLeft);
         tessellator.addVertexWithUV(maxX, minY, maxZ, maxU2, minV2);
         tessellator.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         tessellator.setBrightness(this.brightnessBottomLeft);
         tessellator.addVertexWithUV(maxX, minY, minZ, minU, minV);
         tessellator.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         tessellator.setBrightness(this.brightnessBottomRight);
         tessellator.addVertexWithUV(maxX, maxY, minZ, minU2, maxV2);
         tessellator.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         tessellator.setBrightness(this.brightnessTopRight);
         tessellator.addVertexWithUV(maxX, maxY, maxZ, maxU, maxV);
      } else {
         tessellator.addVertexWithUV(maxX, minY, maxZ, maxU2, minV2);
         tessellator.addVertexWithUV(maxX, minY, minZ, minU, minV);
         tessellator.addVertexWithUV(maxX, maxY, minZ, minU2, maxV2);
         tessellator.addVertexWithUV(maxX, maxY, maxZ, maxU, maxV);
      }
   }
}
