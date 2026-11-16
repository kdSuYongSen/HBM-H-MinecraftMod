package com.hbm.tileentity.machine;

import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.TileEntityLoadedBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityBroadcaster extends TileEntityLoadedBase {
   private AudioWrapper audio;
   AxisAlignedBB bb = null;

   public void updateEntity() {
      List<Entity> list = this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            null,
            AxisAlignedBB.getBoundingBox(
               this.xCoord + 0.5 - 25.0,
               this.yCoord + 0.5 - 25.0,
               this.zCoord + 0.5 - 25.0,
               this.xCoord + 0.5 + 25.0,
               this.yCoord + 0.5 + 25.0,
               this.zCoord + 0.5 + 25.0
            )
         );

      for (int i = 0; i < list.size(); i++) {
         if (list.get(i) instanceof EntityLivingBase) {
            EntityLivingBase e = (EntityLivingBase)list.get(i);
            double d = Math.sqrt(
               Math.pow(e.posX - (this.xCoord + 0.5), 2.0) + Math.pow(e.posY - (this.yCoord + 0.5), 2.0) + Math.pow(e.posZ - (this.zCoord + 0.5), 2.0)
            );
            if (d <= 25.0 && (e.getActivePotionEffect(Potion.confusion) == null || e.getActivePotionEffect(Potion.confusion).getDuration() < 100)) {
               e.addPotionEffect(new PotionEffect(Potion.confusion.id, 300, 0));
            }

            if (d <= 15.0) {
               double t = (15.0 - d) / 15.0 * 10.0;
               e.attackEntityFrom(ModDamageSource.broadcast, (float)t);
            }
         }
      }

      if (this.worldObj.isRemote) {
         if (this.audio == null) {
            this.audio = this.createAudioLoop();
            this.audio.startSound();
         } else if (!this.audio.isPlaying()) {
            this.audio = this.rebootAudio(this.audio);
         }

         this.audio.keepAlive();
      }
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      Random rand = new Random(this.xCoord + this.yCoord + this.zCoord);
      return MainRegistry.proxy.getLoopedSound("hbm:block.broadcast" + (rand.nextInt(3) + 1), this.xCoord, this.yCoord, this.zCoord, 25.0F, 25.0F, 1.0F, 20);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 2, this.zCoord + 1);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
