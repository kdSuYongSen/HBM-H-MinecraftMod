package com.hbm.crafting.handlers;

import com.hbm.blocks.generic.BlockStorageCrate;
import com.hbm.blocks.machine.BlockMassStorage;
import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

public class ContainerUpgradeCraftingHandler extends ShapedOreRecipe {
   public ContainerUpgradeCraftingHandler(ItemStack result, Object... items) {
      super(result, items);
   }

   public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
      ItemStack source = getFirstContainer(inventoryCrafting);
      ItemStack result = super.getCraftingResult(inventoryCrafting);
      result.setTagCompound(source.getTagCompound());
      return result;
   }

   private static ItemStack getFirstContainer(InventoryCrafting inventoryCrafting) {
      for (int i = 0; i < 9; i++) {
         ItemStack itemstack = inventoryCrafting.getStackInRowAndColumn(i % 3, i / 3);
         if (itemstack != null) {
            Block block = Block.getBlockFromItem(itemstack.getItem());
            if (block != null && (block instanceof BlockStorageCrate || block instanceof BlockMassStorage)) {
               return itemstack;
            }
         }
      }

      return null;
   }
}
