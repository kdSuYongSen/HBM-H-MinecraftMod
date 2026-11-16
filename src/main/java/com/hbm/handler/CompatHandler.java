package com.hbm.handler;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemRTTYCard;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Callable;
import li.cil.oc.api.Driver;
import li.cil.oc.api.Items;
import li.cil.oc.api.fs.FileSystem;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.ManagedPeripheral;
import li.cil.oc.api.network.SidedComponent;
import li.cil.oc.api.network.SimpleComponent;
import li.cil.oc.api.network.SimpleComponent.SkipInjection;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CompatHandler {
   public static HashMap<String, CompatHandler.FloppyDisk> disks = new HashMap<>();
   public static final String nullComponent = "ntm_null";

   public static Object[] steamTypeToInt(FluidType type) {
      int typeId = type.getID();
      if (typeId == Fluids.HOTSTEAM.getID()) {
         return new Object[]{1};
      } else if (typeId == Fluids.SUPERHOTSTEAM.getID()) {
         return new Object[]{2};
      } else {
         return typeId == Fluids.ULTRAHOTSTEAM.getID() ? new Object[]{3} : new Object[]{0};
      }
   }

   public static FluidType intToSteamType(int arg) {
      switch (arg) {
         case 1:
            return Fluids.HOTSTEAM;
         case 2:
            return Fluids.SUPERHOTSTEAM;
         case 3:
            return Fluids.ULTRAHOTSTEAM;
         default:
            return Fluids.STEAM;
      }
   }

   public static void init() {
      if (Loader.isModLoaded("OpenComputers")) {
         doInit();
      }
   }

   public static void postInit() {
      if (Loader.isModLoaded("OpenComputers")) {
         doPostInit();
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   private static void doInit() {
      Driver.add(new ItemRTTYCard.Driver(ModItems.rtty_card));
   }

   @Method(
      modid = "OpenComputers"
   )
   private static void doPostInit() {
      disks.put("PWRangler", new CompatHandler.FloppyDisk("PWRangler", CompatHandler.OCColors.CYAN.ordinal()));
      Logger logger = LogManager.getLogger("HBM");
      logger.info("Loading OpenComputers disks...");
      if (disks.isEmpty()) {
         logger.info("No disks registered; see com.hbm.handler.CompatHandler.disks");
      } else {
         disks.forEach((s, disk) -> {
            FileSystem fs = li.cil.oc.api.FileSystem.fromClass(MainRegistry.class, "hbm", "disks/" + disk.fs.name);
            if (fs == null) {
               logger.error("Error loading disk: {} at /assets/hbm/disks/{}", new Object[]{s, disk.fs.name});
               logger.error("This is likely due to the path to the disk being non-existent.");
            } else {
               disk.item = Items.registerFloppy(s, disk.color, disk.fs);
               logger.info("Registered disk: {} at /assets/hbm/disks/{}", new Object[]{s, disk.fs.name});
            }
         });
         logger.info("OpenComputers disks registered.");
         List<ItemStack> floppyDisks = new RecipesCommon.OreDictStack("oc:floppy").toStacks();
         if (!floppyDisks.isEmpty()) {
            CraftingManager.addShapelessAuto(disks.get("PWRangler").item, "oc:floppy", new ItemStack(ModBlocks.pwr_casing));
            logger.info("OpenComputers disk recipe added for PWRangler.");
         } else {
            logger.info("OpenComputers floppy disk oredict not found, recipes cannot be loaded!");
         }

         logger.info("OpenComputers disks loaded.");
      }
   }

   public static class FloppyDisk {
      protected final CompatHandler.ReadOnlyFileSystem fs;
      public final Byte color;
      public ItemStack item;

      FloppyDisk(String name, int color) {
         this.fs = new CompatHandler.ReadOnlyFileSystem(sanitizeName(name));
         this.color = (byte)color;
      }

      public static String sanitizeName(String input) {
         return input.toLowerCase().replaceAll("\\W", "");
      }
   }

   public static enum OCColors {
      BLACK(4473924, "dyeBlack"),
      RED(11743532, "dyeRed"),
      GREEN(3381521, "dyeGreen"),
      BROWN(5320730, "dyeBrown"),
      BLUE(6711039, "dyeBlue"),
      PURPLE(8073150, "dyePurple"),
      CYAN(6750207, "dyeCyan"),
      LIGHTGRAY(11250603, "dyeLightGray"),
      GRAY(6710886, "dyeGray"),
      PINK(14188952, "dyePink"),
      LIME(6750054, "dyeLime"),
      YELLOW(16777062, "dyeYellow"),
      LIGHTBLUE(11184895, "dyeLightBlue"),
      MAGENTA(12801229, "dyeMagenta"),
      ORANGE(15435844, "dyeOrange"),
      WHITE(15790320, "dyeWhite"),
      NONE(0, "");

      private final int color;
      private final String dictName;

      private OCColors(int color, String dictName) {
         this.color = color;
         this.dictName = dictName;
      }

      public int getColor() {
         return this.color;
      }

      public static CompatHandler.OCColors fromInt(int intColor) {
         for (CompatHandler.OCColors iColor : values()) {
            if (intColor == iColor.getColor()) {
               return iColor;
            }
         }

         return NONE;
      }

      public static CompatHandler.OCColors fromDye(ItemStack stack) {
         for (String dict : ItemStackUtil.getOreDictNames(stack)) {
            if (dict.length() > 3 && dict.startsWith("dye")) {
               for (CompatHandler.OCColors color : values()) {
                  if (color.dictName.equals(dict)) {
                     return color;
                  }
               }
            }
         }

         return NONE;
      }
   }

   @InterfaceList({@Interface(
         iface = "li.cil.oc.api.network.SimpleComponent",
         modid = "OpenComputers"
      ), @Interface(
         iface = "li.cil.oc.api.network.SidedComponent",
         modid = "OpenComputers"
      ), @Interface(
         iface = "li.cil.oc.api.network.ManagedPeripheral",
         modid = "OpenComputers"
      )})
   @SkipInjection
   public interface OCComponent extends SimpleComponent, SidedComponent, ManagedPeripheral {
      @Method(
         modid = "OpenComputers"
      )
      default String getComponentName() {
         return "ntm_null";
      }

      @Method(
         modid = "OpenComputers"
      )
      default boolean canConnectNode(ForgeDirection side) {
         return !this.getComponentName().equals("ntm_null");
      }

      @Method(
         modid = "OpenComputers"
      )
      default String[] methods() {
         return new String[0];
      }

      @Method(
         modid = "OpenComputers"
      )
      default Object[] invoke(String method, Context context, Arguments args) throws Exception {
         return null;
      }
   }

   protected static class ReadOnlyFileSystem implements Callable<FileSystem> {
      private final String name;

      ReadOnlyFileSystem(String name) {
         this.name = name;
      }

      @Method(
         modid = "OpenComputers"
      )
      public FileSystem call() throws Exception {
         return li.cil.oc.api.FileSystem.asReadOnly(
            li.cil.oc.api.FileSystem.fromClass(MainRegistry.class, "hbm", "disks/" + CompatHandler.FloppyDisk.sanitizeName(this.name))
         );
      }
   }
}
