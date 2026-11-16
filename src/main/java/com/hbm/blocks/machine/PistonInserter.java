package com.hbm.blocks.machine;

import api.hbm.block.IInsertable;
import com.hbm.blocks.BlockContainerBase;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class PistonInserter extends BlockContainerBase implements ITooltipProvider {
   public PistonInserter() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new PistonInserter.TileEntityPistonInserter();
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
      this.updateState(world, x, y, z);
   }

   protected void updateState(World world, int x, int y, int z) {
      if (!world.isRemote) {
         ForgeDirection dir = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
         if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ).isNormalCube()) {
            return;
         }

         boolean flag = this.checkRedstone(world, x, y, z);
         PistonInserter.TileEntityPistonInserter piston = (PistonInserter.TileEntityPistonInserter)world.getTileEntity(x, y, z);
         if (flag && !piston.lastState && piston.extend <= 0) {
            piston.isRetracting = false;
         }

         piston.lastState = flag;
      }
   }

   protected boolean checkRedstone(World world, int x, int y, int z) {
      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         if (world.getIndirectPowerOutput(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir.ordinal())) {
            return true;
         }
      }

      return false;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (side != world.getBlockMetadata(x, y, z)) {
         return false;
      } else if (player.isSneaking()) {
         if (!world.isRemote) {
            PistonInserter.TileEntityPistonInserter piston = (PistonInserter.TileEntityPistonInserter)world.getTileEntity(x, y, z);
            if (piston.slot != null && piston.isRetracting) {
               ForgeDirection dir = ForgeDirection.getOrientation(piston.getBlockMetadata());
               EntityItem dust = new EntityItem(world, x + 0.5 + dir.offsetX * 0.75, y + 0.5 + dir.offsetY * 0.75, z + 0.5 + dir.offsetZ * 0.75, piston.slot);
               piston.slot = null;
               dust.motionX = dir.offsetX * 0.25;
               dust.motionY = dir.offsetY * 0.25;
               dust.motionZ = dir.offsetZ * 0.25;
               world.spawnEntityInWorld(dust);
            }
         }

         return true;
      } else if (player.getHeldItem() != null) {
         if (!world.isRemote) {
            PistonInserter.TileEntityPistonInserter piston = (PistonInserter.TileEntityPistonInserter)world.getTileEntity(x, y, z);
            if (piston.slot == null) {
               piston.slot = player.inventory.decrStackSize(player.inventory.currentItem, 1);
               player.inventoryContainer.detectAndSendChanges();
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
   }

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      int meta = world.getBlockMetadata(x, y, z);
      return meta != side.ordinal() && meta != side.getOpposite().ordinal();
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      IInventory tileentityfurnace = (IInventory)world.getTileEntity(x, y, z);
      if (tileentityfurnace != null) {
         ItemStack itemstack = tileentityfurnace.getStackInSlot(0);
         if (itemstack != null) {
            float f = world.rand.nextFloat() * 0.8F + 0.1F;
            float f1 = world.rand.nextFloat() * 0.8F + 0.1F;
            float f2 = world.rand.nextFloat() * 0.8F + 0.1F;

            while (itemstack.stackSize > 0) {
               int j1 = world.rand.nextInt(21) + 10;
               if (j1 > itemstack.stackSize) {
                  j1 = itemstack.stackSize;
               }

               itemstack.stackSize -= j1;
               EntityItem entityitem = new EntityItem(world, x + f, y + f1, z + f2, new ItemStack(itemstack.getItem(), j1, itemstack.getItemDamage()));
               if (itemstack.hasTagCompound()) {
                  entityitem.getEntityItem().setTagCompound((NBTTagCompound)itemstack.getTagCompound().copy());
               }

               float f3 = 0.05F;
               entityitem.motionX = (float)world.rand.nextGaussian() * f3;
               entityitem.motionY = (float)world.rand.nextGaussian() * f3 + 0.2F;
               entityitem.motionZ = (float)world.rand.nextGaussian() * f3;
               world.spawnEntityInWorld(entityitem);
            }
         }

         world.func_147453_f(x, y, z, block);
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   @Deprecated
   public static class TileEntityPistonInserter extends TileEntityLoadedBase implements IInventory {
      public ItemStack slot;
      public int extend;
      public static final int maxExtend = 25;
      public boolean isRetracting = true;
      public int delay;
      private boolean lastState;
      @SideOnly(Side.CLIENT)
      public double renderExtend;
      @SideOnly(Side.CLIENT)
      public double lastExtend;
      @SideOnly(Side.CLIENT)
      private int syncExtend;
      @SideOnly(Side.CLIENT)
      private int turnProgress;
      @SideOnly(Side.CLIENT)
      private AxisAlignedBB aabb;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            if (this.delay <= 0) {
               if (this.isRetracting && this.extend > 0) {
                  this.extend--;
               } else if (!this.isRetracting) {
                  this.extend++;
                  if (this.extend >= 25) {
                     this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.pressOperate", 1.0F, 1.5F);
                     ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
                     Block b = this.worldObj.getBlock(this.xCoord + dir.offsetX * 2, this.yCoord + dir.offsetY * 2, this.zCoord + dir.offsetZ * 2);
                     if (b instanceof IInsertable
                        && ((IInsertable)b)
                           .insertItem(
                              this.worldObj, this.xCoord + dir.offsetX * 2, this.yCoord + dir.offsetY * 2, this.zCoord + dir.offsetZ * 2, dir, this.slot
                           )) {
                        this.decrStackSize(0, 1);
                     }

                     this.isRetracting = true;
                     this.delay = 5;
                  }
               }
            } else {
               this.delay--;
            }

            this.networkPackNT(25);
         } else {
            this.lastExtend = this.renderExtend;
            if (this.turnProgress > 0) {
               this.renderExtend = this.renderExtend + (this.syncExtend - this.renderExtend) / this.turnProgress;
               this.turnProgress--;
            } else {
               this.renderExtend = this.syncExtend;
            }
         }
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeInt(this.extend);
         buf.writeBoolean(this.slot != null);
         if (this.slot != null) {
            BufferUtil.writeNBT(buf, this.slot.stackTagCompound);
         }
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.syncExtend = buf.readInt();
         if (buf.readBoolean()) {
            NBTTagCompound stack = BufferUtil.readNBT(buf);
            this.slot = ItemStack.loadItemStackFromNBT(stack);
         } else {
            this.slot = null;
         }

         this.turnProgress = 2;
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("extend", this.extend);
         nbt.setBoolean("retract", this.isRetracting);
         nbt.setBoolean("state", this.lastState);
         if (this.slot != null) {
            NBTTagCompound stack = new NBTTagCompound();
            this.slot.writeToNBT(stack);
            nbt.setTag("stack", stack);
         }
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.extend = nbt.getInteger("extend");
         this.isRetracting = nbt.getBoolean("retract");
         this.lastState = nbt.getBoolean("state");
         if (nbt.hasKey("stack")) {
            NBTTagCompound stack = nbt.getCompoundTag("stack");
            this.slot = ItemStack.loadItemStackFromNBT(stack);
         } else {
            this.slot = null;
         }
      }

      public AxisAlignedBB getRenderBoundingBox() {
         if (this.aabb != null) {
            return this.aabb;
         } else {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
            this.aabb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1)
               .addCoord(dir.offsetX, dir.offsetY, dir.offsetZ);
            return this.aabb;
         }
      }

      public int getSizeInventory() {
         return 1;
      }

      public ItemStack getStackInSlot(int slot) {
         return this.slot;
      }

      public ItemStack decrStackSize(int slot, int amount) {
         if (this.slot != null) {
            if (this.slot.stackSize <= amount) {
               ItemStack stack = this.slot;
               this.slot = null;
               return stack;
            } else {
               ItemStack stack = this.slot.splitStack(amount);
               if (this.slot.stackSize == 0) {
                  this.slot = null;
               }

               return stack;
            }
         } else {
            return null;
         }
      }

      public ItemStack getStackInSlotOnClosing(int slot) {
         return null;
      }

      public void setInventorySlotContents(int slot, ItemStack stack) {
         this.slot = stack;
         if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
            stack.stackSize = this.getInventoryStackLimit();
         }
      }

      public String getInventoryName() {
         return null;
      }

      public boolean hasCustomInventoryName() {
         return false;
      }

      public int getInventoryStackLimit() {
         return 1;
      }

      public boolean isUseableByPlayer(EntityPlayer player) {
         return false;
      }

      public void openInventory() {
      }

      public void closeInventory() {
      }

      public boolean isItemValidForSlot(int slot, ItemStack stack) {
         return true;
      }
   }
}
