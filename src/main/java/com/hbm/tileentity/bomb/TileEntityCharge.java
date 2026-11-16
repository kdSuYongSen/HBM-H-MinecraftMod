package com.hbm.tileentity.bomb;

import com.hbm.blocks.bomb.BlockChargeBase;
import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;

public class TileEntityCharge extends TileEntityLoadedBase {
   public boolean started;
   public int timer;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.started) {
            this.timer--;
            if (this.timer % 20 == 0 && this.timer > 0) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.fstbmbPing", 1.0F, 1.0F);
            }

            if (this.timer <= 0) {
               ((BlockChargeBase)this.getBlockType()).explode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
            }
         }

         this.networkPackNT(100);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.timer);
      buf.writeBoolean(this.started);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.timer = buf.readInt();
      this.started = buf.readBoolean();
   }

   public String getMinutes() {
      String mins = "" + this.timer / 1200;
      if (mins.length() == 1) {
         mins = "0" + mins;
      }

      return mins;
   }

   public String getSeconds() {
      String mins = "" + this.timer / 20 % 60;
      if (mins.length() == 1) {
         mins = "0" + mins;
      }

      return mins;
   }
}
