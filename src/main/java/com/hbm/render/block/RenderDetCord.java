package com.hbm.render.block;

import com.hbm.blocks.bomb.DetCord;
import com.hbm.blocks.bomb.IDetConnectible;
import com.hbm.lib.Library;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderDetCord implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(0, 0);
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      GL11.glRotated(180.0, 0.0, 1.0, 0.0);
      GL11.glScaled(1.25, 1.25, 1.25);
      tessellator.startDrawingQuads();
      ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "CZ", iicon, tessellator, 0.0F, false);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(0, 0);
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      boolean pX = IDetConnectible.isConnectible(world, x + 1, y, z, Library.NEG_X);
      boolean nX = IDetConnectible.isConnectible(world, x - 1, y, z, Library.POS_X);
      boolean pY = IDetConnectible.isConnectible(world, x, y + 1, z, Library.NEG_Y);
      boolean nY = IDetConnectible.isConnectible(world, x, y - 1, z, Library.POS_Y);
      boolean pZ = IDetConnectible.isConnectible(world, x, y, z + 1, Library.NEG_Z);
      boolean nZ = IDetConnectible.isConnectible(world, x, y, z - 1, Library.POS_Z);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      tessellator.addTranslation(x + 0.5F, y + 0.5F, z + 0.5F);
      if (mask == 48 || mask == 32 || mask == 16) {
         ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "CX", iicon, tessellator, 0.0F, true);
      } else if (mask == 12 || mask == 8 || mask == 4) {
         ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "CY", iicon, tessellator, 0.0F, true);
      } else if (mask != 3 && mask != 2 && mask != 1) {
         ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "Core", iicon, tessellator, 0.0F, true);
         if (pX) {
            ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "posX", iicon, tessellator, 0.0F, true);
         }

         if (nX) {
            ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "negX", iicon, tessellator, 0.0F, true);
         }

         if (pY) {
            ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "posY", iicon, tessellator, 0.0F, true);
         }

         if (nY) {
            ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "negY", iicon, tessellator, 0.0F, true);
         }

         if (nZ) {
            ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "posZ", iicon, tessellator, 0.0F, true);
         }

         if (pZ) {
            ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "negZ", iicon, tessellator, 0.0F, true);
         }
      } else {
         ObjUtil.renderPartWithIcon(ResourceManager.cable_neo, "CZ", iicon, tessellator, 0.0F, true);
      }

      tessellator.addTranslation(-x - 0.5F, -y - 0.5F, -z - 0.5F);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return DetCord.renderID;
   }
}
