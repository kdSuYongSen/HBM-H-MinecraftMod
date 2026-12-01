// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineDriveProcessor.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.hashup.space.inventory.container.ContainerDriveProcessor;
import com.hbm.hashup.space.inventory.gui.GUIMachineDriveProcessor;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMiscItems;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityMachineDriveProcessor extends TileEntityMachineBase implements IGUIProvider, IControlReceiver, IEnergyReceiverMK2 {
   public long power;
   public long maxPower = 2000L;
   public boolean isProcessing;
   public int progress;
   public int maxProgress = 100;
   public String status = "";
   public boolean hasDrive = false;
   private int lastTier;
   AxisAlignedBB bb = null;

   public TileEntityMachineDriveProcessor() {
      super(4);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.power = Library.chargeTEFromItems(this.slots, 3, this.power, this.maxPower);

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
         }

         if (this.power < this.maxPower * 0.75) {
            this.isProcessing = false;
            this.status = EnumChatFormatting.RED + "No power ";
         } else if (this.slots[0] != null && this.slots[0].getItem() == SpaceMiscItems.full_drive) {
            if (this.getProcessingTier() < ItemVOTVdrive.getProcessingTier(this.slots[0], CelestialBody.getBody(this.worldObj))) {
               this.isProcessing = false;
               this.status = EnumChatFormatting.RED + "Low tier ";
            }
         } else {
            this.isProcessing = false;
            this.status = "";
         }

         if (this.lastTier != this.getProcessingTier()) {
            this.status = "";
         }

         if (this.isProcessing) {
            this.power -= 200L;
            this.status = EnumChatFormatting.GREEN + "" + EnumChatFormatting.ITALIC + "Processing  ";
            this.progress++;
            if (this.progress >= this.maxProgress) {
               this.progress = 0;
               this.isProcessing = false;
               ItemVOTVdrive.setProcessed(this.slots[0], true);
               this.status = EnumChatFormatting.GREEN + "Done! ";
            }
         } else {
            this.progress = 0;
         }

         this.lastTier = this.getProcessingTier();
         this.hasDrive = this.slots[0] != null && this.slots[0].getItem() == SpaceMiscItems.full_drive;
         this.networkPackNT(15);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeBoolean(this.isProcessing);
      buf.writeInt(this.progress);
      buf.writeBoolean(this.hasDrive);
      BufferUtil.writeString(buf, this.status);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.isProcessing = buf.readBoolean();
      this.progress = buf.readInt();
      this.hasDrive = buf.readBoolean();
      this.status = BufferUtil.readString(buf);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setBoolean("isProcessing", this.isProcessing);
      nbt.setInteger("progress", this.progress);
      nbt.setString("status", this.status);
      nbt.setInteger("lastTier", this.lastTier);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.isProcessing = nbt.getBoolean("isProcessing");
      this.progress = nbt.getInteger("progress");
      this.status = nbt.getString("status");
      this.lastTier = nbt.getInteger("lastTier");
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   private int getProcessingTier() {
      if (this.slots[2] != null && this.slots[2].getItem() == ModItems.circuit) {
         ItemCircuit.EnumCircuitType num = EnumUtil.grabEnumSafely(ItemCircuit.EnumCircuitType.class, this.slots[2].getItemDamage());
         switch (num) {
            case BASIC: // PROCESST1
               return 1;
            case ADVANCED: // PROCESST2
               return 2;
            case QUANTUM: // PROCESST3
               return 3;
            default:
               return 0;
         }
      } else {
         return 0;
      }
   }

   private void processDrive(boolean process) {
      if (!process) {
         this.isProcessing = false;
      } else if (!(this.power < this.maxPower * 0.75)) {
         if (this.slots[0] != null && this.slots[0].getItem() == SpaceMiscItems.full_drive) {
            if (!ItemVOTVdrive.getProcessed(this.slots[0])) {
               if (this.getProcessingTier() >= ItemVOTVdrive.getProcessingTier(this.slots[0], CelestialBody.getBody(this.worldObj))) {
                  this.isProcessing = true;
               }
            }
         }
      }
   }

   private void cloneDrive() {
      if (!(this.power < this.maxPower * 0.75)) {
         if (this.slots[0] != null && this.slots[0].getItem() == SpaceMiscItems.full_drive) {
            if (this.slots[1] != null && this.slots[1].getItem() == SpaceMiscItems.hard_drive) {
               ItemVOTVdrive.markCopied(this.slots[0]);
               this.slots[1] = this.slots[0].copy();
               this.status = EnumChatFormatting.GREEN + "Drive cloned ";
            } else {
               this.status = EnumChatFormatting.RED + "No target ";
            }
         }
      }
   }

   public void receiveControl(NBTTagCompound data) {
      if (data.hasKey("process")) {
         this.processDrive(data.getBoolean("process"));
      }

      if (data.hasKey("clone")) {
         this.cloneDrive();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerDriveProcessor(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineDriveProcessor(player.inventory, this);
   }

   @Override
   public String getName() {
      return "container.machineDriveProcessor";
   }

   @Override
   public int getInventoryStackLimit() {
      return 1;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.bb;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return this.maxPower;
   }

    @Override
    public void receiveControl(net.minecraft.entity.player.EntityPlayer player, NBTTagCompound data) {
        this.receiveControl(data);
    }

}
