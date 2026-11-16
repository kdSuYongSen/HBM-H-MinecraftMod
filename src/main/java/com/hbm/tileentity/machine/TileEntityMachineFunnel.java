package com.hbm.tileentity.machine;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerFunnel;
import com.hbm.inventory.gui.GUIFunnel;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityMachineFunnel extends TileEntityMachineBase implements IGUIProvider, IControlReceiver {
   public int mode = 0;
   public static final int MODE_ALL = 0;
   public static final int MODE_3x3 = 1;
   public static final int MODE_2x2 = 2;
   public int[] topAccess = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
   public int[] bottomAccess = new int[]{9, 10, 11, 12, 13, 14, 15, 16, 17};
   protected TileEntityMachineAutocrafter.InventoryCraftingAuto craftingInventory = new TileEntityMachineAutocrafter.InventoryCraftingAuto(3, 3);
   public static final HashMap<RecipesCommon.ComparableStack, ItemStack> from4Cache = new HashMap<>();
   public static final HashMap<RecipesCommon.ComparableStack, ItemStack> from9Cache = new HashMap<>();

   public TileEntityMachineFunnel() {
      super(18);
   }

   @Override
   public String getName() {
      return "container.machineFunnel";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 9; i++) {
            if (this.slots[i] != null) {
               int stacksize = 9;
               ItemStack compressed = this.mode != 2 && this.slots[i].stackSize >= 9 ? this.getFrom9(this.slots[i]) : null;
               if (compressed == null) {
                  compressed = this.mode != 1 && this.slots[i].stackSize >= 4 ? this.getFrom4(this.slots[i]) : null;
                  stacksize = 4;
               }

               if (compressed != null && this.slots[i].stackSize >= stacksize) {
                  if (this.slots[i + 9] == null) {
                     this.slots[i + 9] = compressed.copy();
                     this.decrStackSize(i, stacksize);
                  } else if (this.slots[i + 9].getItem() == compressed.getItem()
                     && this.slots[i + 9].getItemDamage() == compressed.getItemDamage()
                     && this.slots[i + 9].stackSize + compressed.stackSize <= compressed.getMaxStackSize()) {
                     this.slots[i + 9].stackSize = this.slots[i + 9].stackSize + compressed.stackSize;
                     this.decrStackSize(i, stacksize);
                  }
               }
            }
         }

         this.networkPackNT(15);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.mode);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.mode = buf.readInt();
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return side == 0 ? this.bottomAccess : this.topAccess;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return j == 0 ? i > 8 : j != 1 && i < 9;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot > 8) {
         return false;
      } else {
         return this.slots[slot] != null ? true : this.getFrom9(stack) != null || this.getFrom4(stack) != null;
      }
   }

   public ItemStack getFrom4(ItemStack ingredient) {
      RecipesCommon.ComparableStack singular = new RecipesCommon.ComparableStack(ingredient).makeSingular();
      if (from4Cache.containsKey(singular)) {
         return from4Cache.get(singular);
      } else {
         this.craftingInventory.clear();
         this.craftingInventory.setInventorySlotContents(0, ingredient.copy());
         this.craftingInventory.setInventorySlotContents(1, ingredient.copy());
         this.craftingInventory.setInventorySlotContents(3, ingredient.copy());
         this.craftingInventory.setInventorySlotContents(4, ingredient.copy());
         ItemStack match = this.getMatch(this.craftingInventory);
         from4Cache.put(singular, match != null ? match.copy() : null);
         return match;
      }
   }

   public ItemStack getFrom9(ItemStack ingredient) {
      RecipesCommon.ComparableStack singular = new RecipesCommon.ComparableStack(ingredient).makeSingular();
      if (from9Cache.containsKey(singular)) {
         return from9Cache.get(singular);
      } else {
         this.craftingInventory.clear();

         for (int i = 0; i < 9; i++) {
            this.craftingInventory.setInventorySlotContents(i, ingredient.copy());
         }

         ItemStack match = this.getMatch(this.craftingInventory);
         from9Cache.put(singular, match != null ? match.copy() : null);
         return match;
      }
   }

   public ItemStack getMatch(InventoryCrafting grid) {
      for (Object o : CraftingManager.getInstance().getRecipeList()) {
         IRecipe recipe = (IRecipe)o;
         if (recipe.matches(grid, this.worldObj)) {
            return recipe.getCraftingResult(grid);
         }
      }

      return null;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.mode = nbt.getInteger("mode");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("mode", this.mode);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerFunnel(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIFunnel(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      this.mode++;
      if (this.mode > 2) {
         this.mode = 0;
      }

      this.markDirty();
   }
}
