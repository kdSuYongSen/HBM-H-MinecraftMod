// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineStardar.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystemWorldSavedData;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.hashup.space.inventory.container.ContainerStardar;
import com.hbm.hashup.space.inventory.gui.GUIMachineStardar;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceMiscItems;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineStardar extends TileEntityMachineBase implements IGUIProvider, IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   private static long pointAtTime = 0L;
   public float dishYaw = 0.0F;
   public float dishPitch = 0.0F;
   public float prevDishYaw = 0.0F;
   public float prevDishPitch = 0.0F;
   public boolean radarMode;
   public static float targetYaw = 0.0F;
   public static float targetPitch = 0.0F;
   private float maxSpeedYaw = 0.5F;
   public int[] heightmap;
   public boolean updateHeightmap = false;
   private ItemStack previousStack;

   public TileEntityMachineStardar() {
      super(1);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() >= pointAtTime) {
            pointAtTime = this.worldObj.getTotalWorldTime() + this.worldObj.rand.nextInt(300) + 300L;
            targetYaw = MathHelper.wrapAngleTo180_float(this.worldObj.rand.nextFloat() * 360.0F);
            targetPitch = this.worldObj.rand.nextFloat() * 80.0F;
         }

         if (this.slots[0] != null && this.slots[0].getItem() == SpaceMiscItems.full_drive) {
            if (this.heightmap == null || !this.slots[0].isItemEqual(this.previousStack)) {
               this.previousStack = this.slots[0];
               ItemVOTVdrive.Destination destination = ItemVOTVdrive.getApproximateDestination(this.slots[0]);
               CelestialBody body = destination.body.getBody();
               ChunkCoordIntPair chunk = destination.getChunk();
               if (body != null) {
                  this.heightmap = new int[65536];
                  this.updateHeightmap = true;

                  for (int cx = 0; cx < 16; cx++) {
                     for (int cz = 0; cz < 16; cz++) {
                        int[] map = body.getHeightmap(chunk.chunkXPos + cx - 8, chunk.chunkZPos + cz - 8);
                        int ox = cx * 16;
                        int oz = cz * 16;

                        for (int x = 0; x < 16; x++) {
                           for (int z = 0; z < 16; z++) {
                              this.heightmap[(z + oz) * 256 + x + ox] = map[z * 16 + x];
                           }
                        }
                     }
                  }
               }
            }
         } else if (this.heightmap != null) {
            this.heightmap = null;
            this.updateHeightmap = true;
         }

         this.networkPackNT(250);
         this.updateHeightmap = false;
      } else {
         float yawOffset = MathHelper.wrapAngleTo180_float(targetYaw - this.dishYaw);
         float moveYaw = MathHelper.clamp_float(yawOffset, -this.maxSpeedYaw, this.maxSpeedYaw);
         float pitchOffset = targetPitch - this.dishPitch;
         float pitchSpeed = moveYaw / yawOffset * Math.abs(pitchOffset);
         float movePitch = MathHelper.clamp_float(pitchOffset, -pitchSpeed, pitchSpeed);
         this.prevDishYaw = this.dishYaw;
         this.prevDishPitch = this.dishPitch;
         this.dishYaw += moveYaw;
         this.dishPitch += movePitch;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      if (!world.isRemote) {
         this.updateHeightmap = true;
      }

      return new ContainerStardar(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineStardar(player.inventory, this);
   }

   @Override
   public String getName() {
      return "container.machineStardar";
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("radarmode", this.radarMode);
      nbt.setFloat("yaw", targetYaw);
      nbt.setFloat("pitch", targetPitch);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.radarMode = nbt.getBoolean("radarmode");
      targetYaw = nbt.getFloat("yaw");
      targetPitch = nbt.getFloat("pitch");
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeFloat(targetYaw);
      buf.writeFloat(targetPitch);
      buf.writeBoolean(this.radarMode);
      buf.writeBoolean(this.updateHeightmap);
      if (this.updateHeightmap) {
         if (this.heightmap != null) {
            buf.writeInt(this.heightmap.length);

            for (int h : this.heightmap) {
               buf.writeByte(h);
            }
         } else {
            buf.writeInt(0);
         }
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      targetYaw = buf.readFloat();
      targetPitch = buf.readFloat();
      this.radarMode = buf.readBoolean();
      if (buf.readBoolean()) {
         this.updateHeightmap = true;
         int count = buf.readInt();
         if (count > 0) {
            this.heightmap = new int[count];

            for (int i = 0; i < count; i++) {
               this.heightmap[i] = buf.readUnsignedByte();
            }
         } else {
            this.heightmap = null;
         }
      }
   }

   private void processDrive(int targetDimensionId, int ix, int iz) {
      CelestialBody body = CelestialBody.getBodyOrNull(targetDimensionId);
      if (body != null || targetDimensionId == SpaceConfig.orbitDimension) {
         if (this.slots[0] != null && this.slots[0].getItem() == SpaceMiscItems.hard_drive) {
            int meta = body != null ? body.getEnum().ordinal() : 0;
            this.slots[0] = new ItemStack(SpaceMiscItems.full_drive, 1, meta);
            if ((ix != 0 || iz != 0) && this.worldObj.provider.dimensionId != SpaceConfig.orbitDimension) {
               this.slots[0].stackTagCompound = new NBTTagCompound();
               this.slots[0].stackTagCompound.setInteger("ax", ix);
               this.slots[0].stackTagCompound.setInteger("az", iz);
               this.slots[0].stackTagCompound.setBoolean("Processed", true);
            } else if (targetDimensionId == SpaceConfig.orbitDimension) {
               ChunkCoordIntPair pos;
               if (this.worldObj.provider.dimensionId == SpaceConfig.orbitDimension) {
                  pos = new ChunkCoordIntPair(MathHelper.floor_float(this.xCoord / 1024.0F), MathHelper.floor_float(this.zCoord / 1024.0F));
               } else {
                  pos = SolarSystemWorldSavedData.get(this.worldObj).findFreeSpace();
               }

               this.slots[0].stackTagCompound = new NBTTagCompound();
               this.slots[0].stackTagCompound.setInteger("x", pos.chunkXPos);
               this.slots[0].stackTagCompound.setInteger("z", pos.chunkZPos);
               this.slots[0].stackTagCompound.setBoolean("Processed", true);
            }

            pointAtTime = this.worldObj.rand.nextInt(300) + 300;
            targetYaw = MathHelper.wrapAngleTo180_float(this.worldObj.rand.nextFloat() * 360.0F);
            targetPitch = this.worldObj.rand.nextFloat() * 80.0F;
            this.markDirty();
         }
      }
   }

   private void updateDriveCoords(int x, int z) {
      if (this.slots[0] != null && this.slots[0].getItem() == SpaceMiscItems.full_drive) {
         ItemVOTVdrive.Destination destination = ItemVOTVdrive.getApproximateDestination(this.slots[0]);
         ItemVOTVdrive.setCoordinates(this.slots[0], destination.x + x - 128, destination.z + z - 128);
         this.markDirty();
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_stardar";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPlanetStats(Context context, Arguments args) {
      CelestialBody body = CelestialBody.getBody(args.checkString(0));
      return body != null
         ? new Object[]{
            body.name,
            body.parent.name,
            body.getStar().name,
            body.tidallyLockedTo,
            body.axialTilt,
            body.canLand,
            body.massKg,
            body.getProcessingLevel(CelestialBody.getBody(this.worldObj)),
            body.radiusKm,
            body.semiMajorAxisKm,
            body.getSunPower(),
            body.getSurfaceGravity(),
            body.getRotationalPeriod(),
            body.getOrbitalPeriod()
         }
         : new Object[]{null, "No body with that name found."};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCurrentPlanet(Context context, Arguments args) {
      CelestialBody body = CelestialBody.getBody(this.worldObj);
      return new Object[]{body.name};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSatellites(Context context, Arguments args) {
      CelestialBody body = CelestialBody.getBody(args.checkString(0));
      if (body != null) {
         List<String> returnValues = new ArrayList<>();
         Iterator var5 = body.satellites.iterator();
         if (var5.hasNext()) {
            CelestialBody planet = (CelestialBody)var5.next();
            returnValues.add(planet.name);
            return returnValues.toArray();
         }
      }

      return new Object[]{null, "No body with that name found."};
   }

   public void receiveControl(NBTTagCompound data) {
      if (data.hasKey("pid")) {
         this.processDrive(data.getInteger("pid"), data.getInteger("ix"), data.getInteger("iz"));
      }

      if (data.hasKey("px") && data.hasKey("pz")) {
         this.updateDriveCoords(data.getInteger("px"), data.getInteger("pz"));
      }

      if (data.hasKey("radarmode")) {
         this.radarMode = data.getBoolean("radarmode");
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public int getInventoryStackLimit() {
      return 1;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return true;
   }

    @Override
    public void receiveControl(net.minecraft.entity.player.EntityPlayer player, NBTTagCompound data) {
        this.receiveControl(data);
    }

}
