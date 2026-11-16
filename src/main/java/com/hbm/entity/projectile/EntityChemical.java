package com.hbm.entity.projectile;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FT_Pheromone;
import com.hbm.inventory.fluid.trait.FT_Poison;
import com.hbm.inventory.fluid.trait.FT_Toxin;
import com.hbm.inventory.fluid.trait.FT_VentRadiation;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.FlameCreator;
import com.hbm.tileentity.IRepairable;
import com.hbm.util.ArmorUtil;
import com.hbm.util.CompatExternal;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.EnchantmentUtil;
import com.hbm.util.EntityDamageUtil;
import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityChemical extends EntityThrowableNT {
   public EntityChemical(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
   }

   public EntityChemical(World world, EntityLivingBase thrower, double sideOffset, double heightOffset, double frontOffset) {
      super(world, thrower);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
   }

   @Override
   protected void entityInit() {
      this.dataWatcher.addObject(10, new Integer(0));
   }

   public EntityChemical setFluid(FluidType fluid) {
      this.dataWatcher.updateObject(10, fluid.getID());
      return this;
   }

   public FluidType getType() {
      return Fluids.fromID(this.dataWatcher.getWatchableObjectInt(10));
   }

   @Override
   public void onUpdate() {
      if (!this.worldObj.isRemote) {
         if (this.ticksExisted > this.getMaxAge()) {
            this.setDead();
         }

         FluidType type = this.getType();
         if (type.hasTrait((Class<? extends FluidTrait>)Fluids.GASEOUS.getClass()) || type.hasTrait((Class<? extends FluidTrait>)Fluids.EVAP.getClass())) {
            double intensity = 1.0 - (double)this.ticksExisted / this.getMaxAge();

            for (Entity e : this.worldObj
               .getEntitiesWithinAABBExcludingEntity(this.thrower, this.boundingBox.expand(intensity * 2.5, intensity * 2.5, intensity * 2.5))) {
               this.affect(e, intensity);
            }
         }
      } else {
         FluidType type = this.getType();
         EntityChemical.ChemicalStyle style = this.getStyle();
         if (type == Fluids.BALEFIRE) {
            if (MainRegistry.proxy.me().getDistanceToEntity(this) < 100.0F) {
               FlameCreator.composeEffectClient(this.worldObj, this.posX, this.posY - 0.125, this.posZ, FlameCreator.META_BALEFIRE);
            }
         } else if (style == EntityChemical.ChemicalStyle.LIQUID) {
            Color color = new Color(type.getColor());
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "colordust");
            data.setDouble("posX", this.posX);
            data.setDouble("posY", this.posY);
            data.setDouble("posZ", this.posZ);
            data.setDouble("mX", this.motionX + this.worldObj.rand.nextGaussian() * 0.05);
            data.setDouble("mY", this.motionY - 0.2 + this.worldObj.rand.nextGaussian() * 0.05);
            data.setDouble("mZ", this.motionZ + this.worldObj.rand.nextGaussian() * 0.05);
            data.setFloat("r", color.getRed() / 255.0F);
            data.setFloat("g", color.getGreen() / 255.0F);
            data.setFloat("b", color.getBlue() / 255.0F);
            MainRegistry.proxy.effectNT(data);
         } else if (style == EntityChemical.ChemicalStyle.BURNING && MainRegistry.proxy.me().getDistanceToEntity(this) < 100.0F) {
            FlameCreator.composeEffectClient(this.worldObj, this.posX, this.posY - 0.125, this.posZ, FlameCreator.META_FIRE);
         }
      }

      super.onUpdate();
   }

   protected void affect(Entity e, double intensity) {
      EntityChemical.ChemicalStyle style = this.getStyle();
      FluidType type = this.getType();
      EntityLivingBase living = e instanceof EntityLivingBase ? (EntityLivingBase)e : null;
      if (style == EntityChemical.ChemicalStyle.LIQUID || style == EntityChemical.ChemicalStyle.BURNING) {
         intensity = 1.0;
      }

      if (style == EntityChemical.ChemicalStyle.AMAT) {
         EntityDamageUtil.attackEntityFromIgnoreIFrame(e, ModDamageSource.radiation, 1.0F);
         if (living != null) {
            ContaminationUtil.contaminate(
               living, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 50.0F * (float)intensity
            );
            return;
         }
      }

      if (style == EntityChemical.ChemicalStyle.LIGHTNING) {
         EntityDamageUtil.attackEntityFromIgnoreIFrame(e, ModDamageSource.electricity, 0.5F);
         if (living != null) {
            living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 9));
            living.addPotionEffect(new PotionEffect(Potion.weakness.id, 60, 9));
            return;
         }
      }

      if (type.temperature >= 100) {
         EntityDamageUtil.attackEntityFromIgnoreIFrame(e, this.getDamage("boil"), Math.min(0.25F + (type.temperature - 100) * 0.001F, 15.0F));
         if (type.temperature >= 500) {
            e.setFire(10);
         }
      }

      if (style == EntityChemical.ChemicalStyle.LIQUID || style == EntityChemical.ChemicalStyle.GAS) {
         if (type.temperature < -20 && living != null) {
            EntityDamageUtil.attackEntityFromIgnoreIFrame(e, this.getDamage("boil"), Math.min(0.25F + -type.temperature * 0.01F, 2.0F));
         }

         if (type.hasTrait((Class<? extends FluidTrait>)Fluids.DELICIOUS.getClass()) && living != null && living.isEntityAlive()) {
            living.heal(2.0F * (float)intensity);
         }
      }

      if (style == EntityChemical.ChemicalStyle.LIQUID) {
         if (type.hasTrait(FT_Flammable.class) && living != null) {
            HbmLivingProps.setOil(living, 300);
         }

         if (type.hasTrait((Class<? extends FluidTrait>)Fluids.DELICIOUS.getClass()) && living != null && living.isEntityAlive()) {
            living.heal(2.0F * (float)intensity);
         }
      }

      if (this.isExtinguishing()) {
         e.extinguish();
      }

      if (style == EntityChemical.ChemicalStyle.BURNING) {
         FT_Combustible trait = type.getTrait(FT_Combustible.class);
         EntityDamageUtil.attackEntityFromIgnoreIFrame(
            e, this.getDamage("flamethrower"), 0.2F + (trait != null ? Math.min((float)trait.getCombustionEnergy() / 100000.0F, 15.0F) : 0.0F)
         );
         e.setFire(5);
      }

      if (style == EntityChemical.ChemicalStyle.GASFLAME) {
         FT_Flammable flammable = type.getTrait(FT_Flammable.class);
         FT_Combustible combustible = type.getTrait(FT_Combustible.class);
         float heat = Math.max(
            flammable != null ? (float)flammable.getHeatEnergy() / 50000.0F : 0.0F,
            combustible != null ? Math.min((float)combustible.getCombustionEnergy() / 100000.0F, 15.0F) : 0.0F
         );
         heat = (float)(heat * intensity);
         EntityDamageUtil.attackEntityFromIgnoreIFrame(e, this.getDamage("flamethrower"), (0.2F + heat) * (float)intensity);
         e.setFire((int)Math.ceil(5.0 * intensity));
      }

      if (type.hasTrait(FT_Corrosive.class)) {
         FT_Corrosive trait = type.getTrait(FT_Corrosive.class);
         if (living != null) {
            EntityDamageUtil.attackEntityFromIgnoreIFrame(living, this.getDamage("acidPlayer"), trait.getRating() / 50.0F);

            for (int i = 0; i < 4; i++) {
               ArmorUtil.damageSuit(living, i, trait.getRating() / 40);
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

         ChunkRadiationManager.proxy
            .incrementRad(this.worldObj, (int)Math.floor(e.posX), (int)Math.floor(e.posY), (int)Math.floor(e.posZ), trait.getRadPerMB() * 5.0F);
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

      if (type.hasTrait(FT_Pheromone.class)) {
         FT_Pheromone pheromone = type.getTrait(FT_Pheromone.class);
         if (living != null) {
            living.addPotionEffect(new PotionEffect(Potion.resistance.id, 2400, 2));
            living.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 6000, 1));
            living.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 2400, 4));
            if (living instanceof EntityGlyphid && pheromone.getType() == 1) {
               living.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 6000, 4));
               living.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 1200, 0));
               living.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, 1200, 19));
            } else if (living instanceof EntityPlayer && pheromone.getType() == 2) {
               living.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 2400, 2));
            }
         }
      }

      if (type == Fluids.XPJUICE && e instanceof EntityPlayer) {
         EnchantmentUtil.addExperience((EntityPlayer)e, 1, false);
         this.setDead();
      }

      if (type == Fluids.ENDERJUICE) {
         this.teleportRandomly(e);
      }
   }

   protected boolean isExtinguishing() {
      return this.getStyle() == EntityChemical.ChemicalStyle.LIQUID && this.getType().temperature < 50 && !this.getType().hasTrait(FT_Flammable.class);
   }

   protected IRepairable.EnumExtinguishType getExtinguishingType(FluidType type) {
      return type == Fluids.CARBONDIOXIDE
         ? IRepairable.EnumExtinguishType.CO2
         : (type != Fluids.WATER && type != Fluids.HEAVYWATER && type != Fluids.COOLANT ? null : IRepairable.EnumExtinguishType.WATER);
   }

   protected DamageSource getDamage(String name) {
      return (DamageSource)(this.thrower != null ? new EntityDamageSourceIndirect(name, this, this.thrower) : new DamageSource(name));
   }

   public boolean teleportRandomly(Entity e) {
      double x = this.posX + (this.rand.nextDouble() - 0.5) * 64.0;
      double y = this.posY + (this.rand.nextInt(64) - 32);
      double z = this.posZ + (this.rand.nextDouble() - 0.5) * 64.0;
      return this.teleportTo(e, x, y, z);
   }

   public boolean teleportTo(Entity e, double x, double y, double z) {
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
         return false;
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
         return true;
      }
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (!this.worldObj.isRemote) {
         if (mop.typeOfHit == MovingObjectType.ENTITY) {
            this.affect(mop.entityHit, 1.0 - (double)this.ticksExisted / this.getMaxAge());
         }

         if (mop.typeOfHit == MovingObjectType.BLOCK) {
            FluidType type = this.getType();
            int x = mop.blockX;
            int y = mop.blockY;
            int z = mop.blockZ;
            if (type.hasTrait(FT_VentRadiation.class)) {
               FT_VentRadiation trait = type.getTrait(FT_VentRadiation.class);
               ChunkRadiationManager.proxy.incrementRad(this.worldObj, mop.blockX, mop.blockY, mop.blockZ, trait.getRadPerMB() * 5.0F);
            }

            EntityChemical.ChemicalStyle style = this.getStyle();
            if (style == EntityChemical.ChemicalStyle.BURNING || style == EntityChemical.ChemicalStyle.GASFLAME) {
               for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                  Block fire = (Block)(type == Fluids.BALEFIRE ? ModBlocks.balefire : Blocks.fire);
                  if (this.worldObj
                     .getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)
                     .isAir(this.worldObj, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)) {
                     this.worldObj.setBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, fire);
                  }
               }
            }

            if (style == EntityChemical.ChemicalStyle.BURNING || style == EntityChemical.ChemicalStyle.GASFLAME) {
               for (ForgeDirection dirx : ForgeDirection.VALID_DIRECTIONS) {
                  Block fire = (Block)(type == Fluids.BALEFIRE ? ModBlocks.balefire : Blocks.fire);
                  if (this.worldObj
                     .getBlock(x + dirx.offsetX, y + dirx.offsetY, z + dirx.offsetZ)
                     .isAir(this.worldObj, x + dirx.offsetX, y + dirx.offsetY, z + dirx.offsetZ)) {
                     this.worldObj.setBlock(x + dirx.offsetX, y + dirx.offsetY, z + dirx.offsetZ, fire);
                  }
               }
            }

            if (this.isExtinguishing()) {
               for (ForgeDirection dirxx : ForgeDirection.VALID_DIRECTIONS) {
                  if (this.worldObj.getBlock(x + dirxx.offsetX, y + dirxx.offsetY, z + dirxx.offsetZ) == Blocks.fire) {
                     this.worldObj.setBlock(x + dirxx.offsetX, y + dirxx.offsetY, z + dirxx.offsetZ, Blocks.air);
                  }
               }
            }

            IRepairable.EnumExtinguishType fext = this.getExtinguishingType(type);
            if (fext != null) {
               TileEntity core = CompatExternal.getCoreFromPos(this.worldObj, x, y, z);
               if (core instanceof IRepairable) {
                  ((IRepairable)core).tryExtinguish(this.worldObj, x, y, z, fext);
               }

               if (fext == IRepairable.EnumExtinguishType.WATER && style == EntityChemical.ChemicalStyle.LIQUID) {
                  for (int i = -2; i <= 2; i++) {
                     for (int j = 0; j <= 1; j++) {
                        for (int k = -2; k <= 2; k++) {
                           if (this.worldObj.getBlock(x + i, y + j, z + k) == ModBlocks.fallout) {
                              this.worldObj.setBlock(x + i, y + j, z + k, Blocks.air);
                           }
                        }
                     }
                  }
               }
            }

            if (type == Fluids.SEEDSLURRY) {
               for (int i = -1; i <= 1; i++) {
                  for (int j = -1; j <= 1; j++) {
                     for (int kx = -1; kx <= 1; kx++) {
                        Block block = this.worldObj.getBlock(x + i, y + j, z + kx);
                        if ((block == Blocks.dirt || block == ModBlocks.waste_earth || block == ModBlocks.dirt_dead || block == ModBlocks.dirt_oily)
                           && this.worldObj.getBlockLightValue(x + i, y + j + 1, z + kx) >= 9
                           && this.worldObj.getBlockLightOpacity(x + i, y + j + 1, z + kx) <= 2) {
                           this.worldObj.setBlock(x + i, y + j, z + kx, Blocks.grass);
                        }

                        int meta = this.worldObj.getBlockMetadata(x + i, y + j, z + kx);
                        if (block == Blocks.cobblestone) {
                           this.worldObj.setBlock(x + i, y + j, z + kx, Blocks.mossy_cobblestone);
                        }

                        if (block == Blocks.stonebrick && meta == 0) {
                           this.worldObj.setBlock(x + i, y + j, z + kx, Blocks.stonebrick, 1, 3);
                        }

                        if (block == ModBlocks.waste_earth) {
                           this.worldObj.setBlock(x + i, y + j, z + kx, Blocks.grass);
                        }

                        if (block == ModBlocks.brick_concrete) {
                           this.worldObj.setBlock(x + i, y + j, z + kx, ModBlocks.brick_concrete_mossy);
                        }

                        if (block == ModBlocks.concrete_brick_slab && meta % 8 == 0) {
                           this.worldObj.setBlock(x + i, y + j, z + kx, ModBlocks.concrete_brick_slab, meta + 1, 3);
                        }

                        if (block == ModBlocks.brick_concrete_stairs) {
                           this.worldObj.setBlock(x + i, y + j, z + kx, ModBlocks.brick_concrete_mossy_stairs, meta, 3);
                        }
                     }
                  }
               }
            }

            this.setDead();
         }
      }
   }

   @Override
   protected float getAirDrag() {
      EntityChemical.ChemicalStyle type = this.getStyle();
      if (type == EntityChemical.ChemicalStyle.AMAT) {
         return 1.0F;
      } else if (type == EntityChemical.ChemicalStyle.LIGHTNING) {
         return 1.0F;
      } else {
         return type == EntityChemical.ChemicalStyle.GAS ? 0.95F : 0.99F;
      }
   }

   @Override
   protected float getWaterDrag() {
      EntityChemical.ChemicalStyle type = this.getStyle();
      if (type == EntityChemical.ChemicalStyle.AMAT) {
         return 1.0F;
      } else if (type == EntityChemical.ChemicalStyle.LIGHTNING) {
         return 1.0F;
      } else {
         return type == EntityChemical.ChemicalStyle.GAS ? 1.0F : 0.8F;
      }
   }

   public int getMaxAge() {
      switch (this.getStyle()) {
         case AMAT:
            return 100;
         case LIGHTNING:
            return 5;
         case BURNING:
            return 600;
         case GAS:
            return 60;
         case GASFLAME:
            return 20;
         case LIQUID:
            return 600;
         default:
            return 100;
      }
   }

   @Override
   public double getGravityVelocity() {
      EntityChemical.ChemicalStyle type = this.getStyle();
      if (type == EntityChemical.ChemicalStyle.AMAT) {
         return 0.0;
      } else if (type == EntityChemical.ChemicalStyle.LIGHTNING) {
         return 0.0;
      } else if (type == EntityChemical.ChemicalStyle.GAS) {
         return 0.0;
      } else {
         return type == EntityChemical.ChemicalStyle.GASFLAME ? -0.01 : 0.03;
      }
   }

   public EntityChemical.ChemicalStyle getStyle() {
      return getStyleFromType(this.getType());
   }

   public static EntityChemical.ChemicalStyle getStyleFromType(FluidType type) {
      if (type == Fluids.IONGEL) {
         return EntityChemical.ChemicalStyle.LIGHTNING;
      } else if (type.isAntimatter()) {
         return EntityChemical.ChemicalStyle.AMAT;
      } else if (!type.hasTrait((Class<? extends FluidTrait>)Fluids.GASEOUS.getClass()) && !type.hasTrait((Class<? extends FluidTrait>)Fluids.EVAP.getClass())) {
         if (!type.hasTrait((Class<? extends FluidTrait>)Fluids.LIQUID.getClass())) {
            return EntityChemical.ChemicalStyle.NULL;
         } else {
            return type.hasTrait(FT_Combustible.class) ? EntityChemical.ChemicalStyle.BURNING : EntityChemical.ChemicalStyle.LIQUID;
         }
      } else {
         return !type.hasTrait(FT_Flammable.class) && !type.hasTrait(FT_Combustible.class)
            ? EntityChemical.ChemicalStyle.GAS
            : EntityChemical.ChemicalStyle.GASFLAME;
      }
   }

   public static enum ChemicalStyle {
      AMAT,
      LIGHTNING,
      LIQUID,
      GAS,
      GASFLAME,
      BURNING,
      NULL;
   }
}
