package com.hbm.blocks.generic;

import com.hbm.render.block.ISBRHUniversal;
import com.hbm.render.util.RenderBlocksNT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class BlockSandbags extends Block implements ISBRHUniversal {
   public BlockSandbags(Material mat) {
      super(mat);
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      float min = 0.25F;
      float max = 0.75F;
      Block nx = world.getBlock(x - 1, y, z);
      Block px = world.getBlock(x + 1, y, z);
      Block nz = world.getBlock(x, y, z - 1);
      Block pz = world.getBlock(x, y, z + 1);
      float minX = !nx.isOpaqueCube() && !nx.isNormalCube() && nx != this ? min : 0.0F;
      float minZ = !nz.isOpaqueCube() && !nz.isNormalCube() && nz != this ? min : 0.0F;
      float maxX = !px.isOpaqueCube() && !px.isNormalCube() && px != this ? max : 1.0F;
      float maxZ = !pz.isOpaqueCube() && !pz.isNormalCube() && pz != this ? max : 1.0F;
      this.setBlockBounds(minX, 0.0F, minZ, maxX, 1.0F, maxZ);
   }

   @Override
   public void renderInventoryBlock(Block block, int meta, int modelId, Object renderBlocks) {
      GL11.glPushMatrix();
      RenderBlocks renderer = (RenderBlocks)renderBlocks;
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      renderer.setRenderBounds(0.125, 0.0, 0.125, 0.875, 1.0, 0.875);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      GL11.glPopMatrix();
   }

   @Override
   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, Object renderBlocks) {
      RenderBlocksNT renderer = RenderBlocksNT.INSTANCE.setWorld(world);
      renderer.setRenderBoundsFromBlock(block);
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      renderer.renderStandardBlock(block, x, y, z);
      return true;
   }
}
