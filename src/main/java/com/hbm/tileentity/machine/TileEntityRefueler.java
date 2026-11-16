package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFillableItem;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.handler.ArmorModHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityRefueler extends TileEntityLoadedBase implements IFluidStandardReceiverMK2 {
   public double fillLevel;
   public double prevFillLevel;
   private boolean isOperating = false;
   private int operatingTime;
   public FluidTank tank = new FluidTank(Fluids.KEROSENE, 100);
   protected TilePort.PortDef[] cachedPorts;

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir)};
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.isOperating = false;

         for (EntityPlayer player : this.worldObj
            .getEntitiesWithinAABB(
               EntityPlayer.class,
               AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
                  .expand(0.5, 0.0, 0.5)
            )) {
            for (int i = 0; i < 5; i++) {
               ItemStack stack = player.getEquipmentInSlot(i);
               if (stack != null) {
                  if (this.fillFillable(stack)) {
                     this.isOperating = true;
                  }

                  if (stack.getItem() instanceof ItemArmor && ArmorModHandler.hasMods(stack)) {
                     for (ItemStack mod : ArmorModHandler.pryMods(stack)) {
                        if (mod != null && this.fillFillable(mod)) {
                           ArmorModHandler.applyMod(stack, mod);
                           this.isOperating = true;
                        }
                     }
                  }
               }
            }
         }

         if (this.isOperating) {
            if (this.operatingTime % 20 == 0) {
               this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "random.fizz", 0.2F, 0.5F);
            }

            this.operatingTime++;
         } else {
            this.operatingTime = 0;
         }

         this.networkPackNT(150);
      } else {
         if (this.isOperating) {
            Random rand = this.worldObj.rand;
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "fluidfill");
            data.setInteger("color", this.tank.getTankType().getColor());
            data.setDouble("posX", this.xCoord + 0.5 + rand.nextDouble() * 0.0625 + dir.offsetX * 0.5 + rot.offsetX * 0.25);
            data.setDouble("posZ", this.zCoord + 0.5 + rand.nextDouble() * 0.0625 + dir.offsetZ * 0.5 + rot.offsetZ * 0.25);
            data.setDouble("posY", this.yCoord + 0.375);
            data.setDouble("mX", -dir.offsetX + rand.nextGaussian() * 0.1);
            data.setDouble("mZ", -dir.offsetZ + rand.nextGaussian() * 0.1);
            data.setDouble("mY", 0.0);
            MainRegistry.proxy.effectNT(data);
         }

         this.prevFillLevel = this.fillLevel;
         double targetFill = (double)this.tank.getFill() / this.tank.getMaxFill();
         this.fillLevel = BobMathUtil.interp(this.fillLevel, targetFill, !(targetFill > this.fillLevel) && this.isOperating ? 0.01F : 0.1F);
      }
   }

   private boolean fillFillable(ItemStack stack) {
      if (stack.getItem() instanceof IFillableItem) {
         IFillableItem fillable = (IFillableItem)stack.getItem();
         if (fillable.acceptsFluid(this.tank.getTankType(), stack)) {
            int prevFill = this.tank.getFill();
            this.tank.setFill(fillable.tryFill(this.tank.getTankType(), this.tank.getFill(), stack));
            return this.tank.getFill() < prevFill;
         }
      }

      return false;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.isOperating);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.isOperating = buf.readBoolean();
      this.tank.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "t");
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }
}
