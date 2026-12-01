// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/CelestialBody.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.dim.trait.CBT_Dyson;
import com.hbm.hashup.space.dim.trait.CBT_War;
import com.hbm.hashup.space.dim.trait.CBT_Water;
import com.hbm.hashup.space.dim.trait.CelestialBodyTrait;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Gaseous;
import com.hbm.hashup.space.inventory.recipes.AtmosphereRecipes;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.hashup.space.render.shader.SpaceShader;
import com.hbm.hashup.space.util.AstronomyUtil;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.DimensionManager;
import com.hbm.hashup.space.util.SpaceLivingProps;

public class CelestialBody {
   public String name;
   public int dimensionId = 0;
   public boolean canLand = false;
   public float massKg = 0.0F;
   public float radiusKm = 0.0F;
   public float semiMajorAxisKm = 0.0F;
   public float semiMinorAxisFactor = 0.0F;
   public float eccentricity = 0.0F;
   public float inclination = 0.0F;
   public float ascendingNode = 0.0F;
   public float argumentPeriapsis = 0.0F;
   private int rotationalPeriod = 21600;
   public float axialTilt = 0.0F;
   private int minProcessingLevel = 0;
   public ResourceLocation texture = null;
   public ResourceLocation biomeMask = null;
   public ResourceLocation cityMask = null;
   public float[] color = new float[]{0.4F, 0.4F, 0.4F};
   public String tidallyLockedTo = null;
   public boolean hasRings = false;
   public float ringTilt = 0.0F;
   public float[] ringColor = new float[]{0.5F, 0.5F, 0.5F};
   public float ringSize = 2.0F;
   public boolean hasIce = false;
   public FluidType gas;
   public List<CelestialBody> satellites = new ArrayList<>();
   public CelestialBody parent = null;
   private HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> traits = new HashMap<>();
   public ResourceLocation stoneTexture;
   public ResourceLocation surfaceTexture;
   public SolarSystem.Body type;
   @SideOnly(Side.CLIENT)
   public SpaceShader shader;
   public float shaderScale = 1.0F;
   private static HashMap<Integer, CelestialBody> dimToBodyMap = new HashMap<>();
   private static HashMap<String, CelestialBody> nameToBodyMap = new HashMap<>();

   public CelestialBody(String name) {
      this.name = name;
      this.texture = new ResourceLocation("hbmhashup", "textures/misc/space/" + name + ".png");
      nameToBodyMap.put(name, this);
   }

   public CelestialBody(String name, int id, SolarSystem.Body type) {
      this(name);
      this.dimensionId = id;
      this.canLand = true;
      this.type = type;
      dimToBodyMap.put(id, this);
   }

   public CelestialBody withMassRadius(float kg, float km) {
      this.massKg = kg;
      this.radiusKm = km;
      return this;
   }

   public CelestialBody withOrbitalParameters(
      float semiMajorAxisKm, float eccentricity, float argumentPeriapsisDegrees, float inclinationDegrees, float ascendingNodeDegrees
   ) {
      this.semiMajorAxisKm = semiMajorAxisKm;
      this.semiMinorAxisFactor = (float)Math.sqrt(1.0F - eccentricity * eccentricity);
      this.eccentricity = eccentricity;
      this.argumentPeriapsis = (float)Math.toRadians(argumentPeriapsisDegrees);
      this.inclination = (float)Math.toRadians(inclinationDegrees);
      this.ascendingNode = (float)Math.toRadians(ascendingNodeDegrees);
      return this;
   }

   public CelestialBody withRotationalPeriod(int seconds) {
      this.rotationalPeriod = seconds;
      return this;
   }

   public CelestialBody withAxialTilt(float degrees) {
      this.axialTilt = degrees;
      return this;
   }

   public CelestialBody withMinProcessingLevel(int level) {
      this.minProcessingLevel = level;
      return this;
   }

   public CelestialBody withTexture(ResourceLocation location) {
      this.texture = location;
      return this;
   }

   public CelestialBody withCityMask(ResourceLocation location) {
      this.cityMask = location;
      return this;
   }

