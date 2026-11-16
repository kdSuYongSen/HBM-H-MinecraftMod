package com.hbm.sound;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.ISound.AttenuationType;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class AudioDynamic extends MovingSound {
   public float maxVolume = 1.0F;
   public float range;
   public int keepAlive;
   public int timeSinceKA;
   public boolean shouldExpire = false;
   public Entity parentEntity = null;

   protected AudioDynamic(ResourceLocation loc) {
      super(loc);
      this.repeat = true;
      this.field_147666_i = AttenuationType.NONE;
      this.range = 10.0F;
   }

   public void setPosition(float x, float y, float z) {
      this.xPosF = x;
      this.yPosF = y;
      this.zPosF = z;
   }

   public void attachTo(Entity e) {
      this.parentEntity = e;
   }

   public void update() {
      EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
      float f = 0.0F;
      if (this.parentEntity != null && player != this.parentEntity) {
         this.setPosition((float)this.parentEntity.posX, (float)this.parentEntity.posY, (float)this.parentEntity.posZ);
      }

      if (player != null && player != this.parentEntity) {
         f = (float)Math.sqrt(Math.pow(this.xPosF - player.posX, 2.0) + Math.pow(this.yPosF - player.posY, 2.0) + Math.pow(this.zPosF - player.posZ, 2.0));
         this.volume = this.func(f);
      } else {
         if (player == this.parentEntity) {
            this.setPosition((float)this.parentEntity.posX, (float)this.parentEntity.posY + 10.0F, (float)this.parentEntity.posZ);
         }

         this.volume = this.maxVolume;
      }

      if (this.shouldExpire) {
         if (this.timeSinceKA > this.keepAlive) {
            this.stop();
         }

         this.timeSinceKA++;
      }
   }

   public void start() {
      Minecraft.getMinecraft().getSoundHandler().playSound(this);
   }

   public void stop() {
      Minecraft.getMinecraft().getSoundHandler().stopSound(this);
   }

   public void setVolume(float volume) {
      this.maxVolume = volume;
   }

   public void setRange(float range) {
      this.range = range;
   }

   public void setKeepAlive(int keepAlive) {
      this.keepAlive = keepAlive;
      this.shouldExpire = true;
   }

   public void keepAlive() {
      this.timeSinceKA = 0;
   }

   public void setPitch(float pitch) {
      this.field_147663_c = pitch;
   }

   public float func(float dist) {
      return dist / this.range * -this.maxVolume + this.maxVolume;
   }

   public boolean isPlaying() {
      return Minecraft.getMinecraft().getSoundHandler().isSoundPlaying(this);
   }
}
