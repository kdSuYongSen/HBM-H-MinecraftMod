// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/CelestialTeleporter.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class CelestialTeleporter extends Teleporter {
   private final WorldServer sourceServer;
   private final WorldServer targetServer;
   private double x;
   private double y;
   private double z;
   private boolean grounded;
   private Entity entity;
   private static Queue<CelestialTeleporter> queue = new ArrayDeque<>();

   public CelestialTeleporter(WorldServer sourceServer, WorldServer targetServer, Entity entity, double x, double y, double z, boolean grounded) {
      super(targetServer);
      this.sourceServer = sourceServer;
      this.targetServer = targetServer;
      this.entity = entity;
      this.x = x;
      this.y = y;
      this.z = z;
      this.grounded = grounded;
   }

   public void placeInPortal(Entity entity, double ox, double oy, double oz, float yaw) {
      int ix = (int)this.x;
      int iy = (int)this.y;
      int iz = (int)this.z;
      if (this.grounded) {
         for (int i = this.targetServer.getHeight(); i > 0; i--) {
            if (this.targetServer.getBlock(ix, i, iz) != Blocks.air) {
               this.y = i + 5;
               break;
            }
         }
      } else {
         this.targetServer.getBlock(ix, MathHelper.clamp_int(iy, 1, 255), iz);
      }

      entity.setPosition(this.x, this.y, this.z);
   }

   private void runTeleport() {
      MinecraftServer mcServer = MinecraftServer.getServer();
      ServerConfigurationManager manager = mcServer.getConfigurationManager();
      if (this.entity.riddenByEntity instanceof EntityPlayerMP) {
         this.entity = this.entity.riddenByEntity;
      }

      int fromDimension = this.entity.dimension;
      this.entity.posX = this.x;
      this.entity.posZ = this.z;
      if (this.entity instanceof EntityPlayerMP) {
         EntityPlayerMP playerMP = (EntityPlayerMP)this.entity;
         Entity ridingEntity = this.entity.ridingEntity;
         manager.transferPlayerToDimension(playerMP, this.targetServer.provider.dimensionId, this);
         if (ridingEntity != null && !ridingEntity.isDead) {
            ridingEntity.dimension = fromDimension;
            ridingEntity.worldObj.removeEntity(ridingEntity);
            ridingEntity.isDead = false;
            manager.transferEntityToWorld(ridingEntity, fromDimension, this.sourceServer, this.targetServer, this);
            Entity newEntity = EntityList.createEntityByName(EntityList.getEntityString(ridingEntity), this.targetServer);
            if (newEntity != null) {
               newEntity.copyDataFrom(ridingEntity, true);
               newEntity.posX = this.x;
               newEntity.posZ = this.z;
               this.targetServer.spawnEntityInWorld(newEntity);
               newEntity.dimension = this.targetServer.provider.dimensionId;
            }

            ridingEntity.isDead = true;
            this.sourceServer.resetUpdateEntityTick();
            this.targetServer.resetUpdateEntityTick();
            playerMP.mountEntity(newEntity);
            if (newEntity instanceof EntityRideableRocket) {
               ((EntityRideableRocket)newEntity).setThrower(playerMP);
            }

            playerMP.setPositionAndUpdate(this.x, 900.0, this.z);
         }
      } else {
         this.entity.worldObj.removeEntity(this.entity);
         this.entity.isDead = false;
         manager.transferEntityToWorld(this.entity, fromDimension, this.sourceServer, this.targetServer, this);
         Entity newEntityx = EntityList.createEntityByName(EntityList.getEntityString(this.entity), this.targetServer);
         if (newEntityx != null) {
            newEntityx.copyDataFrom(this.entity, true);
            newEntityx.posX = this.x;
            newEntityx.posZ = this.z;
            this.targetServer.spawnEntityInWorld(newEntityx);
            newEntityx.dimension = this.targetServer.provider.dimensionId;
         }

         this.entity.isDead = true;
         this.sourceServer.resetUpdateEntityTick();
         this.targetServer.resetUpdateEntityTick();
      }
   }

   public static void runQueuedTeleport() {
      CelestialTeleporter teleporter = queue.poll();
      if (teleporter != null) {
         teleporter.runTeleport();
      }
   }

   public static void teleport(Entity entity, int dim, double x, double y, double z, boolean grounded) {
      if (entity.dimension != dim) {
         MinecraftServer mcServer = MinecraftServer.getServer();
         Side sidex = FMLCommonHandler.instance().getEffectiveSide();
         if (sidex == Side.SERVER) {
            WorldServer sourceServer = mcServer.worldServerForDimension(entity.dimension);
            WorldServer targetServer = mcServer.worldServerForDimension(dim);
            queue.add(new CelestialTeleporter(sourceServer, targetServer, entity, x, y, z, grounded));
         }
      }
   }
}
