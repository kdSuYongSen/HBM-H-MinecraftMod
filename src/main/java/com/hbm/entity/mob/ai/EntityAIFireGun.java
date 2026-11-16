package com.hbm.entity.mob.ai;

import com.hbm.handler.HbmKeybinds;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.item.ItemStack;

public class EntityAIFireGun extends EntityAIBase {
   private final EntityLiving host;
   public double attackMoveSpeed = 1.0;
   public double maxRange = 20.0;
   public int burstTime = 10;
   public int minWait = 10;
   public int maxWait = 40;
   public float inaccuracy = 30.0F;
   public boolean randomBurst = true;
   private int attackTimer = 0;
   private EntityAIFireGun.FireState state = EntityAIFireGun.FireState.IDLE;
   private int stateTimer = 0;

   public EntityAIFireGun(EntityLiving host) {
      this.host = host;
   }

   public boolean shouldExecute() {
      return this.host.getAttackTarget() != null && this.getYerGun() != null;
   }

   public void updateTask() {
      EntityLivingBase target = this.host.getAttackTarget();
      ItemStack stack = this.host.getHeldItem();
      ItemGunBaseNT gun = this.getYerGun();
      gun.onUpdate(stack, this.host.worldObj, this.host, 0, true);
      double distanceToTargetSquared = this.host.getDistanceSq(target.posX, target.posY, target.posZ);
      boolean canSeeTarget = this.host.getEntitySenses().canSee(target);
      if (canSeeTarget) {
         this.attackTimer++;
      } else {
         this.attackTimer = 0;
      }

      if (distanceToTargetSquared < this.maxRange * this.maxRange && this.attackTimer > 20) {
         this.host.getNavigator().clearPathEntity();
      } else {
         this.host.getNavigator().tryMoveToEntityLiving(target, this.attackMoveSpeed);
      }

      this.host.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
      this.stateTimer--;
      if (this.stateTimer < 0) {
         this.stateTimer = 0;
         if (this.state == EntityAIFireGun.FireState.WAIT) {
            this.updateState(EntityAIFireGun.FireState.IDLE, 0, gun, stack);
         } else if (this.state != EntityAIFireGun.FireState.IDLE) {
            this.updateState(EntityAIFireGun.FireState.WAIT, this.host.worldObj.rand.nextInt(this.maxWait - this.minWait) + this.minWait, gun, stack);
         }
      } else if (this.state == EntityAIFireGun.FireState.FIRING) {
         this.updateKeybind(gun, stack, HbmKeybinds.EnumKeybind.GUN_PRIMARY);
      }

      if (canSeeTarget && distanceToTargetSquared < this.maxRange * this.maxRange && this.state == EntityAIFireGun.FireState.IDLE) {
         GunConfig config = gun.getConfig(stack, 0);
         Receiver rec = config.getReceivers(stack)[0];
         if (rec.getMagazine(stack).getAmount(stack, null) <= 0) {
            this.updateState(EntityAIFireGun.FireState.RELOADING, 20, gun, stack);
         } else if (ItemGunBaseNT.getState(stack, 0) == ItemGunBaseNT.GunState.IDLE) {
            int time = this.randomBurst ? this.host.worldObj.rand.nextInt(this.burstTime) : this.burstTime;
            this.updateState(EntityAIFireGun.FireState.FIRING, time, gun, stack);
         }
      }
   }

   private void updateState(EntityAIFireGun.FireState toState, int time, ItemGunBaseNT gun, ItemStack stack) {
      this.state = toState;
      this.stateTimer = time;
      switch (this.state) {
         case FIRING:
            this.updateKeybind(gun, stack, HbmKeybinds.EnumKeybind.GUN_PRIMARY);
         case RELOADING:
            this.updateKeybind(gun, stack, HbmKeybinds.EnumKeybind.RELOAD);
         default:
            this.clearKeybinds(gun, stack);
      }
   }

   private void clearKeybinds(ItemGunBaseNT gun, ItemStack stack) {
      this.updateKeybind(gun, stack, null);
   }

   private void updateKeybind(ItemGunBaseNT gun, ItemStack stack, HbmKeybinds.EnumKeybind bind) {
      if (bind != null && bind != HbmKeybinds.EnumKeybind.RELOAD) {
         float inacc = this.inaccuracy * (this.getYerGun().getConfig(stack, 0).getReceivers(stack)[0].getHipfireSpread(stack) * 20.0F);
         this.host.rotationYawHead = this.host.rotationYawHead + (this.host.worldObj.rand.nextFloat() - 0.5F) * inacc;
         this.host.rotationPitch = this.host.rotationPitch + (this.host.worldObj.rand.nextFloat() - 0.5F) * inacc;
         this.host.rotationYaw = this.host.rotationYawHead;
      }

      gun.handleKeybind(this.host, null, stack, HbmKeybinds.EnumKeybind.GUN_PRIMARY, bind == HbmKeybinds.EnumKeybind.GUN_PRIMARY);
      gun.handleKeybind(this.host, null, stack, HbmKeybinds.EnumKeybind.GUN_SECONDARY, bind == HbmKeybinds.EnumKeybind.GUN_SECONDARY);
      gun.handleKeybind(this.host, null, stack, HbmKeybinds.EnumKeybind.GUN_TERTIARY, bind == HbmKeybinds.EnumKeybind.GUN_TERTIARY);
      gun.handleKeybind(this.host, null, stack, HbmKeybinds.EnumKeybind.RELOAD, bind == HbmKeybinds.EnumKeybind.RELOAD);
   }

   public ItemGunBaseNT getYerGun() {
      ItemStack stack = this.host.getHeldItem();
      return stack != null && stack.getItem() instanceof ItemGunBaseNT ? (ItemGunBaseNT)stack.getItem() : null;
   }

   private static enum FireState {
      IDLE,
      WAIT,
      FIRING,
      RELOADING;
   }
}
