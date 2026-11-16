package com.hbm.tileentity.machine;

import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineDiFurnace;
import com.hbm.inventory.container.ContainerDiFurnace;
import com.hbm.inventory.gui.GUIDiFurnace;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityDiFurnace extends TileEntityMachineBase implements IGUIProvider, IInfoProviderEC {
   public int progress;
   public int fuel;
   public static final int maxFuel = 12800;
   public static final int processingSpeed = 400;
   private static final int[] slots_io = new int[]{0, 1, 2, 3};
   public byte sideFuel = 1;
   public byte sideUpper = 1;
   public byte sideLower = 1;

   public TileEntityDiFurnace() {
      super(4);
   }

   @Override
   public String getName() {
      return "container.diFurnace";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return i != 3;
   }

   public boolean hasItemPower(ItemStack stack) {
      return getItemPower(stack) > 0;
   }

   private static int getItemPower(ItemStack stack) {
      if (stack == null) {
         return 0;
      } else {
         Item item = stack.getItem();
         if (item == Items.coal) {
            return 200;
         } else if (item == Item.getItemFromBlock(Blocks.coal_block)) {
            return 2000;
         } else if (item == Item.getItemFromBlock(ModBlocks.block_coke)) {
            return 4000;
         } else if (item == Items.lava_bucket) {
            return 12800;
         } else if (item == Items.blaze_rod) {
            return 1000;
         } else if (item == Items.blaze_powder) {
            return 300;
         } else if (item == ModItems.lignite) {
            return 150;
         } else if (item == ModItems.powder_lignite) {
            return 150;
         } else if (item == ModItems.powder_coal) {
            return 200;
         } else if (item == ModItems.briquette) {
            return 200;
         } else if (item == ModItems.coke) {
            return 400;
         } else {
            return item == ModItems.solid_fuel ? 400 : 0;
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.fuel = nbt.getInteger("powerTime");
      this.progress = nbt.getShort("cookTime");
      byte[] modes = nbt.getByteArray("modes");
      this.sideFuel = modes[0];
      this.sideUpper = modes[1];
      this.sideLower = modes[2];
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("powerTime", this.fuel);
      nbt.setShort("cookTime", (short)this.progress);
      nbt.setByteArray("modes", new byte[]{this.sideFuel, this.sideUpper, this.sideLower});
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slots_io;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      if (i == 0 && this.sideUpper != j) {
         return false;
      } else if (i == 1 && this.sideLower != j) {
         return false;
      } else if (i == 2 && this.sideFuel != j) {
         return false;
      } else {
         return i == 3 ? false : this.isItemValidForSlot(i, itemStack);
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 3;
   }

   public int getDiFurnaceProgressScaled(int i) {
      return this.progress * i / 400;
   }

   public int getPowerRemainingScaled(int i) {
      return this.fuel * i / 12800;
   }

   public boolean canProcess() {
      if (this.slots[0] == null || this.slots[1] == null) {
         return false;
      } else if (!this.hasPower()) {
         return false;
      } else {
         ItemStack output = BlastFurnaceRecipes.getOutput(this.slots[0], this.slots[1]);
         if (output == null) {
            return false;
         } else if (this.slots[3] == null) {
            return true;
         } else {
            return !this.slots[3].isItemEqual(output) ? false : this.slots[3].stackSize + output.stackSize <= this.slots[3].getMaxStackSize();
         }
      }
   }

   private void processItem() {
      ItemStack itemStack = BlastFurnaceRecipes.getOutput(this.slots[0], this.slots[1]);
      if (this.slots[3] == null) {
         this.slots[3] = itemStack.copy();
      } else if (this.slots[3].isItemEqual(itemStack)) {
         this.slots[3].stackSize = this.slots[3].stackSize + itemStack.stackSize;
      }

      for (int i = 0; i < 2; i++) {
         this.decrStackSize(i, 1);
      }
   }

   public boolean hasPower() {
      return this.fuel > 0;
   }

   public boolean isProcessing() {
      return this.progress > 0;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         boolean extension = this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord) == ModBlocks.machine_difurnace_extension;
         boolean markDirty = false;
         if (this.hasItemPower(this.slots[2]) && this.fuel <= 12800 - getItemPower(this.slots[2])) {
            this.fuel = this.fuel + getItemPower(this.slots[2]);
            if (this.slots[2] != null) {
               markDirty = true;
               this.slots[2].stackSize--;
               if (this.slots[2].stackSize == 0) {
                  this.slots[2] = this.slots[2].getItem().getContainerItem(this.slots[2]);
               }
            }
         }

         if (this.canProcess()) {
            this.fuel--;
            this.progress += extension ? 3 : 1;
            if (this.progress >= 400) {
               this.progress -= 400;
               this.processItem();
               markDirty = true;
            }

            if (this.fuel < 0) {
               this.fuel = 0;
            }
         } else {
            this.progress = 0;
         }

         boolean trigger = true;
         if (this.canProcess() && this.progress == 0) {
            trigger = false;
         }

         if (trigger) {
            markDirty = true;
            MachineDiFurnace.updateBlockState(this.progress > 0, this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         }

         this.networkPackNT(15);
         if (markDirty) {
            this.markDirty();
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeShort(this.progress);
      buf.writeShort(this.fuel);
      buf.writeBytes(new byte[]{this.sideFuel, this.sideUpper, this.sideLower});
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.progress = buf.readShort();
      this.fuel = buf.readShort();
      byte[] modes = new byte[3];
      buf.readBytes(modes);
      this.sideFuel = modes[0];
      this.sideUpper = modes[1];
      this.sideLower = modes[2];
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerDiFurnace(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIDiFurnace(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setLong("energy_", this.fuel);
      data.setLong("capacity_", 12800L);
      data.setInteger("progress", this.progress);
   }
}
