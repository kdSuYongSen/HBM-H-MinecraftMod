package com.hbm.render.block;

import com.hbm.blocks.network.pneumatic.PneumoTube;
import com.hbm.lib.Library;
import com.hbm.render.util.RenderBlocksNT;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class RenderPneumoTube implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      PneumoTube duct = (PneumoTube)block;
      double lower = 0.3125;
      double upper = 0.6875;
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      renderer.setRenderBounds(lower, lower, 0.0, upper, upper, 1.0);
      renderer.uvRotateTop = 2;
      renderer.uvRotateBottom = 1;
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, duct.iconStraight);
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, duct.iconStraight);
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, duct.iconStraight);
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, duct.iconStraight);
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, duct.iconConnector);
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, duct.iconConnector);
      tessellator.draw();
      renderer.uvRotateTop = 0;
      renderer.uvRotateBottom = 0;
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      RenderBlocks var28 = RenderBlocksNT.INSTANCE.setWorld(world);
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      PneumoTube duct = (PneumoTube)block;
      TileEntity te = world.getTileEntity(x, y, z);
      TileEntityPneumoTube tile = te instanceof TileEntityPneumoTube ? (TileEntityPneumoTube)te : null;
      boolean pX = duct.canConnectTo(world, x, y, z, Library.POS_X);
      boolean nX = duct.canConnectTo(world, x, y, z, Library.NEG_X);
      boolean pY = duct.canConnectTo(world, x, y, z, Library.POS_Y);
      boolean nY = duct.canConnectTo(world, x, y, z, Library.NEG_Y);
      boolean pZ = duct.canConnectTo(world, x, y, z, Library.POS_Z);
      boolean nZ = duct.canConnectTo(world, x, y, z, Library.NEG_Z);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      double lower = 0.3125;
      double upper = 0.6875;
      boolean hasConnections = tile != null && (tile.isCompressor() || tile.isEndpoint());
      if (mask == 48 && !hasConnections) {
         var28.setRenderBounds(0.0, lower, lower, 1.0, upper, upper);
         duct.renderSides[4] = false;
         duct.renderSides[5] = false;
         duct.activeIcon = duct.iconStraight;
         var28.renderStandardBlock(block, x, y, z);
         duct.resetRenderSides();
      } else if (mask == 3 && !hasConnections) {
         var28.setRenderBounds(lower, lower, 0.0, upper, upper, 1.0);
         duct.renderSides[2] = false;
         duct.renderSides[3] = false;
         duct.activeIcon = duct.iconStraight;
         var28.uvRotateTop = 2;
         var28.uvRotateBottom = 1;
         var28.renderStandardBlock(block, x, y, z);
         duct.resetRenderSides();
         var28.uvRotateTop = 0;
         var28.uvRotateBottom = 0;
      } else if (mask == 12 && !hasConnections) {
         var28.setRenderBounds(lower, 0.0, lower, upper, 1.0, upper);
         duct.renderSides[0] = false;
         duct.renderSides[1] = false;
         duct.activeIcon = duct.iconStraight;
         var28.uvRotateNorth = 2;
         var28.uvRotateSouth = 2;
         var28.uvRotateEast = 2;
         var28.uvRotateWest = 2;
         var28.renderStandardBlock(block, x, y, z);
         duct.resetRenderSides();
         var28.uvRotateNorth = 0;
         var28.uvRotateSouth = 0;
         var28.uvRotateEast = 0;
         var28.uvRotateWest = 0;
      } else {
         var28.setRenderBounds(lower, lower, lower, upper, upper, upper);
         duct.renderSides[5] = !pX;
         duct.renderSides[4] = !nX;
         duct.renderSides[1] = !pY;
         duct.renderSides[0] = !nY;
         duct.renderSides[3] = !pZ;
         duct.renderSides[2] = !nZ;
         var28.renderStandardBlock(block, x, y, z);
         duct.resetRenderSides();
         if (pX) {
            duct.renderSides[5] = false;
            duct.renderSides[4] = false;
            var28.setRenderBounds(upper, lower, lower, 1.0, upper, upper);
            var28.renderStandardBlock(block, x, y, z);
            duct.resetRenderSides();
         }

         if (nX) {
            duct.renderSides[4] = false;
            duct.renderSides[5] = false;
            var28.setRenderBounds(0.0, lower, lower, lower, upper, upper);
            var28.renderStandardBlock(block, x, y, z);
            duct.resetRenderSides();
         }

         if (pY) {
            duct.renderSides[1] = false;
            duct.renderSides[0] = false;
            var28.setRenderBounds(lower, upper, lower, upper, 1.0, upper);
            var28.renderStandardBlock(block, x, y, z);
            duct.resetRenderSides();
         }

         if (nY) {
            duct.renderSides[0] = false;
            duct.renderSides[1] = false;
            var28.setRenderBounds(lower, 0.0, lower, upper, lower, upper);
            var28.renderStandardBlock(block, x, y, z);
            duct.resetRenderSides();
         }

         if (pZ) {
            duct.renderSides[3] = false;
            duct.renderSides[2] = false;
            var28.setRenderBounds(lower, lower, upper, upper, upper, 1.0);
            var28.renderStandardBlock(block, x, y, z);
            duct.resetRenderSides();
         }

         if (nZ) {
            duct.renderSides[2] = false;
            duct.renderSides[3] = false;
            var28.setRenderBounds(lower, lower, 0.0, upper, upper, lower);
            var28.renderStandardBlock(block, x, y, z);
            duct.resetRenderSides();
         }
      }

      if (tile != null) {
         renderCon(duct, x, y, z, var28, tile.insertionDir, duct.iconIn);
         renderCon(duct, x, y, z, var28, tile.ejectionDir, duct.iconOut);

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (duct.canConnectToAir(world, x, y, z, dir)) {
               renderCon(duct, x, y, z, var28, dir, duct.iconConnector);
            }
         }
      }

      duct.activeIcon = duct.baseIcon;
      return true;
   }

   protected static void renderCon(PneumoTube duct, int x, int y, int z, RenderBlocks renderer, ForgeDirection dir, IIcon newIcon) {
      double lower = 0.3125;
      double upper = 0.6875;
      double cLower = 0.25;
      double cUpper = 0.75;
      double nLower = 0.25;
      double nUpper = 0.75;
      if (dir == Library.POS_X) {
         duct.renderSides[5] = false;
         duct.renderSides[4] = false;
         renderer.setRenderBounds(upper, lower, lower, cUpper, upper, upper);
         renderer.renderStandardBlock(duct, x, y, z);
         duct.resetRenderSides();
         duct.activeIcon = newIcon;
         renderer.setRenderBounds(cUpper, nLower, nLower, 1.0, nUpper, nUpper);
         renderer.renderStandardBlock(duct, x, y, z);
      }

      if (dir == Library.NEG_X) {
         duct.renderSides[5] = false;
         duct.renderSides[4] = false;
         renderer.setRenderBounds(cLower, lower, lower, lower, upper, upper);
         renderer.renderStandardBlock(duct, x, y, z);
         duct.resetRenderSides();
         duct.activeIcon = newIcon;
         renderer.setRenderBounds(0.0, nLower, nLower, nLower, nUpper, nUpper);
         renderer.renderStandardBlock(duct, x, y, z);
      }

      if (dir == Library.POS_Y) {
         duct.renderSides[1] = false;
         duct.renderSides[0] = false;
         renderer.setRenderBounds(lower, upper, lower, upper, cUpper, upper);
         renderer.renderStandardBlock(duct, x, y, z);
         duct.resetRenderSides();
         duct.activeIcon = newIcon;
         renderer.setRenderBounds(nLower, cUpper, nLower, nUpper, 1.0, nUpper);
         renderer.renderStandardBlock(duct, x, y, z);
      }

      if (dir == Library.NEG_Y) {
         duct.renderSides[1] = false;
         duct.renderSides[0] = false;
         renderer.setRenderBounds(lower, cLower, lower, upper, lower, upper);
         renderer.renderStandardBlock(duct, x, y, z);
         duct.resetRenderSides();
         duct.activeIcon = newIcon;
         renderer.setRenderBounds(nLower, 0.0, nLower, nUpper, nLower, nUpper);
         renderer.renderStandardBlock(duct, x, y, z);
      }

      if (dir == Library.POS_Z) {
         duct.renderSides[3] = false;
         duct.renderSides[2] = false;
         renderer.setRenderBounds(lower, lower, upper, upper, upper, cUpper);
         renderer.renderStandardBlock(duct, x, y, z);
         duct.resetRenderSides();
         duct.activeIcon = newIcon;
         renderer.setRenderBounds(nLower, nLower, cUpper, nUpper, nUpper, 1.0);
         renderer.renderStandardBlock(duct, x, y, z);
      }

      if (dir == Library.NEG_Z) {
         duct.renderSides[3] = false;
         duct.renderSides[2] = false;
         renderer.setRenderBounds(lower, lower, cLower, upper, upper, lower);
         renderer.renderStandardBlock(duct, x, y, z);
         duct.resetRenderSides();
         duct.activeIcon = newIcon;
         renderer.setRenderBounds(nLower, nLower, 0.0, nUpper, nUpper, cLower);
         renderer.renderStandardBlock(duct, x, y, z);
      }

      duct.activeIcon = duct.baseIcon;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return PneumoTube.renderID;
   }
}
