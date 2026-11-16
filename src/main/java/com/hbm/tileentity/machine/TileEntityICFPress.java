package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.inventory.container.ContainerICFPress;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIICFPress;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemICFPellet;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityICFPress extends TileEntityMachineBase implements IFluidStandardReceiverMK2, IGUIProvider, IFluidCopiable {
   public FluidTank[] tanks = new FluidTank[2];
   public int muon;
   public static final int maxMuon = 16;
   protected TilePort.PortDef[] cachedPorts;
   public static boolean[] usedFluid = new boolean[2];
   public static final int[] topBottom = new int[]{0, 1, 2, 3, 4};
   public static final int[] sides = new int[]{0, 1, 2, 3, 5};

   public TileEntityICFPress() {
      super(8);
      this.tanks[0] = new FluidTank(Fluids.DEUTERIUM, 16000);
      this.tanks[1] = new FluidTank(Fluids.TRITIUM, 16000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineICFPress";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidInPorts(this.getReceivingTanks(), TilePort.PortDef.combine(this.getPorts()));
         this.updatePortFIFO();
         this.tanks[0].setType(6, this.slots);
         this.tanks[1].setType(7, this.slots);
         if (this.muon <= 0 && this.slots[2] != null && this.slots[2].getItem() == ModItems.particle_muon) {
            ItemStack container = this.slots[2].getItem().getContainerItem(this.slots[2]);
            boolean canStore = false;
            if (container == null) {
               canStore = true;
            } else if (this.slots[3] == null) {
               this.slots[3] = container.copy();
               canStore = true;
            } else if (this.slots[3].getItem() == container.getItem()
               && this.slots[3].getItemDamage() == container.getItemDamage()
               && this.slots[3].stackSize < this.slots[3].getMaxStackSize()) {
               this.slots[3].stackSize++;
               canStore = true;
            }

            if (canStore) {
               this.muon = 16;
               this.decrStackSize(2, 1);
               this.markDirty();
            }
         }

         this.press();
         this.networkPackNT(15);
      }
   }

   public void press() {
      if (this.slots[0] != null && this.slots[0].getItem() == ModItems.icf_pellet_empty) {
         if (this.slots[1] == null) {
            ItemICFPellet.init();
            ItemICFPellet.EnumICFFuel fuel1 = this.getFuel(this.tanks[0], this.slots[4], 0);
            ItemICFPellet.EnumICFFuel fuel2 = this.getFuel(this.tanks[1], this.slots[5], 1);
            if (fuel1 != null && fuel2 != null && fuel1 != fuel2) {
               this.slots[1] = ItemICFPellet.setup(fuel1, fuel2, this.muon > 0);
               if (this.muon > 0) {
                  this.muon--;
               }

               this.decrStackSize(0, 1);
               if (usedFluid[0]) {
                  this.tanks[0].setFill(this.tanks[0].getFill() - 1000);
               } else {
                  this.decrStackSize(4, 1);
               }

               if (usedFluid[1]) {
                  this.tanks[1].setFill(this.tanks[1].getFill() - 1000);
               } else {
                  this.decrStackSize(5, 1);
               }

               this.markChanged();
            }
         }
      }
   }

   public ItemICFPellet.EnumICFFuel getFuel(FluidTank tank, ItemStack slot, int index) {
      usedFluid[index] = false;
      if (tank.getFill() >= 1000 && ItemICFPellet.fluidMap.containsKey(tank.getTankType())) {
         usedFluid[index] = true;
         return ItemICFPellet.fluidMap.get(tank.getTankType());
      } else if (slot == null) {
         return null;
      } else {
         List<Mats.MaterialStack> mats = Mats.getMaterialsFromItem(slot);
         if (mats != null && mats.size() == 1) {
            Mats.MaterialStack mat = mats.get(0);
            return mat.amount != MaterialShapes.INGOT.q(1) ? null : ItemICFPellet.materialMap.get(mat.material);
         } else {
            return null;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeByte((byte)this.muon);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.muon = buf.readByte();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (stack.getItem() == ModItems.icf_pellet_empty) {
         return slot == 0;
      } else {
         return stack.getItem() == ModItems.particle_muon ? slot == 2 : slot == 4 || slot == 5;
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return side != 0 && side != 1 ? sides : topBottom;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot == 1 || slot == 3;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
      this.muon = nbt.getByte("muon");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
      nbt.setByte("muon", (byte)this.muon);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerICFPress(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIICFPress(player.inventory, this);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }
}
