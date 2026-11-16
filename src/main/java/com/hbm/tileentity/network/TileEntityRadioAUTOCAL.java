package com.hbm.tileentity.network;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRadioAUTOCAL;
import com.hbm.module.IParse;
import com.hbm.module.ParseMSES1Ext1;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityTickingBase;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRadioAUTOCAL extends TileEntityTickingBase implements IControlReceiver, IGUIProvider, SimpleComponent, CompatHandler.OCComponent {
   public boolean isOn = false;
   public boolean ignoreError = false;
   public boolean autoReboot = false;
   public String[] script = new String[0];
   public IParse msesv1ext = new ParseMSES1Ext1();
   public IParse.ParseContext ctx;
   public String[] history = new String[]{"", "", "", "", "", ""};
   AxisAlignedBB bb = null;

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() % 60L == 0L) {
            this.markChanged();
         }

         if (this.ctx == null) {
            this.ctx = new IParse.ParseContext(this.worldObj);
         }

         if (this.ctx.world != this.worldObj) {
            this.ctx.world = this.worldObj;
         }

         if (!this.isOn && this.autoReboot) {
            this.isOn = true;
         }

         if (this.isOn) {
            int emergencyBrake = 100;

            for (int i = 0; i < this.ctx.clockSpeed && emergencyBrake > 0; i++) {
               emergencyBrake--;
               if (this.ctx.current == this.script.length) {
                  this.stop("Program has terminated");
                  break;
               }

               if (this.ctx.current < 0 || this.ctx.current >= this.script.length) {
                  this.stop("Program index is out of bounds");
                  break;
               }

               try {
                  int index = this.ctx.current++;
                  String line = this.script[index];
                  IParse.EnumStatementReturn ret = this.msesv1ext.eval(this.ctx, line);
                  if (ret != IParse.EnumStatementReturn.SKIP) {
                     this.pushMsg(index + ": " + line);
                  }

                  this.history[0] = "Buffer: " + this.ctx.readBuffer();
                  if (ret == IParse.EnumStatementReturn.END_TICK) {
                     break;
                  }

                  if (ret == IParse.EnumStatementReturn.SHUTDOWN) {
                     this.stop("Program requested shutdown");
                  }

                  if (!this.ignoreError) {
                     if (ret == IParse.EnumStatementReturn.UNRECOGNIZED_COMMAND) {
                        this.stop("Unrecognized command");
                     }

                     if (ret == IParse.EnumStatementReturn.PARAMETER_MISSING) {
                        this.stop("Parameter missing");
                     }

                     if (ret == IParse.EnumStatementReturn.PARAMETER_OOB) {
                        this.stop("Parameter out of bounds");
                     }

                     if (ret == IParse.EnumStatementReturn.PARAMETER_PARSE_ERROR) {
                        this.stop("Error parsing parameter");
                     }

                     if (ret == IParse.EnumStatementReturn.NO_DESTINATION) {
                        this.stop("Missing JMP destination");
                     }

                     if (ret == IParse.EnumStatementReturn.ARITHMETIC_EXCEPTION) {
                        this.stop("Arithmetic error");
                     }

                     if (ret == IParse.EnumStatementReturn.BUFFER_EMPTY) {
                        this.stop("Buffer empty");
                     }

                     if (ret == IParse.EnumStatementReturn.UNDEFINED) {
                        this.stop("Undefined behavior");
                     }

                     if (ret == IParse.EnumStatementReturn.STACK_EXCEEDED) {
                        this.stop("Stack exceeded capacity");
                     }
                  } else if (ret.error) {
                     this.ctx.variables.setString("last_error", ret.name().toLowerCase(Locale.US));
                  }

                  if (ret == IParse.EnumStatementReturn.SKIP) {
                     i--;
                  }
               } catch (Exception var6) {
                  this.stop("Evaluation unsuccessful");
               }
            }
         }

         this.networkPackNT(15);
      }
   }

   public void pushMsg(String msg) {
      for (int i = 2; i < this.history.length; i++) {
         this.history[i - 1] = this.history[i];
      }

      this.history[this.history.length - 1] = msg;
   }

   public void stop(String reason) {
      this.isOn = false;
      this.ctx.turnOff();
      this.pushMsg(reason);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.ignoreError);
      buf.writeBoolean(this.autoReboot);

      for (int i = 0; i < this.history.length; i++) {
         BufferUtil.writeString(buf, this.history[i]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isOn = buf.readBoolean();
      this.ignoreError = buf.readBoolean();
      this.autoReboot = buf.readBoolean();

      for (int i = 0; i < this.history.length; i++) {
         this.history[i] = BufferUtil.readString(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isOn = nbt.getBoolean("isOn");
      this.ignoreError = nbt.getBoolean("ignoreError");
      this.autoReboot = nbt.getBoolean("autoReboot");
      NBTTagList lineList = nbt.getTagList("script", 8);
      this.script = new String[lineList.tagList.size()];

      for (int i = 0; i < this.script.length; i++) {
         this.script[i] = lineList.getStringTagAt(i);
      }

      this.ctx = new IParse.ParseContext(null);
      this.ctx.readFromNBT(nbt, this.script, this.msesv1ext);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("isOn", this.isOn);
      nbt.setBoolean("ignoreError", this.ignoreError);
      nbt.setBoolean("autoReboot", this.autoReboot);
      NBTTagList lineList = new NBTTagList();

      for (String line : this.script) {
         lineList.appendTag(new NBTTagString(line));
      }

      nbt.setTag("script", lineList);
      this.ctx.writeToNBT(nbt);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRadioAUTOCAL(this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5) <= 225.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("on")) {
         if (this.isOn) {
            this.stop("User requested shutdown");
         } else {
            this.isOn = true;
         }
      }

      if (data.hasKey("ignore")) {
         this.ignoreError = !this.ignoreError;
      }

      if (data.hasKey("auto")) {
         this.autoReboot = !this.autoReboot;
      }

      if (data.hasKey("payload")) {
         this.ctx.jmp.clear();
         this.script = data.getString("payload").split("\n");

         for (int i = 0; i < this.script.length; i++) {
            this.script[i] = this.script[i].trim();
            this.msesv1ext.generateJumpPoints(this.ctx, this.script[i], i);
         }

         if (this.isOn) {
            this.stop("Script has changed");
         }
      }

      this.markChanged();
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 2, this.zCoord + 1);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "radio_autocal";
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(buffer: string):boolean -- Changes buffer. This can allow for inter-computer communication. Returns false if buffer was truncated"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setBuffer(Context context, Arguments args) {
      return this.ctx != null ? new Object[]{this.ctx.writeBuffer(args.checkString(0))} : new Object[0];
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function():string -- Reads current buffer"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getBuffer(Context context, Arguments args) {
      return this.ctx == null ? new Object[]{""} : new Object[]{this.ctx.readBuffer()};
   }

   @Callback(
      direct = true,
      limit = 1,
      doc = "function(script: string) -- Changes the script"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setScript(Context context, Arguments args) {
      String data = args.checkString(0);
      this.ctx.jmp.clear();
      this.script = data.split("\n");

      for (int i = 0; i < this.script.length; i++) {
         this.script[i] = this.script[i].trim();
         this.msesv1ext.generateJumpPoints(this.ctx, this.script[i], i);
      }

      if (this.isOn) {
         this.stop("Script has changed");
      }

      return new Object[0];
   }

   @Callback(
      direct = true,
      limit = 1,
      doc = "function():string -- Returns current script"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getScript(Context context, Arguments args) {
      String joinedScript = "";

      for (int i = 0; i < this.script.length; i++) {
         joinedScript = joinedScript + this.script[i] + "\n";
      }

      return new Object[]{joinedScript};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(state: boolean) -- Turns on or off the machine"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setState(Context context, Arguments args) {
      boolean state = args.checkBoolean(0);
      if (state) {
         this.isOn = true;
      } else {
         this.stop("User requested shutdown");
      }

      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Whenever the machine is currently on"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getState(Context context, Arguments args) {
      return new Object[]{this.isOn};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(ignore: boolean) -- Makes the machine ignore errors"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setIgnoreError(Context context, Arguments args) {
      this.ignoreError = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Whenever the machine is currently ignoring errors"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getIgnoreError(Context context, Arguments args) {
      return new Object[]{this.ignoreError};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(auto: boolean) -- Makes the machine automatically reboot"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setAutoReboot(Context context, Arguments args) {
      this.autoReboot = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Whenever the machine automatically reboots"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getAutoReboot(Context context, Arguments args) {
      return new Object[]{this.autoReboot};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(index: number):string -- Returns a line in history"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHistory(Context context, Arguments args) {
      int index = args.checkInteger(0);
      return index >= 0 && index < this.history.length ? new Object[]{this.history[index]} : new Object[0];
   }
}
