package com.hbm.entity.missile;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.items.ModItems;
import com.hbm.world.WorldUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class EntityMissileTier4 extends EntityMissileBaseNT {
   public EntityMissileTier4(World world) {
      super(world);
   }

   public EntityMissileTier4(World world, float x, float y, float z, int a, int b) {
      super(world, x, y, z, a, b);
   }

   @Override
   public List<ItemStack> getDebris() {
      List<ItemStack> list = new ArrayList<>();
      list.add(new ItemStack(ModItems.plate_titanium, 16));
      list.add(new ItemStack(ModItems.plate_steel, 20));
      list.add(new ItemStack(ModItems.plate_aluminium, 12));
      list.add(new ItemStack(ModItems.thruster_large, 1));
      return list;
   }

   @Override
   public String getUnlocalizedName() {
      return "radar.target.tier4";
   }

   @Override
   public int getBlipLevel() {
      return 4;
   }

   @Override
   protected void spawnContrail() {
      byte rot = this.dataWatcher.getWatchableObjectByte(3);
      Vec3 thrust = Vec3.createVectorHelper(0.0, 0.0, 1.0);
      switch (rot) {
         case 2:
            thrust.rotateAroundY((float) (-Math.PI / 2));
            break;
         case 3:
            thrust.rotateAroundY((float) (-Math.PI * 3.0 / 2.0));
            break;
         case 4:
            thrust.rotateAroundY((float) -Math.PI);
      }

      thrust.rotateAroundY((this.rotationYaw + 90.0F) * (float) Math.PI / 180.0F);
      thrust.rotateAroundX(this.rotationPitch * (float) Math.PI / 180.0F);
      thrust.rotateAroundY(-(this.rotationYaw + 90.0F) * (float) Math.PI / 180.0F);
      this.spawnContrailWithOffset(thrust.xCoord, thrust.yCoord, thrust.zCoord);
      this.spawnContrailWithOffset(0.0, 0.0, 0.0);
      this.spawnContrailWithOffset(-thrust.xCoord, -thrust.zCoord, -thrust.zCoord);
   }

   public static class EntityMissileDoomsday extends EntityMissileTier4 {
      public EntityMissileDoomsday(World world) {
         super(world);
      }

      public EntityMissileDoomsday(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         WorldUtil.loadAndSpawnEntityInWorld(
            EntityNukeExplosionMK5.statFac(this.worldObj, BombConfig.missileRadius * 2, this.posX, this.posY, this.posZ).moreFallout(100)
         );
         EntityNukeTorex.statFacStandard(this.worldObj, this.posX, this.posY, this.posZ, BombConfig.missileRadius * 2);
      }

      @Override
      public List<ItemStack> getDebris() {
         return null;
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return null;
      }

      @Override
      public String getUnlocalizedName() {
         return "radar.target.doomsday";
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_doomsday);
      }
   }

   public static class EntityMissileDoomsdayRusted extends EntityMissileTier4.EntityMissileDoomsday {
      public EntityMissileDoomsdayRusted(World world) {
         super(world);
      }

      public EntityMissileDoomsdayRusted(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         WorldUtil.loadAndSpawnEntityInWorld(
            EntityNukeExplosionMK5.statFac(this.worldObj, BombConfig.missileRadius, this.posX, this.posY, this.posZ).moreFallout(100)
         );
         EntityNukeTorex.statFacStandard(this.worldObj, this.posX, this.posY, this.posZ, BombConfig.missileRadius);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_doomsday_rusted);
      }
   }

   public static class EntityMissileMirv extends EntityMissileTier4 {
      public EntityMissileMirv(World world) {
         super(world);
      }

      public EntityMissileMirv(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         WorldUtil.loadAndSpawnEntityInWorld(EntityNukeExplosionMK5.statFac(this.worldObj, BombConfig.missileRadius * 2, this.posX, this.posY, this.posZ));
         EntityNukeTorex.statFacStandard(this.worldObj, this.posX, this.posY, this.posZ, BombConfig.missileRadius * 2);
      }

      @Override
      public List<ItemStack> getDebris() {
         List<ItemStack> list = new ArrayList<>();
         list.add(new ItemStack(ModItems.plate_titanium, 16));
         list.add(new ItemStack(ModItems.plate_steel, 20));
         list.add(new ItemStack(ModItems.plate_aluminium, 12));
         list.add(new ItemStack(ModItems.thruster_large, 1));
         return list;
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_mirv);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_nuclear_cluster);
      }
   }

   public static class EntityMissileNuclear extends EntityMissileTier4 {
      public EntityMissileNuclear(World world) {
         super(world);
      }

      public EntityMissileNuclear(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         WorldUtil.loadAndSpawnEntityInWorld(EntityNukeExplosionMK5.statFac(this.worldObj, BombConfig.missileRadius, this.posX, this.posY, this.posZ));
         EntityNukeTorex.statFacStandard(this.worldObj, this.posX, this.posY, this.posZ, BombConfig.missileRadius);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_nuclear);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_nuclear);
      }
   }

   public static class EntityMissileVolcano extends EntityMissileTier4 {
      public EntityMissileVolcano(World world) {
         super(world);
      }

      public EntityMissileVolcano(World world, float x, float y, float z, int a, int b) {
         super(world, x, y, z, a, b);
      }

      @Override
      public void onMissileImpact(MovingObjectPosition mop) {
         ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 10.0F, true, true, true);

         for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
               for (int z = -1; z <= 1; z++) {
                  this.worldObj
                     .setBlock((int)Math.floor(this.posX + x), (int)Math.floor(this.posY + y), (int)Math.floor(this.posZ + z), ModBlocks.volcanic_lava_block);
               }
            }
         }

         this.worldObj.setBlock((int)Math.floor(this.posX), (int)Math.floor(this.posY), (int)Math.floor(this.posZ), ModBlocks.volcano_core);
      }

      @Override
      public ItemStack getDebrisRareDrop() {
         return new ItemStack(ModItems.warhead_volcano);
      }

      @Override
      public ItemStack getMissileItemForInfo() {
         return new ItemStack(ModItems.missile_volcano);
      }
   }
}
