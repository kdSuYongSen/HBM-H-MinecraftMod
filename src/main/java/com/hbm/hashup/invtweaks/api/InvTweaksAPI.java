package com.hbm.hashup.invtweaks.api;

import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import net.minecraft.item.ItemStack;

public interface InvTweaksAPI {
   void addOnLoadListener(IItemTreeListener var1);

   boolean removeOnLoadListener(IItemTreeListener var1);

   void setSortKeyEnabled(boolean var1);

   void setTextboxMode(boolean var1);

   int compareItems(ItemStack var1, ItemStack var2);

   void sort(ContainerSection var1, SortingMethod var2);
}
