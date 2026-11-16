package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRBMKIndicator;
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
public class TileEntityRBMKIndicator extends TileEntityLoadedBase implements IGUIProvider, IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public TileEntityRBMKIndicator.IndicatorUnit[] indicators = new TileEntityRBMKIndicator.IndicatorUnit[6];

   public TileEntityRBMKIndicator() {
      for (int i = 0; i < 6; i++) {
         this.indicators[i] = new TileEntityRBMKIndicator.IndicatorUnit(i);
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 6; i++) {
            this.indicators[i].update();
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (int i = 0; i < 6; i++) {
         this.indicators[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (int i = 0; i < 6; i++) {
         this.indicators[i].deserialize(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 6; i++) {
         this.indicators[i].readFromNBT(nbt, i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 6; i++) {
         this.indicators[i].writeToNBT(nbt, i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRBMKIndicator(this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 225.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      int active = data.getByte("active");
      int polling = data.getByte("polling");

      for (int i = 0; i < 6; i++) {
         this.indicators[i].active = (active & 1 << i) != 0;
         this.indicators[i].polling = (polling & 1 << i) != 0;
      }

      for (int i = 0; i < 6; i++) {
         TileEntityRBMKIndicator.IndicatorUnit indicator = this.indicators[i];
         indicator.color = MathHelper.clamp_int(data.getInteger("color" + i), 0, 16777215);
         indicator.label = data.getString("label" + i);
         indicator.rtty = data.getString("rtty" + i);
         indicator.min = data.hasKey("min" + i) ? data.getInteger("min" + i) : -2147483648L;
         indicator.max = data.hasKey("max" + i) ? data.getInteger("max" + i) : 2147483647L;
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_indicator";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getIndicatorInfo(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 6) {
         LinkedHashMap<String, Object> map = new LinkedHashMap<>();
         map.put("active", this.indicators[idx].active);
         map.put("polling", this.indicators[idx].polling);
         map.put("light", this.indicators[idx].light);
         map.put("color", this.indicators[idx].color);
         map.put("label", this.indicators[idx].label);
         map.put("channel", this.indicators[idx].rtty);
         map.put("min", this.indicators[idx].min);
         map.put("max", this.indicators[idx].max);
         return new Object[]{map};
      } else {
         return new Object[]{null, "Invalid index (1-6)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setIndicatorActive(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 6) {
         this.indicators[idx].active = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-6)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setIndicatorLight(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 6) {
         this.indicators[idx].light = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-6)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setIndicatorColor(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 6) {
         this.indicators[idx].color = MathHelper.clamp_int(args.checkInteger(1), 0, 16777215);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-6)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setIndicatorLabel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 6) {
         this.indicators[idx].label = args.checkString(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-6)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setIndicatorBounds(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 6) {
         long min = args.checkInteger(1);
         long max = args.checkInteger(2);
         this.indicators[idx].min = min;
         this.indicators[idx].max = max;
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-6)"};
      }
   }

   public class IndicatorUnit {
      public boolean polling;
      public int color;
      public String label = "";
      public String rtty = "";
      public long min = 0L;
      public long max = 100L;
      public boolean light;
      public boolean active;

      public IndicatorUnit(int initialIndex) {
         if (initialIndex % 2 == 0) {
            this.color = 16711680;
         } else {
            this.color = 16776960;
         }

         this.label = "Indicator " + (initialIndex + 1);
      }

      public void update() {
         if (this.active) {
            if (this.rtty != null && !this.rtty.isEmpty()) {
               RTTYSystem.RTTYChannel chan = RTTYSystem.listen(TileEntityRBMKIndicator.this.worldObj, this.rtty);
               int sigVal = 0;
               if (chan != null && chan.timeStamp < TileEntityRBMKIndicator.this.worldObj.getTotalWorldTime() - 1L) {
                  chan = null;
               }

               if (chan != null && chan.signal != null) {
                  try {
                     sigVal = Integer.parseInt(chan.signal.toString());
                  } catch (Exception var4) {
                  }

                  this.decideLight(sigVal);
               } else if (this.polling) {
                  this.decideLight(0L);
               }
            }
         }
      }

      private void decideLight(long value) {
         if (this.min <= this.max) {
            this.light = value >= this.min && value <= this.max;
         } else {
            this.light = value < this.max || value > this.min;
         }
      }

      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.active);
         buf.writeBoolean(this.polling);
         buf.writeBoolean(this.light);
         buf.writeInt(this.color);
         BufferUtil.writeString(buf, this.label);
         BufferUtil.writeString(buf, this.rtty);
         buf.writeLong(this.min);
         buf.writeLong(this.max);
      }

      public void deserialize(ByteBuf buf) {
         this.active = buf.readBoolean();
         this.polling = buf.readBoolean();
         this.light = buf.readBoolean();
         this.color = buf.readInt();
         this.label = BufferUtil.readString(buf);
         this.rtty = BufferUtil.readString(buf);
         this.min = buf.readLong();
         this.max = buf.readLong();
      }

      public void readFromNBT(NBTTagCompound nbt, int index) {
         this.active = nbt.getBoolean("active" + index);
         this.polling = nbt.getBoolean("polling" + index);
         this.color = nbt.getInteger("color" + index);
         this.label = nbt.getString("label" + index);
         this.rtty = nbt.getString("rtty" + index);
         this.min = nbt.getLong("min" + index);
         this.max = nbt.getLong("max" + index);
         this.light = nbt.getBoolean("light" + index);
      }

      public void writeToNBT(NBTTagCompound nbt, int index) {
         nbt.setBoolean("active" + index, this.active);
         nbt.setBoolean("polling" + index, this.polling);
         nbt.setInteger("color" + index, this.color);
         nbt.setString("label" + index, this.label);
         nbt.setString("rtty" + index, this.rtty);
         nbt.setLong("min" + index, this.min);
         nbt.setLong("max" + index, this.max);
         nbt.setBoolean("light" + index, this.light);
      }
   }
}
