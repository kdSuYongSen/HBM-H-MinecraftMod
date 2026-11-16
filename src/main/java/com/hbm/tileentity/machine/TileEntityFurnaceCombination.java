package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import api.hbm.tile.IHeatSource;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerFurnaceCombo;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIFurnaceCombo;
import com.hbm.inventory.recipes.CombinationRecipes;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TileEntityFurnaceCombination extends TileEntityMachinePolluting implements IFluidStandardSenderMK2, IGUIProvider, IFluidCopiable {
   public boolean wasOn;
   public int progress;
   public static int processTime = 20000;
   public int heat;
   public static int maxHeat = 100000;
   public static double diffusion = 0.25;
   public FluidTank tank;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityFurnaceCombination() {
      super(4, 50);
      this.tank = new FluidTank(Fluids.NONE, 24000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.comboven(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.furnaceCombination";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tryPullHeat();
         this.wasOn = false;
         this.tank.unloadTank(2, 3, this.slots);
         if (!this.canSmelt()) {
            this.progress = 0;
         } else {
            int burn = this.heat / 100;
            if (burn > 0) {
               this.wasOn = true;
               this.progress += burn;
               this.heat -= burn;
               if (this.progress >= processTime) {
                  this.markChanged();
                  this.progress = this.progress - processTime;
                  Tuple.Pair<ItemStack, FluidStack> pair = CombinationRecipes.getOutput(this.slots[0]);
                  ItemStack out = pair.getKey();
                  FluidStack fluid = pair.getValue();
                  if (out != null) {
                     if (this.slots[1] == null) {
                        this.slots[1] = out.copy();
                     } else {
                        this.slots[1].stackSize = this.slots[1].stackSize + out.stackSize;
                     }
                  }

                  if (fluid != null) {
                     if (this.tank.getTankType() != fluid.type) {
                        this.tank.setTankType(fluid.type);
                     }

                     this.tank.setFill(this.tank.getFill() + fluid.fill);
                  }

                  this.decrStackSize(0, 1);
               }

               for (Entity e : this.worldObj
                  .getEntitiesWithinAABB(
                     Entity.class,
                     AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord + 2, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 4, this.zCoord + 1.5)
                  )) {
                  e.setFire(5);
               }

               if (this.worldObj.getTotalWorldTime() % 10L == 0L) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord + 1, this.zCoord, "hbm:weapon.flamethrowerShoot", 0.25F, 0.5F);
               }

               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  this.pollute(PollutionHandler.PollutionType.SOOT, 0.12F);
               }
            }
         }

         this.networkPackNT(50);
      } else if (this.wasOn && this.worldObj.rand.nextInt(15) == 0) {
         this.worldObj
            .spawnParticle(
               "lava",
               this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5,
               this.yCoord + 2,
               this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.wasOn);
      buf.writeInt(this.heat);
      buf.writeInt(this.progress);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.wasOn = buf.readBoolean();
      this.heat = buf.readInt();
      this.progress = buf.readInt();
      this.tank.deserialize(buf);
   }

   public boolean canSmelt() {
      if (this.slots[0] == null) {
         return false;
      } else {
         Tuple.Pair<ItemStack, FluidStack> pair = CombinationRecipes.getOutput(this.slots[0]);
         if (pair == null) {
            return false;
         } else {
            ItemStack out = pair.getKey();
            FluidStack fluid = pair.getValue();
            if (out != null && this.slots[1] != null) {
               if (!out.isItemEqual(this.slots[1])) {
                  return false;
               }

               if (out.stackSize + this.slots[1].stackSize > this.slots[1].getMaxStackSize()) {
                  return false;
               }
            }

            if (fluid != null) {
               if (this.tank.getTankType() != fluid.type && this.tank.getFill() > 0) {
                  return false;
               }

               if (this.tank.getTankType() == fluid.type && this.tank.getFill() + fluid.fill > this.tank.getMaxFill()) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   protected void tryPullHeat() {
      if (this.heat < maxHeat) {
         TileEntity con = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
         if (con instanceof IHeatSource) {
            IHeatSource source = (IHeatSource)con;
            int diff = source.getHeatStored() - this.heat;
            if (diff == 0) {
               return;
            }

            if (diff > 0) {
               diff = (int)Math.ceil(diff * diffusion);
               source.useUpHeat(diff);
               this.heat += diff;
               if (this.heat > maxHeat) {
                  this.heat = maxHeat;
               }

               return;
            }
         }

         this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{0, 1};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0 && CombinationRecipes.getOutput(itemStack) != null;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 1;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "tank");
      this.progress = nbt.getInteger("prog");
      this.heat = nbt.getInteger("heat");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "tank");
      nbt.setInteger("prog", this.progress);
      nbt.setInteger("heat", this.heat);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerFurnaceCombo(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIFurnaceCombo(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2.125, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tank, this.smoke, this.smoke_leaded, this.smoke_poison};
   }
}
