package com.hbm.inventory.container;

import api.hbm.ntl.StackCache;
import com.hbm.inventory.SlotNonRetarded;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.ContainerNBTCommsPacket;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess;
import com.hbm.util.EnumUtil;
import com.hbm.util.InventoryUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class ContainerPneumoStorageAccess extends Container implements ICustomPayloadReceiver {
   protected TileEntityPneumoStorageAccess access;
   protected ContainerPneumoStorageAccess.InventoryPneumoStorageAccess inventory;
   protected EntityPlayer player;
   protected String searchString = "";
   public static boolean detailedSearch = false;
   protected LinkedHashMap<Long, ContainerPneumoStorageAccess.CacheSlotDummy> cachedEntries = new LinkedHashMap<>();
   public LinkedList<NBTTagCompound> s2cQueue = new LinkedList<>();
   public static final int GRID_SIZE = 48;
   public static final int DELTAS_PER_MSG = 48;
   public static final int SLOT_CLICK_ID_REFRESH = -666;
   public static final int SLOT_CLICK_ID_RESYNC = -667;
   public int listingStart = 0;
   public int listingSize = 0;
   public long[] previousStackSizes = new long[48];
   public static final Comparator<ContainerPneumoStorageAccess.CacheSlotDummy> SORT_BY_STACK_SIZE = new Comparator<ContainerPneumoStorageAccess.CacheSlotDummy>() {
      public int compare(ContainerPneumoStorageAccess.CacheSlotDummy o1, ContainerPneumoStorageAccess.CacheSlotDummy o2) {
         if (o1.stacksize > o2.stacksize) {
            return -1;
         } else if (o1.stacksize < o2.stacksize) {
            return 1;
         } else if (o1.itemId < o2.itemId) {
            return -1;
         } else if (o1.itemId > o2.itemId) {
            return 1;
         } else if (o1.meta < o2.meta) {
            return -1;
         } else if (o1.meta > o2.meta) {
            return 1;
         } else if (o1.nbt == null && o2.nbt != null) {
            return -1;
         } else {
            return o1.nbt != null && o2.nbt == null ? 1 : 0;
         }
      }
   };
   public static final Comparator<ContainerPneumoStorageAccess.CacheSlotDummy> SORT_BY_ID = new Comparator<ContainerPneumoStorageAccess.CacheSlotDummy>() {
      public int compare(ContainerPneumoStorageAccess.CacheSlotDummy o1, ContainerPneumoStorageAccess.CacheSlotDummy o2) {
         if (o1.itemId < o2.itemId) {
            return -1;
         } else if (o1.itemId > o2.itemId) {
            return 1;
         } else if (o1.meta < o2.meta) {
            return -1;
         } else if (o1.meta > o2.meta) {
            return 1;
         } else if (o1.stacksize > o2.stacksize) {
            return -1;
         } else if (o1.stacksize < o2.stacksize) {
            return 1;
         } else if (o1.nbt == null && o2.nbt != null) {
            return -1;
         } else {
            return o1.nbt != null && o2.nbt == null ? 1 : 0;
         }
      }
   };
   public static final Comparator<ContainerPneumoStorageAccess.CacheSlotDummy> SORT_BY_INTERNAL = new Comparator<ContainerPneumoStorageAccess.CacheSlotDummy>() {
      public int compare(ContainerPneumoStorageAccess.CacheSlotDummy o1, ContainerPneumoStorageAccess.CacheSlotDummy o2) {
         String name1 = o1.displayStack.getItem().getUnlocalizedName(o1.displayStack);
         String name2 = o2.displayStack.getItem().getUnlocalizedName(o2.displayStack);
         int compare = name1.compareToIgnoreCase(name2);
         return compare != 0 ? compare : ContainerPneumoStorageAccess.SORT_BY_ID.compare(o1, o2);
      }
   };
   public static final Comparator<ContainerPneumoStorageAccess.CacheSlotDummy> SORT_BY_LOCALIZED = new Comparator<ContainerPneumoStorageAccess.CacheSlotDummy>() {
      public int compare(ContainerPneumoStorageAccess.CacheSlotDummy o1, ContainerPneumoStorageAccess.CacheSlotDummy o2) {
         String name1 = o1.displayStack.getItem().getItemStackDisplayName(o1.displayStack);
         String name2 = o2.displayStack.getItem().getItemStackDisplayName(o2.displayStack);
         int compare = name1.compareToIgnoreCase(name2);
         return compare != 0 ? compare : ContainerPneumoStorageAccess.SORT_BY_ID.compare(o1, o2);
      }
   };
   protected static Comparator<ContainerPneumoStorageAccess.CacheSlotDummy> sorter = SORT_BY_STACK_SIZE;

   public void setSorter(Comparator<ContainerPneumoStorageAccess.CacheSlotDummy> sorter) {
      this.listingStart = 0;
      ContainerPneumoStorageAccess.sorter = sorter;
      this.rebuildClientIndex();
   }

   public void setSearchString(String search) {
      this.listingStart = 0;
      this.searchString = search.toLowerCase(Locale.US);
      this.rebuildClientIndex();
   }

   public int getStackCount() {
      return this.listingSize;
   }

   public void pushNewItem(ItemStack zeroStack, long amount) {
      NBTTagCompound data = new NBTTagCompound();
      data.setByte("type", (byte)ContainerPneumoStorageAccess.DeltaType.NEW_TYPE.ordinal());
      zeroStack.writeToNBT(data);
      data.setLong("amount", amount);
      this.s2cQueue.add(data);
   }

   public void updateCount(long hash, long amount) {
      NBTTagCompound data = new NBTTagCompound();
      data.setByte("type", (byte)ContainerPneumoStorageAccess.DeltaType.COUNT_CHANGE.ordinal());
      data.setLong("hash", hash);
      data.setLong("amount", amount);
      this.s2cQueue.add(data);
   }

   public void processDeltasAndSync(EntityPlayerMP playerMP) {
      if (!this.s2cQueue.isEmpty()) {
         NBTTagList list = null;

         while (!this.s2cQueue.isEmpty()) {
            if (list == null) {
               list = new NBTTagList();
            }

            list.appendTag((NBTBase)this.s2cQueue.removeFirst());
            if (list.tagCount() >= 48) {
               this.bonVoyage(list, playerMP);
               list = null;
            }
         }

         if (list != null) {
            this.bonVoyage(list, playerMP);
         }
      }
   }

   public void bonVoyage(NBTTagList list, EntityPlayerMP playerMP) {
      NBTTagCompound masterTag = new NBTTagCompound();
      masterTag.setTag("list", list);
      PacketDispatcher.wrapper.sendTo(new ContainerNBTCommsPacket(playerMP.currentWindowId, masterTag), playerMP);
   }

   public void checkAndSyncCache() {
      if (this.access.cache != null && !this.access.cache.hasExpired) {
         for (Entry<Long, ContainerPneumoStorageAccess.CacheSlotDummy> entry : this.cachedEntries.entrySet()) {
            if (entry.getValue().stacksize != 0L && !this.access.cache.cacheSlots.containsKey(entry.getKey())) {
               this.updateCount(entry.getKey(), 0L);
               entry.getValue().stacksize = 0L;
            }
         }

         for (Entry<Long, StackCache.CacheSlot> entryx : this.access.cache.cacheSlots.entrySet()) {
            Long hash = entryx.getKey();
            if (hash != StackCache.getNullIdentity()) {
               ContainerPneumoStorageAccess.CacheSlotDummy existingCache = this.cachedEntries.get(hash);
               StackCache.CacheSlot properCache = entryx.getValue();
               if (existingCache != null) {
                  if (existingCache.stacksize != properCache.stacksize) {
                     this.updateCount(hash, properCache.stacksize);
                     existingCache.stacksize = properCache.stacksize;
                  }
               } else {
                  existingCache = new ContainerPneumoStorageAccess.CacheSlotDummy(properCache);
                  existingCache.stacksize = properCache.stacksize;
                  this.cachedEntries.put(hash, existingCache);
                  this.pushNewItem(existingCache.displayStack, existingCache.stacksize);
               }
            }
         }

         if (this.player instanceof EntityPlayerMP) {
            this.processDeltasAndSync((EntityPlayerMP)this.player);
         }
      }
   }

   public ContainerPneumoStorageAccess(InventoryPlayer invPlayer, TileEntityPneumoStorageAccess access) {
      this.access = access;
      this.inventory = new ContainerPneumoStorageAccess.InventoryPneumoStorageAccess(access);
      this.player = invPlayer.player;
      int hOffset = 34;

      for (int i = 0; i < 6; i++) {
         for (int j = 0; j < 8; j++) {
            this.addSlotToContainer(new ContainerPneumoStorageAccess.SlotPneumo(this.inventory, j + i * 8, 8 + j * 18 + hOffset, 17 + i * 18));
         }
      }

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new SlotNonRetarded(invPlayer, j + i * 9 + 9, 8 + j * 18 + hOffset, 169 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new SlotNonRetarded(invPlayer, i, 8 + i * 18 + hOffset, 227));
      }
   }

   public ItemStack slotClick(int index, int button, int mode, EntityPlayer player) {
      if (mode == 6) {
         return null;
      } else if (index == -666) {
         this.listingStart = mode;
         this.detectAndSendChanges();
         return null;
      } else {
         boolean client = player.worldObj.isRemote;
         if (index == -667) {
            if (!client) {
               this.cachedEntries.clear();
               NBTTagCompound data = new NBTTagCompound();
               data.setByte("type", (byte)ContainerPneumoStorageAccess.DeltaType.RESET.ordinal());
               this.s2cQueue.add(data);
               this.detectAndSendChanges();
            }

            return null;
         } else {
            boolean leftClick = button == 0 && mode == 0;
            boolean rightClick = button == 1 && mode == 0;
            boolean shiftClick = button == 0 && mode == 1;
            if (index >= 0 && index < 48) {
               if (!client) {
                  return null;
               } else {
                  ContainerPneumoStorageAccess.SlotPneumo slot = (ContainerPneumoStorageAccess.SlotPneumo)this.getSlot(index);
                  long hash = StackCache.getStackIdentity(slot.getStack());
                  ItemStack held = player.inventory.getItemStack();
                  long heldHash = StackCache.getStackIdentity(held);
                  if (leftClick) {
                     if (held != null && hash != heldHash) {
                        held = null;
                     } else if (held != null && hash == heldHash) {
                        held.stackSize = (int)(held.stackSize + slot.amount);
                        held.stackSize = Math.min(held.stackSize, held.getMaxStackSize());
                     } else if (held == null && slot.getHasStack()) {
                        held = slot.getStack().copy();
                        held.stackSize = (int)Math.min(slot.amount, (long)held.getMaxStackSize());
                     }

                     this.player.inventory.setItemStack(held);
                     this.sendClickToServer(ContainerPneumoStorageAccess.ClickType.LEFT_CLICK, hash);
                     return null;
                  } else if (!rightClick) {
                     if (shiftClick) {
                        this.sendClickToServer(ContainerPneumoStorageAccess.ClickType.SHIFT_CLICK, hash);
                     }

                     return null;
                  } else {
                     if (held != null && hash != heldHash) {
                        held.stackSize--;
                     } else if (held != null && hash == heldHash) {
                        held.stackSize++;
                        held.stackSize = Math.min(held.stackSize, held.getMaxStackSize());
                     } else if (held == null && slot.getHasStack()) {
                        held = slot.getStack().copy();
                        held.stackSize = 1;
                     }

                     if (held != null && held.stackSize <= 0) {
                        held = null;
                     }

                     this.player.inventory.setItemStack(held);
                     this.sendClickToServer(ContainerPneumoStorageAccess.ClickType.RIGHT_CLICK, hash);
                     return null;
                  }
               }
            } else {
               if (index >= 48 && index < this.inventorySlots.size()) {
                  Slot slot = this.getSlot(index);
                  if (shiftClick && slot.getHasStack()) {
                     ItemStack stack = slot.getStack().copy();
                     if (this.access.cache != null && !this.access.cache.hasExpired) {
                        StackCache cache = this.access.cache;
                        int remainder = (int)cache.addItemsAndReturnQuantity(stack, stack.stackSize);
                        slot.decrStackSize(stack.stackSize - remainder);
                        if (remainder <= 0) {
                           slot.putStack(null);
                        }

                        slot.onSlotChanged();
                        this.detectAndSendChanges();
                        return null;
                     }

                     return null;
                  }
               }

               return super.slotClick(index, button, mode, player);
            }
         }
      }
   }

   public void sendClickToServer(ContainerPneumoStorageAccess.ClickType type, long hash) {
      NBTTagCompound data = new NBTTagCompound();
      data.setByte("type", (byte)type.ordinal());
      data.setLong("hash", hash);
      PacketDispatcher.wrapper.sendToServer(new ContainerNBTCommsPacket(this.windowId, data));
   }

   public void detectAndSendChanges() {
      for (int i = 48; i < this.inventorySlots.size(); i++) {
         ItemStack stack0 = ((Slot)this.inventorySlots.get(i)).getStack();
         ItemStack stack1 = (ItemStack)this.inventoryItemStacks.get(i);
         if (!ItemStack.areItemStacksEqual(stack1, stack0)) {
            stack1 = stack0 == null ? null : stack0.copy();
            this.inventoryItemStacks.set(i, stack1);

            for (int j = 0; j < this.crafters.size(); j++) {
               ((ICrafting)this.crafters.get(j)).sendSlotContents(this, i, stack1);
            }
         }
      }

      boolean isServer = !this.access.getWorldObj().isRemote;
      if (isServer) {
         this.checkAndSyncCache();
      } else {
         this.rebuildClientIndex();
      }
   }

   @SideOnly(Side.CLIENT)
   public void putStackInSlot(int index, ItemStack stack) {
      if (index >= 48) {
         super.putStackInSlot(index, stack);
      }
   }

   @SideOnly(Side.CLIENT)
   public void putStacksInSlots(ItemStack[] stacks) {
      for (int i = 48; i < stacks.length; i++) {
         this.getSlot(i).putStack(stacks[i]);
      }
   }

   public boolean canInteractWith(EntityPlayer player) {
      return !this.access.isInvalid() && this.access.getDistanceFrom(player.posX, player.posY, player.posZ) <= 225.0;
   }

   @Override
   public void acceptData(Side side, int windowId, NBTTagCompound data) {
      if (windowId == this.windowId) {
         if (side == Side.CLIENT) {
            NBTTagList list = data.getTagList("list", 10);

            for (int i = 0; i < list.tagCount(); i++) {
               NBTTagCompound line = list.getCompoundTagAt(i);
               ContainerPneumoStorageAccess.DeltaType type = EnumUtil.grabEnumSafely(ContainerPneumoStorageAccess.DeltaType.class, line.getByte("type"));
               if (type == ContainerPneumoStorageAccess.DeltaType.RESET) {
                  this.cachedEntries.clear();
               } else if (type == ContainerPneumoStorageAccess.DeltaType.NEW_TYPE) {
                  ItemStack stack = ItemStack.loadItemStackFromNBT(line);
                  long amount = line.getLong("amount");
                  long hash = StackCache.getStackIdentity(stack);
                  ContainerPneumoStorageAccess.CacheSlotDummy dummy = new ContainerPneumoStorageAccess.CacheSlotDummy(stack, amount);
                  this.cachedEntries.put(hash, dummy);
               } else if (type == ContainerPneumoStorageAccess.DeltaType.COUNT_CHANGE) {
                  long hash = line.getLong("hash");
                  ContainerPneumoStorageAccess.CacheSlotDummy dummy = this.cachedEntries.get(hash);
                  if (dummy != null) {
                     dummy.stacksize = line.getLong("amount");
                  }
               }
            }

            this.rebuildClientIndex();
         } else {
            if (this.access.cache == null || this.access.cache.hasExpired) {
               return;
            }

            ContainerPneumoStorageAccess.ClickType type = EnumUtil.grabEnumSafely(ContainerPneumoStorageAccess.ClickType.class, data.getByte("type"));
            long hash = data.getLong("hash");
            ContainerPneumoStorageAccess.CacheSlotDummy cache = this.cachedEntries.get(hash);
            ItemStack held = this.player.inventory.getItemStack();
            long heldHash = StackCache.getStackIdentity(held);
            if (type == ContainerPneumoStorageAccess.ClickType.LEFT_CLICK || type == ContainerPneumoStorageAccess.ClickType.RIGHT_CLICK) {
               if (hash != heldHash && held != null) {
                  int toDeposit = type == ContainerPneumoStorageAccess.ClickType.LEFT_CLICK ? held.stackSize : 1;
                  held.stackSize -= toDeposit;
                  held.stackSize = held.stackSize + (int)this.access.cache.addItemsAndReturnQuantity(held, toDeposit);
                  this.player.inventory.setItemStack(held.stackSize > 0 ? held : null);
                  ((EntityPlayerMP)this.player).updateHeldItem();
                  this.detectAndSendChanges();
                  return;
               }

               if (cache != null && (held == null || hash == heldHash)) {
                  ItemStack stack = cache.displayStack.copy();
                  int alreadyHeld = held == null ? 0 : held.stackSize;
                  int capacity = stack.getMaxStackSize() - alreadyHeld;
                  if (type == ContainerPneumoStorageAccess.ClickType.RIGHT_CLICK && capacity > 1) {
                     capacity = 1;
                  }

                  int toGrab = (int)Math.min((long)capacity, cache.stacksize);
                  int grabbed = (int)this.access.cache.consumeItemsAndReturnQuantity(stack, toGrab);
                  stack.stackSize = alreadyHeld + grabbed;
                  this.player.inventory.setItemStack(stack.stackSize > 0 ? stack : null);
                  ((EntityPlayerMP)this.player).updateHeldItem();
                  this.detectAndSendChanges();
                  return;
               }
            }

            if (type == ContainerPneumoStorageAccess.ClickType.SHIFT_CLICK && cache != null) {
               ItemStack stack = cache.displayStack.copy();
               stack.stackSize = (int)this.access.cache.consumeItemsAndReturnQuantity(stack, this.getInventorySpace(stack));
               InventoryUtil.tryAddItemToInventory(this.player.inventory.mainInventory, stack);
               this.detectAndSendChanges();
               return;
            }
         }
      }
   }

   public int getInventorySpace(ItemStack stack) {
      int space = 0;

      for (ItemStack existing : this.player.inventory.mainInventory) {
         if (existing == null) {
            return stack.getMaxStackSize();
         }

         if (InventoryUtil.doesStackDataMatch(existing, stack)) {
            space += Math.max(existing.getMaxStackSize() - existing.stackSize, 0);
         }
      }

      return Math.min(space, stack.getMaxStackSize());
   }

   public void rebuildClientIndex() {
      List<ContainerPneumoStorageAccess.CacheSlotDummy> cacheSlots = new ArrayList<>(this.cachedEntries.size());
      cacheSlots.addAll(this.cachedEntries.values());
      cacheSlots.removeIf(x -> x.stacksize <= 0L);
      if (this.searchString != null && !this.searchString.isEmpty()) {
         if (!detailedSearch) {
            cacheSlots.removeIf(x -> !x.displayStack.getDisplayName().toLowerCase(Locale.US).contains(this.searchString));
         } else {
            cacheSlots.removeIf(x -> {
               boolean contains = x.displayStack.getDisplayName().toLowerCase(Locale.US).contains(this.searchString);
               List<String> toolTip = new ArrayList<>();
               if (!contains) {
                  x.displayStack.getItem().addInformation(x.displayStack, MainRegistry.proxy.me(), toolTip, MainRegistry.proxy.advancedTooltips());

                  for (String string : toolTip) {
                     if (string.toLowerCase(Locale.US).contains(this.searchString)) {
                        contains = true;
                        break;
                     }
                  }
               }

               return !contains;
            });
         }
      }

      this.listingSize = cacheSlots.size();
      Collections.sort(cacheSlots, sorter);
      int size = cacheSlots.size();
      int offset = this.listingStart * 8;

      for (int i = 0; i < this.inventory.slots.length; i++) {
         int grabIndex = offset + i;
         if (grabIndex < size) {
            ContainerPneumoStorageAccess.CacheSlotDummy cacheSlot = cacheSlots.get(grabIndex);
            ContainerPneumoStorageAccess.SlotPneumo slot = (ContainerPneumoStorageAccess.SlotPneumo)this.inventorySlots.get(i);
            if (cacheSlot.displayStack != null) {
               slot.putStack(cacheSlot.displayStack.copy());
               slot.amount = cacheSlot.stacksize;
            } else {
               slot.putStack(null);
               slot.amount = 0L;
            }
         } else {
            this.inventory.slots[i] = null;
         }
      }
   }

   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      return null;
   }

   public static class CacheSlotDummy {
      public final ItemStack displayStack;
      public long stacksize;
      public final int itemId;
      public final int meta;
      public final NBTTagCompound nbt;

      public CacheSlotDummy(ItemStack displayStack, long stacksize) {
         this.displayStack = displayStack;
         this.stacksize = stacksize;
         this.itemId = Item.getIdFromItem(displayStack.getItem());
         this.meta = displayStack.getItemDamage();
         if (displayStack.hasTagCompound()) {
            this.nbt = (NBTTagCompound)displayStack.stackTagCompound.copy();
         } else {
            this.nbt = null;
         }
      }

      public CacheSlotDummy(StackCache.CacheSlot original) {
         this(original.displayStack.copy(), original.stacksize);
      }
   }

   public static enum ClickType {
      LEFT_CLICK,
      RIGHT_CLICK,
      SHIFT_CLICK;
   }

   public static enum DeltaType {
      NEW_TYPE,
      COUNT_CHANGE,
      RESET;
   }

   public static class InventoryPneumoStorageAccess implements IInventory {
      public StackCache cache;
      public ItemStack[] slots = new ItemStack[this.getSizeInventory()];

      public InventoryPneumoStorageAccess(TileEntityPneumoStorageAccess access) {
         this.cache = access.cache;
      }

      public int getSizeInventory() {
         return 48;
      }

      public ItemStack getStackInSlot(int slot) {
         return this.slots[slot];
      }

      public int getInventoryStackLimit() {
         return 1;
      }

      public ItemStack decrStackSize(int slot, int amount) {
         return null;
      }

      public void setInventorySlotContents(int slot, ItemStack stack) {
         this.slots[slot] = stack;
      }

      public ItemStack getStackInSlotOnClosing(int slot) {
         if (this.slots[slot] != null) {
            ItemStack stack = this.slots[slot];
            this.slots[slot] = null;
            return stack;
         } else {
            return null;
         }
      }

      public String getInventoryName() {
         return "null";
      }

      public boolean hasCustomInventoryName() {
         return false;
      }

      public boolean isItemValidForSlot(int slot, ItemStack stack) {
         return false;
      }

      public void markDirty() {
      }

      public boolean isUseableByPlayer(EntityPlayer player) {
         return true;
      }

      public void openInventory() {
      }

      public void closeInventory() {
      }
   }

   public static class SlotPneumo extends SlotNonRetarded {
      public long amount;

      public SlotPneumo(IInventory inventory, int id, int x, int y) {
         super(inventory, id, x, y);
      }

      public boolean canTakeStack(EntityPlayer player) {
         return true;
      }
   }
}