   public CelestialBody withBiomeMask(ResourceLocation location) {
      this.biomeMask = location;
      return this;
   }

   public CelestialBody withBlockTextures(String stone, String surface) {
      this.stoneTexture = new ResourceLocation(stone);
      this.surfaceTexture = new ResourceLocation(surface);
      return this;
   }

   public CelestialBody withColor(float... color) {
      this.color = color;
      return this;
   }

   public CelestialBody withTidalLockingTo(String name) {
      this.tidallyLockedTo = name;
      return this;
   }

   public CelestialBody withRings(float tilt, float size, float... color) {
      this.hasRings = true;
      this.ringTilt = tilt;
      this.ringSize = size;
      this.ringColor = color;
      return this;
   }

   public CelestialBody withGas(FluidType gas) {
      this.gas = gas;
      return this;
   }

   public CelestialBody withSatellites(CelestialBody... bodies) {
      Collections.addAll(this.satellites, bodies);

      for (CelestialBody body : bodies) {
         body.parent = this;
      }

      return this;
   }

   public CelestialBody withTraits(CelestialBodyTrait... traits) {
      for (CelestialBodyTrait trait : traits) {
         this.traits.put((Class<? extends CelestialBodyTrait>)trait.getClass(), trait);
      }

      return this;
   }

   public CelestialBody withShader(ResourceLocation fragmentShader) {
      return this.withShader(fragmentShader, 1.0F);
   }

   public CelestialBody withShader(ResourceLocation fragmentShader, float scale) {
      if (FMLCommonHandler.instance().getEffectiveSide() == Side.SERVER) {
         return this;
      } else {
         this.shader = new SpaceShader(fragmentShader);
         this.shaderScale = scale;
         return this;
      }
   }

   public CelestialBody withIce(boolean hasIce) {
      this.hasIce = hasIce;
      return this;
   }

   public static void setTraits(World world, CelestialBodyTrait... traits) {
      SolarSystemWorldSavedData traitsData = SolarSystemWorldSavedData.get(world);
      traitsData.setTraits(getBody(world).name, traits);
   }

   public static void setTraits(World world, Map<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> traits) {
      setTraits(world, traits.values().toArray(new CelestialBodyTrait[traits.size()]));
   }

   public void setTraits(CelestialBodyTrait... traits) {
      SolarSystemWorldSavedData traitsData = SolarSystemWorldSavedData.get();
      traitsData.setTraits(this.name, traits);
   }

   public void setTraits(Map<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> traits) {
      this.setTraits(traits.values().toArray(new CelestialBodyTrait[traits.size()]));
   }

   public static HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> getTraits(World world) {
      SolarSystemWorldSavedData traitsData = SolarSystemWorldSavedData.get(world);
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = traitsData.getTraits(getBody(world).name);
      if (currentTraits == null) {
         currentTraits = new HashMap<>();
         CelestialBody body = getBody(world);

         for (CelestialBodyTrait trait : body.traits.values()) {
            currentTraits.put((Class<? extends CelestialBodyTrait>)trait.getClass(), trait);
         }
      }

      return currentTraits;
   }

   public HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> getTraits() {
      SolarSystemWorldSavedData traitsData = SolarSystemWorldSavedData.get();
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = traitsData.getTraits(this.name);
      if (currentTraits == null) {
         currentTraits = new HashMap<>();

         for (CelestialBodyTrait trait : this.traits.values()) {
            currentTraits.put((Class<? extends CelestialBodyTrait>)trait.getClass(), trait);
         }
      }

      return currentTraits;
   }

   public static void modifyTraits(World world, CelestialBodyTrait... traits) {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = getTraits(world);

      for (CelestialBodyTrait trait : traits) {
         currentTraits.put((Class<? extends CelestialBodyTrait>)trait.getClass(), trait);
      }

      setTraits(world, currentTraits);
   }

   public void modifyTraits(CelestialBodyTrait... traits) {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = this.getTraits();

      for (CelestialBodyTrait trait : traits) {
         currentTraits.put((Class<? extends CelestialBodyTrait>)trait.getClass(), trait);
      }

      this.setTraits(currentTraits);
   }

