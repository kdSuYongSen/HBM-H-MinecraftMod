// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/turret/TurretBrandon.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.turret;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.turret.TileEntityTurretBrandon;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import com.hbm.blocks.turret.TurretBaseNT;

public class TurretBrandon extends TurretBaseNT {
   public TurretBrandon(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new TileEntityTurretBrandon() : new TileEntityProxyCombo().inventory().power());
   }
}
