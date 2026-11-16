package com.hbm.entity.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IMinecartCollisionHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.minecart.MinecartCollisionEvent;
import net.minecraftforge.event.entity.minecart.MinecartUpdateEvent;

public abstract class EntityMinecartModBase extends EntityMinecart {
   private boolean isInReverse;
   private String entityName;
   private static final int[][][] matrix = new int[][][]{
      {{0, 0, -1}, {0, 0, 1}},
      {{-1, 0, 0}, {1, 0, 0}},
      {{-1, -1, 0}, {1, 0, 0}},
      {{-1, 0, 0}, {1, -1, 0}},
      {{0, 0, -1}, {0, -1, 1}},
      {{0, -1, -1}, {0, 0, 1}},
      {{0, 0, 1}, {1, 0, 0}},
      {{0, 0, 1}, {-1, 0, 0}},
      {{0, 0, -1}, {-1, 0, 0}},
      {{0, 0, -1}, {1, 0, 0}}
   };
   private int turnProgress;
   private double minecartX;
   private double minecartY;
   private double minecartZ;
   private double minecartYaw;
   private double minecartPitch;
   @SideOnly(Side.CLIENT)
   private double velocityX;
   @SideOnly(Side.CLIENT)
   private double velocityY;
   @SideOnly(Side.CLIENT)
   private double velocityZ;
   public static float defaultMaxSpeedAirLateral = 0.4F;
   public static float defaultMaxSpeedAirVertical = -1.0F;
   public static double defaultDragAir = 0.95F;
   protected boolean canUseRail = true;
   protected boolean canBePushed = true;
   private static IMinecartCollisionHandler collisionHandler = null;
   protected float maxSpeedAirLateral = defaultMaxSpeedAirLateral;
   protected float maxSpeedAirVertical = defaultMaxSpeedAirVertical;
   protected double dragAir = defaultDragAir;

   public EntityMinecartModBase(World p_i1712_1_) {
      super(p_i1712_1_);
      this.preventEntitySpawning = true;
      this.setSize(0.98F, 0.7F);
      this.yOffset = this.height / 2.0F;
   }

   public static EntityMinecart createMinecart(World p_94090_0_, double p_94090_1_, double p_94090_3_, double p_94090_5_, int p_94090_7_) {
      switch (p_94090_7_) {
         case 1:
            return new EntityMinecartChest(p_94090_0_, p_94090_1_, p_94090_3_, p_94090_5_);
         case 2:
            return new EntityMinecartFurnace(p_94090_0_, p_94090_1_, p_94090_3_, p_94090_5_);
         case 3:
            return new EntityMinecartTNT(p_94090_0_, p_94090_1_, p_94090_3_, p_94090_5_);
         case 4:
            return new EntityMinecartMobSpawner(p_94090_0_, p_94090_1_, p_94090_3_, p_94090_5_);
         case 5:
            return new EntityMinecartHopper(p_94090_0_, p_94090_1_, p_94090_3_, p_94090_5_);
         case 6:
            return new EntityMinecartCommandBlock(p_94090_0_, p_94090_1_, p_94090_3_, p_94090_5_);
         default:
            return new EntityMinecartEmpty(p_94090_0_, p_94090_1_, p_94090_3_, p_94090_5_);
      }
   }

