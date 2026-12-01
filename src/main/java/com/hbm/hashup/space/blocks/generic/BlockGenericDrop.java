// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockGenericDrop.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import com.hbm.blocks.generic.BlockGeneric;

public class BlockGenericDrop extends BlockGeneric {
   private Block drops;

   public BlockGenericDrop(Material material, Block drops) {
      super(material);
      this.drops = drops;
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return Item.getItemFromBlock(this.drops);
   }
}
