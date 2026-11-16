package com.hbm.entity.logic;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityDeathBlast extends Entity {
   public static final int maxAge = 60;

   public EntityDeathBlast(World world) {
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
      if (this.ticksExisted >= 60 && !this.worldObj.isRemote) {
         this.setDead();
         this.worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFacNoRad(this.worldObj, 40, this.posX, this.posY, this.posZ));
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "muke");
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, this.posX, this.posY + 0.5, this.posZ),
            new TargetPoint(this.worldObj.provider.dimensionId, this.posX, this.posY, this.posZ, 250.0)
         );
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.mukeExplosion", 25.0F, 0.9F);
      }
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
