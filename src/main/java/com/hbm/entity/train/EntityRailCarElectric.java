package com.hbm.entity.train;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.items.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public abstract class EntityRailCarElectric extends EntityRailCarRidable {
   public EntityRailCarElectric(World world) {
      super(world);
   }

   public abstract int getMaxPower();

   public abstract int getPowerConsumption();

   public boolean hasChargeSlot() {
      return false;
   }

   public int getChargeSlot() {
      return 0;
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(3, new Integer(0));
   }

   @Override
   public boolean canAccelerate() {
      return true;
   }

   @Override
   public void consumeFuel() {
   }

   public void setPower(int power) {
      this.dataWatcher.updateObject(3, power);
   }

   public int getPower() {
      return this.dataWatcher.getWatchableObjectInt(3);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote && this.hasChargeSlot()) {
         ItemStack stack = this.getStackInSlot(this.getChargeSlot());
         if (stack != null && stack.getItem() instanceof IBatteryItem) {
            IBatteryItem battery = (IBatteryItem)stack.getItem();
            int powerNeeded = this.getMaxPower() - this.getPower();
            long powerProvided = Math.min(battery.getDischargeRate(stack), battery.getCharge(stack));
            int powerTransfered = (int)Math.min((long)powerNeeded, powerProvided);
            if (powerTransfered > 0) {
               battery.dischargeBattery(stack, powerTransfered);
               this.setPower(this.getPower() + powerTransfered);
            }
         } else if (stack != null && stack.getItem() == ModItems.battery_creative) {
            this.setPower(this.getMaxPower());
         }
      }
   }
}
