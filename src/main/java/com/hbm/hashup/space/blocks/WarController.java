// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/WarController.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineWarController;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class WarController extends BlockMachineBase {
   public WarController() {
      super(Material.iron, 0);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityMachineWarController();
   }
}
