package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityICF;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineICF extends BlockDummyable {
   public MachineICF() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityICF();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().inventory().fluid() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{5, 0, 1, 1, 8, 8};
   }

   @Override
   public int getOffset() {
      return 1;
   }

   @Override
   public int[][] getAllDimensions() {
      return new int[][]{{5, 0, 1, 1, 8, 8}, {1, 1, -1, 2, 8, 8, 0, 3, 0}, {1, 1, 2, -1, 8, 8, 0, 3, 0}};
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {0, 5, 0, ForgeDirection.UP.ordinal()},
            {6, 3, 2, ForgeDirection.SOUTH.ordinal()},
            {-6, 3, 2, ForgeDirection.SOUTH.ordinal()},
            {6, 3, -2, ForgeDirection.NORTH.ordinal()},
            {-6, 3, -2, ForgeDirection.NORTH.ordinal()}
         },
         dir
      );
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + 3, z + dir.offsetZ * o, new int[]{1, 1, -1, 2, 8, 8}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + 3, z + dir.offsetZ * o, new int[]{1, 1, 2, -1, 8, 8}, this, dir);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   @Override
   protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      if (!super.checkRequirement(world, x, y, z, dir, o)) {
         return false;
      } else {
         return !MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + 3, z + dir.offsetZ * o, new int[]{1, 1, -1, 2, 8, 8}, x, y, z, dir)
            ? false
            : MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + 3, z + dir.offsetZ * o, new int[]{1, 1, 2, -1, 8, 8}, x, y, z, dir);
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return super.standardOpenBehavior(world, x, y, z, player, 0);
   }
}
