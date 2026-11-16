package com.hbm.blocks.generic;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.IIcon;

public class BlockMultiSlabMeta extends BlockMultiSlab {
   public int[] metas;

   public BlockMultiSlabMeta(Block single, Material mat, Block[] slabMaterials, int... metas) {
      super(single != null, mat);
      this.single = single;
      this.slabMaterials = slabMaterials;
      this.metas = new int[slabMaterials.length];

      for (int i = 0; i < metas.length; i++) {
         this.metas[i] = metas[i];
      }

      this.useNeighborBrightness = true;
      if (single == null) {
         for (int i = 0; i < slabMaterials.length; i++) {
            recipeGen.add(new Object[]{slabMaterials[i], metas[i], this, i});
         }
      }

      this.setBlockTextureName("hbm:concrete");
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int meta) {
      meta = (meta & 7) % this.slabMaterials.length;
      Block block = this.slabMaterials[meta];
      return block.getIcon(side, this.metas[meta]);
   }

   @Override
   public String func_150002_b(int meta) {
      meta = (meta & 7) % this.slabMaterials.length;
      return super.func_150002_b(meta) + "." + this.metas[meta];
   }
}
