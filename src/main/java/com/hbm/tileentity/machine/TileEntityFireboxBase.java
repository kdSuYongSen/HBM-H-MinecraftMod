package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import api.hbm.tile.IHeatSource;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ItemEnums;
import com.hbm.module.ModuleBurnTime;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityFireboxBase extends TileEntityMachinePolluting implements IFluidStandardSenderMK2, IGUIProvider, IHeatSource {
   public int maxBurnTime;
   public int burnTime;
   public int burnHeat;
   public boolean wasOn = false;
   private int playersUsing = 0;
   public float doorAngle = 0.0F;
   public float prevDoorAngle = 0.0F;
   public int heatEnergy;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityFireboxBase() {
      super(2, 50);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.assembler(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void openInventory() {
      if (!this.worldObj.isRemote) {
         this.playersUsing++;
      }
   }

   @Override
   public void closeInventory() {
      if (!this.worldObj.isRemote) {
         this.playersUsing--;
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.moduleSmokePorts.update(this.getPorts());
         this.wasOn = false;
         if (this.burnTime <= 0) {
            for (int i = 0; i < 2; i++) {
               if (this.slots[i] != null) {
                  int baseTime = this.getModule().getBurnTime(this.slots[i]);
                  if (baseTime > 0) {
                     int fuel = (int)(baseTime * this.getTimeMult());
                     TileEntity below = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
                     if (below instanceof TileEntityAshpit) {
                        TileEntityAshpit ashpit = (TileEntityAshpit)below;
                        ItemEnums.EnumAshType type = getAshFromFuel(this.slots[i]);
                        if (type == ItemEnums.EnumAshType.WOOD) {
                           ashpit.ashLevelWood += baseTime;
                        }

                        if (type == ItemEnums.EnumAshType.COAL) {
                           ashpit.ashLevelCoal += baseTime;
                        }

                        if (type == ItemEnums.EnumAshType.MISC) {
                           ashpit.ashLevelMisc += baseTime;
                        }
                     }

                     this.maxBurnTime = this.burnTime = fuel;
                     this.burnHeat = this.getModule().getBurnHeat(this.getBaseHeat(), this.slots[i]);
                     this.slots[i].stackSize--;
                     if (this.slots[i].stackSize == 0) {
                        this.slots[i] = this.slots[i].getItem().getContainerItem(this.slots[i]);
                     }

                     this.wasOn = true;
                     break;
                  }
               }
            }
         } else {
            if (this.heatEnergy < this.getMaxHeat()) {
               this.burnTime--;
               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  this.pollute(PollutionHandler.PollutionType.SOOT, 0.12F);
               }
            }

            this.wasOn = true;
            if (this.worldObj.rand.nextInt(15) == 0 && !this.muffled) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "fire.fire", 1.0F, 0.5F + this.worldObj.rand.nextFloat() * 0.5F);
            }
         }

         if (this.wasOn) {
            this.heatEnergy = Math.min(this.heatEnergy + this.burnHeat, this.getMaxHeat());
         } else {
            this.heatEnergy = Math.max(this.heatEnergy - Math.max(this.heatEnergy / 1000, 1), 0);
            this.burnHeat = 0;
         }

         this.networkPackNT(50);
      } else {
         this.prevDoorAngle = this.doorAngle;
         float swingSpeed = this.doorAngle / 10.0F + 3.0F;
         if (this.playersUsing > 0) {
            this.doorAngle += swingSpeed;
         } else {
            this.doorAngle -= swingSpeed;
         }

         this.doorAngle = MathHelper.clamp_float(this.doorAngle, 0.0F, 135.0F);
         if (this.wasOn && this.worldObj.getTotalWorldTime() % 5L == 0L) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
            double x = this.xCoord + 0.5 + dir.offsetX;
            double y = this.yCoord + 0.25;
            double z = this.zCoord + 0.5 + dir.offsetZ;
            this.worldObj
               .spawnParticle(
                  "flame",
                  x + this.worldObj.rand.nextDouble() * 0.5 - 0.25,
                  y + this.worldObj.rand.nextDouble() * 0.25,
                  z + this.worldObj.rand.nextDouble() * 0.5 - 0.25,
                  0.0,
                  0.0,
                  0.0
               );
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.maxBurnTime);
      buf.writeInt(this.burnTime);
      buf.writeInt(this.burnHeat);
      buf.writeInt(this.heatEnergy);
      buf.writeInt(this.playersUsing);
      buf.writeBoolean(this.wasOn);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.maxBurnTime = buf.readInt();
      this.burnTime = buf.readInt();
      this.burnHeat = buf.readInt();
      this.heatEnergy = buf.readInt();
      this.playersUsing = buf.readInt();
      this.wasOn = buf.readBoolean();
   }

   public static ItemEnums.EnumAshType getAshFromFuel(ItemStack stack) {
      for (String name : ItemStackUtil.getOreDictNames(stack)) {
         if (name.contains("Coke")) {
            return ItemEnums.EnumAshType.COAL;
         }

         if (name.contains("Coal")) {
            return ItemEnums.EnumAshType.COAL;
         }

         if (name.contains("Lignite")) {
            return ItemEnums.EnumAshType.COAL;
         }

         if (name.startsWith("log")) {
            return ItemEnums.EnumAshType.WOOD;
         }

         if (name.contains("Wood")) {
            return ItemEnums.EnumAshType.WOOD;
         }

         if (name.contains("Sapling")) {
            return ItemEnums.EnumAshType.WOOD;
         }
      }

      return stack.getItem() == Items.coal && stack.getItemDamage() == 1 ? ItemEnums.EnumAshType.WOOD : ItemEnums.EnumAshType.MISC;
   }

   public abstract ModuleBurnTime getModule();

   public abstract int getBaseHeat();

   public abstract double getTimeMult();

   public abstract int getMaxHeat();

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{0, 1};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return this.getModule().getBurnTime(itemStack) > 0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.maxBurnTime = nbt.getInteger("maxBurnTime");
      this.burnTime = nbt.getInteger("burnTime");
      this.burnHeat = nbt.getInteger("burnHeat");
      this.heatEnergy = nbt.getInteger("heatEnergy");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("maxBurnTime", this.maxBurnTime);
      nbt.setInteger("burnTime", this.burnTime);
      nbt.setInteger("burnHeat", this.burnHeat);
      nbt.setInteger("heatEnergy", this.heatEnergy);
   }

   @Override
   public int getHeatStored() {
      return this.heatEnergy;
   }

   @Override
   public void useUpHeat(int heat) {
      this.heatEnergy = Math.max(0, this.heatEnergy - heat);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[0];
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return this.getSmokeTanks();
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN && Fluids.isSmoke(type);
   }
}
