package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerMachineRefinery;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineRefinery;
import com.hbm.inventory.recipes.RefineryRecipes;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IOverpressurable;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.IRepairable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.ParticleUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineRefinery
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IOverpressurable,
   IPersistentNBT,
   IRepairable,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IFluidCopiable {
   public long power = 0L;
   public int sulfur = 0;
   public static final int maxSulfur = 10;
   public static final long maxPower = 1000L;
   public FluidTank[] tanks;
   public boolean hasExploded = false;
   public boolean onFire = false;
   public Explosion lastExplosion = null;
   private AudioWrapper audio;
   private int audioTime;
   public boolean isOn;
   private static final int[] slot_access = new int[]{11};
   protected TilePort.PortDef[] cachedPorts;
   List<RecipesCommon.AStack> repair = new ArrayList<>();

   public TileEntityMachineRefinery() {
      super(13);
      this.tanks = new FluidTank[5];
      this.tanks[0] = new FluidTank(Fluids.HOTOIL, 64000);
      this.tanks[1] = new FluidTank(Fluids.HEAVYOIL, 24000);
      this.tanks[2] = new FluidTank(Fluids.NAPHTHA, 24000);
      this.tanks[3] = new FluidTank(Fluids.LIGHTOIL, 24000);
      this.tanks[4] = new FluidTank(Fluids.PETROLEUM, 24000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.refinery(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineRefinery";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return false;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "input");
      this.tanks[1].readFromNBT(nbt, "heavy");
      this.tanks[2].readFromNBT(nbt, "naphtha");
      this.tanks[3].readFromNBT(nbt, "light");
      this.tanks[4].readFromNBT(nbt, "petroleum");
      this.sulfur = nbt.getInteger("sulfur");
      this.hasExploded = nbt.getBoolean("exploded");
      this.onFire = nbt.getBoolean("onFire");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "input");
      this.tanks[1].writeToNBT(nbt, "heavy");
      this.tanks[2].writeToNBT(nbt, "naphtha");
      this.tanks[3].writeToNBT(nbt, "light");
      this.tanks[4].writeToNBT(nbt, "petroleum");
      nbt.setInteger("sulfur", this.sulfur);
      nbt.setBoolean("exploded", this.hasExploded);
      nbt.setBoolean("onFire", this.onFire);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slot_access;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 11;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.checkTilt(TileEntityLoadedBase.TiltType.CONFIG, false);
         this.isOn = false;
         if (this.getBlockMetadata() < 12) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getRotation(ForgeDirection.DOWN);
            this.worldObj.removeTileEntity(this.xCoord, this.yCoord, this.zCoord);
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.machine_refinery, dir.ordinal() + 10, 3);
            MultiblockHandlerXR.fillSpace(
               this.worldObj,
               this.xCoord,
               this.yCoord,
               this.zCoord,
               ((BlockDummyable)ModBlocks.machine_refinery).getDimensions(),
               ModBlocks.machine_refinery,
               dir
            );
            NBTTagCompound data = new NBTTagCompound();
            this.writeToNBT(data);
            this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord).readFromNBT(data);
            return;
         }

         if (!this.hasExploded) {
            this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 1000L);
            this.tanks[0].setType(12, this.slots);
            this.tanks[0].loadTank(1, 2, this.slots);
            this.refine();
            this.tanks[1].unloadTank(3, 4, this.slots);
            this.tanks[2].unloadTank(5, 6, this.slots);
            this.tanks[3].unloadTank(7, 8, this.slots);
            this.tanks[4].unloadTank(9, 10, this.slots);
         } else if (this.onFire) {
            boolean hasFuel = false;

            for (int i = 0; i < 5; i++) {
               if (this.tanks[i].getFill() > 0) {
                  this.tanks[i].setFill(Math.max(this.tanks[i].getFill() - 10, 0));
                  hasFuel = true;
               }
            }

            if (hasFuel) {
               for (Entity e : this.worldObj
                  .getEntitiesWithinAABB(
                     Entity.class,
                     AxisAlignedBB.getBoundingBox(this.xCoord - 1.5, this.yCoord, this.zCoord - 1.5, this.xCoord + 2.5, this.yCoord + 8, this.zCoord + 2.5)
                  )) {
                  e.setFire(5);
               }

               Random rand = this.worldObj.rand;
               ParticleUtil.spawnGasFlame(
                  this.worldObj,
                  this.xCoord + rand.nextDouble(),
                  this.yCoord + 1.5 + rand.nextDouble() * 3.0,
                  this.zCoord + rand.nextDouble(),
                  rand.nextGaussian() * 0.05,
                  0.1,
                  rand.nextGaussian() * 0.05
               );
               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 2.8F);
               }
            }
         }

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
   public int getFloorCount() {
      return 4;
   }

   @Override
   public BlockPos getFloorPosFromIndex(int index) {
      return this.standardFloor3x3(index);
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

      for (int i = 0; i < 5; i++) {
         this.tanks[i].serialize(buf);
      }

      buf.writeBoolean(this.hasExploded);
      buf.writeBoolean(this.onFire);
      buf.writeBoolean(this.isOn);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();

      for (int i = 0; i < 5; i++) {
         this.tanks[i].deserialize(buf);
      }

      this.hasExploded = buf.readBoolean();
      this.onFire = buf.readBoolean();
      this.isOn = buf.readBoolean();
   }

   private void refine() {
      RefineryRecipes.RefineryRecipe refinery = RefineryRecipes.getRefinery(this.tanks[0].getTankType());
      if (refinery == null) {
         for (int i = 1; i < 5; i++) {
            this.tanks[i].setTankType(Fluids.NONE);
         }
      } else {
         FluidStack[] stacks = refinery.outputs;

         for (int i = 0; i < stacks.length; i++) {
            this.tanks[i + 1].setTankType(stacks[i].type);
         }

         if (this.power >= 5L && this.tanks[0].getFill() >= 100) {
            for (int i = 0; i < stacks.length; i++) {
               if (this.tanks[i + 1].getFill() + stacks[i].fill > this.tanks[i + 1].getMaxFill()) {
                  return;
               }
            }

            this.isOn = true;
            this.tanks[0].setFill(this.tanks[0].getFill() - 100);

            for (int ix = 0; ix < stacks.length; ix++) {
               this.tanks[ix + 1].setFill(this.tanks[ix + 1].getFill() + stacks[ix].fill);
            }

            this.sulfur++;
            if (this.sulfur >= 10) {
               this.sulfur -= 10;
               ItemStack out = refinery.solid;
               if (out != null) {
                  if (this.slots[11] == null) {
                     this.slots[11] = out.copy();
                  } else if (out.getItem() == this.slots[11].getItem()
                     && out.getItemDamage() == this.slots[11].getItemDamage()
                     && this.slots[11].stackSize + out.stackSize <= this.slots[11].getMaxStackSize()) {
                     this.slots[11].stackSize = this.slots[11].stackSize + out.stackSize;
                  }
               }

               this.markDirty();
            }

            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.19999999F);
            }

            this.power -= 5L;
         }
      }
   }

   public long getPowerScaled(long i) {
      return this.power * i / 1000L;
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
      return 1000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public long getProviderSpeed(FluidType type, int pressure) {
      return this.hasExploded ? 0L : 1000000000L;
   }

   @Override
   public long getReceiverSpeed(FluidType type, int pressure) {
      return this.hasExploded ? 0L : 1000000000L;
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
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public void explode(World world, int x, int y, int z) {
      if (!this.hasExploded) {
         this.hasExploded = true;
         this.onFire = true;
         this.markChanged();
      }
   }

   @Override
   public void tryExtinguish(World world, int x, int y, int z, IRepairable.EnumExtinguishType type) {
      if (this.hasExploded && this.onFire) {
         if (type != IRepairable.EnumExtinguishType.FOAM && type != IRepairable.EnumExtinguishType.CO2) {
            if (type == IRepairable.EnumExtinguishType.WATER) {
               for (FluidTank tank : this.tanks) {
                  if (tank.getFill() > 0) {
                     this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, 5.0F, true, true);
                     return;
                  }
               }
            }
         } else {
            this.onFire = false;
            this.markChanged();
         }
      }
   }

   @Override
   public boolean isDamaged() {
      return this.hasExploded;
   }

   @Override
   public List<RecipesCommon.AStack> getRepairMaterials() {
      if (!this.repair.isEmpty()) {
         return this.repair;
      } else {
         this.repair.add(new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 8));
         this.repair.add(new RecipesCommon.ComparableStack(ModItems.ducttape, 4));
         return this.repair;
      }
   }

   @Override
   public void repair(EntityPlayer player) {
      this.hasExploded = false;
      this.markChanged();
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      if (this.tanks[0].getFill() != 0
         || this.tanks[1].getFill() != 0
         || this.tanks[2].getFill() != 0
         || this.tanks[3].getFill() != 0
         || this.tanks[4].getFill() != 0
         || this.hasExploded) {
         NBTTagCompound data = new NBTTagCompound();

         for (int i = 0; i < 5; i++) {
            this.tanks[i].writeToNBT(data, "" + i);
         }

         data.setBoolean("hasExploded", this.hasExploded);
         data.setBoolean("onFire", this.onFire);
         nbt.setTag("persistent", data);
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");

      for (int i = 0; i < 5; i++) {
         this.tanks[i].readFromNBT(data, "" + i);
      }

      this.hasExploded = data.getBoolean("hasExploded");
      this.onFire = data.getBoolean("onFire");
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineRefinery(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineRefinery(player.inventory, this);
   }
}
