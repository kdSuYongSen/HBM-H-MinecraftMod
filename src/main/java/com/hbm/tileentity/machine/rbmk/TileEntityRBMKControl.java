package com.hbm.tileentity.machine.rbmk;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.neutron.RBMKNeutronHandler;
import com.hbm.interfaces.NotableComments;
import com.hbm.lib.Library;
import com.hbm.tileentity.TilePort;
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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
@NotableComments
public abstract class TileEntityRBMKControl
   extends TileEntityRBMKSlottedBase
   implements SimpleComponent,
   CompatHandler.OCComponent,
   IEnergyReceiverMK2,
   IRORValueProvider {
   public double lastLevel;
   public double level;
   public static final double speed = 0.00277;
   public double targetLevel;
   public boolean hasPower = false;
   public long power;
   public static final long consumption = 5000L;
   public static final long maxPower = 50000L;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityRBMKControl() {
      super(0);
   }

   public boolean isPowered() {
      return this.getBlockType() == ModBlocks.rbmk_control_reasim || this.getBlockType() == ModBlocks.rbmk_control_reasim_auto;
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
      return this.isPowered() ? 50000L : 0L;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return this.isPowered() ? dir == ForgeDirection.DOWN : false;
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.LOW;
   }

   @Override
   public boolean isLidRemovable() {
      return false;
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y)};
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastLevel = this.level;
      } else {
         this.hasPower = true;
         if (this.isPowered()) {
            this.setupPowerPorts(this.getPorts());
            this.updateAllPorts();
            this.receivePower();
            if (this.power < 5000L) {
               this.hasPower = false;
            }
         }

         this.lastLevel = this.level;
         if (this.hasPower) {
            if (this.level < this.targetLevel) {
               this.level = this.level + 0.00277 * RBMKDials.getControlSpeed(this.worldObj);
               if (this.level > this.targetLevel) {
                  this.level = this.targetLevel;
               }
            }

            if (this.level > this.targetLevel) {
               this.level = this.level - 0.00277 * RBMKDials.getControlSpeed(this.worldObj);
               if (this.level < this.targetLevel) {
                  this.level = this.targetLevel;
               }
            }

            if (this.isPowered() && this.level != this.lastLevel) {
               this.power -= 5000L;
            }
         }
      }

      super.updateEntity();
   }

   public void setTarget(double target) {
      this.targetLevel = target;
   }

   public double getMult() {
      return this.level;
   }

   @Override
   public int trackingRange() {
      return 100;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.level = nbt.getDouble("level");
      this.targetLevel = nbt.getDouble("targetLevel");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("level", this.level);
      nbt.setDouble("targetLevel", this.targetLevel);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.level);
      buf.writeDouble(this.targetLevel);
      buf.writeLong(this.power);
      buf.writeBoolean(this.hasPower);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.level = buf.readDouble();
      this.targetLevel = buf.readDouble();
      this.power = buf.readLong();
      this.hasPower = buf.readBoolean();
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void onMelt(int reduce) {
      if (this.isModerated()) {
         int count = 2 + this.worldObj.rand.nextInt(2);

         for (int i = 0; i < count; i++) {
            this.spawnDebris(EntityRBMKDebris.DebrisType.GRAPHITE);
         }
      }

      int count = 2 + this.worldObj.rand.nextInt(2);

      for (int i = 0; i < count; i++) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.ROD);
      }

      this.standardMelt(reduce);
   }

   @Override
   public RBMKNeutronHandler.RBMKType getRBMKType() {
      return RBMKNeutronHandler.RBMKType.CONTROL_ROD;
   }

   @Override
   public NBTTagCompound getNBTForConsole() {
      NBTTagCompound data = new NBTTagCompound();
      data.setDouble("level", this.level);
      data.setDouble("targetLevel", this.targetLevel);
      return data;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_control_rod";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLevel(Context context, Arguments args) {
      return new Object[]{this.getMult() * 100.0};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTargetLevel(Context context, Arguments args) {
      return new Object[]{this.targetLevel * 100.0};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoordinates(Context context, Arguments args) {
      return new Object[]{this.xCoord, this.yCoord, this.zCoord};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeat(Context context, Arguments args) {
      return new Object[]{this.heat};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.heat, this.getMult() * 100.0, this.targetLevel * 100.0, this.xCoord, this.yCoord, this.zCoord};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setLevel(Context context, Arguments args) {
      double newLevel = args.checkDouble(0) / 100.0;
      this.targetLevel = MathHelper.clamp_double(newLevel, 0.0, 1.0);
      return new Object[0];
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:extraction"};
   }

   @Override
   public String provideRORValue(String name) {
      return "VAL:extraction".equals(name) ? "" + (int)(this.level * 100.0) : null;
   }
}
