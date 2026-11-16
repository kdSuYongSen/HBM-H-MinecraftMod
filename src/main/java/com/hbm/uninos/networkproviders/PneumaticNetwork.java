package com.hbm.uninos.networkproviders;

import api.hbm.ntl.ISlotMonitorProvider;
import api.hbm.ntl.StackCache;
import com.hbm.tileentity.machine.TileEntityMachineAutocrafter;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import com.hbm.uninos.NodeNet;
import com.hbm.util.BobMathUtil;
import com.hbm.util.ItemStackUtil;
import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

public class PneumaticNetwork extends NodeNet {
   public static final byte SEND_FIRST = 0;
   public static final byte SEND_LAST = 1;
   public static final byte SEND_RANDOM = 2;
   public static final byte RECEIVE_ROBIN = 0;
   public static final byte RECEIVE_RANDOM = 1;
   public Random rand = new Random();
   protected static final int timeout = 1000;
   public static final int ITEMS_PER_TRANSFER = 64;
   public HashMap<IInventory, Tuple.Triplet<ForgeDirection, Long, TileEntityPneumoTube>> receivers = new HashMap<>();
   public LinkedHashSet<StackCache> accessors = new LinkedHashSet<>();
   public LinkedHashSet<ISlotMonitorProvider> storages = new LinkedHashSet<>();

   @Override
   public void destroy() {
      super.destroy();
      this.receivers.clear();

      for (StackCache cache : this.accessors) {
         cache.dissolveCache();
      }

      this.accessors.clear();
      this.storages.clear();
   }

   public void addReceiver(IInventory inventory, ForgeDirection pipeDir, TileEntityPneumoTube endpoint) {
      this.receivers.put(inventory, new Tuple.Triplet<>(pipeDir, System.currentTimeMillis(), endpoint));
   }

   public void addStackCache(StackCache accessor) {
      if (this.accessors.add(accessor)) {
         for (ISlotMonitorProvider storage : this.storages) {
            storage.onNewCacheHasJoined(accessor, this);
         }
      }
   }

   public void addStorage(ISlotMonitorProvider storage) {
      if (this.storages.add(storage)) {
         for (StackCache accessor : this.accessors) {
            storage.onNewCacheHasJoined(accessor, this);
         }
      }
   }

   @Override
   public void update() {
      long timestamp = System.currentTimeMillis();
      this.receivers.entrySet().removeIf(x -> timestamp - x.getValue().getY() > 1000L || NodeNet.isBadLink(x.getKey()));
      this.accessors.removeIf(x -> x.hasExpired);
   }

