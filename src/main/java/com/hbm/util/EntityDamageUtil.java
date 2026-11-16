package com.hbm.util;

import com.hbm.config.ServerConfig;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;

public class EntityDamageUtil {
   @Deprecated
   public static boolean attackEntityFromIgnoreIFrame(Entity victim, DamageSource src, float damage) {
      if (!victim.attackEntityFrom(src, damage)) {
         if (victim instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)victim;
            if (living.hurtResistantTime > living.maxHurtResistantTime / 2.0F) {
               damage += living.lastDamage;
            }
         }

         return victim.attackEntityFrom(src, damage);
      } else {
         return true;
      }
   }

   public static boolean attackEntityFromNT(
      EntityLivingBase living,
      DamageSource source,
      float amount,
      boolean ignoreIFrame,
      boolean allowSpecialCancel,
      double knockbackMultiplier,
      float pierceDT,
      float pierce
   ) {
      if (living instanceof EntityPlayerMP && source.getEntity() instanceof EntityPlayer) {
         EntityPlayerMP playerMP = (EntityPlayerMP)living;
         EntityPlayer attacker = (EntityPlayer)source.getEntity();
         if (!playerMP.canAttackPlayer(attacker)) {
            return false;
         }
      }

      DamageResistanceHandler.setup(pierceDT, pierce);
      boolean ret = attackEntityFromNTInternal(living, source, amount, ignoreIFrame, allowSpecialCancel, knockbackMultiplier);
      DamageResistanceHandler.reset();
      return ret;
   }

   private static boolean attackEntityFromNTInternal(
      EntityLivingBase living, DamageSource source, float amount, boolean ignoreIFrame, boolean allowSpecialCancel, double knockbackMultiplier
   ) {
      boolean superCompatibility = ServerConfig.DAMAGE_COMPATIBILITY_MODE.get();
      return superCompatibility
         ? attackEntitySuperCompatibility(living, source, amount, ignoreIFrame, allowSpecialCancel, knockbackMultiplier)
         : attackEntitySEDNAPatch(living, source, amount, ignoreIFrame, allowSpecialCancel, knockbackMultiplier);
   }

   private static boolean attackEntitySuperCompatibility(
      EntityLivingBase living, DamageSource source, float amount, boolean ignoreIFrame, boolean allowSpecialCancel, double knockbackMultiplier
   ) {
      if (ignoreIFrame) {
         living.lastDamage = 0.0F;
         living.hurtResistantTime = 0;
      }

      double motionX = living.motionX;
      double motionY = living.motionX;
      double motionZ = living.motionX;
      boolean ret = living.attackEntityFrom(source, amount);
      living.motionX = motionX;
      living.motionY = motionY;
      living.motionZ = motionZ;
      Entity entity = source.getEntity();
      if (entity != null) {
         double deltaX = entity.posX - living.posX;

         double deltaZ;
         for (deltaZ = entity.posZ - living.posZ; deltaX * deltaX + deltaZ * deltaZ < 1.0E-4; deltaZ = (Math.random() - Math.random()) * 0.01) {
            deltaX = (Math.random() - Math.random()) * 0.01;
         }

         living.attackedAtYaw = (float)(Math.atan2(deltaZ, deltaX) * 180.0 / Math.PI) - living.rotationYaw;
         if (knockbackMultiplier > 0.0) {
            knockBack(living, entity, amount, deltaX, deltaZ, knockbackMultiplier);
         }
      }

      return ret;
   }

   private static boolean attackEntitySEDNAPatch(
      EntityLivingBase living, DamageSource source, float amount, boolean ignoreIFrame, boolean allowSpecialCancel, double knockbackMultiplier
   ) {
      living.attackEntityFrom(source, 0.0F);
      if (ignoreIFrame) {
         living.lastDamage = 0.0F;
      }

      if (ForgeHooks.onLivingAttack(living, source, amount) && allowSpecialCancel) {
         return false;
      } else if (living.isEntityInvulnerable()) {
         return false;
      } else if (living.worldObj.isRemote) {
         return false;
      } else if (living instanceof EntityPlayer && ((EntityPlayer)living).capabilities.disableDamage && !source.canHarmInCreative()) {
         return false;
      } else {
         living.entityAge = 0;
         if (living.getHealth() <= 0.0F) {
            return false;
         } else if (source.isFireDamage() && living.isPotionActive(Potion.fireResistance)) {
            return false;
         } else {
            living.limbSwingAmount = 1.5F;
            boolean didAttackRegister = true;
            if (living.hurtResistantTime > living.maxHurtResistantTime / 2.0F && !ignoreIFrame) {
               if (amount <= living.lastDamage) {
                  return false;
               }

               damageEntityNT(living, source, amount - living.lastDamage);
               living.lastDamage = amount;
               didAttackRegister = false;
            } else {
               living.lastDamage = amount;
               living.prevHealth = living.getHealth();
               living.hurtResistantTime = living.maxHurtResistantTime;
               damageEntityNT(living, source, amount);
               living.hurtTime = living.maxHurtTime = 10;
            }

            living.attackedAtYaw = 0.0F;
            Entity entity = source.getEntity();
            if (entity != null) {
               if (entity instanceof EntityLivingBase) {
                  living.setRevengeTarget((EntityLivingBase)entity);
               }

               if (entity instanceof EntityPlayer) {
                  living.recentlyHit = 100;
                  living.attackingPlayer = (EntityPlayer)entity;
               } else if (entity instanceof EntityTameable) {
                  EntityTameable entitywolf = (EntityTameable)entity;
                  if (entitywolf.isTamed()) {
                     living.recentlyHit = 100;
                     living.attackingPlayer = null;
                  }
               }
            }

            if (didAttackRegister) {
               living.worldObj.setEntityState(living, (byte)2);
               if (source != DamageSource.drown) {
                  setBeenAttacked(living);
               }

               if (entity != null) {
                  double deltaX = entity.posX - living.posX;

                  double deltaZ;
                  for (deltaZ = entity.posZ - living.posZ; deltaX * deltaX + deltaZ * deltaZ < 1.0E-4; deltaZ = (Math.random() - Math.random()) * 0.01) {
                     deltaX = (Math.random() - Math.random()) * 0.01;
                  }

                  living.attackedAtYaw = (float)(Math.atan2(deltaZ, deltaX) * 180.0 / Math.PI) - living.rotationYaw;
                  if (knockbackMultiplier > 0.0) {
                     knockBack(living, entity, amount, deltaX, deltaZ, knockbackMultiplier);
                  }
               } else {
                  living.attackedAtYaw = (int)(Math.random() * 2.0) * 180;
               }
            }

            if (living.getHealth() <= 0.0F) {
               String sound = getDeathSound(living);
               if (didAttackRegister && sound != null) {
                  living.playSound(sound, getSoundVolume(living), getSoundPitch(living));
               }

               living.onDeath(source);
            } else {
               String sound = getHurtSound(living);
               if (didAttackRegister && sound != null) {
                  living.playSound(sound, getSoundVolume(living), getSoundPitch(living));
               }
            }

            return true;
         }
      }
   }

   public static void knockBack(EntityLivingBase living, Entity attacker, float damage, double motionX, double motionZ, double multiplier) {
      if (living.getRNG().nextDouble() >= living.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue()) {
         living.isAirBorne = true;
         double horizontal = Math.sqrt(motionX * motionX + motionZ * motionZ);
         double magnitude = 0.4 * multiplier;
         living.motionX /= 2.0;
         living.motionY /= 2.0;
         living.motionZ /= 2.0;
         living.motionX -= motionX / horizontal * magnitude;
         living.motionY += magnitude;
         living.motionZ -= motionZ / horizontal * magnitude;
         if (living.motionY > 0.2) {
            living.motionY = 0.2 * multiplier;
         }
      }
   }

   public static void damageEntityNT(EntityLivingBase living, DamageSource source, float amount) {
      if (!living.isEntityInvulnerable()) {
         amount = ForgeHooks.onLivingHurt(living, source, amount);
         if (amount <= 0.0F) {
            return;
         }

         amount = applyArmorCalculationsNT(living, source, amount);
         amount = applyPotionDamageCalculations(living, source, amount);
         float var8 = Math.max(amount - living.getAbsorptionAmount(), 0.0F);
         living.setAbsorptionAmount(living.getAbsorptionAmount() - (amount - var8));
         if (var8 != 0.0F) {
            float health = living.getHealth();
            living.setHealth(health - var8);
            living.func_110142_aN().func_94547_a(source, health, var8);
            living.setAbsorptionAmount(living.getAbsorptionAmount() - var8);
         }
      }
   }

   public static float applyArmorCalculationsNT(EntityLivingBase living, DamageSource source, float amount) {
      if (!source.isUnblockable()) {
         float i = 25.0F - living.getTotalArmorValue() * (1.0F - DamageResistanceHandler.currentPDR);
         float armor = amount * i;
         damageArmorNT(living, amount);
         amount = armor / 25.0F;
      }

      return amount;
   }

   public static void damageArmorNT(EntityLivingBase living, float amount) {
   }

   @Deprecated
   public static boolean attackEntityFromNT(EntityLivingBase living, DamageSource source, float amount) {
      if (ForgeHooks.onLivingAttack(living, source, amount)) {
         return false;
      } else if (living.isEntityInvulnerable()) {
         return false;
      } else if (living.worldObj.isRemote) {
         return false;
      } else {
         living.entityAge = 0;
         if (living.getHealth() <= 0.0F) {
            return false;
         } else if (source.isFireDamage() && living.isPotionActive(Potion.fireResistance)) {
            return false;
         } else {
            if ((source == DamageSource.anvil || source == DamageSource.fallingBlock) && living.getEquipmentInSlot(4) != null) {
               living.getEquipmentInSlot(4).damageItem((int)(amount * 4.0F + living.getRNG().nextFloat() * amount * 2.0F), living);
               amount *= 0.75F;
            }

            living.limbSwingAmount = 1.5F;
            boolean flag = true;
            if (living.hurtResistantTime > living.maxHurtResistantTime / 2.0F) {
               if (amount <= living.lastDamage) {
                  return false;
               }

               damageEntity(living, source, amount - living.lastDamage);
               living.lastDamage = amount;
               flag = false;
            } else {
               living.lastDamage = amount;
               living.prevHealth = living.getHealth();
               living.hurtResistantTime = living.maxHurtResistantTime;
               damageEntity(living, source, amount);
               living.hurtTime = living.maxHurtTime = 10;
            }

            living.attackedAtYaw = 0.0F;
            Entity entity = source.getEntity();
            if (entity != null) {
               if (entity instanceof EntityLivingBase) {
                  living.setRevengeTarget((EntityLivingBase)entity);
               }

               if (entity instanceof EntityPlayer) {
                  living.recentlyHit = 100;
                  living.attackingPlayer = (EntityPlayer)entity;
               } else if (entity instanceof EntityTameable) {
                  EntityTameable entitywolf = (EntityTameable)entity;
                  if (entitywolf.isTamed()) {
                     living.recentlyHit = 100;
                     living.attackingPlayer = null;
                  }
               }
            }

            if (flag) {
               living.worldObj.setEntityState(living, (byte)2);
               if (source != DamageSource.drown) {
                  setBeenAttacked(living);
               }

               if (entity != null) {
                  double d1 = entity.posX - living.posX;

                  double d0;
                  for (d0 = entity.posZ - living.posZ; d1 * d1 + d0 * d0 < 1.0E-4; d0 = (Math.random() - Math.random()) * 0.01) {
                     d1 = (Math.random() - Math.random()) * 0.01;
                  }

                  living.attackedAtYaw = (float)(Math.atan2(d0, d1) * 180.0 / Math.PI) - living.rotationYaw;
                  living.knockBack(entity, amount, d1, d0);
               } else {
                  living.attackedAtYaw = (int)(Math.random() * 2.0) * 180;
               }
            }

            if (living.getHealth() <= 0.0F) {
               String s = getDeathSound(living);
               if (flag && s != null) {
                  living.playSound(s, getSoundVolume(living), getSoundPitch(living));
               }

               living.onDeath(source);
            } else {
               String s = getHurtSound(living);
               if (flag && s != null) {
                  living.playSound(s, getSoundVolume(living), getSoundPitch(living));
               }
            }

            return true;
         }
      }
   }

   public static String getDeathSound(EntityLivingBase living) {
      Method m = ReflectionHelper.findMethod(EntityLivingBase.class, living, new String[]{"func_70673_aS", "getDeathSound"}, new Class[0]);

      try {
         return (String)m.invoke(living);
      } catch (Exception var3) {
         return "game.neutral.die";
      }
   }

   public static String getHurtSound(EntityLivingBase living) {
      Method m = ReflectionHelper.findMethod(EntityLivingBase.class, living, new String[]{"func_70621_aR", "getHurtSound"}, new Class[0]);

      try {
         return (String)m.invoke(living);
      } catch (Exception var3) {
         return "game.neutral.hurt";
      }
   }

   public static float getSoundVolume(EntityLivingBase living) {
      Method m = ReflectionHelper.findMethod(EntityLivingBase.class, living, new String[]{"func_70599_aP", "getSoundVolume"}, new Class[0]);

      try {
         return (Float)m.invoke(living);
      } catch (Exception var3) {
         return 1.0F;
      }
   }

   public static float getSoundPitch(EntityLivingBase living) {
      Method m = ReflectionHelper.findMethod(EntityLivingBase.class, living, new String[]{"func_70647_i", "getSoundPitch"}, new Class[0]);

      try {
         return (Float)m.invoke(living);
      } catch (Exception var3) {
         return 1.0F;
      }
   }

   @Deprecated
   public static void damageEntity(EntityLivingBase living, DamageSource source, float amount) {
      if (!living.isEntityInvulnerable()) {
         amount = ForgeHooks.onLivingHurt(living, source, amount);
         if (amount <= 0.0F) {
            return;
         }

         amount = applyArmorCalculations(living, source, amount);
         amount = applyPotionDamageCalculations(living, source, amount);
         float var8 = Math.max(amount - living.getAbsorptionAmount(), 0.0F);
         living.setAbsorptionAmount(living.getAbsorptionAmount() - (amount - var8));
         if (var8 != 0.0F) {
            float f2 = living.getHealth();
            living.setHealth(f2 - var8);
            living.func_110142_aN().func_94547_a(source, f2, var8);
            living.setAbsorptionAmount(living.getAbsorptionAmount() - var8);
         }
      }
   }

   @Deprecated
   public static float applyArmorCalculations(EntityLivingBase living, DamageSource source, float amount) {
      if (!source.isUnblockable()) {
         int i = 25 - living.getTotalArmorValue();
         float armor = amount * i;
         amount = armor / 25.0F;
      }

      return amount;
   }

   public static float applyPotionDamageCalculations(EntityLivingBase living, DamageSource source, float amount) {
      if (source.isDamageAbsolute()) {
         return amount;
      } else {
         if (living.isPotionActive(Potion.resistance) && source != DamageSource.outOfWorld) {
            int resistance = (living.getActivePotionEffect(Potion.resistance).getAmplifier() + 1) * 5;
            int j = 25 - resistance;
            float f1 = amount * j;
            amount = f1 / 25.0F;
         }

         if (amount <= 0.0F) {
            return 0.0F;
         } else {
            int resistance = EnchantmentHelper.getEnchantmentModifierDamage(living.getLastActiveItems(), source);
            if (resistance > 20) {
               resistance = 20;
            }

            if (resistance > 0 && resistance <= 20) {
               int j = 25 - resistance;
               float f1 = amount * j;
               amount = f1 / 25.0F;
            }

            return amount;
         }
      }
   }

   public static void setBeenAttacked(EntityLivingBase living) {
      living.velocityChanged = living.getRNG().nextDouble() >= living.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue();
   }

   public static MovingObjectPosition getMouseOver(EntityPlayer attacker, double reach) {
      return getMouseOver(attacker, reach, 0.0);
   }

   public static MovingObjectPosition getMouseOver(EntityPlayer attacker, double reach, double threshold) {
      World world = attacker.worldObj;
      MovingObjectPosition objectMouseOver = null;
      Entity pointedEntity = null;
      objectMouseOver = rayTrace(attacker, reach, 1.0F);
      Vec3 pos = getPosition(attacker);
      Vec3 look = attacker.getLook(1.0F);
      Vec3 end = pos.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
      Vec3 hitvec = null;
      float grace = 1.0F;
      List list = world.getEntitiesWithinAABBExcludingEntity(
         attacker, attacker.boundingBox.addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach).expand(grace, grace, grace)
      );
      double closest = reach;

      for (int i = 0; i < list.size(); i++) {
         Entity entity = (Entity)list.get(i);
         if (entity.canBeCollidedWith() && entity.isEntityAlive()) {
            double borderSize = entity.getCollisionBorderSize() + threshold;
            AxisAlignedBB axisalignedbb = entity.boundingBox.expand(borderSize, borderSize, borderSize);
            MovingObjectPosition movingobjectposition = axisalignedbb.calculateIntercept(pos, end);
            if (axisalignedbb.isVecInside(pos)) {
               if (0.0 <= closest) {
                  pointedEntity = entity;
                  hitvec = movingobjectposition == null ? pos : movingobjectposition.hitVec;
                  closest = 0.0;
               }
            } else if (movingobjectposition != null) {
               double dist = pos.distanceTo(movingobjectposition.hitVec);
               if (dist < closest || closest == 0.0) {
                  if (entity != attacker.ridingEntity || entity.canRiderInteract()) {
                     pointedEntity = entity;
                     hitvec = movingobjectposition.hitVec;
                     closest = dist;
                  } else if (closest == 0.0) {
                     pointedEntity = entity;
                     hitvec = movingobjectposition.hitVec;
                  }
               }
            }
         }
      }

      if (pointedEntity != null && (closest < reach || objectMouseOver == null)) {
         objectMouseOver = new MovingObjectPosition(pointedEntity, hitvec);
      }

      return objectMouseOver;
   }

   public static MovingObjectPosition rayTrace(EntityPlayer player, double dist, float interp) {
      Vec3 pos = getPosition(player);
      Vec3 look = player.getLook(interp);
      Vec3 end = pos.addVector(look.xCoord * dist, look.yCoord * dist, look.zCoord * dist);
      return player.worldObj.func_147447_a(pos, end, false, false, true);
   }

   public static Vec3 getPosition(EntityPlayer player) {
      boolean client = player.yOffset != 0.0F;
      return Vec3.createVectorHelper(player.posX, player.posY + (client ? 0.0F : player.getEyeHeight()), player.posZ);
   }

   public static boolean isRealPlayer(Entity entity) {
      return entity instanceof EntityPlayer && !(entity instanceof FakePlayer);
   }
}