   public static void clearTraits(World world) {
      SolarSystemWorldSavedData traitsData = SolarSystemWorldSavedData.get(world);
      traitsData.clearTraits(getBody(world).name);
   }

   public void clearTraits() {
      SolarSystemWorldSavedData traitsData = SolarSystemWorldSavedData.get();
      traitsData.clearTraits(this.name);
   }

   public static void degas(World world) {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = getTraits(world);
      currentTraits.remove(CBT_Atmosphere.class);
      setTraits(world, currentTraits);
   }

   public static boolean consumeGas(World world, FluidType fluid, double amount) {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = getTraits(world);
      CBT_Atmosphere atmosphere = (CBT_Atmosphere)currentTraits.get(CBT_Atmosphere.class);
      if (atmosphere == null) {
         return false;
      } else {
         boolean didConsume = false;
         int emptyIndex = -1;

         for (int i = 0; i < atmosphere.fluids.size(); i++) {
            CBT_Atmosphere.FluidEntry entry = atmosphere.fluids.get(i);
            if (entry.fluid == fluid) {
               entry.pressure -= amount / 1.0E12;
               didConsume = true;
               emptyIndex = entry.pressure <= 0.0 ? i : -1;
               break;
            }
         }

         if (emptyIndex >= 0) {
            atmosphere.fluids.remove(emptyIndex);
            if (atmosphere.fluids.size() == 0) {
               currentTraits.remove(CBT_Atmosphere.class);
            }
         }

         setTraits(world, currentTraits);
         return didConsume;
      }
   }

   public static void emitGas(World world, FluidType fluid, double amount) {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = getTraits(world);
      CBT_Atmosphere atmosphere = (CBT_Atmosphere)currentTraits.get(CBT_Atmosphere.class);
      if (atmosphere == null) {
         atmosphere = new CBT_Atmosphere();
         currentTraits.put(CBT_Atmosphere.class, atmosphere);
      }

      boolean hasFluid = false;

      for (CBT_Atmosphere.FluidEntry entry : atmosphere.fluids) {
         if (entry.fluid == fluid) {
            entry.pressure += amount / 1.0E12;
            hasFluid = true;
            break;
         }
      }

      if (!hasFluid) {
         if (atmosphere.fluids.size() >= 8) {
            atmosphere.sortDescending();
            atmosphere.fluids.remove(atmosphere.fluids.size() - 1);
         }

         atmosphere.fluids.add(new CBT_Atmosphere.FluidEntry(fluid, amount / 1.0E12));
      }

      setTraits(world, currentTraits);
   }

   public static boolean reactAtmosphere(World world, Entry<FluidStack, AtmosphereRecipes.AtmosphereRecipe> recipe) {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = getTraits(world);
      CBT_Atmosphere atmosphere = (CBT_Atmosphere)currentTraits.get(CBT_Atmosphere.class);
      int scale = 64;

      for (FluidStack recipeFluid : recipe.getValue().inputFluids) {
         boolean hasInput = false;

         for (CBT_Atmosphere.FluidEntry entry : atmosphere.fluids) {
            if (entry.fluid == recipeFluid.type && entry.pressure * 1.0E12 >= recipeFluid.fill * scale) {
               hasInput = true;
            }
         }

         if (!hasInput) {
            return false;
         }
      }

      for (FluidStack recipeFluid : recipe.getValue().inputFluids) {
         FT_Gaseous.capture(world, recipeFluid.type, recipeFluid.fill * scale);
      }

      FT_Gaseous.release(world, recipe.getKey().type, recipe.getKey().fill * scale);
      return true;
   }

