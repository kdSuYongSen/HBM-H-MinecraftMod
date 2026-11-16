package com.hbm.tileentity.network.pneumatic;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.ntl.IPneumaticConnector;
import api.hbm.ntl.ISlotMonitorProvider;
import api.hbm.ntl.SlotMonitor;
import api.hbm.ntl.StackCache;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PneumaticNetwork;
import com.hbm.uninos.networkproviders.PneumaticNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public abstract class TileEntityPneumaticStorageBase
   extends TileEntityMachineBase
   implements IPneumaticConnector,
   IFluidStandardReceiverMK2,
   ISlotMonitorProvider,
   IControlReceiver,
   IGUIProvider {
   public FluidTank compair;
   public SlotMonitor[] monitors;
   protected TileEntityPneumoTube.PneumaticNode node;
   protected boolean wasAvailable = false;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityPneumaticStorageBase(int slots) {
      super(slots);
      this.compair = new FluidTank(Fluids.AIR, 4000).withPressure(1);
      this.monitors = new SlotMonitor[slots];

      for (int i = 0; i < this.monitors.length; i++) {
         this.monitors[i] = new SlotMonitor(i, this);
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("pressure")) {
         int pressure = this.compair.getPressure() + 1;
         if (pressure > 5) {
            pressure = 1;
         }

         this.compair.setTankType(Fluids.AIR);
         this.compair.withPressure(pressure);

         for (SlotMonitor monitor : this.monitors) {
            monitor.availabilityHasChanged();
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         boolean isAvailable = this.isAvailable();
         if (isAvailable != this.wasAvailable) {
            this.wasAvailable = isAvailable;

            for (SlotMonitor monitor : this.monitors) {
               monitor.availabilityHasChanged();
            }
         }

         if (this.node == null || this.node.expired) {
            this.node = (TileEntityPneumoTube.PneumaticNode)UniNodespace.getNode(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, PneumaticNetworkProvider.THE_PROVIDER
            );
            if (this.node == null || this.node.expired) {
               this.node = (TileEntityPneumoTube.PneumaticNode)new TileEntityPneumoTube.PneumaticNode(new BlockPos(this.xCoord, this.yCoord, this.zCoord))
                  .setStandardConnections(this.xCoord, this.yCoord, this.zCoord);
               UniNodespace.createNode(this.worldObj, this.node);
            }
         }

         if (this.node != null && !this.node.expired && this.node.hasValidNet()) {
            this.node.net.addStorage(this);
         }

         if (this.compair.getFill() > 0) {
            int consumption = (int)Math.ceil(this.compair.getFill() * 9 / this.compair.getMaxFill()) + 1;
            this.compair.setFill(Math.max(this.compair.getFill() - consumption, 0));
         }

         this.updateMonitors();
         this.networkPackNT(15);
      }
   }

   public boolean isAvailable() {
      return this.isLoaded && !this.isInvalid() && this.compair.getFill() > 0;
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote) {
         for (SlotMonitor monitor : this.monitors) {
            for (StackCache.CacheSlot cache : monitor.viewedBy) {
               cache.removeMonitor(monitor);
            }
         }

         if (this.node != null) {
            if (this.node.hasValidNet()) {
               this.node.net.storages.remove(this);
            }

            UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PneumaticNetworkProvider.THE_PROVIDER);
         }
      }
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();

      for (SlotMonitor monitor : this.monitors) {
         for (StackCache.CacheSlot cache : monitor.viewedBy) {
            cache.removeMonitor(monitor);
         }
      }

      if (this.node != null && this.node.hasValidNet()) {
         this.node.net.storages.remove(this);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.compair.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.compair.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.compair.readFromNBT(nbt, "tank");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.compair.writeToNBT(nbt, "tank");
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return true;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public SlotMonitor[] getMonitors() {
      return this.monitors;
   }

   @Override
   public ItemStack getSlotAt(int index) {
      return this.getStackInSlot(index);
   }

   @Override
   public PneumaticNetwork getRelevantNetwork() {
      return this.node != null && !this.node.expired && this.node.hasValidNet() ? this.node.net : null;
   }

   @Override
   public boolean isAvailableToCache(StackCache cache) {
      if (!this.isAvailable()) {
         return false;
      } else {
         int range = TileEntityPneumoTube.getRangeFromPressure(this.compair.getPressure());
         int dX = this.xCoord - cache.x;
         int dY = this.yCoord - cache.y;
         int dZ = this.zCoord - cache.z;
         return dX * dX + dY * dY + dZ * dZ <= range * range;
      }
   }
}
