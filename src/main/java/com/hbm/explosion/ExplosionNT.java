package com.hbm.explosion;

import com.hbm.blocks.ModBlocks;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

@Deprecated
public class ExplosionNT extends Explosion {
   public Set<ExplosionNT.ExAttrib> atttributes = new HashSet<>();
   private Random explosionRNG = new Random();
   private World worldObj;
   protected int resolution = 16;
   protected Map affectedEntities = new HashMap();
   @Deprecated
   public static final List<ExplosionNT.ExAttrib> nukeAttribs = Arrays.asList(
      ExplosionNT.ExAttrib.FIRE, ExplosionNT.ExAttrib.NOPARTICLE, ExplosionNT.ExAttrib.NOSOUND, ExplosionNT.ExAttrib.NODROP, ExplosionNT.ExAttrib.NOHURT
   );
   public static final HashMap<Block, Block> errosion = new HashMap<>();

   public ExplosionNT(World world, Entity exploder, double x, double y, double z, float strength) {
      super(world, exploder, x, y, z, strength);
      this.worldObj = world;
   }

   public ExplosionNT addAttrib(ExplosionNT.ExAttrib attrib) {
      this.atttributes.add(attrib);
      return this;
   }

   public ExplosionNT addAllAttrib(List<ExplosionNT.ExAttrib> attrib) {
      this.atttributes.addAll(attrib);
      return this;
   }

   public ExplosionNT addAllAttrib(ExplosionNT.ExAttrib... attrib) {
      for (ExplosionNT.ExAttrib a : attrib) {
         this.atttributes.add(a);
      }

      return this;
   }

   public ExplosionNT overrideResolution(int res) {
      this.resolution = res;
      return this;
   }

   public void explode() {
      this.doExplosionA();
      this.doExplosionB(false);
   }

