// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/missile/EntityCombatDropPod.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.missile;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.hashup.space.tileentity.machine.storage.TileEntityCombatDropPod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceBlocks;

public class EntityCombatDropPod extends EntityThrowable {
   private NBTTagCompound entityType;
   private int amount;
   private int color;

   public EntityCombatDropPod(World p_i1582_1_) {
      super(p_i1582_1_);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
   }

   public void setEntity(Entity entity, int amount) {
      this.entityType = new NBTTagCompound();
      entity.writeToNBT(this.entityType);
      this.amount = amount;
   }

   public void setColor(int color) {
      this.color = color;
      this.dataWatcher.updateObject(20, color);
   }

   public int getColor() {
      return this.dataWatcher.getWatchableObjectInt(20);
   }

   protected void entityInit() {
      this.dataWatcher.addObject(20, 0);
   }

   public void setPayload(NBTTagCompound entityData, int amount, int color) {
      this.entityType = entityData;
      this.amount = amount;
      this.setColor(color);
   }

   public void onUpdate() {
      this.motionY = -1.0;
      this.motionX = 0.0;
      this.motionZ = 0.0;
      this.lastTickPosX = this.prevPosX = this.posX;
      this.lastTickPosY = this.prevPosY = this.posY;
      this.lastTickPosZ = this.prevPosZ = this.posZ;

      for (int i = 0; i < 4; i++) {
         if (this.worldObj.getBlock((int)(this.posX - 0.5), (int)(this.posY + 1.0), (int)(this.posZ - 0.5)).getMaterial() != Material.air
            && !this.worldObj.isRemote) {
            ExplosionLarge.spawnParticles(this.worldObj, this.posX, this.posY + 1.0, this.posZ, 50);
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbmhashup:block.hatchImpact", 10.0F, 0.5F + this.rand.nextFloat() * 0.5F);
            int x = (int)this.posX;
            int y = (int)this.posY + 1;
            int z = (int)this.posZ;
            this.worldObj.setBlock(x, y, z, SpaceBlocks.combat_drop);
            TileEntity te = this.worldObj.getTileEntity(x, y, z);
            if (te instanceof TileEntityCombatDropPod) {
               TileEntityCombatDropPod capsule = (TileEntityCombatDropPod)te;
               if (this.entityType == null) {
                  return;
               }

               capsule.setPayload(this.entityType, this.amount, this.color);
               this.worldObj.markBlockForUpdate(x, y, z);
            }

            this.setDead();
            break;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
      }
   }

   protected void onImpact(MovingObjectPosition p_70184_1_) {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 500000.0;
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      this.entityType = nbt.getCompoundTag("entityType");
      this.color = nbt.getInteger("color");
      this.amount = nbt.getInteger("amount");
      this.setColor(nbt.getInteger("color"));
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("color", this.color);
      nbt.setInteger("amount", this.amount);
      nbt.setTag("entityType", this.entityType);
   }
}
