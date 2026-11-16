package com.hbm.items.machine;

import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemBlueprints extends Item {
   @SideOnly(Side.CLIENT)
   protected IIcon iconDiscover;
   @SideOnly(Side.CLIENT)
   protected IIcon iconSecret;
   @SideOnly(Side.CLIENT)
   protected IIcon icon528;

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      this.iconDiscover = reg.registerIcon(this.getIconString() + "_discover");
      this.iconSecret = reg.registerIcon(this.getIconString() + "_secret");
      this.icon528 = reg.registerIcon(this.getIconString() + "_528");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconIndex(ItemStack stack) {
      return this.getIcon(stack, 0);
   }

   public IIcon getIcon(ItemStack stack, int pass) {
      if (stack.hasTagCompound()) {
         String poolName = stack.stackTagCompound.getString("pool");
         if (poolName == null) {
            return this.itemIcon;
         }

         if (poolName.startsWith("discover.")) {
            return this.iconDiscover;
         }

         if (poolName.startsWith("secret.")) {
            return this.iconSecret;
         }

         if (poolName.startsWith("528.")) {
            return this.icon528;
         }
      }

      return this.itemIcon;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (Entry<String, List<String>> pool : GenericRecipes.blueprintPools.entrySet()) {
         String poolName = pool.getKey();
         if (!poolName.startsWith("secret.")) {
            list.add(make(poolName));
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (world.isRemote) {
         return stack;
      } else if (!stack.hasTagCompound()) {
         return stack;
      } else {
         String poolName = stack.stackTagCompound.getString("pool");
         if (poolName.startsWith("secret.")) {
            return stack;
         } else if (!player.inventory.hasItem(Items.paper)) {
            return stack;
         } else {
            player.inventory.consumeInventoryItem(Items.paper);
            player.swingItem();
            ItemStack copy = stack.copy();
            copy.stackSize = 1;
            if (!player.capabilities.isCreativeMode) {
               if (stack.stackSize < stack.getMaxStackSize()) {
                  stack.stackSize++;
                  return stack;
               }

               if (!player.inventory.addItemStackToInventory(copy)) {
                  copy = stack.copy();
                  copy.stackSize = 1;
                  player.dropPlayerItemWithRandomChoice(copy, false);
               }

               player.inventoryContainer.detectAndSendChanges();
            } else {
               player.dropPlayerItemWithRandomChoice(copy, false);
            }

            return stack;
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      if (stack.hasTagCompound()) {
         String poolName = stack.stackTagCompound.getString("pool");
         List<String> pool = GenericRecipes.blueprintPools.get(poolName);
         if (pool != null && !pool.isEmpty()) {
            if (poolName.startsWith("secret.")) {
               list.add(EnumChatFormatting.RED + "Cannot be copied!");
            } else {
               list.add(EnumChatFormatting.YELLOW + "Right-click to copy (requires paper)");
            }

            for (String name : pool) {
               GenericRecipe recipe = GenericRecipes.nameToRecipeGlobal.get(name);
               if (recipe != null) {
                  list.add(recipe.getLocalizedName());
               }
            }
         }
      }
   }

   public static String grabPool(ItemStack stack) {
      if (stack == null) {
         return null;
      } else if (stack.getItem() != ModItems.blueprints) {
         return null;
      } else if (!stack.hasTagCompound()) {
         return null;
      } else {
         return !stack.stackTagCompound.hasKey("pool") ? null : stack.stackTagCompound.getString("pool");
      }
   }

   public static ItemStack make(String pool) {
      ItemStack stack = new ItemStack(ModItems.blueprints);
      stack.stackTagCompound = new NBTTagCompound();
      stack.stackTagCompound.setString("pool", pool);
      return stack;
   }
}
