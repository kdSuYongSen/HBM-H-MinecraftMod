package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.container.ContainerMachineWoodBurner;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.gui.GUIMachineWoodBurner;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.module.ModuleBurnTime;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineWoodBurner
   extends TileEntityMachineBase
   implements IFluidStandardReceiverMK2,
   IControlReceiver,
   IEnergyProviderMK2,
   IGUIProvider,
   IInfoProviderEC,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 100000L;
   public int burnTime;
   public int maxBurnTime;
   public boolean liquidBurn = false;
   public boolean isOn = false;
   protected int powerGen = 0;
   public FluidTank tank;
   public static ModuleBurnTime burnModule = new ModuleBurnTime().setLogTimeMod(4.0).setWoodTimeMod(2.0);
   public int ashLevelWood;
   public int ashLevelCoal;
   public int ashLevelMisc;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineWoodBurner() {
      super(6);
      this.tank = new FluidTank(Fluids.WOODOIL, 16000);
   }

   @Override
   public String getName() {
      return "container.machineWoodBurner";
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.powerGen = 0;
         this.tank.setType(2, this.slots);
         this.tank.loadTank(3, 4, this.slots);
         this.power = Library.chargeItemsFromTE(this.slots, 5, this.power, 100000L);
         if (this.liquidBurn) {
            if (this.power < 100000L && this.tank.getFill() > 0 && this.isOn) {
               FT_Flammable trait = this.tank.getTankType().getTrait(FT_Flammable.class);
               if (trait != null) {
                  int toBurn = Math.min(this.tank.getFill(), 2);
                  if (toBurn > 0) {
                     this.powerGen = (int)(this.powerGen + trait.getHeatEnergy() * toBurn / 2000L);
                     this.tank.setFill(this.tank.getFill() - toBurn);
                     if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                        PollutionHandler.incrementPollution(
                           this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.04F * toBurn / 2.0F
                        );
                     }
                  }
               }
            }
         } else if (this.burnTime > 0) {
            if (this.power < 100000L && this.isOn) {
               this.burnTime--;
               this.powerGen += 100;
               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.04F);
               }
            }
         } else if (this.slots[0] != null) {
            int burn = burnModule.getBurnTime(this.slots[0]);
            if (burn > 0) {
               ItemEnums.EnumAshType type = TileEntityFireboxBase.getAshFromFuel(this.slots[0]);
               if (type == ItemEnums.EnumAshType.WOOD) {
                  this.ashLevelWood += burn;
               }

               if (type == ItemEnums.EnumAshType.COAL) {
                  this.ashLevelCoal += burn;
               }

               if (type == ItemEnums.EnumAshType.MISC) {
                  this.ashLevelMisc += burn;
               }

               int threshold = 2000;

               while (this.processAsh(this.ashLevelWood, ItemEnums.EnumAshType.WOOD, threshold)) {
                  this.ashLevelWood -= threshold;
               }

               while (this.processAsh(this.ashLevelCoal, ItemEnums.EnumAshType.COAL, threshold)) {
                  this.ashLevelCoal -= threshold;
               }

               while (this.processAsh(this.ashLevelMisc, ItemEnums.EnumAshType.MISC, threshold)) {
                  this.ashLevelMisc -= threshold;
               }

               this.maxBurnTime = this.burnTime = burn;
               ItemStack container = this.slots[0].getItem().getContainerItem(this.slots[0]);
               this.decrStackSize(0, 1);
               if (this.slots[0] == null && container != null) {
                  this.slots[0] = container.copy();
               }

               this.markChanged();
            }
         }

         this.power = this.power + this.powerGen;
         if (this.power > 100000L) {
            this.power = 100000L;
         }

         this.networkPackNT(25);
      } else if (this.powerGen > 0) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.worldObj
            .spawnParticle(
               "smoke", this.xCoord + 0.5 - dir.offsetX + rot.offsetX, this.yCoord + 4, this.zCoord + 0.5 - dir.offsetZ + rot.offsetZ, 0.0, 0.05, 0.0
            );
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.burnTime);
      buf.writeInt(this.powerGen);
      buf.writeInt(this.maxBurnTime);
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.liquidBurn);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.burnTime = buf.readInt();
      this.powerGen = buf.readInt();
      this.maxBurnTime = buf.readInt();
      this.isOn = buf.readBoolean();
      this.liquidBurn = buf.readBoolean();
      this.tank.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.burnTime = nbt.getInteger("burnTime");
      this.maxBurnTime = nbt.getInteger("maxBurnTime");
      this.isOn = nbt.getBoolean("isOn");
      this.liquidBurn = nbt.getBoolean("liquidBurn");
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("burnTime", this.burnTime);
      nbt.setInteger("maxBurnTime", this.maxBurnTime);
      nbt.setBoolean("isOn", this.isOn);
      nbt.setBoolean("liquidBurn", this.liquidBurn);
      this.tank.writeToNBT(nbt, "t");
   }

   protected boolean processAsh(int level, ItemEnums.EnumAshType type, int threshold) {
      if (level >= threshold) {
         if (this.slots[1] == null) {
            this.slots[1] = OreDictManager.DictFrame.fromOne(ModItems.powder_ash, type);
            return true;
         }

         if (this.slots[1].stackSize < this.slots[1].getMaxStackSize()
            && this.slots[1].getItem() == ModItems.powder_ash
            && this.slots[1].getItemDamage() == type.ordinal()) {
            this.slots[1].stackSize++;
            return true;
         }
      }

      return false;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("toggle")) {
         this.isOn = !this.isOn;
         this.markChanged();
      }

      if (data.hasKey("switch")) {
         this.liquidBurn = !this.liquidBurn;
         this.markChanged();
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineWoodBurner(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineWoodBurner(player.inventory, this);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{0, 1};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0 && burnModule.getBurnTime(itemStack) > 0;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot == 1;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      ForgeDirection rot = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return dir == rot.getOpposite();
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      ForgeDirection rot = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return dir == rot.getOpposite();
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 6, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.isOn);
      if (this.liquidBurn) {
         data.setDouble("consumption", 1.0);
      }

      data.setDouble("output", this.power);
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }
}
