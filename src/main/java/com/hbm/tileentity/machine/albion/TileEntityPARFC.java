package com.hbm.tileentity.machine.albion;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerPARFC;
import com.hbm.inventory.gui.GUIPARFC;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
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
public class TileEntityPARFC extends TileEntityCooledBase implements IGUIProvider, IParticleUser, SimpleComponent, CompatHandler.OCComponent, IRORValueProvider {
   public static final long usage = 250000L;
   public static final int momentumGain = 100;
   public static final int defocusGain = 100;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityPARFC() {
      super(1);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3, this.yCoord + 1, this.zCoord + dir.offsetZ * 3, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 3, this.yCoord + 1, this.zCoord - dir.offsetZ * 3, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 1, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3, this.yCoord - 1, this.zCoord + dir.offsetZ * 3, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 3, this.yCoord - 1, this.zCoord - dir.offsetZ * 3, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord - 1, this.zCoord, Library.NEG_Y)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public String getName() {
      return "container.paRFC";
   }

   @Override
   public boolean canParticleEnter(TileEntityPASource.Particle particle, ForgeDirection dir, int x, int y, int z) {
      ForgeDirection rfcDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
      BlockPos input = new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(rfcDir, -4);
      return input.compare(x, y, z) && rfcDir == dir;
   }

   @Override
   public void onEnter(TileEntityPASource.Particle particle, ForgeDirection dir) {
      if (!this.isCool()) {
         particle.crash(TileEntityPASource.PAState.CRASH_NOCOOL);
      }

      if (this.power < 250000L) {
         particle.crash(TileEntityPASource.PAState.CRASH_NOPOWER);
      }

      if (!particle.invalid) {
         particle.addDistance(9);
         particle.momentum += 100;
         particle.defocus(100);
         this.power -= 250000L;
      }
   }

   @Override
   public BlockPos getExitPos(TileEntityPASource.Particle particle) {
      ForgeDirection beamlineDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
      return new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(beamlineDir, 5);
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
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord - 1, this.zCoord - 4, this.xCoord + 5, this.yCoord + 2, this.zCoord + 5);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPARFC(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPARFC(player.inventory, this);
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
      return "ntm_pa_rfc";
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
