package com.hbm.blocks.turret;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.turret.TileEntityTurretRichard;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class TurretRichard extends TurretBaseNT {
   public TurretRichard(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new TileEntityTurretRichard() : new TileEntityProxyCombo().inventory().power());
   }
}
