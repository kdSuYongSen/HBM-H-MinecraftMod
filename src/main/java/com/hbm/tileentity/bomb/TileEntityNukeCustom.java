package com.hbm.tileentity.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerNukeCustom;
import com.hbm.inventory.gui.GUINukeCustom;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TileEntityNukeCustom extends TileEntity implements ISidedInventory, IGUIProvider {
   public ItemStack[] slots = new ItemStack[27];
   private String customName;
   public static HashMap<RecipesCommon.ComparableStack, TileEntityNukeCustom.CustomNukeEntry> entries = new HashMap<>();
   public float tnt;
   public float nuke;
   public float hydro;
   public float amat;
   public float dirty;
   public float schrab;
   public float euph;

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
   }

   public ItemStack decrStackSize(int i, int j) {
      if (this.slots[i] != null) {
         if (this.slots[i].stackSize <= j) {
            ItemStack itemStack = this.slots[i];
            this.slots[i] = null;
            return itemStack;
         } else {
            ItemStack itemStack1 = this.slots[i].splitStack(j);
            if (this.slots[i].stackSize == 0) {
               this.slots[i] = null;
            }

            return itemStack1;
         }
      } else {
         return null;
      }
   }

   public ItemStack getStackInSlotOnClosing(int i) {
      if (this.slots[i] != null) {
         ItemStack itemStack = this.slots[i];
         this.slots[i] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int i, ItemStack itemStack) {
      this.slots[i] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : "container.nukeCustom";
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int p_94041_1_, ItemStack p_94041_2_) {
      return false;
   }

   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return new int[0];
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return false;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      this.customName = nbt.getString("name");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.slots[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("items", list);
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   public static void registerBombItems() {
      entries.put(new RecipesCommon.ComparableStack(Items.gunpowder), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 0.8F));
      entries.put(new RecipesCommon.ComparableStack(Blocks.tnt), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 4.0F));
      entries.put(new RecipesCommon.ComparableStack(ModBlocks.det_cord), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 1.5F));
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_semtex), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 8.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModBlocks.det_charge), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 15.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModBlocks.red_barrel), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 2.5F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModBlocks.pink_barrel), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 4.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.custom_tnt), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 10.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_u233), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 15.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_u235), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 15.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_pu239), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 25.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_pu241), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 25.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_neptunium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 30.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_u233), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.5F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_u235), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.5F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_pu239), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 2.5F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_pu241), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 2.5F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_neptunium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 3.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.powder_neptunium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 30.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.custom_nuke), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 30.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.cell_deuterium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.HYDRO, 20.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.cell_tritium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.HYDRO, 30.0F)
      );
      entries.put(new RecipesCommon.ComparableStack(ModItems.lithium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.HYDRO, 20.0F));
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.custom_hydro), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.HYDRO, 30.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.cell_antimatter), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.AMAT, 5.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.custom_amat), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.AMAT, 15.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.egg_balefire_shard),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.AMAT, 15.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.egg_balefire), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.AMAT, 150.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_tungsten), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.DIRTY, 1.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.custom_dirty), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.DIRTY, 10.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_schrabidium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.SCHRAB, 5.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModBlocks.block_schrabidium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.SCHRAB, 50.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_schrabidium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.SCHRAB, 0.5F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.powder_schrabidium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.SCHRAB, 5.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.cell_sas3), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.SCHRAB, 7.5F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.cell_anti_schrabidium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.SCHRAB, 15.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.custom_schrab), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.SCHRAB, 15.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_euphemium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.EUPH, 1.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_euphemium), new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.EUPH, 1.0F)
      );
      entries.put(
         new RecipesCommon.ComparableStack(Items.redstone),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 1.05F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(Blocks.redstone_block),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.TNT, 1.5F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_uranium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.05F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_plutonium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.15F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_u238),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.1F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_pu238),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.15F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_uranium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.005F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_plutonium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.15F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_u238),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.01F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nugget_pu238),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.015F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.powder_uranium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.05F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.powder_plutonium),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.NUKE, 1.15F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.ingot_pu240),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.DIRTY, 1.05F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModItems.nuclear_waste),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.DIRTY, 1.025F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModBlocks.block_waste),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.DIRTY, 1.25F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
      entries.put(
         new RecipesCommon.ComparableStack(ModBlocks.yellow_barrel),
         new TileEntityNukeCustom.CustomNukeEntry(TileEntityNukeCustom.EnumBombType.DIRTY, 1.2F, TileEntityNukeCustom.EnumEntryType.MULT)
      );
   }

   public void updateEntity() {
      float tnt = 0.0F;
      float tntMod = 1.0F;
      float nuke = 0.0F;
      float nukeMod = 1.0F;
      float hydro = 0.0F;
      float hydroMod = 1.0F;
      float amat = 0.0F;
      float amatMod = 1.0F;
      float dirty = 0.0F;
      float dirtyMod = 1.0F;
      float schrab = 0.0F;
      float schrabMod = 1.0F;
      float euph = 0.0F;

      for (ItemStack stack : this.slots) {
         if (stack != null) {
            RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack).makeSingular();
            TileEntityNukeCustom.CustomNukeEntry ent = entries.get(comp);
            if (ent != null) {
               if (ent.entry == TileEntityNukeCustom.EnumEntryType.ADD) {
                  switch (ent.type) {
                     case TNT:
                        tnt += ent.value * stack.stackSize;
                        break;
                     case NUKE:
                        nuke += ent.value * stack.stackSize;
                        break;
                     case HYDRO:
                        hydro += ent.value * stack.stackSize;
                        break;
                     case AMAT:
                        amat += ent.value * stack.stackSize;
                        break;
                     case DIRTY:
                        dirty += ent.value * stack.stackSize;
                        break;
                     case SCHRAB:
                        schrab += ent.value * stack.stackSize;
                        break;
                     case EUPH:
                        euph += ent.value * stack.stackSize;
                  }
               } else if (ent.entry == TileEntityNukeCustom.EnumEntryType.MULT) {
                  switch (ent.type) {
                     case TNT:
                        tntMod *= ent.value * stack.stackSize;
                        break;
                     case NUKE:
                        nukeMod *= ent.value * stack.stackSize;
                        break;
                     case HYDRO:
                        hydroMod *= ent.value * stack.stackSize;
                        break;
                     case AMAT:
                        amatMod *= ent.value * stack.stackSize;
                        break;
                     case DIRTY:
                        dirtyMod *= ent.value * stack.stackSize;
                        break;
                     case SCHRAB:
                        schrabMod *= ent.value * stack.stackSize;
                  }
               }
            }
         }
      }

      tnt *= tntMod;
      nuke *= nukeMod;
      hydro *= hydroMod;
      amat *= amatMod;
      dirty *= dirtyMod;
      schrab *= schrabMod;
      if (tnt < 16.0F) {
         nuke = 0.0F;
      }

      if (nuke < 100.0F) {
         hydro = 0.0F;
      }

      if (nuke < 50.0F) {
         amat = 0.0F;
      }

      if (nuke < 50.0F) {
         schrab = 0.0F;
      }

      if (schrab == 0.0F) {
         euph = 0.0F;
      }

      this.tnt = tnt;
      this.nuke = nuke;
      this.hydro = hydro;
      this.amat = amat;
      this.dirty = dirty;
      this.schrab = schrab;
      this.euph = euph;
   }

   public float getNukeAdj() {
      return this.nuke == 0.0F ? 0.0F : Math.min(this.nuke + this.tnt / 2.0F, 200.0F);
   }

   public float getHydroAdj() {
      return this.hydro == 0.0F ? 0.0F : Math.min(this.hydro + this.nuke / 2.0F + this.tnt / 4.0F, 350.0F);
   }

   public float getAmatAdj() {
      return this.amat == 0.0F ? 0.0F : Math.min(this.amat + this.hydro / 2.0F + this.nuke / 4.0F + this.tnt / 8.0F, 350.0F);
   }

   public float getSchrabAdj() {
      return this.schrab == 0.0F ? 0.0F : Math.min(this.schrab + this.amat / 2.0F + this.hydro / 4.0F + this.nuke / 8.0F + this.tnt / 16.0F, 250.0F);
   }

   public boolean isFalling() {
      for (ItemStack stack : this.slots) {
         if (stack != null && stack.getItem() == ModItems.custom_fall) {
            return true;
         }
      }

      return false;
   }

   public void destruct() {
      this.clearSlots();
      this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.xCoord, false);
   }

   public void clearSlots() {
      for (int i = 0; i < this.slots.length; i++) {
         this.slots[i] = null;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerNukeCustom(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUINukeCustom(player.inventory, this);
   }

   public static class CustomNukeEntry {
      public TileEntityNukeCustom.EnumBombType type;
      public TileEntityNukeCustom.EnumEntryType entry;
      public float value;

      public CustomNukeEntry(TileEntityNukeCustom.EnumBombType type, float value) {
         this.type = type;
         this.entry = TileEntityNukeCustom.EnumEntryType.ADD;
         this.value = value;
      }

      public CustomNukeEntry(TileEntityNukeCustom.EnumBombType type, float value, TileEntityNukeCustom.EnumEntryType entry) {
         this(type, value);
         this.entry = entry;
      }
   }

   public static enum EnumBombType {
      TNT("TNT"),
      NUKE("Nuclear"),
      HYDRO("Hydrogen"),
      AMAT("Antimatter"),
      DIRTY("Salted"),
      SCHRAB("Schrabidium"),
      EUPH("Anti Mass");

      String name;

      private EnumBombType(String name) {
         this.name = name;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }

   public static enum EnumEntryType {
      ADD,
      MULT;
   }
}
