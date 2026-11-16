package com.hbm.tileentity.machine.fusion;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerFusionTorus;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIFusionTorus;
import com.hbm.inventory.recipes.FusionRecipe;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachineFusion;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.machine.albion.TileEntityCooledBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.KlystronNetworkProvider;
import com.hbm.uninos.networkproviders.PlasmaNetworkProvider;
import com.hbm.util.BobMathUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityFusionTorus
   extends TileEntityCooledBase
   implements IGUIProvider,
   IControlReceiver,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   public boolean didProcess = false;
   public FluidTank[] tanks;
   public ModuleMachineFusion fusionModule;
   protected GenNode[] klystronNodes;
   protected GenNode[] plasmaNodes;
   public boolean[] connections;
   public long klystronEnergy;
   public long plasmaEnergy;
   public double fuelConsumption;
   public float magnet;
   public float prevMagnet;
   public float magnetSpeed;
   public static final float MAGNET_ACCELERATION = 0.25F;
   private AudioWrapper audio;
   public int timeOffset = -1;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityFusionTorus() {
      super(3);
      this.klystronNodes = new GenNode[4];
      this.plasmaNodes = new GenNode[4];
      this.connections = new boolean[4];
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(Fluids.NONE, 4000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 4000);
      this.tanks[2] = new FluidTank(Fluids.NONE, 4000);
      this.tanks[3] = new FluidTank(Fluids.NONE, 4000);
      this.fusionModule = new ModuleMachineFusion(0, this, this.slots)
         .fluidInput(this.tanks[0], this.tanks[1], this.tanks[2])
         .fluidOutput(this.tanks[3])
         .itemOutput(2);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord + 0, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 4, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + 6, this.yCoord + 0, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + 6, this.yCoord + 4, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + 6, this.yCoord + 0, this.zCoord + 2, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + 6, this.yCoord + 4, this.zCoord + 2, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + 6, this.yCoord + 0, this.zCoord - 2, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + 6, this.yCoord + 4, this.zCoord - 2, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - 6, this.yCoord + 0, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - 6, this.yCoord + 4, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - 6, this.yCoord + 0, this.zCoord + 2, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - 6, this.yCoord + 4, this.zCoord + 2, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - 6, this.yCoord + 0, this.zCoord - 2, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - 6, this.yCoord + 4, this.zCoord - 2, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 0, this.zCoord + 6, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 4, this.zCoord + 6, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord + 0, this.zCoord + 6, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord + 4, this.zCoord + 6, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord + 0, this.zCoord + 6, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord + 4, this.zCoord + 6, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 0, this.zCoord - 6, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 4, this.zCoord - 6, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord + 0, this.zCoord - 6, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord + 4, this.zCoord - 6, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord + 0, this.zCoord - 6, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord + 4, this.zCoord - 6, Library.POS_Y)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.fusionTorus";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.checkTilt(TileEntityLoadedBase.TiltType.CONFIG, true);

         for (int i = 0; i < 4; i++) {
            if (this.klystronNodes[i] == null || this.klystronNodes[i].expired) {
               this.klystronNodes[i] = this.createNode(KlystronNetworkProvider.THE_PROVIDER, ForgeDirection.getOrientation(i + 2));
            }

            if (this.plasmaNodes[i] == null || this.plasmaNodes[i].expired) {
               this.plasmaNodes[i] = this.createNode(PlasmaNetworkProvider.THE_PROVIDER, ForgeDirection.getOrientation(i + 2));
            }

            if (this.klystronNodes[i].net != null) {
               this.klystronNodes[i].net.addReceiver(this);
            }

            if (this.plasmaNodes[i].net != null) {
               this.plasmaNodes[i].net.addProvider(this);
            }
         }

         this.temperature += 2.5F;
         if (this.temperature > 293.0F) {
            this.temperature = 293.0F;
         }

         if (this.temperature > 123.0F) {
            int cyclesTemp = (int)Math.ceil(Math.min(this.temperature - 123.0F, 7.5F) / 0.5F);
            int cyclesCool = this.coolantTanks[0].getFill();
            int cyclesHot = this.coolantTanks[1].getMaxFill() - this.coolantTanks[1].getFill();
            int cycles = BobMathUtil.min(cyclesTemp, cyclesCool, cyclesHot);
            this.coolantTanks[0].setFill(this.coolantTanks[0].getFill() - cycles);
            this.coolantTanks[1].setFill(this.coolantTanks[1].getFill() + cycles);
            this.temperature -= 0.5F * cycles;
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.getMaxPower());
         int receiverCount = 0;
         int collectors = 0;

         for (int i = 0; i < 4; i++) {
            this.connections[i] = false;
            if (this.klystronNodes[i] != null && this.klystronNodes[i].hasValidNet() && !this.klystronNodes[i].net.providerEntries.isEmpty()) {
               this.connections[i] = true;
            }

            if (!this.connections[i] && this.plasmaNodes[i] != null && this.plasmaNodes[i].hasValidNet() && !this.plasmaNodes[i].net.receiverEntries.isEmpty()) {
               this.connections[i] = true;
            }

            if (this.plasmaNodes[i] != null && this.plasmaNodes[i].hasValidNet() && !this.plasmaNodes[i].net.receiverEntries.isEmpty()) {
               for (Object thing : this.plasmaNodes[i].net.receiverEntries) {
                  if (!(thing instanceof TileEntityLoadedBase) || ((TileEntityLoadedBase)thing).isLoaded()) {
                     if (thing instanceof IFusionPowerReceiver && ((IFusionPowerReceiver)thing).receivesFusionPower()) {
                        receiverCount++;
                     }

                     if (thing instanceof TileEntityFusionCollector) {
                        collectors++;
                     }
                     break;
                  }
               }
            }
         }

         FusionRecipe recipe = (FusionRecipe)this.fusionModule.getRecipe();
         double powerFactor = getSpeedScaled(this.getMaxPower(), this.power);
         double fuel0Factor = recipe != null && recipe.inputFluid.length > 0 ? getSpeedScaled(this.tanks[0].getMaxFill(), this.tanks[0].getFill()) : 1.0;
         double fuel1Factor = recipe != null && recipe.inputFluid.length > 1 ? getSpeedScaled(this.tanks[1].getMaxFill(), this.tanks[1].getFill()) : 1.0;
         double fuel2Factor = recipe != null && recipe.inputFluid.length > 2 ? getSpeedScaled(this.tanks[2].getMaxFill(), this.tanks[2].getFill()) : 1.0;
         double factor = BobMathUtil.min(powerFactor, fuel0Factor, fuel1Factor, fuel2Factor);
         boolean ignition = recipe != null ? recipe.ignitionTemp <= this.klystronEnergy : true;
         float r = 0.0F;
         float g = 0.0F;
         float b = 0.0F;
         this.plasmaEnergy = 0L;
         this.fuelConsumption = 0.0;
         this.fusionModule.preUpdate(factor, collectors * 0.5);
         this.fusionModule.update(1.0, 1.0, !this.tilted && this.isCool() && ignition, this.slots[1]);
         this.didProcess = this.fusionModule.didProcess;
         if (this.fusionModule.markDirty) {
            this.markDirty();
         }

         if (this.didProcess && recipe != null) {
            this.plasmaEnergy = (long)Math.ceil(recipe.outputTemp * factor);
            this.fuelConsumption = factor;
            r = recipe.r;
            g = recipe.g;
            b = recipe.b;
            if (this.worldObj.getTotalWorldTime() % 20L == 15L) {
               SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "HIGH_ENERGY_PARTICLES", 200);
            }
         }

         double outputIntensity = getOuputIntensity(receiverCount);
         double outputFlux = recipe != null ? recipe.neutronFlux * factor : 0.0;
         if (this.plasmaEnergy > 0L) {
            for (int i = 0; i < 4; i++) {
               if (this.plasmaNodes[i] != null && this.plasmaNodes[i].hasValidNet() && !this.plasmaNodes[i].net.receiverEntries.isEmpty()) {
                  for (Object o : this.plasmaNodes[i].net.receiverEntries) {
                     if (o instanceof IFusionPowerReceiver) {
                        long powerReceived = (long)Math.ceil(this.plasmaEnergy * outputIntensity);
                        ((IFusionPowerReceiver)o).receiveFusionPower(powerReceived, outputFlux, r, g, b);
                     }
                  }
               }
            }
         }

         this.networkPackNT(150);
         this.klystronEnergy = 0L;
      } else {
         if (this.timeOffset == -1) {
            this.timeOffset = this.worldObj.rand.nextInt(30000);
         }

         double powerFactorx = getSpeedScaled(this.getMaxPower(), this.power);
         if (this.didProcess) {
            this.magnetSpeed += 0.25F;
         } else {
            this.magnetSpeed -= 0.25F;
         }

         this.magnetSpeed = MathHelper.clamp_float(this.magnetSpeed, 0.0F, 30.0F * (float)powerFactorx);
         this.prevMagnet = this.magnet;
         this.magnet = this.magnet + this.magnetSpeed;
         if (this.magnet >= 360.0F) {
            this.magnet -= 360.0F;
            this.prevMagnet -= 360.0F;
         }

         if (this.magnetSpeed > 0.0F && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 2.5, this.zCoord + 0.5) < 2500.0) {
            float speed = this.magnetSpeed / 30.0F;
            if (this.audio == null) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound(
                     "hbm:block.fusionReactorRunning", this.xCoord + 0.5F, this.yCoord + 2.5F, this.zCoord + 0.5F, this.getVolume(speed), 30.0F, speed, 20
                  );
               this.audio.startSound();
            } else {
               this.audio.updateVolume(this.getVolume(speed));
               this.audio.updatePitch(speed);
               this.audio.keepAlive();
            }
         } else if (this.audio != null) {
            if (this.audio.isPlaying()) {
               this.audio.stopSound();
            }

            this.audio = null;
         }
      }
   }

   public static double getOuputIntensity(int receiverCount) {
      if (receiverCount == 1) {
         return 1.0;
      } else if (receiverCount == 2) {
         return 0.625;
      } else {
         return receiverCount == 3 ? 0.5 : 0.4375;
      }
   }

   public GenNode createNode(INetworkProvider provider, ForgeDirection dir) {
      GenNode node = UniNodespace.getNode(this.worldObj, this.xCoord + dir.offsetX * 7, this.yCoord + 2, this.zCoord + dir.offsetZ * 7, provider);
      if (node != null) {
         return node;
      } else {
         node = new GenNode(provider, new BlockPos(this.xCoord + dir.offsetX * 7, this.yCoord + 2, this.zCoord + dir.offsetZ * 7))
            .setConnections(new DirPos(this.xCoord + dir.offsetX * 8, this.yCoord + 2, this.zCoord + dir.offsetZ * 8, dir));
         UniNodespace.createNode(this.worldObj, node);
         return node;
      }
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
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

      if (!this.worldObj.isRemote) {
         for (GenNode node : this.klystronNodes) {
            if (node != null) {
               UniNodespace.destroyNode(this.worldObj, node);
            }
         }

         for (GenNode nodex : this.plasmaNodes) {
            if (nodex != null) {
               UniNodespace.destroyNode(this.worldObj, nodex);
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.didProcess);
      buf.writeLong(this.klystronEnergy);
      buf.writeLong(this.plasmaEnergy);
      buf.writeDouble(this.fuelConsumption);
      this.fusionModule.serialize(buf);

      for (int i = 0; i < 4; i++) {
         this.tanks[i].serialize(buf);
      }

      for (int i = 0; i < 4; i++) {
         buf.writeBoolean(this.connections[i]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.didProcess = buf.readBoolean();
      this.klystronEnergy = buf.readLong();
      this.plasmaEnergy = buf.readLong();
      this.fuelConsumption = buf.readDouble();
      this.fusionModule.deserialize(buf);

      for (int i = 0; i < 4; i++) {
         this.tanks[i].deserialize(buf);
      }

      for (int i = 0; i < 4; i++) {
         this.connections[i] = buf.readBoolean();
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 4; i++) {
         this.tanks[i].readFromNBT(nbt, "ft" + i);
      }

      this.power = nbt.getLong("power");
      this.fusionModule.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 4; i++) {
         this.tanks[i].writeToNBT(nbt, "ft" + i);
      }

      nbt.setLong("power", this.power);
      this.fusionModule.writeToNBT(nbt);
   }

   @Override
   public long getMaxPower() {
      return 10000000L;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.coolantTanks[1], this.tanks[3]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.coolantTanks[0], this.tanks[0], this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.coolantTanks[0], this.coolantTanks[1], this.tanks[0], this.tanks[1], this.tanks[2], this.tanks[3]};
   }

   public static double getSpeedScaled(double max, double level) {
      if (max == 0.0) {
         return 0.0;
      } else {
         return level >= max * 0.5 ? 1.0 : level / max * 2.0;
      }
   }

   @Override
   public int getFloorCount() {
      return 36;
   }

   @Override
   public BlockPos getFloorPosFromIndex(int index) {
      return new BlockPos(this.xCoord - 5 + index / 6 * 2, this.yCoord - 1, this.zCoord - 5 + index % 6 * 2);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 0 ? true : slot == 1 && stack.getItem() == ModItems.blueprints;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 2;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{2};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 8, this.yCoord, this.zCoord - 8, this.xCoord + 9, this.yCoord + 5, this.zCoord + 9);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerFusionTorus(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIFusionTorus(player.inventory, this);
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 1024.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("index") && data.hasKey("selection")) {
         int index = data.getInteger("index");
         String selection = data.getString("selection");
         if (index == 0) {
            this.fusionModule.setRecipe(selection, false);
            this.markChanged();
         }
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_fusion_torus";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[0].getTankType().getUnlocalizedName(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[1].getTankType().getUnlocalizedName(),
         this.tanks[2].getFill(),
         this.tanks[2].getMaxFill(),
         this.tanks[2].getTankType().getUnlocalizedName(),
         this.tanks[3].getFill(),
         this.tanks[3].getMaxFill(),
         this.tanks[3].getTankType().getUnlocalizedName()
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoolant(Context context, Arguments args) {
      return new Object[]{this.coolantTanks[0].getFill(), this.coolantTanks[0].getMaxFill(), this.coolantTanks[1].getFill(), this.coolantTanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getKlystronEnergy(Context context, Arguments args) {
      return new Object[]{this.klystronEnergy};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPlasmaEnergy(Context context, Arguments args) {
      return new Object[]{this.plasmaEnergy};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFuelConsumption(Context context, Arguments args) {
      return new Object[]{this.fuelConsumption};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getRecipeProgress(Context context, Arguments args) {
      return new Object[]{this.fusionModule.progress, this.fusionModule.bonus};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.getPower(),
         this.getMaxPower(),
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[0].getTankType().getUnlocalizedName(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[1].getTankType().getUnlocalizedName(),
         this.tanks[2].getFill(),
         this.tanks[2].getMaxFill(),
         this.tanks[2].getTankType().getUnlocalizedName(),
         this.tanks[3].getFill(),
         this.tanks[3].getMaxFill(),
         this.tanks[3].getTankType().getUnlocalizedName(),
         this.coolantTanks[0].getFill(),
         this.coolantTanks[0].getMaxFill(),
         this.coolantTanks[1].getFill(),
         this.coolantTanks[1].getMaxFill(),
         this.klystronEnergy,
         this.plasmaEnergy,
         this.fuelConsumption,
         this.fusionModule.progress,
         this.fusionModule.bonus
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{
         "getEnergyInfo", "getFluid", "getCoolant", "getKlystronEnergy", "getPlasmaEnergy", "getFuelConsumption", "getRecipeProgress", "getInfo"
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getFluid":
            return this.getFluid(context, args);
         case "getCoolant":
            return this.getCoolant(context, args);
         case "getKlystronEnergy":
            return this.getKlystronEnergy(context, args);
         case "getPlasmaEnergy":
            return this.getPlasmaEnergy(context, args);
         case "getFuelConsumption":
            return this.getFuelConsumption(context, args);
         case "getRecipeProgress":
            return this.getRecipeProgress(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:plasma", "VAL:consumption", "VAL:progress", "VAL:recipe", "VAL:active", "VAL:temp", "FUN:setrecipe!name"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:plasma".equals(name)) {
         return "" + this.plasmaEnergy;
      } else if ("VAL:consumption".equals(name)) {
         return "" + (int)(this.fuelConsumption * 100.0);
      } else if ("VAL:progress".equals(name)) {
         return "" + (int)Math.round(this.fusionModule.progress * 100.0);
      } else if ("VAL:recipe".equals(name)) {
         return this.fusionModule.getRecipeName();
      } else if ("VAL:active".equals(name)) {
         return "" + (this.didProcess ? 1 : 0);
      } else {
         return "VAL:temp".equals(name) ? "" + (int)this.temperature : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setrecipe".equals(name) && params.length == 1) {
         this.fusionModule.setRecipe(params[0], false);
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}
