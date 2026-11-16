package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerMachineVacuumDistill;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineVacuumDistill;
import com.hbm.inventory.recipes.VacuumRefineryRecipes;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineVacuumDistill
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IPersistentNBT,
   IGUIProvider,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 1000000L;
   public FluidTank[] tanks;
   private AudioWrapper audio;
   private int audioTime;
   public boolean isOn;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineVacuumDistill() {
      super(12);
      this.tanks = new FluidTank[5];
      this.tanks[0] = new FluidTank(Fluids.OIL, 64000).withPressure(2);
      this.tanks[1] = new FluidTank(Fluids.HEAVYOIL_VACUUM, 24000);
      this.tanks[2] = new FluidTank(Fluids.REFORMATE, 24000);
      this.tanks[3] = new FluidTank(Fluids.LIGHTOIL_VACUUM, 24000);
      this.tanks[4] = new FluidTank(Fluids.SOURGAS, 24000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.refinery(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.vacuumDistill";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.isOn = false;
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 1000000L);
         this.tanks[0].setType(11, this.slots);
         this.tanks[0].loadTank(1, 2, this.slots);
         this.refine();
         this.tanks[1].unloadTank(3, 4, this.slots);
         this.tanks[2].unloadTank(5, 6, this.slots);
         this.tanks[3].unloadTank(7, 8, this.slots);
         this.tanks[4].unloadTank(9, 10, this.slots);
         this.networkPackNT(150);
      } else {
         if (this.isOn) {
            this.audioTime = 20;
         }

         if (this.audioTime > 0) {
            this.audioTime--;
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.updateVolume(this.getVolume(1.0F));
            this.audio.keepAlive();
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.boiler", this.xCoord, this.yCoord, this.zCoord, 0.25F, 15.0F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeBoolean(this.isOn);

      for (int i = 0; i < 5; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.isOn = buf.readBoolean();

      for (int i = 0; i < 5; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   private void refine() {
      VacuumRefineryRecipes.VacuumRefineryRecipe refinery = VacuumRefineryRecipes.getVacuum(this.tanks[0].getTankType());
      if (refinery == null) {
         for (int i = 1; i < 5; i++) {
            this.tanks[i].setTankType(Fluids.NONE);
         }
      } else {
         FluidStack[] stacks = refinery.outputs;

         for (int i = 0; i < stacks.length; i++) {
            this.tanks[i + 1].setTankType(stacks[i].type);
         }

         if (this.power >= 10000L) {
            if (this.tanks[0].getFill() >= 100) {
               for (int i = 0; i < stacks.length; i++) {
                  if (this.tanks[i + 1].getFill() + stacks[i].fill > this.tanks[i + 1].getMaxFill()) {
                     return;
                  }
               }

               this.isOn = true;
               this.power -= 10000L;
               this.tanks[0].setFill(this.tanks[0].getFill() - 100);

               for (int ix = 0; ix < stacks.length; ix++) {
                  this.tanks[ix + 1].setFill(this.tanks[ix + 1].getFill() + stacks[ix].fill);
               }
            }
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "input");
      this.tanks[1].readFromNBT(nbt, "heavy");
      this.tanks[2].readFromNBT(nbt, "reformate");
      this.tanks[3].readFromNBT(nbt, "light");
      this.tanks[4].readFromNBT(nbt, "gas");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "input");
      this.tanks[1].writeToNBT(nbt, "heavy");
      this.tanks[2].writeToNBT(nbt, "reformate");
      this.tanks[3].writeToNBT(nbt, "light");
      this.tanks[4].writeToNBT(nbt, "gas");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 9, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2], this.tanks[3], this.tanks[4]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      if (this.tanks[0].getFill() != 0
         || this.tanks[1].getFill() != 0
         || this.tanks[2].getFill() != 0
         || this.tanks[3].getFill() != 0
         || this.tanks[4].getFill() != 0) {
         NBTTagCompound data = new NBTTagCompound();

         for (int i = 0; i < 5; i++) {
            this.tanks[i].writeToNBT(data, "" + i);
         }

         nbt.setTag("persistent", data);
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");

      for (int i = 0; i < 5; i++) {
         this.tanks[i].readFromNBT(data, "" + i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineVacuumDistill(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineVacuumDistill(player.inventory, this);
   }
}
