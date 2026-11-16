package com.hbm.tileentity.machine;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.BufferUtil;
import com.hbm.util.NoteBuilder;
import com.hbm.util.Tuple;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityRadioRec extends TileEntityLoadedBase implements IControlReceiver {
   public String channel = "";
   public boolean isOn = false;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.isOn && !this.channel.isEmpty()) {
            RTTYSystem.RTTYChannel chan = RTTYSystem.listen(this.worldObj, this.channel);
            if (chan != null && chan.timeStamp == this.worldObj.getTotalWorldTime() - 1L) {
               Tuple.Triplet<NoteBuilder.Instrument, NoteBuilder.Note, NoteBuilder.Octave>[] notes = NoteBuilder.translate(chan.signal + "");

               for (Tuple.Triplet<NoteBuilder.Instrument, NoteBuilder.Note, NoteBuilder.Octave> note : notes) {
                  NoteBuilder.Instrument i = note.getX();
                  NoteBuilder.Note n = note.getY();
                  NoteBuilder.Octave o = note.getZ();
                  int noteId = n.ordinal() + o.ordinal() * 12;
                  String s = "harp";
                  if (i == NoteBuilder.Instrument.BASSDRUM) {
                     s = "bd";
                  }

                  if (i == NoteBuilder.Instrument.SNARE) {
                     s = "snare";
                  }

                  if (i == NoteBuilder.Instrument.CLICKS) {
                     s = "hat";
                  }

                  if (i == NoteBuilder.Instrument.BASSGUITAR) {
                     s = "bassattack";
                  }

                  float f = (float)Math.pow(2.0, (noteId - 12) / 12.0);
                  this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "note." + s, 3.0F, f);
               }
            }
         }

         this.networkPackNT(15);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      BufferUtil.writeString(buf, this.channel);
      buf.writeBoolean(this.isOn);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.channel = BufferUtil.readString(buf);
      this.isOn = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.channel = nbt.getString("channel");
      this.isOn = nbt.getBoolean("isOn");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setString("channel", this.channel);
      nbt.setBoolean("isOn", this.isOn);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 16.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("channel")) {
         this.channel = data.getString("channel");
      }

      if (data.hasKey("isOn")) {
         this.isOn = data.getBoolean("isOn");
      }

      this.markDirty();
   }
}
