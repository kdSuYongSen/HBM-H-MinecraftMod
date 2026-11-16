package com.hbm.tileentity.machine.storage;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyConductorMK2;
import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.ICopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.Compat;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "opencomputers"
   )})
public abstract class TileEntityBatteryBase
   extends TileEntityMachineBase
   implements IEnergyConductorMK2,
   IEnergyProviderMK2,
   IEnergyReceiverMK2,
   IControlReceiver,
   IGUIProvider,
   SimpleComponent,
   CompatHandler.OCComponent,
   ICopiable {
   public byte lastRedstone = 0;
   public long prevPowerState = 0L;
   public static final int mode_input = 0;
   public static final int mode_buffer = 1;
   public static final int mode_output = 2;
   public static final int mode_none = 3;
   public short redLow = 0;
   public short redHigh = 2;
   public IEnergyReceiverMK2.ConnectionPriority priority = IEnergyReceiverMK2.ConnectionPriority.LOW;
   protected Nodespace.PowerNode node;
   private short modeCache = 0;

   public TileEntityBatteryBase(int slotCount) {
      super(slotCount);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.priority == null || this.priority.ordinal() == 0 || this.priority.ordinal() == 4) {
            this.priority = IEnergyReceiverMK2.ConnectionPriority.LOW;
         }

         if (this.node == null || this.node.expired) {
            this.node = (Nodespace.PowerNode)UniNodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, Nodespace.THE_POWER_PROVIDER);
            if (this.node == null || this.node.expired) {
               this.node = this.createNode();
               UniNodespace.createNode(this.worldObj, this.node);
            }
         }

         if (this.node != null && this.node.hasValidNet()) {
            switch (this.getRelevantMode(false)) {
               case 0:
                  this.node.net.removeProvider(this);
                  this.node.net.addReceiver(this);
                  break;
               case 1:
                  this.node.net.addProvider(this);
                  this.node.net.addReceiver(this);
                  break;
               case 2:
                  this.node.net.addProvider(this);
                  this.node.net.removeReceiver(this);
                  break;
               case 3:
                  this.node.net.removeProvider(this);
                  this.node.net.removeReceiver(this);
            }
         }

         byte comp = this.getComparatorPower();
         if (comp != this.lastRedstone) {
            for (BlockPos port : this.getPortPos()) {
               TileEntity tile = Compat.getTileStandard(this.worldObj, port.getX(), port.getY(), port.getZ());
               if (tile != null) {
                  tile.markDirty();
               }
            }
         }

         this.lastRedstone = comp;
         this.prevPowerState = this.getPower();
         this.networkPackNT(100);
      }
   }

   public byte getComparatorPower() {
      double frac = (double)this.getPower() / Math.max(this.getMaxPower(), 1L) * 15.0;
      return (byte)MathHelper.clamp_int((int)Math.round(frac), 0, 15);
   }

   @Override
   public Nodespace.PowerNode createNode() {
      return new Nodespace.PowerNode(this.getPortPos()).setConnections(this.getConPos());
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.node != null) {
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, Nodespace.THE_POWER_PROVIDER);
      }
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return stack.getItem() instanceof IBatteryItem;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeShort(this.redLow);
      buf.writeShort(this.redHigh);
      buf.writeByte(this.priority.ordinal());
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.redLow = buf.readShort();
      this.redHigh = buf.readShort();
      this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, buf.readByte());
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.redLow = nbt.getShort("redLow");
      this.redHigh = nbt.getShort("redHigh");
      this.lastRedstone = nbt.getByte("lastRedstone");
      this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, nbt.getByte("priority"));
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setShort("redLow", this.redLow);
      nbt.setShort("redHigh", this.redHigh);
      nbt.setByte("lastRedstone", this.lastRedstone);
      nbt.setByte("priority", (byte)this.priority.ordinal());
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getPriority() {
      return this.priority;
   }

   public abstract BlockPos[] getPortPos();

   public abstract DirPos[] getConPos();

   public short getRelevantMode(boolean useCache) {
      if (useCache) {
         return this.modeCache;
      } else {
         boolean powered = false;

         for (BlockPos pos : this.getPortPos()) {
            if (this.worldObj.isBlockIndirectlyGettingPowered(pos.getX(), pos.getY(), pos.getZ())) {
               powered = true;
               break;
            }
         }

         this.modeCache = powered ? this.redHigh : this.redLow;
         return this.modeCache;
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("low")) {
         this.redLow++;
         if (this.redLow > 3) {
            this.redLow = 0;
         }
      }

      if (data.hasKey("high")) {
         this.redHigh++;
         if (this.redHigh > 3) {
            this.redHigh = 0;
         }
      }

      if (data.hasKey("priority")) {
         int ordinal = this.priority.ordinal();
         if (++ordinal > IEnergyReceiverMK2.ConnectionPriority.HIGH.ordinal()) {
            ordinal = IEnergyReceiverMK2.ConnectionPriority.LOW.ordinal();
         }

         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, ordinal);
      }
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_energy_storage";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getModeInfo(Context context, Arguments args) {
      return new Object[]{this.redLow, this.redHigh, this.getPriority().ordinal() - 1};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setModeLow(Context context, Arguments args) {
      short newMode = (short)args.checkInteger(0);
      if (newMode >= 0 && newMode <= 3) {
         this.redLow = newMode;
         return new Object[0];
      } else {
         return new Object[]{"Invalid mode"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setModeHigh(Context context, Arguments args) {
      short newMode = (short)args.checkInteger(0);
      if (newMode >= 0 && newMode <= 3) {
         this.redHigh = newMode;
         return new Object[0];
      } else {
         return new Object[]{"Invalid mode"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setPriority(Context context, Arguments args) {
      int newPriority = args.checkInteger(0);
      if (newPriority >= 0 && newPriority <= 2) {
         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, newPriority + 1);
         return new Object[0];
      } else {
         return new Object[]{"Invalid mode"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower(), this.redLow, this.redHigh, this.getPriority().ordinal() - 1};
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound data = new NBTTagCompound();
      data.setShort("redLow", this.redLow);
      data.setShort("redHigh", this.redHigh);
      data.setByte("priority", (byte)this.priority.ordinal());
      return data;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (nbt.hasKey("redLow")) {
         this.redLow = nbt.getShort("redLow");
      }

      if (nbt.hasKey("redHigh")) {
         this.redHigh = nbt.getShort("redHigh");
      }

      if (nbt.hasKey("priority")) {
         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, nbt.getByte("priority"));
      }
   }
}
