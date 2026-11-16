package com.hbm.tileentity.machine.albion;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerPADipole;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.gui.GUIPADipole;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityPADipole
   extends TileEntityCooledBase
   implements IGUIProvider,
   IControlReceiver,
   IParticleUser,
   CompatHandler.OCComponent,
   SimpleComponent,
   IRORInteractive,
   IRORValueProvider {
   public int dirLower;
   public int dirUpper;
   public int dirRedstone;
   public int threshold;
   public static final long usage = 100000L;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityPADipole() {
      super(2);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord + 1, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord + 1, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 1, this.zCoord + 1, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 1, this.zCoord - 1, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord - 1, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord - 1, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord - 1, this.zCoord + 1, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord - 1, this.zCoord - 1, Library.NEG_Y)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public long getMaxPower() {
      return 2500000L;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir == ForgeDirection.UP || dir == ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir == ForgeDirection.UP || dir == ForgeDirection.DOWN;
   }

   @Override
   public String getName() {
      return "container.paDipole";
   }

   @Override
   public boolean canParticleEnter(TileEntityPASource.Particle particle, ForgeDirection dir, int x, int y, int z) {
      return this.yCoord == y && (this.xCoord == x || this.zCoord == z);
   }

   @Override
   public void onEnter(TileEntityPASource.Particle particle, ForgeDirection dir) {
      ItemPACoil.EnumCoilType type = null;
      boolean isInline = dir.equals(this.getExitDir(particle));
      int mult = 1;
      if (this.slots[1] != null && this.slots[1].getItem() == ModItems.pa_coil) {
         type = EnumUtil.grabEnumSafely(ItemPACoil.EnumCoilType.class, this.slots[1].getItemDamage());
         if (type.diMin > particle.momentum) {
            mult *= 10;
         }

         if (type.diDistMin > particle.distanceTraveled) {
            mult *= 10;
         }

         if (isInline) {
            mult = 1;
         }
      }

      if (!this.isCool()) {
         particle.crash(TileEntityPASource.PAState.CRASH_NOCOOL);
      }

      if (this.power < 100000L * mult) {
         particle.crash(TileEntityPASource.PAState.CRASH_NOPOWER);
      }

      if (type == null) {
         particle.crash(TileEntityPASource.PAState.CRASH_NOCOIL);
      }

      if (type != null && type.diMax < particle.momentum && !isInline) {
         particle.crash(TileEntityPASource.PAState.CRASH_OVERSPEED);
      }

      if (!particle.invalid) {
         if (isInline) {
            particle.addDistance(3);
         } else {
            particle.resetDistance();
         }

         this.power -= 100000L * mult;
      }
   }

   @Override
   public BlockPos getExitPos(TileEntityPASource.Particle particle) {
      particle.dir = this.getExitDir(particle);
      return new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(particle.dir, 2);
   }

   public ForgeDirection getExitDir(TileEntityPASource.Particle particle) {
      int dit = particle.momentum < this.threshold ? this.dirLower : (this.checkRedstone() ? this.dirRedstone : this.dirUpper);
      return ditToForgeDir(dit);
   }

   public boolean checkRedstone() {
      for (TilePort.PortDef port : this.getPorts()) {
         for (DirPos pos : port.portConnections) {
            if (this.worldObj.isBlockIndirectlyGettingPowered(pos.getX(), pos.getY(), pos.getZ())) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.getMaxPower());
      }

      super.updateEntity();
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.dirLower);
      buf.writeInt(this.dirUpper);
      buf.writeInt(this.dirRedstone);
      buf.writeInt(this.threshold);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.dirLower = buf.readInt();
      this.dirUpper = buf.readInt();
      this.dirRedstone = buf.readInt();
      this.threshold = buf.readInt();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.dirLower = nbt.getInteger("dirLower");
      this.dirUpper = nbt.getInteger("dirUpper");
      this.dirRedstone = nbt.getInteger("dirRedstone");
      this.threshold = nbt.getInteger("threshold");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("dirLower", this.dirLower);
      nbt.setInteger("dirUpper", this.dirUpper);
      nbt.setInteger("dirRedstone", this.dirRedstone);
      nbt.setInteger("threshold", this.threshold);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord - 1, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPADipole(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPADipole(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("lower")) {
         this.dirLower++;
      }

      if (data.hasKey("upper")) {
         this.dirUpper++;
      }

      if (data.hasKey("redstone")) {
         this.dirRedstone++;
      }

      if (data.hasKey("threshold")) {
         this.threshold = data.getInteger("threshold");
      }

      if (this.dirLower > 3) {
         this.dirLower -= 4;
      }

      if (this.dirUpper > 3) {
         this.dirUpper -= 4;
      }

      if (this.dirRedstone > 3) {
         this.dirRedstone -= 4;
      }

      this.threshold = MathHelper.clamp_int(this.threshold, 0, 999999999);
   }

   public static ForgeDirection ditToForgeDir(int dir) {
      if (dir == 1) {
         return ForgeDirection.EAST;
      } else if (dir == 2) {
         return ForgeDirection.SOUTH;
      } else {
         return dir == 3 ? ForgeDirection.WEST : ForgeDirection.NORTH;
      }
   }

   public static String dirToName(int dir) {
      if (dir == 1) {
         return "east";
      } else if (dir == 2) {
         return "south";
      } else {
         return dir == 3 ? "west" : "north";
      }
   }

   public static int nameToDir(String name) {
      if (name.equals("north")) {
         return 0;
      } else if (name.equals("east")) {
         return 1;
      } else if (name.equals("south")) {
         return 2;
      } else {
         return name.equals("west") ? 3 : -1;
      }
   }

   @Override
   public String getComponentName() {
      return "ntm_pa_dipole";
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
   public Object[] getCoolant(Context context, Arguments args) {
      return new Object[]{this.coolantTanks[0].getFill(), this.coolantTanks[0].getMaxFill(), this.coolantTanks[1].getFill(), this.coolantTanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDirLower(Context context, Arguments args) {
      return new Object[]{dirToName(this.dirLower)};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDirUpper(Context context, Arguments args) {
      return new Object[]{dirToName(this.dirUpper)};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDirRedstone(Context context, Arguments args) {
      return new Object[]{dirToName(this.dirRedstone)};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getThreshold(Context context, Arguments args) {
      return new Object[]{this.threshold};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDirLower(Context context, Arguments args) {
      int dir = nameToDir(args.checkString(0));
      if (dir >= 0) {
         this.dirLower = dir;
      }

      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDirUpper(Context context, Arguments args) {
      int dir = nameToDir(args.checkString(0));
      if (dir >= 0) {
         this.dirUpper = dir;
      }

      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setDirRedstone(Context context, Arguments args) {
      int dir = nameToDir(args.checkString(0));
      if (dir >= 0) {
         this.dirRedstone = dir;
      }

      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setThreshold(Context context, Arguments args) {
      this.threshold = MathHelper.clamp_int(args.checkInteger(0), 0, 999999999);
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.getPower(),
         this.getMaxPower(),
         this.coolantTanks[0].getFill(),
         this.coolantTanks[0].getMaxFill(),
         this.coolantTanks[1].getFill(),
         this.coolantTanks[1].getMaxFill(),
         dirToName(this.dirLower),
         dirToName(this.dirUpper),
         dirToName(this.dirRedstone),
         this.threshold
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{
         "getEnergyInfo",
         "getCoolant",
         "getDirLower",
         "setDirLower",
         "getDirUpper",
         "setDirUpper",
         "getDirRedstone",
         "setDirRedstone",
         "getThreshold",
         "setThreshold",
         "getInfo"
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getCoolant":
            return this.getCoolant(context, args);
         case "getDirLower":
            return this.getDirLower(context, args);
         case "setDirLower":
            return this.setDirLower(context, args);
         case "getDirUpper":
            return this.getDirUpper(context, args);
         case "setDirUpper":
            return this.setDirUpper(context, args);
         case "getDirRedstone":
            return this.getDirRedstone(context, args);
         case "setDirRedstone":
            return this.setDirRedstone(context, args);
         case "getThreshold":
            return this.getThreshold(context, args);
         case "setThreshold":
            return this.setThreshold(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:temperature", "VAL:pfmcold", "VAL:pfm", "FUN:setthreshold!threshold"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:temperature".equals(name)) {
         return "" + (int)this.temperature;
      } else if ("VAL:pfmcold".equals(name)) {
         return "" + this.coolantTanks[0].getFill();
      } else {
         return "VAL:pfm".equals(name) ? "" + this.coolantTanks[1].getFill() : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setthreshold".equals(name) && params.length > 0) {
         this.threshold = IRORInteractive.parseInt(params[0], 0, 999999999);
         this.markChanged();
      }

      return null;
   }
}
