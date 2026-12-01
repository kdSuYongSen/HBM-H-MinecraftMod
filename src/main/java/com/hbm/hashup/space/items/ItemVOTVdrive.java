// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/items/ItemVOTVdrive.java（1:1，仅重写包名）
package com.hbm.hashup.space.items;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import com.hbm.items.ItemEnumMulti;

public class ItemVOTVdrive extends ItemEnumMulti {
   private IIcon[] overlays;

   public ItemVOTVdrive() {
      super(SolarSystem.Body.class, false, false);
      this.setMaxStackSize(1);
      this.canRepair = false;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      super.addInformation(stack, player, list, bool);
      ItemVOTVdrive.Destination destination = getDestination(stack);
      if (destination.body == SolarSystem.Body.ORBIT) {
         String identifier = stack.stackTagCompound.getString("stationName");
         if (identifier.equals("")) {
            identifier = "0x" + Integer.toHexString(new ChunkCoordIntPair(destination.x, destination.z).hashCode()).toUpperCase();
         }

         list.add("Destination: ORBITAL STATION");
         list.add("Station: " + identifier);
         if (player.worldObj.provider.dimensionId != destination.body.getDimensionId()) {
            for (String s : I18nUtil.resolveKey("item.hard_drive_full.orbit.desc").split("\\$")) {
               list.add(EnumChatFormatting.GOLD + s);
            }
         }
      } else {
         int processingLevel = destination.body.getProcessingLevel(CelestialBody.getBody(player.worldObj));
         list.add("Destination: " + EnumChatFormatting.AQUA + I18nUtil.resolveKey("body." + destination.body.name));
         if (destination.x == 0 && destination.z == 0) {
            list.add(EnumChatFormatting.GOLD + "Needs destination coordinates!");
         } else if (!getProcessed(stack)) {
            list.add("Process requirement: Level " + processingLevel);
            list.add(EnumChatFormatting.GOLD + "Needs processing!");
            list.add("Target coordinates: " + destination.x + ", " + destination.z);
         } else {
            list.add(EnumChatFormatting.GREEN + "Processed!");
            list.add("Target coordinates: " + destination.x + ", " + destination.z);
         }

         if (player.worldObj.provider.dimensionId == destination.body.getDimensionId()) {
            for (String s : I18nUtil.resolveKey("item.hard_drive_full.surface.desc").split("\\$")) {
               list.add(EnumChatFormatting.GOLD + s);
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister iconRegister) {
      this.overlays = new IIcon[SolarSystem.Body.values().length];

      for (int i = 0; i < this.overlays.length; i++) {
         SolarSystem.Body body = SolarSystem.Body.values()[i];
         String name = body != SolarSystem.Body.ORBIT ? body.name : "orbit";
         this.overlays[i] = iconRegister.registerIcon("hbmhashup:votv." + name);
      }

      this.itemIcon = iconRegister.registerIcon("hbmhashup:votv_f");
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   public int getRenderPasses(int metadata) {
      return 2;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
      return pass == 0 ? this.getIconFromDamage(meta) : this.overlays[meta];
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      NBTTagCompound stackTag = new NBTTagCompound();
      stackTag.setInteger("x", 1);
      stackTag.setInteger("ax", 1);
      stackTag.setBoolean("Processed", true);

      for (int i = 0; i < ((Enum[])this.theEnum.getEnumConstants()).length; i++) {
         ItemStack stack = new ItemStack(item, 1, i);
         stack.stackTagCompound = stackTag;
         list.add(stack);
      }
   }

   public static SolarSystem.Body getBody(ItemStack stack) {
      return SolarSystem.Body.values()[stack.getItemDamage() % SolarSystem.Body.values().length];
   }

   public static ItemVOTVdrive.Destination getDestination(ItemStack stack) {
      if (stack == null) {
         return null;
      } else {
         if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
         }

         SolarSystem.Body body = getBody(stack);
         int x = stack.stackTagCompound.getInteger("x");
         int z = stack.stackTagCompound.getInteger("z");
         return new ItemVOTVdrive.Destination(body, x, z);
      }
   }

   public static ItemVOTVdrive.Target getTarget(ItemStack stack, World world) {
      if (stack == null) {
         return new ItemVOTVdrive.Target(null, false, false);
      } else {
         if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
         }

         ItemVOTVdrive.Destination destination = getDestination(stack);
         if (destination.body == SolarSystem.Body.ORBIT) {
            if (world.isRemote) {
               CelestialBody body = CelestialBody.getBody(stack.stackTagCompound.getInteger("sDim"));
               boolean hasStation = stack.stackTagCompound.getBoolean("sHas");
               return new ItemVOTVdrive.Target(body, true, hasStation);
            } else {
               OrbitalStation station = OrbitalStation.getStation(destination.x, destination.z);
               if (!station.hasStation) {
                  station.orbiting = CelestialBody.getBody(world);
               }

               stack.stackTagCompound.setString("stationName", station.name);
               stack.stackTagCompound.setInteger("sDim", station.orbiting.dimensionId);
               stack.stackTagCompound.setBoolean("sHas", station.hasStation);
               return new ItemVOTVdrive.Target(station.orbiting, true, station.hasStation);
            }
         } else {
            return new ItemVOTVdrive.Target(destination.body.getBody(), false, true);
         }
      }
   }

   public static void setCoordinates(ItemStack stack, int x, int z) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setInteger("x", x);
      stack.stackTagCompound.setInteger("z", z);
   }

   public static int getProcessingTier(ItemStack stack, CelestialBody from) {
      SolarSystem.Body body = getBody(stack);
      return body.getProcessingLevel(from);
   }

   public static boolean getProcessed(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      return stack.stackTagCompound.getBoolean("Processed");
   }

   public static void setProcessed(ItemStack stack, boolean processed) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setBoolean("Processed", processed);
   }

