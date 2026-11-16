package com.hbm.blocks.machine.rbmk;

import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class RBMKDebris extends Block {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public RBMKDebris() {
      super(Material.iron);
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
