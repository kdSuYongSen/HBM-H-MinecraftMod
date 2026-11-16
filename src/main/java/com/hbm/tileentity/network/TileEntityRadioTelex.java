package com.hbm.tileentity.network;

import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRadioTelex;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRadioTelex extends TileEntityLoadedBase implements IControlReceiver, IGUIProvider, SimpleComponent, CompatHandler.OCComponent {
   public static final int lineWidth = 33;
   public String txChannel = "";
   public String rxChannel = "";
   public String[] txBuffer = new String[]{"", "", "", "", ""};
   public String[] rxBuffer = new String[]{"", "", "", "", ""};
   public int sendingLine = 0;
   public int sendingIndex = 0;
   public boolean isSending = false;
   public int sendingWait = 0;
   public int writingLine = 0;
   public boolean printAfterRx = false;
   public boolean deleteOnReceive = true;
   public char sendingChar = ' ';
   public static final char eol = '\n';
   public static final char eot = '\u0004';
   public static final char bell = '\u0007';
   public static final char print = '\f';
   public static final char pause = '\u0016';
   public static final char clear = '\u007f';
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.sendingChar = ' ';
         if (this.isSending && this.txChannel.isEmpty()) {
            this.isSending = false;
         }

         if (this.isSending) {
            if (this.sendingWait > 0) {
               this.sendingWait--;
            } else {
               String line = this.txBuffer[this.sendingLine];
               if (line.length() > this.sendingIndex) {
                  char c = line.charAt(this.sendingIndex);
                  this.sendingIndex++;
                  if (c == 22) {
                     this.sendingWait = 20;
                  } else {
                     RTTYSystem.broadcast(this.worldObj, this.txChannel, c);
                     this.sendingChar = c;
                  }
               } else if (this.sendingLine >= 4) {
                  this.isSending = false;
                  RTTYSystem.broadcast(this.worldObj, this.txChannel, '\u0004');
                  this.sendingLine = 0;
                  this.sendingIndex = 0;
               } else {
                  RTTYSystem.broadcast(this.worldObj, this.txChannel, '\n');
                  this.sendingLine++;
                  this.sendingIndex = 0;
               }
            }
         }

         if (!this.rxChannel.isEmpty()) {
            RTTYSystem.RTTYChannel chan = RTTYSystem.listen(this.worldObj, this.rxChannel);
            if (chan != null && chan.signal instanceof Character && chan.timeStamp > this.worldObj.getTotalWorldTime() - 2L && chan.timeStamp != -1L) {
               char c = (Character)chan.signal;
               if (this.deleteOnReceive) {
                  this.deleteOnReceive = false;

                  for (int i = 0; i < 5; i++) {
                     this.rxBuffer[i] = "";
                  }

                  this.writingLine = 0;
               }

               if (c == 4) {
                  if (this.printAfterRx) {
                     this.printAfterRx = false;
                     this.print();
                  }

                  this.deleteOnReceive = true;
               } else if (c == '\n') {
                  if (this.writingLine < 4) {
                     this.writingLine++;
                  }

                  this.markDirty();
               } else if (c == 7) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "random.orb", 2.0F, 0.5F);
               } else if (c == '\f') {
                  this.printAfterRx = true;
               } else if (c != 127) {
                  this.rxBuffer[this.writingLine] = this.rxBuffer[this.writingLine] + c;
                  this.markDirty();
               } else {
                  for (int i = 0; i < 5; i++) {
                     this.rxBuffer[i] = "";
                  }

                  this.writingLine = 0;
               }
            }
         }

         this.networkPackNT(16);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      for (int i = 0; i < 5; i++) {
         BufferUtil.writeString(buf, this.txBuffer[i]);
         BufferUtil.writeString(buf, this.rxBuffer[i]);
      }

      BufferUtil.writeString(buf, this.txChannel);
      BufferUtil.writeString(buf, this.rxChannel);
      buf.writeChar(this.sendingChar);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      for (int i = 0; i < 5; i++) {
         this.txBuffer[i] = BufferUtil.readString(buf);
         this.rxBuffer[i] = BufferUtil.readString(buf);
      }

      this.txChannel = BufferUtil.readString(buf);
      this.rxChannel = BufferUtil.readString(buf);
      this.sendingChar = buf.readChar();
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      for (int i = 0; i < 5; i++) {
         if (data.hasKey("tx" + i)) {
            this.txBuffer[i] = data.getString("tx" + i);
         }
      }

      String cmd = data.getString("cmd");
      if ("snd".equals(cmd) && !this.isSending) {
         this.isSending = true;
         this.sendingLine = 0;
         this.sendingIndex = 0;
      }

      if ("rxprt".equals(cmd)) {
         this.print();
      }

      if ("rxcls".equals(cmd)) {
         for (int ix = 0; ix < 5; ix++) {
            this.rxBuffer[ix] = "";
         }

         this.writingLine = 0;
      }

      if ("sve".equals(cmd)) {
         this.txChannel = data.getString("txChan");
         this.rxChannel = data.getString("rxChan");
         this.markDirty();
      }
   }

   public void print() {
      ItemStack stack = new ItemStack(Items.paper);
      List<String> text = new ArrayList<>();

      for (int i = 0; i < 5; i++) {
         if (!this.rxBuffer[i].isEmpty()) {
            text.add(this.rxBuffer[i]);
         }
      }

      ItemStackUtil.addTooltipToStack(stack, text.toArray(new String[0]));
      stack.setStackDisplayName("Message");
      this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, stack));
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 256.0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 5; i++) {
         this.txBuffer[i] = nbt.getString("tx" + i);
         this.rxBuffer[i] = nbt.getString("rx" + i);
      }

      this.txChannel = nbt.getString("txChan");
      this.rxChannel = nbt.getString("rxChan");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 5; i++) {
         nbt.setString("tx" + i, this.txBuffer[i]);
         nbt.setString("rx" + i, this.rxBuffer[i]);
      }

      nbt.setString("txChan", this.txChannel);
      nbt.setString("rxChan", this.rxChannel);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRadioTelex(this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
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
      return "ntm_telex";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getChannels(Context context, Arguments args) {
      return new Object[]{this.txChannel, this.rxChannel};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setChannels(Context context, Arguments args) {
      String[] old = new String[]{this.txChannel, this.rxChannel};
      this.rxChannel = args.checkString(0);
      this.txChannel = args.checkString(1);
      return new Object[]{old[0], old[1]};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSendingTexts(Context context, Arguments args) {
      return new Object[]{this.txBuffer[0], this.txBuffer[1], this.txBuffer[2], this.txBuffer[3], this.txBuffer[4]};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getReceivingText(Context context, Arguments args) {
      return new Object[]{this.rxBuffer[0], this.rxBuffer[1], this.rxBuffer[2], this.rxBuffer[3], this.rxBuffer[4]};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setSendingText(Context context, Arguments args) {
      for (int i = 0; i < 5; i++) {
         if (args.checkAny(i) != null && !args.checkString(i).isEmpty()) {
            if (args.checkString(i).length() > 33) {
               this.txBuffer[i] = args.checkString(i).substring(0, 33);
            } else {
               this.txBuffer[i] = args.checkString(i);
            }
         } else {
            this.txBuffer[i] = "";
         }
      }

      return new Object[]{true};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] printMessage(Context context, Arguments args) {
      this.print();
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] clearAll(Context context, Arguments args) {
      for (int i = 0; i < 5; i++) {
         this.rxBuffer[i] = "";
      }

      this.writingLine = 0;
      return new Object[0];
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] sendMessage(Context context, Arguments args) {
      if (!this.isSending) {
         this.isSending = true;
         this.sendingLine = 0;
         this.sendingIndex = 0;
         return new Object[]{true};
      } else {
         return new Object[]{false};
      }
   }
}
