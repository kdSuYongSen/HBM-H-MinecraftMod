package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.inventory.container.ContainerAutocrafter;
import com.hbm.inventory.gui.GUIAutocrafter;
import com.hbm.lib.Library;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityMachineAutocrafter extends TileEntityMachineBase implements IEnergyReceiverMK2, IGUIProvider, IControlReceiverFilter {
   public List<IRecipe> recipes = new ArrayList<>();
   public int recipeIndex;
   public int recipeCount;
   public ModulePatternMatcher matcher;
   protected TilePort.PortDef[] cachedPorts;
   protected TileEntityMachineAutocrafter.InventoryCraftingAuto craftingInventory = new TileEntityMachineAutocrafter.InventoryCraftingAuto(3, 3);
   public int[] access = new int[]{10, 11, 12, 13, 14, 15, 16, 17, 18, 19};
   public static int consumption = 100;
   public static long maxPower = consumption * 100;
   public long power;

   public TileEntityMachineAutocrafter() {
      super(21);
      this.matcher = new ModulePatternMatcher(9);
   }

   @Override
   public void nextMode(int i) {
      this.matcher.nextMode(this.worldObj, this.slots[i], i);
   }

   public void nextTemplate() {
      if (!this.worldObj.isRemote) {
         this.recipeIndex++;
         if (this.recipeIndex >= this.recipes.size()) {
            this.recipeIndex = 0;
         }

         if (!this.recipes.isEmpty()) {
            this.slots[9] = this.recipes.get(this.recipeIndex).getCraftingResult(this.getTemplateGrid());
         } else {
            this.slots[9] = null;
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.autocrafter";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 20, this.power, maxPower);
         if (!this.recipes.isEmpty() && this.power >= consumption) {
            IRecipe recipe = this.recipes.get(this.recipeIndex);
            if (recipe.matches(this.getRecipeGrid(), this.worldObj)) {
               ItemStack stack = recipe.getCraftingResult(this.getRecipeGrid());
               if (stack != null) {
                  boolean didCraft = false;
                  if (this.slots[19] == null) {
                     this.slots[19] = stack.copy();
                     didCraft = true;
                  } else if (this.slots[19].isItemEqual(stack)
                     && ItemStack.areItemStackTagsEqual(stack, this.slots[19])
                     && this.slots[19].stackSize + stack.stackSize <= this.slots[19].getMaxStackSize()) {
                     this.slots[19].stackSize = this.slots[19].stackSize + stack.stackSize;
                     didCraft = true;
                  }

                  if (didCraft) {
                     for (int i = 10; i < 19; i++) {
                        ItemStack ingredient = this.getStackInSlot(i);
                        if (ingredient != null) {
                           this.decrStackSize(i, 1);
                           if (this.slots[i] == null && ingredient.getItem().hasContainerItem(ingredient)) {
                              ItemStack container = ingredient.getItem().getContainerItem(ingredient);
                              if (container == null || !container.isItemStackDamageable() || container.getItemDamage() <= container.getMaxDamage()) {
                                 this.setInventorySlotContents(i, container);
                              }
                           }
                        }
                     }

                     this.power = this.power - consumption;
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
      buf.writeLong(this.power);
      this.matcher.serialize(buf);
      buf.writeInt(this.recipeCount);
      buf.writeInt(this.recipeIndex);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.matcher.deserialize(buf);
      this.recipeCount = buf.readInt();
      this.recipeIndex = buf.readInt();
   }

   public void updateTemplateGrid() {
      this.recipes = this.getMatchingRecipes(this.getTemplateGrid());
      this.recipeCount = this.recipes.size();
      this.recipeIndex = 0;
      if (!this.recipes.isEmpty()) {
         this.slots[9] = this.recipes.get(this.recipeIndex).getCraftingResult(this.getTemplateGrid());
      } else {
         this.slots[9] = null;
      }
   }

   public List<IRecipe> getMatchingRecipes(InventoryCrafting grid) {
      List<IRecipe> recipes = new ArrayList<>();

      for (Object o : CraftingManager.getInstance().getRecipeList()) {
         IRecipe recipe = (IRecipe)o;
         if (recipe.matches(grid, this.worldObj)) {
            recipes.add(recipe);
         }
      }

      return recipes;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return this.access;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      if (i == 19) {
         return true;
      } else if (i > 9 && i < 19) {
         ItemStack filter = this.slots[i - 10];
         return filter != null && this.matcher.modes[i - 10] != null && !this.matcher.modes[i - 10].isEmpty()
            ? !this.matcher.isValidForFilter(filter, i - 10, stack)
            : true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (stack.stackSize > 1 && stack.getItem().hasContainerItem(stack)) {
         return false;
      } else if (slot >= 10 && slot <= 18) {
         if (this.slots[slot - 10] == null) {
            return false;
         } else if (this.slots[slot] != null && this.slots[slot].stackSize + stack.stackSize > 4) {
            return false;
         } else if (stack.stackSize > 4) {
            return false;
         } else {
            List<Integer> validSlots = new ArrayList<>();

            for (int i = 0; i < 9; i++) {
               ItemStack filter = this.slots[i];
               if (filter != null && this.matcher.modes[i] != null && !this.matcher.modes[i].isEmpty() && this.matcher.isValidForFilter(filter, i, stack)) {
                  validSlots.add(i + 10);
                  if (i + 10 == slot && this.slots[slot] == null) {
                     return true;
                  }
               }
            }

            if (!validSlots.contains(slot)) {
               return false;
            } else {
               int size = this.slots[slot].stackSize;

               for (Integer ix : validSlots) {
                  ItemStack valid = this.slots[ix];
                  if (valid == null) {
                     return false;
                  }

                  if (valid.isItemEqual(stack) && valid.stackSize < size) {
                     return false;
                  }
               }

               return !stack.getItem().hasContainerItem(stack);
            }
         }
      } else {
         return false;
      }
   }

   public InventoryCrafting getTemplateGrid() {
      this.craftingInventory.loadIventory(this.slots, 0);
      return this.craftingInventory;
   }

   public InventoryCrafting getRecipeGrid() {
      this.craftingInventory.loadIventory(this.slots, 10);
      return this.craftingInventory;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.matcher.readFromNBT(nbt);
      this.recipes = this.getMatchingRecipes(this.getTemplateGrid());
      this.recipeCount = this.recipes.size();
      this.recipeIndex = nbt.getInteger("rec");
      if (!this.recipes.isEmpty()) {
         this.slots[9] = this.recipes.get(this.recipeIndex).getCraftingResult(this.getTemplateGrid());
      } else {
         this.slots[9] = null;
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.matcher.writeToNBT(nbt);
      nbt.setInteger("rec", this.recipeIndex);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerAutocrafter(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIAutocrafter(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void setFilterContents(NBTTagCompound nbt) {
      int slot = nbt.getInteger("slot");
      if (slot <= 8) {
         NBTTagCompound stack = nbt.getCompoundTag("stack");
         ItemStack item = ItemStack.loadItemStackFromNBT(stack);
         this.setInventorySlotContents(slot, item);
         this.matcher.initPatternSmart(this.getWorldObj(), item, slot);
         this.getWorldObj().markTileEntityChunkModified(super.xCoord, super.yCoord, super.zCoord, this);
         this.updateTemplateGrid();
      }
   }

   @Override
   public int[] getFilterSlots() {
      return new int[]{0, 9};
   }

   public static class InventoryCraftingAuto extends InventoryCrafting {
      public InventoryCraftingAuto(int width, int height) {
         super(new TileEntityMachineAutocrafter.InventoryCraftingAuto.ContainerBlank(), width, height);
      }

      public void loadIventory(ItemStack[] slots, int start) {
         for (int i = 0; i < this.getSizeInventory(); i++) {
            this.setInventorySlotContents(i, slots[start + i]);
         }
      }

      public void clear() {
         for (int i = 0; i < this.getSizeInventory(); i++) {
            this.setInventorySlotContents(i, null);
         }
      }

      public static class ContainerBlank extends Container {
         public void onCraftMatrixChanged(IInventory inventory) {
         }

         public boolean canInteractWith(EntityPlayer player) {
            return false;
         }
      }
   }
}
