package com.hbm.tileentity.machine.storage;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerMassStorage;
import com.hbm.inventory.gui.GUIMassStorage;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.util.BufferUtil;
import com.hbm.util.ItemStackUtil;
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
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMassStorage
   extends TileEntityCrateBase
   implements IControlReceiverFilter,
   IRORValueProvider,
   IRORInteractive,
   SimpleComponent,
   CompatHandler.OCComponent {
   private int stack = 0;
   public boolean output = false;
   private int capacity;
   public int redstone = 0;
   @SideOnly(Side.CLIENT)
   public ItemStack type;

   public TileEntityMassStorage() {
      super(3);
   }

   public TileEntityMassStorage(int capacity) {
      this();
      this.capacity = capacity;
   }

   public String getInventoryName() {
      return "container.massStorage";
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         int newRed = this.getStockpile() * 15 / this.capacity;
         if (newRed != this.redstone) {
            this.redstone = newRed;
            this.markDirty();
         }

         if (this.slots[0] != null && this.slots[0].getItem() == ModItems.fluid_barrel_infinite) {
            this.stack = this.getCapacity();
         }

         if (this.getType() == null) {
            this.stack = 0;
         }

         if (this.canInsert(this.slots[0])) {
            int remaining = this.getCapacity() - this.getStockpile();
            int toRemove = Math.min(remaining, this.slots[0].stackSize);
            this.decrStackSize(0, toRemove);
            this.stack += toRemove;
            this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
         }

         if (this.output && this.getType() != null) {
            if (this.slots[2] != null && (!this.slots[2].isItemEqual(this.getType()) || !ItemStack.areItemStackTagsEqual(this.slots[2], this.getType()))) {
               return;
            }

            int amount = Math.min(this.getStockpile(), this.getType().getMaxStackSize());
            if (amount > 0) {
               if (this.slots[2] == null) {
                  this.slots[2] = this.slots[1].copy();
                  this.slots[2].stackSize = amount;
               } else {
                  amount = Math.min(amount, this.slots[2].getMaxStackSize() - this.slots[2].stackSize);
                  this.slots[2].stackSize += amount;
               }

               this.stack -= amount;
            }
         }

         this.networkPackNT(32);
      }
   }

   public boolean canInsert(ItemStack stack) {
      return this.getType() != null
         && this.getStockpile() < this.getCapacity()
         && stack != null
         && stack.isItemEqual(this.getType())
         && ItemStack.areItemStackTagsEqual(stack, this.getType());
   }

   public boolean quickInsert(ItemStack stack) {
      if (!this.canInsert(stack)) {
         return false;
      } else {
         int remaining = this.getCapacity() - this.getStockpile();
         if (remaining < stack.stackSize) {
            return false;
         } else {
            this.stack = this.stack + stack.stackSize;
            stack.stackSize = 0;
            this.markDirty();
            return true;
         }
      }
   }

   public ItemStack quickExtract() {
      if (!this.output) {
         return null;
      } else {
         int amount = this.getType().getMaxStackSize();
         if (this.getStockpile() < amount) {
            return null;
         } else {
            ItemStack result = this.slots[1].copy();
            result.stackSize = amount;
            this.stack -= amount;
            this.markDirty();
            return result;
         }
      }
   }

   public int getTotalStockpile() {
      ItemStack type = this.getType();
      if (type == null) {
         return 0;
      } else {
         int result = this.getStockpile();
         ItemStack inStack = this.slots[0];
         if (inStack != null && ItemStackUtil.areStacksCompatible(type, inStack)) {
            result += inStack.stackSize;
         }

         ItemStack outStack = this.slots[2];
         if (outStack != null && ItemStackUtil.areStacksCompatible(type, outStack)) {
            result += outStack.stackSize;
         }

         return result;
      }
   }

   public int increaseTotalStockpile(int amount, boolean actually) {
      return this.changeTotalStockpile(amount, actually, 1);
   }

   public int decreaseTotalStockpile(int amount, boolean actually) {
      return this.changeTotalStockpile(amount, actually, -1);
   }

   private int changeTotalStockpile(int amount, boolean actually, int sign) {
      ItemStack type = this.getType();
      if (type == null) {
         return amount;
      } else {
         int stockpileAvail = sign > 0 ? this.getCapacity() - this.getStockpile() : this.getStockpile();
         if (amount > 0 && stockpileAvail > 0) {
            int depositStockpile = Math.min(amount, stockpileAvail);
            if (actually) {
               this.stack += sign * depositStockpile;
            }

            amount -= depositStockpile;
         }

         int inputAvail = 0;
         ItemStack inStack = this.slots[0];
         if (inStack != null && ItemStackUtil.areStacksCompatible(type, inStack)) {
            inputAvail = sign > 0 ? inStack.getMaxStackSize() - inStack.stackSize : inStack.stackSize;
         } else if (inStack == null) {
            inputAvail = sign > 0 ? type.getMaxStackSize() : 0;
         }

         if (amount > 0 && inputAvail > 0) {
            int depositInput = Math.min(amount, inputAvail);
            if (actually) {
               if (this.slots[0] == null) {
                  this.slots[0] = this.slots[1].copy();
                  this.slots[0].stackSize = 0;
               }

               this.slots[0].stackSize += sign * depositInput;
               if (this.slots[0].stackSize == 0) {
                  this.slots[0] = null;
               }
            }

            amount -= depositInput;
         }

         int outputAvail = 0;
         ItemStack outStack = this.slots[2];
         if (outStack != null && ItemStackUtil.areStacksCompatible(type, outStack)) {
            outputAvail = sign > 0 ? outStack.getMaxStackSize() - outStack.stackSize : outStack.stackSize;
         } else if (outStack == null) {
            outputAvail = sign > 0 ? type.getMaxStackSize() : 0;
         }

         if (amount > 0 && outputAvail > 0) {
            int depositOutput = Math.min(amount, outputAvail);
            if (actually) {
               if (this.slots[2] == null) {
                  this.slots[2] = this.slots[1].copy();
                  this.slots[2].stackSize = 0;
               }

               this.slots[2].stackSize += sign * depositOutput;
               if (this.slots[2].stackSize == 0) {
                  this.slots[2] = null;
               }
            }

            amount -= depositOutput;
         }

         if (actually) {
            this.markDirty();
         }

         return amount;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.stack);
      buf.writeBoolean(this.output);
      BufferUtil.writeItemStack(buf, this.slots[1]);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.stack = buf.readInt();
      this.output = buf.readBoolean();
      this.type = BufferUtil.readItemStack(buf);
   }

   public int getCapacity() {
      return this.capacity;
   }

   public ItemStack getType() {
      return this.slots[1] == null ? null : this.slots[1].copy();
   }

   public int getStockpile() {
      return this.stack;
   }

   public void setStockpile(int stack) {
      this.stack = stack;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void openInventory() {
      this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.storageOpen", 0.5F, 1.0F);
   }

   @Override
   public void closeInventory() {
      this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.storageClose", 0.5F, 1.0F);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.stack = nbt.getInteger("stack");
      this.output = nbt.getBoolean("output");
      this.capacity = nbt.getInteger("capacity");
      this.redstone = nbt.getByte("redstone");
      if (this.capacity <= 0) {
         this.capacity = 10000;
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("stack", this.stack);
      nbt.setBoolean("output", this.output);
      nbt.setInteger("capacity", this.capacity);
      nbt.setByte("redstone", (byte)this.redstone);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 1024.0;
   }

   @Override
   public void nextMode(int i) {
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("provide") && this.slots[1] != null) {
         if (this.getStockpile() == 0) {
            return;
         }

         int amount = data.getBoolean("provide") ? this.slots[1].getMaxStackSize() : 1;
         amount = Math.min(amount, this.getStockpile());
         if (this.slots[2] != null && (!this.slots[2].isItemEqual(this.getType()) || !ItemStack.areItemStackTagsEqual(this.slots[2], this.getType()))) {
            return;
         }

         if (this.slots[2] == null) {
            this.slots[2] = this.slots[1].copy();
            this.slots[2].stackSize = amount;
         } else {
            amount = Math.min(amount, this.slots[2].getMaxStackSize() - this.slots[2].stackSize);
            this.slots[2].stackSize += amount;
         }

         this.stack -= amount;
      }

      if (data.hasKey("toggle")) {
         this.output = !this.output;
      }

      if (data.hasKey("slot") && this.getStockpile() <= 0) {
         this.setFilterContents(data);
      }
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return !this.isLocked()
         && i == 0
         && (this.getType() == null || this.getType().isItemEqual(itemStack) && ItemStack.areItemStackTagsEqual(itemStack, this.getType()));
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return !this.isLocked() && i == 2;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 2};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMassStorage(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMassStorage(player.inventory, this);
   }

   @Override
   public int[] getFilterSlots() {
      return new int[]{1, 2};
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:type", "VAL:fill", "VAL:fillpercent", "FUN:toggleoutput"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:fill".equals(name)) {
         return "" + this.stack;
      } else if ("VAL:fillpercent".equals(name)) {
         return "" + this.stack * 100 / this.capacity;
      } else if ("VAL:type".equals(name)) {
         return this.slots[1] == null ? "None" : this.slots[1].getDisplayName();
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:toggleoutput".equals(name)) {
         this.output = !this.output;
         this.markDirty();
      }

      return null;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_mass_storage";
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns item amount"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFill(Context context, Arguments args) {
      return new Object[]{this.stack};
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns item capacity"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCapacity(Context context, Arguments args) {
      return new Object[]{this.capacity};
   }

   @Callback(
      direct = true,
      doc = "function():string -- Returns item type"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return this.slots[1] == null ? new Object[]{"None"} : new Object[]{this.slots[1].getDisplayName()};
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Returns output mode"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getOutputMode(Context context, Arguments args) {
      return new Object[]{this.output};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(mode: boolean) -- Sets output mode"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setOutputMode(Context context, Arguments args) {
      this.output = args.checkBoolean(0);
      return new Object[0];
   }
}
