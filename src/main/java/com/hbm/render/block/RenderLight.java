package com.hbm.render.block;

import com.hbm.blocks.machine.Spotlight;
import com.hbm.blocks.machine.SpotlightModular;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class RenderLight implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      if (block instanceof Spotlight) {
         Spotlight spot = (Spotlight)block;
         GL11.glPushMatrix();
         Tessellator tessellator = Tessellator.instance;
         IIcon iicon = block.getIcon(0, 0);
         tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         if (renderer.hasOverrideBlockTexture()) {
            iicon = renderer.overrideBlockTexture;
         }

         GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
         GL11.glScaled(1.5, 1.5, 1.5);
         tessellator.startDrawingQuads();
         ObjUtil.renderPartWithIcon(spot.getModel(), spot.getPartName(0), iicon, tessellator, 0.0F, false);
         tessellator.draw();
         GL11.glPopMatrix();
      }
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      if (!(block instanceof Spotlight)) {
         return true;
      } else {
         Spotlight spot = (Spotlight)block;
         Tessellator tessellator = Tessellator.instance;
         ForgeDirection dir = spot.getDirection(world, x, y, z);
         tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
         tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         float ox = 0.5F - dir.offsetX * 0.5F;
         float oy = 0.5F - dir.offsetY * 0.5F;
         float oz = 0.5F - dir.offsetZ * 0.5F;
         float rot = ObjUtil.getYaw(dir);
         float pitch = ObjUtil.getPitch(dir);
         float roll = 0.0F;
         int connectionCount = 0;
         if (spot instanceof SpotlightModular) {
            ForgeDirection connectionDirection = null;
            SpotlightModular modular = (SpotlightModular)spot;

            for (ForgeDirection availableDir : ForgeDirection.VALID_DIRECTIONS) {
               if (availableDir != dir
                  && availableDir != dir.getOpposite()
                  && modular.canConnectTo(world, x + availableDir.offsetX, y + availableDir.offsetY, z + availableDir.offsetZ)) {
                  connectionCount++;
                  connectionDirection = availableDir;
                  break;
               }
            }

            if (connectionDirection != null) {
               if (modular.canConnectTo(world, x - connectionDirection.offsetX, y - connectionDirection.offsetY, z - connectionDirection.offsetZ)) {
                  connectionCount++;
               }

               roll = this.getRotation(connectionDirection, dir);
            }
         }

         tessellator.addTranslation(x + ox, y + oy, z + oz);
         ObjUtil.renderPartWithIcon(spot.getModel(), spot.getPartName(connectionCount), block.getIcon(0, 0), tessellator, rot, pitch, roll, false);
         tessellator.addTranslation(-x - ox, -y - oy, -z - oz);
         return true;
      }
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return Spotlight.renderID;
   }

   private float getRotation(ForgeDirection dir, ForgeDirection axis) {
      float flipX = axis != ForgeDirection.DOWN && axis != ForgeDirection.NORTH && axis != ForgeDirection.WEST ? 0.5F : -0.5F;
      float addX = axis != ForgeDirection.NORTH && axis != ForgeDirection.SOUTH ? 0.0F : -0.5F;
      boolean flipNS = axis == ForgeDirection.WEST;
      switch (dir) {
         case NORTH:
            return flipNS ? (float) Math.PI : 0.0F;
         case SOUTH:
            return !flipNS ? (float) Math.PI : 0.0F;
         case EAST:
            return (float) Math.PI * (flipX + addX);
         case WEST:
            return (float) Math.PI * (-flipX + addX);
         case UP:
            return (float) (-Math.PI / 2);
         case DOWN:
            return (float) (Math.PI / 2);
         default:
            return 0.0F;
      }
   }
}
