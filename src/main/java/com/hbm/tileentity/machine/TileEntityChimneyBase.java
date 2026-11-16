package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import io.netty.buffer.ByteBuf;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityChimneyBase extends TileEntityLoadedBase implements IFluidStandardReceiverMK2, IBufPacketReceiver {
   public long ashTick = 0L;
   public long sootTick = 0L;
   public int onTicks;
   public FluidTank[] tanks = new FluidTank[3];
   protected ModulePortManFluidAdaptive moduleSmokePorts;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityChimneyBase() {
      this.tanks[0] = new FluidTank(Fluids.SMOKE, 1000000);
      this.tanks[1] = new FluidTank(Fluids.SMOKE_LEADED, 1000000);
      this.tanks[2] = new FluidTank(Fluids.SMOKE_POISON, 1000000);
      this.moduleSmokePorts = new ModulePortManFluidAdaptive(this).setInputTanks(this.tanks);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.moduleSmokePorts.update(this.getPorts());
         if (this.ashTick > 0L || this.sootTick > 0L) {
            TileEntity below = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
            if (below instanceof TileEntityAshpit) {
               TileEntityAshpit ashpit = (TileEntityAshpit)below;
               ashpit.ashLevelFly = (int)(ashpit.ashLevelFly + this.ashTick);
               ashpit.ashLevelSoot = (int)(ashpit.ashLevelSoot + this.sootTick);
            }

            this.ashTick = 0L;
            this.sootTick = 0L;
         }

         this.networkPackNT(150);
         if (this.onTicks > 0) {
            this.onTicks--;
         }
      } else if (this.onTicks > 0) {
         this.spawnParticles();
      }
   }

   public boolean capturesAsh() {
      return true;
   }

   public boolean capturesSoot() {
      return false;
   }

   public void spawnParticles() {
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.onTicks);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.onTicks = buf.readInt();
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return (dir == ForgeDirection.NORTH || dir == ForgeDirection.SOUTH || dir == ForgeDirection.EAST || dir == ForgeDirection.WEST)
         && (type == Fluids.SMOKE || type == Fluids.SMOKE_LEADED || type == Fluids.SMOKE_POISON);
   }

   @Override
   public long transferFluid(FluidType type, int pressure, long fluid) {
      if (type != Fluids.SMOKE && type != Fluids.SMOKE_LEADED && type != Fluids.SMOKE_POISON) {
         return fluid;
      } else {
         this.onTicks = 20;
         if (this.capturesAsh()) {
            this.ashTick += fluid;
         }

         if (this.capturesSoot()) {
            this.sootTick += fluid;
         }

         fluid = (long)(fluid * this.getPollutionMod());
         if (type == Fluids.SMOKE) {
            PollutionHandler.incrementPollution(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, (float)fluid / 100.0F
            );
         }

         if (type == Fluids.SMOKE_LEADED) {
            PollutionHandler.incrementPollution(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.HEAVYMETAL, (float)fluid / 100.0F
            );
         }

         if (type == Fluids.SMOKE_POISON) {
            PollutionHandler.incrementPollution(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.POISON, (float)fluid / 100.0F
            );
         }

         return 0L;
      }
   }

   public abstract double getPollutionMod();

   @Override
   public long getDemand(FluidType type, int pressure) {
      return 1000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }
}
