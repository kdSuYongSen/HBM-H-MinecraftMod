package com.hbm.hazard.transformer;

import com.hbm.hazard.HazardEntry;
import java.util.List;
import net.minecraft.item.ItemStack;

public abstract class HazardTransformerBase {
   public abstract void transformPre(ItemStack var1, List<HazardEntry> var2);

   public abstract void transformPost(ItemStack var1, List<HazardEntry> var2);
}
