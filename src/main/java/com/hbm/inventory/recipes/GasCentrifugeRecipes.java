package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.i18n.I18nUtil;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.item.ItemStack;

public class GasCentrifugeRecipes {
   private static Map<FluidStack, Object[]> gasCent = new HashMap<>();
   public static HashMap<FluidType, GasCentrifugeRecipes.PseudoFluidType> fluidConversions = new HashMap<>();

   public static Map<Object, Object[]> getGasCentrifugeRecipes() {
      Map<Object, Object[]> recipes = new HashMap<>();

      for (Entry<FluidStack, Object[]> entry : gasCent.entrySet()) {
         FluidStack input = (FluidStack)entry.getKey();
         ItemStack[] out = new ItemStack[4];
         ItemStack[] outputs = (ItemStack[])entry.getValue()[0];

         for (int j = 0; j < outputs.length; j++) {
            out[j] = outputs[j].copy();
         }

         for (int j = 0; j < 4; j++) {
            if (out[j] == null) {
               out[j] = new ItemStack(ModItems.nothing);
            }
         }

         recipes.put(ItemFluidIcon.make(input.type, input.fill), new Object[]{out, entry.getValue()[1], entry.getValue()[2]});
      }

      return recipes;
   }

   public static void register() {
      fluidConversions.put(Fluids.UF6, GasCentrifugeRecipes.PseudoFluidType.NUF6);
      fluidConversions.put(Fluids.PUF6, GasCentrifugeRecipes.PseudoFluidType.PF6);
      fluidConversions.put(Fluids.WATZ, GasCentrifugeRecipes.PseudoFluidType.MUD);
      gasCent.put(
         new FluidStack(1200, Fluids.UF6),
         new Object[]{
            new ItemStack[]{new ItemStack(ModItems.nugget_u238, 11), new ItemStack(ModItems.nugget_u235, 1), new ItemStack(ModItems.fluorite, 4)}, true, 4
         }
      );
      gasCent.put(
         new FluidStack(1200, Fluids.UF6),
         new Object[]{
            new ItemStack[]{new ItemStack(ModItems.nugget_u238, 6), new ItemStack(ModItems.nugget_uranium_fuel, 6), new ItemStack(ModItems.fluorite, 4)},
            false,
            2
         }
      );
      gasCent.put(
         new FluidStack(900, Fluids.PUF6),
         new Object[]{
            new ItemStack[]{new ItemStack(ModItems.nugget_pu238, 3), new ItemStack(ModItems.nugget_pu_mix, 6), new ItemStack(ModItems.fluorite, 3)}, false, 1
         }
      );
      gasCent.put(
         new FluidStack(1000, Fluids.WATZ),
         new Object[]{
            new ItemStack[]{
               new ItemStack(ModItems.powder_iron, 1),
               new ItemStack(ModItems.powder_lead, 1),
               new ItemStack(ModItems.nuclear_waste_tiny, 1),
               new ItemStack(ModItems.dust, 2)
            },
            false,
            2
         }
      );
   }

   public static class PseudoFluidType {
      public static HashMap<String, GasCentrifugeRecipes.PseudoFluidType> types = new HashMap<>();
      public static GasCentrifugeRecipes.PseudoFluidType NONE = new GasCentrifugeRecipes.PseudoFluidType("NONE", 0, 0, null, false, (ItemStack[])null);
      public static GasCentrifugeRecipes.PseudoFluidType HEUF6 = new GasCentrifugeRecipes.PseudoFluidType(
         "HEUF6", 300, 0, NONE, true, new ItemStack(ModItems.nugget_u238, 2), new ItemStack(ModItems.nugget_u235, 1), new ItemStack(ModItems.fluorite, 1)
      );
      public static GasCentrifugeRecipes.PseudoFluidType MEUF6 = new GasCentrifugeRecipes.PseudoFluidType(
         "MEUF6", 200, 100, HEUF6, false, new ItemStack(ModItems.nugget_u238, 1)
      );
      public static GasCentrifugeRecipes.PseudoFluidType LEUF6 = new GasCentrifugeRecipes.PseudoFluidType(
         "LEUF6", 300, 200, MEUF6, false, new ItemStack(ModItems.nugget_u238, 1), new ItemStack(ModItems.fluorite, 1)
      );
      public static GasCentrifugeRecipes.PseudoFluidType NUF6 = new GasCentrifugeRecipes.PseudoFluidType(
         "NUF6", 400, 300, LEUF6, false, new ItemStack(ModItems.nugget_u238, 1)
      );
      public static GasCentrifugeRecipes.PseudoFluidType PF6 = new GasCentrifugeRecipes.PseudoFluidType(
         "PF6", 300, 0, NONE, false, new ItemStack(ModItems.nugget_pu238, 1), new ItemStack(ModItems.nugget_pu_mix, 2), new ItemStack(ModItems.fluorite, 1)
      );
      public static GasCentrifugeRecipes.PseudoFluidType MUD_HEAVY = new GasCentrifugeRecipes.PseudoFluidType(
         "MUD_HEAVY",
         500,
         0,
         NONE,
         false,
         new ItemStack(ModItems.powder_iron, 1),
         new ItemStack(ModItems.dust, 1),
         new ItemStack(ModItems.nuclear_waste_tiny, 1)
      );
      public static GasCentrifugeRecipes.PseudoFluidType MUD = new GasCentrifugeRecipes.PseudoFluidType(
         "MUD", 1000, 500, MUD_HEAVY, false, new ItemStack(ModItems.powder_lead, 1), new ItemStack(ModItems.dust, 1)
      );
      public String name;
      int fluidConsumed;
      int fluidProduced;
      GasCentrifugeRecipes.PseudoFluidType outputFluid;
      boolean isHighSpeed;
      ItemStack[] output;

      PseudoFluidType(
         String name, int fluidConsumed, int fluidProduced, GasCentrifugeRecipes.PseudoFluidType outputFluid, boolean isHighSpeed, ItemStack... output
      ) {
         this.name = name;
         this.fluidConsumed = fluidConsumed;
         this.fluidProduced = fluidProduced;
         this.outputFluid = outputFluid;
         this.isHighSpeed = isHighSpeed;
         this.output = output;
         types.put(name, this);
      }

      public int getFluidConsumed() {
         return this.fluidConsumed;
      }

      public int getFluidProduced() {
         return this.fluidProduced;
      }

      public GasCentrifugeRecipes.PseudoFluidType getOutputType() {
         return this.outputFluid;
      }

      public ItemStack[] getOutput() {
         return this.output;
      }

      public boolean getIfHighSpeed() {
         return this.isHighSpeed;
      }

      public String getName() {
         return I18nUtil.resolveKey("hbmpseudofluid.".concat(this.name.toLowerCase(Locale.US)));
      }
   }
}
