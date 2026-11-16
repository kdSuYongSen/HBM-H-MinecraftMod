package com.hbm.blocks.network;

import com.hbm.blocks.ModBlocks;
import com.hbm.lib.Library;
import com.hbm.tileentity.network.TileEntityCableBaseNT;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCable extends BlockContainer {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();
   public static int renderIDClassic = RenderingRegistry.getNextAvailableRenderId();

   public BlockCable(Material p_i45386_1_) {
      super(p_i45386_1_);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
      return new TileEntityCableBaseNT();
   }

   public int getRenderType() {
      return this == ModBlocks.red_cable_classic ? renderIDClassic : renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      boolean posX = Library.canConnect(world, x + 1, y, z, Library.POS_X);
      boolean negX = Library.canConnect(world, x - 1, y, z, Library.NEG_X);
      boolean posY = Library.canConnect(world, x, y + 1, z, Library.POS_Y);
      boolean negY = Library.canConnect(world, x, y - 1, z, Library.NEG_Y);
      boolean posZ = Library.canConnect(world, x, y, z + 1, Library.POS_Z);
      boolean negZ = Library.canConnect(world, x, y, z - 1, Library.NEG_Z);
      this.setBlockBounds(posX, negX, posY, negY, posZ, negZ);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      boolean posX = Library.canConnect(world, x + 1, y, z, Library.POS_X);
      boolean negX = Library.canConnect(world, x - 1, y, z, Library.NEG_X);
      boolean posY = Library.canConnect(world, x, y + 1, z, Library.POS_Y);
      boolean negY = Library.canConnect(world, x, y - 1, z, Library.NEG_Y);
      boolean posZ = Library.canConnect(world, x, y, z + 1, Library.POS_Z);
      boolean negZ = Library.canConnect(world, x, y, z - 1, Library.NEG_Z);
      this.setBlockBounds(posX, negX, posY, negY, posZ, negZ);
   }

   private void setBlockBounds(boolean posX, boolean negX, boolean posY, boolean negY, boolean posZ, boolean negZ) {
      float pixel = 0.0625F;
      float min = pixel * 5.5F;
      float max = pixel * 10.5F;
      float minX = negX ? 0.0F : min;
      float maxX = posX ? 1.0F : max;
      float minY = negY ? 0.0F : min;
      float maxY = posY ? 1.0F : max;
      float minZ = negZ ? 0.0F : min;
      float maxZ = posZ ? 1.0F : max;
      this.setBlockBounds(minX, minY, minZ, maxX, maxY, maxZ);
   }
}
