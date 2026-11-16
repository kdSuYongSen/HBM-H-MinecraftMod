package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerElectrolyserFluid;
import com.hbm.inventory.container.ContainerElectrolyserMetal;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIElectrolyserFluid;
import com.hbm.inventory.gui.GUIElectrolyserMetal;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.ElectrolyserFluidRecipes;
import com.hbm.inventory.recipes.ElectrolyserMetalRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import com.hbm.module.portmanager.ModulePortManPower;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IMetalCopiable;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.CrucibleUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityElectrolyser
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IControlReceiver,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable,
   IMetalCopiable {
   public long power;
   public static final long maxPower = 20000000L;
   public static final int usageOreBase = 10000;
   public static final int usageFluidBase = 10000;
   public int usageOre;
   public int usageFluid;
   public int progressFluid;
   public int processFluidTime = 100;
   public int progressOre;
   public int processOreTime = 600;
   public Mats.MaterialStack leftStack;
   public Mats.MaterialStack rightStack;
   public int maxMaterial = MaterialShapes.BLOCK.q(16);
   private int lastSelectedGUI = 0;
   public FluidTank[] tanks;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected ModulePortManFluidAdaptive moduleFluidPorts;
   protected ModulePortManPower modulePowerPorts;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityElectrolyser() {
      super(21);
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(Fluids.WATER, 16000);
      this.tanks[1] = new FluidTank(Fluids.HYDROGEN, 16000);
      this.tanks[2] = new FluidTank(Fluids.OXYGEN, 16000);
      this.tanks[3] = new FluidTank(Fluids.NITRIC_ACID, 16000);
      this.moduleFluidPorts = new ModulePortManFluidAdaptive(this).setInputTanks(this.getReceivingTanks()).setOutputTanks(this.getSendingTanks());
      this.modulePowerPorts = new ModulePortManPower(this).onlyInput();
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 14 ? ElectrolyserMetalRecipes.getRecipe(itemStack) != null : false;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i != 14;
   }

   @Override
   public String getName() {
      return "container.machineElectrolyser";
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 - rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 5 - rot.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 + rot.offsetX * 0, this.yCoord, this.zCoord - dir.offsetZ * 5 + rot.offsetZ * 0, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 + rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 5 + rot.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 4 + rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 4 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 2 + rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 0 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 0 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 4 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 4 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 4 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 4 - rot.offsetZ * 3, rot.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 2 - rot.offsetZ * 3, rot.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 0 - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ * 0 - rot.offsetZ * 3, rot.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 2 - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 3, rot.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 4 - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ * 4 - rot.offsetZ * 3, rot.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 - rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 5 - rot.offsetZ * 1, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 + rot.offsetX * 0, this.yCoord, this.zCoord + dir.offsetZ * 5 + rot.offsetZ * 0, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 5 + rot.offsetZ * 1, dir)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.moduleFluidPorts.update(this.getPorts());
         this.modulePowerPorts.update(this.getPorts());
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 20000000L);
         this.tanks[0].setType(3, 4, this.slots);
         this.tanks[0].loadTank(5, 6, this.slots);
         this.tanks[1].unloadTank(7, 8, this.slots);
         this.tanks[2].unloadTank(9, 10, this.slots);
         this.upgradeManager.checkSlots(this, this.slots, 1, 2);
         int speedLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int powerLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         this.usageOre = 10000 - 10000 * powerLevel / 4 + 10000 * speedLevel;
         this.usageFluid = 10000 - 10000 * powerLevel / 4 + 10000 * speedLevel;

         for (int i = 0; i < this.getCycleCount(); i++) {
            if (this.canProcessFluid()) {
               this.progressFluid++;
               this.power = this.power - this.usageFluid;
               if (this.progressFluid >= this.getDurationFluid()) {
                  this.processFluids();
                  this.progressFluid = 0;
                  this.markChanged();
               }
            }

            if (this.canProcessMetal()) {
               this.progressOre++;
               this.power = this.power - this.usageOre;
               if (this.progressOre >= this.getDurationMetal()) {
                  this.processMetal();
                  this.progressOre = 0;
                  this.markChanged();
               }
            }
         }

         if (this.leftStack != null) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
            List<Mats.MaterialStack> toCast = new ArrayList<>();
            toCast.add(this.leftStack);
            Vec3 impact = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Mats.MaterialStack didPour = CrucibleUtil.pourFullStack(
               this.worldObj,
               this.xCoord + 0.5 + dir.offsetX * 5.875,
               this.yCoord + 2.0,
               this.zCoord + 0.5 + dir.offsetZ * 5.875,
               6.0,
               true,
               toCast,
               MaterialShapes.NUGGET.q(3) * Math.max(this.getCycleCount() * speedLevel, 1),
               impact
            );
            if (didPour != null) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "foundry");
               data.setInteger("color", didPour.material.moltenColor);
               data.setByte("dir", (byte)dir.ordinal());
               data.setFloat("off", 0.625F);
               data.setFloat("base", 0.625F);
               data.setFloat("len", Math.max(1.0F, this.yCoord - (float)(Math.ceil(impact.yCoord) - 0.875) + 2.0F));
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.xCoord + 0.5 + dir.offsetX * 5.875, this.yCoord + 2, this.zCoord + 0.5 + dir.offsetZ * 5.875),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 50.0)
               );
               if (this.leftStack.amount <= 0) {
                  this.leftStack = null;
               }
            }
         }

         if (this.rightStack != null) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
            List<Mats.MaterialStack> toCast = new ArrayList<>();
            toCast.add(this.rightStack);
            Vec3 impact = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Mats.MaterialStack didPour = CrucibleUtil.pourFullStack(
               this.worldObj,
               this.xCoord + 0.5 + dir.offsetX * 5.875,
               this.yCoord + 2.0,
               this.zCoord + 0.5 + dir.offsetZ * 5.875,
               6.0,
               true,
               toCast,
               MaterialShapes.NUGGET.q(3) * Math.max(this.getCycleCount() * speedLevel, 1),
               impact
            );
            if (didPour != null) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "foundry");
               data.setInteger("color", didPour.material.moltenColor);
               data.setByte("dir", (byte)dir.ordinal());
               data.setFloat("off", 0.625F);
               data.setFloat("base", 0.625F);
               data.setFloat("len", Math.max(1.0F, this.yCoord - (float)(Math.ceil(impact.yCoord) - 0.875) + 2.0F));
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.xCoord + 0.5 + dir.offsetX * 5.875, this.yCoord + 2, this.zCoord + 0.5 + dir.offsetZ * 5.875),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 50.0)
               );
               if (this.rightStack.amount <= 0) {
                  this.rightStack = null;
               }
            }
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      this.modulePowerPorts.destroy();
      this.moduleFluidPorts.destroy();
   }

   @Override
   public void invalidate() {
      super.invalidate();
      this.modulePowerPorts.destroy();
      this.moduleFluidPorts.destroy();
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.progressFluid);
      buf.writeInt(this.progressOre);
      buf.writeInt(this.usageOre);
      buf.writeInt(this.usageFluid);
      buf.writeInt(this.getDurationFluid());
      buf.writeInt(this.getDurationMetal());

      for (int i = 0; i < 4; i++) {
         this.tanks[i].serialize(buf);
      }

      buf.writeBoolean(this.leftStack != null);
      buf.writeBoolean(this.rightStack != null);
      if (this.leftStack != null) {
         buf.writeInt(this.leftStack.material.id);
         buf.writeInt(this.leftStack.amount);
      }

      if (this.rightStack != null) {
         buf.writeInt(this.rightStack.material.id);
         buf.writeInt(this.rightStack.amount);
      }

      buf.writeInt(this.lastSelectedGUI);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.progressFluid = buf.readInt();
      this.progressOre = buf.readInt();
      this.usageOre = buf.readInt();
      this.usageFluid = buf.readInt();
      this.processFluidTime = buf.readInt();
      this.processOreTime = buf.readInt();

      for (int i = 0; i < 4; i++) {
         this.tanks[i].deserialize(buf);
      }

      boolean left = buf.readBoolean();
      boolean right = buf.readBoolean();
      this.leftStack = left ? new Mats.MaterialStack(Mats.matById.get(buf.readInt()), buf.readInt()) : null;
      this.rightStack = right ? new Mats.MaterialStack(Mats.matById.get(buf.readInt()), buf.readInt()) : null;
      this.lastSelectedGUI = buf.readInt();
   }

   public boolean canProcessFluid() {
      if (this.power < this.usageFluid) {
         return false;
      } else {
         ElectrolyserFluidRecipes.ElectrolysisRecipe recipe = ElectrolyserFluidRecipes.recipes.get(this.tanks[0].getTankType());
         if (recipe == null) {
            return false;
         } else {
            this.tanks[1].setTankType(recipe.output1.type);
            this.tanks[2].setTankType(recipe.output2.type);
            if (recipe.amount > this.tanks[0].getFill()) {
               return false;
            } else if (recipe.output1.fill + this.tanks[1].getFill() > this.tanks[1].getMaxFill()) {
               return false;
            } else if (recipe.output2.fill + this.tanks[2].getFill() > this.tanks[2].getMaxFill()) {
               return false;
            } else {
               if (recipe.byproduct != null) {
                  for (int i = 0; i < recipe.byproduct.length; i++) {
                     ItemStack slot = this.slots[11 + i];
                     ItemStack byproduct = recipe.byproduct[i];
                     if (slot != null) {
                        if (!slot.isItemEqual(byproduct)) {
                           return false;
                        }

                        if (slot.stackSize + byproduct.stackSize > slot.getMaxStackSize()) {
                           return false;
                        }
                     }
                  }
               }

               return true;
            }
         }
      }
   }

   public void processFluids() {
      ElectrolyserFluidRecipes.ElectrolysisRecipe recipe = ElectrolyserFluidRecipes.recipes.get(this.tanks[0].getTankType());
      this.tanks[0].setFill(this.tanks[0].getFill() - recipe.amount);
      this.tanks[1].setTankType(recipe.output1.type);
      this.tanks[2].setTankType(recipe.output2.type);
      this.tanks[1].setFill(this.tanks[1].getFill() + recipe.output1.fill);
      this.tanks[2].setFill(this.tanks[2].getFill() + recipe.output2.fill);
      if (recipe.byproduct != null) {
         for (int i = 0; i < recipe.byproduct.length; i++) {
            ItemStack slot = this.slots[11 + i];
            ItemStack byproduct = recipe.byproduct[i];
            if (slot == null) {
               this.slots[11 + i] = byproduct.copy();
            } else {
               this.slots[11 + i].stackSize = this.slots[11 + i].stackSize + byproduct.stackSize;
            }
         }
      }
   }

   public boolean canProcessMetal() {
      if (this.slots[14] == null) {
         return false;
      } else if (this.power < this.usageOre) {
         return false;
      } else if (this.tanks[3].getFill() < 100) {
         return false;
      } else {
         ElectrolyserMetalRecipes.ElectrolysisMetalRecipe recipe = ElectrolyserMetalRecipes.getRecipe(this.slots[14]);
         if (recipe == null) {
            return false;
         } else {
            if (this.leftStack != null && recipe.output1 != null) {
               if (recipe.output1.material != this.leftStack.material) {
                  return false;
               }

               if (recipe.output1.amount + this.leftStack.amount > this.maxMaterial) {
                  return false;
               }
            }

            if (this.rightStack != null && recipe.output2 != null) {
               if (recipe.output2.material != this.rightStack.material) {
                  return false;
               }

               if (recipe.output2.amount + this.rightStack.amount > this.maxMaterial) {
                  return false;
               }
            }

            if (recipe.byproduct != null) {
               for (int i = 0; i < recipe.byproduct.length; i++) {
                  ItemStack slot = this.slots[15 + i];
                  ItemStack byproduct = recipe.byproduct[i];
                  if (slot != null) {
                     if (!slot.isItemEqual(byproduct)) {
                        return false;
                     }

                     if (slot.stackSize + byproduct.stackSize > slot.getMaxStackSize()) {
                        return false;
                     }
                  }
               }
            }

            return true;
         }
      }
   }

   public void processMetal() {
      ElectrolyserMetalRecipes.ElectrolysisMetalRecipe recipe = ElectrolyserMetalRecipes.getRecipe(this.slots[14]);
      if (recipe.output1 != null) {
         if (this.leftStack == null) {
            this.leftStack = new Mats.MaterialStack(recipe.output1.material, recipe.output1.amount);
         } else {
            this.leftStack.amount = this.leftStack.amount + recipe.output1.amount;
         }
      }

      if (recipe.output2 != null) {
         if (this.rightStack == null) {
            this.rightStack = new Mats.MaterialStack(recipe.output2.material, recipe.output2.amount);
         } else {
            this.rightStack.amount = this.rightStack.amount + recipe.output2.amount;
         }
      }

      if (recipe.byproduct != null) {
         for (int i = 0; i < recipe.byproduct.length; i++) {
            ItemStack slot = this.slots[15 + i];
            ItemStack byproduct = recipe.byproduct[i];
            if (slot == null) {
               this.slots[15 + i] = byproduct.copy();
            } else {
               this.slots[15 + i].stackSize = this.slots[15 + i].stackSize + byproduct.stackSize;
            }
         }
      }

      this.tanks[3].setFill(this.tanks[3].getFill() - 100);
      this.decrStackSize(14, 1);
   }

   public int getDurationMetal() {
      ElectrolyserMetalRecipes.ElectrolysisMetalRecipe result = ElectrolyserMetalRecipes.getRecipe(this.slots[14]);
      int base = result != null ? result.duration : 600;
      int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED)
         - Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER), 1);
      return (int)Math.ceil(base * Math.max((double)(1.0F - 0.25F * speed), 0.2));
   }

   public int getDurationFluid() {
      ElectrolyserFluidRecipes.ElectrolysisRecipe result = ElectrolyserFluidRecipes.getRecipe(this.tanks[0].getTankType());
      int base = result != null ? result.duration : 100;
      int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED)
         - Math.min(this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER), 1);
      return (int)Math.ceil(base * Math.max((double)(1.0F - 0.25F * speed), 0.2));
   }

   public int getCycleCount() {
      int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
      return Math.min(1 + speed * 2, 7);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.progressFluid = nbt.getInteger("progressFluid");
      this.progressOre = nbt.getInteger("progressOre");
      this.processFluidTime = nbt.getInteger("processFluidTime");
      this.processOreTime = nbt.getInteger("processOreTime");
      if (nbt.hasKey("leftType")) {
         this.leftStack = new Mats.MaterialStack(Mats.matById.get(nbt.getInteger("leftType")), nbt.getInteger("leftAmount"));
      } else {
         this.leftStack = null;
      }

      if (nbt.hasKey("rightType")) {
         this.rightStack = new Mats.MaterialStack(Mats.matById.get(nbt.getInteger("rightType")), nbt.getInteger("rightAmount"));
      } else {
         this.rightStack = null;
      }

      for (int i = 0; i < 4; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }

      this.lastSelectedGUI = nbt.getInteger("lastSelectedGUI");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("progressFluid", this.progressFluid);
      nbt.setInteger("progressOre", this.progressOre);
      nbt.setInteger("processFluidTime", this.getDurationFluid());
      nbt.setInteger("processOreTime", this.getDurationMetal());
      if (this.leftStack != null) {
         nbt.setInteger("leftType", this.leftStack.material.id);
         nbt.setInteger("leftAmount", this.leftStack.amount);
      }

      if (this.rightStack != null) {
         nbt.setInteger("rightType", this.rightStack.material.id);
         nbt.setInteger("rightAmount", this.rightStack.amount);
      }

      for (int i = 0; i < 4; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }

      nbt.setInteger("lastSelectedGUI", this.lastSelectedGUI);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 5, this.yCoord - 0, this.zCoord - 5, this.xCoord + 6, this.yCoord + 4, this.zCoord + 6);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 20000000L;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[3]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      if (ID == -1) {
         ID = this.lastSelectedGUI;
      }

      return (Container)(ID == 0 ? new ContainerElectrolyserFluid(player.inventory, this) : new ContainerElectrolyserMetal(player.inventory, this));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      if (ID == -1) {
         ID = this.lastSelectedGUI;
      }

      return ID == 0 ? new GUIElectrolyserFluid(player.inventory, this) : new GUIElectrolyserMetal(player.inventory, this);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("sgm")) {
         this.lastSelectedGUI = 1;
      }

      if (data.hasKey("sgf")) {
         this.lastSelectedGUI = 0;
      }

      FMLNetworkHandler.openGui(player, MainRegistry.instance, this.lastSelectedGUI, this.worldObj, this.xCoord, this.yCoord, this.zCoord);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_electrolyser));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.delay", "+25%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.OVERDRIVE) {
         info.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_GRAY) + "YES");
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
      return upgrades;
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tanks[0];
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound tag = new NBTTagCompound();
      if (this.getFluidIDToCopy().length > 0) {
         tag.setIntArray("fluidID", this.getFluidIDToCopy());
      }

      if (this.getMatsToCopy().length > 0) {
         tag.setIntArray("matFilter", this.getMatsToCopy());
      }

      return tag;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      IFluidCopiable.super.pasteSettings(nbt, index, world, player, x, y, z);
   }

   @Override
   public String[] infoForDisplay(World world, int x, int y, int z) {
      ArrayList<String> names = new ArrayList<>();
      int[] fluidIDs = this.getFluidIDToCopy();
      int[] matIDs = this.getMatsToCopy();

      for (int fluidID : fluidIDs) {
         names.add(Fluids.fromID(fluidID).getUnlocalizedName());
      }

      for (int matID : matIDs) {
         names.add(Mats.matById.get(matID).getUnlocalizedName());
      }

      return names.toArray(new String[0]);
   }

   @Override
   public int[] getMatsToCopy() {
      ArrayList<Integer> types = new ArrayList<>();
      if (this.leftStack != null) {
         types.add(this.leftStack.material.id);
      }

      if (this.rightStack != null) {
         types.add(this.rightStack.material.id);
      }

      return BobMathUtil.intCollectionToArray(types);
   }
}
