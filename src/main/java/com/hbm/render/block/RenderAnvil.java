package com.hbm.render.block;

import com.hbm.blocks.machine.NTMAnvil;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderAnvil implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      GL11.glTranslated(0.0, -0.5, 0.0);
      GL11.glRotated(180.0, 0.0, 1.0, 0.0);
      tessellator.startDrawingQuads();
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Top", block.getIcon(1, 0), tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Bottom", block.getIcon(0, 0), tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Front", block.getIcon(0, 0), tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Back", block.getIcon(0, 0), tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Left", block.getIcon(0, 0), tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Right", block.getIcon(0, 0), tessellator, 0.0F, false);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      float rotation = 0.0F;
      if (world.getBlockMetadata(x, y, z) == 2) {
         rotation = (float) (Math.PI / 2);
      }

      if (world.getBlockMetadata(x, y, z) == 3) {
         rotation = (float) (Math.PI * 3.0 / 2.0);
      }

      if (world.getBlockMetadata(x, y, z) == 4) {
         rotation = (float) Math.PI;
      }

      tessellator.addTranslation(x + 0.5F, y, z + 0.5F);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Top", block.getIcon(1, 0), tessellator, rotation, true);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Bottom", block.getIcon(0, 0), tessellator, rotation, true);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Front", block.getIcon(0, 0), tessellator, rotation, true);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Back", block.getIcon(0, 0), tessellator, rotation, true);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Left", block.getIcon(0, 0), tessellator, rotation, true);
      ObjUtil.renderPartWithIcon(ResourceManager.anvil, "Right", block.getIcon(0, 0), tessellator, rotation, true);
      tessellator.addTranslation(-x - 0.5F, -y, -z - 0.5F);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return NTMAnvil.renderID;
   }
}
