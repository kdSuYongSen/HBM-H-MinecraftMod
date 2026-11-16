package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityOilDrillBase
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IConfigurableMachine,
   IPersistentNBT,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable {
   public int indicator = 0;
   public long power;
   public FluidTank[] tanks;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   public int speedLevel;
   public int energyLevel;
   public int overLevel;
   protected HashSet<Tuple.Triplet<Integer, Integer, Integer>> trace = new HashSet<>();

   public TileEntityOilDrillBase() {
      super(8);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.OIL, 64000);
      this.tanks[1] = new FluidTank(Fluids.GAS, 64000);
   }

   public abstract TilePort.PortDef[] getPorts();

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      boolean empty = this.power == 0L;

      for (FluidTank tank : this.tanks) {
         if (tank.getFill() > 0) {
            empty = false;
         }
      }

      if (!empty) {
         nbt.setLong("power", this.power);

         for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i].writeToNBT(nbt, "t" + i);
         }
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      this.power = nbt.getLong("power");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.tanks[0].unloadTank(1, 2, this.slots);
         this.tanks[1].unloadTank(3, 4, this.slots);
         this.upgradeManager.checkSlots(this, this.slots, 5, 7);
         this.speedLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         this.energyLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         this.overLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE) + 1;
         int abLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.AFTERBURN);
         int toBurn = Math.min(this.tanks[1].getFill(), abLevel * 10);
         if (toBurn > 0) {
            this.tanks[1].setFill(this.tanks[1].getFill() - toBurn);
            this.power += toBurn * 5;
            if (this.power > this.getMaxPower()) {
               this.power = this.getMaxPower();
            }
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.getMaxPower());
         if (this.power >= this.getPowerReqEff()
            && this.tanks[0].getFill() < this.tanks[0].getMaxFill()
            && this.tanks[1].getFill() < this.tanks[1].getMaxFill()) {
            this.power = this.power - this.getPowerReqEff();
            if (this.worldObj.getTotalWorldTime() % this.getDelayEff() == 0L) {
               this.indicator = 0;

               for (int y = this.yCoord - 1; y >= this.getDrillDepth(); y--) {
                  if (this.worldObj.getBlock(this.xCoord, y, this.zCoord) != ModBlocks.oil_pipe) {
                     if (!this.trySuck(y)) {
                        this.tryDrill(y);
                     }
                     break;
                  }

                  if (y == this.getDrillDepth()) {
                     this.indicator = 1;
                  }
               }
            }
         } else {
            this.indicator = 2;
         }

         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.indicator);

      for (FluidTank tank : this.tanks) {
         tank.serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.indicator = buf.readInt();

      for (FluidTank tank : this.tanks) {
         tank.deserialize(buf);
      }
   }

   public boolean canPump() {
      return true;
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && i >= 5 && i <= 7 && stack.getItem() instanceof ItemMachineUpgrade) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
      }
   }

   public int getPowerReqEff() {
      int req = this.getPowerReq();
      return (req + req / 4 * this.speedLevel - req / 4 * this.energyLevel) * this.overLevel;
   }

   public int getDelayEff() {
      int delay = this.getDelay();
      return Math.max((delay - delay / 4 * this.speedLevel + delay / 10 * this.energyLevel) / this.overLevel, 1);
   }

   public abstract int getPowerReq();

   public abstract int getDelay();

   public void tryDrill(int y) {
      Block b = this.worldObj.getBlock(this.xCoord, y, this.zCoord);
      if (b.getExplosionResistance(null) < 1000.0F) {
         this.onDrill(y);
         this.worldObj.setBlock(this.xCoord, y, this.zCoord, ModBlocks.oil_pipe);
      } else {
         this.indicator = 2;
      }
   }

   public void onDrill(int y) {
   }

   public int getDrillDepth() {
      return 5;
   }

   public boolean trySuck(int y) {
      Block b = this.worldObj.getBlock(this.xCoord, y, this.zCoord);
      if (!this.canSuckBlock(b)) {
         return false;
      } else if (!this.canPump()) {
         return true;
      } else {
         this.trace.clear();
         return this.suckRec(this.xCoord, y, this.zCoord, 0);
      }
   }

   public boolean canSuckBlock(Block b) {
      return b == ModBlocks.ore_oil || b == ModBlocks.ore_oil_empty;
   }

   public boolean suckRec(int x, int y, int z, int layer) {
      Tuple.Triplet<Integer, Integer, Integer> pos = new Tuple.Triplet<>(x, y, z);
      if (this.trace.contains(pos)) {
         return false;
      } else {
         this.trace.add(pos);
         if (layer > 64) {
            return false;
         } else {
            Block b = this.worldObj.getBlock(x, y, z);
            if (b != ModBlocks.ore_oil && b != ModBlocks.ore_bedrock_oil) {
               if (b == ModBlocks.ore_oil_empty) {
                  ForgeDirection[] dirs = BobMathUtil.getShuffledDirs();

                  for (ForgeDirection dir : dirs) {
                     if (this.suckRec(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, layer + 1)) {
                        return true;
                     }
                  }
               }

               return false;
            } else {
               this.doSuck(x, y, z);
               return true;
            }
         }
      }
   }

   public void doSuck(int x, int y, int z) {
      if (this.worldObj.getBlock(x, y, z) == ModBlocks.ore_oil) {
         this.onSuck(x, y, z);
      }
   }

   public abstract void onSuck(int var1, int var2, int var3);

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[0];
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED
         || type == ItemMachineUpgrade.UpgradeType.POWER
         || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE
         || type == ItemMachineUpgrade.UpgradeType.AFTERBURN;
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.AFTERBURN, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
      return upgrades;
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
