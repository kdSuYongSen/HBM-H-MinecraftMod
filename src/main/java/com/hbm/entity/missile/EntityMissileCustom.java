package com.hbm.entity.missile;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.entity.logic.IChunkLoader;
import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.handler.BulletConfigSyncingUtil;
import com.hbm.handler.MissileStruct;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.main.MainRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityMissileCustom extends EntityMissileBaseNT implements IChunkLoader {
   public float fuel;
   public float consumption;

   public EntityMissileCustom(World world) {
      super(world);
   }

   public EntityMissileCustom(World world, float x, float y, float z, int a, int b, MissileStruct template) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
      this.startX = (int)x;
      this.startZ = (int)z;
      this.targetX = a;
      this.targetZ = b;
      this.motionY = 2.0;
      Vec3 vector = Vec3.createVectorHelper(this.targetX - this.startX, 0.0, this.targetZ - this.startZ);
      this.accelXZ = this.decelY = 1.0 / vector.lengthVector();
      this.decelY *= 2.0;
      this.velocity = 0.0;
      this.dataWatcher.updateObject(9, Item.getIdFromItem(template.warhead));
      this.dataWatcher.updateObject(10, Item.getIdFromItem(template.fuselage));
      this.dataWatcher.updateObject(12, Item.getIdFromItem(template.thruster));
      if (template.fins != null) {
         this.dataWatcher.updateObject(11, Item.getIdFromItem(template.fins));
      } else {
         this.dataWatcher.updateObject(11, 0);
      }

      ItemCustomMissilePart fuselage = template.fuselage;
      ItemCustomMissilePart thruster = template.thruster;
      this.fuel = (Float)fuselage.attributes[1];
      this.consumption = (Float)thruster.attributes[1];
      this.setSize(1.5F, 1.5F);
   }

   @Override
   protected void killMissile() {
      if (!this.isDead) {
         this.setDead();
         ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 5.0F, true, false, true);
         ExplosionLarge.spawnShrapnelShower(this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 15, 0.075);
      }
   }

   @Override
   public void onUpdate() {
      ItemCustomMissilePart part = (ItemCustomMissilePart)Item.getItemById(this.dataWatcher.getWatchableObjectInt(9));
      ItemCustomMissilePart.WarheadType type = (ItemCustomMissilePart.WarheadType)part.attributes[0];
      if (type != null && type.updateCustom != null) {
         type.updateCustom.accept(this);
      }

      if (!this.worldObj.isRemote && this.hasPropulsion()) {
         this.fuel = this.fuel - this.consumption;
      }

      super.onUpdate();
   }

   @Override
   public boolean hasPropulsion() {
      return this.fuel > 0.0F;
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(8, this.health);
      this.dataWatcher.addObject(9, 0);
      this.dataWatcher.addObject(10, 0);
      this.dataWatcher.addObject(11, 0);
      this.dataWatcher.addObject(12, 0);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.fuel = nbt.getFloat("fuel");
      this.consumption = nbt.getFloat("consumption");
      this.dataWatcher.updateObject(9, nbt.getInteger("warhead"));
      this.dataWatcher.updateObject(10, nbt.getInteger("fuselage"));
      this.dataWatcher.updateObject(11, nbt.getInteger("fins"));
      this.dataWatcher.updateObject(12, nbt.getInteger("thruster"));
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setFloat("fuel", this.fuel);
      nbt.setFloat("consumption", this.consumption);
      nbt.setInteger("warhead", this.dataWatcher.getWatchableObjectInt(9));
      nbt.setInteger("fuselage", this.dataWatcher.getWatchableObjectInt(10));
      nbt.setInteger("fins", this.dataWatcher.getWatchableObjectInt(11));
      nbt.setInteger("thruster", this.dataWatcher.getWatchableObjectInt(12));
   }

   @Override
   protected void spawnContrail() {
      Vec3 v = Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ).normalize();
      String smoke = "";
      ItemCustomMissilePart part = (ItemCustomMissilePart)Item.getItemById(this.dataWatcher.getWatchableObjectInt(10));
      ItemCustomMissilePart.FuelType type = (ItemCustomMissilePart.FuelType)part.attributes[0];
      switch (type) {
         case BALEFIRE:
            smoke = "exBalefire";
            break;
         case HYDROGEN:
            smoke = "exHydrogen";
            break;
         case KEROSENE:
            smoke = "exKerosene";
            break;
         case SOLID:
            smoke = "exSolid";
         case XENON:
      }

      if (!smoke.isEmpty()) {
         for (int i = 0; i < this.velocity; i++) {
            NBTTagCompound data = new NBTTagCompound();
            data.setDouble("posX", this.posX - v.xCoord * i);
            data.setDouble("posY", this.posY - v.yCoord * i);
            data.setDouble("posZ", this.posZ - v.zCoord * i);
            data.setString("type", smoke);
            MainRegistry.proxy.effectNT(data);
         }
      }
   }

   @Override
   public void onMissileImpact(MovingObjectPosition mop) {
      ItemCustomMissilePart part = (ItemCustomMissilePart)Item.getItemById(this.dataWatcher.getWatchableObjectInt(9));
      ItemCustomMissilePart.WarheadType type = (ItemCustomMissilePart.WarheadType)part.attributes[0];
      float strength = (Float)part.attributes[1];
      if (type.impactCustom != null) {
         type.impactCustom.accept(this);
      } else {
         switch (type) {
            case HE:
               ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, strength, true, false, true);
               ExplosionLarge.jolt(this.worldObj, this.posX, this.posY, this.posZ, strength, (int)(strength * 50.0F), 0.25);
               break;
            case INC:
               ExplosionLarge.explodeFire(this.worldObj, this.posX, this.posY, this.posZ, strength, true, false, true);
               ExplosionLarge.jolt(this.worldObj, this.posX, this.posY, this.posZ, strength * 1.5, (int)(strength * 50.0F), 0.25);
            case CLUSTER:
            default:
               break;
            case BUSTER:
               ExplosionLarge.buster(
                  this.worldObj, this.posX, this.posY, this.posZ, Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ), strength, strength * 4.0F
               );
               break;
            case NUCLEAR:
            case TX:
               this.worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(this.worldObj, (int)strength, this.posX, this.posY, this.posZ));
               EntityNukeTorex.statFacStandard(this.worldObj, this.posX, this.posY, this.posZ, strength);
               break;
            case BALEFIRE:
               EntityBalefire bf = new EntityBalefire(this.worldObj);
               bf.posX = this.posX;
               bf.posY = this.posY;
               bf.posZ = this.posZ;
               bf.destructionRange = (int)strength;
               this.worldObj.spawnEntityInWorld(bf);
               EntityNukeTorex.statFacBale(this.worldObj, this.posX, this.posY, this.posZ, strength);
               break;
            case N2:
               this.worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFacNoRad(this.worldObj, (int)strength, this.posX, this.posY, this.posZ));
               EntityNukeTorex.statFacStandard(this.worldObj, this.posX, this.posY, this.posZ, strength);
               break;
            case TAINT:
               int r = (int)strength;

               for (int i = 0; i < r * 10; i++) {
                  int a = this.rand.nextInt(r) + (int)this.posX - (r / 2 - 1);
                  int b = this.rand.nextInt(r) + (int)this.posY - (r / 2 - 1);
                  int c = this.rand.nextInt(r) + (int)this.posZ - (r / 2 - 1);
                  Block block = this.worldObj.getBlock(a, b, c);
                  if (block.isNormalCube() && !block.isAir(this.worldObj, a, b, c)) {
                     this.worldObj.setBlock(a, b, c, ModBlocks.taint, this.rand.nextInt(3) + 4, 2);
                  }
               }
               break;
            case CLOUD:
               this.worldObj.playAuxSFX(2002, (int)Math.round(this.posX), (int)Math.round(this.posY), (int)Math.round(this.posZ), 0);
               ExplosionChaos.spawnPoisonCloud(this.worldObj, this.posX - this.motionX, this.posY - this.motionY, this.posZ - this.motionZ, 750, 2.5, 2);
               break;
            case TURBINE:
               ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 10.0F, true, false, true);
               int count = (int)strength;
               Vec3 vec = Vec3.createVectorHelper(0.5, 0.0, 0.0);

               for (int i = 0; i < count; i++) {
                  EntityBulletBaseNT blade = new EntityBulletBaseNT(this.worldObj, BulletConfigSyncingUtil.TURBINE);
                  blade.setPositionAndRotation(
                     this.posX - this.motionX, this.posY - this.motionY + this.rand.nextGaussian(), this.posZ - this.motionZ, 0.0F, 0.0F
                  );
                  blade.motionX = vec.xCoord;
                  blade.motionZ = vec.zCoord;
                  this.worldObj.spawnEntityInWorld(blade);
                  vec.rotateAroundY((float)((Math.PI * 2) / count));
               }
         }
      }
   }

   @Override
   public String getUnlocalizedName() {
      ItemCustomMissilePart part = (ItemCustomMissilePart)Item.getItemById(this.dataWatcher.getWatchableObjectInt(10));
      ItemCustomMissilePart.PartSize top = part.top;
      ItemCustomMissilePart.PartSize bottom = part.bottom;
      if (top == ItemCustomMissilePart.PartSize.SIZE_10 && bottom == ItemCustomMissilePart.PartSize.SIZE_10) {
         return "radar.target.custom10";
      } else if (top == ItemCustomMissilePart.PartSize.SIZE_10 && bottom == ItemCustomMissilePart.PartSize.SIZE_15) {
         return "radar.target.custom1015";
      } else if (top == ItemCustomMissilePart.PartSize.SIZE_15 && bottom == ItemCustomMissilePart.PartSize.SIZE_15) {
         return "radar.target.custom15";
      } else if (top == ItemCustomMissilePart.PartSize.SIZE_15 && bottom == ItemCustomMissilePart.PartSize.SIZE_20) {
         return "radar.target.custom1520";
      } else {
         return top == ItemCustomMissilePart.PartSize.SIZE_20 && bottom == ItemCustomMissilePart.PartSize.SIZE_20
            ? "radar.target.custom20"
            : "radar.target.custom";
      }
   }

   @Override
   public int getBlipLevel() {
      ItemCustomMissilePart part = (ItemCustomMissilePart)Item.getItemById(this.dataWatcher.getWatchableObjectInt(10));
      ItemCustomMissilePart.PartSize top = part.top;
      ItemCustomMissilePart.PartSize bottom = part.bottom;
      if (top == ItemCustomMissilePart.PartSize.SIZE_10 && bottom == ItemCustomMissilePart.PartSize.SIZE_10) {
         return 5;
      } else if (top == ItemCustomMissilePart.PartSize.SIZE_10 && bottom == ItemCustomMissilePart.PartSize.SIZE_15) {
         return 6;
      } else if (top == ItemCustomMissilePart.PartSize.SIZE_15 && bottom == ItemCustomMissilePart.PartSize.SIZE_15) {
         return 7;
      } else if (top == ItemCustomMissilePart.PartSize.SIZE_15 && bottom == ItemCustomMissilePart.PartSize.SIZE_20) {
         return 8;
      } else {
         return top == ItemCustomMissilePart.PartSize.SIZE_20 && bottom == ItemCustomMissilePart.PartSize.SIZE_20 ? 9 : 1;
      }
   }

   @Override
   public List<ItemStack> getDebris() {
      return new ArrayList<>();
   }

   @Override
   public ItemStack getDebrisRareDrop() {
      return null;
   }

   @Override
   public ItemStack getMissileItemForInfo() {
      return new ItemStack(ModItems.missile_custom);
   }
}
