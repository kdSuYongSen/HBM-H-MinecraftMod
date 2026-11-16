package com.hbm.entity.item;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityFireworks extends Entity {
   int color;
   int character;

   public EntityFireworks(World world) {
      super(world);
   }

   public EntityFireworks(World world, double x, double y, double z, int color, int character) {
      super(world);
      this.setPositionAndRotation(x, y, z, 0.0F, 0.0F);
      this.color = color;
      this.character = character;
   }

   protected void entityInit() {
   }

   public void onUpdate() {
      this.moveEntity(0.0, 3.0, 0.0);
      this.worldObj.spawnParticle("flame", this.posX, this.posY, this.posZ, 0.0, -0.3, 0.0);
      this.worldObj.spawnParticle("smoke", this.posX, this.posY, this.posZ, 0.0, -0.2, 0.0);
      if (!this.worldObj.isRemote) {
         this.ticksExisted++;
         if (this.ticksExisted > 30) {
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "fireworks.blast", 20.0F, 1.0F + this.rand.nextFloat() * 0.2F);
            this.setDead();
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "fireworks");
            data.setInteger("color", this.color);
            data.setInteger("char", this.character);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, this.posX, this.posY, this.posZ),
               new TargetPoint(this.worldObj.provider.dimensionId, this.posX, this.posY, this.posZ, 300.0)
            );
         }
      }
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.character = nbt.getInteger("char");
      this.color = nbt.getInteger("color");
      this.ticksExisted = nbt.getInteger("ticksExisted");
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("char", this.character);
      nbt.setInteger("color", this.color);
      nbt.setInteger("ticksExisted", this.ticksExisted);
   }
}