   public void doExplosionA() {
      float f = this.explosionSize;
      HashSet hashset = new HashSet();

      for (int i = 0; i < this.resolution; i++) {
         for (int j = 0; j < this.resolution; j++) {
            for (int k = 0; k < this.resolution; k++) {
               if (i == 0 || i == this.resolution - 1 || j == 0 || j == this.resolution - 1 || k == 0 || k == this.resolution - 1) {
                  double d0 = i / (this.resolution - 1.0F) * 2.0F - 1.0F;
                  double d1 = j / (this.resolution - 1.0F) * 2.0F - 1.0F;
                  double d2 = k / (this.resolution - 1.0F) * 2.0F - 1.0F;
                  double dist = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                  d0 /= dist;
                  d1 /= dist;
                  d2 /= dist;
                  float remainingPower = this.explosionSize * (0.7F + this.worldObj.rand.nextFloat() * 0.6F);
                  double currentX = this.explosionX;
                  double currentY = this.explosionY;
                  double currentZ = this.explosionZ;

                  for (float step = 0.3F; remainingPower > 0.0F; remainingPower -= step * 0.75F) {
                     int xPos = MathHelper.floor_double(currentX);
                     int yPos = MathHelper.floor_double(currentY);
                     int zPos = MathHelper.floor_double(currentZ);
                     Block block = this.worldObj.getBlock(xPos, yPos, zPos);
                     if (block.getMaterial() != Material.air) {
                        float resistance = this.exploder != null
                           ? this.exploder.func_145772_a(this, this.worldObj, xPos, yPos, zPos, block)
                           : block.getExplosionResistance(this.exploder, this.worldObj, xPos, yPos, zPos, this.explosionX, this.explosionY, this.explosionZ);
                        remainingPower -= (resistance + 0.3F) * step;
                     }

                     if (block == Blocks.air
                        || !(remainingPower > 0.0F)
                        || this.exploder != null && !this.exploder.func_145774_a(this, this.worldObj, xPos, yPos, zPos, block, remainingPower)) {
                        if (this.has(ExplosionNT.ExAttrib.ERRODE) && errosion.containsKey(block)) {
                           hashset.add(new ChunkPosition(xPos, yPos, zPos));
                        }
                     } else {
                        hashset.add(new ChunkPosition(xPos, yPos, zPos));
                     }

                     currentX += d0 * step;
                     currentY += d1 * step;
                     currentZ += d2 * step;
                  }
               }
            }
         }
      }

      this.affectedBlockPositions.addAll(hashset);
      if (!this.has(ExplosionNT.ExAttrib.NOHURT)) {
         this.explosionSize *= 2.0F;
         int var29 = MathHelper.floor_double(this.explosionX - this.explosionSize - 1.0);
         int j = MathHelper.floor_double(this.explosionX + this.explosionSize + 1.0);
         int kx = MathHelper.floor_double(this.explosionY - this.explosionSize - 1.0);
         int i2 = MathHelper.floor_double(this.explosionY + this.explosionSize + 1.0);
         int l = MathHelper.floor_double(this.explosionZ - this.explosionSize - 1.0);
         int j2 = MathHelper.floor_double(this.explosionZ + this.explosionSize + 1.0);
         List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.exploder, AxisAlignedBB.getBoundingBox(var29, kx, l, j, i2, j2));
         ForgeEventFactory.onExplosionDetonate(this.worldObj, this, list, this.explosionSize);
         Vec3 vec3 = Vec3.createVectorHelper(this.explosionX, this.explosionY, this.explosionZ);

         for (int i1 = 0; i1 < list.size(); i1++) {
            Entity entity = (Entity)list.get(i1);
            double d4 = entity.getDistance(this.explosionX, this.explosionY, this.explosionZ) / this.explosionSize;
            if (d4 <= 1.0) {
               double currentX = entity.posX - this.explosionX;
               double currentY = entity.posY + entity.getEyeHeight() - this.explosionY;
               double currentZ = entity.posZ - this.explosionZ;
               double d9 = MathHelper.sqrt_double(currentX * currentX + currentY * currentY + currentZ * currentZ);
               if (d9 != 0.0) {
                  currentX /= d9;
                  currentY /= d9;
                  currentZ /= d9;
                  double d10 = this.worldObj.getBlockDensity(vec3, entity.boundingBox);
                  double d11 = (1.0 - d4) * d10;
                  entity.attackEntityFrom(setExplosionSource(this), (int)((d11 * d11 + d11) / 2.0 * 8.0 * this.explosionSize + 1.0));
                  double d8 = EnchantmentProtection.func_92092_a(entity, d11);
                  entity.motionX += currentX * d8;
                  entity.motionY += currentY * d8;
                  entity.motionZ += currentZ * d8;
                  if (entity instanceof EntityPlayer) {
                     this.affectedEntities.put((EntityPlayer)entity, Vec3.createVectorHelper(currentX * d11, currentY * d11, currentZ * d11));
                  }
               }
            }
         }

         this.explosionSize = f;
      }
   }

   public static DamageSource setExplosionSource(Explosion explosion) {
      return explosion != null && explosion.getExplosivePlacedBy() != null
         ? new EntityDamageSource("explosion.player", explosion.getExplosivePlacedBy()).setExplosion()
         : new DamageSource("explosion").setExplosion();
   }

   public void doExplosionB(boolean p_77279_1_) {
      if (!this.has(ExplosionNT.ExAttrib.NOSOUND)) {
         this.worldObj
            .playSoundEffect(
               this.explosionX,
               this.explosionY,
               this.explosionZ,
               "random.explode",
               4.0F,
               (1.0F + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.2F) * 0.7F
            );
      }

      if (!this.has(ExplosionNT.ExAttrib.NOPARTICLE)) {
         if (this.explosionSize >= 2.0F && this.isSmoking) {
            this.worldObj.spawnParticle("hugeexplosion", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
         } else {
            this.worldObj.spawnParticle("largeexplode", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
         }
      }

      if (this.isSmoking) {
         for (ChunkPosition chunkposition : this.affectedBlockPositions) {
            int i = chunkposition.chunkPosX;
            int j = chunkposition.chunkPosY;
            int k = chunkposition.chunkPosZ;
            Block block = this.worldObj.getBlock(i, j, k);
            if (!this.has(ExplosionNT.ExAttrib.NOPARTICLE)) {
               double d0 = i + this.worldObj.rand.nextFloat();
               double d1 = j + this.worldObj.rand.nextFloat();
               double d2 = k + this.worldObj.rand.nextFloat();
               double d3 = d0 - this.explosionX;
               double d4 = d1 - this.explosionY;
               double d5 = d2 - this.explosionZ;
               double d6 = MathHelper.sqrt_double(d3 * d3 + d4 * d4 + d5 * d5);
               d3 /= d6;
               d4 /= d6;
               d5 /= d6;
               double d7 = 0.5 / (d6 / this.explosionSize + 0.1);
               d7 *= this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 0.3F;
               d3 *= d7;
               d4 *= d7;
               d5 *= d7;
               this.worldObj
                  .spawnParticle(
                     "explode", (d0 + this.explosionX * 1.0) / 2.0, (d1 + this.explosionY * 1.0) / 2.0, (d2 + this.explosionZ * 1.0) / 2.0, d3, d4, d5
                  );
               this.worldObj.spawnParticle("smoke", d0, d1, d2, d3, d4, d5);
            }

            if (block.getMaterial() != Material.air) {
               boolean doesErrode = false;
               Block errodesInto = Blocks.air;
               if (this.has(ExplosionNT.ExAttrib.ERRODE) && this.explosionRNG.nextFloat() < 0.6F && errosion.containsKey(block)) {
                  doesErrode = true;
                  errodesInto = errosion.get(block);
               }

               if (block.canDropFromExplosion(this) && !this.has(ExplosionNT.ExAttrib.NODROP) && !doesErrode) {
                  float chance = 1.0F;
                  if (!this.has(ExplosionNT.ExAttrib.ALLDROP)) {
                     chance = 1.0F / this.explosionSize;
                  }

                  block.dropBlockAsItemWithChance(this.worldObj, i, j, k, this.worldObj.getBlockMetadata(i, j, k), chance, 0);
               }

               block.onBlockExploded(this.worldObj, i, j, k, this);
               if (block.isNormalCube()) {
                  if (doesErrode) {
                     this.worldObj.setBlock(i, j, k, errodesInto);
                  }

                  if (this.has(ExplosionNT.ExAttrib.DIGAMMA)) {
                     this.worldObj.setBlock(i, j, k, ModBlocks.ash_digamma);
                     if (this.explosionRNG.nextInt(5) == 0 && this.worldObj.getBlock(i, j + 1, k) == Blocks.air) {
                        this.worldObj.setBlock(i, j + 1, k, ModBlocks.fire_digamma);
                     }
                  } else if (this.has(ExplosionNT.ExAttrib.DIGAMMA_CIRCUIT)) {
                     if (i % 3 == 0 && k % 3 == 0) {
                        this.worldObj.setBlock(i, j, k, ModBlocks.pribris_digamma);
                     } else if ((i % 3 == 0 || k % 3 == 0) && this.explosionRNG.nextBoolean()) {
                        this.worldObj.setBlock(i, j, k, ModBlocks.pribris_digamma);
                     } else {
                        this.worldObj.setBlock(i, j, k, ModBlocks.ash_digamma);
                        if (this.explosionRNG.nextInt(5) == 0 && this.worldObj.getBlock(i, j + 1, k) == Blocks.air) {
                           this.worldObj.setBlock(i, j + 1, k, ModBlocks.fire_digamma);
                        }
                     }
                  } else if (this.has(ExplosionNT.ExAttrib.LAVA_V)) {
                     this.worldObj.setBlock(i, j, k, ModBlocks.volcanic_lava_block);
                  } else if (this.has(ExplosionNT.ExAttrib.LAVA_R)) {
                     this.worldObj.setBlock(i, j, k, ModBlocks.rad_lava_block);
                  }
               }
            }
         }
      }

      if (this.has(ExplosionNT.ExAttrib.FIRE) || this.has(ExplosionNT.ExAttrib.BALEFIRE) || this.has(ExplosionNT.ExAttrib.LAVA)) {
         for (ChunkPosition chunkposition : this.affectedBlockPositions) {
            int ix = chunkposition.chunkPosX;
            int jx = chunkposition.chunkPosY;
            int kx = chunkposition.chunkPosZ;
            Block blockx = this.worldObj.getBlock(ix, jx, kx);
            Block block1 = this.worldObj.getBlock(ix, jx - 1, kx);
            boolean shouldReplace = true;
            if (!this.has(ExplosionNT.ExAttrib.ALLMOD) && !this.has(ExplosionNT.ExAttrib.DIGAMMA)) {
               shouldReplace = this.explosionRNG.nextInt(3) == 0;
            }

            if (blockx.getMaterial() == Material.air && block1.func_149730_j() && shouldReplace) {
               if (this.has(ExplosionNT.ExAttrib.FIRE)) {
                  this.worldObj.setBlock(ix, jx, kx, Blocks.fire);
               } else if (this.has(ExplosionNT.ExAttrib.BALEFIRE)) {
                  this.worldObj.setBlock(ix, jx, kx, ModBlocks.balefire);
               } else if (this.has(ExplosionNT.ExAttrib.LAVA)) {
                  this.worldObj.setBlock(ix, jx, kx, Blocks.flowing_lava);
               }
            }
         }
      }
   }

   public Map func_77277_b() {
      return this.affectedEntities;
   }

   public EntityLivingBase getExplosivePlacedBy() {
      return this.exploder == null
         ? null
         : (
            this.exploder instanceof EntityTNTPrimed
               ? ((EntityTNTPrimed)this.exploder).getTntPlacedBy()
               : (this.exploder instanceof EntityLivingBase ? (EntityLivingBase)this.exploder : null)
         );
   }

   public boolean has(ExplosionNT.ExAttrib attrib) {
      return this.atttributes.contains(attrib);
   }

   static {
      errosion.put(ModBlocks.concrete, Blocks.gravel);
      errosion.put(ModBlocks.concrete_smooth, Blocks.gravel);
      errosion.put(ModBlocks.brick_concrete, ModBlocks.brick_concrete_broken);
      errosion.put(ModBlocks.brick_concrete_broken, Blocks.gravel);
   }

   public static enum ExAttrib {
      FIRE,
      BALEFIRE,
      DIGAMMA,
      DIGAMMA_CIRCUIT,
      LAVA,
      LAVA_V,
      LAVA_R,
      ERRODE,
      ALLMOD,
      ALLDROP,
      NODROP,
      NOPARTICLE,
      NOSOUND,
      NOHURT;
   }
}
