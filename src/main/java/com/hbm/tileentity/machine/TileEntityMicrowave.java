package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.ICopiable;
import com.hbm.inventory.container.ContainerMicrowave;
import com.hbm.inventory.gui.GUIMicrowave;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMicrowave
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IGUIProvider,
   SimpleComponent,
   CompatHandler.OCComponent,
   ICopiable {
   public long power;
   public static final long maxPower = 50000L;
   public static final int consumption = 50;
   public static final int maxTime = 300;
   public int time;
   public int speed;
   public static final int maxSpeed = 5;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMicrowave() {
      super(3);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.microwave";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         this.power = Library.chargeTEFromItems(this.slots, 2, this.power, 50000L);
         if (this.canProcess()) {
            if (this.speed >= 5) {
               this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
               ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 5.0F);
               vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 50.0F));
               vnt.setPlayerProcessor(new PlayerProcessorStandard());
               vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
               vnt.explode();
               return;
            }

            if (this.time >= 300) {
               this.process();
               this.time = 0;
            }

            if (this.canProcess()) {
               this.power -= 50L;
               this.time = this.time + this.speed * 2;
            }
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.time);
      buf.writeInt(this.speed);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.time = buf.readInt();
      this.speed = buf.readInt();
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      if (value == 0) {
         this.speed++;
      }

      if (value == 1) {
         this.speed--;
      }

      if (this.speed < 0) {
         this.speed = 0;
      }

      if (this.speed > 5) {
         this.speed = 5;
      }
   }

   private void process() {
      ItemStack stack = FurnaceRecipes.smelting().getSmeltingResult(this.slots[0]).copy();
      if (this.slots[1] == null) {
         this.slots[1] = stack;
      } else {
         this.slots[1].stackSize = this.slots[1].stackSize + stack.stackSize;
      }

      this.decrStackSize(0, 1);
      this.markDirty();
   }

   private boolean canProcess() {
      if (this.speed == 0) {
         return false;
      } else if (this.power < 50L) {
         return false;
      } else if (this.slots[0] != null && FurnaceRecipes.smelting().getSmeltingResult(this.slots[0]) != null) {
         ItemStack stack = FurnaceRecipes.smelting().getSmeltingResult(this.slots[0]);
         if (!(this.slots[0].getItem() instanceof ItemFood) && !(stack.getItem() instanceof ItemFood)) {
            return false;
         } else if (this.slots[1] == null) {
            return true;
         } else {
            return !stack.isItemEqual(this.slots[1]) ? false : stack.stackSize + this.slots[1].stackSize <= stack.getMaxStackSize();
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0 && FurnaceRecipes.smelting().getSmeltingResult(itemStack) != null;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 1;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return side == 0 ? new int[]{1} : new int[]{0};
   }

   public long getPowerScaled(int i) {
      return this.power * i / 50000L;
   }

   public int getProgressScaled(int i) {
      return this.time * i / 300;
   }

   public int getSpeedScaled(int i) {
      return this.speed * i / 5;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 50000L;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.speed = nbt.getInteger("speed");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("speed", this.speed);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "microwave";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] test(Context context, Arguments args) {
      return new Object[]{"This is a testing device for everything OC."};
   }

   @Callback(
      direct = true,
      getter = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] variableget(Context context, Arguments args) {
      return new Object[]{this.speed, "test of the `getter` callback function"};
   }

   @Callback(
      direct = true,
      setter = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] variableset(Context context, Arguments args) {
      this.speed = MathHelper.clamp_int(args.checkInteger(0), 0, 5);
      return new Object[]{"test of the `setter` callback function"};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMicrowave(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMicrowave(player.inventory, this);
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setInteger("microSpeed", this.speed);
      return null;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (nbt.hasKey("microSpeed")) {
         this.speed = nbt.getInteger("microSpeed");
      }
   }

   @Override
   public String[] infoForDisplay(World world, int x, int y, int z) {
      return new String[]{"copyTool.speed"};
   }
}
