package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerMachineAnnihilator;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.gui.GUIMachineAnnihilator;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.saveddata.AnnihilatorSavedData;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.ParticleUtil;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.math.BigInteger;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineAnnihilator extends TileEntityMachineBase implements IFluidStandardReceiverMK2, IControlReceiver, IGUIProvider {
   public String pool = "Recycling";
   public int timer;
   public FluidTank tank;
   public BigInteger monitorBigInt = BigInteger.ZERO;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineAnnihilator() {
      super(11);
      this.tank = new FluidTank(Fluids.NONE, 2500000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 4, this.yCoord, this.zCoord + dir.offsetZ * 4, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3 + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 3 + rot.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3 - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 3 - rot.offsetZ, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.annihilator";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tank.setType(1, this.slots);
         if (this.pool != null && !this.pool.isEmpty()) {
            AnnihilatorSavedData data = AnnihilatorSavedData.getData(this.worldObj);
            boolean didSomething = false;
            if (this.slots[0] != null) {
               this.onDestroy(this.slots[0]);
               this.tryAddPayout(data.pushToPool(this.pool, this.slots[0], false));
               this.slots[0] = null;
               this.markChanged();
               didSomething = true;
            }

            if (this.tank.getFill() > 0) {
               FluidTrait.onRelease(
                  this.worldObj,
                  this.xCoord,
                  this.yCoord,
                  this.zCoord,
                  this.tank.getTankType(),
                  this.tank,
                  FluidTrait.FluidReleaseType.BURN,
                  this.tank.getFill() * 2
               );
               this.tryAddPayout(data.pushToPool(this.pool, this.tank.getTankType(), this.tank.getFill(), false));
               this.tank.setFill(0);
               this.markChanged();
               didSomething = true;
            }

            if (didSomething) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               ParticleUtil.spawnGasFlame(
                  this.worldObj,
                  this.xCoord + 0.5 - dir.offsetX * 3,
                  this.yCoord + 8.75,
                  this.zCoord + 0.5 - dir.offsetZ * 3,
                  this.worldObj.rand.nextGaussian() * 0.05,
                  0.1,
                  this.worldObj.rand.nextGaussian() * 0.05
               );
               if (this.worldObj.getTotalWorldTime() % 3L == 0L) {
                  this.worldObj
                     .playSoundEffect(
                        this.xCoord + 0.5 - dir.offsetX * 3,
                        this.yCoord + 8.75,
                        this.zCoord + 0.5 - dir.offsetZ * 3,
                        "hbm:weapon.flamethrowerShoot",
                        this.getVolume(1.0F),
                        0.5F + this.worldObj.rand.nextFloat() * 0.25F
                     );
               }
            }

            if (this.slots[8] != null) {
               if (this.slots[8].getItem() instanceof IItemFluidIdentifier) {
                  IItemFluidIdentifier id = (IItemFluidIdentifier)this.slots[8].getItem();
                  FluidType type = id.getType(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.slots[8]);
                  this.monitor(data, type);
               } else {
                  this.monitor(data, new RecipesCommon.ComparableStack(this.slots[8]).makeSingular());
               }
            }

            if (this.slots[9] != null) {
               ItemStack single = this.slots[9].copy();
               single.stackSize = 1;
               this.onDestroy(single);
               ItemStack payout = data.pushToPool(this.pool, single, true);
               this.decrStackSize(9, 1);
               if (payout != null) {
                  if (this.slots[10] == null) {
                     this.slots[10] = payout;
                  } else if (this.slots[10] != null
                     && this.slots[10].getItem() == payout.getItem()
                     && this.slots[10].getItemDamage() == payout.getItemDamage()
                     && ItemStack.areItemStackTagsEqual(this.slots[10], payout)
                     && this.slots[10].getMaxStackSize() >= this.slots[10].stackSize + payout.stackSize) {
                     this.slots[10].stackSize = this.slots[10].stackSize + payout.stackSize;
                  }
               }
            }
         }

         this.networkPackNT(25);
      }
   }

   public void onDestroy(ItemStack stack) {
      float radiation = HazardSystem.getHazardLevelFromStack(stack, HazardRegistry.RADIATION);
      if (radiation > 0.0F) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ChunkRadiationManager.proxy
            .incrementRad(this.worldObj, this.xCoord - dir.offsetX * 3, this.yCoord + 9, this.zCoord - dir.offsetZ * 3, Math.min(radiation * 5.0F, 1000.0F));
      }
   }

   public void monitor(AnnihilatorSavedData data, Object type) {
      AnnihilatorSavedData.AnnihilatorPool pool = data.pools.get(this.pool);
      if (pool != null) {
         this.monitorBigInt = pool.items.get(type);
         if (this.monitorBigInt == null) {
            this.monitorBigInt = BigInteger.ZERO;
         }
      } else {
         this.monitorBigInt = BigInteger.ZERO;
      }
   }

   public void tryAddPayout(ItemStack payout) {
      if (payout != null) {
         for (int i = 2; i <= 7; i++) {
            if (this.slots[i] != null
               && this.slots[i].getItem() == payout.getItem()
               && this.slots[i].getItemDamage() == payout.getItemDamage()
               && ItemStack.areItemStackTagsEqual(this.slots[i], payout)
               && this.slots[i].getMaxStackSize() >= this.slots[i].stackSize + payout.stackSize) {
               this.slots[i].stackSize = this.slots[i].stackSize + payout.stackSize;
               this.markDirty();
               return;
            }
         }

         for (int ix = 2; ix <= 7; ix++) {
            if (this.slots[ix] == null) {
               this.slots[ix] = payout;
               this.markDirty();
               return;
            }
         }
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return true;
      } else if (slot == 1 && stack.getItem() instanceof IItemFluidIdentifier) {
         return true;
      } else {
         return slot == 8 ? true : slot == 9;
      }
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot >= 2 && slot <= 7;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 2, 3, 4, 5, 6, 7};
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "t");
      this.pool = nbt.getString("pool");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "t");
      nbt.setString("pool", this.pool);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      ByteBufUtils.writeUTF8String(buf, this.pool == null ? "" : this.pool);
      byte[] array = this.monitorBigInt.toByteArray();
      buf.writeInt(array.length);

      for (byte b : array) {
         buf.writeByte(b);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.pool = ByteBufUtils.readUTF8String(buf);
      byte[] array = new byte[buf.readInt()];

      for (int i = 0; i < array.length; i++) {
         array[i] = buf.readByte();
      }

      this.monitorBigInt = new BigInteger(array);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.LOW;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineAnnihilator(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineAnnihilator(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("pool")) {
         String pool = data.getString("pool");
         if (pool != null && !pool.isEmpty()) {
            this.pool = pool;
            this.markChanged();
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 5, this.yCoord, this.zCoord - 5, this.xCoord + 6, this.yCoord + 8, this.zCoord + 6);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
