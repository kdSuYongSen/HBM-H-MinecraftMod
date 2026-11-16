package com.hbm.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import java.util.ArrayList;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BlockResourceStone extends BlockEnumMulti {
   public BlockResourceStone() {
      super(Material.rock, BlockEnums.EnumStoneType.class, true, true);
   }

   public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune) {
      if (meta == BlockEnums.EnumStoneType.ASBESTOS.ordinal()) {
         world.setBlock(x, y, z, ModBlocks.gas_asbestos);
      }

      super.dropBlockAsItemWithChance(world, x, y, z, meta, chance, fortune);
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
      if (meta == BlockEnums.EnumStoneType.MALACHITE.ordinal()) {
         ArrayList<ItemStack> ret = new ArrayList<>();
         ret.add(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.MALACHITE, 3 + fortune + world.rand.nextInt(fortune + 2)));
         return ret;
      } else {
         return super.getDrops(world, x, y, z, meta, fortune);
      }
   }
}