   public static ItemVOTVdrive.Destination getApproximateDestination(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      SolarSystem.Body body = getBody(stack);
      if (!stack.stackTagCompound.hasKey("ax") || !stack.stackTagCompound.hasKey("az")) {
         stack.stackTagCompound.setInteger("ax", itemRand.nextInt(SpaceConfig.maxProbeDistance * 2) - SpaceConfig.maxProbeDistance);
         stack.stackTagCompound.setInteger("az", itemRand.nextInt(SpaceConfig.maxProbeDistance * 2) - SpaceConfig.maxProbeDistance);
      }

      int ax = stack.stackTagCompound.getInteger("ax");
      int az = stack.stackTagCompound.getInteger("az");
      return new ItemVOTVdrive.Destination(body, ax, az);
   }

   public static void markCopied(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setBoolean("copied", true);
   }

   public static boolean wasCopied(ItemStack stack) {
      return !stack.hasTagCompound() ? false : stack.stackTagCompound.getBoolean("copied");
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      boolean isProcessed = getProcessed(stack);
      boolean onDestination = world.provider.dimensionId == getDestination(stack).body.getDimensionId();
      if (!isProcessed && (player.capabilities.isCreativeMode || onDestination)) {
         isProcessed = true;
         setProcessed(stack, true);
      }

      ItemStack newStack = stack;
      if (isProcessed && player.ridingEntity != null && player.ridingEntity instanceof EntityRideableRocket) {
         EntityRideableRocket rocket = (EntityRideableRocket)player.ridingEntity;
         if ((rocket.getRocket().stages.size() > 0 || world.provider.dimensionId == SpaceConfig.orbitDimension || rocket.isReusable())
            && (rocket.getState() == EntityRideableRocket.RocketState.LANDED || rocket.getState() == EntityRideableRocket.RocketState.AWAITING)) {
            if (rocket.navDrive != null) {
               newStack = rocket.navDrive;
            } else {
               stack.stackSize = 0;
            }

            rocket.navDrive = stack.copy();
            rocket.navDrive.stackSize = 1;
            if (!world.isRemote) {
               rocket.setState(EntityRideableRocket.RocketState.AWAITING);
            }

            world.playSoundEffect(player.posX, player.posY, player.posZ, "hbm:item.upgradePlug", 1.0F, 1.0F);
         }
      }

      return newStack;
   }

   public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float fx, float fy, float fz) {
      ItemVOTVdrive.Destination destination = getDestination(stack);
      if (destination.body == SolarSystem.Body.ORBIT) {
         if (world.provider.dimensionId == SpaceConfig.orbitDimension) {
            return false;
         } else {
            if (!world.isRemote) {
               OrbitalStation station = OrbitalStation.getStation(destination.x, destination.z);
               ItemVOTVdrive.Destination target = new ItemVOTVdrive.Destination(CelestialBody.getEnum(world), x, z);
               if (station.recallPod(target)) {
                  player.addChatMessage(
                     new ChatComponentText(EnumChatFormatting.YELLOW + "" + EnumChatFormatting.ITALIC + "Recalling drop pod to coordinates: " + x + ", " + z)
                  );
               } else {
                  player.addChatMessage(
                     new ChatComponentText(EnumChatFormatting.YELLOW + "" + EnumChatFormatting.ITALIC + "Could not recall drop pod from station!")
                  );
               }
            }

            return true;
         }
      } else {
         boolean onDestination = world.provider.dimensionId == destination.body.getDimensionId();
         if (!onDestination) {
            return false;
         } else {
            setCoordinates(stack, x, z);
            setProcessed(stack, true);
            if (!world.isRemote) {
               player.addChatMessage(
                  new ChatComponentText(EnumChatFormatting.YELLOW + "" + EnumChatFormatting.ITALIC + "Set landing coordinates to: " + x + ", " + z)
               );
            }

            return true;
         }
      }
   }

   public static class Destination {
      public int x;
      public int z;
      public SolarSystem.Body body;

      public Destination(SolarSystem.Body body, int x, int z) {
         this.body = body;
         this.x = x;
         this.z = z;
      }

      public ChunkCoordIntPair getChunk() {
         return new ChunkCoordIntPair(this.x >> 4, this.z >> 4);
      }
   }

   public static class Target {
      public CelestialBody body;
      public boolean inOrbit;
      public boolean isValid;

      public Target(CelestialBody body, boolean inOrbit, boolean isValid) {
         this.body = body;
         this.inOrbit = inOrbit;
         this.isValid = isValid;
      }
   }
}
