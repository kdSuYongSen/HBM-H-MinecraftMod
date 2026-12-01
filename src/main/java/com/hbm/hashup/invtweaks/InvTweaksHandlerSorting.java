package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.api.IItemTreeItem;
import com.hbm.hashup.invtweaks.api.SortingMethod;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import com.hbm.hashup.invtweaks.InvTweaksBridge;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.Logger;

public class InvTweaksHandlerSorting extends InvTweaksObfuscation {
   private static final Logger log = InvTweaks.log;
   public static final boolean STACK_NOT_EMPTIED = true;
   public static final boolean STACK_EMPTIED = false;
   private static int[] DEFAULT_LOCK_PRIORITIES = null;
   private static boolean[] DEFAULT_FROZEN_SLOTS = null;
   private static final int MAX_CONTAINER_SIZE = 999;
   public static final int ALGORITHM_DEFAULT = 0;
   public static final int ALGORITHM_VERTICAL = 1;
   public static final int ALGORITHM_HORIZONTAL = 2;
   public static final int ALGORITHM_INVENTORY = 3;
   public static final int ALGORITHM_EVEN_STACKS = 4;
   private InvTweaksContainerSectionManager containerMgr;
   private SortingMethod algorithm;
   private int size;
   private boolean sortArmorParts;
   private InvTweaksItemTree tree;
   private Vector<InvTweaksConfigSortingRule> rules;
   private int[] rulePriority;
   private int[] keywordOrder;
   private int[] lockPriorities;
   private boolean[] frozenSlots;

   public InvTweaksHandlerSorting(Minecraft mc, InvTweaksConfig config, ContainerSection section, SortingMethod algorithm, int rowSize) throws Exception {
      super(mc);
      if (DEFAULT_LOCK_PRIORITIES == null) {
         DEFAULT_LOCK_PRIORITIES = new int[999];

         for (int i = 0; i < 999; i++) {
            DEFAULT_LOCK_PRIORITIES[i] = 0;
         }
      }

      if (DEFAULT_FROZEN_SLOTS == null) {
         DEFAULT_FROZEN_SLOTS = new boolean[999];

         for (int i = 0; i < 999; i++) {
            DEFAULT_FROZEN_SLOTS[i] = false;
         }
      }

      this.containerMgr = new InvTweaksContainerSectionManager(mc, section);
      this.size = this.containerMgr.getSize();
      this.sortArmorParts = config.getProperty("enableAutoEquipArmor").equals("true") && !isGuiInventoryCreative(this.getCurrentScreen());
      this.rules = config.getRules();
      this.tree = config.getTree();
      if (section == ContainerSection.INVENTORY) {
         this.lockPriorities = config.getLockPriorities();
         this.frozenSlots = config.getFrozenSlots();
         this.algorithm = SortingMethod.INVENTORY;
      } else {
         this.lockPriorities = DEFAULT_LOCK_PRIORITIES;
         this.frozenSlots = DEFAULT_FROZEN_SLOTS;
         this.algorithm = algorithm;
         if (algorithm != SortingMethod.DEFAULT) {
            this.computeLineSortingRules(rowSize, algorithm == SortingMethod.HORIZONTAL);
         }
      }

      this.rulePriority = new int[this.size];
      this.keywordOrder = new int[this.size];

      for (int i = 0; i < this.size; i++) {
         this.rulePriority[i] = -1;
         ItemStack stack = this.containerMgr.getItemStack(i);
         if (stack != null) {
            this.keywordOrder[i] = this.getItemOrder(stack);
         } else {
            this.keywordOrder[i] = -1;
         }
      }
   }

   public void sort() {
      long timer = System.nanoTime();
      InvTweaksContainerManager globalContainer = new InvTweaksContainerManager(this.mc);
      if (this.getHeldStack() != null) {
         int emptySlot = globalContainer.getFirstEmptyIndex(ContainerSection.INVENTORY);
         if (emptySlot == -1) {
            return;
         }

         globalContainer.putHoldItemDown(ContainerSection.INVENTORY, emptySlot);
      }

      if (this.algorithm != SortingMethod.DEFAULT) {
         if (this.algorithm == SortingMethod.EVEN_STACKS) {
            this.sortEvenStacks();
         } else if (this.algorithm == SortingMethod.INVENTORY) {
            this.sortInventory(globalContainer);
         }

         this.sortWithRules();
      }

      this.defaultSorting();
      if (log.isEnabled(InvTweaksConst.DEBUG)) {
         timer = System.nanoTime() - timer;
         log.info("Sorting done in " + timer + "ns");
      }

      if (this.getHeldStack() != null) {
         int emptySlot = globalContainer.getFirstEmptyIndex(ContainerSection.INVENTORY);
         if (emptySlot != -1) {
            globalContainer.putHoldItemDown(ContainerSection.INVENTORY, emptySlot);
         }
      }

      InvTweaksBridge.INSTANCE.sortComplete();
   }

