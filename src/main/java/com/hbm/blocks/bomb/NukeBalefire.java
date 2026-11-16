package com.hbm.blocks.bomb;

import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.interfaces.IBomb;
import com.hbm.tileentity.bomb.TileEntityNukeBalefire;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class NukeBalefire extends BlockMachineBase implements IBomb {
   public NukeBalefire(Material mat) {
      super(mat, 0);
      this.rotatable = true;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityNukeBalefire();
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

   public void onNeighborBlockChange(World world, int x, int y, int z, Block b) {
      if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.explode(world, x, y, z);
      }
   }

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         TileEntityNukeBalefire bomb = (TileEntityNukeBalefire)world.getTileEntity(x, y, z);
         if (bomb.isLoaded()) {
            bomb.explode();
            return IBomb.BombReturnCode.DETONATED;
         } else {
            return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
         }
      } else {
         return IBomb.BombReturnCode.UNDEFINED;
      }
   }
}
