package com.hbm.tileentity.machine;

import api.hbm.block.ICrucibleAcceptor;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.container.ContainerMachineStrandCaster;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineStrandCaster;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMold;
import com.hbm.items.machine.ItemScraps;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineStrandCaster
   extends TileEntityFoundryCastingBase
   implements IGUIProvider,
   ICrucibleAcceptor,
   ISidedInventory,
   IFluidStandardTransceiverMK2,
   IInventory {
   public FluidTank water;
   public FluidTank steam;
   private long lastProgressTick = 0L;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;
   public boolean isLoaded = true;

   public String getName() {
      return "container.machineStrandCaster";
   }

   @Override
   public String getInventoryName() {
      return this.getName();
   }

   public TileEntityMachineStrandCaster() {
      super(7);
      this.water = new FluidTank(Fluids.WATER, 64000);
      this.steam = new FluidTank(Fluids.SPENTSTEAM, 64000);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortFIFO();
         if (this.lastType != this.type || this.lastAmount != this.amount) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.lastType = this.type;
            this.lastAmount = this.amount;
         }

         if (this.amount > this.getCapacity()) {
            ItemStack scrap = ItemScraps.create(new Mats.MaterialStack(this.type, Math.max(this.amount - this.getCapacity(), 0)));
            EntityItem item = new EntityItem(this.worldObj, this.xCoord + 0.5, this.yCoord + 2, this.zCoord + 0.5, scrap);
            this.worldObj.spawnEntityInWorld(item);
            this.amount = this.getCapacity();
         }

         if (this.amount == 0) {
            this.type = null;
         }

         int moldsToCast = this.maxProcessable();
         if (moldsToCast > 0 && (moldsToCast >= 9 || this.worldObj.getWorldTime() >= this.lastProgressTick + 200L)) {
            ItemMold.Mold mold = this.getInstalledMold();
            this.amount = this.amount - moldsToCast * mold.getCost();
            ItemStack out = mold.getOutput(this.type);
            int remaining = out.stackSize * moldsToCast;
            int maxStackSize = out.getMaxStackSize();

            for (int i = 1; i < 7 && remaining > 0; i++) {
               if (this.slots[i] == null) {
                  this.slots[i] = new ItemStack(out.getItem(), 0, out.getItemDamage());
               }

               if (this.slots[i].isItemEqual(out)) {
                  int toDeposit = Math.min(remaining, maxStackSize - this.slots[i].stackSize);
                  this.slots[i].stackSize += toDeposit;
                  remaining -= toDeposit;
               }
            }

            this.markChanged();
            this.water.setFill(this.water.getFill() - this.getWaterRequired() * moldsToCast);
            this.steam.setFill(this.steam.getFill() + this.getWaterRequired() * moldsToCast);
            this.lastProgressTick = this.worldObj.getWorldTime();
         }

         this.networkPackNT(150);
      }
   }

   private int maxProcessable() {
      ItemMold.Mold mold = this.getInstalledMold();
      if (this.type != null && mold != null && mold.getOutput(this.type) != null) {
         int freeSlots = 0;
         int stackLimit = mold.getOutput(this.type).getMaxStackSize();

         for (int i = 1; i < 7; i++) {
            if (this.slots[i] == null) {
               freeSlots += stackLimit;
            } else if (this.slots[i].isItemEqual(mold.getOutput(this.type))) {
               freeSlots += stackLimit - this.slots[i].stackSize;
            }
         }

         int moldsToCast = this.amount / mold.getCost();
         moldsToCast = Math.min(moldsToCast, freeSlots / mold.getOutput(this.type).stackSize);
         moldsToCast = Math.min(moldsToCast, this.water.getFill() / this.getWaterRequired());
         return Math.min(moldsToCast, (this.steam.getMaxFill() - this.steam.getFill()) / this.getWaterRequired());
      } else {
         return 0;
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 1 - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 1 - dir.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 1 - dir.offsetX * 5, this.yCoord, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 5, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 5, this.yCoord, this.zCoord - dir.offsetZ * 5, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   public int[][] getMetalPourPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new int[][]{
         {this.xCoord + rot.offsetX - dir.offsetX, this.yCoord + 2, this.zCoord + rot.offsetZ - dir.offsetZ},
         {this.xCoord - dir.offsetX, this.yCoord + 2, this.zCoord - dir.offsetZ},
         {this.xCoord + rot.offsetX, this.yCoord + 2, this.zCoord + rot.offsetZ},
         {this.xCoord, this.yCoord + 2, this.zCoord}
      };
   }

   @Override
   public ItemMold.Mold getInstalledMold() {
      if (this.slots[0] == null) {
         return null;
      } else {
         return this.slots[0].getItem() == ModItems.mold ? ((ItemMold)this.slots[0].getItem()).getMold(this.slots[0]) : null;
      }
   }

   @Override
   public int getMoldSize() {
      return this.getInstalledMold().size;
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      if (side != ForgeDirection.UP) {
         return false;
      } else {
         for (int[] pos : this.getMetalPourPos()) {
            if (pos[0] == x && pos[1] == y && pos[2] == z) {
               return this.standardCheck(world, x, y, z, side, stack);
            }
         }

         return false;
      }
   }

   @Override
   public boolean standardCheck(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      if (this.type != null && this.type != stack.material) {
         return false;
      } else {
         int limit = this.getInstalledMold() != null ? this.getInstalledMold().getCost() * 9 : this.getCapacity();
         return this.amount < limit && this.getInstalledMold() != null;
      }
   }

   @Override
   public int getCapacity() {
      ItemMold.Mold mold = this.getInstalledMold();
      return mold == null ? 50000 : mold.getCost() * 10;
   }

   private int getWaterRequired() {
      return this.getInstalledMold() != null ? 5 * this.getInstalledMold().getCost() : 50;
   }

   @Override
   public Mats.MaterialStack standardAdd(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      this.type = stack.material;
      int limit = this.getInstalledMold() != null ? this.getInstalledMold().getCost() * 9 : this.getCapacity();
      if (stack.amount + this.amount <= limit) {
         this.amount = this.amount + stack.amount;
         return null;
      } else {
         int required = limit - this.amount;
         this.amount = limit;
         stack.amount -= required;
         this.lastProgressTick = world.getWorldTime();
         return stack;
      }
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.steam};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.water};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.water, this.steam};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineStrandCaster(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineStrandCaster(player.inventory, this);
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.water.serialize(buf);
      this.steam.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.water.deserialize(buf);
      this.steam.deserialize(buf);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.water.writeToNBT(nbt, "w");
      this.steam.writeToNBT(nbt, "s");
      nbt.setLong("t", this.lastProgressTick);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.water.readFromNBT(nbt, "w");
      this.steam.readFromNBT(nbt, "s");
      this.lastProgressTick = nbt.getLong("t");
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return i == 0 ? stack.getItem() == ModItems.mold : false;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{1, 2, 3, 4, 5, 6};
   }

   @Override
   public void markChanged() {
      this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 128.0;
   }

   @Override
   public boolean canInsertItem(int slot, ItemStack itemStack, int side) {
      return this.isItemValidForSlot(slot, itemStack);
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return !this.isItemValidForSlot(slot, itemStack);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 7, this.yCoord, this.zCoord - 7, this.xCoord + 7, this.yCoord + 3, this.zCoord + 7);
      }

      return this.bb;
   }

   @Override
   public boolean isLoaded() {
      return this.isLoaded;
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      this.isLoaded = false;
   }
}
