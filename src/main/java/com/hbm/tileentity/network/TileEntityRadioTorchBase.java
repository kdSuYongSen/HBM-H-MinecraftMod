package com.hbm.tileentity.network;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRadioTorchBase extends TileEntityLoadedBase implements IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public String channel = "";
   public int lastState = 0;
   public long lastUpdate;
   public boolean polling = false;
   public boolean customMap = false;
   public String[] mapping = new String[16];

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.networkPackNT(50);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.polling = nbt.getBoolean("p");
      this.customMap = nbt.getBoolean("m");
      this.lastState = nbt.getInteger("l");
      this.lastUpdate = nbt.getLong("u");
      this.channel = nbt.getString("c");

      for (int i = 0; i < 16; i++) {
         this.mapping[i] = nbt.getString("m" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("p", this.polling);
      nbt.setBoolean("m", this.customMap);
      nbt.setInteger("l", this.lastState);
      nbt.setLong("u", this.lastUpdate);
      if (this.channel != null) {
         nbt.setString("c", this.channel);
      }

      for (int i = 0; i < 16; i++) {
         if (this.mapping[i] != null) {
            nbt.setString("m" + i, this.mapping[i]);
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.polling);
      buf.writeBoolean(this.customMap);
      BufferUtil.writeString(buf, this.channel);

      for (int i = 0; i < 16; i++) {
         BufferUtil.writeString(buf, this.mapping[i]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.polling = buf.readBoolean();
      this.customMap = buf.readBoolean();
      this.channel = BufferUtil.readString(buf);

      for (int i = 0; i < 16; i++) {
         this.mapping[i] = BufferUtil.readString(buf);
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

      if (data.hasKey("m")) {
         this.customMap = data.getBoolean("m");
      }

      if (data.hasKey("c")) {
         this.channel = data.getString("c");
      }

      for (int i = 0; i < 16; i++) {
         if (data.hasKey("m" + i)) {
            this.mapping[i] = data.getString("m" + i);
         }
      }

      this.markDirty();
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "radio_torch";
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(channel: string) -- Set the channel the torch is listening/broadcasting to"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setChannel(Context context, Arguments args) {
      this.channel = args.checkString(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Gets current channel the torch is listening/broadcasting to"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getChannel(Context context, Arguments args) {
      return new Object[]{this.channel};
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
      limit = 4,
      doc = "function(map: boolean) -- Switches redstone passthrough to custom signal mapping"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setCustomMap(Context context, Arguments args) {
      this.customMap = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Whenever the torch is set to custom signal mapping"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCustomMap(Context context, Arguments args) {
      return new Object[]{this.customMap};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(values: table) -- Sets the custom signal mapping values with a table with indices corresponding to the redstone value (1-16)"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setCustomMapValues(Context context, Arguments args) {
      Map values = args.checkTable(0);

      for (int i = 1; i <= 16; i++) {
         if (values.containsKey(i) && values.get(i) instanceof String) {
            this.mapping[i - 1] = (String)values.get(i);
         }
      }

      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():table -- Gets the custom signal mapping values as a table"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCustomMapValues(Context context, Arguments args) {
      return new Object[]{this.mapping};
   }
}
