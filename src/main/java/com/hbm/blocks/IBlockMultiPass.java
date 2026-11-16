package com.hbm.blocks;

import cpw.mods.fml.client.registry.RenderingRegistry;

public interface IBlockMultiPass {
   int renderID = RenderingRegistry.getNextAvailableRenderId();

   int getPasses();

   static int getRenderType() {
      return renderID;
   }

   default boolean shouldRenderItemMulti() {
      return false;
   }
}
