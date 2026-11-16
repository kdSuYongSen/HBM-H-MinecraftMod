package com.hbm.tileentity.network;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.Compat;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRadioTorchReader extends TileEntityLoadedBase implements IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public String[] channels = new String[8];
   public String[] names = new String[8];
   public String[] prev = new String[8];
   private boolean[] forceUpdate = new boolean[8];
   public boolean polling = false;

   public TileEntityRadioTorchReader() {
      for (int i = 0; i < this.channels.length; i++) {
         this.channels[i] = "";
      }

      for (int i = 0; i < this.names.length; i++) {
         this.names[i] = "";
      }

      for (int i = 0; i < this.prev.length; i++) {
         this.prev[i] = "";
      }

      for (int i = 0; i < this.forceUpdate.length; i++) {
         this.forceUpdate[i] = true;
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
         TileEntity tile = Compat.getTileStandard(this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ);
         if (tile instanceof IRORValueProvider) {
            IRORValueProvider prov = (IRORValueProvider)tile;

            for (int i = 0; i < 8; i++) {
               String channel = this.channels[i];
               String name = this.names[i];
               String previous = this.prev[i];
               if (channel != null && !channel.isEmpty() && name != null && !name.isEmpty()) {
                  String value = prov.provideRORValue("VAL:" + name.toLowerCase(Locale.US));
                  if (value != null && (this.polling || this.forceUpdate[i] || !value.equals(previous))) {
                     RTTYSystem.broadcast(this.worldObj, channel, value);
                     this.prev[i] = value;
                     this.forceUpdate[i] = false;
                  }
               }
            }
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.polling);

      for (int i = 0; i < this.channels.length; i++) {
         BufferUtil.writeString(buf, this.channels[i]);
      }

      for (int i = 0; i < this.names.length; i++) {
         BufferUtil.writeString(buf, this.names[i]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.polling = buf.readBoolean();

      for (int i = 0; i < this.channels.length; i++) {
         this.channels[i] = BufferUtil.readString(buf);
      }

      for (int i = 0; i < this.names.length; i++) {
         this.names[i] = BufferUtil.readString(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.polling = nbt.getBoolean("p");

      for (int i = 0; i < this.channels.length; i++) {
         this.channels[i] = nbt.getString("c" + i);
      }

      for (int i = 0; i < this.names.length; i++) {
         this.names[i] = nbt.getString("n" + i);
      }

      for (int i = 0; i < this.prev.length; i++) {
         this.prev[i] = nbt.getString("p" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("p", this.polling);

      for (int i = 0; i < this.channels.length; i++) {
         nbt.setString("c" + i, this.channels[i]);
      }

      for (int i = 0; i < this.names.length; i++) {
         nbt.setString("n" + i, this.names[i]);
      }

      for (int i = 0; i < this.prev.length; i++) {
         nbt.setString("p" + i, this.prev[i]);
      }
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("p")) {
         this.polling = data.getBoolean("p");
      }

      for (int i = 0; i < this.channels.length; i++) {
         if (data.hasKey("c" + i)) {
            this.setChannel(i, data.getString("c" + i));
         }
      }

      for (int ix = 0; ix < this.names.length; ix++) {
         if (data.hasKey("n" + ix)) {
            this.setName(ix, data.getString("n" + ix));
         }
      }

      this.markDirty();
   }

   private void setChannel(int index, String channel) {
      if (!channel.equals(this.channels[index])) {
         this.channels[index] = channel;
         this.forceUpdate[index] = true;
      }
   }

   private void setName(int index, String name) {
      if (!name.equals(this.names[index])) {
         this.names[index] = name;
         this.forceUpdate[index] = true;
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 16.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "radio_reader";
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(index: number, channel: string) -- Sets channel name at a index"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setChannel(Context context, Arguments args) {
      int index = args.checkInteger(0);
      if (index >= 0 && index < this.channels.length) {
         this.setChannel(index, args.checkString(1));
      }

      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function(index: number):string -- Gets channel name at a index"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getChannel(Context context, Arguments args) {
      int index = args.checkInteger(0);
      return index >= 0 && index < this.channels.length ? new Object[]{this.channels[index]} : new Object[0];
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(index: number, channel: string) -- Sets function at a index"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setName(Context context, Arguments args) {
      int index = args.checkInteger(0);
      if (index >= 0 && index < this.names.length) {
         this.setName(index, args.checkString(1));
      }

      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function(index: number):string -- Gets function at a index"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getName(Context context, Arguments args) {
      int index = args.checkInteger(0);
      return index >= 0 && index < this.names.length ? new Object[]{this.names[index]} : new Object[0];
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(value: boolean) -- Switches state change mode to tick-based polling"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setPolling(Context context, Arguments args) {
      this.polling = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Whenever the torch is set to tick-based polling"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPolling(Context context, Arguments args) {
      return new Object[]{this.polling};
   }

   @Callback(
      direct = true,
      doc = "function(index: number):string -- Gets last received value at a index"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] read(Context context, Arguments args) {
      int index = args.checkInteger(0);
      return index >= 0 && index < this.channels.length ? new Object[]{this.prev[index]} : new Object[0];
   }
}
