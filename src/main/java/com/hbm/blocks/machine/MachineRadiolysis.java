package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.BossSpawnHandler;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineRadiolysis;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineRadiolysis extends BlockDummyable {
   public MachineRadiolysis(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineRadiolysis();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(true, true, true) : null;
      }
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, 0, 0, ForgeDirection.EAST.ordinal()},
            {-1, 0, 0, ForgeDirection.WEST.ordinal()},
            {0, 0, 1, ForgeDirection.SOUTH.ordinal()},
            {0, 0, -1, ForgeDirection.NORTH.ordinal()}
         },
         dir
      );
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         BossSpawnHandler.markFBI(player);
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, pos[0], pos[1], pos[2]);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 1, 1, 1, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }
}
