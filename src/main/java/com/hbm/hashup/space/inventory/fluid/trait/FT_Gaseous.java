// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/fluid/trait/FT_Gaseous.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.fluid.trait;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.inventory.fluid.FluidType;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;

public class FT_Gaseous extends FluidTrait {
   @Override
   public void addInfoHidden(List<String> info) {
      info.add(EnumChatFormatting.BLUE + "[Gaseous]");
   }

   public static void release(World world, FluidType type, double mB) {
      if (!world.isRemote) {
         boolean isGas = type.hasTrait(FT_Gaseous.class) || type.hasTrait(FluidTraitSimple.FT_Gaseous_ART.class);
         if (isGas) {
            CelestialBody.emitGas(world, type, mB);
         }
      }
   }

   public static void capture(World world, FluidType type, double mB) {
      if (!world.isRemote) {
         boolean isGas = type.hasTrait(FT_Gaseous.class) || type.hasTrait(FluidTraitSimple.FT_Gaseous_ART.class);
         if (isGas) {
            CelestialBody.consumeGas(world, type, mB);
         }
      }
   }
}
