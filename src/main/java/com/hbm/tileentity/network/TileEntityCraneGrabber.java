package com.hbm.tileentity.network;

import api.hbm.conveyor.IConveyorBelt;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.CraneInserter;
import com.hbm.entity.item.EntityMovingItem;
import com.hbm.inventory.container.ContainerCraneGrabber;
import com.hbm.inventory.gui.GUICraneGrabber;
import com.hbm.items.ModItems;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.InventoryUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCraneGrabber extends TileEntityCraneBase implements IGUIProvider, IControlReceiverFilter {
   public boolean isWhitelist = false;
   public ModulePatternMatcher matcher;
   public long lastGrabbedTick = 0L;

   public TileEntityCraneGrabber() {
      super(11);
      this.matcher = new ModulePatternMatcher(9);
   }

   @Override
   public void nextMode(int i) {
      this.matcher.nextMode(this.worldObj, this.slots[i], i);
   }

   @Override
   public String getName() {
      return "container.craneGrabber";
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         int delay = 20;
         if (this.slots[10] != null && this.slots[10].getItem() == ModItems.upgrade_ejector) {
            switch (this.slots[10].getItemDamage()) {
               case 0:
                  delay = 10;
                  break;
               case 1:
                  delay = 5;
                  break;
               case 2:
                  delay = 2;
            }
         }

         if (this.worldObj.getTotalWorldTime() >= this.lastGrabbedTick + delay
            && !this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)) {
            int amount = 1;
            if (this.slots[9] != null && this.slots[9].getItem() == ModItems.upgrade_stack) {
               switch (this.slots[9].getItemDamage()) {
                  case 0:
                     amount = 4;
                     break;
                  case 1:
                     amount = 16;
                     break;
                  case 2:
                     amount = 64;
               }
            }

            ForgeDirection inputSide = this.getInputSide();
            ForgeDirection outputSide = this.getOutputSide();
            Block beltBlock = this.worldObj.getBlock(this.xCoord + outputSide.offsetX, this.yCoord + outputSide.offsetY, this.zCoord + outputSide.offsetZ);
            if (beltBlock instanceof IConveyorBelt) {
               IConveyorBelt belt = (IConveyorBelt)beltBlock;
               double reach = 1.0;
               if (this.getBlockMetadata() > 1) {
                  Block b = this.worldObj.getBlock(this.xCoord + inputSide.offsetX, this.yCoord + inputSide.offsetY, this.zCoord + inputSide.offsetZ);
                  if (b == ModBlocks.conveyor_double) {
                     reach = 0.5;
                  }

                  if (b == ModBlocks.conveyor_triple) {
                     reach = 0.33;
                  }
               }

               double x = this.xCoord + inputSide.offsetX * reach;
               double y = this.yCoord + inputSide.offsetY * reach;
               double z = this.zCoord + inputSide.offsetZ * reach;

               for (EntityMovingItem item : this.worldObj
                  .getEntitiesWithinAABB(
                     EntityMovingItem.class, AxisAlignedBB.getBoundingBox(x + 0.1875, y + 0.1875, z + 0.1875, x + 0.8125, y + 0.8125, z + 0.8125)
                  )) {
                  if (!item.isDead) {
                     ItemStack stack = item.getItemStack();
                     if (stack.stackSize > 0) {
                        boolean match = this.matchesFilter(stack);
                        if ((!this.isWhitelist || match) && (this.isWhitelist || !match)) {
                           this.lastGrabbedTick = this.worldObj.getTotalWorldTime();
                           Vec3 pos = Vec3.createVectorHelper(
                              this.xCoord + 0.5 + outputSide.offsetX * 0.55,
                              this.yCoord + 0.5 + outputSide.offsetY * 0.55,
                              this.zCoord + 0.5 + outputSide.offsetZ * 0.55
                           );
                           Vec3 snap = belt.getClosestSnappingPosition(
                              this.worldObj, this.xCoord + outputSide.offsetX, this.yCoord + outputSide.offsetY, this.zCoord + outputSide.offsetZ, pos
                           );
                           EntityMovingItem newItem = new EntityMovingItem(this.worldObj);
                           newItem.setItemStack(item.getItemStack().copy());
                           newItem.setPosition(snap.xCoord, snap.yCoord, snap.zCoord);
                           item.setDead();
                           this.worldObj.spawnEntityInWorld(newItem);
                           break;
                        }
                     } else {
                        item.setDead();
                     }
                  }
               }
            } else {
               TileEntity te = this.worldObj
                  .getTileEntity(this.xCoord + outputSide.offsetX, this.yCoord + outputSide.offsetY, this.zCoord + outputSide.offsetZ);
               int[] access = null;
               ISidedInventory sided = null;
               if (te instanceof ISidedInventory) {
                  sided = (ISidedInventory)te;
                  access = InventoryUtil.masquerade(sided, outputSide.getOpposite().ordinal());
               }

               if (te instanceof IInventory) {
                  double reach = 1.0;
                  if (this.getBlockMetadata() > 1) {
                     Block bx = this.worldObj.getBlock(this.xCoord + inputSide.offsetX, this.yCoord + inputSide.offsetY, this.zCoord + inputSide.offsetZ);
                     if (bx == ModBlocks.conveyor_double) {
                        reach = 0.5;
                     }

                     if (bx == ModBlocks.conveyor_triple) {
                        reach = 0.33;
                     }
                  }

                  double x = this.xCoord + inputSide.offsetX * reach;
                  double y = this.yCoord + inputSide.offsetY * reach;
                  double z = this.zCoord + inputSide.offsetZ * reach;

                  for (EntityMovingItem itemx : this.worldObj
                     .getEntitiesWithinAABB(
                        EntityMovingItem.class, AxisAlignedBB.getBoundingBox(x + 0.1875, y + 0.1875, z + 0.1875, x + 0.8125, y + 0.8125, z + 0.8125)
                     )) {
                     if (!itemx.isDead) {
                        ItemStack stack = itemx.getItemStack();
                        if (stack.stackSize <= 0) {
                           itemx.setDead();
                        } else {
                           boolean match = this.matchesFilter(stack);
                           if ((!this.isWhitelist || match) && (this.isWhitelist || !match)) {
                              this.lastGrabbedTick = this.worldObj.getTotalWorldTime();
                              ItemStack copy = stack.copy();
                              int toAdd = Math.min(stack.stackSize, amount);
                              copy.stackSize = toAdd;
                              ItemStack ret = CraneInserter.addToInventory((IInventory)te, access, copy, outputSide.getOpposite().ordinal());
                              int didAdd = toAdd - (ret != null ? ret.stackSize : 0);
                              stack.stackSize -= didAdd;
                              if (stack.stackSize <= 0) {
                                 itemx.setDead();
                              }

                              amount -= didAdd;
                              if (amount <= 0) {
                                 break;
                              }
                           }
                        }
                     }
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
      buf.writeBoolean(this.isWhitelist);
      this.matcher.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isWhitelist = buf.readBoolean();
      this.matcher.deserialize(buf);
   }

   public boolean matchesFilter(ItemStack stack) {
      for (int i = 0; i < 9; i++) {
         ItemStack filter = this.slots[i];
         if (filter != null && this.matcher.isValidForFilter(filter, i, stack)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCraneGrabber(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICraneGrabber(player.inventory, this);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isWhitelist = nbt.getBoolean("isWhitelist");
      this.matcher.readFromNBT(nbt);
      this.lastGrabbedTick = nbt.getLong("lastGrabbedTick");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("isWhitelist", this.isWhitelist);
      this.matcher.writeToNBT(nbt);
      nbt.setLong("lastGrabbedTick", this.lastGrabbedTick);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public int[] getFilterSlots() {
      return new int[]{0, 9};
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("whitelist")) {
         this.isWhitelist = !this.isWhitelist;
      }

      if (data.hasKey("slot")) {
         this.setFilterContents(data);
      }
   }
}
