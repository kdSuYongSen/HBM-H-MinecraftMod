package com.hbm.inventory;

import com.hbm.config.GeneralConfig;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

public class RecipesCommon {
   public static ItemStack[] copyStackArray(ItemStack[] array) {
      if (array == null) {
         return null;
      } else {
         ItemStack[] clone = new ItemStack[array.length];

         for (int i = 0; i < array.length; i++) {
            if (array[i] != null) {
               clone[i] = array[i].copy();
            }
         }

         return clone;
      }
   }

   public static ItemStack[] objectToStackArray(Object[] array) {
      if (array == null) {
         return null;
      } else {
         ItemStack[] clone = new ItemStack[array.length];

         for (int i = 0; i < array.length; i++) {
            if (array[i] instanceof ItemStack) {
               clone[i] = (ItemStack)array[i];
            }
         }

         return clone;
      }
   }

   public abstract static class AStack implements Comparable<RecipesCommon.AStack> {
      public int stacksize;

      public abstract boolean matchesRecipe(ItemStack var1, boolean var2);

      public abstract RecipesCommon.AStack copy();

      public abstract RecipesCommon.AStack copy(int var1);

      public abstract List<ItemStack> extractForNEI();

      public ItemStack extractForCyclingDisplay(int cycle) {
         List<ItemStack> list = this.extractForNEI();
         cycle *= 50;
         return list.isEmpty() ? new ItemStack(ModItems.nothing) : list.get((int)(System.currentTimeMillis() % (cycle * list.size()) / cycle));
      }
   }

   public static class ComparableStack extends RecipesCommon.AStack {
      public Item item;
      public int meta;

      public ComparableStack(ItemStack stack) {
         if (stack == null) {
            this.item = ModItems.nothing;
            this.stacksize = 1;
         } else {
            try {
               this.item = stack.getItem();
               if (this.item == null) {
                  this.item = ModItems.nothing;
               }

               this.stacksize = stack.stackSize;
               this.meta = stack.getItemDamage();
            } catch (Exception var3) {
               this.item = ModItems.nothing;
               if (!GeneralConfig.enableSilentCompStackErrors) {
                  var3.printStackTrace();
               }
            }
         }
      }

      public RecipesCommon.ComparableStack makeSingular() {
         this.stacksize = 1;
         return this;
      }

      public ComparableStack(Item item) {
         this.item = item;
         if (this.item == null) {
            this.item = ModItems.nothing;
         }

         this.stacksize = 1;
         this.meta = 0;
      }

      public ComparableStack(Block item) {
         this.item = Item.getItemFromBlock(item);
         this.stacksize = 1;
         this.meta = 0;
      }

      public ComparableStack(Block item, int stacksize) {
         this.item = Item.getItemFromBlock(item);
         this.stacksize = stacksize;
         this.meta = 0;
      }

      public ComparableStack(Block item, int stacksize, int meta) {
         this.item = Item.getItemFromBlock(item);
         this.stacksize = stacksize;
         this.meta = meta;
      }

      public ComparableStack(Block item, int stacksize, Enum meta) {
         this(item, stacksize);
         this.meta = meta.ordinal();
      }

      public ComparableStack(Item item, int stacksize) {
         this(item);
         this.stacksize = stacksize;
      }

      public ComparableStack(Item item, int stacksize, int meta) {
         this(item, stacksize);
         this.meta = meta;
      }

      public ComparableStack(Item item, int stacksize, Enum meta) {
         this(item, stacksize);
         this.meta = meta.ordinal();
      }

      public ItemStack toStack() {
         return new ItemStack(this.item == null ? ModItems.nothing : this.item, this.stacksize, this.meta);
      }

      public String[] getDictKeys() {
         int[] ids = OreDictionary.getOreIDs(this.toStack());
         if (ids != null && ids.length != 0) {
            String[] entries = new String[ids.length];

            for (int i = 0; i < ids.length; i++) {
               entries[i] = OreDictionary.getOreName(ids[i]);
            }

            return entries;
         } else {
            return new String[0];
         }
      }

      @Override
      public int hashCode() {
         if (this.item == null) {
            if (!GeneralConfig.enableSilentCompStackErrors) {
               MainRegistry.logger.error("ComparableStack has a null item! This is a serious issue!");
               Thread.currentThread();
               Thread.dumpStack();
            }

            this.item = ModItems.nothing;
         }

         String name = Item.itemRegistry.getNameForObject(this.item);
         if (name == null) {
            if (!GeneralConfig.enableSilentCompStackErrors) {
               MainRegistry.logger
                  .error(
                     "ComparableStack holds an item that does not seem to be registered. How does that even happen? This error can be turned off with the config <enableSilentCompStackErrors>. Item name: "
                        + this.item.getUnlocalizedName()
                  );
               Thread.currentThread();
               Thread.dumpStack();
            }

            this.item = ModItems.nothing;
         }

         int prime = 31;
         int result = 1;
         result = 31 * result + Item.itemRegistry.getNameForObject(this.item).hashCode();
         result = 31 * result + this.meta;
         return 31 * result + this.stacksize;
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (obj == null) {
            return false;
         } else if (this.getClass() != obj.getClass()) {
            return false;
         } else {
            RecipesCommon.ComparableStack other = (RecipesCommon.ComparableStack)obj;
            if (this.item == null) {
               if (other.item != null) {
                  return false;
               }
            } else if (!this.item.equals(other.item)) {
               return false;
            }

            return this.meta != 32767 && other.meta != 32767 && this.meta != other.meta ? false : this.stacksize == other.stacksize;
         }
      }

