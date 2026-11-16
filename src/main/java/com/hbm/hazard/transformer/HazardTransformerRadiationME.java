package com.hbm.hazard.transformer;

import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.util.Compat;
import java.util.List;
import net.minecraft.item.ItemStack;

public class HazardTransformerRadiationME extends HazardTransformerBase {
   @Override
   public void transformPre(ItemStack stack, List<HazardEntry> entries) {
   }

   @Override
   public void transformPost(ItemStack stack, List<HazardEntry> entries) {
      String name = stack.getItem().getClass().getName();
      if (name.equals("appeng.items.storage.ItemBasicStorageCell") || name.equals("appeng.items.tools.powered.ToolPortableCell")) {
         List<ItemStack> stacks = Compat.scrapeItemFromME(stack);
         float radiation = 0.0F;

         for (ItemStack held : stacks) {
            radiation += HazardSystem.getHazardLevelFromStack(held, HazardRegistry.RADIATION) * held.stackSize;
         }

         if (radiation > 0.0F) {
            entries.add(new HazardEntry(HazardRegistry.RADIATION, radiation));
         }
      }
   }
}
