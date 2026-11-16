package com.hbm.inventory.fluid.trait;

import com.google.common.collect.HashBiMap;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.World;

public abstract class FluidTrait {
   public static List<Class<? extends FluidTrait>> traitList = new ArrayList<>();
   public static HashBiMap<String, Class<? extends FluidTrait>> traitNameMap = HashBiMap.create();

   private static void registerTrait(String name, Class<? extends FluidTrait> clazz) {
      traitNameMap.put(name, clazz);
      traitList.add(clazz);
   }

   public void addInfo(List<String> info) {
   }

   public void addInfoHidden(List<String> info) {
   }

   public void onFluidRelease(World world, int x, int y, int z, FluidTank tank, int overflowAmount, FluidTrait.FluidReleaseType type) {
   }

   public void serializeJSON(JsonWriter writer) throws IOException {
   }

   public void deserializeJSON(JsonObject obj) {
   }

   public static void onRelease(World world, int x, int y, int z, FluidType type, FluidTank tank, FluidTrait.FluidReleaseType release, int mB) {
      for (FluidTrait trait : type.traits.values()) {
         trait.onFluidRelease(world, x, y, z, tank, mB, release);
      }
   }

   static {
      registerTrait("corrosive", FT_Corrosive.class);
      registerTrait("flammable", FT_Flammable.class);
      registerTrait("combustible", FT_Combustible.class);
      registerTrait("polluting", FT_Polluting.class);
      registerTrait("heatable", FT_Heatable.class);
      registerTrait("coolable", FT_Coolable.class);
      registerTrait("pwrmoderator", FT_PWRModerator.class);
      registerTrait("poison", FT_Poison.class);
      registerTrait("toxin", FT_Toxin.class);
      registerTrait("ventradiation", FT_VentRadiation.class);
      registerTrait("pheromone", FT_Pheromone.class);
      registerTrait("gaseous", FluidTraitSimple.FT_Gaseous.class);
      registerTrait("gaseous_art", FluidTraitSimple.FT_Gaseous_ART.class);
      registerTrait("liquid", FluidTraitSimple.FT_Liquid.class);
      registerTrait("viscous", FluidTraitSimple.FT_Viscous.class);
      registerTrait("plasma", FluidTraitSimple.FT_Plasma.class);
      registerTrait("amat", FluidTraitSimple.FT_Amat.class);
      registerTrait("leadcontainer", FluidTraitSimple.FT_LeadContainer.class);
      registerTrait("delicious", FluidTraitSimple.FT_Delicious.class);
      registerTrait("noid", FluidTraitSimple.FT_NoID.class);
      registerTrait("nocontainer", FluidTraitSimple.FT_NoContainer.class);
      registerTrait("unsiphonable", FluidTraitSimple.FT_Unsiphonable.class);
   }

   public static enum FluidReleaseType {
      VOID,
      BURN,
      SPILL;
   }
}
