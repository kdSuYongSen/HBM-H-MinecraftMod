package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.entity.IRadarDetectable;
import api.hbm.entity.IRadarDetectableNT;
import api.hbm.entity.RadarEntry;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerMachineRadarNT;
import com.hbm.inventory.gui.GUIMachineRadarNT;
import com.hbm.inventory.gui.GUIMachineRadarNTSlots;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemCoordinateBase;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteBase;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IRadarCommandReceiver;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.tileentity.turret.TileEntityTurretRadarCommandBase;
import com.hbm.util.Tuple;
import com.hbm.util.Vec3NT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.hbm.world.WorldUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineRadarNT
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IGUIProvider,
   IConfigurableMachine,
   IControlReceiver,
   SimpleComponent,
   CompatHandler.OCComponent {
   public boolean scanMissiles = true;
   public boolean scanShells = true;
   public boolean scanPlayers = true;
   public boolean smartMode = true;
   public boolean redMode = true;
   public boolean showMap = false;
   public boolean jammed = false;
   public float prevRotation;
   public float rotation;
   public long power = 0L;
   protected int pingTimer = 0;
   protected int lastPower;
   protected static final int maxTimer = 80;
   public static int maxPower = 100000;
   public static int consumption = 500;
   public static int radarRange = 1000;
   public static int radarBuffer = 30;
   public static int radarAltitude = 55;
   public static int chunkLoadCap = 10;
   public static boolean generateChunks = false;
   public byte[] map = new byte[40000];
   public boolean clearFlag = false;
   public List<RadarEntry> entries = new ArrayList<>();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;
   public static List<Function<Tuple.Triplet<Entity, Object, IRadarDetectableNT.RadarScanParams>, RadarEntry>> converters = new ArrayList<>();
   public static List<Class> classes = new ArrayList<>();
   public static List<Entity> matchingEntities = new ArrayList<>();

   @Override
   public String getConfigName() {
      return "radar";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxPower = IConfigurableMachine.grab(obj, "L:powerCap", maxPower);
      consumption = IConfigurableMachine.grab(obj, "L:consumption", consumption);
      radarRange = IConfigurableMachine.grab(obj, "I:radarRange", radarRange);
      radarBuffer = IConfigurableMachine.grab(obj, "I:radarBuffer", radarBuffer);
      radarAltitude = IConfigurableMachine.grab(obj, "I:radarAltitude", radarAltitude);
      chunkLoadCap = IConfigurableMachine.grab(obj, "I:chunkLoadCap", chunkLoadCap);
      generateChunks = IConfigurableMachine.grab(obj, "B:generateChunks", generateChunks);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:powerCap").value(maxPower);
      writer.name("L:consumption").value(consumption);
      writer.name("I:radarRange").value(radarRange);
      writer.name("I:radarBuffer").value(radarBuffer);
      writer.name("I:radarAltitude").value(radarAltitude);
      writer.name("B:generateChunks").value(generateChunks);
   }

   public TileEntityMachineRadarNT() {
      super(10);
   }

   @Override
   public String getName() {
      return "container.radar";
   }

   public int getRange() {
      return radarRange;
   }

   @Override
   public void updateEntity() {
      if (this.map == null || this.map.length != 40000) {
         this.map = new byte[40000];
      }

      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         this.power = Library.chargeTEFromItems(this.slots, 9, this.power, maxPower);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, maxPower);
         this.jammed = false;
         this.allocateTargets();
         if (this.lastPower != this.getRedPower()) {
            this.markChanged();

            for (TilePort.PortDef port : this.getPorts()) {
               for (DirPos pos : port.portConnections) {
                  this.triggerNeighborUpdate(pos);
               }
            }
         }

         this.lastPower = this.getRedPower();
         if (!this.muffled) {
            this.pingTimer++;
            if (this.power > 0L && this.pingTimer >= 80) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.sonarPing", 5.0F, 1.0F);
               this.pingTimer = 0;
            }
         }

         if (this.showMap) {
            int chunkLoads = 0;

            for (int i = 0; i < 100; i++) {
               int index = (int)(this.worldObj.getTotalWorldTime() % 400L) * 100 + i;
               int iX = index % 200 * this.getRange() * 2 / 200;
               int iZ = index / 200 * this.getRange() * 2 / 200;
               int x = this.xCoord - this.getRange() + iX;
               int z = this.zCoord - this.getRange() + iZ;
               if (this.worldObj.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
                  this.map[index] = (byte)MathHelper.clamp_int(this.worldObj.getHeightValue(x, z), 50, 128);
               } else if (this.map[index] == 0 && chunkLoads < chunkLoadCap) {
                  if (generateChunks) {
                     this.worldObj.getChunkFromChunkCoords(x >> 4, z >> 4);
                     this.map[index] = (byte)MathHelper.clamp_int(this.worldObj.getHeightValue(x, z), 50, 128);
                     chunkLoads++;
                  } else {
                     WorldUtil.provideChunk((WorldServer)this.worldObj, x >> 4, z >> 4);
                     this.map[index] = (byte)MathHelper.clamp_int(this.worldObj.getHeightValue(x, z), 50, 128);
                     if (this.worldObj.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
                        chunkLoads++;
                     }
                  }
               }
            }
         }

         if (this.slots[8] != null && this.slots[8].getItem() == ModItems.radar_linker) {
            BlockPos pos = ItemCoordinateBase.getPosition(this.slots[8]);
            if (pos != null) {
               TileEntity tile = this.worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
               if (tile instanceof TileEntityMachineRadarScreen) {
                  TileEntityMachineRadarScreen screen = (TileEntityMachineRadarScreen)tile;
                  screen.entries.clear();
                  screen.entries.addAll(this.entries);
                  screen.refX = this.xCoord;
                  screen.refY = this.yCoord;
                  screen.refZ = this.zCoord;
                  screen.range = this.getRange();
                  screen.linked = true;
                  screen.networkPackNT(25);
               }
            }
         }

         RadarEntry nearestEntry = this.getNearestEntry();
         if (nearestEntry != null) {
            for (int ix = 0; ix < 8; ix++) {
               ItemStack slot = this.slots[ix];
               if (slot != null && slot.getItem() == ModItems.radar_linker) {
                  BlockPos pos = ItemCoordinateBase.getPosition(slot);
                  if (pos != null) {
                     TileEntity tile = this.worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
                     if (tile instanceof TileEntityTurretRadarCommandBase) {
                        TileEntityTurretRadarCommandBase turret = (TileEntityTurretRadarCommandBase)tile;
                        Entity entity = this.worldObj.getEntityByID(nearestEntry.entityID);
                        if (entity != null && entity.isEntityAlive()) {
                           turret.sendCommandEntity(entity);
                        }
                     }
                  }
               }
            }
         }

         this.networkPackNT(50);
         if (this.clearFlag) {
            this.map = new byte[40000];
            this.clearFlag = false;
         }
      } else {
         this.prevRotation = this.rotation;
         if (this.power > 0L) {
            this.rotation += 5.0F;
         }

         if (this.rotation >= 360.0F) {
            this.rotation -= 360.0F;
            this.prevRotation -= 360.0F;
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeBoolean(this.scanMissiles);
      buf.writeBoolean(this.scanShells);
      buf.writeBoolean(this.scanPlayers);
      buf.writeBoolean(this.smartMode);
      buf.writeBoolean(this.redMode);
      buf.writeBoolean(this.showMap);
      buf.writeBoolean(this.jammed);
      buf.writeInt(this.entries.size());

      for (RadarEntry entry : this.entries) {
         entry.toBytes(buf);
      }

      if (this.clearFlag) {
         buf.writeBoolean(true);
      } else {
         buf.writeBoolean(false);
         if (this.showMap) {
            buf.writeBoolean(true);
            short index = (short)(this.worldObj.getTotalWorldTime() % 400L);
            buf.writeShort(index);

            for (int i = index * 100; i < (index + 1) * 100; i++) {
               buf.writeByte(this.map[i]);
            }
         } else {
            buf.writeBoolean(false);
         }
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.scanMissiles = buf.readBoolean();
      this.scanShells = buf.readBoolean();
      this.scanPlayers = buf.readBoolean();
      this.smartMode = buf.readBoolean();
      this.redMode = buf.readBoolean();
      this.showMap = buf.readBoolean();
      this.jammed = buf.readBoolean();
      int count = buf.readInt();
      this.entries.clear();

      for (int i = 0; i < count; i++) {
         RadarEntry entry = new RadarEntry();
         entry.fromBytes(buf);
         this.entries.add(entry);
      }

      if (buf.readBoolean()) {
         this.map = new byte[40000];
      } else if (buf.readBoolean()) {
         int index = buf.readShort();

         for (int i = index * 100; i < (index + 1) * 100; i++) {
            this.map[i] = buf.readByte();
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.scanMissiles = nbt.getBoolean("scanMissiles");
      this.scanShells = nbt.getBoolean("scanShells");
      this.scanPlayers = nbt.getBoolean("scanPlayers");
      this.smartMode = nbt.getBoolean("smartMode");
      this.redMode = nbt.getBoolean("redMode");
      this.showMap = nbt.getBoolean("showMap");
      if (nbt.hasKey("map")) {
         this.map = nbt.getByteArray("map");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setBoolean("scanMissiles", this.scanMissiles);
      nbt.setBoolean("scanShells", this.scanShells);
      nbt.setBoolean("scanPlayers", this.scanPlayers);
      nbt.setBoolean("smartMode", this.smartMode);
      nbt.setBoolean("redMode", this.redMode);
      nbt.setBoolean("showMap", this.showMap);
      nbt.setByteArray("map", this.map);
   }

   protected void allocateTargets() {
      this.entries.clear();
      if (this.yCoord >= radarAltitude) {
         if (this.power < consumption) {
            this.power = 0L;
         } else {
            this.power = this.power - consumption;
            int scan = this.getRange();
            IRadarDetectableNT.RadarScanParams params = new IRadarDetectableNT.RadarScanParams(
               this.scanMissiles, this.scanShells, this.scanPlayers, this.smartMode
            );

            for (Entity e : matchingEntities) {
               if (e.dimension == this.worldObj.provider.dimensionId
                  && Math.abs(e.posX - (this.xCoord + 0.5)) <= scan
                  && Math.abs(e.posZ - (this.zCoord + 0.5)) <= scan
                  && e.posY - this.yCoord > radarBuffer) {
                  if (e instanceof EntityLivingBase && HbmLivingProps.getDigamma((EntityLivingBase)e) > 0.001) {
                     this.jammed = true;
                     this.entries.clear();
                     return;
                  }

                  for (Function<Tuple.Triplet<Entity, Object, IRadarDetectableNT.RadarScanParams>, RadarEntry> converter : converters) {
                     RadarEntry entry = converter.apply(new Tuple.Triplet<>(e, this, params));
                     if (entry != null) {
                        this.entries.add(entry);
                        break;
                     }
                  }
               }
            }

            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               SatelliteDetector.reportEvent(this.worldObj, 10, SatelliteDetector.BurstIntensity.MEDIUM, this.xCoord, this.zCoord);
               SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "RADAR_WAVES", 200);
            }
         }
      }
   }

   @Nullable
   public RadarEntry getNearestEntry() {
      RadarEntry nearestEntry = null;
      double nearestDist = this.getRange() * this.getRange();
      if (this.entries.isEmpty()) {
         return null;
      } else {
         for (RadarEntry entry : this.entries) {
            double dist = new Vec3NT(entry.posX, entry.posY, entry.posZ).distanceTo(this.xCoord, this.yCoord, this.zCoord);
            if (dist <= nearestDist) {
               Entity entity = this.worldObj.getEntityByID(entry.entityID);
               if (entity != null && entity.isEntityAlive()) {
                  nearestDist = dist;
                  nearestEntry = entry;
               }
            }
         }

         return nearestEntry;
      }
   }

   public int getRedPower() {
      if (!this.entries.isEmpty()) {
         if (this.redMode) {
            double maxRange = this.getRange() * Math.sqrt(2.0);
            int power = 0;

            for (int i = 0; i < this.entries.size(); i++) {
               RadarEntry e = this.entries.get(i);
               if (e.redstone) {
                  double dist = Math.sqrt(Math.pow(e.posX - this.xCoord, 2.0) + Math.pow(e.posZ - this.zCoord, 2.0));
                  int p = 15 - (int)Math.floor(dist / maxRange * 15.0);
                  if (p > power) {
                     power = p;
                  }
               }
            }

            return power;
         } else {
            int power = 0;

            for (int ix = 0; ix < this.entries.size(); ix++) {
               RadarEntry e = this.entries.get(ix);
               if (e.redstone && e.blipLevel + 1 > power) {
                  power = e.blipLevel + 1;
               }
            }

            return power;
         }
      } else {
         return 0;
      }
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("missiles")) {
         this.scanMissiles = !this.scanMissiles;
      }

      if (data.hasKey("shells")) {
         this.scanShells = !this.scanShells;
      }

      if (data.hasKey("players")) {
         this.scanPlayers = !this.scanPlayers;
      }

      if (data.hasKey("smart")) {
         this.smartMode = !this.smartMode;
      }

      if (data.hasKey("red")) {
         this.redMode = !this.redMode;
      }

      if (data.hasKey("map")) {
         this.showMap = !this.showMap;
      }

      if (data.hasKey("clear")) {
         this.clearFlag = true;
      }

      if (data.hasKey("gui1")) {
         FMLNetworkHandler.openGui(player, MainRegistry.instance, 1, this.worldObj, this.xCoord, this.yCoord, this.zCoord);
      }

      if (data.hasKey("link")) {
         int id = data.getInteger("link");
         ItemStack link = this.slots[id];
         if (link != null && link.getItem() == ModItems.sat_relay) {
            World world = player.getEntityWorld();
            SatelliteBase sat = SatelliteSavedData.getData(world).getSatFromFreq(ISatChip.getFreqS(link));
            if (data.hasKey("launchPosX")) {
               int x = data.getInteger("launchPosX");
               int z = data.getInteger("launchPosZ");
               int y = 60;
               this.worldObj.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
               sat.onCoordAction(world, player, x, y, z);
            }
         }

         if (link != null && link.getItem() == ModItems.radar_linker) {
            BlockPos pos = ItemCoordinateBase.getPosition(link);
            if (pos != null) {
               TileEntity tile = this.worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
               if (tile instanceof IRadarCommandReceiver && !(tile instanceof TileEntityTurretRadarCommandBase)) {
                  IRadarCommandReceiver rec = (IRadarCommandReceiver)tile;
                  if (data.hasKey("launchEntity")) {
                     Entity entity = this.worldObj.getEntityByID(data.getInteger("launchEntity"));
                     if (entity != null && rec.sendCommandEntity(entity)) {
                        this.worldObj.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
                     }
                  } else if (data.hasKey("launchPosX")) {
                     int x = data.getInteger("launchPosX");
                     int z = data.getInteger("launchPosZ");
                     if (rec.sendCommandPosition(x, this.yCoord, z)) {
                        this.worldObj.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
                     }
                  }
               }
            }
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      if (player.worldObj == this.worldObj && this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this) {
         if (player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0) {
            return true;
         } else {
            ItemStack link = this.slots[8];
            if (link != null && link.getItem() == ModItems.radar_linker) {
               BlockPos pos = ItemCoordinateBase.getPosition(link);
               return pos != null
                  && player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0
                  && this.worldObj.blockExists(pos.getX(), pos.getY(), pos.getZ())
                  && this.worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ()) instanceof TileEntityMachineRadarScreen;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return ID == 1 ? new ContainerMachineRadarNT(player.inventory, this) : null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      if (ID == 0) {
         return new GUIMachineRadarNT(this);
      } else {
         return ID == 1 ? new GUIMachineRadarNTSlots(player.inventory, this) : null;
      }
   }

   public static void updateSystem() {
      matchingEntities.clear();

      for (WorldServer world : MinecraftServer.getServer().worldServers) {
         for (Object entity : world.loadedEntityList) {
            for (Class clazz : classes) {
               if (clazz.isAssignableFrom(entity.getClass())) {
                  matchingEntities.add((Entity)entity);
                  break;
               }
            }
         }
      }
   }

   public static void registerEntityClasses() {
      classes.add(IRadarDetectableNT.class);
      classes.add(IRadarDetectable.class);
      classes.add(EntityPlayer.class);
   }

   public static void registerConverters() {
      converters.add(x -> {
         Entity e = x.getX();
         if (e instanceof IRadarDetectableNT) {
            IRadarDetectableNT detectable = (IRadarDetectableNT)e;
            if (detectable.canBeSeenBy(x.getY()) && detectable.paramsApplicable(x.getZ())) {
               return new RadarEntry(detectable, e, detectable.suppliesRedstone(x.getZ()));
            }
         }

         return null;
      });
      converters.add(x -> {
         Entity e = x.getX();
         IRadarDetectableNT.RadarScanParams params = x.getZ();
         return e instanceof IRadarDetectable && params.scanMissiles ? new RadarEntry((IRadarDetectable)e, e) : null;
      });
      converters.add(x -> x.getX() instanceof EntityPlayer && x.getZ().scanPlayers ? new RadarEntry((EntityPlayer)x.getX()) : null);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_radar";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSettings(Context context, Arguments args) {
      return new Object[]{this.scanMissiles, this.scanShells, this.scanPlayers, this.smartMode};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getRange(Context context, Arguments args) {
      return new Object[]{this.getRange()};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setSettings(Context context, Arguments args) {
      this.scanMissiles = args.checkBoolean(0);
      this.scanShells = args.checkBoolean(1);
      this.scanPlayers = args.checkBoolean(2);
      this.smartMode = args.checkBoolean(3);
      return new Object[0];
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
   public Object[] isJammed(Context context, Arguments args) {
      return new Object[]{this.jammed};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getAmount(Context context, Arguments args) {
      return new Object[]{this.entries.size()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isIndexPlayer(Context context, Arguments args) {
      int index = args.checkInteger(0) - 1;
      if (index <= this.entries.size() && index >= 0) {
         RadarEntry e = this.entries.get(index);
         return new Object[]{e.blipLevel == 11};
      } else {
         return new Object[]{null, "No entity exists at that index."};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getIndexType(Context context, Arguments args) {
      int index = args.checkInteger(0) - 1;
      if (index <= this.entries.size() && index >= 0) {
         RadarEntry e = this.entries.get(index);
         return new Object[]{e.blipLevel};
      } else {
         return new Object[]{null, "No entity exists at that index."};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEntityAtIndex(Context context, Arguments args) {
      int index = args.checkInteger(0) - 1;
      if (index <= this.entries.size() && index >= 0) {
         RadarEntry e = this.entries.get(index);
         int type = e.blipLevel;
         return e.blipLevel == 11
            ? new Object[]{true, e.posX, e.posY, e.posZ, type, e.unlocalizedName, e.entityID}
            : new Object[]{false, e.posX, e.posY, e.posZ, type, e.entityID};
      } else {
         return new Object[]{null, "No entity exists at that index."};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPos(Context context, Arguments args) {
      return new Object[]{this.xCoord, this.yCoord, this.zCoord};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{
         "getSettings", "getRange", "setSettings", "getEnergyInfo", "isJammed", "getAmount", "isIndexPlayer", "getIndexType", "getEntityAtIndex", "getPos"
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getSettings":
            return this.getSettings(context, args);
         case "getRange":
            return this.getRange(context, args);
         case "setSettings":
            return this.setSettings(context, args);
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "isJammed":
            return this.isJammed(context, args);
         case "getAmount":
            return this.getAmount(context, args);
         case "isIndexPlayer":
            return this.isIndexPlayer(context, args);
         case "getIndexType":
            return this.getIndexType(context, args);
         case "getEntityAtIndex":
            return this.getEntityAtIndex(context, args);
         case "getPos":
            return this.getPos(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
