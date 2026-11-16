package com.hbm.tileentity.machine.fusion;

import com.hbm.inventory.recipes.FusionRecipes;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

public class TileEntityFusionKlystronCreative extends TileEntityLoadedBase {
   protected GenNode klystronNode;
   public float fan;
   public float prevFan;
   public float fanSpeed;
   public static final float FAN_ACCELERATION = 0.125F;
   public boolean isConnected = false;
   private AudioWrapper audio;
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.klystronNode = TileEntityFusionKlystron.handleKNode(this.klystronNode, this);
         this.isConnected = TileEntityFusionKlystron.provideKyU(this.klystronNode, FusionRecipes.INSTANCE.maxInput);
         this.networkPackNT(100);
      } else {
         if (this.isConnected) {
            this.fanSpeed += 0.125F;
         } else {
            this.fanSpeed -= 0.125F;
         }

         this.fanSpeed = MathHelper.clamp_float(this.fanSpeed, 0.0F, 5.0F);
         this.prevFan = this.fan;
         this.fan = this.fan + this.fanSpeed;
         if (this.fan >= 360.0F) {
            this.fan -= 360.0F;
            this.prevFan -= 360.0F;
         }

         if (this.fanSpeed > 0.0F && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 2.5, this.zCoord + 0.5) < 900.0) {
            float speed = this.fanSpeed / 5.0F;
            if (this.audio == null) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound("hbm:block.fel", this.xCoord + 0.5F, this.yCoord + 2.5F, this.zCoord + 0.5F, this.getVolume(speed), 15.0F, speed, 20);
               this.audio.startSound();
            } else {
               this.audio.updateVolume(this.getVolume(speed));
               this.audio.updatePitch(speed);
               this.audio.keepAlive();
            }
         } else if (this.audio != null) {
            if (this.audio.isPlaying()) {
               this.audio.stopSound();
            }

            this.audio = null;
         }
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

      if (!this.worldObj.isRemote && this.klystronNode != null) {
         UniNodespace.destroyNode(this.worldObj, this.klystronNode);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isConnected);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isConnected = buf.readBoolean();
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord, this.zCoord - 4, this.xCoord + 5, this.yCoord + 5, this.zCoord + 5);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
