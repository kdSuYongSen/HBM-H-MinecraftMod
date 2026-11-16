package com.hbm.blocks.machine.rbmk;

import api.hbm.block.IToolable;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKDisplay extends RBMKMiniPanelBase implements IToolable {
   @Override
   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityRBMKDisplay();
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityRBMKDisplay) {
               ((TileEntityRBMKDisplay)tile).rotate();
            }
         }

         return true;
      }
   }
}
