package com.hbm.tileentity.network;

import com.hbm.blocks.network.CraneInserter;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerCraneInserter;
import com.hbm.inventory.gui.GUICraneInserter;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.Compat;
import com.hbm.util.InventoryUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCraneInserter extends TileEntityCraneBase implements IGUIProvider, IControlReceiver {
   public boolean destroyer = true;
   public static final int[] access = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};

   public TileEntityCraneInserter() {
      super(21);
   }

   @Override
   public String getName() {
      return "container.craneInserter";
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         if (!this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)) {
            ForgeDirection outputSide = this.getOutputSide();
            TileEntity te = Compat.getTileStandard(
               this.worldObj, this.xCoord + outputSide.offsetX, this.yCoord + outputSide.offsetY, this.zCoord + outputSide.offsetZ
            );
            int[] access = null;
            if (te instanceof ISidedInventory) {
               ISidedInventory sided = (ISidedInventory)te;
               access = InventoryUtil.masquerade(sided, outputSide.getOpposite().ordinal());
            }

            boolean didSomething = false;
            if (te instanceof IInventory) {
               for (int i = 0; i < this.slots.length; i++) {
                  ItemStack stack = this.slots[i];
                  if (stack != null) {
                     ItemStack ret = CraneInserter.addToInventory((IInventory)te, access, stack.copy(), outputSide.getOpposite().ordinal());
                     if (ret == null || ret.stackSize != stack.stackSize) {
                        this.slots[i] = ret;
                        this.markDirty();
                        didSomething = true;
                        break;
                     }
                  }
               }

               if (!didSomething) {
                  for (int ix = 0; ix < this.slots.length; ix++) {
                     ItemStack stack = this.slots[ix];
                     if (stack != null) {
                        stack = stack.copy();
                        stack.stackSize = 1;
                        ItemStack ret = CraneInserter.addToInventory((IInventory)te, access, stack.copy(), outputSide.getOpposite().ordinal());
                        if (ret == null || ret.stackSize != stack.stackSize) {
                           this.decrStackSize(ix, 1);
                           this.markDirty();
                           didSomething = true;
                           break;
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
      buf.writeBoolean(this.destroyer);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.destroyer = buf.readBoolean();
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return access;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return true;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return true;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCraneInserter(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICraneInserter(player.inventory, this);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.destroyer = nbt.getBoolean("destroyer");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("destroyer", this.destroyer);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("destroyer")) {
         this.destroyer = !this.destroyer;
      }
   }
}
