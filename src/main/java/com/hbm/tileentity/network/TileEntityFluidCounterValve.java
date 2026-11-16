package com.hbm.tileentity.network;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.uninos.UniNodespace;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityFluidCounterValve extends TileEntityPipeBaseNT implements SimpleComponent, CompatHandler.OCComponent, IRORValueProvider, IRORInteractive {
   private long counter;
   private long lastCounterUpdate = -1L;

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         this.updateCounter();
         this.networkPackNT(25);
      }
   }

   private void updateCounter() {
      if (this.hasPendingCounterUpdate()) {
         this.counter = this.counter + this.node.net.fluidTracker;
         this.lastCounterUpdate = this.worldObj.getTotalWorldTime();
      }
   }

   private long getCurrentCounter() {
      return this.hasPendingCounterUpdate() ? this.counter + this.node.net.fluidTracker : this.counter;
   }

   private boolean hasPendingCounterUpdate() {
      return this.node != null && this.node.net != null && this.getType() != Fluids.NONE && this.lastCounterUpdate != this.worldObj.getTotalWorldTime();
   }

   @Override
   public boolean shouldCreateNode() {
      return this.getBlockMetadata() == 1;
   }

   public void updateState() {
      this.blockMetadata = -1;
      if (this.getBlockMetadata() == 0 && this.node != null) {
         this.updateCounter();
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.getType().getNetworkProvider());
         this.node = null;
      }
   }

   public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
      return oldBlock != newBlock;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.counter = nbt.getLong("counter");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("counter", this.counter);
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.counter);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.counter = Math.max(buf.readLong(), 0L);
   }

   private void setState(int state) {
      this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, state, 2);
      this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.reactorStart", 1.0F, 1.0F);
      this.updateState();
   }

   public long getCounter() {
      return this.counter;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_fluid_counter_valve";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{this.getType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCounter(Context context, Arguments args) {
      return new Object[]{this.counter};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] resetCounter(Context context, Arguments args) {
      this.updateCounter();
      this.counter = 0L;
      this.markDirty();
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getState(Context context, Arguments args) {
      return new Object[]{this.getBlockMetadata() == 1 ? 1 : 0};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setState(Context context, Arguments args) {
      int state = args.checkInteger(0);
      if (state != 0 && state != 1) {
         throw new IllegalArgumentException();
      } else {
         this.setState(state);
         return new Object[0];
      }
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:value".equals(name)) {
         return String.valueOf(this.getCurrentCounter());
      } else {
         return "VAL:state".equals(name) ? String.valueOf(this.getBlockMetadata() == 1 ? 1 : 0) : null;
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:value", "VAL:state", "FUN:reset", "FUN:setstate!state"};
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if (name.equals("FUN:reset")) {
         this.updateCounter();
         this.counter = 0L;
         this.markDirty();
      } else if (name.equals("FUN:setstate") && params.length > 0) {
         this.setState(IRORInteractive.parseInt(params[0], 0, 1));
      }

      return null;
   }
}
