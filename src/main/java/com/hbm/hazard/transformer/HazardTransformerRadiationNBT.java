package com.hbm.hazard.transformer;

import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import java.util.List;
import net.minecraft.item.ItemStack;

public class HazardTransformerRadiationNBT extends HazardTransformerBase {
   public static final String RAD_KEY = "hfrHazRadiation";

   @Override
   public void transformPre(ItemStack stack, List<HazardEntry> entries) {
   }

   @Override
   public void transformPost(ItemStack stack, List<HazardEntry> entries) {
      if (stack.hasTagCompound() && stack.stackTagCompound.hasKey("hfrHazRadiation")) {
         entries.add(new HazardEntry(HazardRegistry.RADIATION, stack.stackTagCompound.getFloat("hfrHazRadiation")));
      }
   }
}
