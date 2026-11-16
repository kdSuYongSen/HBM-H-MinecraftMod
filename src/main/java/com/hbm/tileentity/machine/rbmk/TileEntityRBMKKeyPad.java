package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRBMKKeyPad;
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
public class TileEntityRBMKKeyPad extends TileEntityLoadedBase implements IGUIProvider, IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public TileEntityRBMKKeyPad.KeyUnit[] keys = new TileEntityRBMKKeyPad.KeyUnit[4];

   public TileEntityRBMKKeyPad() {
      for (int i = 0; i < 4; i++) {
         this.keys[i] = new TileEntityRBMKKeyPad.KeyUnit(i);
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 4; i++) {
            this.keys[i].update();
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (int i = 0; i < 4; i++) {
         this.keys[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (int i = 0; i < 4; i++) {
         this.keys[i].deserialize(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 4; i++) {
         this.keys[i].readFromNBT(nbt, i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 4; i++) {
         this.keys[i].writeToNBT(nbt, i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRBMKKeyPad(this);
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
         this.keys[i].active = (active & 1 << i) != 0;
         this.keys[i].polling = (polling & 1 << i) != 0;
      }

      for (int i = 0; i < 4; i++) {
         TileEntityRBMKKeyPad.KeyUnit key = this.keys[i];
         key.color = MathHelper.clamp_int(data.getInteger("color" + i), 0, 16777215);
         key.label = data.getString("label" + i);
         key.rtty = data.getString("rtty" + i);
         key.command = data.getString("cmd" + i);
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_keypad";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getKeyInfo(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         LinkedHashMap<String, Object> map = new LinkedHashMap<>();
         map.put("active", this.keys[idx].active);
         map.put("polling", this.keys[idx].polling);
         map.put("pressed", this.keys[idx].isPressed);
         map.put("color", this.keys[idx].color);
         map.put("label", this.keys[idx].label);
         map.put("channel", this.keys[idx].rtty);
         map.put("command", this.keys[idx].command);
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
   public Object[] setKeyActive(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.keys[idx].active = args.checkBoolean(1);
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
   public Object[] setKeyPolling(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.keys[idx].polling = args.checkBoolean(1);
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
   public Object[] setKeyColor(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.keys[idx].color = MathHelper.clamp_int(args.checkInteger(1), 0, 16777215);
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
   public Object[] setKeyLabel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.keys[idx].label = args.checkString(1);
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
   public Object[] setKeyChannel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.keys[idx].rtty = args.checkString(1);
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
   public Object[] setKeyCommand(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 4) {
         this.keys[idx].command = args.checkString(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-4)"};
      }
   }

   @Callback(
      direct = true,
      limit = 1
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] pressKey(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx < 0 || idx >= 4) {
         return new Object[]{false, "Invalid index (1-4)"};
      } else if (!this.keys[idx].active) {
         return new Object[]{false, "Key is not active"};
      } else {
         this.keys[idx].click();
         this.markDirty();
         return new Object[]{true};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getKeyPressed(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      return idx >= 0 && idx < 4 ? new Object[]{this.keys[idx].isPressed} : new Object[]{false, "Invalid index (1-4)"};
   }

   public class KeyUnit {
      public boolean polling;
      public boolean isPressed;
      public int color;
      public String label = "";
      public String rtty = "";
      public String command = "";
      public boolean active;
      public int clickTimer;

      public KeyUnit(int initialIndex) {
         if (initialIndex == 0) {
            this.color = 16711680;
         }

         if (initialIndex == 1) {
            this.color = 16776960;
         }

         if (initialIndex == 2) {
            this.color = 33023;
         }

         if (initialIndex == 3) {
            this.color = 65280;
         }

         this.label = "Button " + (initialIndex + 1);
      }

      public void click() {
         if (this.active) {
            if (!this.polling) {
               if (this.canSend()) {
                  RTTYSystem.broadcast(TileEntityRBMKKeyPad.this.worldObj, this.rtty, this.command);
               }

               this.isPressed = true;
               this.clickTimer = 7;
            } else {
               this.isPressed = !this.isPressed;
               TileEntityRBMKKeyPad.this.markDirty();
            }

            TileEntityRBMKKeyPad.this.worldObj
               .playSoundEffect(
                  TileEntityRBMKKeyPad.this.xCoord + 0.5,
                  TileEntityRBMKKeyPad.this.yCoord + 0.5,
                  TileEntityRBMKKeyPad.this.zCoord + 0.5,
                  "random.click",
                  1.0F,
                  this.isPressed ? 1.0F : 0.75F
               );
         }
      }

      public void update() {
         if (this.active) {
            if (this.polling && this.isPressed && this.canSend()) {
               RTTYSystem.broadcast(TileEntityRBMKKeyPad.this.worldObj, this.rtty, this.command);
            }

            if (!this.polling && this.isPressed && this.clickTimer-- <= 0) {
               this.isPressed = false;
            }
         }
      }

      public boolean canSend() {
         return this.rtty != null && !this.rtty.isEmpty() && this.command != null && !this.command.isEmpty();
      }

      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.active);
         buf.writeBoolean(this.polling);
         buf.writeBoolean(this.isPressed);
         buf.writeInt(this.color);
         BufferUtil.writeString(buf, this.label);
         BufferUtil.writeString(buf, this.rtty);
         BufferUtil.writeString(buf, this.command);
      }

      public void deserialize(ByteBuf buf) {
         this.active = buf.readBoolean();
         this.polling = buf.readBoolean();
         this.isPressed = buf.readBoolean();
         this.color = buf.readInt();
         this.label = BufferUtil.readString(buf);
         this.rtty = BufferUtil.readString(buf);
         this.command = BufferUtil.readString(buf);
      }

      public void readFromNBT(NBTTagCompound nbt, int index) {
         this.active = nbt.getBoolean("active" + index);
         this.polling = nbt.getBoolean("polling" + index);
         this.isPressed = nbt.getBoolean("isPressed" + index);
         this.color = nbt.getInteger("color" + index);
         this.label = nbt.getString("label" + index);
         this.rtty = nbt.getString("rtty" + index);
         this.command = nbt.getString("command" + index);
      }

      public void writeToNBT(NBTTagCompound nbt, int index) {
         nbt.setBoolean("active" + index, this.active);
         nbt.setBoolean("polling" + index, this.polling);
         nbt.setBoolean("isPressed" + index, this.isPressed);
         nbt.setInteger("color" + index, this.color);
         nbt.setString("label" + index, this.label);
         nbt.setString("rtty" + index, this.rtty);
         nbt.setString("command" + index, this.command);
      }
   }
}
