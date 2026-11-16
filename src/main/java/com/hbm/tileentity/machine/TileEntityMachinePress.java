package com.hbm.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerMachinePress;
import com.hbm.inventory.gui.GUIMachinePress;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.items.machine.ItemStamp;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachinePress extends TileEntityMachineBase implements IGUIProvider {
   public int speed = 0;
   public static final int maxSpeed = 400;
   public static final int progressAtMax = 25;
   public int burnTime = 0;
   public int press;
   public double renderPress;
   public double lastPress;
   private int syncPress;
   private int turnProgress;
   public static final int maxPress = 200;
   boolean isRetracting = false;
   private int delay;
   public ItemStack syncStack;
   AxisAlignedBB aabb;

   public TileEntityMachinePress() {
      super(13);
   }

   @Override
   public String getName() {
      return "container.press";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) < 12) {
            this.worldObj.scheduleBlockUpdate(this.xCoord, this.yCoord, this.zCoord, this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord), 1);
         }

         boolean preheated = false;

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ) == ModBlocks.press_preheater) {
               preheated = true;
               break;
            }
         }

         boolean canProcess = this.canProcess();
         if ((canProcess || this.isRetracting) && this.burnTime >= 200) {
            this.speed += preheated ? 4 : 1;
            if (this.speed > 400) {
               this.speed = 400;
            }
         } else {
            this.speed--;
            if (this.speed < 0) {
               this.speed = 0;
            }
         }

         if (this.delay <= 0) {
            int stampSpeed = this.speed * 25 / 400;
            if (this.isRetracting) {
               this.press -= stampSpeed;
               if (this.press <= 0) {
                  this.isRetracting = false;
                  this.delay = 5;
               }
            } else if (canProcess) {
               this.press += stampSpeed;
               if (this.press >= 200) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.pressOperate", this.getVolume(1.5F), 1.0F);
                  ItemStack output = PressRecipes.getOutput(this.slots[2], this.slots[1]);
                  if (this.slots[3] == null) {
                     this.slots[3] = output.copy();
                  } else {
                     this.slots[3].stackSize = this.slots[3].stackSize + output.stackSize;
                  }

                  this.decrStackSize(2, 1);
                  if (this.slots[1].getMaxDamage() != 0) {
                     this.slots[1].setItemDamage(this.slots[1].getItemDamage() + 1);
                     if (this.slots[1].getItemDamage() >= this.slots[1].getMaxDamage()) {
                        this.slots[1] = null;
                     }
                  }

                  this.isRetracting = true;
                  this.delay = 5;
                  if (this.burnTime >= 200) {
                     this.burnTime -= 200;
                  }

                  this.markDirty();
               }
            } else if (this.press > 0) {
               this.isRetracting = true;
            }
         } else {
            this.delay--;
         }

         if (this.slots[0] != null && this.burnTime < 200 && TileEntityFurnace.getItemBurnTime(this.slots[0]) > 0) {
            this.burnTime = this.burnTime + TileEntityFurnace.getItemBurnTime(this.slots[0]);
            if (this.slots[0].stackSize == 1 && this.slots[0].getItem().hasContainerItem(this.slots[0])) {
               this.slots[0] = this.slots[0].getItem().getContainerItem(this.slots[0]).copy();
            } else {
               this.decrStackSize(0, 1);
            }

            this.markChanged();
         }

         this.networkPackNT(50);
      } else {
         this.lastPress = this.renderPress;
         if (this.turnProgress > 0) {
            this.renderPress = this.renderPress + (this.syncPress - this.renderPress) / this.turnProgress;
            this.turnProgress--;
         } else {
            this.renderPress = this.syncPress;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.speed);
      buf.writeInt(this.burnTime);
      buf.writeInt(this.press);
      BufferUtil.writeItemStack(buf, this.slots[2]);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.speed = buf.readInt();
      this.burnTime = buf.readInt();
      this.syncPress = buf.readInt();
      this.syncStack = BufferUtil.readItemStack(buf);
      this.turnProgress = 2;
   }

   public boolean canProcess() {
      if (this.burnTime < 200) {
         return false;
      } else if (this.slots[1] != null && this.slots[2] != null) {
         ItemStack output = PressRecipes.getOutput(this.slots[2], this.slots[1]);
         if (output == null) {
            return false;
         } else {
            return this.slots[3] == null
               ? true
               : this.slots[3].stackSize + output.stackSize <= this.slots[3].getMaxStackSize()
                  && this.slots[3].getItem() == output.getItem()
                  && this.slots[3].getItemDamage() == output.getItemDamage();
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      if (stack.getItem() instanceof ItemStamp) {
         return i == 1;
      } else {
         return TileEntityFurnace.getItemBurnTime(stack) > 0 && i == 0 ? true : i == 2;
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2, 3};
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 3;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.press = nbt.getInteger("press");
      this.burnTime = nbt.getInteger("burnTime");
      this.speed = nbt.getInteger("speed");
      this.isRetracting = nbt.getBoolean("ret");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("press", this.press);
      nbt.setInteger("burnTime", this.burnTime);
      nbt.setInteger("speed", this.speed);
      nbt.setBoolean("ret", this.isRetracting);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.aabb != null) {
         return this.aabb;
      } else {
         this.aabb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 3, this.zCoord + 1);
         return this.aabb;
      }
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachinePress(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachinePress(player.inventory, this);
   }
}
