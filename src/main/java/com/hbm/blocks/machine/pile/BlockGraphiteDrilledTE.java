package com.hbm.blocks.machine.pile;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.world.World;

@Deprecated
public abstract class BlockGraphiteDrilledTE extends BlockGraphiteDrilledBase implements ITileEntityProvider {
   public BlockGraphiteDrilledTE() {
      this.isBlockContainer = true;
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
   }

   public void breakBlock(World world, int x, int y, int z, Block b, int m) {
      super.breakBlock(world, x, y, z, b, m);
      world.removeTileEntity(x, y, z);
   }
}
