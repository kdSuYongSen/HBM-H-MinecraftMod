// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/BlockStationPropulsionCreative.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.hashup.space.tileentity.machine.TileEntityStationPropulsionCreative;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockStationPropulsionCreative extends BlockContainer {
   public BlockStationPropulsionCreative(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityStationPropulsionCreative();
   }
}
