// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/world/PlanetGen.java（1:1，仅重写包名）
package com.hbm.hashup.space.world;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.WorldGeneratorCelestial;
import com.hbm.hashup.space.dim.WorldProviderEarth;
import com.hbm.hashup.space.dim.Ike.WorldGeneratorIke;
import com.hbm.hashup.space.dim.Ike.WorldProviderIke;
import com.hbm.hashup.space.dim.dres.WorldGeneratorDres;
import com.hbm.hashup.space.dim.dres.WorldProviderDres;
import com.hbm.hashup.space.dim.duna.WorldGeneratorDuna;
import com.hbm.hashup.space.dim.duna.WorldProviderDuna;
import com.hbm.hashup.space.dim.eve.WorldGeneratorEve;
import com.hbm.hashup.space.dim.eve.WorldProviderEve;
import com.hbm.hashup.space.dim.laythe.WorldGeneratorLaythe;
import com.hbm.hashup.space.dim.laythe.WorldProviderLaythe;
import com.hbm.hashup.space.dim.minmus.WorldGeneratorMinmus;
import com.hbm.hashup.space.dim.minmus.WorldProviderMinmus;
import com.hbm.hashup.space.dim.moho.WorldGeneratorMoho;
import com.hbm.hashup.space.dim.moho.WorldProviderMoho;
import com.hbm.hashup.space.dim.moon.WorldGeneratorMoon;
import com.hbm.hashup.space.dim.moon.WorldProviderMoon;
import com.hbm.hashup.space.dim.orbit.WorldProviderOrbit;
import com.hbm.hashup.space.dim.tekto.WorldGeneratorTekto;
import com.hbm.hashup.space.dim.tekto.WorldProviderTekto;
import com.hbm.hashup.space.dim.thatmo.WorldProviderThatmo;
import com.hbm.hashup.space.util.SpaceMath;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.common.DimensionManager;

public class PlanetGen {
   private static ArrayList<Integer> spaceDimensions = new ArrayList<>();

   public static void init() {
      registerDimension(SpaceConfig.moonDimension, WorldProviderMoon.class);
      registerDimension(SpaceConfig.dunaDimension, WorldProviderDuna.class);
      registerDimension(SpaceConfig.ikeDimension, WorldProviderIke.class);
      registerDimension(SpaceConfig.eveDimension, WorldProviderEve.class);
      registerDimension(SpaceConfig.dresDimension, WorldProviderDres.class);
      registerDimension(SpaceConfig.mohoDimension, WorldProviderMoho.class);
      registerDimension(SpaceConfig.minmusDimension, WorldProviderMinmus.class);
      registerDimension(SpaceConfig.laytheDimension, WorldProviderLaythe.class);
      registerDimension(SpaceConfig.orbitDimension, WorldProviderOrbit.class);
      registerDimension(SpaceConfig.tektoDimension, WorldProviderTekto.class);
      registerDimension(SpaceConfig.thatmoDimension, WorldProviderThatmo.class);
      GameRegistry.registerWorldGenerator(new WorldGeneratorCelestial(), 2);
      GameRegistry.registerWorldGenerator(new WorldGeneratorMoon(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorDuna(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorIke(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorEve(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorDres(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorMoho(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorMinmus(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorLaythe(), 1);
      GameRegistry.registerWorldGenerator(new WorldGeneratorTekto(), 1);
   }

   public static int[] getSpaceDimensions() {
      return SpaceMath.intCollectionToArray(spaceDimensions);
   }

   private static void registerDimension(int dimensionId, Class<? extends WorldProvider> clazz) {
      DimensionManager.registerProviderType(dimensionId, clazz, false);
      DimensionManager.registerDimension(dimensionId, dimensionId);
      if (dimensionId != SpaceConfig.orbitDimension) {
         spaceDimensions.add(dimensionId);
      }
   }

   public static void overrideOverworldProvider() {
      DimensionManager.unregisterProviderType(0);
      DimensionManager.registerProviderType(0, WorldProviderEarth.class, true);
   }
}
