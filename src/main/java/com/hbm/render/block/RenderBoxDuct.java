package com.hbm.render.block;

import com.hbm.blocks.network.FluidDuctBox;
import com.hbm.blocks.network.PowerCableBox;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.lib.Library;
import com.hbm.render.util.RenderBlocksNT;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.ColorUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderBoxDuct implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      if (block instanceof FluidDuctBox) {
         FluidDuctBox duct = (FluidDuctBox)block;
         int type = duct.rectify(metadata);
         float lower = 0.125F;
         float upper = 0.875F;

         for (int i = 2; i < 13; i += 3) {
            if (metadata > i) {
               lower += 0.0625F;
               upper -= 0.0625F;
            }
         }

         GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
         renderer.setRenderBounds(lower, lower, 0.0, upper, upper, 1.0);
         renderer.uvRotateNorth = 1;
         renderer.uvRotateSouth = 2;
         tessellator.startDrawingQuads();
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
         renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, duct.iconStraight[type]);
         tessellator.setNormal(0.0F, -1.0F, 0.0F);
         renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, duct.iconStraight[type]);
         tessellator.setNormal(1.0F, 0.0F, 0.0F);
         renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, duct.iconStraight[type]);
         tessellator.setNormal(-1.0F, 0.0F, 0.0F);
         renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, duct.iconStraight[type]);
         tessellator.setNormal(0.0F, 0.0F, 1.0F);
         renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, duct.iconEnd[type]);
         tessellator.setNormal(0.0F, 0.0F, -1.0F);
         renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, duct.iconEnd[type]);
         tessellator.draw();
         renderer.uvRotateNorth = 0;
         renderer.uvRotateSouth = 0;
      } else if (block instanceof PowerCableBox) {
         PowerCableBox cable = (PowerCableBox)block;
         float lower = 0.125F;
         float upper = 0.875F;

         for (int ix = 0; ix < 5; ix++) {
            if (metadata > ix) {
               lower += 0.0625F;
               upper -= 0.0625F;
            }
         }

         GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
         renderer.setRenderBounds(lower, lower, 0.0, upper, upper, 1.0);
         renderer.uvRotateNorth = 1;
         renderer.uvRotateSouth = 2;
         tessellator.startDrawingQuads();
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
         renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, cable.iconStraight);
         tessellator.setNormal(0.0F, -1.0F, 0.0F);
         renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, cable.iconStraight);
         tessellator.setNormal(1.0F, 0.0F, 0.0F);
         renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, cable.iconStraight);
         tessellator.setNormal(-1.0F, 0.0F, 0.0F);
         renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, cable.iconStraight);
         tessellator.setNormal(0.0F, 0.0F, 1.0F);
         renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, cable.iconEnd[metadata]);
         tessellator.setNormal(0.0F, 0.0F, -1.0F);
         renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, cable.iconEnd[metadata]);
         tessellator.draw();
         renderer.uvRotateNorth = 0;
         renderer.uvRotateSouth = 0;
      }
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      RenderBlocks var28 = RenderBlocksNT.INSTANCE.setWorld(world);
      TileEntity te = world.getTileEntity(x, y, z);
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      int meta = world.getBlockMetadata(x, y, z);
      boolean pX = false;
      boolean nX = false;
      boolean pY = false;
      boolean nY = false;
      boolean pZ = false;
      boolean nZ = false;
      double lower = 0.125;
      double upper = 0.875;
      double jLower = lower;
      double jUpper = upper;
      if (block instanceof FluidDuctBox) {
         FluidDuctBox.cachedColor = 16777215;
         FluidDuctBox duct = (FluidDuctBox)block;
         pX = duct.canConnectTo(world, x, y, z, Library.POS_X, te);
         nX = duct.canConnectTo(world, x, y, z, Library.NEG_X, te);
         pY = duct.canConnectTo(world, x, y, z, Library.POS_Y, te);
         nY = duct.canConnectTo(world, x, y, z, Library.NEG_Y, te);
         pZ = duct.canConnectTo(world, x, y, z, Library.POS_Z, te);
         nZ = duct.canConnectTo(world, x, y, z, Library.NEG_Z, te);
         if (te instanceof TileEntityPipeBaseNT) {
            FluidType type = Fluids.NONE;
            TileEntityPipeBaseNT pipe = (TileEntityPipeBaseNT)te;
            type = pipe.getType();
            if (meta % 3 == 2) {
               FluidDuctBox.cachedColor = ColorUtil.lightenColor(type.getColor(), 0.25);
            }
         }

         jLower = 0.0625;
         jUpper = 0.9375;

         for (int i = 2; i < 13; i += 3) {
            if (meta > i) {
               lower += 0.0625;
               upper -= 0.0625;
               jLower += 0.0625;
               jUpper -= 0.0625;
            }
         }
      } else {
         PowerCableBox cable = (PowerCableBox)block;
         pX = cable.canConnectTo(world, x, y, z, Library.POS_X, te);
         nX = cable.canConnectTo(world, x, y, z, Library.NEG_X, te);
         pY = cable.canConnectTo(world, x, y, z, Library.POS_Y, te);
         nY = cable.canConnectTo(world, x, y, z, Library.NEG_Y, te);
         pZ = cable.canConnectTo(world, x, y, z, Library.POS_Z, te);
         nZ = cable.canConnectTo(world, x, y, z, Library.NEG_Z, te);

         for (int ix = 0; ix < 5; ix++) {
            if (meta > ix) {
               lower += 0.0625;
               upper -= 0.0625;
               jLower += 0.0625;
               jUpper -= 0.0625;
            }
         }
      }

      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      int count = 0 + (pX ? 1 : 0) + (nX ? 1 : 0) + (pY ? 1 : 0) + (nY ? 1 : 0) + (pZ ? 1 : 0) + (nZ ? 1 : 0);
      if ((mask & 15) == 0 && mask > 0) {
         var28.uvRotateTop = 1;
         var28.uvRotateBottom = 1;
         var28.uvRotateEast = 2;
         var28.uvRotateWest = 1;
         var28.setRenderBounds(0.0, lower, lower, 1.0, upper, upper);
         var28.renderStandardBlock(block, x, y, z);
      } else if ((mask & 60) == 0 && mask > 0) {
         var28.uvRotateNorth = 1;
         var28.uvRotateSouth = 2;
         var28.setRenderBounds(lower, lower, 0.0, upper, upper, 1.0);
         var28.renderStandardBlock(block, x, y, z);
      } else if ((mask & 51) == 0 && mask > 0) {
         var28.setRenderBounds(lower, 0.0, lower, upper, 1.0, upper);
         var28.renderStandardBlock(block, x, y, z);
      } else if (count == 2) {
         if (nY && (pX || nX)) {
            var28.uvRotateTop = 1;
            var28.uvRotateBottom = 1;
         }

         if (pY && (pX || nX)) {
            var28.uvRotateTop = 1;
            var28.uvRotateBottom = 1;
         }

         if (!nY && !pY) {
            var28.uvRotateNorth = 1;
            var28.uvRotateSouth = 2;
            var28.uvRotateEast = 2;
            var28.uvRotateWest = 1;
         }

         var28.setRenderBounds(lower, lower, lower, upper, upper, upper);
         var28.renderStandardBlock(block, x, y, z);
         if (nY) {
            var28.setRenderBounds(lower, 0.0, lower, upper, lower, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (pY) {
            var28.setRenderBounds(lower, upper, lower, upper, 1.0, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (nX) {
            var28.setRenderBounds(0.0, lower, lower, lower, upper, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (pX) {
            var28.setRenderBounds(upper, lower, lower, 1.0, upper, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (nZ) {
            var28.setRenderBounds(lower, lower, 0.0, upper, upper, lower);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (pZ) {
            var28.setRenderBounds(lower, lower, upper, upper, upper, 1.0);
            var28.renderStandardBlock(block, x, y, z);
         }
      } else {
         var28.setRenderBounds(jLower, jLower, jLower, jUpper, jUpper, jUpper);
         var28.renderStandardBlock(block, x, y, z);
         if (nY) {
            var28.setRenderBounds(lower, 0.0, lower, upper, jLower, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (pY) {
            var28.setRenderBounds(lower, jUpper, lower, upper, 1.0, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (nX) {
            var28.setRenderBounds(0.0, lower, lower, jLower, upper, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (pX) {
            var28.setRenderBounds(jUpper, lower, lower, 1.0, upper, upper);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (nZ) {
            var28.setRenderBounds(lower, lower, 0.0, upper, upper, jLower);
            var28.renderStandardBlock(block, x, y, z);
         }

         if (pZ) {
            var28.setRenderBounds(lower, lower, jUpper, upper, upper, 1.0);
            var28.renderStandardBlock(block, x, y, z);
         }
      }

      var28.uvRotateTop = 0;
      var28.uvRotateBottom = 0;
      var28.uvRotateNorth = 0;
      var28.uvRotateSouth = 0;
      var28.uvRotateEast = 0;
      var28.uvRotateWest = 0;
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return FluidDuctBox.renderID;
   }
}
