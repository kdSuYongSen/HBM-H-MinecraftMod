package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineOreSlopper;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineOreSlopper extends BlockDummyable {
   public MachineOreSlopper() {
      super(Material.iron);
      this.bounding.add(AxisAlignedBB.getBoundingBox(-3.5, 0.0, -1.5, 3.5, 1.0, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(0.5, 1.0, -1.5, 3.5, 3.25, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-2.25, 1.0, -1.5, 0.25, 3.25, -0.75));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-2.25, 1.0, 0.75, 0.25, 3.25, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-2.25, 1.0, -1.5, -2.0, 3.25, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(0.0, 1.0, -1.5, 0.25, 3.25, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-2.0, 1.0, -0.75, 0.0, 2.0, 0.75));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-3.25, 1.0, -1.0, -2.25, 3.0, 1.0));
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineOreSlopper();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().inventory().power().fluid() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 0, 3, 3, 1, 1};
   }

   @Override
   public int getOffset() {
      return 3;
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {0, 0, 3, ForgeDirection.SOUTH.ordinal()},
            {0, 0, -3, ForgeDirection.NORTH.ordinal()},
            {1, 0, 0, ForgeDirection.EAST.ordinal()},
            {-1, 0, 0, ForgeDirection.WEST.ordinal()},
            {1, 0, 2, ForgeDirection.EAST.ordinal()},
            {-1, 0, 2, ForgeDirection.WEST.ordinal()},
            {1, 0, -2, ForgeDirection.EAST.ordinal()},
            {-1, 0, -2, ForgeDirection.WEST.ordinal()}
         },
         dir
      );
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, side);
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }
}
