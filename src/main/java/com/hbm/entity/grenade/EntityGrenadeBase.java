package com.hbm.entity.grenade;

import com.hbm.config.GeneralConfig;
import com.hbm.main.MainRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

@Deprecated
public abstract class EntityGrenadeBase extends EntityThrowable {
   public EntityGrenadeBase(World p_i1773_1_) {
      super(p_i1773_1_);
   }

   public EntityGrenadeBase(World p_i1774_1_, EntityLivingBase p_i1774_2_) {
      super(p_i1774_1_, p_i1774_2_);
   }

   public EntityGrenadeBase(World p_i1775_1_, double p_i1775_2_, double p_i1775_4_, double p_i1775_6_) {
      super(p_i1775_1_, p_i1775_2_, p_i1775_4_, p_i1775_6_);
   }

   public void onUpdate() {
      super.onUpdate();
      this.prevRotationPitch = this.rotationPitch;
      this.rotationPitch = (float)(this.rotationPitch - Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ).lengthVector() * 25.0);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
   }

   protected void onImpact(MovingObjectPosition p_70184_1_) {
      if (p_70184_1_.entityHit != null) {
         byte b0 = 0;
         p_70184_1_.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), b0);
      }

      if (!this.worldObj.isRemote && GeneralConfig.enableExtendedLogging) {
         String s = "null";
         if (this.getThrower() != null && this.getThrower() instanceof EntityPlayer) {
            s = ((EntityPlayer)this.getThrower()).getDisplayName();
         }

         MainRegistry.logger
            .log(Level.INFO, "[GREN] Set off grenade at " + (int)this.posX + " / " + (int)this.posY + " / " + (int)this.posZ + " by " + s + "!");
      }

      this.explode();
   }

   public abstract void explode();
}
