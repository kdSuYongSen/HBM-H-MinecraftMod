package com.hbm.util;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.TileEntityFurnaceBrick;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.oredict.OreDictionary;

public class InventoryUtil {
   public static int[] masquerade(ISidedInventory sided, int side) {
      if (sided instanceof TileEntityFurnace) {
         return new int[]{1, 0};
      } else {
         return sided instanceof TileEntityFurnaceBrick ? new int[]{1, 0, 3} : sided.getAccessibleSlotsFromSide(side);
      }
   }

   public static ItemStack tryAddItemToInventory(ItemStack[] inv, int start, int end, ItemStack stack) {
      ItemStack rem = tryAddItemToExistingStack(inv, start, end, stack);
      if (rem == null) {
         return null;
      } else {
         boolean didAdd = tryAddItemToNewSlot(inv, start, end, rem);
         return didAdd ? null : rem;
      }
   }

   public static ItemStack tryAddItemToInventory(ItemStack[] inv, ItemStack stack) {
      return tryAddItemToInventory(inv, 0, inv.length - 1, stack);
   }

   public static ItemStack tryAddItemToExistingStack(ItemStack[] inv, int start, int end, ItemStack stack) {
      if (stack != null && stack.stackSize != 0) {
         for (int i = start; i <= end; i++) {
            if (doesStackDataMatch(inv[i], stack)) {
               int transfer = Math.min(stack.stackSize, inv[i].getMaxStackSize() - inv[i].stackSize);
               if (transfer > 0) {
                  inv[i].stackSize += transfer;
                  stack.stackSize -= transfer;
                  if (stack.stackSize == 0) {
                     return null;
                  }
               }
            }
         }

         return stack;
      } else {
         return null;
      }
   }