   private void sortWithRules() {
      log.info("Applying rules.");

      for (InvTweaksConfigSortingRule rule : this.rules) {
         int rulePriority = rule.getPriority();
         if (log.isEnabled(InvTweaksConst.DEBUG)) {
            log.info("Rule : " + rule.getKeyword() + "(" + rulePriority + ")");
         }

         for (int i = 0; i < this.size; i++) {
            ItemStack from = this.containerMgr.getItemStack(i);
            if (this.hasToBeMoved(i) && this.lockPriorities[i] < rulePriority) {
               List<IItemTreeItem> fromItems = this.tree.getItems(Item.itemRegistry.getNameForObject(from.getItem()), from.getItemDamage());
               if (this.tree.matches(fromItems, rule.getKeyword())) {
                  int[] preferredSlots = rule.getPreferredSlots();
                  int stackToMove = i;

                  for (int j = 0; j < preferredSlots.length; j++) {
                     int k = preferredSlots[j];
                     int moveResult = this.move(stackToMove, k, rulePriority);
                     if (moveResult != -1) {
                        if (moveResult == k) {
                           break;
                        }

                        from = this.containerMgr.getItemStack(moveResult);
                        fromItems = this.tree.getItems(Item.itemRegistry.getNameForObject(from.getItem()), from.getItemDamage());
                        if (!this.tree.matches(fromItems, rule.getKeyword())) {
                           break;
                        }

                        stackToMove = moveResult;
                        j++;
                     }
                  }
               }
            }
         }
      }

      log.info("Locking stacks.");

      for (int ix = 0; ix < this.size; ix++) {
         if (this.hasToBeMoved(ix) && this.lockPriorities[ix] > 0) {
            this.markAsMoved(ix, 1);
         }
      }
   }

   private void sortInventory(InvTweaksContainerManager globalContainer) {
      log.info("Handling crafting slots.");
      if (globalContainer.hasSection(ContainerSection.CRAFTING_IN)) {
         List<Slot> craftingSlots = globalContainer.getSlots(ContainerSection.CRAFTING_IN);
         int emptyIndex = globalContainer.getFirstEmptyIndex(ContainerSection.INVENTORY);
         if (emptyIndex != -1) {
            for (Slot craftingSlot : craftingSlots) {
               if (craftingSlot.getHasStack()) {
                  globalContainer.move(
                     ContainerSection.CRAFTING_IN, globalContainer.getSlotIndex(getSlotNumber(craftingSlot)), ContainerSection.INVENTORY, emptyIndex
                  );
                  emptyIndex = globalContainer.getFirstEmptyIndex(ContainerSection.INVENTORY);
                  if (emptyIndex == -1) {
                     break;
                  }
               }
            }
         }
      }

      this.sortMergeArmor(globalContainer);
   }

   private void sortMergeArmor(InvTweaksContainerManager globalContainer) {
      log.info("Merging stacks.");

      for (int i = this.size - 1; i >= 0; i--) {
         ItemStack from = this.containerMgr.getItemStack(i);
         if (from != null) {
            Item fromItem = from.getItem();
            if (fromItem.isDamageable()) {
               this.moveArmor(globalContainer, i, from, fromItem);
            } else {
               this.mergeItem(i, from);
            }
         }
      }
   }

   private void mergeItem(int i, ItemStack from) {
      int j = 0;
      int[] arr$ = this.lockPriorities;
      int len$ = arr$.length;

      for (int i$ = 0; i$ < len$; i$++) {
         Integer lockPriority = arr$[i$];
         if (lockPriority > 0) {
            ItemStack to = this.containerMgr.getItemStack(j);
            if (to != null && this.areItemsStackable(from, to)) {
               this.move(i, j, Integer.MAX_VALUE);
               this.markAsNotMoved(j);
               if (this.containerMgr.getItemStack(i) == null) {
                  break;
               }
            }
         }

         j++;
      }
   }

