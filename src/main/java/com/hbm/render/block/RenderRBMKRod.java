package com.hbm.render.block;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.blocks.machine.rbmk.RBMKRod;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderRBMKRod implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      RBMKRod rod = (RBMKRod)block;
      Tessellator tessellator = Tessellator.instance;
      RBMKBase.renderLid = 0;
      IIcon iicon = block.getIcon(0, 0);
      IIcon sideIcon = block.getIcon(2, 0);
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      GL11.glTranslated(0.0, -0.675, 0.0);
      GL11.glScalef(0.35F, 0.35F, 0.35F);

      for (int i = 0; i < 4; i++) {
         tessellator.startDrawingQuads();
         ObjUtil.renderPartWithIcon(ResourceManager.rbmk_element, "Inner", rod.inner, tessellator, 0.0F, false);
         ObjUtil.renderPartWithIcon(ResourceManager.rbmk_element, "Cap", iicon, tessellator, 0.0F, false);
         tessellator.setNormal(-1.0F, 0.0F, 0.0F);
         renderer.renderFaceXNeg(block, -0.5, 0.0, -0.5, sideIcon);
         tessellator.setNormal(1.0F, 0.0F, 0.0F);
         renderer.renderFaceXPos(block, -0.5, 0.0, -0.5, sideIcon);
         tessellator.setNormal(0.0F, 0.0F, -1.0F);
         renderer.renderFaceZNeg(block, -0.5, 0.0, -0.5, sideIcon);
         tessellator.setNormal(0.0F, 0.0F, 1.0F);
         renderer.renderFaceZPos(block, -0.5, 0.0, -0.5, sideIcon);
         tessellator.draw();
         tessellator.startDrawingQuads();
         tessellator.setColorOpaque_I(3164197);
         ObjUtil.renderPartWithIcon(ResourceManager.rbmk_element_rods, "Rods", rod.fuel, tessellator, 0.0F, false);
         tessellator.draw();
         GL11.glTranslated(0.0, 1.0, 0.0);
      }

      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      RBMKRod rod = (RBMKRod)block;
      Tessellator tessellator = Tessellator.instance;
      int meta = world.getBlockMetadata(x, y, z);
      IIcon iicon = block.getIcon(0, meta);
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      RBMKRod.overrideOnlyRenderSides = true;
      renderer.renderStandardBlock(block, x, y, z);
      RBMKRod.overrideOnlyRenderSides = false;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.addTranslation(x + 0.5F, y, z + 0.5F);
      ObjUtil.renderPartWithIcon(ResourceManager.rbmk_element, "Cap", iicon, tessellator, 0.0F, true);
      ObjUtil.renderPartWithIcon(ResourceManager.rbmk_element, "Inner", rod.inner, tessellator, 0.0F, true);
      tessellator.addTranslation(-x - 0.5F, -y, -z - 0.5F);
      if (meta >= 6 && meta < 12) {
         int[] pos = ((BlockDummyable)block).findCore(world, x, y, z);
         if (pos != null) {
            int coreMeta = world.getBlockMetadata(pos[0], pos[1], pos[2]);
            int lid = RBMKBase.metaToLid(coreMeta);
            if (lid != 0) {
               renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
               RBMKBase.renderLid = lid;
               renderer.renderStandardBlock(block, x, y + 1, z);
               RBMKBase.renderLid = 0;
            }
         }
      }

      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return RBMKBase.renderIDRods;
   }
}
