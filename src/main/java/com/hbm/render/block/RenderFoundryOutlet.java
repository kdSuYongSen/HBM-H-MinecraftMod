package com.hbm.render.block;

import com.hbm.blocks.machine.FoundryOutlet;
import com.hbm.tileentity.machine.TileEntityFoundryOutlet;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderFoundryOutlet implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      double bot = 0.0;
      double top = 0.5;
      double x = 0.0;
      double y = 0.0;
      double z = 0.0;
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      FoundryOutlet outlet = (FoundryOutlet)block;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      renderer.setRenderBounds(0.3125, bot, 0.0, 0.6875, top, 0.375);
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, x, y, z, outlet.iconTop);
      renderer.renderFaceYPos(block, x, y - 0.375, z, outlet.iconBottom);
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, x, y, z, outlet.iconBottom);
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.field_152631_f = true;
      renderer.renderFaceXPos(block, x, y, z, outlet.iconSide);
      renderer.renderFaceXPos(block, x - 0.3125, y, z, outlet.iconInner);
      renderer.field_152631_f = false;
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, x, y, z, outlet.iconSide);
      renderer.renderFaceXNeg(block, x + 0.3125, y, z, outlet.iconInner);
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, x, y, z, outlet.iconFront);
      tessellator.draw();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      int colorMult = block.colorMultiplier(world, x, y, z);
      float r = (colorMult >> 16 & 0xFF) / 255.0F;
      float g = (colorMult >> 8 & 0xFF) / 255.0F;
      float b = (colorMult & 0xFF) / 255.0F;
      float mulBottom = 0.5F;
      float mulTop = 1.0F;
      float mulZ = 0.8F;
      float mulX = 0.6F;
      double bot = 0.0;
      double top = 0.5;
      if (EntityRenderer.anaglyphEnable) {
         float aR = (r * 30.0F + g * 59.0F + b * 11.0F) / 100.0F;
         float aG = (r * 30.0F + g * 70.0F) / 100.0F;
         float aB = (r * 30.0F + b * 70.0F) / 100.0F;
         r = aR;
         g = aG;
         b = aB;
      }

      FoundryOutlet outlet = (FoundryOutlet)block;
      int meta = world.getBlockMetadata(x, y, z);
      TileEntity tile = world.getTileEntity(x, y, z);
      TileEntityFoundryOutlet tileOutlet = tile instanceof TileEntityFoundryOutlet ? (TileEntityFoundryOutlet)tile : null;
      int brightness = block.getMixedBrightnessForBlock(world, x, y, z);
      tessellator.setBrightness(brightness);
      if (meta == 4) {
         renderer.setRenderBounds(0.625, bot, 0.3125, 1.0, top, 0.6875);
         tessellator.setColorOpaque_F(r * mulBottom, g * mulBottom, b * mulBottom);
         renderer.renderFaceYNeg(block, x, y, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulTop, g * mulTop, b * mulTop);
         renderer.renderFaceYPos(block, x, y, z, outlet.iconTop);
         renderer.renderFaceYPos(block, x, y - 0.375, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulZ, g * mulZ, b * mulZ);
         renderer.renderFaceZPos(block, x, y, z, outlet.iconSide);
         renderer.renderFaceZPos(block, x, y, z - 0.3125, outlet.iconInner);
         renderer.field_152631_f = true;
         renderer.renderFaceZNeg(block, x, y, z, outlet.iconSide);
         renderer.renderFaceZNeg(block, x, y, z + 0.3125, outlet.iconInner);
         renderer.field_152631_f = false;
         tessellator.setColorOpaque_F(r * mulX, g * mulX, b * mulX);
         renderer.renderFaceXPos(block, x, y, z, outlet.iconFront);
         renderer.renderFaceXNeg(block, x, y, z, outlet.iconFront);
         if (tileOutlet != null && tileOutlet.filter != null) {
            renderer.setRenderBounds(0.96875, 0.0625, 0.375, 0.96875, top, 0.625);
            renderer.renderFaceXPos(block, x, y, z, outlet.iconFilter);
            renderer.renderFaceXNeg(block, x, y, z, outlet.iconFilter);
         }

         if (tileOutlet != null && tileOutlet.isClosed()) {
            renderer.setRenderBounds(0.9375, 0.0625, 0.375, 0.9375, top, 0.625);
            renderer.renderFaceXPos(block, x, y, z, outlet.iconLock);
            renderer.renderFaceXNeg(block, x, y, z, outlet.iconLock);
         }
      }

      if (meta == 5) {
         renderer.setRenderBounds(0.0, bot, 0.3125, 0.375, top, 0.6875);
         tessellator.setColorOpaque_F(r * mulBottom, g * mulBottom, b * mulBottom);
         renderer.renderFaceYNeg(block, x, y, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulTop, g * mulTop, b * mulTop);
         renderer.renderFaceYPos(block, x, y, z, outlet.iconTop);
         renderer.renderFaceYPos(block, x, y - 0.375, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulZ, g * mulZ, b * mulZ);
         renderer.renderFaceZPos(block, x, y, z, outlet.iconSide);
         renderer.renderFaceZPos(block, x, y, z - 0.3125, outlet.iconInner);
         renderer.field_152631_f = true;
         renderer.renderFaceZNeg(block, x, y, z, outlet.iconSide);
         renderer.renderFaceZNeg(block, x, y, z + 0.3125, outlet.iconInner);
         renderer.field_152631_f = false;
         tessellator.setColorOpaque_F(r * mulX, g * mulX, b * mulX);
         renderer.renderFaceXPos(block, x, y, z, outlet.iconFront);
         renderer.renderFaceXNeg(block, x, y, z, outlet.iconFront);
         if (tileOutlet != null && tileOutlet.filter != null) {
            renderer.setRenderBounds(0.03125, 0.0625, 0.375, 0.03125, top, 0.625);
            renderer.renderFaceXPos(block, x, y, z, outlet.iconFilter);
            renderer.renderFaceXNeg(block, x, y, z, outlet.iconFilter);
         }

         if (tileOutlet != null && tileOutlet.isClosed()) {
            renderer.setRenderBounds(0.0625, 0.0625, 0.375, 0.0625, top, 0.625);
            renderer.renderFaceXPos(block, x, y, z, outlet.iconLock);
            renderer.renderFaceXNeg(block, x, y, z, outlet.iconLock);
         }
      }

      if (meta == 2) {
         renderer.setRenderBounds(0.3125, bot, 0.625, 0.6875, top, 1.0);
         tessellator.setColorOpaque_F(r * mulBottom, g * mulBottom, b * mulBottom);
         renderer.renderFaceYNeg(block, x, y, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulTop, g * mulTop, b * mulTop);
         renderer.renderFaceYPos(block, x, y, z, outlet.iconTop);
         renderer.renderFaceYPos(block, x, y - 0.375, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulX, g * mulX, b * mulX);
         renderer.field_152631_f = true;
         renderer.renderFaceXPos(block, x, y, z, outlet.iconSide);
         renderer.renderFaceXPos(block, x - 0.3125, y, z, outlet.iconInner);
         renderer.field_152631_f = false;
         renderer.renderFaceXNeg(block, x, y, z, outlet.iconSide);
         renderer.renderFaceXNeg(block, x + 0.3125, y, z, outlet.iconInner);
         tessellator.setColorOpaque_F(r * mulZ, g * mulZ, b * mulZ);
         renderer.renderFaceZPos(block, x, y, z, outlet.iconFront);
         renderer.renderFaceZNeg(block, x, y, z, outlet.iconFront);
         if (tileOutlet != null && tileOutlet.filter != null) {
            renderer.setRenderBounds(0.375, 0.0625, 0.96875, 0.625, top, 0.96875);
            renderer.renderFaceZPos(block, x, y, z, outlet.iconFilter);
            renderer.renderFaceZNeg(block, x, y, z, outlet.iconFilter);
         }

         if (tileOutlet != null && tileOutlet.isClosed()) {
            renderer.setRenderBounds(0.375, 0.0625, 0.9375, 0.625, top, 0.9375);
            renderer.renderFaceZPos(block, x, y, z, outlet.iconLock);
            renderer.renderFaceZNeg(block, x, y, z, outlet.iconLock);
         }
      }

      if (meta == 3) {
         renderer.setRenderBounds(0.3125, bot, 0.0, 0.6875, top, 0.375);
         tessellator.setColorOpaque_F(r * mulBottom, g * mulBottom, b * mulBottom);
         renderer.renderFaceYNeg(block, x, y, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulTop, g * mulTop, b * mulTop);
         renderer.renderFaceYPos(block, x, y, z, outlet.iconTop);
         renderer.renderFaceYPos(block, x, y - 0.375, z, outlet.iconBottom);
         tessellator.setColorOpaque_F(r * mulX, g * mulX, b * mulX);
         renderer.field_152631_f = true;
         renderer.renderFaceXPos(block, x, y, z, outlet.iconSide);
         renderer.renderFaceXPos(block, x - 0.3125, y, z, outlet.iconInner);
         renderer.field_152631_f = false;
         renderer.renderFaceXNeg(block, x, y, z, outlet.iconSide);
         renderer.renderFaceXNeg(block, x + 0.3125, y, z, outlet.iconInner);
         tessellator.setColorOpaque_F(r * mulZ, g * mulZ, b * mulZ);
         renderer.renderFaceZPos(block, x, y, z, outlet.iconFront);
         renderer.renderFaceZNeg(block, x, y, z, outlet.iconFront);
         if (tileOutlet != null && tileOutlet.filter != null) {
            renderer.setRenderBounds(0.375, 0.0625, 0.03125, 0.625, top, 0.03125);
            renderer.renderFaceZPos(block, x, y, z, outlet.iconFilter);
            renderer.renderFaceZNeg(block, x, y, z, outlet.iconFilter);
         }

         if (tileOutlet != null && tileOutlet.isClosed()) {
            renderer.setRenderBounds(0.375, 0.0625, 0.0625, 0.625, top, 0.0625);
            renderer.renderFaceZPos(block, x, y, z, outlet.iconLock);
            renderer.renderFaceZNeg(block, x, y, z, outlet.iconLock);
         }
      }

      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return FoundryOutlet.renderID;
   }
}
