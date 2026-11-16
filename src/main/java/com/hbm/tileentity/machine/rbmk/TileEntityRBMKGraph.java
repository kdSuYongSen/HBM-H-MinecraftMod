package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRBMKGraph;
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
public class TileEntityRBMKGraph extends TileEntityLoadedBase implements IGUIProvider, IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public TileEntityRBMKGraph.GraphUnit[] graphs = new TileEntityRBMKGraph.GraphUnit[2];

   public TileEntityRBMKGraph() {
      for (int i = 0; i < 2; i++) {
         this.graphs[i] = new TileEntityRBMKGraph.GraphUnit(i);
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() % 10L == 0L) {
            for (int i = 0; i < 2; i++) {
               this.graphs[i].update();
            }
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (int i = 0; i < 2; i++) {
         this.graphs[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (int i = 0; i < 2; i++) {
         this.graphs[i].deserialize(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 2; i++) {
         this.graphs[i].readFromNBT(nbt, i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 2; i++) {
         this.graphs[i].writeToNBT(nbt, i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRBMKGraph(this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 225.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      int active = data.getByte("active");
      int polling = data.getByte("polling");

      for (int i = 0; i < 2; i++) {
         this.graphs[i].active = (active & 1 << i) != 0;
         this.graphs[i].polling = (polling & 1 << i) != 0;
      }

      for (int i = 0; i < 2; i++) {
         TileEntityRBMKGraph.GraphUnit graph = this.graphs[i];
         graph.label = data.getString("label" + i);
         graph.rtty = data.getString("rtty" + i);
         if (data.hasKey("min" + i)) {
            graph.min = data.getLong("min" + i);
            graph.minBound = true;
         } else {
            graph.minBound = false;
         }

         if (data.hasKey("max" + i)) {
            graph.max = data.getLong("max" + i);
            graph.maxBound = true;
         } else {
            graph.maxBound = false;
         }

         if (graph.max < graph.min) {
            long temp = graph.max;
            graph.max = graph.min;
            graph.min = temp;
         }
      }

      this.markChanged();
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_graph";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGraphInfo(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         LinkedHashMap<String, Object> map = new LinkedHashMap<>();
         map.put("active", this.graphs[idx].active);
         map.put("polling", this.graphs[idx].polling);
         map.put("label", this.graphs[idx].label);
         map.put("channel", this.graphs[idx].rtty);
         map.put("values", this.graphs[idx].values);
         return new Object[]{map};
      } else {
         return new Object[]{null, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGraphMin(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         long min = Long.MAX_VALUE;

         for (long v : this.graphs[idx].values) {
            if (v < min) {
               min = v;
            }
         }

         return new Object[]{min == Long.MAX_VALUE ? 0L : min};
      } else {
         return new Object[]{0L, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGraphMax(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         long max = Long.MIN_VALUE;

         for (long v : this.graphs[idx].values) {
            if (v > max) {
               max = v;
            }
         }

         return new Object[]{max == Long.MIN_VALUE ? 0L : max};
      } else {
         return new Object[]{0L, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGraphAvg(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         long sum = 0L;
         int count = 0;

         for (long v : this.graphs[idx].values) {
            sum += v;
            count++;
         }

         return new Object[]{count > 0 ? (double)sum / count : 0.0};
      } else {
         return new Object[]{0.0, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setGraphActive(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.graphs[idx].active = args.checkBoolean(1);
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
   public Object[] setGraphPolling(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.graphs[idx].polling = args.checkBoolean(1);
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
   public Object[] setGraphLabel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.graphs[idx].label = args.checkString(1);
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
   public Object[] setGraphChannel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.graphs[idx].rtty = args.checkString(1);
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
   public Object[] pushGraphValue(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         long val = args.checkInteger(1);
         this.graphs[idx].pushValue(val);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   public class GraphUnit {
      public boolean polling;
      public String label = "";
      public String rtty = "";
      public long[] values = new long[30];
      public boolean active;
      public long min;
      public boolean minBound = false;
      public long max;
      public boolean maxBound = false;

      public GraphUnit(int initialIndex) {
         this.label = "Graph " + (initialIndex + 1);
      }

      public void update() {
         if (this.active) {
            if (this.rtty != null && !this.rtty.isEmpty()) {
               RTTYSystem.RTTYChannel chan = RTTYSystem.listen(TileEntityRBMKGraph.this.worldObj, this.rtty);
               long sigVal = 0L;
               if (chan != null && chan.timeStamp < TileEntityRBMKGraph.this.worldObj.getTotalWorldTime() - 1L) {
                  chan = null;
               }

               if (chan != null && chan.signal != null) {
                  try {
                     sigVal = Long.parseLong(chan.signal.toString());
                  } catch (Exception var5) {
                  }

                  this.pushValue(sigVal);
               } else if (this.polling) {
                  this.pushValue(0L);
               }
            }
         }
      }

      public void pushValue(long value) {
         for (int i = 1; i < this.values.length; i++) {
            this.values[i - 1] = this.values[i];
         }

         this.values[this.values.length - 1] = value;
      }

      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.active);
         buf.writeBoolean(this.polling);
         BufferUtil.writeString(buf, this.label);
         BufferUtil.writeString(buf, this.rtty);
         buf.writeBoolean(this.minBound);
         if (this.minBound) {
            buf.writeLong(this.min);
         }

         buf.writeBoolean(this.maxBound);
         if (this.maxBound) {
            buf.writeLong(this.max);
         }

         if (this.active) {
            for (int i = 0; i < this.values.length; i++) {
               buf.writeLong(this.values[i]);
            }
         }
      }

      public void deserialize(ByteBuf buf) {
         this.active = buf.readBoolean();
         this.polling = buf.readBoolean();
         this.label = BufferUtil.readString(buf);
         this.rtty = BufferUtil.readString(buf);
         this.minBound = buf.readBoolean();
         if (this.minBound) {
            this.min = buf.readLong();
         }

         this.maxBound = buf.readBoolean();
         if (this.maxBound) {
            this.max = buf.readLong();
         }

         if (this.active) {
            for (int i = 0; i < this.values.length; i++) {
               this.values[i] = buf.readLong();
            }
         }
      }

      public void readFromNBT(NBTTagCompound nbt, int index) {
         this.active = nbt.getBoolean("active" + index);
         this.polling = nbt.getBoolean("polling" + index);
         this.label = nbt.getString("label" + index);
         this.rtty = nbt.getString("rtty" + index);
         this.minBound = nbt.getBoolean("minBound" + index);
         this.min = nbt.getLong("min" + index);
         this.maxBound = nbt.getBoolean("maxBound" + index);
         this.max = nbt.getLong("max" + index);

         for (int i = 0; i < this.values.length; i++) {
            this.values[i] = nbt.getLong("value" + index + "_" + i);
         }
      }

      public void writeToNBT(NBTTagCompound nbt, int index) {
         nbt.setBoolean("active" + index, this.active);
         nbt.setBoolean("polling" + index, this.polling);
         nbt.setString("label" + index, this.label);
         nbt.setString("rtty" + index, this.rtty);
         nbt.setBoolean("minBound" + index, this.minBound);
         nbt.setLong("min" + index, this.min);
         nbt.setBoolean("maxBound" + index, this.maxBound);
         nbt.setLong("max" + index, this.max);

         for (int i = 0; i < this.values.length; i++) {
            nbt.setLong("value" + index + "_" + i, this.values[i]);
         }
      }
   }
}
