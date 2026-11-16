package com.hbm.entity.projectile;

import com.hbm.items.ModItems;
import com.hbm.potion.HbmPotion;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityZirnoxDebris extends EntityDebrisBase {
   public EntityZirnoxDebris(World world) {
      super(world);
   }

   public EntityZirnoxDebris(World world, double x, double y, double z, EntityZirnoxDebris.DebrisType type) {
      super(world);
      this.setPosition(x, y, z);
      this.setType(type);
   }

   @Override
   public boolean interactFirst(EntityPlayer player) {
      if (!this.worldObj.isRemote) {
         switch (this.getType()) {
            case BLANK:
               if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_metal))) {
                  this.setDead();
               }
               break;
            case ELEMENT:
               if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_element))) {
                  this.setDead();
               }
               break;
            case SHRAPNEL:
               if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_shrapnel))) {
                  this.setDead();
               }
               break;
            case GRAPHITE:
               if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_graphite))) {
                  this.setDead();
               }
               break;
            case CONCRETE:
               if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_concrete))) {
                  this.setDead();
               }
               break;
            case EXCHANGER:
               if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_exchanger))) {
                  this.setDead();
               }
         }

         player.inventoryContainer.detectAndSendChanges();
      }

      return false;
   }

   public void onUpdate() {
      if (!this.hasSizeSet) {
         switch (this.getType()) {
            case BLANK:
               this.setSize(0.5F, 0.5F);
               break;
            case ELEMENT:
               this.setSize(0.75F, 0.5F);
               break;
            case SHRAPNEL:
               this.setSize(0.5F, 0.5F);
               break;
            case GRAPHITE:
               this.setSize(0.25F, 0.25F);
               break;
            case CONCRETE:
               this.setSize(0.75F, 0.5F);
               break;
            case EXCHANGER:
               this.setSize(1.0F, 0.5F);
         }

         this.hasSizeSet = true;
      }

      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY -= 0.04;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.lastRot = this.rot;
      if (this.onGround) {
         this.motionX *= 0.85;
         this.motionZ *= 0.85;
         this.motionY *= -0.5;
      } else {
         this.rot += 10.0F;
         if (this.rot >= 360.0F) {
            this.rot -= 360.0F;
            this.lastRot -= 360.0F;
         }
      }

      if (!this.worldObj.isRemote) {
         if ((this.getType() == EntityZirnoxDebris.DebrisType.CONCRETE || this.getType() == EntityZirnoxDebris.DebrisType.EXCHANGER) && this.motionY > 0.0) {
            Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
            Vec3 next = Vec3.createVectorHelper(this.posX + this.motionX * 2.0, this.posY + this.motionY * 2.0, this.posZ + this.motionZ * 2.0);
            MovingObjectPosition mop = this.worldObj.func_147447_a(pos, next, false, false, false);
            if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
               int x = mop.blockX;
               int y = mop.blockY;
               int z = mop.blockZ;

               for (int i = -1; i <= 1; i++) {
                  for (int j = -1; j <= 1; j++) {
                     for (int k = -1; k <= 1; k++) {
                        int rn = Math.abs(i) + Math.abs(j) + Math.abs(k);
                        if (rn <= 1 || this.rand.nextInt(rn) == 0) {
                           this.worldObj.setBlockToAir(x + i, y + j, z + k);
                        }
                     }
                  }
               }

               this.setDead();
            }
         }

         if (this.getType() == EntityZirnoxDebris.DebrisType.ELEMENT || this.getType() == EntityZirnoxDebris.DebrisType.GRAPHITE) {
            List<EntityLivingBase> entities = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(2.5, 2.5, 2.5));
            int level = this.getType() == EntityZirnoxDebris.DebrisType.ELEMENT ? 7 : 4;

            for (EntityLivingBase e : entities) {
               e.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 1200, level));
            }
         }

         if (!RBMKDials.getPermaScrap(this.worldObj) && this.ticksExisted > this.getLifetime() + this.getEntityId() % 50) {
            this.setDead();
         }
      }
   }

   @Override
   protected int getLifetime() {
      switch (this.getType()) {
         case BLANK:
            return 3600;
         case ELEMENT:
            return 12000;
         case SHRAPNEL:
            return 18000;
         case GRAPHITE:
            return 18000;
         case CONCRETE:
            return 1200;
         case EXCHANGER:
            return 1200;
         default:
            return 0;
      }
   }

   public void setType(EntityZirnoxDebris.DebrisType type) {
      this.dataWatcher.updateObject(20, type.ordinal());
   }

   public EntityZirnoxDebris.DebrisType getType() {
      return EntityZirnoxDebris.DebrisType.values()[Math.abs(this.dataWatcher.getWatchableObjectInt(20)) % EntityZirnoxDebris.DebrisType.values().length];
   }

   public static enum DebrisType {
      BLANK,
      ELEMENT,
      SHRAPNEL,
      GRAPHITE,
      CONCRETE,
      EXCHANGER;
   }
}