   public static void updateChemistry(World world) {
      boolean hasUpdated = false;
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = getTraits(world);
      CBT_Atmosphere atmosphere = (CBT_Atmosphere)currentTraits.get(CBT_Atmosphere.class);
      CBT_Water water = (CBT_Water)currentTraits.get(CBT_Water.class);
      if (water == null && atmosphere != null) {
         double pressure = 0.0;

         for (CBT_Atmosphere.FluidEntry entry : atmosphere.fluids) {
            if (entry.fluid == Fluids.STEAM
               || entry.fluid == Fluids.HOTSTEAM
               || entry.fluid == Fluids.SUPERHOTSTEAM
               || entry.fluid == Fluids.ULTRAHOTSTEAM
               || entry.fluid == Fluids.SPENTSTEAM) {
               pressure += entry.pressure;
            }
         }

         if (pressure > 0.2) {
            currentTraits.put(CBT_Water.class, new CBT_Water());
            hasUpdated = true;
         }
      }

      if (atmosphere != null) {
         for (Entry<FluidStack, AtmosphereRecipes.AtmosphereRecipe> recipe : AtmosphereRecipes.getRecipesMap().entrySet()) {
            if (reactAtmosphere(world, recipe)) {
               hasUpdated = true;
            }
         }
      }

      if (hasUpdated) {
         setTraits(world, currentTraits);
      }
   }

   public static void updateSwarms() {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = SolarSystem.kerbol.getTraits();
      CBT_Dyson dyson = (CBT_Dyson)currentTraits.get(CBT_Dyson.class);
      if (dyson != null) {
         dyson.attenuate();
      }
   }

   public static void damage(int dmg, World world) {
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> currentTraits = getTraits(world);
      CBT_War war = (CBT_War)currentTraits.get(CBT_War.class);
      if (war == null) {
         war = new CBT_War();
         currentTraits.put(CBT_War.class, war);
      }

      if (war.shield > 0) {
         war.shield -= dmg;
      } else {
         war.health -= dmg;
      }

      setTraits(world, currentTraits);
   }

   public static Collection<CelestialBody> getAllBodies() {
      return nameToBodyMap.values();
   }

   public static Collection<CelestialBody> getLandableBodies() {
      return dimToBodyMap.values();
   }

   public static CelestialBody getBody(String name) {
      CelestialBody body = nameToBodyMap.get(name);
      return body != null ? body : dimToBodyMap.get(0);
   }

   public static CelestialBody getBody(int id) {
      CelestialBody body = dimToBodyMap.get(id);
      return body != null ? body : dimToBodyMap.get(0);
   }

   public static CelestialBody getBodyOrNull(int id) {
      return dimToBodyMap.get(id);
   }

   public static CelestialBody getBody(World world) {
      return getBody(world.provider.dimensionId);
   }

   public static ItemVOTVdrive.Target getTarget(World world, int x, int z) {
      if (inOrbit(world)) {
         OrbitalStation station = !world.isRemote ? OrbitalStation.getStationFromPosition(x, z) : OrbitalStation.clientStation;
         return new ItemVOTVdrive.Target(station.orbiting, true, station.hasStation);
      } else {
         return new ItemVOTVdrive.Target(getBody(world), false, true);
      }
   }

   public static CelestialBody getStar(World world) {
      return getBody(world).getStar();
   }

   public static CelestialBody getPlanet(World world) {
      return getBody(world).getPlanet();
   }

   public static float getGravity(EntityLivingBase entity) {
      if (entity instanceof EntityWaterMob) {
         return 1.6F;
      } else if (inOrbit(entity.worldObj)) {
         if (SpaceLivingProps.hasGravity(entity)) {
            OrbitalStation station = entity.worldObj.isRemote
               ? OrbitalStation.clientStation
               : OrbitalStation.getStationFromPosition((int)entity.posX, (int)entity.posZ);
            float gravity = 1.6F * station.gravityMultiplier;
            return gravity < 0.2 ? 0.0F : gravity;
         } else {
            return 0.0F;
         }
      } else {
         CelestialBody body = getBody(entity.worldObj);
         return body.getSurfaceGravity() * 0.16309887F;
      }
   }

   public static boolean inOrbit(World world) {
      return world.provider.dimensionId == SpaceConfig.orbitDimension;
   }

   public static SolarSystem.Body getEnum(World world) {
      return getBody(world).getEnum();
   }

