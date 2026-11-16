package com.hbm.blocks.machine;

import api.hbm.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachinePress;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class MachinePress extends BlockDummyable implements IToolable {
   public MachinePress(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachinePress();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(true, false, false) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 0, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   protected boolean isLegacyMonoblock(World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      return te != null && te instanceof TileEntityMachinePress;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.HAND_DRILL) {
         return false;
      } else {
         int meta = world.getBlockMetadata(x, y, z);
         if (meta >= 12) {
            return false;
         } else {
            safeRem = true;
            world.setBlockToAir(x, y, z);
            safeRem = false;
            return true;
         }
      }
   }
}