   public static boolean tryAddItemToNewSlot(ItemStack[] inv, int start, int end, ItemStack stack) {
      if (stack != null && stack.stackSize != 0) {
         for (int i = start; i <= end; i++) {
            if (inv[i] == null) {
               inv[i] = stack;
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static ItemStack tryAddItemToInventory(IInventory inv, int start, int end, ItemStack stack) {
      ItemStack rem = tryAddItemToExistingStack(inv, start, end, stack);
      if (rem == null) {
         return null;
      } else {
         boolean didAdd = tryAddItemToNewSlot(inv, start, end, rem);
         return didAdd ? null : rem;
      }
   }

   public static ItemStack tryAddItemToExistingStack(IInventory inv, int start, int end, ItemStack stack) {
      if (stack != null && stack.stackSize != 0) {
         for (int i = start; i <= end; i++) {
            if (doesStackDataMatch(inv.getStackInSlot(i), stack)) {
               int transfer = Math.min(stack.stackSize, inv.getStackInSlot(i).getMaxStackSize() - inv.getStackInSlot(i).stackSize);
               if (transfer > 0) {
                  inv.getStackInSlot(i).stackSize += transfer;
                  stack.stackSize -= transfer;
                  if (stack.stackSize == 0) {
                     return null;
                  }
               }
            }
         }

         return stack;
      } else {
         return null;
      }
   }

   public static boolean tryAddItemToNewSlot(IInventory inv, int start, int end, ItemStack stack) {
      if (stack != null && stack.stackSize != 0) {
         for (int i = start; i <= end; i++) {
            if (inv.getStackInSlot(i) == null) {
               inv.setInventorySlotContents(i, stack);
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean tryConsumeAStack(ItemStack[] inv, int start, int end, RecipesCommon.AStack stack) {
      if (stack == null) {
         return true;
      } else {
         RecipesCommon.AStack copy = stack.copy();

         for (int i = start; i <= end; i++) {
            ItemStack in = inv[i];
            if (stack.matchesRecipe(in, true)) {
               int size = Math.min(copy.stacksize, in.stackSize);
               in.stackSize -= size;
               copy.stacksize -= size;
               if (in.stackSize == 0) {
                  inv[i] = null;
               }

               if (copy.stacksize == 0) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static boolean doesStackDataMatch(ItemStack stack1, ItemStack stack2) {
      if (stack1 == null && stack2 == null) {
         return true;
      } else if (stack1 == null && stack2 != null) {
         return false;
      } else if (stack1 != null && stack2 == null) {
         return false;
      } else if (stack1.getItem() != stack2.getItem()) {
         return false;
      } else if (stack1.getItemDamage() != stack2.getItemDamage()) {
         return false;
      } else if (!stack1.hasTagCompound() && !stack2.hasTagCompound()) {
         return true;
      } else if (stack1.hasTagCompound() && !stack2.hasTagCompound()) {
         return false;
      } else {
         return !stack1.hasTagCompound() && stack2.hasTagCompound() ? false : stack1.getTagCompound().equals(stack2.getTagCompound());
      }
   }

   public static boolean doesPlayerHaveAStacks(EntityPlayer player, List<RecipesCommon.AStack> stacks, boolean shouldRemove) {
      ItemStack[] original = player.inventory.mainInventory;
      ItemStack[] inventory = new ItemStack[original.length];
      boolean[] modified = new boolean[original.length];
      RecipesCommon.AStack[] input = new RecipesCommon.AStack[stacks.size()];

      for (int i = 0; i < input.length; i++) {
         input[i] = stacks.get(i).copy();
      }

      for (int i = 0; i < original.length; i++) {
         if (original[i] != null) {
            inventory[i] = original[i].copy();
         }
      }

      for (int ix = 0; ix < input.length; ix++) {
         RecipesCommon.AStack stack = input[ix];

         for (int j = 0; j < inventory.length; j++) {
            ItemStack inv = inventory[j];
            if (stack.matchesRecipe(inv, true)) {
               int size = Math.min(stack.stacksize, inv.stackSize);
               stack.stacksize -= size;
               inv.stackSize -= size;
               modified[j] = true;
               if (stack.stacksize <= 0) {
                  input[ix] = null;
                  break;
               }

               if (inv.stackSize <= 0) {
                  inventory[j] = null;
               }
            }
         }
      }

      for (RecipesCommon.AStack stack : input) {
         if (stack != null) {
            return false;
         }
      }

      if (shouldRemove) {
         for (int ix = 0; ix < original.length; ix++) {
            if (inventory[ix] != null && inventory[ix].stackSize <= 0) {
               original[ix] = null;
            } else if (modified[ix]) {
               original[ix] = inventory[ix];
            }
         }
      }

      return true;
   }

   public static void giveChanceStacksToPlayer(EntityPlayer player, List<AnvilRecipes.AnvilOutput> stacks) {
      for (AnvilRecipes.AnvilOutput out : stacks) {
         if ((out.chance == 1.0F || player.getRNG().nextFloat() < out.chance) && !player.inventory.addItemStackToInventory(out.stack.copy())) {
            player.dropPlayerItemWithRandomChoice(out.stack.copy(), false);
         }
      }
   }

   public static boolean hasOreDictMatches(EntityPlayer player, String dict, int count) {
      return countOreDictMatches(player, dict) >= count;
   }

   public static int countOreDictMatches(EntityPlayer player, String dict) {
      int count = 0;

      for (int i = 0; i < player.inventory.mainInventory.length; i++) {
         ItemStack stack = player.inventory.mainInventory[i];
         if (stack != null) {
            int[] ids = OreDictionary.getOreIDs(stack);

            for (int id : ids) {
               if (OreDictionary.getOreName(id).equals(dict)) {
                  count += stack.stackSize;
                  break;
               }
            }
         }
      }

      return count;
   }

   public static void consumeOreDictMatches(EntityPlayer player, String dict, int count) {
      for (int i = 0; i < player.inventory.mainInventory.length; i++) {
         ItemStack stack = player.inventory.mainInventory[i];
         if (stack != null) {
            int[] ids = OreDictionary.getOreIDs(stack);

            for (int id : ids) {
               if (OreDictionary.getOreName(id).equals(dict)) {
                  int toConsume = Math.min(count, stack.stackSize);
                  player.inventory.decrStackSize(i, toConsume);
                  count -= toConsume;
                  break;
               }
            }
         }
      }
   }

   public static ItemStack[][] extractObject(Object o) {
      if (o instanceof ItemStack) {
         ItemStack[][] stacks = new ItemStack[1][1];
         stacks[0][0] = ((ItemStack)o).copy();
         return stacks;
      } else if (o instanceof ItemStack[]) {
         ItemStack[] ingredients = (ItemStack[])o;
         ItemStack[][] stacks = new ItemStack[ingredients.length][1];

         for (int i = 0; i < ingredients.length; i++) {
            stacks[i][0] = ingredients[i];
         }

         return stacks;
      } else if (o instanceof ItemStack[][]) {
         return (ItemStack[][])o;
      } else if (o instanceof RecipesCommon.AStack) {
         RecipesCommon.AStack astack = (RecipesCommon.AStack)o;
         ItemStack[] ext = astack.extractForNEI().toArray(new ItemStack[0]);
         ItemStack[][] stacks = new ItemStack[1][0];
         stacks[0] = ext;
         return stacks;
      } else if (o instanceof RecipesCommon.AStack[]) {
         RecipesCommon.AStack[] ingredients = (RecipesCommon.AStack[])o;
         ItemStack[][] stacks = new ItemStack[ingredients.length][0];

         for (int i = 0; i < ingredients.length; i++) {
            stacks[i] = ingredients[i].extractForNEI().toArray(new ItemStack[0]);
         }

         return stacks;
      } else if (!(o instanceof Object[])) {
         MainRegistry.logger.warn("InventoryUtil: extractObject failed for type " + o);
         return new ItemStack[0][0];
      } else {
         Object[] ingredients = (Object[])o;
         ItemStack[][] stacks = new ItemStack[ingredients.length][0];

         for (int i = 0; i < ingredients.length; i++) {
            Object ingredient = ingredients[i];
            if (ingredient instanceof RecipesCommon.AStack) {
               stacks[i] = ((RecipesCommon.AStack)ingredient).extractForNEI().toArray(new ItemStack[0]);
            }

            if (ingredient instanceof ItemStack) {
               stacks[i] = new ItemStack[1];
               stacks[i][0] = ((ItemStack)ingredient).copy();
            }

            if (ingredient instanceof ItemStack[]) {
               ItemStack[] orig = (ItemStack[])ingredient;
               stacks[i] = new ItemStack[orig.length];

               for (int j = 0; j < orig.length; j++) {
                  stacks[i][j] = orig[j].copy();
               }
            }
         }

         return stacks;
      }
   }

   public static boolean doesArrayHaveIngredients(ItemStack[] array, int start, int end, RecipesCommon.AStack... ingredients) {
      ItemStack[] copy = ItemStackUtil.carefulCopyArrayTruncate(array, start, end);
      RecipesCommon.AStack[] req = new RecipesCommon.AStack[ingredients.length];

      for (int i = 0; i < req.length; i++) {
         req[i] = ingredients[i] == null ? null : ingredients[i].copy();
      }

      for (RecipesCommon.AStack ingredient : req) {
         if (ingredient != null) {
            for (ItemStack input : copy) {
               if (input != null && ingredient.matchesRecipe(input, true)) {
                  int size = Math.min(input.stackSize, ingredient.stacksize);
                  ingredient.stacksize -= size;
                  input.stackSize -= size;
                  if (ingredient.stacksize == 0) {
                     break;
                  }
               }
            }

            if (ingredient.stacksize > 0) {
               return false;
            }
         }
      }

      return true;
   }

   public static boolean doesArrayHaveSpace(ItemStack[] array, int start, int end, ItemStack[] items) {
      ItemStack[] copy = ItemStackUtil.carefulCopyArrayTruncate(array, start, end);

      for (ItemStack item : items) {
         if (item != null) {
            ItemStack remainder = tryAddItemToInventory(copy, item.copy());
            if (remainder != null) {
               return false;
            }
         }
      }

      return true;
   }

   public static boolean mergeItemStack(List<Slot> slots, ItemStack stack, int start, int end, boolean reverse) {
      boolean success = false;
      int index = start;
      if (reverse) {
         index = end - 1;
      }

      if (stack.isStackable()) {
         while (stack.stackSize > 0 && (!reverse && index < end || reverse && index >= start)) {
            Slot slot = slots.get(index);
            ItemStack current = slot.getStack();
            if (current != null) {
               int max = Math.min(stack.getMaxStackSize(), slot.getSlotStackLimit());
               int toRemove = Math.min(stack.stackSize, max);
               if (slot.isItemValid(ItemStackUtil.carefulCopyWithSize(stack, toRemove))
                  && current.getItem() == stack.getItem()
                  && (!stack.getHasSubtypes() || stack.getItemDamage() == current.getItemDamage())
                  && ItemStack.areItemStackTagsEqual(stack, current)) {
                  int currentSize = current.stackSize + stack.stackSize;
                  if (currentSize <= max) {
                     stack.stackSize = 0;
                     current.stackSize = currentSize;
                     slot.putStack(current);
                     success = true;
                  } else if (current.stackSize < max) {
                     stack.stackSize = stack.stackSize - (max - current.stackSize);
                     current.stackSize = max;
                     slot.putStack(current);
                     success = true;
                  }
               }
            }

            if (reverse) {
               index--;
            } else {
               index++;
            }
         }
      }

      if (stack.stackSize > 0) {
         if (reverse) {
            index = end - 1;
         } else {
            index = start;
         }

         while ((!reverse && index < end || reverse && index >= start) && stack.stackSize > 0) {
            Slot slotx = slots.get(index);
            ItemStack currentx = slotx.getStack();
            if (currentx == null) {
               int max = Math.min(stack.getMaxStackSize(), slotx.getSlotStackLimit());
               int toRemove = Math.min(stack.stackSize, max);
               if (slotx.isItemValid(ItemStackUtil.carefulCopyWithSize(stack, toRemove))) {
                  currentx = stack.splitStack(toRemove);
                  slotx.putStack(currentx);
                  success = true;
               }
            }

            if (reverse) {
               index--;
            } else {
               index++;
            }
         }
      }

      return success;
   }

   public static int countAStackMatches(ItemStack[] inventory, RecipesCommon.AStack stack, boolean ignoreSize) {
      int count = 0;

      for (ItemStack itemStack : inventory) {
         if (itemStack != null && stack.matchesRecipe(itemStack, true)) {
            count += itemStack.stackSize;
         }
      }

      return ignoreSize ? count : count / stack.stacksize;
   }

   public static int countAStackMatches(EntityPlayer player, RecipesCommon.AStack stack, boolean ignoreSize) {
      return countAStackMatches(player.inventory.mainInventory, stack, ignoreSize);
   }

   public static boolean doesPlayerHaveAStack(EntityPlayer player, RecipesCommon.AStack stack, boolean shouldRemove, boolean ignoreSize) {
      return doesInventoryHaveAStack(player.inventory.mainInventory, stack, shouldRemove, ignoreSize);
   }

   public static boolean doesInventoryHaveAStack(ItemStack[] inventory, RecipesCommon.AStack stack, boolean shouldRemove, boolean ignoreSize) {
      int totalStacks = 0;

      for (ItemStack itemStack : inventory) {
         if (itemStack != null && stack.matchesRecipe(itemStack, ignoreSize)) {
            totalStacks += itemStack.stackSize;
         }

         if (!shouldRemove && ignoreSize && totalStacks > 0) {
            return true;
         }
      }

      int totalMatches = ignoreSize ? totalStacks : totalStacks / stack.stacksize;
      if (shouldRemove) {
         int consumedStacks = 0;
         int requiredStacks = ignoreSize ? 1 : stack.stacksize;

         for (ItemStack itemStack : inventory) {
            if (consumedStacks > requiredStacks) {
               break;
            }

            if (itemStack != null && stack.matchesRecipe(itemStack, true)) {
               int toConsume = Math.min(itemStack.stackSize, requiredStacks - consumedStacks);
               itemStack.stackSize -= toConsume;
               consumedStacks += toConsume;
            }
         }
      }

      return totalMatches > 0;
   }
}
