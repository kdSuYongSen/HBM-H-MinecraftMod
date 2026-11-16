package com.hbm.tileentity.network.pneumatic;

import api.hbm.ntl.StackCache;
import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerPneumoStorageExporter;
import com.hbm.inventory.gui.GUIPneumoStorageExporter;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.BobMathUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityPneumoStorageExporter extends TileEntityPneumaticMachineBase implements IRORInteractive, IControlReceiver, IControlReceiverFilter {
   public boolean continuousRequest = false;
   public boolean rorConfiguredMode = false;
   public int requestMode = 0;
   public short[][] rorFilters = new short[9][3];
   public int[] slotDelay = new int[9];
   public static final int SLOT_DELAY = 10;
   public static final int MODE_AS_MUCH_AS_POSSIBLE = 0;
   public static final int MODE_FULL_STACK = 1;
   public static final int MODE_FULL_REQUEST = 2;
   public boolean lastRedstone = false;
   public int[] SLOT_ACCESS = new int[]{9, 10, 11, 12, 13, 14, 15, 16, 17};

   public TileEntityPneumoStorageExporter() {
      super(18);
   }

   @Override
   public String getName() {
      return "container.pneumoStorageExporter";
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot >= 9;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return this.SLOT_ACCESS;
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 9; i++) {
            if (this.slotDelay[i] > 0) {
               this.slotDelay[i]--;
            }
         }

         boolean redstone = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
         if (this.continuousRequest) {
            this.doRequest(false);
         } else if (redstone && !this.lastRedstone) {
            this.doRequest(true);
         }

         this.lastRedstone = redstone;
         this.networkPackNT(15);
      }
   }

   public void doRequest(boolean force) {
      if (this.requestMode != 2) {
         for (int i = 0; i < 9; i++) {
            if (!this.requestSlot(i, force)) {
               this.slotDelay[i] = 10;
            }
         }
      } else {
         if (!force) {
            for (int ix = 0; ix < 9; ix++) {
               short[] filter = this.getFilter(ix);
               if (filter != null && this.slotDelay[ix] > 0) {
                  return;
               }
            }
         }

         for (int ixx = 0; ixx < 9; ixx++) {
            short[] filter = this.getFilter(ixx);
            if (filter != null) {
               int itemId = filter[0];
               Item item = Item.getItemById(itemId);
               int meta = filter[1];
               int requestSize = filter[2];
               int existingSize = 0;
               ItemStack existingStack = this.slots[ixx + 9];
               if (existingStack != null) {
                  if (existingStack.getItem() != item || existingStack.getItemDamage() != meta || existingStack.hasTagCompound()) {
                     this.slotDelay[ixx] = 10;
                     return;
                  }

                  existingSize = existingStack.stackSize;
               }

               ItemStack newStack = new ItemStack(item, 1, meta);
               int capacityLeft = newStack.getMaxStackSize() - existingSize;
               if (capacityLeft < requestSize || this.getAvailability(itemId, meta) < requestSize) {
                  this.slotDelay[ixx] = 10;
                  return;
               }
            }
         }

         for (int ixxx = 0; ixxx < 9; ixxx++) {
            short[] filter = this.getFilter(ixxx);
            if (filter != null) {
               int itemIdx = filter[0];
               Item itemx = Item.getItemById(itemIdx);
               int metax = filter[1];
               int requestSizex = filter[2];
               int existingSizex = 0;
               ItemStack existingStackx = this.slots[ixxx + 9];
               if (existingStackx != null) {
                  existingSizex = existingStackx.stackSize;
               }

               ItemStack newStack = new ItemStack(itemx, 1, metax);
               long hash = StackCache.getStackIdentity(itemIdx, metax, null);
               if (hash != StackCache.getNullIdentity()) {
                  StackCache.CacheSlot cacheSlot = this.cache.cacheSlots.get(hash);
                  if (cacheSlot != null) {
                     this.slots[ixxx + 9] = newStack;
                     this.slots[ixxx + 9].stackSize = existingSizex + (int)this.cache.consumeItemsAndReturnQuantity(newStack, requestSizex);
                  }
               }
            }
         }

         this.markChanged();
      }
   }

   public boolean requestSlot(int slot, boolean force) {
      if (!force && this.slotDelay[slot] > 0) {
         return true;
      } else if (this.cache != null && !this.cache.hasExpired) {
         short[] filter = this.getFilter(slot);
         if (filter == null) {
            return false;
         } else {
            int itemId = filter[0];
            Item item = Item.getItemById(itemId);
            int meta = filter[1];
            int requestSize = filter[2];
            int existingSize = 0;
            ItemStack existingStack = this.slots[slot + 9];
            if (existingStack != null) {
               if (existingStack.getItem() != item || existingStack.getItemDamage() != meta || existingStack.hasTagCompound()) {
                  return false;
               }

               existingSize = existingStack.stackSize;
            }

            ItemStack newStack = new ItemStack(item, 1, meta);
            int capacityLeft = newStack.getMaxStackSize() - existingSize;
            if (capacityLeft < requestSize && this.requestMode != 0) {
               return false;
            } else {
               long hash = StackCache.getStackIdentity(itemId, meta, null);
               if (hash == StackCache.getNullIdentity()) {
                  return false;
               } else {
                  StackCache.CacheSlot cacheSlot = this.cache.cacheSlots.get(hash);
                  if (cacheSlot == null) {
                     return false;
                  } else if (cacheSlot.stacksize < requestSize && this.requestMode != 0) {
                     return false;
                  } else if (cacheSlot.stacksize <= 0L) {
                     return false;
                  } else {
                     int toPull = (int)BobMathUtil.min((long)requestSize, cacheSlot.stacksize, (long)capacityLeft);
                     this.slots[slot + 9] = newStack;
                     this.slots[slot + 9].stackSize = existingSize + (int)this.cache.consumeItemsAndReturnQuantity(newStack, toPull);
                     this.markChanged();
                     return true;
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   public short[] getFilter(int slot) {
      if (this.rorConfiguredMode) {
         return Item.getItemById(this.rorFilters[slot][0]) == null ? null : this.rorFilters[slot];
      } else if (this.slots[slot] != null) {
         ItemStack stack = this.slots[slot];
         return new short[]{(short)Item.getIdFromItem(stack.getItem()), (short)stack.getItemDamage(), (short)stack.stackSize};
      } else {
         return null;
      }
   }

   public long getAvailability(int item, int meta) {
      if (this.cache != null && !this.cache.hasExpired) {
         long hash = StackCache.getStackIdentity(item, meta, null);
         if (hash == StackCache.getNullIdentity()) {
            return 0L;
         } else {
            StackCache.CacheSlot slot = this.cache.cacheSlots.get(hash);
            return slot == null ? 0L : slot.stacksize;
         }
      } else {
         return 0L;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.continuousRequest);
      buf.writeBoolean(this.rorConfiguredMode);
      buf.writeByte((byte)this.requestMode);

      for (int i = 0; i < 9; i++) {
         buf.writeShort(this.rorFilters[i][0]);
         buf.writeShort(this.rorFilters[i][1]);
         buf.writeShort(this.rorFilters[i][2]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.continuousRequest = buf.readBoolean();
      this.rorConfiguredMode = buf.readBoolean();
      this.requestMode = buf.readByte();

      for (int i = 0; i < 9; i++) {
         this.rorFilters[i][0] = buf.readShort();
         this.rorFilters[i][1] = buf.readShort();
         this.rorFilters[i][2] = buf.readShort();
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.continuousRequest = nbt.getBoolean("continuousRequest");
      this.rorConfiguredMode = nbt.getBoolean("rorConfiguredMode");
      this.requestMode = nbt.getByte("requestMode");

      for (int i = 0; i < 9; i++) {
         this.rorFilters[i][0] = nbt.getShort("filter_" + i + "_0");
         this.rorFilters[i][1] = nbt.getShort("filter_" + i + "_1");
         this.rorFilters[i][2] = nbt.getShort("filter_" + i + "_2");
      }

      this.lastRedstone = nbt.getBoolean("lastRedstone");
      this.slotDelay = nbt.getIntArray("slotDelay");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("continuousRequest", this.continuousRequest);
      nbt.setBoolean("rorConfiguredMode", this.rorConfiguredMode);
      nbt.setByte("requestMode", (byte)this.requestMode);

      for (int i = 0; i < 9; i++) {
         nbt.setShort("filter_" + i + "_0", this.rorFilters[i][0]);
         nbt.setShort("filter_" + i + "_1", this.rorFilters[i][1]);
         nbt.setShort("filter_" + i + "_2", this.rorFilters[i][2]);
      }

      nbt.setBoolean("lastRedstone", this.lastRedstone);
      nbt.setIntArray("slotDelay", this.slotDelay);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPneumoStorageExporter(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPneumoStorageExporter(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("continuous")) {
         this.continuousRequest = !this.continuousRequest;
      }

      if (data.hasKey("request")) {
         this.requestMode++;
         if (this.requestMode >= 3) {
            this.requestMode = 0;
         }
      }

      if (data.hasKey("ror")) {
         this.rorConfiguredMode = !this.rorConfiguredMode;
      }

      if (data.hasKey("slot")) {
         this.setFilterContents(data);
      }

      this.markChanged();
   }

   @Override
   public int[] getFilterSlots() {
      return new int[]{0, 9};
   }

   @Override
   public void nextMode(int i) {
   }

   @Override
   public void setFilterContents(NBTTagCompound nbt) {
      int slot = nbt.getInteger("slot");
      int[] filterRange = this.getFilterSlots();
      if (slot >= filterRange[0] && slot < filterRange[1]) {
         NBTTagCompound stack = nbt.getCompoundTag("stack");
         ItemStack item = ItemStack.loadItemStackFromNBT(stack);
         this.setInventorySlotContents(slot, item);
         this.markChanged();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "FUN:setfilter!slot:itemid:itemmeta:amount",
         "FUN:setcontinuous!on/off",
         "FUN:request",
         "FUN:requestslot!slot",
         "FUN:checkavailability!itemid:itemmeta:returnchannel"
      };
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setfilter".equals(name) && params.length == 4) {
         int slot = IRORInteractive.parseInt(params[0], 1, 9) - 1;
         int itemId = IRORInteractive.parseInt(params[1], 0, 32767);
         int meta = IRORInteractive.parseInt(params[2], 0, 32767);
         int amount = IRORInteractive.parseInt(params[3], 1, 64);
         this.rorFilters[slot][0] = (short)itemId;
         this.rorFilters[slot][1] = (short)meta;
         this.rorFilters[slot][2] = (short)amount;
         this.markChanged();
         return null;
      } else if ("FUN:setcontinuous".equals(name) && params.length == 1) {
         this.continuousRequest = IRORInteractive.parseBool(params[0]);
         this.markChanged();
         return null;
      } else if ("FUN:request".equals(name)) {
         this.doRequest(true);
         return null;
      } else if ("FUN:requestslot".equals(name) && params.length == 1) {
         int slot = IRORInteractive.parseInt(params[0], 1, 9) - 1;
         if (!this.requestSlot(slot, true)) {
            this.slotDelay[slot] = 10;
         }

         return null;
      } else if ("FUN:checkavailability".equals(name) && params.length == 3) {
         int itemId = IRORInteractive.parseInt(params[0], 0, 32767);
         int meta = IRORInteractive.parseInt(params[1], 0, 32767);
         String ret = params[2];
         long availability = this.getAvailability(itemId, meta);
         RTTYSystem.broadcast(this.worldObj, ret, availability + "");
         return null;
      } else {
         return null;
      }
   }
}
