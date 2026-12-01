// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/orbit/OrbitalStation.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.orbit;

import com.hbm.hashup.space.api.tile.IPropulsion;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.machine.BlockOrbitalStation;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.SolarSystemWorldSavedData;
import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.hashup.space.handler.SpaceThreeInts;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStation;
import com.hbm.util.BufferUtil;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Stack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceBlocks;

public class OrbitalStation {
   public String name = "";
   public CelestialBody orbiting;
   public CelestialBody target;
   public OrbitalStation.StationState state = OrbitalStation.StationState.ORBIT;
   public int stateTimer;
   public int maxStateTimer = 100;
   public boolean hasStation = false;
   public int dX;
   public int dZ;
   public boolean hasEngines = true;
   public List<SpaceThreeInts> errorsAt = new ArrayList<>();
   public int errorTimer;
   public float gravityMultiplier = 1.0F;
   private TileEntityOrbitalStation mainPort;
   private HashMap<SpaceThreeInts, TileEntityOrbitalStation> ports = new HashMap<>();
   private int portIndex = 0;
   private HashSet<IPropulsion> engines = new HashSet<>();
   public static OrbitalStation clientStation = new OrbitalStation(CelestialBody.getBody(0));
   public static List<OrbitalStation> orbitingStations = new ArrayList<>();
   public static final int STATION_SIZE = 1024;
   public static final int BUFFER_SIZE = 256;
   public static final int WARNING_SIZE = 32;
   private static final ForgeDirection[] horDir = new ForgeDirection[]{ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST};

   public OrbitalStation(CelestialBody orbiting) {
      this.orbiting = orbiting;
      this.target = orbiting;
   }

   public OrbitalStation(CelestialBody orbiting, int x, int z) {
      this(orbiting);
      this.dX = x;
      this.dZ = z;
   }

   public void travelTo(World world, CelestialBody target) {
      if (this.state == OrbitalStation.StationState.ORBIT) {
         if (this.canTravel(this.orbiting, target)) {
            this.setState(OrbitalStation.StationState.LEAVING, this.getLeaveTime());
            this.target = target;
         }
      }
   }

   public void update(World world) {
      if (!world.isRemote) {
         if (this.state == OrbitalStation.StationState.LEAVING) {
            if (this.stateTimer > this.maxStateTimer) {
               this.setState(OrbitalStation.StationState.TRANSFER, this.getTransferTime());
            }
         } else if (this.state == OrbitalStation.StationState.TRANSFER) {
            if (this.stateTimer > this.maxStateTimer) {
               this.setState(OrbitalStation.StationState.ARRIVING, this.getArriveTime());
               this.orbiting = this.target;
            }
         } else if (this.state == OrbitalStation.StationState.ARRIVING && this.stateTimer > this.maxStateTimer) {
            this.setState(OrbitalStation.StationState.ORBIT, 0);
         }

         SolarSystemWorldSavedData.get(world).markDirty();
         this.hasEngines = this.engines.size() > 0;
         this.errorTimer--;
         if (this.errorTimer <= 0) {
            this.errorsAt = new ArrayList<>();
            this.errorTimer = 0;
         }
      }

      this.stateTimer++;
   }

   private boolean canTravel(CelestialBody from, CelestialBody to) {
      if (this.engines.size() == 0) {
         return false;
      } else {
         double deltaV = SolarSystem.getDeltaVBetween(from, to);
         int shipMass = 200000;
         float totalThrust = this.getTotalThrust();
         boolean canTravel = true;
         this.errorsAt = new ArrayList<>();

         for (IPropulsion engine : this.engines) {
            float massPortion = engine.getThrust() / totalThrust;
            if (!engine.canPerformBurn(Math.round(shipMass * massPortion), deltaV)) {
               TileEntity te = engine.getTileEntity();
               canTravel = false;
               this.errorsAt.add(new SpaceThreeInts(te.xCoord, te.yCoord, te.zCoord));
               this.errorTimer = 100;
            }
         }

         return canTravel;
      }
   }

   private float getTotalThrust() {
      float thrust = 0.0F;

      for (IPropulsion engine : this.engines) {
         thrust += engine.getThrust();
      }

      return thrust;
   }

   private int getLeaveTime() {
      int leaveTime = 20;

      for (IPropulsion engine : this.engines) {
         int time = engine.startBurn();
         if (time > leaveTime) {
            leaveTime = time;
         }
      }

      return leaveTime;
   }

