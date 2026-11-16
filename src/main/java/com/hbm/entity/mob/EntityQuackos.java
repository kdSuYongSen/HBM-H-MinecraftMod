package com.hbm.entity.mob;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityQuackos extends EntityDuck implements IBossDisplayData {
   public EntityQuackos(World world) {
      super(world);
      this.setSize(7.5000005F, 17.5F);
   }

   @Override
   protected String getLivingSound() {
      return "hbm:entity.megaquacc";
   }

   @Override
   protected String getHurtSound() {
      return "hbm:entity.megaquacc";
   }

   @Override
   protected String getDeathSound() {
      return "hbm:entity.megaquacc";
   }

   public EntityQuackos createChild(EntityAgeable entity) {
      return new EntityQuackos(this.worldObj);
   }

   public boolean isEntityInvulnerable() {
      return true;
   }

   public void setDead() {
      if (this.worldObj.isRemote) {
         super.setDead();
      }
   }

   public void setHealth(float f) {
      super.setHealth(this.getMaxHealth());
   }

   public boolean interact(EntityPlayer player) {
      if (super.interact(player)) {
         return true;
      } else if (this.worldObj.isRemote || this.riddenByEntity != null && this.riddenByEntity != player) {
         return false;
      } else {
         player.mountEntity(this);
         return true;
      }
   }

   public void despawn() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 150; i++) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "bf");
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(
                  data,
                  this.posX + this.rand.nextDouble() * 20.0 - 10.0,
                  this.posY + this.rand.nextDouble() * 25.0,
                  this.posZ + this.rand.nextDouble() * 20.0 - 10.0
               ),
               new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 150.0)
            );
         }

         this.dropItem(ModItems.spawn_duck, 3);
      }

      this.isDead = true;
   }

   public void updateRiderPosition() {
      super.updateRiderPosition();
      float f = MathHelper.sin(this.renderYawOffset * (float) Math.PI / 180.0F);
      float f1 = MathHelper.cos(this.renderYawOffset * (float) Math.PI / 180.0F);
      float f2 = 0.1F;
      float f3 = 0.0F;
      this.riddenByEntity.setPosition(this.posX + f2 * f, this.posY + (this.height - 0.125F) + this.riddenByEntity.getYOffset() + f3, this.posZ - f2 * f1);
      if (this.riddenByEntity instanceof EntityLivingBase) {
         ((EntityLivingBase)this.riddenByEntity).renderYawOffset = this.renderYawOffset;
      }
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 7.5F;
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.worldObj.isRemote && this.posY < -30.0) {
         this.setPosition(this.posX + this.rand.nextGaussian() * 30.0, 256.0, this.posZ + this.rand.nextGaussian() * 30.0);
      }
   }

   @Override
   public void onDeath(DamageSource sourceOrRatherLackThereof) {
   }

   public boolean allowLeashing() {
      return false;
   }
}
