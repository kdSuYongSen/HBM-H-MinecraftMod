package com.hbm.util;

import com.hbm.config.GeneralConfig;
import com.hbm.handler.HazmatRegistry;
import com.hbm.inventory.FluidContainer;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.IEventListener;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class Compat {
   public static final String MOD_GT6 = "gregtech";
   public static final String MOD_GCC = "GalacticraftCore";
   public static final String MOD_AR = "advancedrocketry";
   public static final String MOD_EF = "etfuturum";
   public static final String MOD_REC = "ReactorCraft";
   public static final String MOD_TIC = "TConstruct";
   public static final String MOD_RC = "Railcraft";
   public static final String MOD_TC = "tc";
   public static final String MOD_EIDS = "endlessids";
   public static final String MOD_ANG = "angelica";
   public static final String MOD_TOR = "Torcherino";
   public static final String MOD_OC = "OpenComputers";
   public static final String MOD_SIFT = "sift";
   public static Method getBiomeShortArray;

   public static Item tryLoadItem(String domain, String name) {
      return (Item)Item.itemRegistry.getObject(getReg(domain, name));
   }

   public static Block tryLoadBlock(String domain, String name) {
      return (Block)Block.blockRegistry.getObject(getReg(domain, name));
   }

   private static String getReg(String domain, String name) {
      return domain + ":" + name;
   }

   public static ItemStack getPreferredOreOutput(List<ItemStack> oreList) {
      int lowestPref = -1;
      ItemStack preferredStack = null;

      for (ItemStack item : oreList) {
         String modid = ItemStackUtil.getModIdFromItemStack(item);

         for (int i = 0; i < GeneralConfig.preferredOutputMod.length; i++) {
            if (modid.equals(GeneralConfig.preferredOutputMod[i])) {
               if (lowestPref < 0 || i < lowestPref) {
                  preferredStack = item;
                  lowestPref = i;
               }
               break;
            }
         }
      }

      return preferredStack != null ? preferredStack.copy() : oreList.get(0).copy();
   }

   public static boolean isModLoaded(String modid) {
      return Loader.isModLoaded(modid);
   }

   public static List<ItemStack> scrapeItemFromME(ItemStack meDrive) {
      List<ItemStack> stacks = new ArrayList<>();

      try {
         if (meDrive != null && meDrive.hasTagCompound()) {
            NBTTagCompound nbt = meDrive.getTagCompound();
            int types = nbt.getShort("it");

            for (int i = 0; i < types; i++) {
               NBTBase stackTag = nbt.getTag("#" + i);
               if (stackTag instanceof NBTTagCompound) {
                  NBTTagCompound compound = (NBTTagCompound)stackTag;
                  ItemStack stack = ItemStack.loadItemStackFromNBT(compound);
                  int count = nbt.getInteger("@" + i);
                  stack.stackSize = count;
                  stacks.add(stack);
               }
            }
         }
      } catch (Exception var9) {
      }

      return stacks;
   }

   public static void registerCompatHazmat() {
      double helmet = 0.2;
      double chest = 0.4;
      double legs = 0.3;
      double boots = 0.1;
      double p90 = 1.0;
      double p99 = 2.0;
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.radiation.head", p90 * helmet);
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.radiation.chest", p90 * chest);
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.radiation.legs", p90 * legs);
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.radiation.boots", p90 * boots);
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.universal.head", p99 * helmet);
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.universal.chest", p99 * chest);
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.universal.legs", p99 * legs);
      tryRegisterHazmat("gregtech", "gt.armor.hazmat.universal.boots", p99 * boots);
      tryRegisterHazmat("ReactorCraft", "reactorcraft_item_hazhelmet", p99 * helmet);
      tryRegisterHazmat("ReactorCraft", "reactorcraft_item_hazchest", p99 * chest);
      tryRegisterHazmat("ReactorCraft", "reactorcraft_item_hazlegs", p99 * legs);
      tryRegisterHazmat("ReactorCraft", "reactorcraft_item_hazboots", p99 * boots);
      tryRegisterHazmat("etfuturum", "netherite_helmet", p90 * helmet);
      tryRegisterHazmat("etfuturum", "netherite_chestplate", p90 * chest);
      tryRegisterHazmat("etfuturum", "netherite_leggings", p90 * legs);
      tryRegisterHazmat("etfuturum", "netherite_boots", p90 * boots);
   }

   private static void tryRegisterHazmat(String mod, String name, double resistance) {
      Item item = tryLoadItem(mod, name);
      if (item != null) {
         HazmatRegistry.registerHazmat(item, resistance);
      }
   }

   public static void registerCompatFluidContainers() {
      if (isModLoaded("tc") && GeneralConfig.enableFluidContainerCompat) {
         Item canister = tryLoadItem("tc", "emptyCanister");
         Item diesel = tryLoadItem("tc", "diesel");
         if (diesel != null && canister != null) {
            FluidContainerRegistry.registerContainer(new FluidContainer(new ItemStack(diesel), new ItemStack(canister), Fluids.DIESEL, 1000));
         }
      }
   }

   public static void handleRailcraftNonsense() {
      if (Loader.isModLoaded("Railcraft")) {
         MainRegistry.logger.info("#######################################################");
         MainRegistry.logger.info("| Railcraft detected, deploying anti-nonsense measures...");

         try {
            ConcurrentHashMap<Object, ArrayList<IEventListener>> listeners = (ConcurrentHashMap<Object, ArrayList<IEventListener>>)ReflectionHelper.getPrivateValue(
               EventBus.class, FMLCommonHandler.instance().bus(), new String[]{"listeners"}
            );
            Object nonsense = null;

            for (Object o : listeners.keySet()) {
               if (o.getClass().getName().equals("mods.railcraft.common.blocks.hidden.TrailTicker")) {
                  MainRegistry.logger.info("| Found TrailTicker!");
                  nonsense = o;
                  break;
               }
            }

            FMLCommonHandler.instance().bus().unregister(nonsense);
            MainRegistry.logger.info("| Successfully removed Railcraft nonsense.");
         } catch (Exception var4) {
            MainRegistry.logger.error("| Tried to remove Railcraft block but failed due to " + var4.getMessage());
         }

         MainRegistry.logger.info("#######################################################");
      }
   }

   public static Class getChunkBiomeHook() {
      try {
         return Class.forName("com.falsepattern.endlessids.mixin.helpers.ChunkBiomeHook");
      } catch (ClassNotFoundException var1) {
         return null;
      }
   }

   public static Method getBiomeShortArray() {
      if (getBiomeShortArray != null) {
         return getBiomeShortArray;
      } else {
         try {
            Method m = getChunkBiomeHook().getDeclaredMethod("getBiomeShortArray");
            getBiomeShortArray = m;
            return m;
         } catch (Exception var1) {
            return null;
         }
      }
   }

   public static short[] getBiomeShortArray(Object instance) {
      Method m = getBiomeShortArray();
      if (m != null) {
         try {
            return (short[])m.invoke(instance);
         } catch (Exception var3) {
         }
      }

      return null;
   }

   public static boolean isPositionLoaded(World world, int x, int z) {
      return world.getChunkProvider().chunkExists(x >> 4, z >> 4);
   }

   public static TileEntity getTileStandard(World world, int x, int y, int z) {
      return !isPositionLoaded(world, x, z) ? null : world.getTileEntity(x, y, z);
   }

   public static void blacklistAccelerator(Class clazz) {
      FMLInterModComms.sendMessage("Torcherino", "blacklist-tile", clazz.getName());
   }

   public static enum ReikaIsotope {
      C14(6.25F),
      U235(1.0F),
      U238(0.25F),
      Pu239(5.0F),
      Pu244(1.0F),
      Th232(0.1F),
      Rn222(100.0F),
      Ra226(7.5F),
      Sr90(30.0F),
      Po210(75.0F),
      Cs134(50.0F),
      Xe135(1250.0F),
      Zr93(2.5F),
      Mo99(100.0F),
      Cs137(20.0F),
      Tc99(2.75F),
      I131(150.0F),
      Pm147(50.0F),
      I129(1.5F),
      Sm151(10.0F),
      Ru106(50.0F),
      Kr85(30.0F),
      Pd107(1.5F),
      Se79(5.0F),
      Gd155(50.0F),
      Sb125(50.0F),
      Sn126(5.0F),
      Xe136(0.0F),
      I135(2000.0F),
      Xe131(100.0F),
      Ru103(10000.0F),
      Pm149(100.0F),
      Rh105(2000.0F);

      private float rads;

      private ReikaIsotope(float rads) {
         this.rads = rads;
      }

      public float getRad() {
         return this.rads;
      }
   }
}
