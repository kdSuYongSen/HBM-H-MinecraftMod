package com.hbm.tileentity.machine;

import com.hbm.handler.MissileStruct;
import com.hbm.inventory.container.ContainerMachineMissileAssembly;
import com.hbm.inventory.gui.GUIMachineMissileAssembly;
import com.hbm.items.weapon.ItemCustomMissile;
import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.TEMissileMultipartPacket;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TileEntityMachineMissileAssembly extends TileEntity implements ISidedInventory, IGUIProvider {
   private ItemStack[] slots = new ItemStack[6];
   public MissileStruct load;
   private static final int[] access = new int[]{0};
   private String customName;

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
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
      return this.hasCustomInventoryName() ? this.customName : "container.missileAssembly";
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

   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return false;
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

   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return access;
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return false;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         MissileStruct multipart = new MissileStruct(this.slots[1], this.slots[2], this.slots[3], this.slots[4]);
         PacketDispatcher.wrapper
            .sendToAllAround(
               new TEMissileMultipartPacket(this.xCoord, this.yCoord, this.zCoord, multipart),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 250.0)
            );
      }
   }

   public int fuselageState() {
      if (this.slots[2] != null && this.slots[2].getItem() instanceof ItemCustomMissilePart) {
         ItemCustomMissilePart part = (ItemCustomMissilePart)this.slots[2].getItem();
         if (part.type == ItemCustomMissilePart.PartType.FUSELAGE) {
            return 1;
         }
      }

      return 0;
   }

   public int chipState() {
      if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemCustomMissilePart) {
         ItemCustomMissilePart part = (ItemCustomMissilePart)this.slots[0].getItem();
         if (part.type == ItemCustomMissilePart.PartType.CHIP) {
            return 1;
         }
      }

      return 0;
   }

   public int warheadState() {
      if (this.slots[1] != null
         && this.slots[1].getItem() instanceof ItemCustomMissilePart
         && this.slots[2] != null
         && this.slots[2].getItem() instanceof ItemCustomMissilePart
         && this.slots[4] != null
         && this.slots[4].getItem() instanceof ItemCustomMissilePart) {
         ItemCustomMissilePart part = (ItemCustomMissilePart)this.slots[1].getItem();
         ItemCustomMissilePart fuselage = (ItemCustomMissilePart)this.slots[2].getItem();
         ItemCustomMissilePart thruster = (ItemCustomMissilePart)this.slots[4].getItem();
         if (part.type == ItemCustomMissilePart.PartType.WARHEAD
            && fuselage.type == ItemCustomMissilePart.PartType.FUSELAGE
            && thruster.type == ItemCustomMissilePart.PartType.THRUSTER) {
            float weight = (Float)part.attributes[2];
            float thrust = (Float)thruster.attributes[2];
            if (part.bottom == fuselage.top && weight <= thrust) {
               return 1;
            }
         }
      }

      return 0;
   }

   public int stabilityState() {
      if (this.slots[3] == null) {
         return -1;
      } else {
         if (this.slots[3] != null
            && this.slots[3].getItem() instanceof ItemCustomMissilePart
            && this.slots[2] != null
            && this.slots[2].getItem() instanceof ItemCustomMissilePart) {
            ItemCustomMissilePart part = (ItemCustomMissilePart)this.slots[3].getItem();
            ItemCustomMissilePart fuselage = (ItemCustomMissilePart)this.slots[2].getItem();
            if (part.top == fuselage.bottom && part.type == ItemCustomMissilePart.PartType.FINS) {
               return 1;
            }
         }

         return 0;
      }
   }

   public int thrusterState() {
      if (this.slots[4] != null
         && this.slots[4].getItem() instanceof ItemCustomMissilePart
         && this.slots[2] != null
         && this.slots[2].getItem() instanceof ItemCustomMissilePart) {
         ItemCustomMissilePart part = (ItemCustomMissilePart)this.slots[4].getItem();
         ItemCustomMissilePart fuselage = (ItemCustomMissilePart)this.slots[2].getItem();
         if (part.type == ItemCustomMissilePart.PartType.THRUSTER
            && fuselage.type == ItemCustomMissilePart.PartType.FUSELAGE
            && part.top == fuselage.bottom
            && (ItemCustomMissilePart.FuelType)part.attributes[0] == (ItemCustomMissilePart.FuelType)fuselage.attributes[0]) {
            return 1;
         }
      }

      return 0;
   }

   public boolean canBuild() {
      return this.slots[5] == null && this.chipState() == 1 && this.warheadState() == 1 && this.fuselageState() == 1 && this.thrusterState() == 1
         ? this.stabilityState() != 0
         : false;
   }

   public void construct() {
      if (this.canBuild()) {
         this.slots[5] = ItemCustomMissile.buildMissile(this.slots[0], this.slots[1], this.slots[2], this.slots[3], this.slots[4]).copy();
         if (this.stabilityState() == 1) {
            this.slots[3] = null;
         }

         this.slots[0] = null;
         this.slots[1] = null;
         this.slots[2] = null;
         this.slots[4] = null;
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.missileAssembly2", 1.0F, 1.0F);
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
      return new ContainerMachineMissileAssembly(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineMissileAssembly(player.inventory, this);
   }
}
