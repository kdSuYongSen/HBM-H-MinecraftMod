package com.hbm.tileentity.machine;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteBase;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.tileentity.TileEntityTickingBase;
import com.hbm.tileentity.network.RTTYSystem;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent.Serializer;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineSatLink extends TileEntityTickingBase implements IRORValueProvider, IRORInteractive, SimpleComponent, CompatHandler.OCComponent {
   public boolean connected;
   public int freq;
   public float rot = 0.0F;
   public float prevRot = 0.0F;
   public float lift = -85.0F;
   public float prevLift = -85.0F;
   public static final float SPEED = 0.25F;
   public static final float ACTIVE_ROT = -15.0F;
   public static final float ACTIVE_LIFT = -45.0F;
   public static final float INACTIVE_ROT = 0.0F;
   public static final float INACTIVE_LIFT = -85.0F;
   public IChatComponent[] info = new IChatComponent[0];
   AxisAlignedBB bb = null;

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.connected = false;
         if (this.worldObj.getHeightValue(this.xCoord, this.zCoord) <= this.yCoord) {
            SatelliteSavedData dat = SatelliteSavedData.getData(this.worldObj);
            this.connected = dat.isFreqTaken(this.freq);
         }

         this.updateInfo(this.connected);
         this.networkPackNT(150);
      } else {
         this.prevRot = this.rot;
         this.prevLift = this.lift;
         float targetR = this.connected ? -15.0F : 0.0F;
         float targetL = this.connected ? -45.0F : -85.0F;
         if (Math.abs(this.rot - targetR) <= 0.25F) {
            this.rot = targetR;
         } else if (this.rot < targetR) {
            this.rot += 0.25F;
         } else if (this.rot > targetR) {
            this.rot -= 0.25F;
         }

         if (Math.abs(this.lift - targetL) <= 0.25F) {
            this.lift = targetL;
         } else if (this.lift < targetL) {
            this.lift += 0.25F;
         } else if (this.lift > targetL) {
            this.lift -= 0.25F;
         }
      }
   }

   protected void updateInfo(boolean canConnect) {
      if (!canConnect) {
         if (this.info.length > 0) {
            this.info = new IChatComponent[0];
         }
      } else {
         SatelliteSavedData dat = SatelliteSavedData.getData(this.worldObj);
         SatelliteBase sat = dat.getSatFromFreq(this.freq);
         if (sat != null) {
            this.info = sat.getInfo(this.worldObj);
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.connected);
      buf.writeInt(this.freq);
      buf.writeInt(this.info.length);

      for (int i = 0; i < this.info.length; i++) {
         ByteBufUtils.writeUTF8String(buf, Serializer.func_150696_a(this.info[i]));
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.connected = buf.readBoolean();
      this.freq = buf.readInt();
      int length = buf.readInt();
      if (this.info.length != length) {
         this.info = new IChatComponent[length];
      }

      for (int i = 0; i < this.info.length; i++) {
         this.info[i] = Serializer.func_150699_a(ByteBufUtils.readUTF8String(buf));
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.freq = nbt.getInteger("freq");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("freq", this.freq);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 10, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:connected", "VAL:freq", "VAL:rx", "VAL:type", "FUN:setfreq!freq", "FUN:tx!payload", "FUN:txrx!return freq:payload"};
   }

   @Override
   public String provideRORValue(String name) {
      if (name.equals("VAL:connected")) {
         return this.connected ? "TRUE" : "FALSE";
      } else if (name.equals("VAL:freq")) {
         return "" + this.freq;
      } else if (name.equals("VAL:type")) {
         SatelliteSavedData dat = SatelliteSavedData.getData(this.worldObj);
         SatelliteBase sat = dat.getSatFromFreq(this.freq);
         return sat != null ? sat.getType() : "";
      } else if (name.equals("VAL:rx")) {
         SatelliteSavedData dat = SatelliteSavedData.getData(this.worldObj);
         SatelliteBase sat = dat.getSatFromFreq(this.freq);
         return sat != null ? sat.tx : "";
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if (name.equals("FUN:setfreq") && params.length == 1) {
         this.freq = IRORInteractive.parseInt(params[0], 0, 100000);
         this.markChanged();
      }

      if (name.equals("FUN:tx") && params.length > 0) {
         SatelliteSavedData dat = SatelliteSavedData.getData(this.worldObj);
         SatelliteBase sat = dat.getSatFromFreq(this.freq);
         String[] cmd = String.join(":", params).split(" ");
         if (sat != null) {
            sat.onCommand(this.worldObj, cmd);
            dat.markDirty();
         }

         SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "RADIO_WAVES", 300);
         this.markChanged();
      }

      if (name.equals("FUN:txrx") && params.length > 1) {
         SatelliteSavedData dat = SatelliteSavedData.getData(this.worldObj);
         SatelliteBase sat = dat.getSatFromFreq(this.freq);
         String[] args = new String[params.length - 1];
         System.arraycopy(params, 1, args, 0, args.length);
         String[] cmd = String.join(":", args).split(" ");
         if (sat != null) {
            sat.onCommand(this.worldObj, cmd);
            RTTYSystem.broadcast(this.worldObj, params[0], sat.tx);
            dat.markDirty();
         }

         SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "RADIO_WAVES", 300);
         this.markChanged();
      }

      return null;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_satlink";
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Returns connection state"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isConnected(Context context, Arguments args) {
      return new Object[]{this.connected};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(freq: number) -- Sets satellite frequency"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setFreq(Context context, Arguments args) {
      this.freq = args.checkInteger(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():number -- Gets satellite frequency"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFreq(Context context, Arguments args) {
      return new Object[]{this.freq};
   }

   @Callback(
      direct = true,
      doc = "function():string -- Gets satellite type"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return new Object[]{this.provideRORValue("VAL:type")};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(command: string) -- Transmits a command to the satellite"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] send(Context context, Arguments args) {
      this.runRORFunction("FUN:tx", new String[]{args.checkString(0)});
      return new Object[0];
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function():string -- Gets received command from the satellite"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] read(Context context, Arguments args) {
      return new Object[]{this.provideRORValue("VAL:rx")};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"isConnected", "setFreq", "getFreq", "getType", "send", "read"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "isConnected":
            return this.isConnected(context, args);
         case "setFreq":
            return this.setFreq(context, args);
         case "getFreq":
            return this.getFreq(context, args);
         case "getType":
            return this.getType(context, args);
         case "send":
            return this.send(context, args);
         case "read":
            return this.read(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
