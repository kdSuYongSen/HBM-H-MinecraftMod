package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.ReflectionHelper;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.IChunkProvider;

public class TileEntityMachineTeleporter extends TileEntityLoadedBase implements IEnergyReceiverMK2, IBufPacketReceiver {
   public long power = 0L;
   public int targetX = -1;
   public int targetY = -1;
   public int targetZ = -1;
   public int targetDim = 0;
   public static final int maxPower = 1500000;
   public static final int consumption = 1000000;
   protected TilePort.PortDef[] cachedPorts;

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         if (this.targetY != -1) {
            List<Entity> entities = this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(this.xCoord + 0.25, this.yCoord, this.zCoord + 0.25, this.xCoord + 0.75, this.yCoord + 2, this.zCoord + 0.75)
               );
            if (!entities.isEmpty()) {
               for (Entity e : entities) {
                  this.teleport(e);
               }
            }
         }

         this.networkPackNT(15);
      } else if (this.targetY != -1 && this.power >= 1000000L) {
         double x = this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.25;
         double y = this.yCoord + 1 + this.worldObj.rand.nextDouble() * 2.0;
         double z = this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.25;
         this.worldObj.spawnParticle("reddust", x, y, z, 0.4F, 0.8F, 1.0);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.power);
      BufferUtil.writeIntArray(buf, new int[]{this.targetX, this.targetY, this.targetZ, this.targetDim});
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.power = buf.readLong();
      int[] target = BufferUtil.readIntArray(buf);
      this.targetX = target[0];
      this.targetY = target[1];
      this.targetZ = target[2];
      this.targetDim = target[3];
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.targetX = nbt.getInteger("x1");
      this.targetY = nbt.getInteger("y1");
      this.targetZ = nbt.getInteger("z1");
      this.targetDim = nbt.getInteger("dim");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("x1", this.targetX);
      nbt.setInteger("y1", this.targetY);
      nbt.setInteger("z1", this.targetZ);
      nbt.setInteger("dim", this.targetDim);
   }

   public void teleport(Entity entity) {
      if (this.power >= 1000000L) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, "mob.endermen.portal", 1.0F, 1.0F);
         if (entity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP)entity;
            if (entity.dimension == this.targetDim) {
               player.setPositionAndUpdate(this.targetX + 0.5, this.targetY + 1.5 + entity.getYOffset(), this.targetZ + 0.5);
            } else {
               teleportPlayerInterdimensionally(player, this.targetX + 0.5, this.targetY + 1.5 + entity.getYOffset(), this.targetZ + 0.5, this.targetDim);
            }
         } else if (entity.dimension == this.targetDim) {
            entity.setPositionAndRotation(
               this.targetX + 0.5, this.targetY + 1.5 + entity.getYOffset(), this.targetZ + 0.5, entity.rotationYaw, entity.rotationPitch
            );

            try {
               EntityTracker entitytracker = ((WorldServer)this.worldObj).getEntityTracker();
               IntHashMap map = (IntHashMap)ReflectionHelper.getPrivateValue(
                  EntityTracker.class, entitytracker, new String[]{"trackedEntityIDs", "field_72794_c"}
               );
               EntityTrackerEntry entry = (EntityTrackerEntry)map.lookup(entity.getEntityId());
               int yawByte = MathHelper.floor_float(entity.rotationYaw * 256.0F / 360.0F);
               int pitchByte = MathHelper.floor_float(entity.rotationPitch * 256.0F / 360.0F);
               int x32 = entity.myEntitySize.multiplyBy32AndRound(entity.posX);
               int y32 = MathHelper.floor_double(entity.posY * 32.0);
               int z32 = entity.myEntitySize.multiplyBy32AndRound(entity.posZ);
               entry.func_151259_a(new S18PacketEntityTeleport(entity.getEntityId(), x32, y32, z32, (byte)yawByte, (byte)pitchByte));
            } catch (Exception var10) {
            }
         } else {
            teleportEntityInterdimensionally(entity, this.targetX + 0.5, this.targetY + 1.5 + entity.getYOffset(), this.targetZ + 0.5, this.targetDim);
         }

         this.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "mob.endermen.portal", 1.0F, 1.0F);
         this.power -= 1000000L;
         this.markDirty();
      }
   }

   public static boolean teleportPlayerInterdimensionally(EntityPlayerMP player, double x, double y, double z, int dim) {
      int prevDim = player.dimension;
      WorldServer prevWorld = player.mcServer.worldServerForDimension(prevDim);
      WorldServer newWorld = player.mcServer.worldServerForDimension(dim);
      player.dimension = dim;
      if (newWorld == null) {
         return false;
      } else {
         ServerConfigurationManager man = player.mcServer.getConfigurationManager();
         NetHandlerPlayServer net = player.playerNetServerHandler;
         net.sendPacket(
            new S07PacketRespawn(
               player.dimension, player.worldObj.difficultySetting, newWorld.getWorldInfo().getTerrainType(), player.theItemInWorldManager.getGameType()
            )
         );
         prevWorld.removePlayerEntityDangerously(player);
         player.isDead = false;
         if (player.isEntityAlive()) {
            player.setLocationAndAngles(x, y, z, player.rotationYaw, player.rotationPitch);
            newWorld.spawnEntityInWorld(player);
            newWorld.updateEntityWithOptionalForce(player, false);
         }

         player.setWorld(newWorld);
         man.func_72375_a(player, prevWorld);
         net.setPlayerLocation(player.posX, player.posY, player.posZ, player.rotationYaw, player.rotationPitch);
         player.theItemInWorldManager.setWorld(newWorld);
         man.updateTimeAndWeatherForPlayer(player, newWorld);
         man.syncPlayerInventory(player);

         for (PotionEffect potioneffect : player.getActivePotionEffects()) {
            player.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(player.getEntityId(), potioneffect));
         }

         FMLCommonHandler.instance().firePlayerChangedDimensionEvent(player, prevDim, dim);
         return true;
      }
   }

   public static boolean teleportEntityInterdimensionally(Entity oldEntity, double x, double y, double z, int dim) {
      MinecraftServer minecraftserver = MinecraftServer.getServer();
      WorldServer newWorld = minecraftserver.worldServerForDimension(dim);
      if (newWorld == null) {
         return false;
      } else {
         oldEntity.worldObj.removeEntity(oldEntity);
         oldEntity.isDead = false;
         Entity entity = EntityList.createEntityByName(EntityList.getEntityString(oldEntity), newWorld);
         if (entity != null) {
            entity.copyDataFrom(oldEntity, true);
            entity.setLocationAndAngles(x, y, z, entity.rotationYaw, entity.rotationPitch);
            newWorld.updateEntityWithOptionalForce(entity, false);
            entity.setWorld(newWorld);
            IChunkProvider provider = newWorld.getChunkProvider();
            provider.loadChunk((int)Math.floor(x) >> 4, (int)Math.floor(z) >> 4);
            newWorld.spawnEntityInWorld(entity);
         }

         oldEntity.isDead = true;
         newWorld.resetUpdateEntityTick();
         return true;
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
      return 1500000L;
   }
}