      public int compareTo(RecipesCommon.AStack stack) {
         if (stack instanceof RecipesCommon.NBTStack) {
            return -1;
         } else if (stack instanceof RecipesCommon.OreDictStack) {
            return 1;
         } else if (stack instanceof RecipesCommon.ComparableStack) {
            RecipesCommon.ComparableStack comp = (RecipesCommon.ComparableStack)stack;
            int thisID = Item.getIdFromItem(this.item);
            int thatID = Item.getIdFromItem(comp.item);
            if (thisID > thatID) {
               return 1;
            } else if (thatID > thisID) {
               return -1;
            } else if (this.meta > comp.meta) {
               return 1;
            } else {
               return comp.meta > this.meta ? -1 : 0;
            }
         } else {
            return 0;
         }
      }

      public RecipesCommon.ComparableStack copy() {
         return new RecipesCommon.ComparableStack(this.item, this.stacksize, this.meta);
      }

      public RecipesCommon.ComparableStack copy(int stacksize) {
         return new RecipesCommon.ComparableStack(this.item, stacksize, this.meta);
      }

      @Override
      public boolean matchesRecipe(ItemStack stack, boolean ignoreSize) {
         if (stack == null) {
            return false;
         } else if (stack.getItem() != this.item) {
            return false;
         } else {
            return this.meta != 32767 && stack.getItemDamage() != this.meta ? false : ignoreSize || stack.stackSize >= this.stacksize;
         }
      }

      @Override
      public List<ItemStack> extractForNEI() {
         return Arrays.asList(this.toStack());
      }

      @Override
      public String toString() {
         return this.stacksize + "x" + (this.item != null ? this.item.getUnlocalizedName() : "null") + "@" + this.meta;
      }
   }

   public static class MetaBlock {
      public Block block;
      public int meta;

      public MetaBlock(Block block, int meta) {
         this.block = block;
         this.meta = meta;
      }

      @Override
      public int hashCode() {
         int prime = 31;
         int result = 1;
         result = 31 * result + Block.blockRegistry.getNameForObject(this.block).hashCode();
         return 31 * result + this.meta;
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (obj == null) {
            return false;
         } else if (this.getClass() != obj.getClass()) {
            return false;
         } else {
            RecipesCommon.MetaBlock other = (RecipesCommon.MetaBlock)obj;
            if (this.block == null) {
               if (other.block != null) {
                  return false;
               }
            } else if (!this.block.equals(other.block)) {
               return false;
            }

            return this.meta == other.meta;
         }
      }

      public MetaBlock(Block block) {
         this(block, 0);
      }

      @Deprecated
      public int getID() {
         return this.hashCode();
      }
   }

   public static class NBTStack extends RecipesCommon.ComparableStack {
      public NBTTagCompound nbt;

      public NBTStack(Item item) {
         super(item);
      }

      public NBTStack(Block item) {
         super(item);
      }

      public NBTStack(Block item, int stacksize) {
         super(item, stacksize);
      }

      public NBTStack(Block item, int stacksize, int meta) {
         super(item, stacksize, meta);
      }

      public NBTStack(Block item, int stacksize, Enum meta) {
         super(item, stacksize, meta);
      }

      public NBTStack(Item item, int stacksize) {
         super(item, stacksize);
      }

      public NBTStack(Item item, int stacksize, int meta) {
         super(item, stacksize, meta);
      }

      public NBTStack(Item item, int stacksize, Enum meta) {
         super(item, stacksize, meta);
      }

      public NBTStack(ItemStack stack) {
         super(stack.getItem(), stack.stackSize, stack.getItemDamage());
         this.withNBT(stack.stackTagCompound);
      }

      public RecipesCommon.NBTStack withNBT(NBTTagCompound nbt) {
         this.nbt = nbt;
         return this;
      }

      public RecipesCommon.NBTStack initNBT() {
         if (this.nbt == null) {
            this.nbt = new NBTTagCompound();
         }

         return this;
      }

      public RecipesCommon.NBTStack setInt(String key, int value) {
         this.initNBT().nbt.setInteger(key, value);
         return this;
      }

      @Override
      public ItemStack toStack() {
         ItemStack stack = new ItemStack(this.item == null ? ModItems.nothing : this.item, this.stacksize, this.meta);
         if (this.nbt != null) {
            stack.stackTagCompound = (NBTTagCompound)this.nbt.copy();
         }

         return stack;
      }

