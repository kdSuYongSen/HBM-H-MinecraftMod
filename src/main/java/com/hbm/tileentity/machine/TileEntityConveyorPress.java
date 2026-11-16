package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.entity.item.EntityMovingItem;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.items.machine.ItemStamp;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityConveyorPress extends TileEntityMachineBase implements IEnergyReceiverMK2 {
   public int usage = 100;
   public long power = 0L;
   public static final long maxPower = 50000L;
   public double speed = 0.125;
   public double press;
   public double renderPress;
   public double lastPress;
   private double syncPress;
   private int turnProgress;
   protected boolean isRetracting = false;
   private int delay;
   public ItemStack syncStack;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityConveyorPress() {
      super(1);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         if (this.delay <= 0) {
            if (this.isRetracting) {
               if (this.canRetract()) {
                  this.press = this.press - this.speed;
                  this.power = this.power - this.usage;
                  if (this.press <= 0.0) {
                     this.press = 0.0;
                     this.isRetracting = false;
                     this.delay = 0;
                  }
               }
            } else if (this.canExtend()) {
               this.press = this.press + this.speed;
               this.power = this.power - this.usage;
               if (this.press >= 1.0) {
                  this.press = 1.0;
                  this.isRetracting = true;
                  this.delay = 5;
                  this.process();
               }
            }
         } else {
            this.delay--;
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

   public boolean canExtend() {
      if (this.power < this.usage) {
         return false;
      } else if (this.slots[0] == null) {
         return false;
      } else {
         List<EntityMovingItem> items = this.worldObj
            .getEntitiesWithinAABB(
               EntityMovingItem.class,
               AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord + 1, this.zCoord, this.xCoord + 1, this.yCoord + 1.5, this.zCoord + 1)
            );
         if (items.isEmpty()) {
            return false;
         } else {
            for (EntityMovingItem item : items) {
               ItemStack stack = item.getItemStack();
               if (PressRecipes.getOutput(stack, this.slots[0]) != null && stack.stackSize == 1) {
                  double d0 = 0.35;
                  double d1 = 0.65;
                  if (item.posX > this.xCoord + d0 && item.posX < this.xCoord + d1 && item.posZ > this.zCoord + d0 && item.posZ < this.zCoord + d1) {
                     item.setPosition(this.xCoord + 0.5, item.posY, this.zCoord + 0.5);
                  }

                  return true;
               }
            }

            return false;
         }
      }
   }

   public void process() {
      for (EntityMovingItem item : this.worldObj
         .getEntitiesWithinAABB(
            EntityMovingItem.class,
            AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord + 1, this.zCoord, this.xCoord + 1, this.yCoord + 1.5, this.zCoord + 1)
         )) {
         ItemStack stack = item.getItemStack();
         ItemStack output = PressRecipes.getOutput(stack, this.slots[0]);
         if (output != null && stack.stackSize == 1) {
            item.setDead();
            EntityMovingItem out = new EntityMovingItem(this.worldObj);
            out.setPosition(item.posX, item.posY, item.posZ);
            out.setItemStack(output.copy());
            this.worldObj.spawnEntityInWorld(out);
         }
      }

      this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.pressOperate", this.getVolume(1.5F), 1.0F);
      if (this.slots[0].getMaxDamage() != 0) {
         this.slots[0].setItemDamage(this.slots[0].getItemDamage() + 1);
         if (this.slots[0].getItemDamage() >= this.slots[0].getMaxDamage()) {
            this.slots[0] = null;
         }
      }
   }

   public boolean canRetract() {
      return this.power >= this.usage;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeDouble(this.press);
      BufferUtil.writeItemStack(buf, this.slots[0]);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.syncPress = buf.readDouble();
      this.syncStack = BufferUtil.readItemStack(buf);
      this.turnProgress = 2;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return stack.getItem() instanceof ItemStamp;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0};
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 50000L;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.DOWN;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.press = nbt.getDouble("press");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setDouble("press", this.press);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
