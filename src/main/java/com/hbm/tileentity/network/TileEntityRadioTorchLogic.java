package com.hbm.tileentity.network;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

public class TileEntityRadioTorchLogic extends TileEntityLoadedBase implements IControlReceiver {
   public String channel = "";
   public int lastState = 0;
   public long lastUpdate;
   public boolean polling = false;
   public boolean descending = false;
   public String[] mapping = new String[16];
   public int[] conditions;

   public TileEntityRadioTorchLogic() {
      for (int i = 0; i < 16; i++) {
         this.mapping[i] = "";
      }

      this.conditions = new int[16];

      for (int i = 0; i < 16; i++) {
         this.conditions[i] = 0;
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (!this.channel.isEmpty() || this.polling) {
            RTTYSystem.RTTYChannel chan = this.channel.isEmpty() ? null : RTTYSystem.listen(this.worldObj, this.channel);
            if (chan != null && (this.polling || chan.timeStamp > this.lastUpdate - 1L && chan.timeStamp != -1L)) {
               String msg = "" + chan.signal;
               this.lastUpdate = this.worldObj.getTotalWorldTime();
               int nextState = 0;
               if (chan.timeStamp < this.lastUpdate - 1L && this.polling) {
                  msg = "0";
               }

               if (this.descending) {
                  for (int i = 15; i >= 0; i--) {
                     if (!this.mapping[i].equals("") && this.parseSignal(msg, i)) {
                        nextState = i;
                        break;
                     }
                  }
               } else {
                  for (int ix = 0; ix <= 15; ix++) {
                     if (!this.mapping[ix].equals("") && this.parseSignal(msg, ix)) {
                        nextState = ix;
                        break;
                     }
                  }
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

         this.networkPackNT(50);
      }
   }

   public boolean parseSignal(String signal, int index) {
      if (this.conditions[index] <= 5) {
         long sig = 0L;
         long map = 0L;

         try {
            sig = Long.parseLong(signal);
            map = Long.parseLong(this.mapping[index]);
         } catch (Exception var8) {
            return false;
         }

         switch (this.conditions[index]) {
            case 1:
               return sig <= map;
            case 2:
               return sig >= map;
            case 3:
               return sig > map;
            case 4:
               return sig == map;
            case 5:
               return sig != map;
            default:
               return sig < map;
         }
      } else {
         switch (this.conditions[index]) {
            case 7:
               return !signal.equals(this.mapping[index]);
            case 8:
               return signal.contains(this.mapping[index]);
            case 9:
               return !signal.contains(this.mapping[index]);
            default:
               return signal.equals(this.mapping[index]);
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.polling = nbt.getBoolean("p");
      this.descending = nbt.getBoolean("d");
      this.lastState = nbt.getInteger("l");
      this.lastUpdate = nbt.getLong("u");
      this.channel = nbt.getString("c");

      for (int i = 0; i < 16; i++) {
         this.mapping[i] = nbt.getString("m" + i);
      }

      for (int i = 0; i < 16; i++) {
         this.conditions[i] = nbt.getInteger("c" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("p", this.polling);
      nbt.setBoolean("d", this.descending);
      nbt.setInteger("l", this.lastState);
      nbt.setLong("u", this.lastUpdate);
      if (this.channel != null) {
         nbt.setString("c", this.channel);
      }

      for (int i = 0; i < 16; i++) {
         if (!this.mapping[i].equals("")) {
            nbt.setString("m" + i, this.mapping[i]);
         }
      }

      for (int ix = 0; ix < 16; ix++) {
         if (this.conditions[ix] > 0) {
            nbt.setInteger("c" + ix, this.conditions[ix]);
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.polling);
      BufferUtil.writeString(buf, this.channel);
      buf.writeBoolean(this.descending);

      for (int i = 0; i < 16; i++) {
         BufferUtil.writeString(buf, this.mapping[i]);
      }

      for (int i = 0; i < 16; i++) {
         buf.writeInt(this.conditions[i]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.polling = buf.readBoolean();
      this.channel = BufferUtil.readString(buf);
      this.descending = buf.readBoolean();

      for (int i = 0; i < 16; i++) {
         this.mapping[i] = BufferUtil.readString(buf);
      }

      for (int i = 0; i < 16; i++) {
         this.conditions[i] = buf.readInt();
      }
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setByte("l", (byte)this.lastState);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      int last = this.lastState;
      this.lastState = pkt.func_148857_g().getByte("l");
      if (this.lastState != last) {
         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 16.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("p")) {
         this.polling = data.getBoolean("p");
      }

      if (data.hasKey("c")) {
         this.channel = data.getString("c");
      }

      if (data.hasKey("d")) {
         this.descending = data.getBoolean("d");
      }

      for (int i = 0; i < 16; i++) {
         if (data.hasKey("m" + i)) {
            this.mapping[i] = data.getString("m" + i);
         }
      }

      for (int ix = 0; ix < 16; ix++) {
         if (data.hasKey("c" + ix)) {
            this.conditions[ix] = data.getInteger("c" + ix);
         }
      }

      this.markDirty();
   }
}
