package com.hbm.render.block;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineDiFurnaceExtension;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderDiFurnaceExtension implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      GL11.glTranslatef(0.0F, -0.5F, 0.0F);
      tessellator.startDrawingQuads();
      ObjUtil.renderPartWithIcon(ResourceManager.difurnace_extension, "Top", ModBlocks.machine_difurnace_extension.getIcon(1, 0), tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.difurnace_extension, "Bottom", ModBlocks.machine_difurnace_extension.getIcon(0, 0), tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.difurnace_extension, "Side", ModBlocks.machine_difurnace_extension.getIcon(3, 0), tessellator, 0.0F, false);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      tessellator.addTranslation(x + 0.5F, y, z + 0.5F);
      ObjUtil.renderPartWithIcon(ResourceManager.difurnace_extension, "Top", ModBlocks.machine_difurnace_extension.getIcon(1, 0), tessellator, 0.0F, true);
      ObjUtil.renderPartWithIcon(ResourceManager.difurnace_extension, "Bottom", ModBlocks.machine_difurnace_extension.getIcon(0, 0), tessellator, 0.0F, true);
      ObjUtil.renderPartWithIcon(ResourceManager.difurnace_extension, "Side", ModBlocks.machine_difurnace_extension.getIcon(3, 0), tessellator, 0.0F, true);
      tessellator.addTranslation(-x - 0.5F, -y, -z - 0.5F);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return MachineDiFurnaceExtension.renderID;
   }
}