   public static int getMeta(World world) {
      return getBody(world).getEnum().ordinal();
   }

   public static double getRotationalPeriod(World world) {
      return getBody(world).getRotationalPeriod();
   }

   public static float getSemiMajorAxis(World world) {
      return getBody(world).semiMajorAxisKm;
   }

   public static boolean hasTrait(World world, Class<? extends CelestialBodyTrait> trait) {
      return getBody(world).hasTrait(trait);
   }

   public static <T extends CelestialBodyTrait> T getTrait(World world, Class<? extends T> trait) {
      return getBody(world).getTrait(trait);
   }

   public static boolean hasDefaultTrait(World world, Class<? extends CelestialBodyTrait> trait) {
      return getBody(world).hasDefaultTrait(trait);
   }

   public static <T extends CelestialBodyTrait> T getDefaultTrait(World world, Class<? extends T> trait) {
      return getBody(world).getDefaultTrait(trait);
   }

   public String getUnlocalizedName() {
      return this.name;
   }

   public SolarSystem.Body getEnum() {
      return this.type;
   }

   public CelestialBody getStar() {
      CelestialBody body = this;

      while (body.parent != null) {
         body = body.parent;
      }

      return body;
   }

   public CelestialBody getPlanet() {
      if (this.parent == null) {
         return this;
      } else {
         CelestialBody body = this;

         while (body.parent.parent != null) {
            body = body.parent;
         }

         return body;
      }
   }

   public double getRotationalPeriod() {
      return this.rotationalPeriod * (0.05555555555555555 / AstronomyUtil.TIME_MULTIPLIER) * 20.0;
   }

   public double getOrbitalPeriod() {
      double semiMajorAxis = this.semiMajorAxisKm * 1000.0F;
      double orbitalPeriod = (Math.PI * 2) * Math.sqrt(semiMajorAxis * semiMajorAxis * semiMajorAxis / (6.6743014E-11F * this.parent.massKg));
      return orbitalPeriod / 21600.0;
   }

   public float getSurfaceGravity() {
      float radius = this.radiusKm * 1000.0F;
      return 6.6743014E-11F * this.massKg / (radius * radius);
   }

   public float getSunPower() {
      float distanceAU = this.getPlanet().semiMajorAxisKm / 1.359984E7F;
      return 1.0F / (distanceAU * distanceAU);
   }

   public int getProcessingLevel(CelestialBody from) {
      int level = 3;
      byte var3;
      if (this == from) {
         var3 = 0;
      } else if (this != from.parent && this.parent != from) {
         var3 = 1;
      } else {
         var3 = 0;
      }

      return Math.max(var3, this.minProcessingLevel);
   }

   public boolean hasTrait(Class<? extends CelestialBodyTrait> trait) {
      return this.getTraitsUnsafe().containsKey(trait);
   }

   public <T extends CelestialBodyTrait> T getTrait(Class<? extends T> trait) {
      return (T)this.getTraitsUnsafe().get(trait);
   }

   private HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> getTraitsUnsafe() {
      Side side = FMLCommonHandler.instance().getEffectiveSide();
      HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> traits;
      if (side == Side.CLIENT) {
         traits = SolarSystemWorldSavedData.getClientTraits(this.name);
      } else {
         traits = SolarSystemWorldSavedData.get().getTraits(this.name);
      }

      return traits != null ? traits : this.traits;
   }

   public boolean hasDefaultTrait(Class<? extends CelestialBodyTrait> trait) {
      return this.traits.containsKey(trait);
   }

   public <T extends CelestialBodyTrait> T getDefaultTrait(Class<? extends T> trait) {
      return (T)this.traits.get(trait);
   }

   public int[] getHeightmap(int chunkX, int chunkZ) {
      WorldServer world = DimensionManager.getWorld(this.dimensionId);
      if (world == null) {
         DimensionManager.initDimension(this.dimensionId);
         world = DimensionManager.getWorld(this.dimensionId);
         if (world == null) {
            return null;
         }
      }

      Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
      return chunk.heightMap;
   }
}
