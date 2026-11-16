package com.hbm.items.weapon.sedna.impl;

import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.hud.IHUDComponent;
import com.hbm.render.util.RenderScreenOverlay;
import com.hbm.util.Vec3NT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class ItemGunStinger extends ItemGunBaseNT {
   public static final String KEY_LOCKINGON = "lockingon";
   public static final String KEY_LOCKONPROGRESS = "lockonprogress";
   public static float prevLockon;
   public static float lockon;

   public ItemGunStinger(ItemGunBaseNT.WeaponQuality quality, GunConfig... cfg) {
      super(quality, cfg);
   }

   @Override
   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
      super.onUpdate(stack, world, entity, slot, isHeld);
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (!world.isRemote && !isHeld && getIsLockingOn(stack)) {
            setIsLockingOn(stack, false);
         }

         prevLockon = lockon;
         if (!world.isRemote) {
            int prevTarget = getLockonTarget(stack);
            if (isHeld
               && getIsLockingOn(stack)
               && getIsAiming(stack)
               && this.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, player.inventory) > 0) {
               int newLockonTarget = getLockonTarget(player, 150.0, 10.0);
               if (newLockonTarget == -1) {
                  if (!getIsLockedOn(stack)) {
                     this.resetLockon(world, stack);
                  }
               } else {
                  if (!getIsLockedOn(stack) && newLockonTarget != prevTarget) {
                     this.resetLockon(world, stack);
                     setLockonTarget(stack, newLockonTarget);
                  }

                  this.progressLockon(world, stack);
                  if (getLockonProgress(stack) >= 60 && !getIsLockedOn(stack)) {
                     player.worldObj.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
                     setIsLockedOn(stack, true);
                  }
               }
            } else {
               this.resetLockon(world, stack);
            }
         } else if (getLockonProgress(stack) > 1) {
            lockon += 0.016666668F;
         } else {
            lockon = 0.0F;
         }
      }
   }

   public void resetLockon(World world, ItemStack stack) {
      setLockonProgress(stack, 0);
      setIsLockedOn(stack, false);
   }

   public void progressLockon(World world, ItemStack stack) {
      setLockonProgress(stack, getLockonProgress(stack) + 1);
   }

   public static int getLockonTarget(EntityPlayer player, double distance, double angleThreshold) {
      if (player == null) {
         return -1;
      } else {
         double x = player.posX;
         double y = player.posY + player.getEyeHeight();
         double z = player.posZ;
         Vec3NT delta = new Vec3NT(player.getLook(1.0F)).multiply(distance);
         Vec3NT look = new Vec3NT(delta).add(x, y, z);
         Vec3NT left = new Vec3NT(delta).add(x, y, z).rotateAroundYDeg(-angleThreshold).add(0.0, 10.0, 0.0);
         Vec3NT right = new Vec3NT(delta).add(x, y, z).rotateAroundYDeg(angleThreshold).add(0.0, -10.0, 0.0);
         Vec3NT pos = new Vec3NT(x, y, z);
         AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
            Vec3NT.getMinX(look, left, right, pos),
            Vec3NT.getMinY(look, left, right, pos),
            Vec3NT.getMinZ(look, left, right, pos),
            Vec3NT.getMaxX(look, left, right, pos),
            Vec3NT.getMaxY(look, left, right, pos),
            Vec3NT.getMaxZ(look, left, right, pos)
         );
         List<Entity> entities = player.worldObj.getEntitiesWithinAABBExcludingEntity(player, aabb);
         Entity closestEntity = null;
         double closestAngle = 360.0;
         Vec3NT toEntity = new Vec3NT(0.0, 0.0, 0.0);

         for (Entity entity : entities) {
            if (!(entity.height < 0.5F) && entity.canBeCollidedWith()) {
               toEntity.setComponents(entity.posX - x, entity.posY + entity.height / 2.0 - y, entity.posZ - z);
               double vecProd = toEntity.xCoord * delta.xCoord + toEntity.yCoord * delta.yCoord + toEntity.zCoord * delta.zCoord;
               double bot = toEntity.lengthVector() * delta.lengthVector();
               double angle = Math.abs(Math.acos(vecProd / bot) * 180.0 / Math.PI);
               if (angle < closestAngle && angle < angleThreshold) {
                  closestAngle = angle;
                  closestEntity = entity;
               }
            }
         }

         return closestEntity == null ? -1 : closestEntity.getEntityId();
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void renderHUD(Pre event, ElementType type, EntityPlayer player, ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      if (type == ElementType.CROSSHAIRS) {
         event.setCanceled(true);
         if (aimingProgress < 1.0F) {
            return;
         }

         RenderScreenOverlay.renderCustomCrosshairs(event.resolution, Minecraft.getMinecraft().ingameGUI, gun.getConfig(stack, 0).getCrosshair(stack));
         RenderScreenOverlay.renderStingerLockon(event.resolution, Minecraft.getMinecraft().ingameGUI);
      }

      int confNo = this.configs_DNA.length;

      for (int i = 0; i < confNo; i++) {
         IHUDComponent[] components = gun.getConfig(stack, i).getHUDComponents(stack);
         int bottomOffset = 0;
         if (components != null) {
            for (IHUDComponent component : components) {
               component.renderHUDComponent(event, type, player, stack, bottomOffset, i);
               bottomOffset += component.getComponentHeight(player, stack);
            }
         }
      }
   }

   public static boolean getIsLockingOn(ItemStack stack) {
      return getValueBool(stack, "lockingon");
   }

   public static void setIsLockingOn(ItemStack stack, boolean value) {
      setValueBool(stack, "lockingon", value);
   }

   public static int getLockonProgress(ItemStack stack) {
      return getValueInt(stack, "lockonprogress");
   }

   public static void setLockonProgress(ItemStack stack, int value) {
      setValueInt(stack, "lockonprogress", value);
   }
}
