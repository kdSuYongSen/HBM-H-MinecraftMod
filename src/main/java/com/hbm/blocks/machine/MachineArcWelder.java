package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineArcWelder;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineArcWelder extends BlockDummyable {
   public MachineArcWelder(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new TileEntityMachineArcWelder() : new TileEntityProxyCombo().inventory().power().fluid());
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 0, 1, 0, 1, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {0, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {1, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {-1, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {1, 0, 0, ForgeDirection.EAST.ordinal()},
            {-1, 0, 0, ForgeDirection.WEST.ordinal()},
            {0, 0, -1, ForgeDirection.NORTH.ordinal()},
            {1, 0, -1, ForgeDirection.NORTH.ordinal()},
            {-1, 0, -1, ForgeDirection.NORTH.ordinal()},
            {1, 0, -1, ForgeDirection.EAST.ordinal()},
            {-1, 0, -1, ForgeDirection.WEST.ordinal()}
         },
         dir
      );
   }
}
