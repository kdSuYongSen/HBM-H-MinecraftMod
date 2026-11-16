package com.hbm.entity.missile;

import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNT;
import com.hbm.items.ModItems;
import com.hbm.particle.helper.ExplosionCreator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class EntityMissileTier3 extends EntityMissileBaseNT {
   public EntityMissileTier3(World world) {
      super(world);
   }

   public EntityMissileTier3(World world, float x, float y, float z, int a, int b) {
      super(world, x, y, z, a, b);
   }

   @Override
   public List<ItemStack> getDebris() {
      List<ItemStack> list = new ArrayList<>();
      list.add(new ItemStack(ModItems.plate_steel, 16));
      list.add(new ItemStack(ModItems.plate_titanium, 10));
      list.add(new ItemStack(ModItems.thruster_large, 1));
      return list;
   }

   @Override
   public String getUnlocalizedName() {
      return "radar.target.tier3";
   }

   @Override
   public int getBlipLevel() {
      return 3;
   }

   @Override
   protected void spawnContrail() {
      Vec3 thrust = Vec3.createVectorHelper(0.0, 0.0, 0.5);
      thrust.rotateAroundY((this.rotationYaw + 90.0F) * (float) Math.PI / 180.0F);
      thrust.rotateAroundX(this.rotationPitch * (float) Math.PI / 180.0F);
      thrust.rotateAroundY(-(this.rotationYaw + 90.0F) * (float) Math.PI / 180.0F);
      this.spawnContrailWithOffset(thrust.xCoord, thrust.yCoord, thrust.zCoord);
      this.spawnContrailWithOffset(-thrust.zCoord, thrust.yCoord, thrust.xCoord);
      this.spawnContrailWithOffset(-thrust.xCoord, -thrust.zCoord, -thrust.zCoord);
      this.spawnContrailWithOffset(thrust.zCoord, -thrust.zCoord, -thrust.xCoord);
   }

   public static class EntityMissileBurst extends EntityMissileTier3 {
      public EntityMissileBurst(World world) {
         super(world);
      }

      public EntityMissileBurst(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         this.explodeStandard(50.0F, 48, false);
         ExplosionCreator.composeEffectLarge(this.worldObj, this.posX, this.posY, this.posZ);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_generic_large);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_burst);
      }
   }

   public static class EntityMissileDrill extends EntityMissileTier3 {
      public EntityMissileDrill(World world) {
         super(world);
      }

      public EntityMissileDrill(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         for (int i = 0; i < 30; i++) {
            ExplosionNT explosion = new ExplosionNT(this.worldObj, this, this.posX, this.posY - i, this.posZ, 10.0F);
            explosion.addAllAttrib(ExplosionNT.ExAttrib.ERRODE);
            explosion.explode();
         }

         ExplosionLarge.spawnParticles(this.worldObj, this.posX, this.posY, this.posZ, 25);
         ExplosionLarge.spawnShrapnels(this.worldObj, this.posX, this.posY, this.posZ, 12);
         ExplosionLarge.jolt(this.worldObj, this.posX, this.posY, this.posZ, 10.0, 50, 1.0);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_buster_large);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_drill);
      }
   }

   public static class EntityMissileInferno extends EntityMissileTier3 {
      public EntityMissileInferno(World world) {
         super(world);
      }

      public EntityMissileInferno(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         this.explodeStandard(50.0F, 48, true);
         ExplosionCreator.composeEffectLarge(this.worldObj, this.posX, this.posY, this.posZ);
         ExplosionChaos.igniteAllBlocks(this.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ, 10);
         ExplosionChaos.igniteFlammableBlocks(this.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ, 25);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_incendiary_large);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_inferno);
      }
   }

   public static class EntityMissileRain extends EntityMissileTier3 {
      public EntityMissileRain(World world) {
         super(world);
      }

      public EntityMissileRain(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
         this.isCluster = true;
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 25.0F, true);
         ExplosionChaos.cluster(
            this.worldObj, this.posX, this.posY, this.posZ, 100, this.rotationYaw, this.rotationPitch, (float) (Math.PI / 4), (float) (Math.PI / 4), 1.0F
         );
      }

      @Override
      public void cluster() {
         this.onMissileImpact(null);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_cluster_large);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_rain);
      }
   }
}
