package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineMixer extends BlockDummyable {
   public MachineMixer(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 12 ? new TileEntityMachineMixer() : null;
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {0, 0, 0, ForgeDirection.EAST.ordinal()},
            {0, 0, 0, ForgeDirection.WEST.ordinal()},
            {0, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {0, 0, 0, ForgeDirection.NORTH.ordinal()}
         },
         dir
      );
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 0, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
   }
}
