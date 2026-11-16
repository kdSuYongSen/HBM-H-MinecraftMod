package com.hbm.entity.effect;

import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FT_Pheromone;
import com.hbm.inventory.fluid.trait.FT_Poison;
import com.hbm.inventory.fluid.trait.FT_Toxin;
import com.hbm.inventory.fluid.trait.FT_VentRadiation;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.EntityDamageUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMist extends Entity {
   public int maxAge = 150;

   public EntityMist(World world) {
      super(world);
      this.noClip = true;
   }

   public EntityMist setArea(float width, float height) {
      this.dataWatcher.updateObject(11, width);
      this.dataWatcher.updateObject(12, height);
      return this;
   }

   public EntityMist setDuration(int duration) {
      this.maxAge = duration;
      return this;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(10, new Integer(0));
      this.dataWatcher.addObject(11, new Float(0.0F));
      this.dataWatcher.addObject(12, new Float(0.0F));
   }

   public EntityMist setType(FluidType fluid) {
      this.dataWatcher.updateObject(10, fluid.getID());
      return this;
   }

   public FluidType getType() {
      return Fluids.fromID(this.dataWatcher.getWatchableObjectInt(10));
   }

   public void onEntityUpdate() {
      float height = this.dataWatcher.getWatchableObjectFloat(12);
      this.yOffset = 0.0F;
      this.setSize(this.dataWatcher.getWatchableObjectFloat(11), height);
      this.setPosition(this.posX, this.posY, this.posZ);
      if (!this.worldObj.isRemote) {
         if (this.ticksExisted >= this.getMaxAge()) {
            this.setDead();
         }

         FluidType type = this.getType();
         if (type.hasTrait(FT_VentRadiation.class)) {
            FT_VentRadiation trait = type.getTrait(FT_VentRadiation.class);
            ChunkRadiationManager.proxy
               .incrementRad(this.worldObj, (int)Math.floor(this.posX), (int)Math.floor(this.posY), (int)Math.floor(this.posZ), trait.getRadPerMB() * 2.0F);
         }

         double intensity = 1.0 - (double)this.ticksExisted / this.getMaxAge();
         if (type.hasTrait(FT_Flammable.class) && this.isBurning()) {
            this.worldObj.createExplosion(this, this.posX, this.posY + height / 2.0F, this.posZ, (float)intensity * 15.0F, true);
            this.setDead();
            return;
         }

         AxisAlignedBB aabb = this.boundingBox.copy();

         for (Entity e : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, aabb.offset(-this.width / 2.0F, 0.0, -this.width / 2.0F))) {
            this.affect(e, intensity);
         }
      } else {
         for (int i = 0; i < 2; i++) {
            double x = this.boundingBox.minX + (this.rand.nextDouble() - 0.5) * (this.boundingBox.maxX - this.boundingBox.minX);
            double y = this.boundingBox.minY + this.rand.nextDouble() * (this.boundingBox.maxY - this.boundingBox.minY);
            double z = this.boundingBox.minZ + (this.rand.nextDouble() - 0.5) * (this.boundingBox.maxZ - this.boundingBox.minZ);
            NBTTagCompound fx = new NBTTagCompound();
            fx.setString("type", "tower");
            fx.setFloat("lift", 0.5F);
            fx.setFloat("base", 0.75F);
            fx.setFloat("max", 2.0F);
            fx.setInteger("life", 50 + this.worldObj.rand.nextInt(10));
            fx.setInteger("color", this.getType().getColor());
            fx.setDouble("posX", x);
            fx.setDouble("posY", y);
            fx.setDouble("posZ", z);
            MainRegistry.proxy.effectNT(fx);
         }
      }
   }

   protected void affect(Entity e, double intensity) {
      FluidType type = this.getType();
      EntityLivingBase living = e instanceof EntityLivingBase ? (EntityLivingBase)e : null;
      if (type.temperature >= 100) {
         EntityDamageUtil.attackEntityFromIgnoreIFrame(e, new DamageSource("boil"), 0.2F + (type.temperature - 100) * 0.02F);
         if (type.temperature >= 500) {
            e.setFire(10);
         }
      }

      if (type.temperature < -20 && living != null) {
         EntityDamageUtil.attackEntityFromIgnoreIFrame(e, new DamageSource("ice"), 0.2F + (type.temperature + 20) * -0.05F);
         living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 2));
         living.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 100, 4));
      }

      if (type.hasTrait((Class<? extends FluidTrait>)Fluids.DELICIOUS.getClass()) && living != null && living.isEntityAlive()) {
         living.heal(2.0F * (float)intensity);
      }

      if (type.hasTrait(FT_Flammable.class) && type.hasTrait(FluidTraitSimple.FT_Liquid.class) && living != null) {
         HbmLivingProps.setOil(living, 200);
      }

      if (this.isExtinguishing(type)) {
         e.extinguish();
      }

      if (type.hasTrait(FT_Corrosive.class)) {
         FT_Corrosive trait = type.getTrait(FT_Corrosive.class);
         if (living != null) {
            EntityDamageUtil.attackEntityFromIgnoreIFrame(living, ModDamageSource.acid, trait.getRating() / 60.0F);

            for (int i = 0; i < 4; i++) {
               ArmorUtil.damageSuit(living, i, trait.getRating() / 50);
            }
         }
      }

      if (type.hasTrait(FT_VentRadiation.class)) {
         FT_VentRadiation trait = type.getTrait(FT_VentRadiation.class);
         if (living != null) {
            ContaminationUtil.contaminate(
               living, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, trait.getRadPerMB() * 5.0F
            );
         }
      }

      if (type.hasTrait(FT_Poison.class)) {
         FT_Poison trait = type.getTrait(FT_Poison.class);
         if (living != null) {
            living.addPotionEffect(new PotionEffect(trait.isWithering() ? Potion.wither.id : Potion.poison.id, (int)(100.0 * intensity)));
         }
      }

      if (type.hasTrait(FT_Toxin.class)) {
         FT_Toxin trait = type.getTrait(FT_Toxin.class);
         if (living != null) {
            trait.affect(living, intensity);
         }
      }

      if (type == Fluids.ENDERJUICE && living != null) {
         this.teleportRandomly(living);
      }

      if (type.hasTrait(FT_Pheromone.class)) {
         FT_Pheromone pheromone = type.getTrait(FT_Pheromone.class);
         if (living != null && (living instanceof EntityGlyphid && pheromone.getType() == 1 || living instanceof EntityPlayer && pheromone.getType() == 2)) {
            int mult = pheromone.getType();
            living.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, mult * 60 * 20, 1));
            living.addPotionEffect(new PotionEffect(Potion.digSpeed.id, mult * 60 * 20, 1));
            living.addPotionEffect(new PotionEffect(Potion.regeneration.id, mult * 2 * 20, 0));
            living.addPotionEffect(new PotionEffect(Potion.resistance.id, mult * 60 * 20, 0));
            living.addPotionEffect(new PotionEffect(Potion.damageBoost.id, mult * 60 * 20, 1));
            living.addPotionEffect(new PotionEffect(Potion.fireResistance.id, mult * 60 * 20, 0));
         }
      }
   }

   protected boolean isExtinguishing(FluidType type) {
      return this.getType().temperature < 50 && !type.hasTrait(FT_Flammable.class);
   }

   public int getMaxAge() {
      return this.maxAge;
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.setType(Fluids.fromID(nbt.getInteger("type")));
      this.setArea(nbt.getFloat("width"), nbt.getFloat("height"));
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("type", this.getType().getID());
      nbt.setFloat("width", this.dataWatcher.getWatchableObjectFloat(11));
      nbt.setFloat("height", this.dataWatcher.getWatchableObjectFloat(12));
   }

   @SideOnly(Side.CLIENT)
   public boolean canRenderOnFire() {
      return false;
   }

   public void moveEntity(double x, double y, double z) {
   }

   public void addVelocity(double x, double y, double z) {
   }

   public void setPosition(double x, double y, double z) {
      if (this.ticksExisted == 0) {
         super.setPosition(x, y, z);
      }
   }

   public static EntityMist.SprayStyle getStyleFromType(FluidType type) {
      if (type.hasTrait(FluidTraitSimple.FT_Viscous.class)) {
         return EntityMist.SprayStyle.NULL;
      } else if (type.hasTrait(FluidTraitSimple.FT_Gaseous.class) || type.hasTrait(FluidTraitSimple.FT_Gaseous_ART.class)) {
         return EntityMist.SprayStyle.GAS;
      } else {
         return type.hasTrait(FluidTraitSimple.FT_Liquid.class) ? EntityMist.SprayStyle.MIST : EntityMist.SprayStyle.NULL;
      }
   }

   public void teleportRandomly(Entity e) {
      double x = this.posX + (this.rand.nextDouble() - 0.5) * 64.0;
      double y = this.posY + (this.rand.nextInt(64) - 32);
      double z = this.posZ + (this.rand.nextDouble() - 0.5) * 64.0;
      this.teleportTo(e, x, y, z);
   }

   public void teleportTo(Entity e, double x, double y, double z) {
      double targetX = e.posX;
      double targetY = e.posY;
      double targetZ = e.posZ;
      e.posX = x;
      e.posY = y;
      e.posZ = z;
      boolean flag = false;
      int i = MathHelper.floor_double(e.posX);
      int j = MathHelper.floor_double(e.posY);
      int k = MathHelper.floor_double(e.posZ);
      if (e.worldObj.blockExists(i, j, k)) {
         boolean flag1 = false;

         while (!flag1 && j > 0) {
            Block block = e.worldObj.getBlock(i, j - 1, k);
            if (block.getMaterial().blocksMovement()) {
               flag1 = true;
            } else {
               e.posY--;
               j--;
            }
         }

         if (flag1) {
            e.setPosition(e.posX, e.posY, e.posZ);
            if (e.worldObj.getCollidingBoundingBoxes(e, e.boundingBox).isEmpty() && !e.worldObj.isAnyLiquid(e.boundingBox)) {
               flag = true;
            }
         }
      }

      if (!flag) {
         e.setPosition(targetX, targetY, targetZ);
      } else {
         short short1 = 128;

         for (int l = 0; l < short1; l++) {
            double d6 = l / (short1 - 1.0);
            float f = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float f1 = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 0.2F;
            double d7 = targetX + (e.posX - targetX) * d6 + (this.rand.nextDouble() - 0.5) * e.width * 2.0;
            double d8 = targetY + (e.posY - targetY) * d6 + this.rand.nextDouble() * e.height;
            double d9 = targetZ + (e.posZ - targetZ) * d6 + (this.rand.nextDouble() - 0.5) * e.width * 2.0;
            e.worldObj.spawnParticle("portal", d7, d8, d9, f, f1, f2);
         }

         e.worldObj.playSoundEffect(targetX, targetY, targetZ, "mob.endermen.portal", 1.0F, 1.0F);
         e.playSound("mob.endermen.portal", 1.0F, 1.0F);
      }
   }

   public static enum SprayStyle {
      MIST,
      GAS,
      NULL;
   }
}
