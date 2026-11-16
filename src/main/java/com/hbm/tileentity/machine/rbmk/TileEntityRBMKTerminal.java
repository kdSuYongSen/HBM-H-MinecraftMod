package com.hbm.tileentity.machine.rbmk;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRBMKTerminal;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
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
public class TileEntityRBMKTerminal
   extends TileEntityLoadedBase
   implements IGUIProvider,
   IControlReceiver,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORInteractive {
   public String[] history = new String[17];
   public String channel = "";
   public String repeatCmd = "";
   public boolean doesRepeat = false;
   public boolean ocMode = false;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.ocMode) {
            this.networkPackNT(10);
            return;
         }

         if (!this.channel.isEmpty() && !this.repeatCmd.isEmpty()) {
            RTTYSystem.broadcast(this.worldObj, this.channel, this.repeatCmd + "");
         }

         this.networkPackNT(50);
      }
   }

   public void eval(String cmd) {
      if (cmd != null) {
         if (this.ocMode) {
            this.push(cmd);
            this.markChanged();
         } else {
            this.push(cmd);
            if (!cmd.isEmpty()) {
               if (cmd.startsWith("chan ")) {
                  this.channel = cmd.substring(5);
                  this.push("Set channel to " + (this.channel.isEmpty() ? "<none>" : this.channel));
                  this.markChanged();
               } else if (cmd.equals("chan")) {
                  this.channel = "";
                  this.push("Set channel to <none>");
                  this.markChanged();
               } else if (cmd.startsWith("start ")) {
                  this.repeatCmd = cmd.substring(6);
                  this.push("Repeating signal on " + this.channel);
                  this.markChanged();
               } else if (cmd.equals("stop")) {
                  this.repeatCmd = "";
                  this.push("Stopping repeat signal");
                  this.markChanged();
               } else if (cmd.startsWith("send ")) {
                  if (this.channel.isEmpty()) {
                     this.push("Cannot send - no channel set");
                  } else {
                     RTTYSystem.broadcast(this.worldObj, this.channel, cmd.substring(5));
                     this.push("Sent signal on " + this.channel);
                  }
               } else if (cmd.equals("horse")) {
                  this.push("Horse.");
               } else if (cmd.equals("selfdestruct")) {
                  this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
                  ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 5.0F, null);
                  vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 50.0F).setupPiercing(5.0F, 0.5F));
                  vnt.setPlayerProcessor(new PlayerProcessorStandard());
                  vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
                  vnt.explode();
               } else if (!cmd.equals("clear")) {
                  this.push("Unrecognized command!");
               } else {
                  for (int i = 0; i < this.history.length; i++) {
                     this.history[i] = "";
                  }
               }
            }
         }
      }
   }

   public void push(String msg) {
      for (int i = this.history.length - 2; i > 0; i--) {
         this.history[i] = this.history[i - 1];
      }

      this.history[0] = msg;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(!this.repeatCmd.isEmpty());

      for (int i = 0; i < this.history.length; i++) {
         BufferUtil.writeString(buf, this.history[i]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.doesRepeat = buf.readBoolean();

      for (int i = 0; i < this.history.length; i++) {
         this.history[i] = BufferUtil.readString(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.channel = nbt.getString("channel");
      if (this.channel != null && this.channel.equals(" ")) {
         this.channel = "";
      }

      this.repeatCmd = nbt.getString("repeatCmd");
      if (this.repeatCmd != null && this.repeatCmd.equals(" ")) {
         this.repeatCmd = "";
      }

      this.ocMode = nbt.getBoolean("ocMode");

      for (int i = 0; i < this.history.length; i++) {
         this.history[i] = nbt.getString("history" + i);
         if (this.history[i] != null && this.history[i].equals(" ")) {
            this.history[i] = "";
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setString("channel", this.channel.isEmpty() ? " " : this.channel);
      nbt.setString("repeatCmd", this.repeatCmd.isEmpty() ? " " : this.repeatCmd);
      nbt.setBoolean("ocMode", this.ocMode);

      for (int i = 0; i < this.history.length; i++) {
         nbt.setString("history" + i, this.history[i] != null && !this.history[i].isEmpty() ? this.history[i] : " ");
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 225.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("cmd")) {
         this.eval(data.getString("cmd"));
         this.markChanged();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRBMKTerminal(this);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_terminal";
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] enableOCMode(Context context, Arguments args) {
      this.ocMode = args.checkBoolean(0);
      if (this.ocMode) {
         for (int i = 0; i < this.history.length; i++) {
            this.history[i] = "";
         }

         this.push("OC MODE ENABLED");
         this.push("Terminal ready.");
      }

      this.markDirty();
      return new Object[]{true};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isOCMode(Context context, Arguments args) {
      return new Object[]{this.ocMode};
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] write(Context context, Arguments args) {
      if (!this.ocMode) {
         return new Object[]{false, "OC mode not enabled"};
      } else {
         this.push(args.checkString(0));
         return new Object[]{true};
      }
   }

   @Callback(
      direct = true,
      limit = 3
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] writeln(Context context, Arguments args) {
      if (!this.ocMode) {
         return new Object[]{false, "OC mode not enabled"};
      } else {
         this.push(args.checkString(0));
         return new Object[]{true};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] readInput(Context context, Arguments args) {
      return !this.ocMode ? new Object[]{"", "OC mode not enabled"} : new Object[]{this.history[0] != null ? this.history[0] : ""};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getAllHistory(Context context, Arguments args) {
      if (!this.ocMode) {
         return new Object[]{null, "OC mode not enabled"};
      } else {
         String[] copy = new String[this.history.length];

         for (int i = 0; i < this.history.length; i++) {
            copy[i] = this.history[i] != null ? this.history[i] : "";
         }

         return new Object[]{copy};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] clearScreen(Context context, Arguments args) {
      if (!this.ocMode) {
         return new Object[]{false, "OC mode not enabled"};
      } else {
         for (int i = 0; i < this.history.length; i++) {
            this.history[i] = "";
         }

         this.markDirty();
         return new Object[]{true};
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"FUN:clear", "FUN:write!text", "FUN:set<line#>!text", "FUN:submit!command"};
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if (!"FUN:clear".equals(name)) {
         String allParams = String.join(" ", params);
         if ("FUN:write".equals(name)) {
            this.push(allParams);
            this.markChanged();
            return null;
         } else if (name.startsWith("FUN:set")) {
            int line = IRORInteractive.parseInt(name.substring("FUN:".length() + 3), 1, 17) - 1;
            this.history[line] = allParams;
            this.markChanged();
            return null;
         } else if ("FUN:submit".equals(name)) {
            this.eval(allParams);
            return null;
         } else {
            return null;
         }
      } else {
         for (int i = 0; i < this.history.length; i++) {
            this.history[i] = "";
         }

         this.markChanged();
         return null;
      }
   }
}
