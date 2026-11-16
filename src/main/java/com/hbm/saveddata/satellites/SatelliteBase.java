package com.hbm.saveddata.satellites;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.entity.missile.EntitySatellitePod;
import com.hbm.items.machine.ItemDrive;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.EnumUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public abstract class SatelliteBase {
   public static final String CHAN_SATLINK = "SAT_LINK";
   public static final String CMD_SETTARGET = "settarget";
   public static final String CMD_GETTARGET = "gettarget";
   public static final String CMD_GETTARGETX = "gettargetx";
   public static final String CMD_GETTARGETZ = "gettargetz";
   public int targetX;
   public int targetZ;
   public boolean isDirty = false;
   public String tx = "";
   public ItemDrive.EnumDriveType driveInput = null;
   public ItemDrive.EnumDriveType driveOutput = null;
   public ItemStack[] requestableSlots = new ItemStack[0];

   public int getID() {
      return (Integer)XSatelliteRegistry.idToClass.inverse().get(this.getClass());
   }

   public abstract String getType();

   public abstract IChatComponent[] getInfo(World var1);

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setInteger("targetX", this.targetX);
      nbt.setInteger("targetZ", this.targetZ);
      nbt.setString("tx", this.tx);
      if (this.driveInput != null) {
         nbt.setInteger("driveInput", this.driveInput.ordinal());
      }

      if (this.driveOutput != null) {
         nbt.setInteger("driveOutput", this.driveOutput.ordinal());
      }

      nbt.setInteger("itemCount", this.requestableSlots.length);
      NBTTagList items = new NBTTagList();

      for (int i = 0; i < this.requestableSlots.length; i++) {
         if (this.requestableSlots[i] != null) {
            NBTTagCompound itemTag = new NBTTagCompound();
            itemTag.setByte("slot", (byte)i);
            this.requestableSlots[i].writeToNBT(itemTag);
            items.appendTag(itemTag);
         }
      }

      nbt.setTag("requestableSlots", items);
   }

   public void readFromNBT(NBTTagCompound nbt) {
      this.targetX = nbt.getInteger("targetX");
      this.targetZ = nbt.getInteger("targetZ");
      this.tx = nbt.getString("tx");
      if (nbt.hasKey("driveInput")) {
         this.driveInput = EnumUtil.grabEnumSafely(ItemDrive.EnumDriveType.class, nbt.getInteger("driveInput"));
      } else {
         this.driveInput = null;
      }

      if (nbt.hasKey("driveOutput")) {
         this.driveOutput = EnumUtil.grabEnumSafely(ItemDrive.EnumDriveType.class, nbt.getInteger("driveOutput"));
      } else {
         this.driveOutput = null;
      }

      int itemCount = nbt.getInteger("itemCount");
      NBTTagList items = nbt.getTagList("requestableSlots", 10);
      this.requestableSlots = new ItemStack[itemCount];

      for (int i = 0; i < items.tagCount(); i++) {
         NBTTagCompound itemTag = items.getCompoundTagAt(i);
         int j = itemTag.getByte("slot") & 255;
         if (j >= 0 && j < this.requestableSlots.length) {
            this.requestableSlots[j] = ItemStack.loadItemStackFromNBT(itemTag);
         }
      }
   }

   public boolean hasData(World world) {
      return this.driveInput != null && this.driveOutput != null;
   }

   public ItemDrive.EnumDriveType getOutputData(ItemDrive.EnumDriveType input) {
      return input == this.driveInput ? this.driveOutput : null;
   }

   public void produceData(ItemDrive.EnumDriveType input, ItemDrive.EnumDriveType output) {
      this.driveInput = input;
      this.driveOutput = output;
   }

   public void consumeData() {
      this.driveInput = null;
      this.driveOutput = null;
   }

   public void onOrbit(World world, double x, double y, double z) {
      this.setTarget((int)Math.floor(x), (int)Math.floor(z));
      RTTYSystem.broadcast(world, "SAT_LINK", "Established connection to " + this.getType() + " at " + this.targetX + " / " + this.targetZ);
   }

   public void onPartDelivered(World world, ItemStack part) {
   }

   public void onUpdateTick(World world) {
   }

   public boolean tryRequestItems(World world, int x, int y, int z) {
      if (this.requestableSlots != null && this.requestableSlots.length > 0) {
         EntitySatellitePod pod = new EntitySatellitePod(world).setup(y, this.requestableSlots);
         pod.setPosition(x + 0.5, 300.0, z + 0.5);
         if (!world.spawnEntityInWorld(pod)) {
            return false;
         } else {
            this.requestableSlots = new ItemStack[0];
            this.markDirty();
            return true;
         }
      } else {
         return false;
      }
   }

   public void onCommand(World world, String... cmd) {
      this.onCommandTarget(world, cmd);
      this.onCommandImpl(world, cmd);
   }

   public void onCommandTarget(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("settarget")) {
            if (cmd.length == 3) {
               this.targetX = IRORInteractive.parseInt(cmd[1]);
               this.targetZ = IRORInteractive.parseInt(cmd[2]);
            }

            if (cmd.length == 4) {
               this.targetX = IRORInteractive.parseInt(cmd[1]);
               this.targetZ = IRORInteractive.parseInt(cmd[3]);
            }
         } else if (cmd[0].equals("gettarget")) {
            this.tx = this.targetX + ";" + this.targetZ;
         } else if (cmd[0].equals("gettargetx")) {
            this.tx = "" + this.targetX;
         } else if (cmd[0].equals("gettargetz")) {
            this.tx = "" + this.targetZ;
         }
      }
   }

   public void setTarget(int x, int z) {
      this.targetX = x;
      this.targetZ = z;
   }

   public void onCommandImpl(World world, String... cmd) {
   }

   public void onCoordAction(World world, EntityPlayer player, int x, int y, int z) {
   }

   public void markDirty() {
      this.isDirty = true;
   }
}
