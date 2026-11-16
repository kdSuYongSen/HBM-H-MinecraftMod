package com.hbm.hazard.transformer;

import com.hbm.blocks.generic.BlockStorageCrate;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.items.ModItems;
import com.hbm.util.BobMathUtil;
import com.hbm.util.ItemStackUtil;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class HazardTransformerRadiationContainer extends HazardTransformerBase {
   @Override
   public void transformPre(ItemStack stack, List<HazardEntry> entries) {
   }

   @Override
   public void transformPost(ItemStack stack, List<HazardEntry> entries) {
      boolean isCrate = Block.getBlockFromItem(stack.getItem()) instanceof BlockStorageCrate;
      boolean isBox = stack.getItem() == ModItems.containment_box;
      boolean isBag = stack.getItem() == ModItems.plastic_bag;
      boolean isContainer = stack.getItem() == ModItems.toolbox;
      if (isCrate || isBox || isBag || isContainer) {
         if (stack.hasTagCompound()) {
            float radiation = 0.0F;
            if (isContainer) {
               ItemStack[] items = ItemStackUtil.readStacksFromNBT(stack, 24);
               if (items != null) {
                  for (ItemStack held : items) {
                     if (held != null) {
                        radiation += HazardSystem.getHazardLevelFromStack(held, HazardRegistry.RADIATION) * held.stackSize;
                     }
                  }
               }
            }

            if (isCrate) {
               for (int i = 0; i < 104; i++) {
                  ItemStack heldx = ItemStack.loadItemStackFromNBT(stack.stackTagCompound.getCompoundTag("slot" + i));
                  if (heldx != null) {
                     radiation += HazardSystem.getHazardLevelFromStack(heldx, HazardRegistry.RADIATION) * heldx.stackSize;
                  }
               }
            }

            if (isBox) {
               ItemStack[] fromNBT = ItemStackUtil.readStacksFromNBT(stack, 20);
               if (fromNBT == null) {
                  return;
               }

               for (ItemStack heldx : fromNBT) {
                  if (heldx != null) {
                     radiation += HazardSystem.getHazardLevelFromStack(heldx, HazardRegistry.RADIATION) * heldx.stackSize;
                  }
               }

               radiation = (float)BobMathUtil.squirt(radiation);
            }

            if (isBag) {
               ItemStack[] fromNBT = ItemStackUtil.readStacksFromNBT(stack, 1);
               if (fromNBT == null) {
                  return;
               }

               for (ItemStack heldxx : fromNBT) {
                  if (heldxx != null) {
                     radiation += HazardSystem.getHazardLevelFromStack(heldxx, HazardRegistry.RADIATION) * heldxx.stackSize;
                  }
               }

               radiation *= 2.0F;
            }

            if (radiation > 0.0F) {
               entries.add(new HazardEntry(HazardRegistry.RADIATION, radiation));
            }
         }
      }
   }
}
