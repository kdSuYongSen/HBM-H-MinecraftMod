package com.hbm.tileentity.machine;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerMachineAmmoPress;
import com.hbm.inventory.gui.GUIMachineAmmoPress;
import com.hbm.inventory.recipes.AmmoPressRecipes;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TileEntityMachineAmmoPress extends TileEntityMachineBase implements IControlReceiver, IGUIProvider {
   public int selectedRecipe = -1;
   public TileEntityMachineAmmoPress.AnimationState animState = TileEntityMachineAmmoPress.AnimationState.LIFTING;
   public int playAnimation = 0;
   public float prevLift = 0.0F;
   public float lift = 0.0F;
   public float prevPress = 0.0F;
   public float press = 0.0F;
   public static boolean recipeLock = false;
   public int[] access = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
   AxisAlignedBB bb = null;

   public TileEntityMachineAmmoPress() {
      super(10);
   }

   @Override
   public String getName() {
      return "container.machineAmmoPress";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.playAnimation > 0) {
            this.playAnimation--;
         }

         this.performRecipe();
         this.networkPackNT(25);
      } else {
         this.prevLift = this.lift;
         this.prevPress = this.press;
         if (this.playAnimation > 0 || this.lift > 0.0F) {
            switch (this.animState) {
               case LIFTING:
                  this.lift += 0.025F;
                  if (this.lift >= 1.0F) {
                     this.lift = 1.0F;
                     this.animState = TileEntityMachineAmmoPress.AnimationState.PRESSING;
                  }
                  break;
               case PRESSING:
                  this.press += 0.05F;
                  if (this.press >= 1.0F) {
                     this.press = 1.0F;
                     this.animState = TileEntityMachineAmmoPress.AnimationState.RETRACTING;
                  }
                  break;
               case RETRACTING:
                  this.press -= 0.05F;
                  if (this.press <= 0.0F) {
                     this.press = 0.0F;
                     this.animState = TileEntityMachineAmmoPress.AnimationState.LOWERING;
                  }
                  break;
               case LOWERING:
                  this.lift -= 0.025F;
                  if (this.lift <= 0.0F) {
                     this.lift = 0.0F;
                     this.animState = TileEntityMachineAmmoPress.AnimationState.LIFTING;
                  }
            }
         }
      }
   }

   @Override
   public void setInventorySlotContents(int slot, ItemStack stack) {
      super.setInventorySlotContents(slot, stack);
   }

   public void performRecipe() {
      if (this.selectedRecipe >= 0 && this.selectedRecipe < AmmoPressRecipes.recipes.size()) {
         AmmoPressRecipes.AmmoPressRecipe recipe = AmmoPressRecipes.recipes.get(this.selectedRecipe);
         if (this.slots[9] != null) {
            if (this.slots[9].getItem() != recipe.output.getItem()) {
               return;
            }

            if (this.slots[9].getItemDamage() != recipe.output.getItemDamage()) {
               return;
            }

            if (this.slots[9].stackSize + recipe.output.stackSize > this.slots[9].getMaxStackSize()) {
               return;
            }
         }

         if (this.hasIngredients(recipe)) {
            this.produceAmmo(recipe);
            this.performRecipe();
         }
      }
   }

   public boolean hasIngredients(AmmoPressRecipes.AmmoPressRecipe recipe) {
      for (int i = 0; i < 9; i++) {
         if (recipe.input[i] != null || this.slots[i] != null) {
            if (recipe.input[i] != null && this.slots[i] == null) {
               return false;
            }

            if (recipe.input[i] == null && this.slots[i] != null) {
               return false;
            }

            if (!recipe.input[i].matchesRecipe(this.slots[i], false)) {
               return false;
            }
         }
      }

      return true;
   }

   protected void produceAmmo(AmmoPressRecipes.AmmoPressRecipe recipe) {
      for (int i = 0; i < 9; i++) {
         if (recipe.input[i] != null) {
            this.decrStackSize(i, recipe.input[i].stacksize);
         }
      }

      if (this.slots[9] == null) {
         this.slots[9] = recipe.output.copy();
      } else {
         this.slots[9].stackSize = this.slots[9].stackSize + recipe.output.stackSize;
      }

      this.playAnimation = 40;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return this.access;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return i == 9;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot > 8) {
         return false;
      } else if (this.selectedRecipe >= 0 && this.selectedRecipe < AmmoPressRecipes.recipes.size()) {
         AmmoPressRecipes.AmmoPressRecipe recipe = AmmoPressRecipes.recipes.get(this.selectedRecipe);
         return recipe.input[slot] == null ? false : recipe.input[slot].matchesRecipe(stack, true);
      } else {
         return false;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.selectedRecipe);
      buf.writeInt(this.playAnimation);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.selectedRecipe = buf.readInt();
      this.playAnimation = buf.readInt();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.selectedRecipe = nbt.getInteger("recipe");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("recipe", this.selectedRecipe);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      int newRecipe = data.getInteger("selection");
      if (newRecipe == this.selectedRecipe) {
         this.selectedRecipe = -1;
      } else {
         this.selectedRecipe = newRecipe;
      }

      this.markDirty();
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineAmmoPress(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineAmmoPress(player.inventory, this);
   }

   public static enum AnimationState {
      LIFTING,
      PRESSING,
      RETRACTING,
      LOWERING;
   }
}
