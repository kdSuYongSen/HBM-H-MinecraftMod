package com.hbm.saveddata;

import com.hbm.interfaces.NotableComments;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.AnnihilatorRecipes;
import com.hbm.util.ItemStackUtil;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

@NotableComments
public class AnnihilatorSavedData extends WorldSavedData {
   public static final String KEY = "annihilator";
   public HashMap<String, AnnihilatorSavedData.AnnihilatorPool> pools = new HashMap<>();

   public AnnihilatorSavedData() {
      super("annihilator");
      this.markDirty();
   }

   public AnnihilatorSavedData(String name) {
      super(name);
   }

   public void readFromNBT(NBTTagCompound nbt) {
      NBTTagList pools = nbt.getTagList("pools", 10);

      for (int i = 0; i < pools.tagCount(); i++) {
         NBTTagCompound poolCompound = pools.getCompoundTagAt(i);
         String poolName = poolCompound.getString("poolname");
         AnnihilatorSavedData.AnnihilatorPool pool = new AnnihilatorSavedData.AnnihilatorPool();
         pool.deserialize(poolCompound.getTagList("pool", 10));
         this.pools.put(poolName, pool);
      }
   }

   public void writeToNBT(NBTTagCompound nbt) {
      NBTTagList pools = new NBTTagList();

      for (Entry<String, AnnihilatorSavedData.AnnihilatorPool> entry : this.pools.entrySet()) {
         NBTTagCompound pool = new NBTTagCompound();
         NBTTagList poolList = new NBTTagList();
         entry.getValue().serialize(poolList);
         pool.setString("poolname", entry.getKey());
         pool.setTag("pool", poolList);
         pools.appendTag(pool);
      }

      nbt.setTag("pools", pools);
   }

   public static AnnihilatorSavedData getData(World worldObj) {
      AnnihilatorSavedData data = (AnnihilatorSavedData)worldObj.perWorldStorage.loadData(AnnihilatorSavedData.class, "annihilator");
      if (data == null) {
         worldObj.perWorldStorage.setData("annihilator", new AnnihilatorSavedData());
         data = (AnnihilatorSavedData)worldObj.perWorldStorage.loadData(AnnihilatorSavedData.class, "annihilator");
      }

      return data;
   }

   public AnnihilatorSavedData.AnnihilatorPool grabPool(String pool) {
      AnnihilatorSavedData.AnnihilatorPool poolInstance = this.pools.get(pool);
      if (poolInstance == null) {
         poolInstance = new AnnihilatorSavedData.AnnihilatorPool();
         this.pools.put(pool, poolInstance);
      }

      return poolInstance;
   }

   public ItemStack pushToPool(String pool, FluidType type, long amount, boolean alwaysPayOut) {
      AnnihilatorSavedData.AnnihilatorPool poolInstance = this.grabPool(pool);
      ItemStack payout = poolInstance.increment(type, amount, alwaysPayOut);
      this.markDirty();
      return payout;
   }

   public ItemStack pushToPool(String pool, ItemStack stack, boolean alwaysPayOut) {
      AnnihilatorSavedData.AnnihilatorPool poolInstance = this.grabPool(pool);
      ItemStack itemPayout = poolInstance.increment(stack.getItem(), stack.stackSize, alwaysPayOut);
      ItemStack compPayout = poolInstance.increment(new RecipesCommon.ComparableStack(stack).makeSingular(), stack.stackSize, alwaysPayOut);
      ItemStack dictPayout = null;

      for (String name : ItemStackUtil.getOreDictNames(stack)) {
         if (name != null && !name.isEmpty()) {
            ItemStack payout = poolInstance.increment(name, stack.stackSize, alwaysPayOut);
            if (payout != null) {
               dictPayout = payout;
            }
         }
      }

      this.markDirty();
      return dictPayout != null ? dictPayout : (compPayout != null ? compPayout : itemPayout);
   }

   public static class AnnihilatorPool {
      public HashMap<Object, BigInteger> items = new HashMap<>();

      public ItemStack increment(Object type, long amount, boolean alwaysPayOut) {
         ItemStack payout = null;
         BigInteger counter = this.items.get(type);
         if (counter == null) {
            counter = BigInteger.valueOf(amount);
            payout = AnnihilatorRecipes.getHighestPayoutFromKey(type, BigInteger.ZERO, counter);
         } else {
            counter = counter.add(BigInteger.valueOf(amount));
            payout = AnnihilatorRecipes.getHighestPayoutFromKey(type, alwaysPayOut ? null : counter, counter);
         }

         this.items.put(type, counter);
         return payout;
      }

      public void serialize(NBTTagList nbt) {
         for (Entry<Object, BigInteger> entry : this.items.entrySet()) {
            NBTTagCompound compound = new NBTTagCompound();
            this.serializeKey(compound, entry.getKey());
            compound.setByteArray("amount", entry.getValue().toByteArray());
            nbt.appendTag(compound);
         }
      }

      public void deserialize(NBTTagList nbt) {
         try {
            for (int i = 0; i < nbt.tagCount(); i++) {
               NBTTagCompound compound = (NBTTagCompound)nbt.tagList.get(i);
               Object key = this.deserializeKey(compound);
               if (key != null) {
                  this.items.put(key, new BigInteger(compound.getByteArray("amount")));
               }
            }
         } catch (Throwable var5) {
         }
      }

      public void serializeKey(NBTTagCompound nbt, Object key) {
         if (key instanceof Item) {
            Item item = (Item)key;
            nbt.setByte("key", (byte)0);
            nbt.setString("item", Item.itemRegistry.getNameForObject(item));
         }

         if (key instanceof RecipesCommon.ComparableStack) {
            RecipesCommon.ComparableStack comp = (RecipesCommon.ComparableStack)key;
            nbt.setByte("key", (byte)1);
            nbt.setString("item", Item.itemRegistry.getNameForObject(comp.item));
            nbt.setShort("meta", (short)comp.meta);
         }

         if (key instanceof FluidType) {
            FluidType type = (FluidType)key;
            nbt.setByte("key", (byte)2);
            nbt.setString("fluid", type.getName());
         }

         if (key instanceof String) {
            nbt.setByte("key", (byte)3);
            nbt.setString("dict", (String)key);
         }
      }

      public Object deserializeKey(NBTTagCompound nbt) {
         try {
            byte key = nbt.getByte("key");
            if (key == 0) {
               return Item.itemRegistry.getObject(nbt.getString("item"));
            }

            if (key == 1) {
               return new RecipesCommon.ComparableStack((Item)Item.itemRegistry.getObject(nbt.getString("item")), 1, nbt.getShort("meta"));
            }

            if (key == 2) {
               return Fluids.fromName(nbt.getString("fluid"));
            }

            if (key == 3) {
               return nbt.getString("dict");
            }
         } catch (Throwable var3) {
         }

         return null;
      }
   }
}
