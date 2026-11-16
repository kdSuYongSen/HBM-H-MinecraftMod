package com.hbm.render.block;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

public class RenderBlocksFixed extends RenderBlocks {
   public RenderBlocksFixed() {
   }

   public RenderBlocksFixed(IBlockAccess world) {
      super(world);
   }
}
