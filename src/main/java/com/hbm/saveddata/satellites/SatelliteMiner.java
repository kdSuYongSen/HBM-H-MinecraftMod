package com.hbm.saveddata.satellites;

import com.hbm.inventory.RecipesCommon;
import com.hbm.itempool.ItemPool;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import java.util.HashMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class SatelliteMiner extends SatelliteBase {
   private static final HashMap<Class<? extends SatelliteMiner>, String> CARGO = new HashMap<>();
   public double progress;
   public static final double SPEED = 5.555555555555556E-5;

   @Override
   public String getType() {
      return "ASTEROID_MINER";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      int progress = (int)Math.round(this.progress * 100.0);
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.MINER_ASTRO.ordinal())) + ".name",
            new Object[0]
         ),
         new ChatComponentTranslation("satellite.minerprogress", new Object[]{progress + "%"})
      };
   }

   @Override
   public void onUpdateTick(World world) {
      if (this.requestableSlots.length <= 0) {
         this.progress += 5.555555555555556E-5;
         if (this.progress >= 1.0) {
            this.progress = 0.0;
            WeightedRandomChestContent[] pool = ItemPool.getPool(this.getCargo());
            int itemAmount = 10 + world.rand.nextInt(6);
            this.requestableSlots = new ItemStack[itemAmount];

            for (int i = 0; i < itemAmount; i++) {
               this.requestableSlots[i] = ItemPool.getStack(pool, world.rand);
            }

            this.markDirty();
         }

         if (world.getTotalWorldTime() % 1200L == 0L) {
            this.markDirty();
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("progress", this.progress);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getDouble("progress");
   }

   public static void registerCargo(Class<? extends SatelliteMiner> minerSatelliteClass, String cargo) {
      CARGO.put(minerSatelliteClass, cargo);
   }

   public String getCargo() {
      return CARGO.get(this.getClass());
   }

   public static String getCargoForItem(RecipesCommon.ComparableStack satelliteItem) {
      Class<? extends SatelliteBase> satelliteClass = XSatelliteRegistry.itemToClass.getOrDefault(satelliteItem, null);
      return satelliteClass != null ? CARGO.getOrDefault(satelliteClass, null) : null;
   }

   static {
      registerCargo(SatelliteMiner.class, "POOL_SAT_MINER");
   }
}
