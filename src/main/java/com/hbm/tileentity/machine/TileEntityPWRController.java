package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.NotableComments;
import com.hbm.inventory.container.ContainerPWR;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_PWRModerator;
import com.hbm.inventory.gui.GUIPWR;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPWRFuel;
import com.hbm.items.machine.ItemPWRPrinter;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
@NotableComments
public class TileEntityPWRController
   extends TileEntityMachineBase
   implements IGUIProvider,
   IControlReceiver,
   SimpleComponent,
   IFluidStandardTransceiverMK2,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   public FluidTank[] tanks;
   public long coreHeat;
   public static final long coreHeatCapacityBase = 10000000L;
   public long coreHeatCapacity = 10000000L;
   public long hullHeat;
   public static final long hullHeatCapacityBase = 10000000L;
   public double flux;
   public double rodLevel = 100.0;
   public double rodTarget = 100.0;
   public int typeLoaded;
   public int amountLoaded;
   public double progress;
   public double processTime;
   public int rodCount;
   public int connections;
   public int connectionsControlled;
   public int heatexCount;
   public int heatsinkCount;
   public int channelCount;
   public int sourceCount;
   public int unloadDelay = 0;
   public boolean assembled;
   private AudioWrapper audio;
   public TilePort.PortDef[] ports = new TilePort.PortDef[0];
   protected List<BlockPos> rods = new ArrayList<>();
   public boolean isPrinting;
   public static final String[] ROR = new String[]{
      "VAL:rods", "VAL:coreheat", "VAL:hullheat", "VAL:coldbuf", "VAL:hotbuf", "VAL:flux", "VAL:depletion", "FUN:setrods!percent", "FUN:jettison"
   };

   public TileEntityPWRController() {
      super(3);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.COOLANT, 128000);
      this.tanks[1] = new FluidTank(Fluids.COOLANT_HOT, 128000);
   }

   public void setup(HashMap<BlockPos, Block> partMap, HashMap<BlockPos, Block> rodMap) {
      this.rodCount = 0;
      this.connections = 0;
      this.connectionsControlled = 0;
      this.heatexCount = 0;
      this.channelCount = 0;
      this.heatsinkCount = 0;
      this.sourceCount = 0;
      this.rods.clear();
      List<TilePort.PortDef> portList = new ArrayList<>();
      int connectionsDouble = 0;
      int connectionsControlledDouble = 0;

      for (Entry<BlockPos, Block> entry : partMap.entrySet()) {
         Block block = entry.getValue();
         if (block == ModBlocks.pwr_fuel) {
            this.rodCount++;
         }

         if (block == ModBlocks.pwr_heatex) {
            this.heatexCount++;
         }

         if (block == ModBlocks.pwr_channel) {
            this.channelCount++;
         }

         if (block == ModBlocks.pwr_heatsink) {
            this.heatsinkCount++;
         }

         if (block == ModBlocks.pwr_neutron_source) {
            this.sourceCount++;
         }

         if (block == ModBlocks.pwr_port) {
            portList.add(TilePort.PortDef.make(entry.getKey().getX(), entry.getKey().getY(), entry.getKey().getZ(), ForgeDirection.VALID_DIRECTIONS));
         }
      }

      for (Entry<BlockPos, Block> entry : rodMap.entrySet()) {
         BlockPos fuelPos = entry.getKey();
         this.rods.add(fuelPos);

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            boolean controlled = false;

            for (int i = 1; i < 16; i++) {
               BlockPos checkPos = fuelPos.offset(dir, i);
               Block atPos = partMap.get(checkPos);
               if (atPos == null || atPos == ModBlocks.pwr_casing) {
                  break;
               }

               if (atPos == ModBlocks.pwr_control) {
                  controlled = true;
               }

               if (atPos == ModBlocks.pwr_fuel) {
                  if (controlled) {
                     connectionsControlledDouble++;
                  } else {
                     connectionsDouble++;
                  }
                  break;
               }

               if (atPos == ModBlocks.pwr_reflector) {
                  if (controlled) {
                     connectionsControlledDouble += 2;
                  } else {
                     connectionsDouble += 2;
                  }
                  break;
               }
            }
         }
      }

      this.ports = portList.toArray(new TilePort.PortDef[0]);
      this.connections = connectionsDouble / 2;
      this.connectionsControlled = connectionsControlledDouble / 2;
      this.heatsinkCount = Math.min(this.heatsinkCount, 80);
      this.coreHeatCapacity = 10000000L + this.heatsinkCount * (10000000L / 20L);
   }

   @Override
   public String getName() {
      return "container.pwrController";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.amountLoaded <= 0) {
            this.tanks[0].setType(2, this.slots);
         }

         this.setupTanks();
         if (this.unloadDelay > 0) {
            this.unloadDelay--;
         }

         int chunkX = this.xCoord >> 4;
         int chunkZ = this.zCoord >> 4;
         if (!this.worldObj.getChunkProvider().chunkExists(chunkX, chunkZ)
            || !this.worldObj.getChunkProvider().chunkExists(chunkX + 2, chunkZ + 2)
            || !this.worldObj.getChunkProvider().chunkExists(chunkX + 2, chunkZ - 2)
            || !this.worldObj.getChunkProvider().chunkExists(chunkX - 2, chunkZ + 2)
            || !this.worldObj.getChunkProvider().chunkExists(chunkX - 2, chunkZ - 2)) {
            this.unloadDelay = 60;
         }

         if (this.assembled) {
            this.setupAllPorts(this.ports);
            this.updatePortFIFO();
            if (this.unloadDelay > 0) {
               this.hullHeat = 0L;
               this.coreHeat = 0L;
            } else {
               if ((this.typeLoaded == -1 || this.amountLoaded <= 0) && this.slots[0] != null && this.slots[0].getItem() == ModItems.pwr_fuel) {
                  this.typeLoaded = this.slots[0].getItemDamage();
                  this.amountLoaded++;
                  this.decrStackSize(0, 1);
                  this.markChanged();
               } else if (this.slots[0] != null
                  && this.slots[0].getItem() == ModItems.pwr_fuel
                  && this.slots[0].getItemDamage() == this.typeLoaded
                  && this.amountLoaded < this.rodCount) {
                  this.amountLoaded++;
                  this.decrStackSize(0, 1);
                  this.markChanged();
               }

               double diff = this.rodLevel - this.rodTarget;
               if (diff < 1.0 && diff > -1.0) {
                  this.rodLevel = this.rodTarget;
               }

               if (this.rodTarget > this.rodLevel) {
                  this.rodLevel++;
               }

               if (this.rodTarget < this.rodLevel) {
                  this.rodLevel--;
               }

               double multiplier = 1.0;
               if (this.tanks[0].getTankType().hasTrait(FT_PWRModerator.class)) {
                  multiplier = this.tanks[0].getTankType().getTrait(FT_PWRModerator.class).getMultiplier();
               }

               int newFlux = this.sourceCount * 20;
               if (this.typeLoaded != -1 && this.amountLoaded > 0) {
                  ItemPWRFuel.EnumPWRFuel fuel = EnumUtil.grabEnumSafely(ItemPWRFuel.EnumPWRFuel.class, this.typeLoaded);
                  double usedRods = this.getTotalProcessMultiplier();
                  double fluxPerRod = this.flux / this.rodCount;
                  double outputPerRod = fuel.function.effonix(fluxPerRod);
                  double totalOutput = outputPerRod * this.amountLoaded * usedRods;
                  double totalHeatOutput = totalOutput * fuel.heatEmission;
                  if (this.tanks[0].getFill() > 0) {
                     totalHeatOutput *= multiplier;
                  }

                  this.coreHeat = (long)(this.coreHeat + totalHeatOutput);
                  newFlux = (int)(newFlux + totalOutput);
                  this.processTime = (int)fuel.yield;
                  this.progress += totalOutput;
                  if (this.progress >= this.processTime) {
                     this.progress = this.progress - this.processTime;
                     if (this.slots[1] == null) {
                        this.slots[1] = new ItemStack(ModItems.pwr_fuel_hot, 1, this.typeLoaded);
                     } else if (this.slots[1].getItem() == ModItems.pwr_fuel_hot
                        && this.slots[1].getItemDamage() == this.typeLoaded
                        && this.slots[1].stackSize < this.slots[1].getMaxStackSize()) {
                        this.slots[1].stackSize++;
                     }

                     this.amountLoaded--;
                     this.markChanged();
                  }

                  if (this.worldObj.getTotalWorldTime() % 100L == 0L) {
                     SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "NEUTRON_EMISSION", 200);
                  }
               }

               if (this.amountLoaded <= 0) {
                  this.typeLoaded = -1;
               }

               if (this.amountLoaded > this.rodCount) {
                  this.amountLoaded = this.rodCount;
               }

               double coreCoolingApproachNum = this.getXOverE(this.heatexCount * 5.0 / this.getRodCountForCoolant(), 2.0) / 2.0;
               long averageCoreHeat = (this.coreHeat + this.hullHeat) / 2L;
               this.coreHeat = (long)(this.coreHeat - (this.coreHeat - averageCoreHeat) * coreCoolingApproachNum);
               this.hullHeat = (long)(this.hullHeat - (this.hullHeat - averageCoreHeat) * coreCoolingApproachNum);
               this.updateCoolant();
               this.coreHeat = (long)(this.coreHeat * 0.999);
               this.hullHeat = (long)(this.hullHeat * 0.999);
               this.flux = newFlux;
               if (this.tanks[0].getFill() > 0) {
                  this.flux *= multiplier;
               }

               if (this.coreHeat > this.coreHeatCapacity) {
                  this.meltDown();
               }
            }
         } else {
            this.destroyAllPorts();
         }

         this.networkPackNT(150);
      } else if (this.amountLoaded > 0) {
         if (this.audio == null) {
            this.audio = this.createAudioLoop();
            this.audio.startSound();
         } else if (!this.audio.isPlaying()) {
            this.audio = this.rebootAudio(this.audio);
         }

         this.audio.updateVolume(this.getVolume(1.0F));
         this.audio.keepAlive();
      } else if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   protected void meltDown() {
      this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
      double x = 0.0;
      double y = 0.0;
      double z = 0.0;

      for (BlockPos pos : this.rods) {
         Block b = this.worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ());
         b.breakBlock(this.worldObj, pos.getX(), pos.getY(), pos.getZ(), b, this.worldObj.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ()));
         this.worldObj.setBlock(pos.getX(), pos.getY(), pos.getZ(), ModBlocks.corium_block, 5, 3);
         x += pos.getX() + 0.5;
         y += pos.getY() + 0.5;
         z += pos.getZ() + 0.5;
      }

      x /= this.rods.size();
      y /= this.rods.size();
      z /= this.rods.size();
      this.worldObj.newExplosion(null, x, y, z, 15.0F, true, true);
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.reactorLoop", this.xCoord, this.yCoord, this.zCoord, 1.0F, 10.0F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   protected void updateCoolant() {
      FT_Heatable trait = this.tanks[0].getTankType().getTrait(FT_Heatable.class);
      if (trait != null && !(trait.getEfficiency(FT_Heatable.HeatingType.PWR) <= 0.0)) {
         double coolingEff = (double)this.channelCount / this.getRodCountForCoolant() * 0.1;
         if (coolingEff > 1.0) {
            coolingEff = 1.0;
         }

         int heatToUse = (int)Math.min(
            Math.min(this.hullHeat, (long)(this.hullHeat * coolingEff * trait.getEfficiency(FT_Heatable.HeatingType.PWR))), 2000000000L
         );
         FT_Heatable.HeatingStep step = trait.getFirstStep();
         int coolCycles = this.tanks[0].getFill() / step.amountReq;
         int hotCycles = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / step.amountProduced;
         int heatCycles = heatToUse / step.heatReq;
         int cycles = Math.min(coolCycles, Math.min(hotCycles, heatCycles));
         this.hullHeat = this.hullHeat - step.heatReq * cycles;
         this.tanks[0].setFill(this.tanks[0].getFill() - step.amountReq * cycles);
         this.tanks[1].setFill(this.tanks[1].getFill() + step.amountProduced * cycles);
      }
   }

   protected int getRodCountForCoolant() {
      return this.rodCount + (int)Math.ceil(this.heatsinkCount / 4.0);
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.isPrinting);
      if (this.isPrinting) {
         ItemPWRPrinter.serialize(this.worldObj, buf);
         this.isPrinting = false;
      } else {
         super.serialize(buf);
         buf.writeInt(this.rodCount);
         buf.writeLong(this.coreHeat);
         buf.writeLong(this.hullHeat);
         buf.writeDouble(this.flux);
         buf.writeDouble(this.processTime);
         buf.writeDouble(this.progress);
         buf.writeInt(this.typeLoaded);
         buf.writeInt(this.amountLoaded);
         buf.writeDouble(this.rodLevel);
         buf.writeDouble(this.rodTarget);
         buf.writeLong(this.coreHeatCapacity);
         this.tanks[0].serialize(buf);
         this.tanks[1].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      if (buf.readBoolean()) {
         ItemPWRPrinter.deserialize(this.worldObj, buf);
      } else {
         super.deserialize(buf);
         this.rodCount = buf.readInt();
         this.coreHeat = buf.readLong();
         this.hullHeat = buf.readLong();
         this.flux = buf.readDouble();
         this.processTime = buf.readDouble();
         this.progress = buf.readDouble();
         this.typeLoaded = buf.readInt();
         this.amountLoaded = buf.readInt();
         this.rodLevel = buf.readDouble();
         this.rodTarget = buf.readDouble();
         this.coreHeatCapacity = buf.readLong();
         this.tanks[0].deserialize(buf);
         this.tanks[1].deserialize(buf);
      }
   }

   protected void setupTanks() {
      FT_Heatable trait = this.tanks[0].getTankType().getTrait(FT_Heatable.class);
      if (trait != null && !(trait.getEfficiency(FT_Heatable.HeatingType.PWR) <= 0.0)) {
         this.tanks[1].setTankType(trait.getFirstStep().typeProduced);
      } else {
         this.tanks[0].setTankType(Fluids.NONE);
         this.tanks[1].setTankType(Fluids.NONE);
      }
   }

   public double getTotalProcessMultiplier() {
      double totalConnections = this.connections + this.connectionsControlled * (1.0 - this.rodLevel / 100.0);
      return this.connectinFunc(totalConnections);
   }

   public double connectinFunc(double connections) {
      return connections / 10.0 * (1.0 - this.getXOverE(connections, 300.0)) + connections / 150.0 * this.getXOverE(connections, 300.0);
   }

   public double getXOverE(double x, double d) {
      return 1.0 - Math.pow(Math.E, -x / d);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 0 ? stack.getItem() == ModItems.pwr_fuel : false;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1};
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot == 1;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
      this.assembled = nbt.getBoolean("assembled");
      this.coreHeat = Math.max((long)nbt.getInteger("coreHeat"), nbt.getLong("coreHeatL"));
      this.hullHeat = Math.max((long)nbt.getInteger("hullHeat"), nbt.getLong("hullHeatL"));
      this.flux = nbt.getDouble("flux");
      this.rodLevel = nbt.getDouble("rodLevel");
      this.rodTarget = nbt.getDouble("rodTarget");
      this.typeLoaded = nbt.getInteger("typeLoaded");
      this.amountLoaded = nbt.getInteger("amountLoaded");
      this.progress = nbt.getDouble("progress");
      this.processTime = nbt.getDouble("processTime");
      this.coreHeatCapacity = Math.max((long)nbt.getInteger("coreHeatCapacity"), nbt.getLong("coreHeatCapacityL"));
      if (this.coreHeatCapacity < 10000000L) {
         this.coreHeatCapacity = 10000000L;
      }

      this.rodCount = nbt.getInteger("rodCount");
      this.connections = nbt.getInteger("connections");
      this.connectionsControlled = nbt.getInteger("connectionsControlled");
      this.heatexCount = nbt.getInteger("heatexCount");
      this.channelCount = nbt.getInteger("channelCount");
      this.sourceCount = nbt.getInteger("sourceCount");
      this.heatsinkCount = nbt.getInteger("heatsinkCount");
      int portCount = nbt.getInteger("portCount");
      this.ports = new TilePort.PortDef[portCount];

      for (int i = 0; i < portCount; i++) {
         int[] port = nbt.getIntArray("p" + i);
         this.ports[i] = TilePort.PortDef.make(port[0], port[1], port[2], ForgeDirection.VALID_DIRECTIONS);
      }

      this.rods.clear();
      int rodCount = nbt.getInteger("rodCount");

      for (int i = 0; i < rodCount; i++) {
         if (nbt.hasKey("r" + i)) {
            int[] port = nbt.getIntArray("r" + i);
            this.rods.add(new BlockPos(port[0], port[1], port[2]));
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
      nbt.setBoolean("assembled", this.assembled);
      nbt.setLong("coreHeatL", this.coreHeat);
      nbt.setLong("hullHeatL", this.hullHeat);
      nbt.setDouble("flux", this.flux);
      nbt.setDouble("rodLevel", this.rodLevel);
      nbt.setDouble("rodTarget", this.rodTarget);
      nbt.setInteger("typeLoaded", this.typeLoaded);
      nbt.setInteger("amountLoaded", this.amountLoaded);
      nbt.setDouble("progress", this.progress);
      nbt.setDouble("processTime", this.processTime);
      nbt.setLong("coreHeatCapacityL", this.coreHeatCapacity);
      nbt.setInteger("rodCount", this.rodCount);
      nbt.setInteger("connections", this.connections);
      nbt.setInteger("connectionsControlled", this.connectionsControlled);
      nbt.setInteger("heatexCount", this.heatexCount);
      nbt.setInteger("channelCount", this.channelCount);
      nbt.setInteger("sourceCount", this.sourceCount);
      nbt.setInteger("heatsinkCount", this.heatsinkCount);
      nbt.setInteger("portCount", this.ports.length);

      for (int i = 0; i < this.ports.length; i++) {
         TilePort.PortDef port = this.ports[i];
         nbt.setIntArray("p" + i, new int[]{port.portPositions[0].getX(), port.portPositions[0].getY(), port.portPositions[0].getZ()});
      }

      nbt.setInteger("rodCount", this.rods.size());

      for (int i = 0; i < this.rods.size(); i++) {
         BlockPos pos = this.rods.get(i);
         nbt.setIntArray("r" + i, new int[]{pos.getX(), pos.getY(), pos.getZ()});
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("control")) {
         this.rodTarget = MathHelper.clamp_int(data.getInteger("control"), 0, 100);
         this.markChanged();
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_pwr_control";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeat(Context context, Arguments args) {
      return new Object[]{this.coreHeat, this.hullHeat, this.coreHeatCapacity, 10000000L};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFlux(Context context, Arguments args) {
      return new Object[]{this.flux};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLevel(Context context, Arguments args) {
      return new Object[]{this.rodTarget, this.rodLevel};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoolantInfo(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFuelInfo(Context context, Arguments args) {
      return new Object[]{this.amountLoaded, this.progress, this.processTime};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.coreHeat,
         this.hullHeat,
         this.coreHeatCapacity,
         10000000L,
         this.flux,
         this.rodTarget,
         this.rodLevel,
         this.amountLoaded,
         this.progress,
         this.processTime,
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill()
      };
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setLevel(Context context, Arguments args) {
      this.rodTarget = MathHelper.clamp_double(args.checkDouble(0), 0.0, 100.0);
      this.markChanged();
      return new Object[]{true};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPWR(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPWR(player.inventory, this);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public String[] getFunctionInfo() {
      return ROR;
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:rods".equals(name)) {
         return "" + (int)(100.0 - this.rodLevel);
      } else if ("VAL:coreheat".equals(name)) {
         return "" + this.coreHeat;
      } else if ("VAL:hullheat".equals(name)) {
         return "" + this.hullHeat;
      } else if ("VAL:coldbuf".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:hotbuf".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else if ("VAL:flux".equals(name)) {
         return "" + (int)this.flux;
      } else {
         return "VAL:depletion".equals(name) ? "" + (int)(this.progress * 100.0 / this.processTime) : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setrods".equals(name) && params.length > 0) {
         int percent = IRORInteractive.parseInt(params[0], 0, 100);
         this.rodTarget = 100 - percent;
         this.markChanged();
         return null;
      } else if ("FUN:jettison".equals(name)) {
         this.typeLoaded = -1;
         this.amountLoaded = 0;
         this.progress = 0.0;
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}
