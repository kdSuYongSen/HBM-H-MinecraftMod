package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRBMKDisplay;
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
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRBMKNumitron extends TileEntityLoadedBase implements IGUIProvider, IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public TileEntityRBMKNumitron.DisplayUnit[] displays = new TileEntityRBMKNumitron.DisplayUnit[2];

   public TileEntityRBMKNumitron() {
      for (int i = 0; i < 2; i++) {
         this.displays[i] = new TileEntityRBMKNumitron.DisplayUnit(i);
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 2; i++) {
            this.displays[i].update();
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (int i = 0; i < 2; i++) {
         this.displays[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (int i = 0; i < 2; i++) {
         this.displays[i].deserialize(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 2; i++) {
         this.displays[i].readFromNBT(nbt, i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 2; i++) {
         this.displays[i].writeToNBT(nbt, i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRBMKDisplay(this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 225.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      int active = data.getByte("active");
      int polling = data.getByte("polling");
      int shorten_number = data.getByte("shorten_number");
      int leading_zeroes = data.getByte("leading_zeroes");

      for (int i = 0; i < 2; i++) {
         this.displays[i].active = (active & 1 << i) != 0;
         this.displays[i].polling = (polling & 1 << i) != 0;
         this.displays[i].shorten_number = (shorten_number & 1 << i) != 0;
         this.displays[i].leading_zeroes = (leading_zeroes & 1 << i) != 0;
      }

      for (int i = 0; i < 2; i++) {
         TileEntityRBMKNumitron.DisplayUnit display = this.displays[i];
         display.label = data.getString("label" + i);
         display.rtty = data.getString("rtty" + i);
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_numitron";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDisplayInfo(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         LinkedHashMap<String, Object> map = new LinkedHashMap<>();
         map.put("shorten_number", this.displays[idx].shorten_number);
         map.put("active_digits", this.displays[idx].active_digits);
         map.put("leading_zeroes", this.displays[idx].leading_zeroes);
         map.put("active", this.displays[idx].active);
         map.put("polling", this.displays[idx].polling);
         map.put("label", this.displays[idx].label);
         map.put("channel", this.displays[idx].rtty);
         map.put("value", this.displays[idx].value);
         return new Object[]{map};
      } else {
         return new Object[]{null, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayActive(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.displays[idx].active = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayPolling(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.displays[idx].polling = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayLabel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.displays[idx].label = args.checkString(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayChannel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.displays[idx].rtty = args.checkString(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayValue(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         long val = args.checkInteger(1);
         this.displays[idx].value = val;
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayLeadingZeroes(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.displays[idx].leading_zeroes = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayActiveDigits(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         long val = args.checkInteger(1);
         if (val >= 0L && val < 128L) {
            this.displays[idx].active_digits = val;
            this.markDirty();
            return new Object[]{true};
         } else {
            throw new IllegalArgumentException("Invalid value (0-127)");
         }
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDisplayShortenNumber(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.displays[idx].shorten_number = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   public class DisplayUnit {
      public boolean polling;
      public String label = "";
      public String rtty = "";
      public long value;
      public boolean active;
      public boolean leading_zeroes;
      public long active_digits;
      public boolean shorten_number;

      public DisplayUnit(int initialIndex) {
         this.label = "Display " + (initialIndex + 1);
         this.active_digits = 127L;
         this.shorten_number = true;
         this.leading_zeroes = true;
      }

      public void update() {
         if (this.active) {
            if (this.rtty != null && !this.rtty.isEmpty()) {
               RTTYSystem.RTTYChannel chan = RTTYSystem.listen(TileEntityRBMKNumitron.this.worldObj, this.rtty);
               long sigVal = 0L;
               if (chan != null && chan.timeStamp < TileEntityRBMKNumitron.this.worldObj.getTotalWorldTime() - 1L) {
                  chan = null;
               }

               if (chan != null && chan.signal != null) {
                  try {
                     sigVal = Long.parseLong(chan.signal.toString());
                  } catch (Exception var5) {
                  }

                  this.value = sigVal;
               } else if (this.polling) {
                  this.value = 0L;
               }
            }
         }
      }

      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.shorten_number);
         buf.writeLong(this.active_digits);
         buf.writeBoolean(this.leading_zeroes);
         buf.writeBoolean(this.active);
         buf.writeBoolean(this.polling);
         BufferUtil.writeString(buf, this.label);
         BufferUtil.writeString(buf, this.rtty);
         buf.writeLong(this.value);
      }

      public void deserialize(ByteBuf buf) {
         this.shorten_number = buf.readBoolean();
         this.active_digits = buf.readLong();
         this.leading_zeroes = buf.readBoolean();
         this.active = buf.readBoolean();
         this.polling = buf.readBoolean();
         this.label = BufferUtil.readString(buf);
         this.rtty = BufferUtil.readString(buf);
         this.value = buf.readLong();
      }

      public void readFromNBT(NBTTagCompound nbt, int index) {
         this.shorten_number = nbt.getBoolean("shorten_number" + index);
         this.active_digits = nbt.getLong("active_digits" + index);
         this.leading_zeroes = nbt.getBoolean("leading_zeroes" + index);
         this.active = nbt.getBoolean("active" + index);
         this.polling = nbt.getBoolean("polling" + index);
         this.label = nbt.getString("label" + index);
         this.rtty = nbt.getString("rtty" + index);
         this.value = nbt.getLong("value" + index);
      }

      public void writeToNBT(NBTTagCompound nbt, int index) {
         nbt.setBoolean("shorten_number" + index, this.shorten_number);
         nbt.setLong("active_digits" + index, this.active_digits);
         nbt.setBoolean("leading_zeroes" + index, this.leading_zeroes);
         nbt.setBoolean("active" + index, this.active);
         nbt.setBoolean("polling" + index, this.polling);
         nbt.setString("label" + index, this.label);
         nbt.setString("rtty" + index, this.rtty);
         nbt.setLong("value" + index, this.value);
      }
   }
}
