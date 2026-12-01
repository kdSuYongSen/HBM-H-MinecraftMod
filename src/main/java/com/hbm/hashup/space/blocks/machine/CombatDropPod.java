// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/CombatDropPod.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.hashup.space.tileentity.machine.storage.TileEntityCombatDropPod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class CombatDropPod extends BlockContainer {
   public CombatDropPod(Material p_i45386_1_) {
      super(p_i45386_1_);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
      return new TileEntityCombatDropPod();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      super.breakBlock(world, x, y, z, block, meta);
   }
}
