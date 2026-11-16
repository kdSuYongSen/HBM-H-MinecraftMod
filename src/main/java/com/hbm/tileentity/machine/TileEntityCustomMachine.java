package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.tile.IHeatSource;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.ReactorResearch;
import com.hbm.config.CustomMachineConfigJSON;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.container.ContainerMachineCustom;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineCustom;
import com.hbm.inventory.recipes.CustomMachineRecipes;
import com.hbm.lib.Library;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BufferUtil;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCustomMachine
   extends TileEntityMachinePolluting
   implements IFluidStandardTransceiverMK2,
   IEnergyProviderMK2,
   IEnergyReceiverMK2,
   IGUIProvider {
   public String machineType;
   public CustomMachineConfigJSON.MachineConfiguration config;
   public long power;
   public int flux;
   public int heat;
   public int maxHeat;
   public int progress;
   public int maxProgress = 1;
   public FluidTank[] inputTanks;
   public FluidTank[] outputTanks;
   public ModulePatternMatcher matcher;
   public int structureCheckDelay;
   public boolean structureOK = false;
   public CustomMachineRecipes.CustomMachineRecipe cachedRecipe;
   public TilePort.PortDef[] ports = new TilePort.PortDef[0];
   public List<DirPos> fluxPos = new ArrayList<>();
   public List<DirPos> heatPos = new ArrayList<>();

   public TileEntityCustomMachine() {
      super(22, 100);
   }

   public void init() {
      CustomMachineConfigJSON.MachineConfiguration config = CustomMachineConfigJSON.customMachines.get(this.machineType);
      if (config != null) {
         this.config = config;
         this.inputTanks = new FluidTank[config.fluidInCount];

         for (int i = 0; i < this.inputTanks.length; i++) {
            this.inputTanks[i] = new FluidTank(Fluids.NONE, config.fluidInCap);
         }

         this.outputTanks = new FluidTank[config.fluidOutCount];

         for (int i = 0; i < this.outputTanks.length; i++) {
            this.outputTanks[i] = new FluidTank(Fluids.NONE, config.fluidOutCap);
         }

         this.maxHeat = config.maxHeat;
         this.matcher = new ModulePatternMatcher(config.itemInCount);
         this.smoke.changeTankSize(config.maxPollutionCap);
         this.smoke_leaded.changeTankSize(config.maxPollutionCap);
         this.smoke_poison.changeTankSize(config.maxPollutionCap);
      } else {
         this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
      }
   }

   @Override
   public String getName() {
      return this.config != null ? this.config.localizedName : "INVALID";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.config == null) {
            this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
            return;
         }

         if (this.structureOK) {
            this.setupAllPorts(this.ports);
            this.moduleSmokePorts.update(this.ports);
            if (this.config.generatorMode) {
               this.updatePortPOFIFO();
            } else {
               this.updatePortPIFIFO();
            }
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.config.maxPower);
         if (this.inputTanks.length > 0) {
            this.inputTanks[0].setType(1, this.slots);
         }

         if (this.inputTanks.length > 1) {
            this.inputTanks[1].setType(2, this.slots);
         }

         if (this.inputTanks.length > 2) {
            this.inputTanks[2].setType(3, this.slots);
         }

         this.structureCheckDelay--;
         if (this.structureCheckDelay <= 0) {
            this.checkStructure();
         }

         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            for (byte d = 2; d < 6; d++) {
               ForgeDirection dir = ForgeDirection.getOrientation(d);

               for (DirPos pos : this.fluxPos) {
                  Block b = this.worldObj.getBlock(pos.getX() + dir.offsetX, pos.getY(), pos.getZ() + dir.offsetZ);
                  if (b == ModBlocks.reactor_research) {
                     int[] source = ((ReactorResearch)ModBlocks.reactor_research)
                        .findCore(this.worldObj, pos.getX() + dir.offsetX, pos.getY(), pos.getZ() + dir.offsetZ);
                     if (source != null) {
                        TileEntity tile = this.worldObj.getTileEntity(source[0], source[1], source[2]);
                        if (tile instanceof TileEntityReactorResearch) {
                           TileEntityReactorResearch reactor = (TileEntityReactorResearch)tile;
                           this.flux = reactor.totalFlux;
                        }
                     }
                  }
               }

               if (this.config.maxHeat > 0) {
                  for (DirPos posx : this.heatPos) {
                     this.tryPullHeat(posx.getX() + dir.offsetX, posx.getY() - 1, posx.getZ() + dir.offsetZ);
                  }
               }
            }
         }

         if (this.structureOK) {
            if (this.config.generatorMode) {
               if (this.cachedRecipe == null) {
                  CustomMachineRecipes.CustomMachineRecipe recipe = this.getMatchingRecipe();
                  if (recipe != null && this.hasRequiredQuantities(recipe) && this.hasSpace(recipe)) {
                     this.cachedRecipe = recipe;
                     this.useUpInput(recipe);
                  }
               }

               if (this.cachedRecipe != null) {
                  this.maxProgress = (int)Math.max(this.cachedRecipe.duration / this.config.recipeSpeedMult, 1.0);
                  int powerReq = (int)Math.max(this.cachedRecipe.consumptionPerTick * this.config.recipeConsumptionMult, 1.0);
                  this.progress++;
                  this.power += powerReq;
                  this.heat = this.heat - this.cachedRecipe.heat;
                  if (this.power > this.config.maxPower) {
                     this.power = this.config.maxPower;
                  }

                  if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                     this.pollution(this.cachedRecipe);
                     this.radiation(this.cachedRecipe);
                  }

                  if (this.progress >= this.maxProgress) {
                     this.progress = 0;
                     this.processRecipe(this.cachedRecipe);
                     this.cachedRecipe = null;
                  }
               }
            } else {
               CustomMachineRecipes.CustomMachineRecipe recipe = this.getMatchingRecipe();
               if (recipe != null) {
                  this.maxProgress = (int)Math.max(recipe.duration / this.config.recipeSpeedMult, 1.0);
                  int powerReqx = (int)Math.max(recipe.consumptionPerTick * this.config.recipeConsumptionMult, 1.0);
                  if (this.power >= powerReqx && this.hasRequiredQuantities(recipe) && this.hasSpace(recipe)) {
                     this.progress++;
                     this.power -= powerReqx;
                     this.heat = this.heat - recipe.heat;
                     if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                        this.pollution(recipe);
                        this.radiation(recipe);
                     }

                     if (this.progress >= this.maxProgress) {
                        this.progress = 0;
                        this.useUpInput(recipe);
                        this.processRecipe(recipe);
                     }
                  }
               } else {
                  this.progress = 0;
               }
            }
         } else {
            this.progress = 0;
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      BufferUtil.writeString(buf, this.machineType);
      buf.writeLong(this.power);
      buf.writeInt(this.progress);
      buf.writeInt(this.flux);
      buf.writeInt(this.heat);
      buf.writeBoolean(this.structureOK);
      buf.writeInt(this.maxProgress);

      for (FluidTank inputTank : this.inputTanks) {
         inputTank.serialize(buf);
      }

      for (FluidTank outputTank : this.outputTanks) {
         outputTank.serialize(buf);
      }

      this.matcher.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.machineType = BufferUtil.readString(buf);
      if (this.config == null) {
         this.init();
      }

      this.power = buf.readLong();
      this.progress = buf.readInt();
      this.flux = buf.readInt();
      this.heat = buf.readInt();
      this.structureOK = buf.readBoolean();
      this.maxProgress = buf.readInt();

      for (FluidTank inputTank : this.inputTanks) {
         inputTank.deserialize(buf);
      }

      for (FluidTank outputTank : this.outputTanks) {
         outputTank.deserialize(buf);
      }

      this.matcher.deserialize(buf);
   }

   public CustomMachineRecipes.CustomMachineRecipe getMatchingRecipe() {
      List<CustomMachineRecipes.CustomMachineRecipe> recipes = CustomMachineRecipes.recipes.get(this.config.recipeKey);
      if (recipes != null && !recipes.isEmpty()) {
         label48:
         for (CustomMachineRecipes.CustomMachineRecipe recipe : recipes) {
            for (int i = 0; i < recipe.inputFluids.length; i++) {
               if (this.inputTanks[i].getTankType() != recipe.inputFluids[i].type || this.inputTanks[i].getPressure() != recipe.inputFluids[i].pressure) {
                  continue label48;
               }
            }

            for (int ix = 0; ix < recipe.inputItems.length; ix++) {
               if (recipe.inputItems[ix] != null && this.slots[ix + 4] == null || !recipe.inputItems[ix].matchesRecipe(this.slots[ix + 4], true)) {
                  continue label48;
               }
            }

            return recipe;
         }

         return null;
      } else {
         return null;
      }
   }

   public void pollution(CustomMachineRecipes.CustomMachineRecipe recipe) {
      if (recipe.pollutionAmount > 0.0F) {
         this.pollute(PollutionHandler.PollutionType.valueOf(recipe.pollutionType), recipe.pollutionAmount);
      } else if (recipe.pollutionAmount < 0.0F
         && PollutionHandler.getPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.valueOf(recipe.pollutionType))
            >= -recipe.pollutionAmount) {
         PollutionHandler.decrementPollution(
            this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.valueOf(recipe.pollutionType), -recipe.pollutionAmount
         );
      }
   }

   public void radiation(CustomMachineRecipes.CustomMachineRecipe recipe) {
      if (recipe.radiationAmount > 0.0F) {
         ChunkRadiationManager.proxy.incrementRad(this.worldObj, this.xCoord, this.yCoord, this.zCoord, recipe.radiationAmount);
      } else if (recipe.radiationAmount < 0.0F) {
         ChunkRadiationManager.proxy.decrementRad(this.worldObj, this.xCoord, this.yCoord, this.zCoord, -recipe.radiationAmount);
      }
   }

   protected void tryPullHeat(int x, int y, int z) {
      TileEntity con = this.worldObj.getTileEntity(x, y, z);
      if (con instanceof IHeatSource) {
         IHeatSource source = (IHeatSource)con;
         int diff = source.getHeatStored() - this.heat;
         if (diff == 0) {
            return;
         }

         if (diff > 0) {
            source.useUpHeat(diff);
            this.heat += diff;
            if (this.heat > this.maxHeat) {
               this.heat = this.maxHeat;
            }
         }
      }
   }

   public boolean hasRequiredQuantities(CustomMachineRecipes.CustomMachineRecipe recipe) {
      for (int i = 0; i < recipe.inputFluids.length; i++) {
         if (this.inputTanks[i].getFill() < recipe.inputFluids[i].fill) {
            return false;
         }
      }

      for (int ix = 0; ix < recipe.inputItems.length; ix++) {
         if (this.slots[ix + 4] != null && this.slots[ix + 4].stackSize < recipe.inputItems[ix].stacksize) {
            return false;
         }
      }

      return this.config.fluxMode && this.flux < recipe.flux ? false : this.config.maxHeat <= 0 || recipe.heat <= 0 || this.heat >= recipe.heat;
   }

   public boolean hasSpace(CustomMachineRecipes.CustomMachineRecipe recipe) {
      for (int i = 0; i < recipe.outputFluids.length; i++) {
         if (this.outputTanks[i].getTankType() == recipe.outputFluids[i].type
            && this.outputTanks[i].getFill() + recipe.outputFluids[i].fill > this.outputTanks[i].getMaxFill()) {
            return false;
         }
      }

      for (int ix = 0; ix < recipe.outputItems.length; ix++) {
         if (this.slots[ix + 16] != null
            && (
               this.slots[ix + 16].getItem() != recipe.outputItems[ix].key.getItem()
                  || this.slots[ix + 16].getItemDamage() != recipe.outputItems[ix].key.getItemDamage()
            )) {
            return false;
         }

         if (this.slots[ix + 16] != null && this.slots[16 + ix].stackSize + recipe.outputItems[ix].key.stackSize > this.slots[ix + 16].getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   public void useUpInput(CustomMachineRecipes.CustomMachineRecipe recipe) {
      for (int i = 0; i < recipe.inputFluids.length; i++) {
         this.inputTanks[i].setFill(this.inputTanks[i].getFill() - recipe.inputFluids[i].fill);
      }

      for (int i = 0; i < recipe.inputItems.length; i++) {
         this.decrStackSize(i + 4, recipe.inputItems[i].stacksize);
      }
   }

   public void processRecipe(CustomMachineRecipes.CustomMachineRecipe recipe) {
      for (int i = 0; i < recipe.outputFluids.length; i++) {
         if (this.outputTanks[i].getTankType() != recipe.outputFluids[i].type) {
            this.outputTanks[i].setTankType(recipe.outputFluids[i].type);
         }

         this.outputTanks[i].setFill(this.outputTanks[i].getFill() + recipe.outputFluids[i].fill);
      }

      for (int i = 0; i < recipe.outputItems.length; i++) {
         if (this.worldObj.rand.nextFloat() < recipe.outputItems[i].value) {
            if (this.slots[i + 16] == null) {
               this.slots[i + 16] = recipe.outputItems[i].key.copy();
            } else {
               this.slots[i + 16].stackSize = this.slots[i + 16].stackSize + recipe.outputItems[i].key.stackSize;
            }
         }
      }
   }

   public boolean checkStructure() {
      this.structureCheckDelay = 300;
      this.structureOK = false;
      if (this.config == null) {
         return false;
      } else {
         List<TilePort.PortDef> portList = new ArrayList<>();
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

         for (CustomMachineConfigJSON.MachineConfiguration.ComponentDefinition comp : this.config.components) {
            int x = this.xCoord - dir.offsetX * comp.x + rot.offsetX * comp.x;
            int y = this.yCoord + comp.y;
            int z = this.zCoord - dir.offsetZ * comp.z + rot.offsetZ * comp.z;
            if (dir == ForgeDirection.EAST || dir == ForgeDirection.WEST) {
               x = this.xCoord + dir.offsetZ * comp.z - rot.offsetZ * comp.z;
               z = this.zCoord + dir.offsetX * comp.x - rot.offsetX * comp.x;
            }

            Block b = this.worldObj.getBlock(x, y, z);
            if (b != comp.block) {
               return false;
            }

            int meta = this.worldObj.getBlockMetadata(x, y, z);
            if (!comp.allowedMetas.contains(meta)) {
               return false;
            }

            TileEntity tile = Compat.getTileStandard(this.worldObj, x, y, z);
            if (tile instanceof TileEntityProxyBase) {
               TileEntityProxyBase proxy = (TileEntityProxyBase)tile;
               proxy.cachedPosition = new BlockPos(this.xCoord, this.yCoord, this.zCoord);
               proxy.markDirty();
               portList.add(TilePort.PortDef.make(x, y, z, ForgeDirection.VALID_DIRECTIONS));
            }

            if (this.worldObj.getBlock(x, y, z) == ModBlocks.cm_flux) {
               for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
                  this.fluxPos.add(new DirPos(x + facing.offsetX, y + facing.offsetY, z + facing.offsetZ, facing));
               }
            } else if (this.worldObj.getBlock(x, y, z) == ModBlocks.cm_heat) {
               for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
                  this.heatPos.add(new DirPos(x + facing.offsetX, y + facing.offsetY, z + facing.offsetZ, facing));
               }
            }
         }

         portList.add(TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, ForgeDirection.VALID_DIRECTIONS));
         this.ports = portList.toArray(new TilePort.PortDef[0]);
         this.structureOK = true;
         return true;
      }
   }

   public void buildStructure() {
      if (this.config != null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

         for (CustomMachineConfigJSON.MachineConfiguration.ComponentDefinition comp : this.config.components) {
            int x = this.xCoord - dir.offsetX * comp.x + rot.offsetX * comp.x;
            int y = this.yCoord + comp.y;
            int z = this.zCoord - dir.offsetZ * comp.z + rot.offsetZ * comp.z;
            if (dir == ForgeDirection.EAST || dir == ForgeDirection.WEST) {
               x = this.xCoord + dir.offsetZ * comp.z - rot.offsetZ * comp.z;
               z = this.zCoord + dir.offsetX * comp.x - rot.offsetX * comp.x;
            }

            this.worldObj.setBlock(x, y, z, comp.block, (Integer)comp.allowedMetas.toArray()[0], 3);
         }
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      if (this.config == null) {
         return new int[0];
      } else if (this.config.itemInCount > 5) {
         return new int[]{4, 5, 6, 7, 8, 9, 16, 17, 18, 19, 20, 21};
      } else if (this.config.itemInCount > 4) {
         return new int[]{4, 5, 6, 7, 8, 16, 17, 18, 19, 20, 21};
      } else if (this.config.itemInCount > 3) {
         return new int[]{4, 5, 6, 7, 16, 17, 18, 19, 20, 21};
      } else if (this.config.itemInCount > 2) {
         return new int[]{4, 5, 6, 16, 17, 18, 19, 20, 21};
      } else if (this.config.itemInCount > 1) {
         return new int[]{4, 5, 16, 17, 18, 19, 20, 21};
      } else {
         return this.config.itemInCount > 0 ? new int[]{4, 16, 17, 18, 19, 20, 21} : new int[]{16, 17, 18, 19, 20, 21};
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return i >= 16 && i <= 21;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot >= 4 && slot <= 9) {
         int index = slot - 4;
         int filterSlot = slot + 6;
         return this.slots[filterSlot] == null ? true : this.matcher.isValidForFilter(this.slots[filterSlot], index, stack);
      } else {
         return false;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.machineType = nbt.getString("machineType");
      this.init();
      super.readFromNBT(nbt);
      if (this.config != null) {
         for (int i = 0; i < this.inputTanks.length; i++) {
            this.inputTanks[i].readFromNBT(nbt, "i" + i);
         }

         for (int i = 0; i < this.outputTanks.length; i++) {
            this.outputTanks[i].readFromNBT(nbt, "o" + i);
         }

         this.matcher.readFromNBT(nbt);
         int index = nbt.getInteger("cachedIndex");
         if (index != -1) {
            this.cachedRecipe = CustomMachineRecipes.recipes.get(this.config.recipeKey).get(index);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      if (this.machineType != null && this.config != null) {
         nbt.setString("machineType", this.machineType);
         super.writeToNBT(nbt);

         for (int i = 0; i < this.inputTanks.length; i++) {
            this.inputTanks[i].writeToNBT(nbt, "i" + i);
         }

         for (int i = 0; i < this.outputTanks.length; i++) {
            this.outputTanks[i].writeToNBT(nbt, "o" + i);
         }

         this.matcher.writeToNBT(nbt);
         if (this.cachedRecipe != null) {
            int index = CustomMachineRecipes.recipes.get(this.config.recipeKey).indexOf(this.cachedRecipe);
            nbt.setInteger("cachedIndex", index);
         } else {
            nbt.setInteger("cachedIndex", -1);
         }
      } else {
         super.writeToNBT(nbt);
      }
   }

   @Override
   public FluidTank[] getAllTanks() {
      FluidTank[] all = new FluidTank[this.inputTanks.length + this.outputTanks.length];

      for (int i = 0; i < this.inputTanks.length; i++) {
         all[i] = this.inputTanks[i];
      }

      for (int i = 0; i < this.outputTanks.length; i++) {
         all[this.inputTanks.length + i] = this.outputTanks[i];
      }

      return all;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      FluidTank[] all = new FluidTank[this.outputTanks.length + this.getSmokeTanks().length];

      for (int i = 0; i < this.outputTanks.length; i++) {
         all[i] = this.outputTanks[i];
      }

      for (int i = 0; i < this.getSmokeTanks().length; i++) {
         all[this.outputTanks.length + i] = this.getSmokeTanks()[i];
      }

      return all;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.inputTanks != null ? this.inputTanks : new FluidTank[0];
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return this.config == null ? null : new ContainerMachineCustom(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return this.config == null ? null : new GUIMachineCustom(player.inventory, this);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return this.config != null ? this.config.maxPower : 1L;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long transferPower(long power) {
      if (this.config != null && this.config.generatorMode) {
         return power;
      } else {
         this.setPower(this.getPower() + power);
         if (this.getPower() > this.getMaxPower()) {
            long overshoot = this.getPower() - this.getMaxPower();
            this.setPower(this.getMaxPower());
            return overshoot;
         } else {
            return 0L;
         }
      }
   }

   @Override
   public long getReceiverSpeed() {
      return this.config != null && !this.config.generatorMode ? this.getMaxPower() : 0L;
   }

   @Override
   public long getProviderSpeed() {
      return this.config != null && this.config.generatorMode ? this.getMaxPower() : 0L;
   }
}
