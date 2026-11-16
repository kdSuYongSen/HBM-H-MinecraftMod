package com.hbm.tileentity.machine.rbmk;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.ICopiable;
import com.hbm.inventory.container.ContainerRBMKControlAuto;
import com.hbm.inventory.gui.GUIRBMKControlAuto;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityRBMKControlAuto extends TileEntityRBMKControl implements IControlReceiver, ICopiable {
   public TileEntityRBMKControlAuto.RBMKFunction function = TileEntityRBMKControlAuto.RBMKFunction.LINEAR;
   public double levelLower;
   public double levelUpper;
   public double heatLower;
   public double heatUpper;

   @Override
   public String getName() {
      return "container.rbmkControlAuto";
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         double fauxLevel = 0.0;
         double lowerBound = Math.min(this.heatLower, this.heatUpper);
         double upperBound = Math.max(this.heatLower, this.heatUpper);
         if (this.heat < lowerBound) {
            fauxLevel = this.levelLower;
         } else if (this.heat > upperBound) {
            fauxLevel = this.levelUpper;
         } else {
            switch (this.function) {
               case LINEAR:
                  fauxLevel = (this.heat - this.heatLower) * ((this.levelUpper - this.levelLower) / (this.heatUpper - this.heatLower)) + this.levelLower;
                  break;
               case QUAD_UP:
                  fauxLevel = Math.pow((this.heat - this.heatLower) / (this.heatUpper - this.heatLower), 2.0) * (this.levelUpper - this.levelLower)
                     + this.levelLower;
                  break;
               case QUAD_DOWN:
                  fauxLevel = Math.pow((this.heat - this.heatUpper) / (this.heatLower - this.heatUpper), 2.0) * (this.levelLower - this.levelUpper)
                     + this.levelUpper;
            }
         }

         this.targetLevel = fauxLevel * 0.01;
         this.targetLevel = MathHelper.clamp_double(this.targetLevel, 0.0, 1.0);
      }

      super.updateEntity();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.levelLower = nbt.getDouble("levelLower");
      this.levelUpper = nbt.getDouble("levelUpper");
      this.heatLower = nbt.getDouble("heatLower");
      this.heatUpper = nbt.getDouble("heatUpper");
      if (nbt.hasKey("function")) {
         this.function = TileEntityRBMKControlAuto.RBMKFunction.values()[nbt.getInteger("function")];
      } else {
         this.function = null;
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("levelLower", this.levelLower);
      nbt.setDouble("levelUpper", this.levelUpper);
      nbt.setDouble("heatLower", this.heatLower);
      nbt.setDouble("heatUpper", this.heatUpper);
      if (this.function != null) {
         nbt.setInteger("function", this.function.ordinal());
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.levelLower);
      buf.writeDouble(this.levelUpper);
      buf.writeDouble(this.heatLower);
      buf.writeDouble(this.heatUpper);
      if (this.function != null) {
         buf.writeInt(this.function.ordinal());
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.levelLower = buf.readDouble();
      this.levelUpper = buf.readDouble();
      this.heatLower = buf.readDouble();
      this.heatUpper = buf.readDouble();
      this.function = TileEntityRBMKControlAuto.RBMKFunction.values()[buf.readInt()];
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("function")) {
         int c = Math.abs(data.getInteger("function")) % TileEntityRBMKControlManual.RBMKColor.values().length;
         this.function = TileEntityRBMKControlAuto.RBMKFunction.values()[c];
      } else {
         this.levelLower = data.getDouble("levelLower");
         this.levelUpper = data.getDouble("levelUpper");
         this.heatLower = data.getDouble("heatLower");
         this.heatUpper = data.getDouble("heatUpper");
      }

      this.markDirty();
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.CONTROL_AUTO;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKControlAuto(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKControlAuto(player.inventory, this);
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound data = new NBTTagCompound();
      data.setDouble("levelLower", this.levelLower);
      data.setDouble("levelUpper", this.levelUpper);
      data.setDouble("heatLower", this.heatLower);
      data.setDouble("heatUpper", this.heatUpper);
      data.setInteger("function", this.function.ordinal());
      return data;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (nbt.hasKey("levelLower")) {
         this.levelLower = nbt.getDouble("levelLower");
      }

      if (nbt.hasKey("levelUpper")) {
         this.levelUpper = nbt.getDouble("levelUpper");
      }

      if (nbt.hasKey("heatLower")) {
         this.heatLower = nbt.getDouble("heatLower");
      }

      if (nbt.hasKey("heatUpper")) {
         this.heatUpper = nbt.getDouble("heatUpper");
      }

      if (nbt.hasKey("function")) {
         this.function = EnumUtil.grabEnumSafely(TileEntityRBMKControlAuto.RBMKFunction.class, nbt.getInteger("function"));
      }
   }

   public static enum RBMKFunction {
      LINEAR,
      QUAD_UP,
      QUAD_DOWN;
   }
}