   private void moveArmor(InvTweaksContainerManager globalContainer, int i, ItemStack from, Item fromItem) {
      if (this.sortArmorParts && isItemArmor(fromItem)) {
         ItemArmor fromItemArmor = (ItemArmor)fromItem;
         if (globalContainer.hasSection(ContainerSection.ARMOR)) {
            for (Slot slot : globalContainer.getSlots(ContainerSection.ARMOR)) {
               boolean move = false;
               if (!slot.getHasStack()) {
                  move = true;
               } else {
                  Item currentArmor = slot.getStack().getItem();
                  if (isItemArmor(currentArmor)) {
                     int armorLevel = ((ItemArmor)currentArmor).damageReduceAmount;
                     if (armorLevel < fromItemArmor.damageReduceAmount
                        || armorLevel == fromItemArmor.damageReduceAmount && slot.getStack().getItemDamage() < from.getItemDamage()) {
                        move = true;
                     }
                  } else {
                     move = true;
                  }
               }

               if (slot.isItemValid(from) && move) {
                  globalContainer.move(ContainerSection.INVENTORY, i, ContainerSection.ARMOR, globalContainer.getSlotIndex(getSlotNumber(slot)));
               }
            }
         }
      }
   }

   private void sortEvenStacks() {
      log.info("Distributing items.");
      HashMap<Pair<String, Integer>, int[]> itemCounts = new HashMap<>();

      for (int i = 0; i < this.size; i++) {
         ItemStack stack = this.containerMgr.getItemStack(i);
         if (stack != null) {
            Pair<String, Integer> item = Pair.of(Item.itemRegistry.getNameForObject(stack.getItem()), stack.getItemDamage());
            int[] count = itemCounts.get(item);
            if (count == null) {
               int[] newCount = new int[]{stack.stackSize, 1};
               itemCounts.put(item, newCount);
            } else {
               count[0] += stack.stackSize;
               count[1]++;
            }
         }
      }

      for (Entry<Pair<String, Integer>, int[]> entry : itemCounts.entrySet()) {
         Pair<String, Integer> item = entry.getKey();
         int[] count = entry.getValue();
         int numPerSlot = count[0] / count[1];
         if (numPerSlot <= new ItemStack((Item)Item.itemRegistry.getObject((String)item.getLeft()), 1, 0).getMaxStackSize()) {
            LinkedList<Integer> smallStacks = new LinkedList<>();
            LinkedList<Integer> largeStacks = new LinkedList<>();

            for (int ix = 0; ix < this.size; ix++) {
               ItemStack stack = this.containerMgr.getItemStack(ix);
               if (stack != null && Pair.of(Item.itemRegistry.getNameForObject(stack.getItem()), stack.getItemDamage()).equals(item)) {
                  int stackSize = stack.stackSize;
                  if (stackSize > numPerSlot) {
                     largeStacks.offer(ix);
                  } else if (stackSize < numPerSlot) {
                     smallStacks.offer(ix);
                  }
               }
            }

            while (!smallStacks.isEmpty()) {
               int largeIndex = largeStacks.peek();
               int largeSize = this.containerMgr.getItemStack(largeIndex).stackSize;
               int smallIndex = smallStacks.peek();
               int smallSize = this.containerMgr.getItemStack(smallIndex).stackSize;
               this.containerMgr.moveSome(largeIndex, smallIndex, Math.min(numPerSlot - smallSize, largeSize - numPerSlot));
               largeSize = this.containerMgr.getItemStack(largeIndex).stackSize;
               smallSize = this.containerMgr.getItemStack(smallIndex).stackSize;
               if (largeSize == numPerSlot) {
                  largeStacks.remove();
               }

               if (smallSize == numPerSlot) {
                  smallStacks.remove();
               }
            }

            while (largeStacks.size() > 1) {
               int largeIndexx = largeStacks.poll();
               int largeSizex = this.containerMgr.getItemStack(largeIndexx).stackSize;
               this.containerMgr.moveSome(largeIndexx, largeStacks.peek(), largeSizex - numPerSlot);
            }
         }
      }

      for (int ixx = 0; ixx < this.size; ixx++) {
         this.markAsMoved(ixx, 1);
      }
   }

   private void defaultSorting() {
      log.info("Default sorting.");
      ArrayList<Integer> remaining = new ArrayList<>();
      ArrayList<Integer> nextRemaining = new ArrayList<>();

      for (int i = 0; i < this.size; i++) {
         if (this.hasToBeMoved(i)) {
            remaining.add(i);
            nextRemaining.add(i);
         }
      }

      int iterations = 0;

      while (remaining.size() > 0 && iterations++ < 50) {
         for (int ix : remaining) {
            if (this.hasToBeMoved(ix)) {
               for (int j = 0; j < this.size; j++) {
                  if (this.move(ix, j, 1) != -1) {
                     nextRemaining.remove(Integer.valueOf(j));
                     break;
                  }
               }
            } else {
               nextRemaining.remove(Integer.valueOf(ix));
            }
         }

         remaining.clear();
         remaining.addAll(nextRemaining);
      }

      if (iterations == 100) {
         log.warn("Sorting takes too long, aborting.");
      }
   }

