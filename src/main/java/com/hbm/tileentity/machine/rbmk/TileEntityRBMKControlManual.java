package com.hbm.tileentity.machine.rbmk;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.blocks.machine.rbmk.RBMKControl;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.ICopiable;
import com.hbm.inventory.container.ContainerRBMKControl;
import com.hbm.inventory.gui.GUIRBMKControl;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityRBMKControlManual extends TileEntityRBMKControl implements IControlReceiver, ICopiable, IRORInteractive {
   public TileEntityRBMKControlManual.RBMKColor color;
   public double startingLevel;

   @Override
   public String getName() {
      return "container.rbmkControl";
   }

   @Override
   public boolean isModerated() {
      return ((RBMKControl)this.getBlockType()).moderated;
   }

   @Override
   public void setTarget(double target) {
      this.targetLevel = target;
      this.startingLevel = this.level;
   }

   @Override
   public double getMult() {
      double surge = 0.0;
      if (this.targetLevel < this.startingLevel && Math.abs(this.level - this.targetLevel) > 0.01) {
         surge = Math.sin(Math.pow(1.0 - this.level, 15.0) * Math.PI) * (this.startingLevel - this.targetLevel) * RBMKDials.getSurgeMod(this.worldObj);
      }

      return this.level + surge;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("level")) {
         this.setTarget(data.getDouble("level"));
      }

      if (data.hasKey("color")) {
         int c = Math.abs(data.getInteger("color")) % TileEntityRBMKControlManual.RBMKColor.values().length;
         TileEntityRBMKControlManual.RBMKColor newCol = TileEntityRBMKControlManual.RBMKColor.values()[c];
         if (newCol == this.color) {
            this.color = null;
         } else {
            this.color = newCol;
         }
      }

      this.markDirty();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      if (nbt.hasKey("startingLevel")) {
         this.startingLevel = nbt.getDouble("startingLevel");
      }

      if (nbt.hasKey("color")) {
         this.color = TileEntityRBMKControlManual.RBMKColor.values()[nbt.getInteger("color")];
      } else {
         this.color = null;
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("startingLevel", this.startingLevel);
      nbt.setDouble("mult", this.getMult());
      if (this.color != null) {
         nbt.setInteger("color", this.color.ordinal());
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.startingLevel);
      if (this.color != null) {
         buf.writeInt(this.color.ordinal());
      } else {
         buf.writeInt(-1);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.startingLevel = buf.readDouble();
      int color = buf.readInt();
      this.color = TileEntityRBMKControlManual.RBMKColor.values()[MathHelper.clamp_int(color, 0, TileEntityRBMKControlManual.RBMKColor.values().length)];
      if (color == -1) {
         this.color = null;
      }
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.CONTROL;
   }

   @Override
   public NBTTagCompound getNBTForConsole() {
      NBTTagCompound data = super.getNBTForConsole();
      if (this.color != null) {
         data.setShort("color", (short)this.color.ordinal());
      } else {
         data.setShort("color", (short)-1);
      }

      return data;
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getColor(Context context, Arguments args) {
      return new Object[]{this.color.ordinal()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setColor(Context context, Arguments args) {
      int colorI = args.checkInteger(0);
      colorI = MathHelper.clamp_int(colorI, 0, 4);
      this.color = TileEntityRBMKControlManual.RBMKColor.values()[colorI];
      return new Object[]{true};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKControl(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKControl(player.inventory, this);
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound data = new NBTTagCompound();
      if (this.color != null) {
         data.setInteger("color", this.color.ordinal());
      }

      return data;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (nbt.hasKey("color")) {
         this.color = EnumUtil.grabEnumSafely(TileEntityRBMKControlManual.RBMKColor.class, nbt.getInteger("color"));
      } else {
         this.color = null;
      }

      this.markChanged();
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:extraction", "FUN:setrods!percent", "FUN:extendrods!percent"};
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setrods".equals(name) && params.length > 0) {
         int percent = IRORInteractive.parseInt(params[0], 0, 100);
         this.setTarget(percent / 100.0);
         this.markDirty();
         return null;
      } else if ("FUN:extendrods".equals(name) && params.length > 0) {
         int percent = IRORInteractive.parseInt(params[0], -100, 100);
         this.setTarget(MathHelper.clamp_double(this.targetLevel + percent / 100.0, 0.0, 1.0));
         this.markDirty();
         return null;
      } else {
         return null;
      }
   }

   public static enum RBMKColor {
      RED,
      YELLOW,
      GREEN,
      BLUE,
      PURPLE;
   }
}