   public boolean send(IInventory source, TileEntityPneumoTube tube, ForgeDirection accessDir, int sendOrder, int receiveOrder, int maxRange, int nextReceiver) {
      long timestamp = System.currentTimeMillis();
      this.receivers.entrySet().removeIf(x -> timestamp - x.getValue().getY() > 1000L || NodeNet.isBadLink(x.getKey()));
      if (this.receivers.isEmpty()) {
         return false;
      } else {
         int sourceSide = accessDir.ordinal();
         int[] sourceSlotAccess = getSlotAccess(source, sourceSide);
         if (sendOrder == 1) {
            BobMathUtil.reverseIntArray(sourceSlotAccess);
         }

         if (sendOrder == 2) {
            BobMathUtil.shuffleIntArray(sourceSlotAccess);
         }

         ISidedInventory sidedSource = source instanceof ISidedInventory ? (ISidedInventory)source : null;
         boolean hasItem = false;

         for (int i : sourceSlotAccess) {
            ItemStack stack = source.getStackInSlot(i);
            if (stack != null && (sidedSource == null || sidedSource.canExtractItem(i, stack, sourceSide))) {
               boolean match = tube.matchesFilter(stack);
               if ((!match || tube.whitelist) && (match || !tube.whitelist)) {
                  hasItem = true;
                  break;
               }
            }
         }

         if (!hasItem) {
            return false;
         } else {
            PneumaticNetwork.ReceiverComparator comparator = new PneumaticNetwork.ReceiverComparator(tube);
            List<Entry<IInventory, Tuple.Triplet<ForgeDirection, Long, TileEntityPneumoTube>>> receiverList = new ArrayList<>(this.receivers.size());
            receiverList.addAll(this.receivers.entrySet());
            if (receiveOrder == 0) {
               receiverList.sort(comparator);
            }

            if (receiveOrder == 1) {
               Collections.shuffle(receiverList);
            }

            TileEntity tile1 = source instanceof TileEntity ? (TileEntity)source : null;
            int attempts = 0;
            int maxAttempts = Math.min(receiverList.size(), 5);

            label229:
            while (attempts < maxAttempts) {
               int index = receiveOrder == 0 ? (nextReceiver + attempts) % receiverList.size() : attempts;
               Entry<IInventory, Tuple.Triplet<ForgeDirection, Long, TileEntityPneumoTube>> candidate = receiverList.get(index);
               label155:
               if (candidate.getKey() == source) {
                  attempts++;
               } else if (NodeNet.isBadLink(candidate.getKey())) {
                  this.receivers.remove(candidate.getKey());
                  attempts++;
               } else {
                  IInventory dest = candidate.getKey();
                  TileEntityPneumoTube endpointTile = candidate.getValue().getZ();
                  TileEntity tile2 = dest instanceof TileEntity ? (TileEntity)dest : null;
                  if (tile1 != null && tile2 != null) {
                     int sq = (tile1.xCoord - tile2.xCoord) * (tile1.xCoord - tile2.xCoord)
                        + (tile1.yCoord - tile2.yCoord) * (tile1.yCoord - tile2.yCoord)
                        + (tile1.zCoord - tile2.zCoord) * (tile1.zCoord - tile2.zCoord);
                     if (sq > maxRange * maxRange) {
                        attempts++;
                        continue;
                     }
                  }

                  ISidedInventory sidedDest = dest instanceof ISidedInventory ? (ISidedInventory)dest : null;
                  int destSide = candidate.getValue().getX().getOpposite().ordinal();
                  int[] destSlotAccess = getSlotAccess(dest, destSide);
                  int itemsLeftToSend = 64;
                  int itemHardCap = dest instanceof TileEntityMachineAutocrafter ? 1 : 64;
                  boolean didSomething = false;

                  for (int sourceIndex : sourceSlotAccess) {
                     ItemStack sourceStack = source.getStackInSlot(sourceIndex);
                     if (sourceStack != null && (sidedSource == null || sidedSource.canExtractItem(sourceIndex, sourceStack, sourceSide))) {
                        boolean match = tube.matchesFilter(sourceStack);
                        if ((!match || tube.whitelist) && (match || !tube.whitelist)) {
                           if (endpointTile != null && endpointTile != tube) {
                              match = endpointTile.matchesFilter(sourceStack);
                              if (match && !endpointTile.whitelist || !match && endpointTile.whitelist) {
                                 continue;
                              }
                           }

                           int proportionalValue = MathHelper.clamp_int(64 / sourceStack.getMaxStackSize(), 1, 64);

                           for (int destIndex : destSlotAccess) {
                              ItemStack destStack = dest.getStackInSlot(destIndex);
                              if (destStack != null && ItemStackUtil.areStacksCompatible(sourceStack, destStack)) {
                                 int toMove = BobMathUtil.min(
                                    sourceStack.stackSize,
                                    destStack.getMaxStackSize() - destStack.stackSize,
                                    dest.getInventoryStackLimit() - destStack.stackSize,
                                    itemsLeftToSend / proportionalValue,
                                    itemHardCap
                                 );
                                 if (toMove > 0) {
                                    ItemStack checkStack = destStack.copy();
                                    checkStack.stackSize += toMove;
                                    if (dest.isItemValidForSlot(destIndex, checkStack)
                                       && (sidedDest == null || sidedDest.canInsertItem(destIndex, checkStack, destSide))) {
                                       sourceStack.stackSize -= toMove;
                                       if (sourceStack.stackSize <= 0) {
                                          source.setInventorySlotContents(sourceIndex, null);
                                       }

                                       destStack.stackSize += toMove;
                                       itemsLeftToSend -= toMove * proportionalValue;
                                       didSomething = true;
                                       if (itemsLeftToSend <= 0) {
                                          break;
                                       }
                                    }
                                 }
                              }
                           }

                           if (itemsLeftToSend > 0 && sourceStack.stackSize > 0) {
                              for (int destIndexx : destSlotAccess) {
                                 if (dest.getStackInSlot(destIndexx) == null) {
                                    int toMove = BobMathUtil.min(
                                       sourceStack.stackSize, dest.getInventoryStackLimit(), itemsLeftToSend / proportionalValue, itemHardCap
                                    );
                                    if (toMove > 0) {
                                       ItemStack checkStack = sourceStack.copy();
                                       checkStack.stackSize = toMove;
                                       if (dest.isItemValidForSlot(destIndexx, checkStack)
                                          && (sidedDest == null || sidedDest.canInsertItem(destIndexx, checkStack, destSide))) {
                                          ItemStack newStack = sourceStack.copy();
                                          newStack.stackSize = toMove;
                                          sourceStack.stackSize -= toMove;
                                          if (sourceStack.stackSize <= 0) {
                                             source.setInventorySlotContents(sourceIndex, null);
                                          }

                                          dest.setInventorySlotContents(destIndexx, newStack);
                                          itemsLeftToSend -= toMove * proportionalValue;
                                          didSomething = true;
                                          if (itemsLeftToSend <= 0) {
                                             break;
                                          }
                                       }
                                    }
                                 }
                              }
                           }

                           if (itemsLeftToSend <= 0) {
                              if (didSomething) {
                                 source.markDirty();
                                 dest.markDirty();
                                 return true;
                              }

                              attempts++;
                              continue label229;
                           }
                        }
                     }
                  }
                  break label155;
               }
            }

            return false;
         }
      }
   }

