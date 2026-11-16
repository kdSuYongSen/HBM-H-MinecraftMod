package com.hbm.tileentity;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;

public abstract class TileEntityMachinePolluting extends TileEntityMachineBase implements IFluidStandardSenderMK2 {
   public FluidTank smoke;
   public FluidTank smoke_leaded;
   public FluidTank smoke_poison;
   protected ModulePortManFluidAdaptive moduleSmokePorts;

   public TileEntityMachinePolluting(int scount, int buffer) {
      super(scount);
      this.smoke = new FluidTank(Fluids.SMOKE, buffer);
      this.smoke_leaded = new FluidTank(Fluids.SMOKE_LEADED, buffer);
      this.smoke_poison = new FluidTank(Fluids.SMOKE_POISON, buffer);
      this.moduleSmokePorts = new ModulePortManFluidAdaptive(this).setOutputTanks(this.smoke, this.smoke_leaded, this.smoke_poison);
   }

   public void pollute(PollutionHandler.PollutionType type, float amount) {
      FluidTank tank = type == PollutionHandler.PollutionType.SOOT
         ? this.smoke
         : (type == PollutionHandler.PollutionType.HEAVYMETAL ? this.smoke_leaded : this.smoke_poison);
      int fluidAmount = (int)Math.ceil(amount * 100.0F);
      tank.setFill(tank.getFill() + fluidAmount);
      if (tank.getFill() > tank.getMaxFill()) {
         int overflow = tank.getFill() - tank.getMaxFill();
         tank.setFill(tank.getMaxFill());
         PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, type, overflow / 100.0F);
         this.vent();
      }
   }

   public void pollute(FluidType type, FluidTrait.FluidReleaseType release, float amount) {
      FT_Polluting trait = type.getTrait(FT_Polluting.class);
      if (trait != null) {
         if (release != FluidTrait.FluidReleaseType.VOID) {
            HashMap<PollutionHandler.PollutionType, Float> map = release == FluidTrait.FluidReleaseType.BURN ? trait.burnMap : trait.releaseMap;

            for (Entry<PollutionHandler.PollutionType, Float> entry : map.entrySet()) {
               this.pollute(entry.getKey(), entry.getValue() * amount);
            }
         }
      }
   }

   protected void vent() {
      if (this.worldObj.rand.nextInt(3) == 0) {
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "random.fizz", 0.1F, 1.5F);
      }
   }

   public FluidTank[] getSmokeTanks() {
      return new FluidTank[]{this.smoke, this.smoke_leaded, this.smoke_poison};
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.smoke.readFromNBT(nbt, "smoke0");
      this.smoke_leaded.readFromNBT(nbt, "smoke1");
      this.smoke_poison.readFromNBT(nbt, "smoke2");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.smoke.writeToNBT(nbt, "smoke0");
      this.smoke_leaded.writeToNBT(nbt, "smoke1");
      this.smoke_poison.writeToNBT(nbt, "smoke2");
   }
}