      @Override
      public boolean matchesRecipe(ItemStack stack, boolean ignoreSize) {
         if (stack == null) {
            return false;
         } else if (stack.getItem() != this.item) {
            return false;
         } else if (this.meta != 32767 && stack.getItemDamage() != this.meta) {
            return false;
         } else if (!ignoreSize && stack.stackSize < this.stacksize) {
            return false;
         } else if (this.nbt != null && !this.nbt.hasNoTags() && stack.stackTagCompound == null) {
            return false;
         } else {
            if (this.nbt != null && stack.stackTagCompound != null) {
               for (String key : this.nbt.func_150296_c()) {
                  NBTBase tag = stack.stackTagCompound.getTag(key);
                  if (tag == null) {
                     return false;
                  }

                  if (!this.nbt.getTag(key).equals(tag)) {
                     return false;
                  }
               }
            }

            return true;
         }
      }

      public RecipesCommon.NBTStack copy() {
         return new RecipesCommon.NBTStack(this.item, this.stacksize, this.meta).withNBT(this.nbt != null ? (NBTTagCompound)this.nbt.copy() : null);
      }

      public RecipesCommon.NBTStack copy(int stacksize) {
         return new RecipesCommon.NBTStack(this.item, stacksize, this.meta).withNBT(this.nbt != null ? (NBTTagCompound)this.nbt.copy() : null);
      }

      @Override
      public int compareTo(RecipesCommon.AStack stack) {
         if (stack instanceof RecipesCommon.NBTStack) {
            RecipesCommon.NBTStack comp = (RecipesCommon.NBTStack)stack;
            int thisID = Item.getIdFromItem(this.item);
            int thatID = Item.getIdFromItem(comp.item);
            if (thisID > thatID) {
               return 1;
            } else if (thatID > thisID) {
               return -1;
            } else if (this.meta > comp.meta) {
               return 1;
            } else if (comp.meta > this.meta) {
               return -1;
            } else if (this.nbt != null && comp.nbt == null) {
               return 1;
            } else {
               return this.nbt == null && comp.nbt != null ? -1 : 0;
            }
         } else if (stack instanceof RecipesCommon.ComparableStack) {
            return 1;
         } else {
            return stack instanceof RecipesCommon.OreDictStack ? 1 : 0;
         }
      }

      @Override
      public String toString() {
         return this.stacksize + "x" + (this.item != null ? this.item.getUnlocalizedName() : "null") + "@" + this.meta + "?" + this.nbt;
      }
   }

   public static class OreDictStack extends RecipesCommon.AStack {
      public String name;

      public OreDictStack(String name) {
         this.name = name;
         this.stacksize = 1;
      }

      public OreDictStack(String name, int stacksize) {
         this(name);
         this.stacksize = stacksize;
      }

      public List<ItemStack> toStacks() {
         return OreDictionary.getOres(this.name);
      }

      public int compareTo(RecipesCommon.AStack stack) {
         if (stack instanceof RecipesCommon.OreDictStack) {
            RecipesCommon.OreDictStack comp = (RecipesCommon.OreDictStack)stack;
            return this.name.compareTo(comp.name);
         } else {
            return stack instanceof RecipesCommon.ComparableStack ? -1 : 0;
         }
      }

      public RecipesCommon.OreDictStack copy() {
         return new RecipesCommon.OreDictStack(this.name, this.stacksize);
      }

      public RecipesCommon.OreDictStack copy(int stacksize) {
         return new RecipesCommon.OreDictStack(this.name, stacksize);
      }

      @Override
      public boolean matchesRecipe(ItemStack stack, boolean ignoreSize) {
         if (stack == null) {
            return false;
         } else if (!ignoreSize && stack.stackSize < this.stacksize) {
            return false;
         } else {
            int[] ids = OreDictionary.getOreIDs(stack);
            if (ids != null && ids.length != 0) {
               for (int i = 0; i < ids.length; i++) {
                  if (this.name.equals(OreDictionary.getOreName(ids[i]))) {
                     return true;
                  }
               }

               return false;
            } else {
               return false;
            }
         }
      }

      @Override
      public List<ItemStack> extractForNEI() {
         List<ItemStack> fromDict = OreDictionary.getOres(this.name);
         List<ItemStack> ores = new ArrayList<>();

         for (ItemStack stack : fromDict) {
            ItemStack copy = stack.copy();
            copy.stackSize = this.stacksize;
            if (stack.getItemDamage() != 32767) {
               ores.add(copy);
            } else {
               ores.addAll(MainRegistry.proxy.getSubItems(copy));
            }
         }

         return ores;
      }

      @Override
      public int hashCode() {
         int prime = 31;
         int result = 1;
         result = 31 * result + (this.name == null ? 0 : this.name.hashCode());
         return 31 * result + this.stacksize;
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (obj == null) {
            return false;
         } else if (this.getClass() != obj.getClass()) {
            return false;
         } else {
            RecipesCommon.OreDictStack other = (RecipesCommon.OreDictStack)obj;
            if (this.name == null) {
               if (other.name != null) {
                  return false;
               }
            } else if (!this.name.equals(other.name)) {
               return false;
            }

            return this.stacksize == other.stacksize;
         }
      }

      @Override
      public String toString() {
         return this.stacksize + "x" + this.name;
      }
   }
}
