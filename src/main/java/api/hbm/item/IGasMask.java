package api.hbm.item;

import com.hbm.util.ArmorRegistry;
import java.util.ArrayList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public interface IGasMask {
   ArrayList<ArmorRegistry.HazardClass> getBlacklist(ItemStack var1, EntityLivingBase var2);

   ItemStack getFilter(ItemStack var1, EntityLivingBase var2);

   boolean isFilterApplicable(ItemStack var1, EntityLivingBase var2, ItemStack var3);

   void installFilter(ItemStack var1, EntityLivingBase var2, ItemStack var3);

   void damageFilter(ItemStack var1, EntityLivingBase var2, int var3);
}
