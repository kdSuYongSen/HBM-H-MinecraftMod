package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineVacuumDistill extends BlockDummyable {
   public MachineVacuumDistill(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineVacuumDistill();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().fluid().power() : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, side);
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, 0, -1, ForgeDirection.NORTH.ordinal()},
            {-1, 0, -1, ForgeDirection.NORTH.ordinal()},
            {1, 0, -1, ForgeDirection.EAST.ordinal()},
            {-1, 0, -1, ForgeDirection.WEST.ordinal()},
            {1, 0, 1, ForgeDirection.SOUTH.ordinal()},
            {-1, 0, 1, ForgeDirection.SOUTH.ordinal()},
            {1, 0, 1, ForgeDirection.EAST.ordinal()},
            {-1, 0, 1, ForgeDirection.WEST.ordinal()}
         },
         dir
      );
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{8, 0, 1, 1, 1, 1};
   }

   @Override
   public int getOffset() {
      return 1;
   }
}
