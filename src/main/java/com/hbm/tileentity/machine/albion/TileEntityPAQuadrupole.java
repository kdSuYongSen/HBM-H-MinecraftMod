package com.hbm.tileentity.machine.albion;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerPAQuadrupole;
import com.hbm.inventory.gui.GUIPAQuadrupole;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityPAQuadrupole
   extends TileEntityCooledBase
   implements IGUIProvider,
   IParticleUser,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider {
   public static final long usage = 100000L;
   public static final int focusGain = 100;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityPAQuadrupole() {
      super(2);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord + 1, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord - 1, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public long getMaxPower() {
      return 2500000L;
   }

   @Override
   public String getName() {
      return "container.paQuadrupole";
   }

   @Override
   public boolean canParticleEnter(TileEntityPASource.Particle particle, ForgeDirection dir, int x, int y, int z) {
      ForgeDirection beamlineDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
      BlockPos input = new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(beamlineDir, -1);
      return input.compare(x, y, z) && beamlineDir == dir;
   }

   @Override
   public void onEnter(TileEntityPASource.Particle particle, ForgeDirection dir) {
      ItemPACoil.EnumCoilType type = null;
      int mult = 1;
      if (this.slots[1] != null && this.slots[1].getItem() == ModItems.pa_coil) {
         type = EnumUtil.grabEnumSafely(ItemPACoil.EnumCoilType.class, this.slots[1].getItemDamage());
         mult = type.quadMin > particle.momentum ? 10 : 1;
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

      if (type != null && type.quadMax < particle.momentum) {
         particle.crash(TileEntityPASource.PAState.CRASH_OVERSPEED);
      }

      if (!particle.invalid) {
         particle.addDistance(3);
         particle.focus(100);
         this.power -= 100000L * mult;
      }
   }

   @Override
   public BlockPos getExitPos(TileEntityPASource.Particle particle) {
      ForgeDirection beamlineDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
      return new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(beamlineDir, 2);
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
      return new ContainerPAQuadrupole(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPAQuadrupole(player.inventory, this);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:temperature", "VAL:pfmcold", "VAL:pfm"};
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

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_pa_quad";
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
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.getPower(),
         this.getMaxPower(),
         this.coolantTanks[0].getFill(),
         this.coolantTanks[0].getMaxFill(),
         this.coolantTanks[1].getFill(),
         this.coolantTanks[1].getMaxFill()
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getCoolant", "getInfo"};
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
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
