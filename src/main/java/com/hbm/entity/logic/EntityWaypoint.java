package com.hbm.entity.logic;

import com.hbm.config.MobConfig;
import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.entity.mob.glyphid.EntityGlyphidNuclear;
import com.hbm.entity.mob.glyphid.EntityGlyphidScout;
import com.hbm.main.MainRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityWaypoint extends Entity {
   public int maxAge = 2400;
   public int radius = 3;
   public boolean highPriority = false;
   protected EntityWaypoint additional;
   boolean hasSpawned = false;
   AxisAlignedBB bb;

   public EntityWaypoint(World world) {
      super(world);
      this.isImmuneToFire = true;
      this.noClip = true;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(10, 0);
   }

   public void setHighPriority() {
      this.highPriority = true;
   }

   public int getWaypointType() {
      return this.dataWatcher.getWatchableObjectInt(10);
   }

   public void setAdditionalWaypoint(EntityWaypoint waypoint) {
      this.additional = waypoint;
   }

   public void setWaypointType(int waypointType) {
      this.dataWatcher.updateObject(10, waypointType);
   }

   public int getColor() {
      switch (this.getWaypointType()) {
         case 1:
            return 6268648;
         case 2:
         case 3:
            return 1210214;
         default:
            return 5662067;
      }
   }

   public void onEntityUpdate() {
      if (this.ticksExisted >= this.maxAge) {
         this.setDead();
      }

      this.bb = AxisAlignedBB.getBoundingBox(this.posX, this.posY, this.posZ, this.posX, this.posY, this.posZ).expand(this.radius, this.radius, this.radius);
      if (!this.worldObj.isRemote) {
         if (this.ticksExisted % 40 == 0) {
            for (Entity e : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.bb)) {
               if (e instanceof EntityGlyphid) {
                  EntityGlyphid bug = (EntityGlyphid)e;
                  if (this.additional != null && !this.hasSpawned) {
                     this.worldObj.spawnEntityInWorld(this.additional);
                     this.hasSpawned = true;
                  }

                  boolean exceptions = bug.getWaypoint() != this || e instanceof EntityGlyphidScout || e instanceof EntityGlyphidNuclear;
                  if (!exceptions) {
                     bug.setCurrentTask(this.getWaypointType(), this.additional);
                  }

                  if (this.getWaypointType() == 2) {
                     if (e instanceof EntityGlyphidScout) {
                        this.setDead();
                     }
                  } else {
                     this.setDead();
                  }
               }
            }
         }
      } else if (MobConfig.waypointDebug) {
         double x = this.bb.minX + (this.rand.nextDouble() - 0.5) * (this.bb.maxX - this.bb.minX);
         double y = this.bb.minY + this.rand.nextDouble() * (this.bb.maxY - this.bb.minY);
         double z = this.bb.minZ + (this.rand.nextDouble() - 0.5) * (this.bb.maxZ - this.bb.minZ);
         NBTTagCompound fx = new NBTTagCompound();
         fx.setString("type", "tower");
         fx.setFloat("lift", 0.5F);
         fx.setFloat("base", 0.75F);
         fx.setFloat("max", 2.0F);
         fx.setInteger("life", 50 + this.worldObj.rand.nextInt(10));
         fx.setInteger("color", this.getColor());
         fx.setDouble("posX", x);
         fx.setDouble("posY", y);
         fx.setDouble("posZ", z);
         MainRegistry.proxy.effectNT(fx);
      }
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.setWaypointType(nbt.getInteger("type"));
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("type", this.getWaypointType());
   }
}
