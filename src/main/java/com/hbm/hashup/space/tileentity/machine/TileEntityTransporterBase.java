// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityTransporterBase.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.items.tool.ItemTransporterLinker;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.InventoryUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.stream.IntStream;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public abstract class TileEntityTransporterBase extends TileEntityMachineBase implements IGUIProvider, IControlReceiver, IFluidStandardTransceiver {
   private String name = "Transporter";
   public FluidTank[] tanks;
   protected TileEntityTransporterBase linkedTransporter;
   private ItemTransporterLinker.TransporterInfo linkedTransporterInfo;
   private int inputSlotMax;
   private int outputSlotMax;
   private int inputTankMax;
   private int outputTankMax;
   TileEntityTransporterBase.FuelReceiver fuelReceiver = new TileEntityTransporterBase.FuelReceiver();

   public TileEntityTransporterBase(int slotCount, int tankCount, int tankSize) {
      this(slotCount, tankCount, tankSize, 0, 0, 0);
   }

   public TileEntityTransporterBase(int slotCount, int tankCount, int tankSize, int extraSlots, int extraTanks, int extraTankSize) {
      super(slotCount + tankCount / 2 + extraSlots + extraTanks);
      this.tanks = new FluidTank[tankCount + extraTanks];

      for (int i = 0; i < tankCount; i++) {
         this.tanks[i] = new FluidTank(Fluids.NONE, tankSize);
      }

      for (int i = tankCount; i < tankCount + extraTanks; i++) {
         this.tanks[i] = new FluidTank(Fluids.NONE, extraTankSize);
      }

      this.inputSlotMax = slotCount / 2;
      this.outputSlotMax = slotCount;
      this.inputTankMax = tankCount / 2;
      this.outputTankMax = tankCount;
   }

   @Override
   public String getName() {
      return "container.transporter";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < this.inputTankMax; i++) {
            this.tanks[i].setType(this.outputSlotMax + i, this.slots);

            for (int o = i + 1; o < this.inputTankMax; o++) {
               this.splitFill(this.tanks[i], this.tanks[o]);
            }
         }

         for (int i = this.inputTankMax; i < this.outputTankMax; i++) {
            for (int o = i + 1; o < this.outputTankMax; o++) {
               this.splitFill(this.tanks[i], this.tanks[o]);
            }
         }

         for (int i = this.outputTankMax; i < this.tanks.length; i++) {
            this.tanks[i].setType(this.outputSlotMax + this.inputTankMax + i - this.outputTankMax, this.slots);
         }

         this.updateConnections();
         this.fetchLinkedTransporter();
         if (this.linkedTransporter != null && this.canSend(this.linkedTransporter)) {
            boolean isDirty = false;
            int sentItems = 0;
            int sentFluid = 0;

            for (int i = 0; i < this.inputSlotMax; i++) {
               if (this.slots[i] != null) {
                  int beforeSize = this.slots[i].stackSize;
                  this.slots[i] = InventoryUtil.tryAddItemToInventory(
                     this.linkedTransporter.slots, this.linkedTransporter.inputSlotMax, this.linkedTransporter.outputSlotMax - 1, this.slots[i]
                  );
                  int afterSize = this.slots[i] != null ? this.slots[i].stackSize : 0;
                  sentItems += beforeSize - afterSize;
                  isDirty = true;
               }
            }

            for (int ix = 0; ix < this.inputTankMax; ix++) {
               int o = ix + this.inputTankMax;
               this.linkedTransporter.tanks[o].setTankType(this.tanks[ix].getTankType());
               int sourceFillLevel = this.tanks[ix].getFill();
               int targetFillLevel = this.linkedTransporter.tanks[o].getFill();
               int spaceAvailable = this.linkedTransporter.tanks[o].getMaxFill() - targetFillLevel;
               int amountToSend = Math.min(sourceFillLevel, spaceAvailable);
               if (amountToSend > 0) {
                  this.linkedTransporter.tanks[o].setFill(targetFillLevel + amountToSend);
                  this.tanks[ix].setFill(sourceFillLevel - amountToSend);
                  sentFluid += amountToSend;
                  isDirty = true;
               }
            }

            this.hasSent(this.linkedTransporter, sentItems + sentFluid / 1000);
            if (isDirty) {
               this.markChanged();
               this.linkedTransporter.markChanged();
            }
         }

         this.networkPackNT(250);
      }
   }

   private void updateConnections() {
      for (DirPos pos : this.getConPos()) {
         for (int i = 0; i < this.outputTankMax; i++) {
            if (this.tanks[i].getTankType() != Fluids.NONE) {
               com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[i].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
               com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[i], this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
            }
         }
      }

      for (DirPos pos : this.getTankPos()) {
         for (int ix = this.outputTankMax; ix < this.tanks.length; ix++) {
            if (this.tanks[ix].getTankType() != Fluids.NONE) {
               this.trySubscribeFuel(this.tanks[ix].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
            }
         }
      }

      for (DirPos pos : this.getInsertPos()) {
         this.tryLoad(pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
      }

      for (DirPos pos : this.getExtractPos()) {
         this.tryUnload(pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
      }
   }

   private void tryLoad(int x, int y, int z, ForgeDirection dir) {
      TileEntity te = this.worldObj.getTileEntity(x, y, z);
      if (te instanceof IInventory) {
         IInventory inv = (IInventory)te;
         ISidedInventory sided = inv instanceof ISidedInventory ? (ISidedInventory)inv : null;
         int[] access = sided != null ? sided.getAccessibleSlotsFromSide(dir.ordinal()) : null;

         for (int i = 0; i < (access != null ? access.length : inv.getSizeInventory()); i++) {
            int slot = access != null ? access[i] : i;
            ItemStack stack = inv.getStackInSlot(slot);
            if (stack != null && (sided == null || sided.canExtractItem(slot, stack, dir.ordinal()))) {
               for (int j = 0; j < this.inputSlotMax; j++) {
                  if (this.slots[j] != null
                     && this.slots[j].stackSize < this.slots[j].getMaxStackSize() & InventoryUtil.doesStackDataMatch(this.slots[j], stack)) {
                     inv.decrStackSize(slot, 1);
                     this.slots[j].stackSize++;
                     return;
                  }
               }

               for (int jx = 0; jx < this.inputSlotMax; jx++) {
                  if (this.slots[jx] == null) {
                     this.slots[jx] = stack.copy();
                     this.slots[jx].stackSize = 1;
                     inv.decrStackSize(slot, 1);
                     return;
                  }
               }
            }
         }
      }
   }

   private void tryUnload(int x, int y, int z, ForgeDirection dir) {
      TileEntity te = this.worldObj.getTileEntity(x, y, z);
      if (te instanceof IInventory) {
         IInventory inv = (IInventory)te;
         ISidedInventory sided = inv instanceof ISidedInventory ? (ISidedInventory)inv : null;
         int[] access = sided != null ? sided.getAccessibleSlotsFromSide(dir.ordinal()) : null;

         for (int i = this.inputSlotMax; i < this.outputSlotMax; i++) {
            ItemStack out = this.slots[i];
            if (out != null) {
               for (int j = 0; j < (access != null ? access.length : inv.getSizeInventory()); j++) {
                  int slot = access != null ? access[j] : j;
                  if (inv.isItemValidForSlot(slot, out)) {
                     ItemStack target = inv.getStackInSlot(slot);
                     if (InventoryUtil.doesStackDataMatch(out, target) && target.stackSize < Math.min(target.getMaxStackSize(), inv.getInventoryStackLimit())) {
                        this.decrStackSize(i, 1);
                        target.stackSize++;
                        return;
                     }
                  }
               }

               for (int jx = 0; jx < (access != null ? access.length : inv.getSizeInventory()); jx++) {
                  int slot = access != null ? access[jx] : jx;
                  if (inv.isItemValidForSlot(slot, out)
                     && inv.getStackInSlot(slot) == null
                     && (sided != null ? sided.canInsertItem(slot, out, dir.ordinal()) : inv.isItemValidForSlot(slot, out))) {
                     ItemStack copy = out.copy();
                     copy.stackSize = 1;
                     inv.setInventorySlotContents(slot, copy);
                     this.decrStackSize(i, 1);
                     return;
                  }
               }
            }
         }
      }
   }

   public void trySubscribeFuel(FluidType type, World world, int x, int y, int z, ForgeDirection dir) {
      this.fuelReceiver.trySubscribe(type, world, x, y, z, dir);
   }

   public void invalidate() {
      super.invalidate();
      this.fuelReceiver.valid = false;
   }

   private void splitFill(FluidTank in, FluidTank out) {
      if (in.getTankType() == out.getTankType()) {
         int fill = in.getFill() + out.getFill();
         float iFill = in.getMaxFill();
         float oFill = out.getMaxFill();
         float total = iFill + oFill;
         float iFrac = iFill / total;
         float oFrac = oFill / total;
         in.setFill(MathHelper.ceiling_float_int(iFrac * fill));
         out.setFill(MathHelper.floor_double(oFrac * fill));
         if (out.getFill() == out.getMaxFill() - 1) {
            out.setFill(out.getMaxFill());
         }
      }
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return Arrays.copyOfRange(this.tanks, this.inputTankMax, this.outputTankMax);
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return Arrays.copyOfRange(this.tanks, 0, this.inputTankMax);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      if (this.linkedTransporterInfo != null) {
         buf.writeBoolean(true);
         buf.writeInt(this.linkedTransporterInfo.dimensionId);
         buf.writeInt(this.linkedTransporterInfo.x);
         buf.writeInt(this.linkedTransporterInfo.y);
         buf.writeInt(this.linkedTransporterInfo.z);
      } else {
         buf.writeBoolean(false);
      }

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }

      BufferUtil.writeString(buf, this.name);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.linkedTransporter = null;
      if (buf.readBoolean()) {
         int id = buf.readInt();
         int x = buf.readInt();
         int y = buf.readInt();
         int z = buf.readInt();
         this.linkedTransporterInfo = new ItemTransporterLinker.TransporterInfo("Linked Transporter", id, x, y, z);
      } else {
         this.linkedTransporterInfo = null;
      }

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }

      this.name = BufferUtil.readString(buf);
   }

   protected abstract DirPos[] getConPos();

   protected abstract DirPos[] getTankPos();

   protected abstract DirPos[] getInsertPos();

   protected abstract DirPos[] getExtractPos();

   protected abstract boolean canSend(TileEntityTransporterBase var1);

   protected abstract void hasSent(TileEntityTransporterBase var1, int var2);

   protected abstract void hasConnected(TileEntityTransporterBase var1);

   protected int itemCount() {
      int count = 0;

      for (int i = 0; i < this.inputSlotMax; i++) {
         if (this.slots[i] != null) {
            count += this.slots[i].stackSize;
         }
      }

      for (int ix = 0; ix < this.inputTankMax; ix++) {
         count += this.tanks[ix].getFill() / 1000;
      }

      return count;
   }

   public String getTransporterName() {
      return this.name;
   }

   public void setTransporterName(String name) {
      this.name = name;
      NBTTagCompound data = new NBTTagCompound();
      data.setString("name", name);
      PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.xCoord, this.yCoord, this.zCoord));
   }

   private void fetchLinkedTransporter() {
      if (this.linkedTransporter == null && this.linkedTransporterInfo != null) {
         World transporterWorld = DimensionManager.getWorld(this.linkedTransporterInfo.dimensionId);
         TileEntity te = transporterWorld.getTileEntity(this.linkedTransporterInfo.x, this.linkedTransporterInfo.y, this.linkedTransporterInfo.z);
         if (te != null && te instanceof TileEntityTransporterBase) {
            this.linkedTransporter = (TileEntityTransporterBase)te;
         }
      }
   }

   public ItemTransporterLinker.TransporterInfo getLinkedTransporter() {
      return this.linkedTransporterInfo;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return IntStream.range(0, this.outputSlotMax).toArray();
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i < this.inputSlotMax;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int side) {
      return i >= this.inputSlotMax && i < this.outputSlotMax;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.name = nbt.getString("name");
      this.linkedTransporter = null;
      int dimensionId = nbt.getInteger("dimensionId");
      int[] coords = nbt.getIntArray("linkedTo");
      if (coords.length > 0) {
         this.linkedTransporterInfo = new ItemTransporterLinker.TransporterInfo("Linked Transporter", dimensionId, coords[0], coords[1], coords[2]);
      } else {
         this.linkedTransporterInfo = null;
      }

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setString("name", this.name);
      if (this.linkedTransporterInfo != null) {
         nbt.setInteger("dimensionId", this.linkedTransporterInfo.dimensionId);
         nbt.setIntArray("linkedTo", new int[]{this.linkedTransporterInfo.x, this.linkedTransporterInfo.y, this.linkedTransporterInfo.z});
      }

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   public void unlinkTransporter() {
      if (this.linkedTransporter != null) {
         this.linkedTransporter.linkedTransporter = null;
         this.linkedTransporter.linkedTransporterInfo = null;
      }

      this.linkedTransporter = null;
      this.linkedTransporterInfo = null;
   }

   public void receiveControl(NBTTagCompound nbt) {
      if (nbt.hasKey("name")) {
         this.name = nbt.getString("name");
      }

      if (nbt.hasKey("unlink")) {
         this.unlinkTransporter();
      }

      if (nbt.hasKey("linkedTo")) {
         if (this.linkedTransporter != null) {
            this.linkedTransporter.linkedTransporter = null;
            this.linkedTransporter.linkedTransporterInfo = null;
         }

         this.linkedTransporter = null;
         int[] coords = nbt.getIntArray("linkedTo");
         int dimensionId = nbt.getInteger("dimensionId");
         this.linkedTransporterInfo = new ItemTransporterLinker.TransporterInfo("Linked Transporter", dimensionId, coords[0], coords[1], coords[2]);
         this.fetchLinkedTransporter();
         if (this.linkedTransporter != null) {
            this.linkedTransporter.linkedTransporterInfo = ItemTransporterLinker.TransporterInfo.from(this.worldObj.provider.dimensionId, this);
            this.linkedTransporter.fetchLinkedTransporter();
            this.hasConnected(this.linkedTransporter);
         }
      }

      this.markDirty();
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   private class FuelReceiver implements IFluidStandardReceiver {
      boolean valid = true;

      private FuelReceiver() {
      }

      @Override
      public boolean isLoaded() {
         return this.valid && TileEntityTransporterBase.this.isLoaded();
      }

      @Override
      public FluidTank[] getAllTanks() {
         return TileEntityTransporterBase.this.getAllTanks();
      }

      @Override
      public FluidTank[] getReceivingTanks() {
         return Arrays.copyOfRange(
            TileEntityTransporterBase.this.tanks, TileEntityTransporterBase.this.outputTankMax, TileEntityTransporterBase.this.tanks.length
         );
      }

      @Override
      public IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
         return IEnergyReceiverMK2.ConnectionPriority.HIGH;
      }
   }

    @Override
    public void receiveControl(net.minecraft.entity.player.EntityPlayer player, NBTTagCompound data) {
        this.receiveControl(data);
    }

}
