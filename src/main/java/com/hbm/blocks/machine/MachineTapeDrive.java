package com.hbm.blocks.machine;

import com.hbm.lib.Library;
import com.hbm.tileentity.machine.TileEntityMachineTapeDrive;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class MachineTapeDrive extends BlockMachineBase {
   public MachineTapeDrive() {
      super(Material.iron, 0);
      this.rotatable = true;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityMachineTapeDrive();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      if (meta == Library.POS_X.ordinal()) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
      }

      if (meta == Library.POS_Z.ordinal()) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
      }

      if (meta == Library.NEG_X.ordinal()) {
         this.setBlockBounds(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }

      if (meta == Library.NEG_Z.ordinal()) {
         this.setBlockBounds(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }
}
