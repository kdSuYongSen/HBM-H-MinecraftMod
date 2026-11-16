package com.hbm.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.ReactorResearch;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerReactorControl;
import com.hbm.inventory.gui.GUIReactorControl;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@Deprecated
@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityReactorControl extends TileEntityMachineBase implements IControlReceiver, IGUIProvider, SimpleComponent, CompatHandler.OCComponent {
   public TileEntityReactorResearch reactor;
   public boolean isLinked;
   public int flux;
   public double level;
   public int heat;
   public double levelLower;
   public double levelUpper;
   public double heatLower;
   public double heatUpper;
   public TileEntityReactorControl.RodFunction function = TileEntityReactorControl.RodFunction.LINEAR;

   public TileEntityReactorControl() {
      super(1);
   }

   @Override
   public String getName() {
      return "container.reactorControl";
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.isLinked = nbt.getBoolean("isLinked");
      this.levelLower = nbt.getDouble("levelLower");
      this.levelUpper = nbt.getDouble("levelUpper");
      this.heatLower = nbt.getDouble("heatLower");
      this.heatUpper = nbt.getDouble("heatUpper");
      this.function = TileEntityReactorControl.RodFunction.values()[nbt.getInteger("function")];
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      NBTTagList list = new NBTTagList();
      nbt.setBoolean("isLinked", this.isLinked);
      nbt.setDouble("levelLower", this.levelLower);
      nbt.setDouble("levelUpper", this.levelUpper);
      nbt.setDouble("heatLower", this.heatLower);
      nbt.setDouble("heatUpper", this.heatUpper);
      nbt.setInteger("function", this.function.ordinal());

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.slots[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("items", list);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.isLinked = this.establishLink();
         if (this.isLinked) {
            double fauxLevel = 0.0;
            double lowerBound = Math.min(this.heatLower, this.heatUpper);
            double upperBound = Math.max(this.heatLower, this.heatUpper);
            if (this.heat < lowerBound) {
               fauxLevel = this.levelLower;
            } else if (this.heat > upperBound) {
               fauxLevel = this.levelUpper;
            } else {
               fauxLevel = this.getTargetLevel(this.function, this.heat);
            }

            double level = MathHelper.clamp_double(fauxLevel * 0.01, 0.0, 1.0);
            if (level != this.level) {
               this.reactor.setTarget(level);
            }
         }

         this.networkPackNT(150);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.heat);
      buf.writeDouble(this.level);
      buf.writeInt(this.flux);
      buf.writeBoolean(this.isLinked);
      buf.writeDouble(this.levelLower);
      buf.writeDouble(this.levelUpper);
      buf.writeDouble(this.heatLower);
      buf.writeDouble(this.heatUpper);
      buf.writeByte(this.function.ordinal());
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.heat = buf.readInt();
      this.level = buf.readDouble();
      this.flux = buf.readInt();
      this.isLinked = buf.readBoolean();
      this.levelLower = buf.readDouble();
      this.levelUpper = buf.readDouble();
      this.heatLower = buf.readDouble();
      this.heatUpper = buf.readDouble();
      this.function = TileEntityReactorControl.RodFunction.values()[buf.readByte()];
   }

   private boolean establishLink() {
      if (this.slots[0] != null && this.slots[0].getItem() == ModItems.reactor_sensor && this.slots[0].stackTagCompound != null) {
         int xCoord = this.slots[0].stackTagCompound.getInteger("x");
         int yCoord = this.slots[0].stackTagCompound.getInteger("y");
         int zCoord = this.slots[0].stackTagCompound.getInteger("z");
         Block b = this.worldObj.getBlock(xCoord, yCoord, zCoord);
         if (b == ModBlocks.reactor_research) {
            int[] pos = ((ReactorResearch)ModBlocks.reactor_research).findCore(this.worldObj, xCoord, yCoord, zCoord);
            if (pos != null) {
               TileEntity tile = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
               if (tile instanceof TileEntityReactorResearch) {
                  this.reactor = (TileEntityReactorResearch)tile;
                  this.flux = this.reactor.totalFlux;
                  this.level = this.reactor.level;
                  this.heat = this.reactor.heat;
                  return true;
               }
            }
         }
      }

      return false;
   }

   public double getTargetLevel(TileEntityReactorControl.RodFunction function, int heat) {
      double fauxLevel = 0.0;
      switch (function) {
         case LINEAR:
            return (heat - this.heatLower) * ((this.levelUpper - this.levelLower) / (this.heatUpper - this.heatLower)) + this.levelLower;
         case LOG:
            return Math.pow((heat - this.heatUpper) / (this.heatLower - this.heatUpper), 2.0) * (this.levelLower - this.levelUpper) + this.levelUpper;
         case QUAD:
            return Math.pow((heat - this.heatLower) / (this.heatUpper - this.heatLower), 2.0) * (this.levelUpper - this.levelLower) + this.levelLower;
         default:
            return 0.0;
      }
   }

   public int[] getDisplayData() {
      return this.isLinked ? new int[]{(int)(this.level * 100.0), this.flux, (int)Math.round(this.heat * 2.0E-5 * 980.0 + 20.0)} : new int[]{0, 0, 0};
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("function")) {
         this.function = TileEntityReactorControl.RodFunction.values()[data.getInteger("function")];
      } else {
         this.levelLower = data.getDouble("levelLower");
         this.levelUpper = data.getDouble("levelUpper");
         this.heatLower = data.getDouble("heatLower");
         this.heatUpper = data.getDouble("heatUpper");
      }

      this.markDirty();
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "reactor_control";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isLinked(Context context, Arguments args) {
      return new Object[]{this.isLinked};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getReactor(Context context, Arguments args) {
      return new Object[]{this.getDisplayData()};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setParams(Context context, Arguments args) {
      int newFunction = args.checkInteger(0);
      double newMaxHeat = args.checkDouble(1);
      double newMinHeat = args.checkDouble(2);
      double newMaxLevel = args.checkDouble(3) / 100.0;
      double newMinLevel = args.checkDouble(4) / 100.0;
      this.function = TileEntityReactorControl.RodFunction.values()[MathHelper.clamp_int(newFunction, 0, 2)];
      this.heatUpper = MathHelper.clamp_double(newMaxHeat, 0.0, 9999.0);
      this.heatLower = MathHelper.clamp_double(newMinHeat, 0.0, 9999.0);
      this.levelUpper = MathHelper.clamp_double(newMaxLevel, 0.0, 1.0);
      this.levelLower = MathHelper.clamp_double(newMinLevel, 0.0, 1.0);
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getParams(Context context, Arguments args) {
      return new Object[]{this.function.ordinal(), this.heatUpper, this.heatLower, this.levelUpper, this.levelLower};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerReactorControl(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIReactorControl(player.inventory, this);
   }

   public static enum RodFunction {
      LINEAR,
      QUAD,
      LOG;
   }
}
