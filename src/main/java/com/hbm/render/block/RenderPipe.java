package com.hbm.render.block;

import com.hbm.blocks.generic.BlockPipe;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderPipe implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      if (block instanceof BlockPipe) {
         BlockPipe pipe = (BlockPipe)block;
         GL11.glPushMatrix();
         Tessellator tessellator = Tessellator.instance;
         IIcon iiconTop = block.getIcon(0, 0);
         IIcon iiconSide = block.getIcon(4, 0);
         tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         tessellator.startDrawingQuads();
         if (pipe.rType == 0) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe, "Top", iiconTop, tessellator, 0.0F, false);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe, "Side", iiconSide, tessellator, 0.0F, false);
         }

         if (pipe.rType == 1) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Top", iiconTop, tessellator, 0.0F, false);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Side", iiconSide, tessellator, 0.0F, false);
         }

         if (pipe.rType == 2) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_quad, "Top", iiconTop, tessellator, 0.0F, false);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_quad, "Side", iiconSide, tessellator, 0.0F, false);
         }

         if (pipe.rType == 3) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Top", iiconTop, tessellator, 0.0F, false);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Side", iiconSide, tessellator, 0.0F, false);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_frame, "Frame", pipe.frameIcon, tessellator, 0.0F, false);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_frame, "Mesh", pipe.meshIcon, tessellator, 0.0F, false);
         }

         tessellator.draw();
         GL11.glPopMatrix();
      }
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      if (!(block instanceof BlockPipe)) {
         return true;
      } else {
         BlockPipe pipe = (BlockPipe)block;
         Tessellator tessellator = Tessellator.instance;
         IIcon iiconTop = block.getIcon(0, world.getBlockMetadata(x, y, z));
         IIcon iiconSide = block.getIcon(4, world.getBlockMetadata(x, y, z));
         int meta = world.getBlockMetadata(x, y, z);
         tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
         tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         tessellator.addTranslation(x + 0.5F, y + 0.5F, z + 0.5F);
         float rot = 0.0F;
         float pitch = 0.0F;
         if (meta == 8) {
            rot = (float) (Math.PI / 2);
            pitch = (float) (Math.PI / 2);
         }

         if (meta == 4) {
            pitch = (float) (Math.PI / 2);
         }

         if (pipe.rType == 0) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe, "Top", iiconTop, tessellator, rot, pitch, true);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe, "Side", iiconSide, tessellator, rot, pitch, true);
         }

         if (pipe.rType == 1) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Top", iiconTop, tessellator, rot, pitch, true);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Side", iiconSide, tessellator, rot, pitch, true);
         }

         if (pipe.rType == 2) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_quad, "Top", iiconTop, tessellator, rot, pitch, true);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_quad, "Side", iiconSide, tessellator, rot, pitch, true);
         }

         if (pipe.rType == 3) {
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Top", iiconTop, tessellator, rot, pitch, true);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_rim, "Side", iiconSide, tessellator, rot, pitch, true);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_frame, "Frame", pipe.frameIcon, tessellator, rot, pitch, true);
            ObjUtil.renderPartWithIcon(ResourceManager.pipe_frame, "Mesh", pipe.meshIcon, tessellator, rot, pitch, true);
         }

         tessellator.addTranslation(-x - 0.5F, -y - 0.5F, -z - 0.5F);
         return true;
      }
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return BlockPipe.renderID;
   }
}
