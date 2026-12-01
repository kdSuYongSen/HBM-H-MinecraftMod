// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/items/tool/ItemTransporterLinker.java（1:1，仅重写包名）
package com.hbm.hashup.space.items.tool;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.inventory.gui.GUITransporterLinker;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.hashup.space.packet.TransporterLinkerPacket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.hashup.space.tileentity.machine.TileEntityTransporterBase;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.CompatExternal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

public class ItemTransporterLinker extends Item implements IGUIProvider {
   @SideOnly(Side.CLIENT)
   public static List<ItemTransporterLinker.TransporterInfo> currentTransporters;
   private ItemTransporterLinker.TransporterInfo lastTransporter;

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add("Sneak-click to save transporter");
      list.add("Use on transporter to link to a saved transporter");
   }

   public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float fx, float fy, float fz) {
      TileEntity tile = CompatExternal.getCoreFromPos(world, x, y, z);
      if (!(tile instanceof TileEntityTransporterBase)) {
         return false;
      } else {
         TileEntityTransporterBase transporter = (TileEntityTransporterBase)tile;
         if (player.isSneaking()) {
            if (!world.isRemote) {
               this.addTransporter(stack, world, transporter);
               player.addChatMessage(new ChatComponentText("Added transporter to linker"));
            }
         } else if (world.isRemote) {
            this.lastTransporter = ItemTransporterLinker.TransporterInfo.from(world.provider.dimensionId, transporter);
            player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
         }

         return true;
      }
   }

   public void onUpdate(ItemStack stack, World world, Entity entity, int i, boolean b) {
      if (!world.isRemote && entity instanceof EntityPlayerMP) {
         if (((EntityPlayerMP)entity).getHeldItem() == stack) {
            List<ItemTransporterLinker.TransporterInfo> transporters = this.getTransporters(stack);
            if (entity.ticksExisted % 2 == 0) {
               com.hbm.hashup.space.net.SpaceNetwork.CHANNEL.sendTo(new TransporterLinkerPacket(transporters), (EntityPlayerMP)entity);
            }
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      return stack;
   }

   @Override
   public Container provideContainer(int i, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int i, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITransporterLinker(player, currentTransporters, this.lastTransporter);
   }

   private void addTransporter(ItemStack stack, World world, TileEntityTransporterBase transporter) {
      int dimensionId = world.provider.dimensionId;
      Set<ItemTransporterLinker.TransporterInfo> transporters = loadTransporters(stack);
      transporters.add(ItemTransporterLinker.TransporterInfo.from(dimensionId, transporter));
      saveTransporters(stack, transporters);
   }

   private List<ItemTransporterLinker.TransporterInfo> getTransporters(ItemStack stack) {
      List<ItemTransporterLinker.TransporterInfo> transporters = new ArrayList<>();
      Set<ItemTransporterLinker.TransporterInfo> transporterData = loadTransporters(stack);
      transporters.addAll(transporterData);
      return transporters;
   }

   private static Set<ItemTransporterLinker.TransporterInfo> loadTransporters(ItemStack stack) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      Set<ItemTransporterLinker.TransporterInfo> transporterCoordinates = new HashSet<>();
      int[] dimensionsToLoad = stack.stackTagCompound.getIntArray("dimensions");

      for (int dimensionId : dimensionsToLoad) {
         NBTTagCompound dimensionTag = stack.stackTagCompound.getCompoundTag("d" + dimensionId);
         int[] coordinateList = dimensionTag.getIntArray("coords");
         World world = DimensionManager.getWorld(dimensionId);
         if (world != null) {
            for (int i = 0; i < coordinateList.length; i += 3) {
               TileEntity te = world.getTileEntity(coordinateList[i], coordinateList[i + 1], coordinateList[i + 2]);
               if (te instanceof TileEntityTransporterBase) {
                  transporterCoordinates.add(ItemTransporterLinker.TransporterInfo.from(dimensionId, (TileEntityTransporterBase)te));
               }
            }
         }
      }

      return transporterCoordinates;
   }

   private static void saveTransporters(ItemStack stack, Set<ItemTransporterLinker.TransporterInfo> transporters) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      Map<Integer, List<Integer>> data = new HashMap<>();

      for (ItemTransporterLinker.TransporterInfo info : transporters) {
         if (!data.containsKey(info.dimensionId)) {
            data.put(info.dimensionId, new ArrayList<>());
         }

         data.get(info.dimensionId).addAll(Arrays.asList(info.x, info.y, info.z));
      }

      stack.stackTagCompound.setIntArray("dimensions", SpaceMath.intCollectionToArray(data.keySet()));

      for (Entry<Integer, List<Integer>> entry : data.entrySet()) {
         NBTTagCompound dimensionTag = new NBTTagCompound();
         dimensionTag.setIntArray("coords", SpaceMath.intCollectionToArray(entry.getValue()));
         stack.stackTagCompound.setTag("d" + entry.getKey(), dimensionTag);
      }
   }

   public static class TransporterInfo {
      public String name;
      public ResourceLocation planet;
      public ItemTransporterLinker.TransporterInfo linkedTo;
      public int dimensionId;
      public int x;
      public int y;
      public int z;

      public TransporterInfo(String name, int dimensionId, int x, int y, int z) {
         this.name = name;
         this.dimensionId = dimensionId;
         this.x = x;
         this.y = y;
         this.z = z;
         this.planet = CelestialBody.getBody(dimensionId).texture;
      }

      public static ItemTransporterLinker.TransporterInfo from(int dimensionId, TileEntityTransporterBase transporter) {
         ItemTransporterLinker.TransporterInfo info = new ItemTransporterLinker.TransporterInfo(
            transporter.getTransporterName(), dimensionId, transporter.xCoord, transporter.yCoord, transporter.zCoord
         );
         info.linkedTo = transporter.getLinkedTransporter();
         return info;
      }

      public void writeToNBT(NBTTagCompound nbt) {
         this.writeToNBT(nbt, true);
      }

      private void writeToNBT(NBTTagCompound nbt, boolean recurse) {
         nbt.setString("name", this.name);
         nbt.setInteger("dimensionId", this.dimensionId);
         nbt.setInteger("x", this.x);
         nbt.setInteger("y", this.y);
         nbt.setInteger("z", this.z);
         if (recurse && this.linkedTo != null) {
            NBTTagCompound linked = new NBTTagCompound();
            this.linkedTo.writeToNBT(linked, false);
            nbt.setTag("linked", linked);
         }
      }

      public static ItemTransporterLinker.TransporterInfo readFromNBT(NBTTagCompound nbt) {
         ItemTransporterLinker.TransporterInfo info = new ItemTransporterLinker.TransporterInfo(
            nbt.getString("name"), nbt.getInteger("dimensionId"), nbt.getInteger("x"), nbt.getInteger("y"), nbt.getInteger("z")
         );
         if (nbt.hasKey("linked")) {
            info.linkedTo = readFromNBT(nbt.getCompoundTag("linked"));
         }

         return info;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.dimensionId, this.x, this.y, this.z);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (other == null) {
            return false;
         } else if (this.getClass() != other.getClass()) {
            return false;
         } else {
            ItemTransporterLinker.TransporterInfo info = (ItemTransporterLinker.TransporterInfo)other;
            return this.dimensionId == info.dimensionId && this.x == info.x && this.y == info.y && this.z == info.z;
         }
      }
   }
}
