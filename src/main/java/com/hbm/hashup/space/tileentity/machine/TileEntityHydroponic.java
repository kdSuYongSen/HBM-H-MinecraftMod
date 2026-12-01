// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityHydroponic.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.hashup.space.blocks.BlockCrop;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.inventory.container.ContainerHydroponic;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.gui.GUIHydroponic;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.InventoryUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStem;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMachineBlocks;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityHydroponic extends TileEntityMachineBase implements IGUIProvider, IFluidStandardTransceiver, IEnergyReceiverMK2 {
   public FluidTank[] tanks;
   public long power;
   public static long maxPower = 2000L;
   public int fertilizer;
   public static int maxFertilizer = 200;
   private boolean lightsOn = false;
   private int[] prevMeta = new int[3];
   AxisAlignedBB bb = null;

   public TileEntityHydroponic() {
      super(6);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.CARBONDIOXIDE, 16000);
      this.tanks[1] = new FluidTank(Fluids.OXYGEN, 16000);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerHydroponic(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIHydroponic(player.inventory, this);
   }

   @Override
   public String getName() {
      return "container.hydrobay";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

         for (DirPos pos : this.getFluidPos()) {
            com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, pos);
            com.hbm.hashup.space.api.SpaceFluidCompat.provideAny(this, this.tanks[1].getTankType(), this.worldObj, pos);
         }

         for (DirPos pos : this.getPowerPos()) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos);
         }

         if (this.power > 0L) {
            this.power = Math.max(this.power - 25L, 0L);
         }

         if (this.slots[1] != null) {
            int strength = this.getFertilizerStrength(this.slots[1]);
            if (strength > 0 && this.fertilizer <= maxFertilizer - strength) {
               this.slots[1].stackSize--;
               this.fertilizer += strength;
               if (this.slots[1].stackSize <= 0) {
                  this.slots[1] = null;
               }

               this.markDirty();
            }
         }

         this.power = Library.chargeTEFromItems(this.slots, 2, this.power, maxPower);
         BlockDummyable.safeRem = true;
         int lMeta = this.worldObj.getBlockMetadata(this.xCoord - rot.offsetX, this.yCoord + 2, this.zCoord - rot.offsetZ);
         int rMeta = this.worldObj.getBlockMetadata(this.xCoord + rot.offsetX, this.yCoord + 2, this.zCoord + rot.offsetZ);
         if (this.power >= 200L) {
            if (!this.lightsOn) {
               this.worldObj.setBlock(this.xCoord - rot.offsetX, this.yCoord + 2, this.zCoord - rot.offsetZ, SpaceMachineBlocks.dummy_beam, lMeta, 3);
               this.worldObj.setBlock(this.xCoord + rot.offsetX, this.yCoord + 2, this.zCoord + rot.offsetZ, SpaceMachineBlocks.dummy_beam, rMeta, 3);
               this.lightsOn = true;
            }
         } else if (this.lightsOn) {
            this.worldObj.setBlock(this.xCoord - rot.offsetX, this.yCoord + 2, this.zCoord - rot.offsetZ, SpaceMachineBlocks.hydrobay, lMeta, 3);
            this.worldObj.setBlock(this.xCoord + rot.offsetX, this.yCoord + 2, this.zCoord + rot.offsetZ, SpaceMachineBlocks.hydrobay, rMeta, 3);
            this.lightsOn = false;
         }

         BlockDummyable.safeRem = false;

         for (int i = 0; i < 3; i++) {
            rMeta = this.xCoord + rot.offsetX * (i - 1);
            int y = this.yCoord + 1;
            int z = this.zCoord + rot.offsetZ * (i - 1);
            Block currentPlant = this.worldObj.getBlock(rMeta, y, z);
            if (this.power >= 200L && this.tanks[0].getFill() >= 100) {
               if (!(currentPlant instanceof IGrowable)) {
                  if (this.slots[0] == null || !(this.slots[0].getItem() instanceof IPlantable)) {
                     continue;
                  }

                  IPlantable plantable = (IPlantable)this.slots[0].getItem();
                  if (plantable.getPlantType(this.worldObj, rMeta, y, z) != EnumPlantType.Crop) {
                     continue;
                  }

                  currentPlant = plantable.getPlant(this.worldObj, rMeta, y, z);
                  if (!(currentPlant instanceof IGrowable)
                     || currentPlant instanceof BlockStem
                     || currentPlant instanceof BlockCrop && !((BlockCrop)currentPlant).canHydro) {
                     continue;
                  }

                  this.worldObj.setBlock(rMeta, y, z, currentPlant);
                  this.prevMeta[i] = 0;
                  this.slots[0].stackSize--;
                  if (this.slots[0].stackSize <= 0) {
                     this.slots[0] = null;
                  }

                  this.markDirty();
               }

               IGrowable currentGrowable = (IGrowable)currentPlant;
               if (this.worldObj.rand.nextInt(120) == 0) {
                  currentPlant.updateTick(this.worldObj, rMeta, y, z, this.worldObj.rand);
               }

               boolean fullyGrown = false;
               if (currentGrowable.func_149851_a(this.worldObj, rMeta, y, z, this.worldObj.isRemote)) {
                  if (this.fertilizer > 0 && this.worldObj.rand.nextInt(60) == 0) {
                     if (currentGrowable.func_149852_a(this.worldObj, this.worldObj.rand, rMeta, y, z)) {
                        currentGrowable.func_149853_b(this.worldObj, this.worldObj.rand, rMeta, y, z);
                        this.worldObj.playAuxSFX(2005, rMeta, y, z, 0);
                     }

                     this.fertilizer--;
                  }
               } else {
                  fullyGrown = true;
               }

               int newMeta = this.worldObj.getBlockMetadata(rMeta, y, z);
               if (newMeta != this.prevMeta[i]) {
                  int toProduce = Math.max(newMeta - this.prevMeta[i], 0) * 15;
                  this.tanks[0].setFill(Math.max(this.tanks[0].getFill() - toProduce, 0));
                  this.tanks[1].setFill(Math.min(this.tanks[1].getFill() + toProduce, this.tanks[1].getMaxFill()));
                  this.prevMeta[i] = newMeta;
               }

               if (fullyGrown && this.attemptHarvest(currentPlant.getDrops(this.worldObj, rMeta, y, z, newMeta, 0))) {
                  this.worldObj.setBlockToAir(rMeta, y, z);
                  this.markDirty();
               }
            } else if (currentPlant instanceof IGrowable) {
               this.worldObj.setBlockMetadataWithNotify(rMeta, y, z, this.prevMeta[i], 2);
            }
         }

         this.networkPackNT(15);
      }
   }

   public ItemStack[] getValidFertilizers() {
      return new ItemStack[]{new ItemStack(Items.dye, 1, 15), new ItemStack(ModItems.powder_fertilizer)};
   }

   private int getFertilizerStrength(ItemStack stack) {
      if (stack == null) {
         return 0;
      } else if (stack.getItem() == Items.dye && stack.getItemDamage() == 15) {
         return 1;
      } else {
         return stack.getItem() == ModItems.powder_fertilizer ? 9 : 0;
      }
   }

   private boolean attemptHarvest(List<ItemStack> drops) {
      ItemStack[] originals = new ItemStack[]{this.slots[3], this.slots[4], this.slots[5]};

      for (ItemStack drop : drops) {
         if (InventoryUtil.tryAddItemToInventory(this.slots, 3, 5, drop) != null) {
            this.slots[3] = originals[0];
            this.slots[4] = originals[1];
            this.slots[5] = originals[2];
            return false;
         }
      }

      return true;
   }

   private DirPos[] getFluidPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + rot.offsetX * 2 + dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 2 + dir.offsetZ, dir),
         new DirPos(this.xCoord - rot.offsetX * 2 + dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ * 2 + dir.offsetZ, dir),
         new DirPos(this.xCoord + rot.offsetX * 2 - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 2 - dir.offsetZ, dir.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX * 2 - dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ * 2 - dir.offsetZ, dir.getOpposite())
      };
   }

   private DirPos[] getPowerPos() {
      return new DirPos[]{new DirPos(this.xCoord, this.yCoord + 3, this.zCoord, ForgeDirection.UP)};
   }

   @Override
   public void serialize(ByteBuf buf) {
      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }

      buf.writeLong(this.power);
      buf.writeInt(this.fertilizer);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }

      this.power = buf.readLong();
      this.fertilizer = buf.readInt();
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }

      for (int i = 0; i < 3; i++) {
         nbt.setInteger("p" + i, this.prevMeta[i]);
      }

      nbt.setLong("power", this.power);
      nbt.setBoolean("lights", this.lightsOn);
      nbt.setInteger("fertilizer", this.fertilizer);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }

      for (int i = 0; i < 3; i++) {
         this.prevMeta[i] = nbt.getInteger("p" + i);
      }

      this.power = nbt.getLong("power");
      this.lightsOn = nbt.getBoolean("lights");
      this.fertilizer = nbt.getInteger("fertilizer");
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack itemStack) {
      if (slot == 0) {
         return itemStack.getItem() instanceof IPlantable;
      } else {
         return slot == 1 ? this.getFertilizerStrength(itemStack) > 0 : false;
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2, 3, 4, 5};
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot >= 3;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 2, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }
}
