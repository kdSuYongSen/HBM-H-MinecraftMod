package com.hbm.entity.logic;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.util.DamageResistanceHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityOrbitalLaser extends Entity {
   public static final int maxAge = 5;

   public EntityOrbitalLaser(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
   }

   protected void entityInit() {
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
   }

   public void onUpdate() {
      if (this.ticksExisted >= 5 && !this.worldObj.isRemote) {
         this.setDead();
      }
   }

   public void explode() {
      ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX, this.posY, this.posZ, 5.0F);
      vnt.setBlockAllocator(new BlockAllocatorStandard());
      vnt.setBlockProcessor(new BlockProcessorStandard());
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 1000.0F).setupPiercing(50.0F, 0.5F).setDamageClass(DamageResistanceHandler.DamageClass.LASER));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.setSFX(new ExplosionEffectWeapon(15, 3.5F, 1.25F));
      vnt.explode();
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      return 15728880;
   }

   public float getBrightness(float p_70013_1_) {
      return 1.0F;
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }
}