   private int getArriveTime() {
      int arriveTime = 20;

      for (IPropulsion engine : this.engines) {
         int time = engine.endBurn();
         if (time > arriveTime) {
            arriveTime = time;
         }
      }

      return arriveTime;
   }

   private int getTransferTime() {
      if (this.mainPort == null) {
         return -1;
      } else {
         int size = this.calculateSize();
         double distance = SolarSystem.calculateDistanceBetweenTwoBodies(this.mainPort.getWorldObj(), this.orbiting, this.target);
         float thrust = this.getTotalThrust();
         return calculateTransferTime(distance, size, thrust);
      }
   }

   public static int calculateTransferTime(double distance, int size, float thrust) {
      return (int)(Math.log(1.0 + distance * size / thrust * 100.0) * 150.0);
   }

   public void setState(OrbitalStation.StationState state, int timeUntilNext) {
      this.state = state;
      this.stateTimer = 0;
      this.maxStateTimer = timeUntilNext;
   }

   public boolean recallPod(ItemVOTVdrive.Destination destination) {
      if (!this.hasStation) {
         return false;
      } else if (destination.body.getBody() != this.orbiting) {
         return false;
      } else {
         for (TileEntityOrbitalStation port : this.ports.values()) {
            EntityRideableRocket rocket = port.getDocked();
            if (rocket != null && rocket.isReusable()) {
               EntityRideableRocket.RocketState state = rocket.getState();
               if ((state == EntityRideableRocket.RocketState.AWAITING || state == EntityRideableRocket.RocketState.LANDED) && rocket.riddenByEntity == null) {
                  rocket.recallPod(destination);
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static void addPropulsion(IPropulsion propulsion) {
      TileEntity te = propulsion.getTileEntity();
      OrbitalStation station = getStationFromPosition(te.xCoord, te.zCoord);
      station.engines.add(propulsion);
   }

   public static void removePropulsion(IPropulsion propulsion) {
      TileEntity te = propulsion.getTileEntity();
      OrbitalStation station = getStationFromPosition(te.xCoord, te.zCoord);
      station.engines.remove(propulsion);
   }

   public void addPort(TileEntityOrbitalStation port) {
      this.ports.put(new SpaceThreeInts(port.xCoord, port.yCoord, port.zCoord), port);
      if (port.getBlockType() == SpaceBlocks.orbital_station) {
         this.mainPort = port;
      }
   }

   public void removePort(TileEntityOrbitalStation port) {
      this.ports.remove(new SpaceThreeInts(port.xCoord, port.yCoord, port.zCoord));
   }

   public TileEntityOrbitalStation getPort() {
      if (this.ports.size() == 0) {
         return null;
      } else {
         int index = 0;

         for (TileEntityOrbitalStation port : this.ports.values()) {
            if (!port.hasDocked && !port.isReserved) {
               this.portIndex = index;
               return port;
            }

            index++;
         }

         this.portIndex++;
         if (this.portIndex >= this.ports.size()) {
            this.portIndex = 0;
         }

         return ((TileEntityOrbitalStation[])this.ports.values().toArray(new TileEntityOrbitalStation[this.ports.size()]))[this.portIndex];
      }
   }

   public static TileEntityOrbitalStation getPort(int x, int z) {
      return getStationFromPosition(x, z).getPort();
   }

   public int calculateSize() {
      if (this.mainPort == null) {
         return 0;
      } else {
         World world = this.mainPort.getWorldObj();
         int maxX = this.mainPort.xCoord;
         int minX = this.mainPort.xCoord;
         int maxZ = this.mainPort.zCoord;
         int minZ = this.mainPort.zCoord;
         Stack<SpaceThreeInts> stack = new Stack<>();
         stack.push(new SpaceThreeInts(this.mainPort.xCoord, this.mainPort.yCoord, this.mainPort.zCoord));
         HashSet<SpaceThreeInts> visited = new HashSet<>();

         while (!stack.isEmpty()) {
            SpaceThreeInts pos = stack.pop();
            visited.add(pos);
            if (pos.x < minX) {
               minX = pos.x;
            }

            if (pos.x > maxX) {
               maxX = pos.x;
            }

            if (pos.z < minZ) {
               minZ = pos.z;
            }

            if (pos.z > maxZ) {
               maxZ = pos.z;
            }

            for (ForgeDirection dir : horDir) {
               SpaceThreeInts nextPos = pos.getPositionAtOffset(dir);
               if (!visited.contains(nextPos) && this.isInStation(world, nextPos)) {
                  stack.push(nextPos);
               }
            }
         }

         return (maxX - minX + 1) * (maxZ - minZ + 1);
      }
   }

   private boolean isInStation(World world, SpaceThreeInts pos) {
      return world.getHeightValue(pos.x, pos.z) > 1 ? true : Math.abs(pos.x - this.mainPort.xCoord) < 5 && Math.abs(pos.z - this.mainPort.zCoord) < 5;
   }

   public double getUnscaledProgress(float partialTicks) {
      return this.state == OrbitalStation.StationState.ORBIT
         ? 0.0
         : MathHelper.clamp_double(((double)this.stateTimer + partialTicks) / this.maxStateTimer, 0.0, 1.0);
   }

   public double getTransferProgress(float partialTicks) {
      return this.state != OrbitalStation.StationState.TRANSFER ? 0.0 : this.easeInOutCirc(this.getUnscaledProgress(partialTicks));
   }

   private double easeInOutCirc(double t) {
      return t < 0.5 ? (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * t, 3.0))) / 2.0 : (Math.sqrt(1.0 - Math.pow(-2.0 * t + 2.0, 3.0)) + 1.0) / 2.0;
   }

   public static OrbitalStation getStationFromPosition(int x, int z) {
      SolarSystemWorldSavedData data = SolarSystemWorldSavedData.get();
      OrbitalStation station = data.getStationFromPosition(x, z);
      if (station == null) {
         station = data.addStation(MathHelper.floor_float(x / 1024.0F), MathHelper.floor_float(z / 1024.0F), CelestialBody.getBody(0));
      }

      return station;
   }

   public static OrbitalStation getStation(int x, int z) {
      return getStationFromPosition(x * 1024, z * 1024);
   }

   public void serialize(ByteBuf buf) {
      buf.writeInt(this.orbiting.dimensionId);
      buf.writeInt(this.target.dimensionId);
      buf.writeInt(this.state.ordinal());
      buf.writeInt(this.stateTimer);
      buf.writeInt(this.maxStateTimer);
      buf.writeBoolean(this.hasEngines);
      buf.writeFloat(this.gravityMultiplier);
      BufferUtil.writeString(buf, this.name);
      buf.writeInt(this.errorsAt.size());

      for (SpaceThreeInts error : this.errorsAt) {
         buf.writeInt(error.x);
         buf.writeInt(error.y);
         buf.writeInt(error.z);
      }
   }

   public static OrbitalStation deserialize(ByteBuf buf) {
      OrbitalStation station = new OrbitalStation(CelestialBody.getBody(buf.readInt()));
      station.target = CelestialBody.getBody(buf.readInt());
      station.state = OrbitalStation.StationState.values()[buf.readInt()];
      station.stateTimer = buf.readInt();
      station.maxStateTimer = buf.readInt();
      station.hasEngines = buf.readBoolean();
      station.gravityMultiplier = buf.readFloat();
      station.name = BufferUtil.readString(buf);
      station.errorsAt = new ArrayList<>();
      int count = buf.readInt();

      for (int i = 0; i < count; i++) {
         int x = buf.readInt();
         int y = buf.readInt();
         int z = buf.readInt();
         station.errorsAt.add(new SpaceThreeInts(x, y, z));
      }

      return station;
   }

   public static void spawn(World world, int x, int z) {
      int y = 127;
      if (world.getBlock(x, y, z) != SpaceBlocks.orbital_station) {
         BlockOrbitalStation block = (BlockOrbitalStation)SpaceBlocks.orbital_station;
         BlockDummyable.safeRem = true;
         world.setBlock(x, y, z, block, 12, 3);
         block.fillSpace(world, x, y, z, ForgeDirection.NORTH, 0);
         BlockDummyable.safeRem = false;
      }
   }

   public static void addStation(int x, int z, CelestialBody body) {
      SolarSystemWorldSavedData data = SolarSystemWorldSavedData.get();
      OrbitalStation station = data.getStationFromPosition(x * 1024, z * 1024);
      if (station == null) {
         station = data.addStation(x, z, body);
      }

      station.orbiting = station.target = body;
      station.hasStation = true;
   }

   public static enum StationState {
      ORBIT,
      LEAVING,
      TRANSFER,
      ARRIVING;
   }
}
