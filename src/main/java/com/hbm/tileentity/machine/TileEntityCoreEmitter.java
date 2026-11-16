package com.hbm.tileentity.machine;

import api.hbm.block.ILaserable;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerCoreEmitter;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUICoreEmitter;
import com.hbm.lib.ModDamageSource;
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
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityCoreEmitter
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   ILaserable,
   IFluidStandardReceiverMK2,
   SimpleComponent,
   IGUIProvider,
   IInfoProviderEC,
   CompatHandler.OCComponent,
   IRORInteractive {
   public long power;
   public static final long maxPower = 1000000000L;
   public int watts;
   public int beam;
   public long joules;
   public boolean isOn;
   public FluidTank tank = new FluidTank(Fluids.CRYOGEL, 64000);
   public long prev;
   public static final int range = 50;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityCoreEmitter() {
      super(0);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.dfcEmitter";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.watts = MathHelper.clamp_int(this.watts, 1, 100);
         long demand = 1000000000L * this.watts / 2000L;
         this.beam = 0;
         if (this.joules > 0L || this.prev > 0L) {
            if (this.tank.getFill() < 20) {
               this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, Blocks.flowing_lava);
               return;
            }

            this.tank.setFill(this.tank.getFill() - 20);
         }

         if (!this.isOn) {
            this.joules = 0L;
            this.prev = 0L;
         } else {
            if (this.power >= demand) {
               this.power -= demand;
               long add = this.watts * 100;
               this.joules += add;
            }

            this.prev = this.joules;
            if (this.joules > 0L) {
               long out = this.joules * 95L / 100L;
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());

               for (int i = 1; i <= 50; i++) {
                  this.beam = i;
                  int x = this.xCoord + dir.offsetX * i;
                  int y = this.yCoord + dir.offsetY * i;
                  int z = this.zCoord + dir.offsetZ * i;
                  Block block = this.worldObj.getBlock(x, y, z);
                  TileEntity te = this.worldObj.getTileEntity(x, y, z);
                  if (block instanceof ILaserable) {
                     ((ILaserable)block).addEnergy(this.worldObj, x, y, z, out, dir);
                     break;
                  }

                  if (te instanceof ILaserable) {
                     ((ILaserable)te).addEnergy(this.worldObj, x, y, z, out, dir);
                     break;
                  }

                  if (te instanceof TileEntityCore) {
                     out = ((TileEntityCore)te).burn(out);
                  } else {
                     Block b = this.worldObj.getBlock(x, y, z);
                     if (!b.isAir(this.worldObj, x, y, z)) {
                        if (b.getMaterial().isLiquid()) {
                           this.worldObj.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.fizz", 1.0F, 1.0F);
                           this.worldObj.setBlockToAir(x, y, z);
                        } else {
                           float hardness = b.getExplosionResistance(null);
                           if (hardness < 6000.0F && this.worldObj.rand.nextInt(20) == 0) {
                              this.worldObj.func_147480_a(x, y, z, false);
                           }
                        }
                        break;
                     }
                  }
               }

               this.joules = 0L;
               double blx = Math.min(this.xCoord, this.xCoord + dir.offsetX * this.beam) + 0.2;
               double bux = Math.max(this.xCoord, this.xCoord + dir.offsetX * this.beam) + 0.8;
               double bly = Math.min(this.yCoord, this.yCoord + dir.offsetY * this.beam) + 0.2;
               double buy = Math.max(this.yCoord, this.yCoord + dir.offsetY * this.beam) + 0.8;
               double blz = Math.min(this.zCoord, this.zCoord + dir.offsetZ * this.beam) + 0.2;
               double buz = Math.max(this.zCoord, this.zCoord + dir.offsetZ * this.beam) + 0.8;

               for (Entity e : this.worldObj.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(blx, bly, blz, bux, buy, buz))) {
                  e.attackEntityFrom(ModDamageSource.amsCore, 50.0F);
                  e.setFire(10);
               }
            }
         }

         this.markDirty();
         this.networkPackNT(250);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.watts);
      buf.writeLong(this.prev);
      buf.writeInt(this.beam);
      buf.writeBoolean(this.isOn);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.watts = buf.readInt();
      this.prev = buf.readLong();
      this.beam = buf.readInt();
      this.isOn = buf.readBoolean();
      this.tank.deserialize(buf);
   }

   public long getPowerScaled(long i) {
      return this.power * i / 1000000000L;
   }

   public int getWattsScaled(int i) {
      return this.watts * i / 100;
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
      return 1000000000L;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN;
   }

   @Override
   public void addEnergy(World world, int x, int y, int z, long energy, ForgeDirection dir) {
      if (dir.getOpposite().ordinal() != this.getBlockMetadata()) {
         this.joules += energy;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.watts = nbt.getInteger("watts");
      this.joules = nbt.getLong("joules");
      this.prev = nbt.getLong("prev");
      this.isOn = nbt.getBoolean("isOn");
      this.tank.readFromNBT(nbt, "tank");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("watts", this.watts);
      nbt.setLong("joules", this.joules);
      nbt.setLong("prev", this.prev);
      nbt.setBoolean("isOn", this.isOn);
      this.tank.writeToNBT(nbt, "tank");
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "dfc_emitter";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCryogel(Context context, Arguments args) {
      return new Object[]{this.tank.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInput(Context context, Arguments args) {
      return new Object[]{this.watts};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower(), this.tank.getFill(), this.watts, this.isOn};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isActive(Context context, Arguments args) {
      return new Object[]{this.isOn};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setActive(Context context, Arguments args) {
      this.isOn = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setInput(Context context, Arguments args) {
      int newOutput = args.checkInteger(0);
      this.watts = MathHelper.clamp_int(newOutput, 0, 100);
      return new Object[0];
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCoreEmitter(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICoreEmitter(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setDouble("consumption", this.joules <= 0L && this.prev <= 0L ? 0.0 : 20.0);
      data.setDouble("consumptionHE", 1000000000L * this.watts / 2000L);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"FUN:setpower!percent", "FUN:toggle", "FUN:switch!on/off"};
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setpower".equals(name) && params.length > 0) {
         int watts = IRORInteractive.parseInt(params[0], 0, 100);
         this.watts = watts;
         this.markChanged();
         return null;
      } else if ("FUN:toggle".equals(name)) {
         this.isOn = !this.isOn;
         this.markChanged();
         return null;
      } else if ("FUN:switch".equals(name) && params.length > 0) {
         this.isOn = IRORInteractive.parseBool(params[0]);
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}
