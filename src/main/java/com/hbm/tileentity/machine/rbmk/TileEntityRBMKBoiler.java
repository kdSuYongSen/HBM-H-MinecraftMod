package com.hbm.tileentity.machine.rbmk;

import api.hbm.fluidmk2.FluidNode;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerRBMKGeneric;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIRBMKBoiler;
import com.hbm.main.MainRegistry;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.TilePort;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRBMKBoiler
   extends TileEntityRBMKSlottedBase
   implements IControlReceiver,
   IFluidStandardTransceiverMK2,
   SimpleComponent,
   IInfoProviderEC,
   IRORValueProvider,
   CompatHandler.OCComponent {
   public FluidTank feed = new FluidTank(Fluids.WATER, 10000);
   public FluidTank steam = new FluidTank(Fluids.STEAM, 1000000);
   protected int consumption;
   protected int output;
   protected int ventDelay;
   protected ModulePortManFluidAdaptive ports = new ModulePortManFluidAdaptive(this).setInputTanks(this.feed).setOutputTanks(this.steam);

   public TileEntityRBMKBoiler() {
      super(0);
   }

   @Override
   public String getName() {
      return "container.rbmkBoiler";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.ports
            .update(
               this.worldObj.getBlock(this.xCoord, this.yCoord - 2, this.zCoord) == ModBlocks.rbmk_loader
                  ? this.getPortsClassicLoader()
                  : (
                     this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord) == ModBlocks.rbmk_loader
                        ? this.getPortsCloseLoader()
                        : this.getPortsNoLoader()
                  )
            );
         this.consumption = 0;
         this.output = 0;
         if (this.ventDelay > 0) {
            this.ventDelay--;
         }

         double heatCap = getHeatFromSteam(this.steam.getTankType());
         double heatProvided = this.heat - heatCap;
         if (heatProvided > 0.0) {
            double HEAT_PER_MB_WATER = RBMKDials.getBoilerHeatConsumption(this.worldObj);
            double steamFactor = getFactorFromSteam(this.steam.getTankType());
            int waterUsed;
            int steamProduced;
            if (this.steam.getTankType() == Fluids.ULTRAHOTSTEAM) {
               steamProduced = (int)Math.floor(heatProvided / HEAT_PER_MB_WATER * 100.0 / steamFactor);
               waterUsed = (int)Math.floor(steamProduced / 100.0 * steamFactor);
               if (this.feed.getFill() < waterUsed) {
                  steamProduced = (int)Math.floor(this.feed.getFill() * 100.0 / steamFactor);
                  waterUsed = (int)Math.floor(steamProduced / 100.0 * steamFactor);
               }
            } else {
               int waterUsedx = (int)Math.floor(heatProvided / HEAT_PER_MB_WATER);
               waterUsed = Math.min(waterUsedx, this.feed.getFill());
               steamProduced = (int)Math.floor(waterUsed * 100.0 / steamFactor);
            }

            this.consumption = waterUsed;
            this.output = steamProduced;
            this.feed.setFill(this.feed.getFill() - waterUsed);
            this.steam.setFill(this.steam.getFill() + steamProduced);
            if (this.steam.getFill() > this.steam.getMaxFill()) {
               this.steam.setFill(this.steam.getMaxFill());
               if (this.ventDelay <= 0) {
                  NBTTagCompound data = new NBTTagCompound();
                  data.setString("type", "rbmksteam");
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(
                        data,
                        this.xCoord + 0.25 + this.worldObj.rand.nextInt(2) * 0.5,
                        this.yCoord + RBMKDials.getColumnHeight(this.worldObj),
                        this.zCoord + 0.25 + this.worldObj.rand.nextInt(2) * 0.5
                     ),
                     new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 100.0)
                  );
                  MainRegistry.proxy.effectNT(data);
                  this.ventDelay = 20 + this.worldObj.rand.nextInt(10);
                  this.worldObj
                     .playSoundEffect(
                        this.xCoord,
                        this.yCoord + RBMKDials.getColumnHeight(this.worldObj),
                        this.zCoord,
                        "hbm:block.steamEngineOperate",
                        2.0F,
                        1.0F + this.worldObj.rand.nextFloat() * 0.25F
                     );
               }
            }

            this.heat -= waterUsed * HEAT_PER_MB_WATER;
         }
      }

      super.updateEntity();
   }

   public static double getHeatFromSteam(FluidType type) {
      if (type == Fluids.STEAM) {
         return 100.0;
      } else if (type == Fluids.HOTSTEAM) {
         return 300.0;
      } else if (type == Fluids.SUPERHOTSTEAM) {
         return 450.0;
      } else {
         return type == Fluids.ULTRAHOTSTEAM ? 600.0 : 0.0;
      }
   }

   public static double getFactorFromSteam(FluidType type) {
      if (type == Fluids.STEAM) {
         return 1.0;
      } else if (type == Fluids.HOTSTEAM) {
         return 10.0;
      } else if (type == Fluids.SUPERHOTSTEAM) {
         return 100.0;
      } else {
         return type == Fluids.ULTRAHOTSTEAM ? 1000.0 : 0.0;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.feed.readFromNBT(nbt, "feed");
      this.steam.readFromNBT(nbt, "steam");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.feed.writeToNBT(nbt, "feed");
      this.steam.writeToNBT(nbt, "steam");
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.steam.serialize(buf);
      this.feed.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.steam.deserialize(buf);
      this.feed.deserialize(buf);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("compression")) {
         this.cyceCompressor();
      }
   }

   public void cyceCompressor() {
      if (!(this.heat > 50.0) || this.feed.getFill() <= 0) {
         FluidType type = this.steam.getTankType();
         if (type == Fluids.STEAM) {
            this.steam.setTankType(Fluids.HOTSTEAM);
            this.steam.setFill(this.steam.getFill() / 10);
         }

         if (type == Fluids.HOTSTEAM) {
            this.steam.setTankType(Fluids.SUPERHOTSTEAM);
            this.steam.setFill(this.steam.getFill() / 10);
         }

         if (type == Fluids.SUPERHOTSTEAM) {
            this.steam.setTankType(Fluids.ULTRAHOTSTEAM);
            this.steam.setFill(this.steam.getFill() / 10);
         }

         if (type == Fluids.ULTRAHOTSTEAM) {
            this.steam.setTankType(Fluids.STEAM);
            this.steam.setFill(Math.min(this.steam.getFill() * 1000, this.steam.getMaxFill()));
         }

         this.markDirty();
      }
   }

   @Override
   public void onMelt(int reduce) {
      int count = 1 + this.worldObj.rand.nextInt(2);

      for (int i = 0; i < count; i++) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.BLANK);
      }

      if (RBMKDials.getOverpressure(this.worldObj) && this.ports.outPorts != null) {
         for (TilePort port : this.ports.outPorts) {
            if (port != null) {
               for (DirPos con : port.connections) {
                  FluidNode node = (FluidNode)UniNodespace.getNode(
                     this.worldObj, con.getX(), con.getY(), con.getZ(), this.steam.getTankType().getNetworkProvider()
                  );
                  if (node != null && node.hasValidNet()) {
                     pipes.add(node.net);
                  }
               }
            }
         }
      }

      super.onMelt(reduce);
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.BOILER;
   }

   @Override
   public NBTTagCompound getNBTForConsole() {
      NBTTagCompound data = new NBTTagCompound();
      data.setInteger("water", this.feed.getFill());
      data.setInteger("maxWater", this.feed.getMaxFill());
      data.setInteger("steam", this.steam.getFill());
      data.setInteger("maxSteam", this.steam.getMaxFill());
      data.setShort("type", (short)this.steam.getTankType().getID());
      return data;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.feed, this.steam};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.steam};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.feed};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_boiler";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeat(Context context, Arguments args) {
      return new Object[]{this.heat};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSteam(Context context, Arguments args) {
      return new Object[]{this.steam.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSteamMax(Context context, Arguments args) {
      return new Object[]{this.steam.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getWater(Context context, Arguments args) {
      return new Object[]{this.feed.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getWaterMax(Context context, Arguments args) {
      return new Object[]{this.feed.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoordinates(Context context, Arguments args) {
      return new Object[]{this.xCoord, this.yCoord, this.zCoord};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      int type_1 = (Integer)CompatHandler.steamTypeToInt(this.steam.getTankType())[0];
      return new Object[]{
         this.heat, this.steam.getFill(), this.steam.getMaxFill(), this.feed.getFill(), this.feed.getMaxFill(), type_1, this.xCoord, this.yCoord, this.zCoord
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSteamType(Context context, Arguments args) {
      return CompatHandler.steamTypeToInt(this.steam.getTankType());
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setSteamType(Context context, Arguments args) {
      int type = args.checkInteger(0);
      this.steam.setTankType(CompatHandler.intToSteamType(type));
      return new Object[]{true};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKGeneric(player.inventory);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKBoiler(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setDouble("consumption", this.consumption);
      data.setDouble("outputmb", this.output);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:feed", "VAL:steam", "VAL:consumption"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:feed".equals(name)) {
         return "" + this.feed.getFill();
      } else if ("VAL:steam".equals(name)) {
         return "" + this.steam.getFill();
      } else {
         return "VAL:consumption".equals(name) ? "" + this.consumption : null;
      }
   }
}
