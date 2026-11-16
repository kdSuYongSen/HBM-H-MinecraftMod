package com.hbm.items.block;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.ServerConfig;
import com.hbm.inventory.container.ContainerCrateDesh;
import com.hbm.inventory.container.ContainerCrateIron;
import com.hbm.inventory.container.ContainerCrateSteel;
import com.hbm.inventory.container.ContainerCrateTungsten;
import com.hbm.inventory.container.ContainerSafe;
import com.hbm.inventory.gui.GUICrateDesh;
import com.hbm.inventory.gui.GUICrateIron;
import com.hbm.inventory.gui.GUICrateSteel;
import com.hbm.inventory.gui.GUICrateTungsten;
import com.hbm.inventory.gui.GUISafe;
import com.hbm.items.ItemInventory;
import com.hbm.items.tool.ItemKey;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.tileentity.machine.storage.TileEntityCrateDesh;
import com.hbm.tileentity.machine.storage.TileEntityCrateIron;
import com.hbm.tileentity.machine.storage.TileEntityCrateSteel;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import com.hbm.tileentity.machine.storage.TileEntitySafe;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ItemBlockStorageCrate extends ItemBlockBase implements IGUIProvider {
   public ItemBlockStorageCrate(Block block) {
      super(block);
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 1;
   }

   public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      return ServerConfig.CRATE_OPEN_HELD.get() && !player.isSneaking() && Block.getBlockFromItem(stack.getItem()) != ModBlocks.mass_storage
         ? false
         : super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!ServerConfig.CRATE_OPEN_HELD.get()) {
         return stack;
      } else {
         Block block = Block.getBlockFromItem(player.getHeldItem().getItem());
         if (block == ModBlocks.mass_storage) {
            return stack;
         } else {
            if (!world.isRemote && stack.stackSize == 1) {
               if (stack.stackTagCompound != null && stack.stackTagCompound.hasKey("lock")) {
                  for (ItemStack item : player.inventory.mainInventory) {
                     if (item != null
                        && item.getItem() instanceof ItemKey
                        && item.stackTagCompound != null
                        && item.stackTagCompound.getInteger("pins") == stack.stackTagCompound.getInteger("lock")) {
                        TileEntityCrateBase.spawnSpiders(player, world, stack);
                        player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
                        break;
                     }
                  }

                  return stack;
               }

               TileEntityCrateBase.spawnSpiders(player, world, stack);
               player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
            }

            return stack;
         }
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      Block block = Block.getBlockFromItem(player.getHeldItem().getItem());
      if (block == ModBlocks.crate_iron) {
         return new ContainerCrateIron(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.crate_steel) {
         return new ContainerCrateSteel(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.crate_desh) {
         return new ContainerCrateDesh(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.crate_tungsten) {
         return new ContainerCrateTungsten(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.safe) {
         return new ContainerSafe(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else {
         throw new NullPointerException();
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      Block block = Block.getBlockFromItem(player.getHeldItem().getItem());
      if (block == ModBlocks.crate_iron) {
         return new GUICrateIron(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.crate_steel) {
         return new GUICrateSteel(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.crate_desh) {
         return new GUICrateDesh(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.crate_tungsten) {
         return new GUICrateTungsten(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else if (block == ModBlocks.safe) {
         return new GUISafe(player.inventory, new ItemBlockStorageCrate.InventoryCrate(player, player.getHeldItem()));
      } else {
         throw new NullPointerException();
      }
   }

   public static class InventoryCrate extends ItemInventory {
      public static Random rand = new Random();

      public InventoryCrate(EntityPlayer player, ItemStack crate) {
         this.player = player;
         this.target = crate;
         this.slots = new ItemStack[this.getSizeInventory()];
         if (this.target.stackTagCompound == null) {
            this.target.stackTagCompound = new NBTTagCompound();
            this.target.stackTagCompound.setLong("stacklock", rand.nextLong());
         }

         for (int i = 0; i < this.slots.length; i++) {
            this.slots[i] = ItemStack.loadItemStackFromNBT(this.target.stackTagCompound.getCompoundTag("slot" + i));
         }
      }

      @Nonnull
      public static TileEntityCrateBase findCrateType(Item crate) {
         Block block = Block.getBlockFromItem(crate);
         if (block == ModBlocks.crate_iron) {
            return new TileEntityCrateIron();
         } else if (block == ModBlocks.crate_steel) {
            return new TileEntityCrateSteel();
         } else if (block == ModBlocks.crate_desh) {
            return new TileEntityCrateDesh();
         } else if (block == ModBlocks.crate_tungsten) {
            return new TileEntityCrateTungsten();
         } else if (block == ModBlocks.safe) {
            return new TileEntitySafe();
         } else {
            throw new NullPointerException();
         }
      }

      public int getSizeInventory() {
         return findCrateType(this.target.getItem()).getSizeInventory();
      }

      public String getInventoryName() {
         TileEntityCrateBase tile = findCrateType(this.target.getItem());
         if (this.hasCustomInventoryName()) {
            tile.setCustomName(this.target.getDisplayName());
         }

         return tile.getInventoryName();
      }

      public boolean hasCustomInventoryName() {
         return this.target.hasDisplayName();
      }

      @Override
      public boolean isUseableByPlayer(EntityPlayer player) {
         return player.getHeldItem() == this.target;
      }

      @Override
      public void markDirty() {
         NBTTagCompound nbt = this.target.stackTagCompound != null ? this.target.stackTagCompound : new NBTTagCompound();
         int invSize = this.getSizeInventory();
         nbt.removeTag("stacklock");

         for (int i = 0; i < invSize; i++) {
            ItemStack stack = this.getStackInSlot(i);
            if (stack == null) {
               nbt.removeTag("slot" + i);
            } else {
               NBTTagCompound slot = new NBTTagCompound();
               stack.writeToNBT(slot);
               nbt.setTag("slot" + i, slot);
            }
         }

         nbt.setLong("stacklock", rand.nextLong());
         this.target.setTagCompound(nbt);
      }

      @Override
      public void closeInventory() {
         super.closeInventory();
         this.target.setTagCompound(this.checkNBT(this.target.getTagCompound()));
         this.player.inventoryContainer.detectAndSendChanges();
         if (this.target.stackTagCompound != null) {
            this.target.stackTagCompound.removeTag("stacklock");
            if (this.target.stackTagCompound.hasNoTags()) {
               this.target.setTagCompound(null);
            } else {
               this.target.stackTagCompound.setLong("stacklock", rand.nextLong());
            }
         }
      }
   }
}
