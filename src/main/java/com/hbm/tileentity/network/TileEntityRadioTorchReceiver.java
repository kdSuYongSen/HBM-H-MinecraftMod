package com.hbm.tileentity.network;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import net.minecraft.util.MathHelper;

public class TileEntityRadioTorchReceiver extends TileEntityRadioTorchBase {
   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote && (!this.channel.isEmpty() || this.polling)) {
         RTTYSystem.RTTYChannel chan = this.channel.isEmpty() ? null : RTTYSystem.listen(this.worldObj, this.channel);
         if (chan != null && (this.polling || chan.timeStamp > this.lastUpdate - 1L && chan.timeStamp != -1L)) {
            String msg = "" + chan.signal;
            this.lastUpdate = this.worldObj.getTotalWorldTime();
            int nextState = 0;
            if ("selfdestruct".equals(msg)) {
               this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
               ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 5.0F, null);
               vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 50.0F).setupPiercing(5.0F, 0.5F));
               vnt.setPlayerProcessor(new PlayerProcessorStandard());
               vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
               vnt.explode();
               return;
            }

            if (this.customMap) {
               for (int i = 15; i >= 0; i--) {
                  if (msg.equals(this.mapping[i])) {
                     nextState = i;
                     break;
                  }
               }
            } else {
               int sig = 0;

               try {
                  sig = Integer.parseInt(msg);
               } catch (Exception var6) {
               }

               nextState = MathHelper.clamp_int(sig, 0, 15);
            }

            if (chan.timeStamp < this.lastUpdate - 1L && this.polling) {
               nextState = 0;
            }

            if (this.lastState != nextState) {
               this.lastState = nextState;
               this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
               this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
               this.markDirty();
            }
         } else if (this.polling && this.lastState != 0) {
            this.lastState = 0;
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
            this.markDirty();
         }
      }

      super.updateEntity();
   }
}
