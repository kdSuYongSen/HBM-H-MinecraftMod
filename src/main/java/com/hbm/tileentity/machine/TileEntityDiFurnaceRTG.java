package com.hbm.tileentity.machine;

import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.machine.MachineDiFurnaceRTG;
import com.hbm.inventory.container.ContainerMachineDiFurnaceRTG;
import com.hbm.inventory.gui.GUIMachineDiFurnaceRTG;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.RTGUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityDiFurnaceRTG extends TileEntityMachineBase implements IGUIProvider, IInfoProviderEC {
   public short progress;
   private short processSpeed = 0;
   private static final short timeRequired = 1200;
   private static final int[] rtgIn = new int[]{3, 4, 5, 6, 7, 8};
   private String name;
   public byte sideUpper = 1;
   public byte sideLower = 1;

   public TileEntityDiFurnaceRTG() {
      super(9);
   }

   public boolean canProcess() {
      if ((this.slots[0] == null || this.slots[1] == null) && !this.hasPower()) {
         return false;
      } else {
         ItemStack recipeResult = BlastFurnaceRecipes.getOutput(this.slots[0], this.slots[1]);
         if (recipeResult == null) {
            return false;
         } else if (this.slots[2] == null) {
            return true;
         } else if (!this.slots[2].isItemEqual(recipeResult)) {
            return false;
         } else if (this.slots[2].stackSize + recipeResult.stackSize > this.getInventoryStackLimit()) {
            return false;
         } else {
            return this.slots[2].stackSize < this.getInventoryStackLimit() && this.slots[2].stackSize < this.slots[2].getMaxStackSize()
               ? true
               : this.slots[2].stackSize < recipeResult.getMaxStackSize();
         }
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.canProcess() && this.hasPower()) {
            this.progress = (short)(this.progress + this.processSpeed);
            if (this.progress >= 1200) {
               this.processItem();
               this.progress = 0;
            }
         } else {
            this.progress = 0;
         }

         MachineDiFurnaceRTG.updateBlockState(
            this.isProcessing() || this.canProcess() && this.hasPower(), this.getWorldObj(), this.xCoord, this.yCoord, this.zCoord
         );
         this.networkPackNT(10);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeShort(this.progress);
      buf.writeShort(this.processSpeed);
      buf.writeBytes(new byte[]{this.sideUpper, this.sideLower});
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.progress = buf.readShort();
      this.processSpeed = buf.readShort();
      byte[] bytes = new byte[2];
      buf.readBytes(bytes);
      this.sideUpper = bytes[0];
      this.sideLower = bytes[1];
   }

   private void processItem() {
      if (this.canProcess()) {
         ItemStack recipeOut = BlastFurnaceRecipes.getOutput(this.slots[0], this.slots[1]);
         if (this.slots[2] == null) {
            this.slots[2] = recipeOut.copy();
         } else if (this.slots[2].isItemEqual(recipeOut)) {
            this.slots[2].stackSize = this.slots[2].stackSize + recipeOut.stackSize;
         }

         for (int i = 0; i < 2; i++) {
            if (this.slots[i].stackSize <= 0) {
               this.slots[i] = new ItemStack(this.slots[i].getItem());
            } else {
               this.slots[i].stackSize--;
            }

            if (this.slots[i].stackSize <= 0) {
               this.slots[i] = null;
            }
         }

         this.markDirty();
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getShort("progress");
      this.processSpeed = nbt.getShort("speed");
      byte[] modes = nbt.getByteArray("modes");
      this.sideUpper = modes[0];
      this.sideLower = modes[1];
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setShort("progress", this.progress);
      nbt.setShort("speed", this.processSpeed);
      nbt.setByteArray("modes", new byte[]{this.sideUpper, this.sideLower});
   }

   public int getDiFurnaceProgressScaled(int i) {
      return this.progress * i / 1200;
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      this.slots[i] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }
   }

   @Override
   public void setCustomName(String name) {
      this.name = name;
      this.markDirty();
   }

   public boolean hasPower() {
      this.processSpeed = (short)RTGUtil.updateRTGs(this.slots, rtgIn);
      return this.processSpeed >= 15;
   }

   public int getPower() {
      return this.processSpeed;
   }

   public boolean isProcessing() {
      return this.progress > 0;
   }

   @Override
   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.name : "container.diFurnaceRTG";
   }

   @Override
   public boolean hasCustomInventoryName() {
      return this.name != null && this.name.length() > 0;
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      if (i == 0 && this.sideUpper != j) {
         return false;
      } else {
         return i == 1 && this.sideLower != j ? false : this.isItemValidForSlot(i, itemStack);
      }
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      if (i == 2) {
         return false;
      } else {
         return stack.getItem() instanceof ItemRTGPellet ? i > 2 : !(stack.getItem() instanceof ItemRTGPellet);
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot > 2 ? !(stack.getItem() instanceof ItemRTGPellet) : slot == 2;
   }

   @Override
   public String getName() {
      return "container.diFurnaceRTG";
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineDiFurnaceRTG(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineDiFurnaceRTG(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setLong("fuel", this.getPower());
      data.setInteger("progress", this.progress);
   }
}
