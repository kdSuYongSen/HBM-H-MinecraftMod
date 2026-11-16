package api.hbm.fluidmk2;

import com.hbm.inventory.fluid.FluidType;
import net.minecraft.item.ItemStack;

public interface IFillableItem {
   boolean acceptsFluid(FluidType var1, ItemStack var2);

   int tryFill(FluidType var1, int var2, ItemStack var3);

   boolean providesFluid(FluidType var1, ItemStack var2);

   int tryEmpty(FluidType var1, int var2, ItemStack var3);

   FluidType getFirstFluidType(ItemStack var1);

   int getFill(ItemStack var1);
}
