package com.hbm.render.block.ct;

import com.hbm.interfaces.NotableComments;
import com.hbm.main.MainRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

@NotableComments
public class RenderBlocksCT extends RenderBlocks {
   public static RenderBlocksCT instance = new RenderBlocksCT();
   RenderBlocksCT.VertInfo tl = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo tc = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo tr = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo cl = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo cc = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo cr = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo bl = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo bc = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);
   RenderBlocksCT.VertInfo br = new RenderBlocksCT.VertInfo(0.0F, 0.0F, 0.0F, 0);

   public void prepWorld(IBlockAccess acc) {
      this.blockAccess = acc;
   }

   private void initSideInfo(int side) {
      if (this.enableAO) {
         if (side == ForgeDirection.SOUTH.ordinal()) {
            this.tl.setup(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft, this.brightnessTopLeft);
            this.tr.setup(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight, this.brightnessTopRight);
            this.bl.setup(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft, this.brightnessBottomLeft);
            this.br.setup(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight, this.brightnessBottomRight);
         } else if (side == ForgeDirection.NORTH.ordinal()) {
            this.tr.setup(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft, this.brightnessTopLeft);
            this.br.setup(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight, this.brightnessTopRight);
            this.tl.setup(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft, this.brightnessBottomLeft);
            this.bl.setup(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight, this.brightnessBottomRight);
         } else if (side == ForgeDirection.EAST.ordinal()) {
            this.bl.setup(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft, this.brightnessTopLeft);
            this.tl.setup(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight, this.brightnessTopRight);
            this.br.setup(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft, this.brightnessBottomLeft);
            this.tr.setup(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight, this.brightnessBottomRight);
         } else if (side == ForgeDirection.WEST.ordinal()) {
            this.tr.setup(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft, this.brightnessTopLeft);
            this.br.setup(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight, this.brightnessTopRight);
            this.tl.setup(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft, this.brightnessBottomLeft);
            this.bl.setup(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight, this.brightnessBottomRight);
         } else if (side == ForgeDirection.UP.ordinal()) {
            this.br.setup(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft, this.brightnessTopLeft);
            this.bl.setup(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight, this.brightnessTopRight);
            this.tr.setup(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft, this.brightnessBottomLeft);
            this.tl.setup(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight, this.brightnessBottomRight);
         } else {
            this.tl.setup(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft, this.brightnessTopLeft);
            this.tr.setup(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight, this.brightnessTopRight);
            this.bl.setup(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft, this.brightnessBottomLeft);
            this.br.setup(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight, this.brightnessBottomRight);
         }

         RenderBlocksCT.VertInfo.avg(this.tc, this.tl, this.tr);
         RenderBlocksCT.VertInfo.avg(this.bc, this.bl, this.br);
         RenderBlocksCT.VertInfo.avg(this.cl, this.tl, this.bl);
         RenderBlocksCT.VertInfo.avg(this.cr, this.tr, this.br);
         RenderBlocksCT.VertInfo.avg(this.cc, this.tl, this.tr, this.bl, this.br);
      }
   }

   public boolean renderStandardBlock(Block block, int x, int y, int z) {
      if (this.blockAccess == null) {
         MainRegistry.logger.error("Tried to call RenderBlocksCT without setting up a world context!");
         return false;
      } else {
         CTContext.loadContext(this.blockAccess, x, y, z, block);
         return super.renderStandardBlock(block, x, y, z);
      }
   }

   public void renderFaceXPos(Block block, double x, double y, double z, IIcon icon) {
      this.initSideInfo(ForgeDirection.EAST.ordinal());
      CTContext.CTFace face = CTContext.faces[ForgeDirection.EAST.ordinal()];
      this.drawFace(
         new double[]{x + 1.0, y + 1.0, z + 1.0},
         new double[]{x + 1.0, y + 1.0, z + 0.0},
         new double[]{x + 1.0, y + 0.0, z + 1.0},
         new double[]{x + 1.0, y + 0.0, z + 0.0},
         face.getTopLeft(),
         face.getTopRight(),
         face.getBottomLeft(),
         face.getBottomRight()
      );
   }

   public void renderFaceXNeg(Block block, double x, double y, double z, IIcon icon) {
      this.initSideInfo(ForgeDirection.WEST.ordinal());
      CTContext.CTFace face = CTContext.faces[ForgeDirection.WEST.ordinal()];
      this.drawFace(
         new double[]{x + 0.0, y + 1.0, z + 0.0},
         new double[]{x + 0.0, y + 1.0, z + 1.0},
         new double[]{x + 0.0, y + 0.0, z + 0.0},
         new double[]{x + 0.0, y + 0.0, z + 1.0},
         face.getTopLeft(),
         face.getTopRight(),
         face.getBottomLeft(),
         face.getBottomRight()
      );
   }

   public void renderFaceYPos(Block block, double x, double y, double z, IIcon icon) {
      this.initSideInfo(ForgeDirection.UP.ordinal());
      CTContext.CTFace face = CTContext.faces[ForgeDirection.UP.ordinal()];
      this.drawFace(
         new double[]{x + 0.0, y + 1.0, z + 0.0},
         new double[]{x + 1.0, y + 1.0, z + 0.0},
         new double[]{x + 0.0, y + 1.0, z + 1.0},
         new double[]{x + 1.0, y + 1.0, z + 1.0},
         face.getTopLeft(),
         face.getTopRight(),
         face.getBottomLeft(),
         face.getBottomRight()
      );
   }

   public void renderFaceYNeg(Block block, double x, double y, double z, IIcon icon) {
      this.initSideInfo(ForgeDirection.DOWN.ordinal());
      CTContext.CTFace face = CTContext.faces[ForgeDirection.DOWN.ordinal()];
      this.drawFace(
         new double[]{x + 0.0, y + 0.0, z + 1.0},
         new double[]{x + 1.0, y + 0.0, z + 1.0},
         new double[]{x + 0.0, y + 0.0, z + 0.0},
         new double[]{x + 1.0, y + 0.0, z + 0.0},
         face.getTopLeft(),
         face.getTopRight(),
         face.getBottomLeft(),
         face.getBottomRight()
      );
   }

   public void renderFaceZPos(Block block, double x, double y, double z, IIcon icon) {
      this.initSideInfo(ForgeDirection.SOUTH.ordinal());
      CTContext.CTFace face = CTContext.faces[ForgeDirection.SOUTH.ordinal()];
      this.drawFace(
         new double[]{x + 0.0, y + 1.0, z + 1.0},
         new double[]{x + 1.0, y + 1.0, z + 1.0},
         new double[]{x + 0.0, y + 0.0, z + 1.0},
         new double[]{x + 1.0, y + 0.0, z + 1.0},
         face.getTopLeft(),
         face.getTopRight(),
         face.getBottomLeft(),
         face.getBottomRight()
      );
   }

   public void renderFaceZNeg(Block block, double x, double y, double z, IIcon icon) {
      this.initSideInfo(ForgeDirection.NORTH.ordinal());
      CTContext.CTFace face = CTContext.faces[ForgeDirection.NORTH.ordinal()];
      this.drawFace(
         new double[]{x + 1.0, y + 1.0, z + 0.0},
         new double[]{x + 0.0, y + 1.0, z + 0.0},
         new double[]{x + 1.0, y + 0.0, z + 0.0},
         new double[]{x + 0.0, y + 0.0, z + 0.0},
         face.getTopLeft(),
         face.getTopRight(),
         face.getBottomLeft(),
         face.getBottomRight()
      );
   }

   private void drawFace(double[] ftl, double[] ftr, double[] fbl, double[] fbr, IIcon itl, IIcon itr, IIcon ibl, IIcon ibr) {
      double[] ftc = this.avgCoords(ftl, ftr);
      double[] fbc = this.avgCoords(fbl, fbr);
      double[] fcl = this.avgCoords(ftl, fbl);
      double[] fcr = this.avgCoords(ftr, fbr);
      double[] fcc = this.avgCoords(ftc, fbc);
      this.drawSubFace(ftl, this.tl, ftc, this.tc, fcl, this.cl, fcc, this.cc, itl);
      this.drawSubFace(ftc, this.tc, ftr, this.tr, fcc, this.cc, fcr, this.cr, itr);
      this.drawSubFace(fcl, this.cl, fcc, this.cc, fbl, this.bl, fbc, this.bc, ibl);
      this.drawSubFace(fcc, this.cc, fcr, this.cr, fbc, this.bc, fbr, this.br, ibr);
   }

   private void drawSubFace(
      double[] ftl,
      RenderBlocksCT.VertInfo ntl,
      double[] ftr,
      RenderBlocksCT.VertInfo ntr,
      double[] fbl,
      RenderBlocksCT.VertInfo nbl,
      double[] fbr,
      RenderBlocksCT.VertInfo nbr,
      IIcon icon
   ) {
      boolean debugColor = false;
      if (debugColor) {
         Tessellator.instance.setColorOpaque_F(1.0F, 1.0F, 0.0F);
      }

      this.drawVert(ftr, icon.getMaxU(), icon.getMinV(), ntr);
      if (debugColor) {
         Tessellator.instance.setColorOpaque_F(1.0F, 0.0F, 0.0F);
      }

      this.drawVert(ftl, icon.getMinU(), icon.getMinV(), ntl);
      if (debugColor) {
         Tessellator.instance.setColorOpaque_F(0.0F, 0.0F, 1.0F);
      }

      this.drawVert(fbl, icon.getMinU(), icon.getMaxV(), nbl);
      if (debugColor) {
         Tessellator.instance.setColorOpaque_F(0.0F, 1.0F, 0.0F);
      }

      this.drawVert(fbr, icon.getMaxU(), icon.getMaxV(), nbr);
   }

   private void drawVert(double[] coord, double u, double v, RenderBlocksCT.VertInfo info) {
      this.drawVert(coord[0], coord[1], coord[2], u, v, info);
   }

   private void drawVert(double x, double y, double z, double u, double v, RenderBlocksCT.VertInfo info) {
      if (this.enableAO) {
         Tessellator.instance.setColorOpaque_F(info.red, info.green, info.blue);
         Tessellator.instance.setBrightness(info.brightness);
      }

      Tessellator.instance.addVertexWithUV(x, y, z, u, v);
   }

   private double[] avgCoords(double[] first, double[] second) {
      return new double[]{(first[0] + second[0]) / 2.0, (first[1] + second[1]) / 2.0, (first[2] + second[2]) / 2.0};
   }

   public void renderBlockAsItem(Block block, int meta, float mult) {
      block.setBlockBoundsForItemRender();
      this.setRenderBoundsFromBlock(block);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      Tessellator.instance.startDrawingQuads();
      Tessellator.instance.setNormal(0.0F, -1.0F, 0.0F);
      super.renderFaceYNeg(block, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(block, 0, meta));
      Tessellator.instance.draw();
      Tessellator.instance.startDrawingQuads();
      Tessellator.instance.setNormal(0.0F, 1.0F, 0.0F);
      super.renderFaceYPos(block, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(block, 1, meta));
      Tessellator.instance.draw();
      Tessellator.instance.startDrawingQuads();
      Tessellator.instance.setNormal(0.0F, 0.0F, -1.0F);
      super.renderFaceZNeg(block, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(block, 2, meta));
      Tessellator.instance.draw();
      Tessellator.instance.startDrawingQuads();
      Tessellator.instance.setNormal(0.0F, 0.0F, 1.0F);
      super.renderFaceZPos(block, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(block, 3, meta));
      Tessellator.instance.draw();
      Tessellator.instance.startDrawingQuads();
      Tessellator.instance.setNormal(-1.0F, 0.0F, 0.0F);
      super.renderFaceXNeg(block, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(block, 4, meta));
      Tessellator.instance.draw();
      Tessellator.instance.startDrawingQuads();
      Tessellator.instance.setNormal(1.0F, 0.0F, 0.0F);
      super.renderFaceXPos(block, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(block, 5, meta));
      Tessellator.instance.draw();
      GL11.glTranslatef(0.5F, 0.5F, 0.5F);
   }

   public static class VertInfo {
      float red;
      float green;
      float blue;
      int brightness;

      public VertInfo(float red, float green, float blue, int brightness) {
         this.setup(red, green, blue, brightness);
      }

      public RenderBlocksCT.VertInfo setup(float red, float green, float blue, int brightness) {
         this.red = red;
         this.green = green;
         this.blue = blue;
         this.brightness = brightness;
         return this;
      }

      public static RenderBlocksCT.VertInfo avg(RenderBlocksCT.VertInfo writeTo, RenderBlocksCT.VertInfo... infos) {
         float r = 0.0F;
         float g = 0.0F;
         float b = 0.0F;
         int l = 0;

         for (RenderBlocksCT.VertInfo vert : infos) {
            r += vert.red;
            g += vert.green;
            b += vert.blue;
            l += vert.brightness;
         }

         r /= infos.length;
         g /= infos.length;
         b /= infos.length;
         l /= infos.length;
         writeTo.setup(r, g, b, l);
         return writeTo;
      }
   }
}
