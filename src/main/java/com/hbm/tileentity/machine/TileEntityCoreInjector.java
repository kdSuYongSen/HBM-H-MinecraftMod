package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerCoreInjector;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUICoreInjector;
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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityCoreInjector
   extends TileEntityMachineBase
   implements IFluidStandardReceiverMK2,
   SimpleComponent,
   IGUIProvider,
   CompatHandler.OCComponent {
   public FluidTank[] tanks = new FluidTank[2];
   public static final int range = 15;
   public int beam;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityCoreInjector() {
      super(4);
      this.tanks[0] = new FluidTank(Fluids.DEUTERIUM, 128000);
      this.tanks[1] = new FluidTank(Fluids.TRITIUM, 128000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.dfcInjector";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tanks[0].setType(0, 1, this.slots);
         this.tanks[1].setType(2, 3, this.slots);
         this.beam = 0;
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());

         for (int i = 1; i <= 15; i++) {
            int x = this.xCoord + dir.offsetX * i;
            int y = this.yCoord + dir.offsetY * i;
            int z = this.zCoord + dir.offsetZ * i;
            TileEntity te = this.worldObj.getTileEntity(x, y, z);
            if (te instanceof TileEntityCore) {
               TileEntityCore core = (TileEntityCore)te;

               for (int t = 0; t < 2; t++) {
                  if (core.tanks[t].getTankType() == this.tanks[t].getTankType()) {
                     int f = Math.min(this.tanks[t].getFill(), core.tanks[t].getMaxFill() - core.tanks[t].getFill());
                     this.tanks[t].setFill(this.tanks[t].getFill() - f);
                     core.tanks[t].setFill(core.tanks[t].getFill() + f);
                     core.markDirty();
                  } else if (core.tanks[t].getFill() == 0) {
                     core.tanks[t].setTankType(this.tanks[t].getTankType());
                     int f = Math.min(this.tanks[t].getFill(), core.tanks[t].getMaxFill() - core.tanks[t].getFill());
                     this.tanks[t].setFill(this.tanks[t].getFill() - f);
                     core.tanks[t].setFill(core.tanks[t].getFill() + f);
                     core.markDirty();
                  }
               }

               this.beam = i;
               break;
            }

            if (!this.worldObj.getBlock(x, y, z).isAir(this.worldObj, x, y, z)) {
               break;
            }
         }

         this.markDirty();
         this.networkPackNT(250);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.beam);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.beam = buf.readInt();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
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
      this.tanks[0].readFromNBT(nbt, "fuel1");
      this.tanks[1].readFromNBT(nbt, "fuel2");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "fuel1");
      this.tanks[1].writeToNBT(nbt, "fuel2");
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "dfc_injector";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFuel(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[1].getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTypes(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getTankType().getName(), this.tanks[1].getTankType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getTankType().getName(), this.tanks[1].getFill(), this.tanks[1].getTankType().getName()};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCoreInjector(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICoreInjector(player.inventory, this);
   }
}
