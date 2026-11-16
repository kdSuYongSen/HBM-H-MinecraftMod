package com.hbm.blocks.generic;

import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class DecoPoleTop extends Block {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public DecoPoleTop(Material p_i45386_1_) {
      super(p_i45386_1_);
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }
}