   protected boolean canTriggerWalking() {
      return false;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(1));
      this.dataWatcher.addObject(19, new Float(0.0F));
      this.dataWatcher.addObject(20, new Integer(0));
      this.dataWatcher.addObject(21, new Integer(6));
      this.dataWatcher.addObject(22, (byte)0);
      this.dataWatcher.addObject(23, new Integer(0));
      this.dataWatcher.addObject(24, new Integer(0));
   }

   public AxisAlignedBB getCollisionBox(Entity p_70114_1_) {
      if (getCollisionHandler() != null) {
         return getCollisionHandler().getCollisionBox(this, p_70114_1_);
      } else {
         return p_70114_1_.canBePushed() ? p_70114_1_.boundingBox : null;
      }
   }

   public AxisAlignedBB getBoundingBox() {
      return getCollisionHandler() != null ? getCollisionHandler().getBoundingBox(this) : null;
   }

   public boolean canBePushed() {
      return this.canBePushed;
   }

   public EntityMinecartModBase(World p_i1713_1_, double p_i1713_2_, double p_i1713_4_, double p_i1713_6_) {
      this(p_i1713_1_);
      this.setPosition(p_i1713_2_, p_i1713_4_, p_i1713_6_);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.prevPosX = p_i1713_2_;
      this.prevPosY = p_i1713_4_;
      this.prevPosZ = p_i1713_6_;
   }

   public double getMountedYOffset() {
      return this.height * 0.0 - 0.3F;
   }

   public boolean attackEntityFrom(DamageSource p_70097_1_, float p_70097_2_) {
      if (this.worldObj.isRemote || this.isDead) {
         return true;
      } else if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.setRollingDirection(-this.getRollingDirection());
         this.setRollingAmplitude(10);
         this.setBeenAttacked();
         this.setDamage(this.getDamage() + p_70097_2_ * 10.0F);
         boolean flag = p_70097_1_.getEntity() instanceof EntityPlayer && ((EntityPlayer)p_70097_1_.getEntity()).capabilities.isCreativeMode;
         if (flag || this.getDamage() > 40.0F) {
            if (this.riddenByEntity != null) {
               this.riddenByEntity.mountEntity(this);
            }

            if (flag && !this.hasCustomInventoryName()) {
               this.setDead();
            } else {
               this.killMinecart(p_70097_1_);
            }
         }

         return true;
      }
   }

   public void killMinecart(DamageSource p_94095_1_) {
      this.setDead();
      ItemStack itemstack = new ItemStack(Items.minecart, 1);
      if (this.entityName != null) {
         itemstack.setStackDisplayName(this.entityName);
      }

      this.entityDropItem(itemstack, 0.0F);
   }

   @SideOnly(Side.CLIENT)
   public void performHurtAnimation() {
      this.setRollingDirection(-this.getRollingDirection());
      this.setRollingAmplitude(10);
      this.setDamage(this.getDamage() + this.getDamage() * 10.0F);
   }

   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   public void setDead() {
      super.setDead();
   }

   public void onUpdate() {
      if (this.getRollingAmplitude() > 0) {
         this.setRollingAmplitude(this.getRollingAmplitude() - 1);
      }

      if (this.getDamage() > 0.0F) {
         this.setDamage(this.getDamage() - 1.0F);
      }

      if (this.posY < -64.0) {
         this.kill();
      }

      if (this.motionX < 0.0) {
         this.dataWatcher.updateObject(23, -1);
      }

      if (this.motionX > 0.0) {
         this.dataWatcher.updateObject(23, 1);
      }

      if (this.motionX == 0.0 && this.motionZ != 0.0) {
         this.dataWatcher.updateObject(23, 0);
      }

      if (this.motionZ < 0.0) {
         this.dataWatcher.updateObject(24, -1);
      }

      if (this.motionZ > 0.0) {
         this.dataWatcher.updateObject(24, 1);
      }

      if (this.motionZ == 0.0 && this.motionX != 0.0) {
         this.dataWatcher.updateObject(24, 0);
      }

      if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
         this.worldObj.theProfiler.startSection("portal");
         MinecraftServer minecraftserver = ((WorldServer)this.worldObj).func_73046_m();
         int i = this.getMaxInPortalTime();
         if (this.inPortal) {
            if (minecraftserver.getAllowNether()) {
               if (this.ridingEntity == null && this.portalCounter++ >= i) {
                  this.portalCounter = i;
                  this.timeUntilPortal = this.getPortalCooldown();
                  byte b0;
                  if (this.worldObj.provider.dimensionId == -1) {
                     b0 = 0;
                  } else {
                     b0 = -1;
                  }

                  this.travelToDimension(b0);
               }

               this.inPortal = false;
            }
         } else {
            if (this.portalCounter > 0) {
               this.portalCounter -= 4;
            }

            if (this.portalCounter < 0) {
               this.portalCounter = 0;
            }
         }

         if (this.timeUntilPortal > 0) {
            this.timeUntilPortal--;
         }

         this.worldObj.theProfiler.endSection();
      }

      if (this.worldObj.isRemote) {
         if (this.turnProgress > 0) {
            double d6 = this.posX + (this.minecartX - this.posX) / this.turnProgress;
            double d7 = this.posY + (this.minecartY - this.posY) / this.turnProgress;
            double d1 = this.posZ + (this.minecartZ - this.posZ) / this.turnProgress;
            double d3 = MathHelper.wrapAngleTo180_double(this.minecartYaw - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + d3 / this.turnProgress);
            this.rotationPitch = (float)(this.rotationPitch + (this.minecartPitch - this.rotationPitch) / this.turnProgress);
            this.turnProgress--;
            this.setPosition(d6, d7, d1);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         }
      } else {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionY -= 0.04F;
         int l = MathHelper.floor_double(this.posX);
         int ix = MathHelper.floor_double(this.posY);
         int i1 = MathHelper.floor_double(this.posZ);
         if (BlockRailBase.func_150049_b_(this.worldObj, l, ix - 1, i1)) {
            ix--;
         }

         double d0 = 0.4;
         Block block = this.worldObj.getBlock(l, ix, i1);
         if (this.canUseRail() && BlockRailBase.func_150051_a(block)) {
            float railMaxSpeed = ((BlockRailBase)block).getRailMaxSpeed(this.worldObj, this, l, ix, i1);
            double maxSpeed = Math.min(railMaxSpeed, this.getCurrentCartSpeedCapOnRail());
            this.func_145821_a(
               l, ix, i1, maxSpeed, this.getSlopeAdjustment(), block, ((BlockRailBase)block).getBasicRailMetadata(this.worldObj, this, l, ix, i1)
            );
            if (block == Blocks.activator_rail) {
               this.onActivatorRailPass(l, ix, i1, (this.worldObj.getBlockMetadata(l, ix, i1) & 8) != 0);
            }
         } else {
            this.func_94088_b(this.onGround ? d0 : this.getMaxSpeedAirLateral());
         }

         this.func_145775_I();
         this.rotationPitch = 0.0F;
         double d8 = this.prevPosX - this.posX;
         double d4 = this.prevPosZ - this.posZ;
         if (d8 * d8 + d4 * d4 > 0.001) {
            this.rotationYaw = (float)(Math.atan2(d4, d8) * 180.0 / Math.PI);
            if (this.isInReverse) {
               this.rotationYaw += 180.0F;
            }
         }

         double d5 = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
         if (d5 < -170.0 || d5 >= 170.0) {
            this.rotationYaw += 180.0F;
            this.isInReverse = !this.isInReverse;
         }

         this.setRotation(this.rotationYaw, this.rotationPitch);
         AxisAlignedBB box;
         if (getCollisionHandler() != null) {
            box = getCollisionHandler().getMinecartCollisionBox(this);
         } else {
            box = this.boundingBox.expand(0.2, 0.0, 0.2);
         }

         List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, box);
         if (list != null && !list.isEmpty()) {
            for (int k = 0; k < list.size(); k++) {
               Entity entity = (Entity)list.get(k);
               if (entity != this.riddenByEntity && entity.canBePushed() && entity instanceof EntityMinecart) {
                  entity.applyEntityCollision(this);
               }
            }
         }

         if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
            if (this.riddenByEntity.ridingEntity == this) {
               this.riddenByEntity.ridingEntity = null;
            }

            this.riddenByEntity = null;
         }

         MinecraftForge.EVENT_BUS.post(new MinecartUpdateEvent(this, l, ix, i1));
      }
   }

   public void onActivatorRailPass(int p_96095_1_, int p_96095_2_, int p_96095_3_, boolean p_96095_4_) {
   }

   protected void func_94088_b(double p_94088_1_) {
      if (this.motionX < -p_94088_1_) {
         this.motionX = -p_94088_1_;
      }

      if (this.motionX > p_94088_1_) {
         this.motionX = p_94088_1_;
      }

      if (this.motionZ < -p_94088_1_) {
         this.motionZ = -p_94088_1_;
      }

      if (this.motionZ > p_94088_1_) {
         this.motionZ = p_94088_1_;
      }

      double moveY = this.motionY;
      if (this.getMaxSpeedAirVertical() > 0.0F && this.motionY > this.getMaxSpeedAirVertical()) {
         moveY = this.getMaxSpeedAirVertical();
         if (Math.abs(this.motionX) < 0.3F && Math.abs(this.motionZ) < 0.3F) {
            moveY = 0.15F;
            this.motionY = moveY;
         }
      }

      if (this.onGround) {
         this.motionX *= 0.5;
         this.motionY *= 0.5;
         this.motionZ *= 0.5;
      }

      this.moveEntity(this.motionX, moveY, this.motionZ);
      if (!this.onGround) {
         this.motionX = this.motionX * this.getDragAir();
         this.motionY = this.motionY * this.getDragAir();
         this.motionZ = this.motionZ * this.getDragAir();
      }
   }

   protected void func_145821_a(int p_145821_1_, int p_145821_2_, int p_145821_3_, double p_145821_4_, double p_145821_6_, Block p_145821_8_, int p_145821_9_) {
      this.fallDistance = 0.0F;
      Vec3 vec3 = this.func_70489_a(this.posX, this.posY, this.posZ);
      this.posY = p_145821_2_;
      boolean flag = false;
      boolean flag1 = false;
      if (p_145821_8_ == Blocks.golden_rail) {
         flag = (this.worldObj.getBlockMetadata(p_145821_1_, p_145821_2_, p_145821_3_) & 8) != 0;
         flag1 = !flag;
      }

      if (((BlockRailBase)p_145821_8_).isPowered()) {
         p_145821_9_ &= 7;
      }

      if (p_145821_9_ >= 2 && p_145821_9_ <= 5) {
         this.posY = p_145821_2_ + 1;
      }

      if (p_145821_9_ == 2) {
         this.motionX -= p_145821_6_;
      }

      if (p_145821_9_ == 3) {
         this.motionX += p_145821_6_;
      }

      if (p_145821_9_ == 4) {
         this.motionZ += p_145821_6_;
      }

      if (p_145821_9_ == 5) {
         this.motionZ -= p_145821_6_;
      }

      int[][] aint = matrix[p_145821_9_];
      double d2 = aint[1][0] - aint[0][0];
      double d3 = aint[1][2] - aint[0][2];
      double d4 = Math.sqrt(d2 * d2 + d3 * d3);
      double d5 = this.motionX * d2 + this.motionZ * d3;
      if (d5 < 0.0) {
         d2 = -d2;
         d3 = -d3;
      }

      double d6 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      if (d6 > 2.0) {
         d6 = 2.0;
      }

      this.motionX = d6 * d2 / d4;
      this.motionZ = d6 * d3 / d4;
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase) {
         double d7 = ((EntityLivingBase)this.riddenByEntity).moveForward;
         if (d7 > 0.0) {
            double d8 = -Math.sin(this.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F);
            double d9 = Math.cos(this.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F);
            double d10 = this.motionX * this.motionX + this.motionZ * this.motionZ;
            if (d10 < 0.01) {
               this.motionX += d8 * 0.1;
               this.motionZ += d9 * 0.1;
               flag1 = false;
            }
         }
      }

      if (flag1 && this.shouldDoRailFunctions()) {
         double d7 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (d7 < 0.03) {
            this.motionX *= 0.0;
            this.motionY *= 0.0;
            this.motionZ *= 0.0;
         } else {
            this.motionX *= 0.5;
            this.motionY *= 0.0;
            this.motionZ *= 0.5;
         }
      }

      double d7 = 0.0;
      double d8 = p_145821_1_ + 0.5 + aint[0][0] * 0.5;
      double d9 = p_145821_3_ + 0.5 + aint[0][2] * 0.5;
      double d10 = p_145821_1_ + 0.5 + aint[1][0] * 0.5;
      double d11 = p_145821_3_ + 0.5 + aint[1][2] * 0.5;
      d2 = d10 - d8;
      d3 = d11 - d9;
      if (d2 == 0.0) {
         this.posX = p_145821_1_ + 0.5;
         d7 = this.posZ - p_145821_3_;
      } else if (d3 == 0.0) {
         this.posZ = p_145821_3_ + 0.5;
         d7 = this.posX - p_145821_1_;
      } else {
         double d12 = this.posX - d8;
         double d13 = this.posZ - d9;
         d7 = (d12 * d2 + d13 * d3) * 2.0;
      }

      this.posX = d8 + d2 * d7;
      this.posZ = d9 + d3 * d7;
      this.setPosition(this.posX, this.posY + this.yOffset, this.posZ);
      this.moveMinecartOnRail(p_145821_1_, p_145821_2_, p_145821_3_, p_145821_4_);
      if (aint[0][1] != 0 && MathHelper.floor_double(this.posX) - p_145821_1_ == aint[0][0] && MathHelper.floor_double(this.posZ) - p_145821_3_ == aint[0][2]) {
         this.setPosition(this.posX, this.posY + aint[0][1], this.posZ);
      } else if (aint[1][1] != 0
         && MathHelper.floor_double(this.posX) - p_145821_1_ == aint[1][0]
         && MathHelper.floor_double(this.posZ) - p_145821_3_ == aint[1][2]) {
         this.setPosition(this.posX, this.posY + aint[1][1], this.posZ);
      }

      this.applyDrag();
      Vec3 vec31 = this.func_70489_a(this.posX, this.posY, this.posZ);
      if (vec31 != null && vec3 != null) {
         double d14 = (vec3.yCoord - vec31.yCoord) * 0.05;
         d6 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (d6 > 0.0) {
            this.motionX = this.motionX / d6 * (d6 + d14);
            this.motionZ = this.motionZ / d6 * (d6 + d14);
         }

         this.setPosition(this.posX, vec31.yCoord, this.posZ);
      }

      int j1 = MathHelper.floor_double(this.posX);
      int i1 = MathHelper.floor_double(this.posZ);
      if (j1 != p_145821_1_ || i1 != p_145821_3_) {
         d6 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.motionX = d6 * (j1 - p_145821_1_);
         this.motionZ = d6 * (i1 - p_145821_3_);
      }

      if (this.shouldDoRailFunctions()) {
         ((BlockRailBase)p_145821_8_).onMinecartPass(this.worldObj, this, p_145821_1_, p_145821_2_, p_145821_3_);
      }

      if (flag && this.shouldDoRailFunctions()) {
         double d15 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (d15 > 0.01) {
            double d16 = 0.06;
            this.motionX = this.motionX + this.motionX / d15 * d16;
            this.motionZ = this.motionZ + this.motionZ / d15 * d16;
         } else if (p_145821_9_ == 1) {
            if (this.worldObj.getBlock(p_145821_1_ - 1, p_145821_2_, p_145821_3_).isNormalCube()) {
               this.motionX = 0.02;
            } else if (this.worldObj.getBlock(p_145821_1_ + 1, p_145821_2_, p_145821_3_).isNormalCube()) {
               this.motionX = -0.02;
            }
         } else if (p_145821_9_ == 0) {
            if (this.worldObj.getBlock(p_145821_1_, p_145821_2_, p_145821_3_ - 1).isNormalCube()) {
               this.motionZ = 0.02;
            } else if (this.worldObj.getBlock(p_145821_1_, p_145821_2_, p_145821_3_ + 1).isNormalCube()) {
               this.motionZ = -0.02;
            }
         }
      }
   }

   protected void applyDrag() {
      if (this.riddenByEntity != null) {
         this.motionX *= 0.997F;
         this.motionY *= 0.0;
         this.motionZ *= 0.997F;
      } else {
         this.motionX *= 0.96F;
         this.motionY *= 0.0;
         this.motionZ *= 0.96F;
      }
   }

   @SideOnly(Side.CLIENT)
   public Vec3 func_70495_a(double p_70495_1_, double p_70495_3_, double p_70495_5_, double p_70495_7_) {
      int i = MathHelper.floor_double(p_70495_1_);
      int j = MathHelper.floor_double(p_70495_3_);
      int k = MathHelper.floor_double(p_70495_5_);
      if (BlockRailBase.func_150049_b_(this.worldObj, i, j - 1, k)) {
         j--;
      }

      Block block = this.worldObj.getBlock(i, j, k);
      if (!BlockRailBase.func_150051_a(block)) {
         return null;
      } else {
         int l = ((BlockRailBase)block).getBasicRailMetadata(this.worldObj, this, i, j, k);
         p_70495_3_ = j;
         if (l >= 2 && l <= 5) {
            p_70495_3_ = j + 1;
         }

         int[][] aint = matrix[l];
         double d4 = aint[1][0] - aint[0][0];
         double d5 = aint[1][2] - aint[0][2];
         double d6 = Math.sqrt(d4 * d4 + d5 * d5);
         d4 /= d6;
         d5 /= d6;
         p_70495_1_ += d4 * p_70495_7_;
         p_70495_5_ += d5 * p_70495_7_;
         if (aint[0][1] != 0 && MathHelper.floor_double(p_70495_1_) - i == aint[0][0] && MathHelper.floor_double(p_70495_5_) - k == aint[0][2]) {
            p_70495_3_ += aint[0][1];
         } else if (aint[1][1] != 0 && MathHelper.floor_double(p_70495_1_) - i == aint[1][0] && MathHelper.floor_double(p_70495_5_) - k == aint[1][2]) {
            p_70495_3_ += aint[1][1];
         }

         return this.func_70489_a(p_70495_1_, p_70495_3_, p_70495_5_);
      }
   }

   public Vec3 func_70489_a(double p_70489_1_, double p_70489_3_, double p_70489_5_) {
      int i = MathHelper.floor_double(p_70489_1_);
      int j = MathHelper.floor_double(p_70489_3_);
      int k = MathHelper.floor_double(p_70489_5_);
      if (BlockRailBase.func_150049_b_(this.worldObj, i, j - 1, k)) {
         j--;
      }

      Block block = this.worldObj.getBlock(i, j, k);
      if (BlockRailBase.func_150051_a(block)) {
         int l = ((BlockRailBase)block).getBasicRailMetadata(this.worldObj, this, i, j, k);
         p_70489_3_ = j;
         if (l >= 2 && l <= 5) {
            p_70489_3_ = j + 1;
         }

         int[][] aint = matrix[l];
         double d3 = 0.0;
         double d4 = i + 0.5 + aint[0][0] * 0.5;
         double d5 = j + 0.5 + aint[0][1] * 0.5;
         double d6 = k + 0.5 + aint[0][2] * 0.5;
         double d7 = i + 0.5 + aint[1][0] * 0.5;
         double d8 = j + 0.5 + aint[1][1] * 0.5;
         double d9 = k + 0.5 + aint[1][2] * 0.5;
         double d10 = d7 - d4;
         double d11 = (d8 - d5) * 2.0;
         double d12 = d9 - d6;
         if (d10 == 0.0) {
            p_70489_1_ = i + 0.5;
            d3 = p_70489_5_ - k;
         } else if (d12 == 0.0) {
            p_70489_5_ = k + 0.5;
            d3 = p_70489_1_ - i;
         } else {
            double d13 = p_70489_1_ - d4;
            double d14 = p_70489_5_ - d6;
            d3 = (d13 * d10 + d14 * d12) * 2.0;
         }

         p_70489_1_ = d4 + d10 * d3;
         p_70489_3_ = d5 + d11 * d3;
         p_70489_5_ = d6 + d12 * d3;
         if (d11 < 0.0) {
            p_70489_3_++;
         }

         if (d11 > 0.0) {
            p_70489_3_ += 0.5;
         }

         return Vec3.createVectorHelper(p_70489_1_, p_70489_3_, p_70489_5_);
      } else {
         return null;
      }
   }

   protected void readEntityFromNBT(NBTTagCompound p_70037_1_) {
      if (p_70037_1_.getBoolean("CustomDisplayTile")) {
         this.func_145819_k(p_70037_1_.getInteger("DisplayTile"));
         this.setDisplayTileData(p_70037_1_.getInteger("DisplayData"));
         this.setDisplayTileOffset(p_70037_1_.getInteger("DisplayOffset"));
      }

      if (p_70037_1_.hasKey("CustomName", 8) && p_70037_1_.getString("CustomName").length() > 0) {
         this.entityName = p_70037_1_.getString("CustomName");
      }
   }

   protected void writeEntityToNBT(NBTTagCompound p_70014_1_) {
      if (this.hasDisplayTile()) {
         p_70014_1_.setBoolean("CustomDisplayTile", true);
         p_70014_1_.setInteger("DisplayTile", this.func_145820_n().getMaterial() == Material.air ? 0 : Block.getIdFromBlock(this.func_145820_n()));
         p_70014_1_.setInteger("DisplayData", this.getDisplayTileData());
         p_70014_1_.setInteger("DisplayOffset", this.getDisplayTileOffset());
      }

      if (this.entityName != null && this.entityName.length() > 0) {
         p_70014_1_.setString("CustomName", this.entityName);
      }
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public void applyEntityCollision(Entity p_70108_1_) {
      MinecraftForge.EVENT_BUS.post(new MinecartCollisionEvent(this, p_70108_1_));
      if (getCollisionHandler() != null) {
         getCollisionHandler().onEntityCollision(this, p_70108_1_);
      } else {
         if (!this.worldObj.isRemote && p_70108_1_ != this.riddenByEntity) {
            if (p_70108_1_ instanceof EntityLivingBase
               && !(p_70108_1_ instanceof EntityPlayer)
               && !(p_70108_1_ instanceof EntityIronGolem)
               && this.canBeRidden()
               && this.motionX * this.motionX + this.motionZ * this.motionZ > 0.01
               && this.riddenByEntity == null
               && p_70108_1_.ridingEntity == null) {
               p_70108_1_.mountEntity(this);
            }

            double d0 = p_70108_1_.posX - this.posX;
            double d1 = p_70108_1_.posZ - this.posZ;
            double d2 = d0 * d0 + d1 * d1;
            if (d2 >= 1.0E-4F) {
               d2 = MathHelper.sqrt_double(d2);
               d0 /= d2;
               d1 /= d2;
               double d3 = 1.0 / d2;
               if (d3 > 1.0) {
                  d3 = 1.0;
               }

               d0 *= d3;
               d1 *= d3;
               d0 *= 0.1F;
               d1 *= 0.1F;
               d0 *= 1.0F - this.entityCollisionReduction;
               d1 *= 1.0F - this.entityCollisionReduction;
               d0 *= 0.5;
               d1 *= 0.5;
               if (p_70108_1_ instanceof EntityMinecart) {
                  double d4 = p_70108_1_.posX - this.posX;
                  double d5 = p_70108_1_.posZ - this.posZ;
                  Vec3 vec3 = Vec3.createVectorHelper(d4, 0.0, d5).normalize();
                  Vec3 vec31 = Vec3.createVectorHelper(
                        MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F), 0.0, MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F)
                     )
                     .normalize();
                  double d6 = Math.abs(vec3.dotProduct(vec31));
                  if (d6 < 0.8F) {
                     return;
                  }

                  double d7 = p_70108_1_.motionX + this.motionX;
                  double d8 = p_70108_1_.motionZ + this.motionZ;
                  if (((EntityMinecart)p_70108_1_).isPoweredCart() && !this.isPoweredCart()) {
                     this.motionX *= 0.2F;
                     this.motionZ *= 0.2F;
                     this.addVelocity(p_70108_1_.motionX - d0, 0.0, p_70108_1_.motionZ - d1);
                     p_70108_1_.motionX *= 0.95F;
                     p_70108_1_.motionZ *= 0.95F;
                  } else if (((EntityMinecart)p_70108_1_).isPoweredCart() && !this.isPoweredCart()) {
                     p_70108_1_.motionX *= 0.2F;
                     p_70108_1_.motionZ *= 0.2F;
                     p_70108_1_.addVelocity(this.motionX + d0, 0.0, this.motionZ + d1);
                     this.motionX *= 0.95F;
                     this.motionZ *= 0.95F;
                  } else {
                     d7 /= 2.0;
                     d8 /= 2.0;
                     this.motionX *= 0.2F;
                     this.motionZ *= 0.2F;
                     this.addVelocity(d7 - d0, 0.0, d8 - d1);
                     p_70108_1_.motionX *= 0.2F;
                     p_70108_1_.motionZ *= 0.2F;
                     p_70108_1_.addVelocity(d7 + d0, 0.0, d8 + d1);
                  }
               } else {
                  this.addVelocity(-d0, 0.0, -d1);
                  p_70108_1_.addVelocity(d0 / 4.0, 0.0, d1 / 4.0);
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotation2(double p_70056_1_, double p_70056_3_, double p_70056_5_, float p_70056_7_, float p_70056_8_, int p_70056_9_) {
      this.minecartX = p_70056_1_;
      this.minecartY = p_70056_3_;
      this.minecartZ = p_70056_5_;
      this.minecartYaw = p_70056_7_;
      this.minecartPitch = p_70056_8_;
      this.turnProgress = p_70056_9_ + 2;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   public void setDamage(float p_70492_1_) {
      this.dataWatcher.updateObject(19, p_70492_1_);
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double p_70016_1_, double p_70016_3_, double p_70016_5_) {
      this.velocityX = this.motionX = p_70016_1_;
      this.velocityY = this.motionY = p_70016_3_;
      this.velocityZ = this.motionZ = p_70016_5_;
   }

   public float getDamage() {
      return this.dataWatcher.getWatchableObjectFloat(19);
   }

   public void setRollingAmplitude(int p_70497_1_) {
      this.dataWatcher.updateObject(17, p_70497_1_);
   }

   public int getRollingAmplitude() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public void setRollingDirection(int p_70494_1_) {
      this.dataWatcher.updateObject(18, p_70494_1_);
   }

   public int getRollingDirection() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public abstract int getMinecartType();

   public Block func_145820_n() {
      if (!this.hasDisplayTile()) {
         return this.func_145817_o();
      } else {
         int i = this.getDataWatcher().getWatchableObjectInt(20) & 65535;
         return Block.getBlockById(i);
      }
   }

   public Block func_145817_o() {
      return Blocks.air;
   }

   public int getDisplayTileData() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTileData() : this.getDataWatcher().getWatchableObjectInt(20) >> 16;
   }

   public int getDefaultDisplayTileData() {
      return 0;
   }

   public int getDisplayTileOffset() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTileOffset() : this.getDataWatcher().getWatchableObjectInt(21);
   }

   public int getDefaultDisplayTileOffset() {
      return 6;
   }

   public void func_145819_k(int p_145819_1_) {
      this.getDataWatcher().updateObject(20, p_145819_1_ & 65535 | this.getDisplayTileData() << 16);
      this.setHasDisplayTile(true);
   }

   public void setDisplayTileData(int p_94092_1_) {
      this.getDataWatcher().updateObject(20, Block.getIdFromBlock(this.func_145820_n()) & 65535 | p_94092_1_ << 16);
      this.setHasDisplayTile(true);
   }

   public void setDisplayTileOffset(int p_94086_1_) {
      this.getDataWatcher().updateObject(21, p_94086_1_);
      this.setHasDisplayTile(true);
   }

   public boolean hasDisplayTile() {
      return this.getDataWatcher().getWatchableObjectByte(22) == 1;
   }

   public void setHasDisplayTile(boolean p_94096_1_) {
      this.getDataWatcher().updateObject(22, (byte)(p_94096_1_ ? 1 : 0));
   }

   public void setMinecartName(String p_96094_1_) {
      this.entityName = p_96094_1_;
   }

   public String getCommandSenderName() {
      return this.entityName != null ? this.entityName : super.getCommandSenderName();
   }

   public boolean hasCustomInventoryName() {
      return this.entityName != null;
   }

   public String func_95999_t() {
      return this.entityName;
   }

   public void moveMinecartOnRail(int x, int y, int z, double par4) {
      double d12 = this.motionX;
      double d13 = this.motionZ;
      if (this.riddenByEntity != null) {
         d12 *= 0.75;
         d13 *= 0.75;
      }

      if (d12 < -par4) {
         d12 = -par4;
      }

      if (d12 > par4) {
         d12 = par4;
      }

      if (d13 < -par4) {
         d13 = -par4;
      }

      if (d13 > par4) {
         d13 = par4;
      }

      this.moveEntity(d12, 0.0, d13);
   }

   public static IMinecartCollisionHandler getCollisionHandler() {
      return collisionHandler;
   }

   public static void setCollisionHandler(IMinecartCollisionHandler handler) {
      collisionHandler = handler;
   }

   public ItemStack getCartItem() {
      return new ItemStack(Items.minecart);
   }

   public boolean canUseRail() {
      return this.canUseRail;
   }

   public void setCanUseRail(boolean use) {
      this.canUseRail = use;
   }

   public boolean shouldDoRailFunctions() {
      return true;
   }

   public boolean isPoweredCart() {
      return this.getMinecartType() == 2;
   }

   public boolean canBeRidden() {
      return false;
   }

   public float getMaxCartSpeedOnRail() {
      return 1.2F;
   }

   public float getMaxSpeedAirLateral() {
      return this.maxSpeedAirLateral;
   }

   public void setMaxSpeedAirLateral(float value) {
      this.maxSpeedAirLateral = value;
   }

   public float getMaxSpeedAirVertical() {
      return this.maxSpeedAirVertical;
   }

   public void setMaxSpeedAirVertical(float value) {
      this.maxSpeedAirVertical = value;
   }

   public double getDragAir() {
      return this.dragAir;
   }

   public void setDragAir(double value) {
      this.dragAir = value;
   }

   public double getSlopeAdjustment() {
      return 0.0078125;
   }
}
