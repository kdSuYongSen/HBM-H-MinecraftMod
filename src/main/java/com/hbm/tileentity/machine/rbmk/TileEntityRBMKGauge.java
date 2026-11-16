package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRBMKGauge;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRBMKGauge extends TileEntityLoadedBase implements IGUIProvider, IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public TileEntityRBMKGauge.GaugeUnit[] gauges = new TileEntityRBMKGauge.GaugeUnit[4];

   public TileEntityRBMKGauge() {
      for (int i = 0; i < 4; i++) {
         this.gauges[i] = new TileEntityRBMKGauge.GaugeUnit(i);
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 4; i++) {
            this.gauges[i].update();
         }

         this.networkPackNT(50);
      } else {
         for (int i = 0; i < 4; i++) {
            this.gauges[i].updateClient();
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (int i = 0; i < 4; i++) {
         this.gauges[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (int i = 0; i < 4; i++) {
         this.gauges[i].deserialize(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 4; i++) {
         this.gauges[i].readFromNBT(nbt, i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 4; i++) {
         this.gauges[i].writeToNBT(nbt, i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRBMKGauge(this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 225.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      int active = data.getByte("active");
      int polling = data.getByte("polling");

      for (int i = 0; i < 4; i++) {
         this.gauges[i].active = (active & 1 << i) != 0;
         this.gauges[i].polling = (polling & 1 << i) != 0;
      }

      for (int i = 0; i < 4; i++) {
         TileEntityRBMKGauge.GaugeUnit gauge = this.gauges[i];
         gauge.color = MathHelper.clamp_int(data.getInteger("color" + i), 0, 16777215);
         gauge.label = data.getString("label" + i);
         gauge.rtty = data.getString("rtty" + i);
         gauge.min = data.getInteger("min" + i);
         gauge.max = data.getInteger("max" + i);
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_gauge";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGaugeInfo(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         LinkedHashMap<String, Object> map = new LinkedHashMap<>();
         map.put("active", this.gauges[idx].active);
         map.put("polling", this.gauges[idx].polling);
         map.put("color", this.gauges[idx].color);
         map.put("label", this.gauges[idx].label);
         map.put("channel", this.gauges[idx].rtty);
         map.put("min", this.gauges[idx].min);
         map.put("max", this.gauges[idx].max);
         map.put("value", this.gauges[idx].value);
         return new Object[]{map};
      } else {
         return new Object[]{null, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugeActive(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].active = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugePolling(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].polling = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugeColor(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].color = MathHelper.clamp_int(args.checkInteger(1), 0, 16777215);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugeLabel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].label = args.checkString(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugeChannel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].rtty = args.checkString(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugeMin(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].min = args.checkInteger(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugeMax(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].max = args.checkInteger(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGaugeValue(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.gauges[idx].value = args.checkInteger(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   public class GaugeUnit {
      public boolean polling;
      public int color;
      public String label = "";
      public String rtty = "";
      public long min = 0L;
      public long max = 100L;
      public long value;
      public double renderValue;
      public double lastRenderValue;
      public boolean active;

      public GaugeUnit(int initialIndex) {
         if (initialIndex == 0) {
            this.color = 8388608;
         }

         if (initialIndex == 1) {
            this.color = 8404992;
         }

         if (initialIndex == 2) {
            this.color = 8421376;
         }

         if (initialIndex == 3) {
            this.color = 128;
         }

         this.label = "Gauge " + (initialIndex + 1);
      }

      public void updateClient() {
         this.lastRenderValue = this.renderValue;
         double delta = this.value - this.renderValue;
         this.renderValue += delta * 0.1;
      }

      public void update() {
         if (this.active) {
            if (this.rtty != null && !this.rtty.isEmpty()) {
               RTTYSystem.RTTYChannel chan = RTTYSystem.listen(TileEntityRBMKGauge.this.worldObj, this.rtty);
               int sigVal = 0;
               if (chan != null && chan.timeStamp < TileEntityRBMKGauge.this.worldObj.getTotalWorldTime() - 1L) {
                  chan = null;
               }

               if (chan != null && chan.signal != null) {
                  try {
                     sigVal = Integer.parseInt(chan.signal.toString());
                  } catch (Exception var4) {
                  }

                  this.value = sigVal;
               } else if (this.polling) {
                  this.value = 0L;
               }
            }
         }
      }

      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.active);
         buf.writeBoolean(this.polling);
         buf.writeInt(this.color);
         BufferUtil.writeString(buf, this.label);
         BufferUtil.writeString(buf, this.rtty);
         buf.writeLong(this.min);
         buf.writeLong(this.max);
         buf.writeLong(this.value);
      }

      public void deserialize(ByteBuf buf) {
         this.active = buf.readBoolean();
         this.polling = buf.readBoolean();
         this.color = buf.readInt();
         this.label = BufferUtil.readString(buf);
         this.rtty = BufferUtil.readString(buf);
         this.min = buf.readLong();
         this.max = buf.readLong();
         this.value = buf.readLong();
      }

      public void readFromNBT(NBTTagCompound nbt, int index) {
         this.active = nbt.getBoolean("active" + index);
         this.polling = nbt.getBoolean("polling" + index);
         this.color = nbt.getInteger("color" + index);
         this.label = nbt.getString("label" + index);
         this.rtty = nbt.getString("rtty" + index);
         this.min = nbt.getLong("min" + index);
         this.max = nbt.getLong("max" + index);
         this.value = nbt.getLong("value" + index);
      }

      public void writeToNBT(NBTTagCompound nbt, int index) {
         nbt.setBoolean("active" + index, this.active);
         nbt.setBoolean("polling" + index, this.polling);
         nbt.setInteger("color" + index, this.color);
         nbt.setString("label" + index, this.label);
         nbt.setString("rtty" + index, this.rtty);
         nbt.setLong("min" + index, this.min);
         nbt.setLong("max" + index, this.max);
         nbt.setLong("value" + index, this.value);
      }
   }
}