   private boolean canMove(int i, int j, int priority) {
      ItemStack from = this.containerMgr.getItemStack(i);
      ItemStack to = this.containerMgr.getItemStack(j);
      if (from == null || this.frozenSlots[j] || this.frozenSlots[i] || this.lockPriorities[i] > priority) {
         return false;
      } else if (i == j) {
         return true;
      } else {
         return to == null ? this.lockPriorities[j] <= priority && !this.frozenSlots[j] : this.canSwapSlots(i, j, priority) || this.canMergeStacks(from, to);
      }
   }

   private boolean canMergeStacks(ItemStack from, ItemStack to) {
      if (this.areItemsStackable(from, to)) {
         if (from.stackSize > from.getMaxStackSize()) {
            return false;
         }

         if (to.stackSize < to.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   private boolean canSwapSlots(int i, int j, int priority) {
      return this.lockPriorities[j] <= priority && (this.rulePriority[j] < priority || this.rulePriority[j] == priority && this.isOrderedBefore(i, j));
   }

   private int move(int i, int j, int priority) {
      ItemStack from = this.containerMgr.getItemStack(i);
      ItemStack to = this.containerMgr.getItemStack(j);
      if (from != null && !this.frozenSlots[j] && !this.frozenSlots[i]) {
         if (this.lockPriorities[i] <= priority) {
            if (i == j) {
               this.markAsMoved(i, priority);
               return j;
            }

            if (to == null && this.lockPriorities[j] <= priority && !this.frozenSlots[j]) {
               this.rulePriority[i] = -1;
               this.keywordOrder[i] = -1;
               this.rulePriority[j] = priority;
               this.keywordOrder[j] = this.getItemOrder(from);
               if (this.containerMgr.move(i, j)) {
                  return j;
               }

               return -1;
            }

            if (to != null && (this.canSwapSlots(i, j, priority) || this.canMergeStacks(from, to))) {
               this.keywordOrder[j] = this.keywordOrder[i];
               this.rulePriority[j] = priority;
               this.rulePriority[i] = -1;
               boolean success = this.containerMgr.move(i, j);
               if (success) {
                  ItemStack remains = this.containerMgr.getItemStack(i);
                  if (remains == null) {
                     return j;
                  }

                  int dropSlot = i;
                  if (this.lockPriorities[j] > this.lockPriorities[i]) {
                     for (int k = 0; k < this.size; k++) {
                        if (this.containerMgr.getItemStack(k) == null && this.lockPriorities[k] == 0) {
                           dropSlot = k;
                           break;
                        }
                     }
                  }

                  if (dropSlot != i && !this.containerMgr.move(i, dropSlot)) {
                     return -1;
                  }

                  this.rulePriority[dropSlot] = -1;
                  this.keywordOrder[dropSlot] = this.getItemOrder(remains);
                  return dropSlot;
               }

               return -1;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private void markAsMoved(int i, int priority) {
      this.rulePriority[i] = priority;
   }

   private void markAsNotMoved(int i) {
      this.rulePriority[i] = -1;
   }

   private boolean hasToBeMoved(int slot) {
      return this.containerMgr.getItemStack(slot) != null && this.rulePriority[slot] == -1;
   }

   private boolean isOrderedBefore(int i, int j) {
      ItemStack iStack = this.containerMgr.getItemStack(i);
      ItemStack jStack = this.containerMgr.getItemStack(j);
      return InvTweaks.getInstance().compareItems(iStack, jStack, this.keywordOrder[i], this.keywordOrder[j]) < 0;
   }

   private int getItemOrder(ItemStack itemStack) {
      List<IItemTreeItem> items = this.tree.getItems(Item.itemRegistry.getNameForObject(itemStack.getItem()), itemStack.getItemDamage());
      return items != null && items.size() > 0 ? items.get(0).getOrder() : Integer.MAX_VALUE;
   }

   private void computeLineSortingRules(int rowSize, boolean horizontal) {
      this.rules = new Vector<>();
      Map<IItemTreeItem, Integer> stats = this.computeContainerStats();
      List<IItemTreeItem> itemOrder = new ArrayList<>();
      int distinctItems = stats.size();
      int columnSize = this.getContainerColumnSize(rowSize);
      int availableSlots = this.size;
      int remainingStacks = 0;

      for (Integer stacks : stats.values()) {
         remainingStacks += stacks;
      }

      if (distinctItems != 0) {
         List<IItemTreeItem> unorderedItems = new ArrayList<>(stats.keySet());
         boolean hasStacksToOrderFirst = true;

         while (hasStacksToOrderFirst) {
            hasStacksToOrderFirst = false;

            for (IItemTreeItem item : unorderedItems) {
               Integer value = stats.get(item);
               if (value > (horizontal ? rowSize : columnSize) && !itemOrder.contains(item)) {
                  hasStacksToOrderFirst = true;
                  itemOrder.add(item);
                  unorderedItems.remove(item);
                  break;
               }
            }
         }

         Collections.sort(unorderedItems, Collections.reverseOrder());
         itemOrder.addAll(unorderedItems);
         int spaceWidth;
         int spaceHeight;
         if (horizontal) {
            spaceHeight = 1;
            spaceWidth = rowSize / ((distinctItems + columnSize - 1) / columnSize);
         } else {
            spaceWidth = 1;
            spaceHeight = columnSize / ((distinctItems + rowSize - 1) / rowSize);
         }

         char row = 'a';
         char maxRow = (char)(row - 1 + columnSize);
         char column = '1';
         char maxColumn = (char)(column - 1 + rowSize);

         for (IItemTreeItem itemx : itemOrder) {
            int thisSpaceWidth = spaceWidth;
            int thisSpaceHeight = spaceHeight;

            while (stats.get(itemx) > thisSpaceHeight * thisSpaceWidth) {
               if (horizontal) {
                  if (column + thisSpaceWidth < maxColumn) {
                     thisSpaceWidth = maxColumn - column + 1;
                  } else {
                     if (row + thisSpaceHeight >= maxRow) {
                        break;
                     }

                     thisSpaceHeight++;
                  }
               } else if (row + thisSpaceHeight < maxRow) {
                  thisSpaceHeight = maxRow - row + 1;
               } else {
                  if (column + thisSpaceWidth >= maxColumn) {
                     break;
                  }

                  thisSpaceWidth++;
               }
            }

            if (horizontal && column + thisSpaceWidth == maxColumn) {
               thisSpaceWidth++;
            } else if (!horizontal && row + thisSpaceHeight == maxRow) {
               thisSpaceHeight++;
            }

            String constraint = row + "" + column + "-" + (char)(row - 1 + thisSpaceHeight) + (char)(column - 1 + thisSpaceWidth);
            if (!horizontal) {
               constraint = constraint + 'v';
            }

            this.rules.add(new InvTweaksConfigSortingRule(this.tree, constraint, itemx.getName(), this.size, rowSize));
            availableSlots -= thisSpaceHeight * thisSpaceWidth;
            remainingStacks -= stats.get(itemx);
            if (availableSlots < remainingStacks) {
               break;
            }

            if (horizontal) {
               if (column + thisSpaceWidth + spaceWidth <= maxColumn + 1) {
                  column = (char)(column + thisSpaceWidth);
               } else {
                  column = '1';
                  row = (char)(row + thisSpaceHeight);
               }
            } else if (row + thisSpaceHeight + spaceHeight <= maxRow + 1) {
               row = (char)(row + thisSpaceHeight);
            } else {
               row = 'a';
               column = (char)(column + thisSpaceWidth);
            }

            if (row > maxRow || column > maxColumn) {
               break;
            }
         }

         String defaultRule;
         if (horizontal) {
            defaultRule = maxRow + "1-a" + maxColumn;
         } else {
            defaultRule = "a" + maxColumn + "-" + maxRow + "1v";
         }

         this.rules.add(new InvTweaksConfigSortingRule(this.tree, defaultRule, this.tree.getRootCategory().getName(), this.size, rowSize));
      }
   }

   private Map<IItemTreeItem, Integer> computeContainerStats() {
      Map<IItemTreeItem, Integer> stats = new HashMap<>();
      Map<Integer, IItemTreeItem> itemSearch = new HashMap<>();

      for (int i = 0; i < this.size; i++) {
         ItemStack stack = this.containerMgr.getItemStack(i);
         if (stack != null) {
            int itemSearchKey = Item.getIdFromItem(stack.getItem()) * 100000 + (stack.getMaxStackSize() != 1 ? stack.getItemDamage() : 0);
            IItemTreeItem item = itemSearch.get(itemSearchKey);
            if (item == null) {
               item = this.tree.getItems(Item.itemRegistry.getNameForObject(stack.getItem()), stack.getItemDamage()).get(0);
               itemSearch.put(itemSearchKey, item);
               stats.put(item, 1);
            } else {
               stats.put(item, stats.get(item) + 1);
            }
         }
      }

      return stats;
   }

   private int getContainerColumnSize(int rowSize) {
      return this.size / rowSize;
   }
}
