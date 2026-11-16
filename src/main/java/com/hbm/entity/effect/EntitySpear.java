package com.hbm.entity.effect;

import com.hbm.explosion.ExplosionNT;
import com.hbm.main.MainRegistry;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntitySpear extends Entity {
   public int ticksInGround;

   public EntitySpear(World p_i1582_1_) {
      super(p_i1582_1_);
      this.setSize(2.0F, 10.0F);
      this.isImmuneToFire = true;
      this.ignoreFrustumCheck = true;
   }

   protected void entityInit() {
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionX = 0.0;
      this.motionY = -0.2;
      this.motionZ = 0.0;
      int x = (int)Math.floor(this.posX);
      int y = (int)Math.floor(this.posY);
      int z = (int)Math.floor(this.posZ);
      if (this.worldObj.getBlock(x, y - 1, z).getMaterial() == Material.air) {
         this.setPositionAndRotation(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, 0.0F, 0.0F);
         if (!this.worldObj.isRemote) {
            double ix = this.posX + this.rand.nextGaussian() * 25.0;
            double iz = this.posZ + this.rand.nextGaussian() * 25.0;
            double iy = this.worldObj.getHeightValue((int)Math.floor(ix), (int)Math.floor(iz)) + 2;
            ExplosionNT.ExAttrib at = Vec3.createVectorHelper(ix - this.posX, 0.0, iz - this.posZ).lengthVector() < 20.0
               ? ExplosionNT.ExAttrib.DIGAMMA_CIRCUIT
               : ExplosionNT.ExAttrib.DIGAMMA;
            new ExplosionNT(this.worldObj, this, ix, iy, iz, 7.5F)
               .addAttrib(ExplosionNT.ExAttrib.NOHURT)
               .addAttrib(ExplosionNT.ExAttrib.NOPARTICLE)
               .addAttrib(ExplosionNT.ExAttrib.NODROP)
               .addAttrib(ExplosionNT.ExAttrib.NOSOUND)
               .addAttrib(at)
               .explode();

            for (Object obj : this.worldObj.playerEntities) {
               EntityPlayer player = (EntityPlayer)obj;
               ContaminationUtil.contaminate(player, ContaminationUtil.HazardType.DIGAMMA, ContaminationUtil.ContaminationType.DIGAMMA, 0.05F);
               player.triggerAchievement(MainRegistry.digammaKauaiMoho);
            }
         }

         if (this.worldObj.isRemote) {
            double dy = this.worldObj.getHeightValue((int)Math.floor(this.posX), (int)Math.floor(this.posZ)) + 2;
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "smoke");
            data.setString("mode", "radialDigamma");
            data.setInteger("count", 5);
            data.setDouble("posX", this.posX);
            data.setDouble("posY", dy);
            data.setDouble("posZ", this.posZ);
            MainRegistry.proxy.effectNT(data);
         }

         if (this.worldObj.getBlock(x, y - 3, z).getMaterial() == Material.air) {
            this.ticksInGround = 0;
         }
      } else {
         this.ticksInGround++;
         if (!this.worldObj.isRemote && this.ticksInGround > 100) {
            for (Object obj : new ArrayList(this.worldObj.loadedEntityList)) {
               if (obj instanceof EntityLivingBase) {
                  ContaminationUtil.contaminate(
                     (EntityLivingBase)obj, ContaminationUtil.HazardType.DIGAMMA, ContaminationUtil.ContaminationType.DIGAMMA2, 10.0F
                  );
               }
            }

            this.setDead();
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.dFlash", 25000.0F, 1.0F);
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "smoke");
            data.setString("mode", "radialDigamma");
            data.setInteger("count", 100);
            data.setDouble("posX", this.posX);
            data.setDouble("posY", this.posY + 7.0);
            data.setDouble("posZ", this.posZ);
            MainRegistry.proxy.effectNT(data);
         }
      }
   }

   protected void readEntityFromNBT(NBTTagCompound p_70037_1_) {
   }

   protected void writeEntityToNBT(NBTTagCompound p_70014_1_) {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      return 15728880;
   }

   public float getBrightness(float p_70013_1_) {
      return 1.0F;
   }
}
