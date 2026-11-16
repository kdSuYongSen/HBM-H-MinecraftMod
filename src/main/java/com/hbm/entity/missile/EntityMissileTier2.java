package com.hbm.entity.missile;

import com.hbm.entity.logic.EntityEMP;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.items.ModItems;
import com.hbm.particle.helper.ExplosionCreator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public abstract class EntityMissileTier2 extends EntityMissileBaseNT {
   public EntityMissileTier2(World world) {
      super(world);
   }

   public EntityMissileTier2(World world, float x, float y, float z, int a, int b) {
      super(world, x, y, z, a, b);
   }

   @Override
   public List<ItemStack> getDebris() {
      List<ItemStack> list = new ArrayList<>();
      list.add(new ItemStack(ModItems.plate_steel, 10));
      list.add(new ItemStack(ModItems.plate_titanium, 6));
      list.add(new ItemStack(ModItems.thruster_medium, 1));
      return list;
   }

   @Override
   public String getUnlocalizedName() {
      return "radar.target.tier2";
   }

   @Override
   public int getBlipLevel() {
      return 2;
   }

   public static class EntityMissileBusterStrong extends EntityMissileTier2 {
      public EntityMissileBusterStrong(World world) {
         super(world);
      }

      public EntityMissileBusterStrong(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         for (int i = 0; i < 20; i++) {
            this.worldObj.createExplosion(this, this.posX, this.posY - i, this.posZ, 7.5F, true);
         }

         ExplosionLarge.spawnParticles(this.worldObj, this.posX, this.posY, this.posZ, 8);
         ExplosionLarge.spawnShrapnels(this.worldObj, this.posX, this.posY, this.posZ, 8);
         ExplosionLarge.spawnRubble(this.worldObj, this.posX, this.posY, this.posZ, 8);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_buster_medium);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_buster_strong);
      }
   }

   public static class EntityMissileClusterStrong extends EntityMissileTier2 {
      public EntityMissileClusterStrong(World world) {
         super(world);
      }

      public EntityMissileClusterStrong(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
         this.isCluster = true;
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 15.0F, true);
         ExplosionChaos.cluster(
            this.worldObj, this.posX, this.posY, this.posZ, 50, this.rotationYaw, this.rotationPitch, (float) (Math.PI / 4), (float) (Math.PI / 4), 1.0F
         );
      }

      @Override
      public void cluster() {
         this.onMissileImpact(null);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_cluster_medium);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_cluster_strong);
      }
   }

   public static class EntityMissileEMPStrong extends EntityMissileTier2 {
      public EntityMissileEMPStrong(World world) {
         super(world);
      }

      public EntityMissileEMPStrong(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         EntityEMP emp = new EntityEMP(this.worldObj);
         emp.posX = this.posX;
         emp.posY = this.posY;
         emp.posZ = this.posZ;
         this.worldObj.spawnEntityInWorld(emp);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_generic_medium);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_emp_strong);
      }
   }

   public static class EntityMissileIncendiaryStrong extends EntityMissileTier2 {
      public EntityMissileIncendiaryStrong(World world) {
         super(world);
      }

      public EntityMissileIncendiaryStrong(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         this.explodeStandard(30.0F, 32, true);
         ExplosionCreator.composeEffectStandard(this.worldObj, this.posX, this.posY, this.posZ);
         ExplosionChaos.igniteFlammableBlocks(this.worldObj, (int)((float)this.posX + 0.5F), (int)((float)this.posY + 0.5F), (int)((float)this.posZ + 0.5F), 25);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_incendiary_medium);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_incendiary_strong);
      }
   }

   public static class EntityMissileStrong extends EntityMissileTier2 {
      public EntityMissileStrong(World world) {
         super(world);
      }

      public EntityMissileStrong(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         this.explodeStandard(30.0F, 32, false);
         ExplosionCreator.composeEffectStandard(this.worldObj, this.posX, this.posY, this.posZ);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_generic_medium);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_strong);
      }
   }
}