   public static int[] getSlotAccess(IInventory inventory, int dir) {
      if (inventory instanceof ISidedInventory) {
         int[] slotAccess = ((ISidedInventory)inventory).getAccessibleSlotsFromSide(dir);
         return Arrays.copyOf(slotAccess, slotAccess.length);
      } else {
         int[] slotAccess = new int[inventory.getSizeInventory()];
         int i = 0;

         while (i < inventory.getSizeInventory()) {
            slotAccess[i] = i++;
         }

         return slotAccess;
      }
   }

   public static class ReceiverComparator implements Comparator<Entry<IInventory, Tuple.Triplet<ForgeDirection, Long, TileEntityPneumoTube>>> {
      private TileEntityPneumoTube origin;

      public ReceiverComparator(TileEntityPneumoTube origin) {
         this.origin = origin;
      }

      public int compare(
         Entry<IInventory, Tuple.Triplet<ForgeDirection, Long, TileEntityPneumoTube>> o1,
         Entry<IInventory, Tuple.Triplet<ForgeDirection, Long, TileEntityPneumoTube>> o2
      ) {
         TileEntity tile1 = o1.getKey() instanceof TileEntity ? (TileEntity)o1.getKey() : null;
         TileEntity tile2 = o2.getKey() instanceof TileEntity ? (TileEntity)o2.getKey() : null;
         if (tile1 == null && tile2 != null) {
            return 1;
         } else if (tile1 != null && tile2 == null) {
            return -1;
         } else if (tile1 == null && tile2 == null) {
            return 0;
         } else {
            int dist1 = (tile1.xCoord - this.origin.xCoord) * (tile1.xCoord - this.origin.xCoord)
               + (tile1.yCoord - this.origin.yCoord) * (tile1.yCoord - this.origin.yCoord)
               + (tile1.zCoord - this.origin.zCoord) * (tile1.zCoord - this.origin.zCoord);
            int dist2 = (tile2.xCoord - this.origin.xCoord) * (tile2.xCoord - this.origin.xCoord)
               + (tile2.yCoord - this.origin.yCoord) * (tile2.yCoord - this.origin.yCoord)
               + (tile2.zCoord - this.origin.zCoord) * (tile2.zCoord - this.origin.zCoord);
            return dist1 == dist2
               ? TileEntityPneumoTube.getIdentifier(tile1.xCoord, tile1.yCoord, tile1.zCoord)
                  - TileEntityPneumoTube.getIdentifier(tile2.xCoord, tile2.yCoord, tile2.zCoord)
               : dist1 - dist2;
         }
      }
   }
}
