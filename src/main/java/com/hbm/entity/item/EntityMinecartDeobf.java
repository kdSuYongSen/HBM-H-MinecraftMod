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

public abstract class EntityMinecartDeobf extends Entity {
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
   private double syncPosX;
   private double syncPosY;
   private double syncPosZ;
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
   public static double defaultDragAir = 0.95;
   protected boolean canUseRail = true;
   protected boolean canBePushed = true;
   private static IMinecartCollisionHandler collisionHandler = null;
   private float currentSpeedRail = this.getMaxCartSpeedOnRail();
   protected float maxSpeedAirLateral = defaultMaxSpeedAirLateral;
   protected float maxSpeedAirVertical = defaultMaxSpeedAirVertical;
   protected double dragAir = defaultDragAir;

   public EntityMinecartDeobf(World p_i1712_1_) {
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
   }

   public AxisAlignedBB getCollisionBox(Entity entity) {
      return entity.canBePushed() ? entity.boundingBox : null;
   }

   public AxisAlignedBB getBoundingBox() {
      return null;
   }

   public boolean canBePushed() {
      return this.canBePushed;
   }

   public EntityMinecartDeobf(World p_i1713_1_, double p_i1713_2_, double p_i1713_4_, double p_i1713_6_) {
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
      return this.height * 0.0 - 0.3;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.worldObj.isRemote || this.isDead) {
         return true;
      } else if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.setRollingDirection(-this.getRollingDirection());
         this.setRollingAmplitude(10);
         this.setBeenAttacked();
         this.setDamage(this.getDamage() + amount * 10.0F);
         boolean flag = source.getEntity() instanceof EntityPlayer && ((EntityPlayer)source.getEntity()).capabilities.isCreativeMode;
         if (flag || this.getDamage() > 40.0F) {
            if (this.riddenByEntity != null) {
               this.riddenByEntity.mountEntity(this);
            }

            if (flag && !this.hasCustomInventoryName()) {
               this.setDead();
            } else {
               this.killMinecart(source);
            }
         }

         return true;
      }
   }

   public void killMinecart(DamageSource source) {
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

      if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
         this.worldObj.theProfiler.startSection("portal");
         MinecraftServer minecraftserver = ((WorldServer)this.worldObj).func_73046_m();
         int portalTime = this.getMaxInPortalTime();
         if (this.inPortal) {
            if (minecraftserver.getAllowNether()) {
               if (this.ridingEntity == null && this.portalCounter++ >= portalTime) {
                  this.portalCounter = portalTime;
                  this.timeUntilPortal = this.getPortalCooldown();
                  byte destination;
                  if (this.worldObj.provider.dimensionId == -1) {
                     destination = 0;
                  } else {
                     destination = -1;
                  }

                  this.travelToDimension(destination);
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
            double interpX = this.posX + (this.syncPosX - this.posX) / this.turnProgress;
            double interpY = this.posY + (this.syncPosY - this.posY) / this.turnProgress;
            double interpZ = this.posZ + (this.syncPosZ - this.posZ) / this.turnProgress;
            double deltaYaw = MathHelper.wrapAngleTo180_double(this.minecartYaw - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + deltaYaw / this.turnProgress);
            this.rotationPitch = (float)(this.rotationPitch + (this.minecartPitch - this.rotationPitch) / this.turnProgress);
            this.turnProgress--;
            this.setPosition(interpX, interpY, interpZ);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         }
      } else {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionY -= 0.04;
         int railX = MathHelper.floor_double(this.posX);
         int railY = MathHelper.floor_double(this.posY);
         int railZ = MathHelper.floor_double(this.posZ);
         if (BlockRailBase.func_150049_b_(this.worldObj, railX, railY - 1, railZ)) {
            railY--;
         }

         double groundSpeedNoRail = 0.4;
         Block block = this.worldObj.getBlock(railX, railY, railZ);
         if (this.canUseRail() && BlockRailBase.func_150051_a(block)) {
            float railMaxSpeed = 1.0F;
            double maxSpeed = Math.min(railMaxSpeed, this.getCurrentCartSpeedCapOnRail());
            this.useRail(railX, railY, railZ, maxSpeed, this.getSlopeAdjustment(), block, this.worldObj.getBlockMetadata(railX, railY, railZ));
            if (block == Blocks.activator_rail) {
               this.onActivatorRailPass(railX, railY, railZ, (this.worldObj.getBlockMetadata(railX, railY, railZ) & 8) != 0);
            }
         } else {
            this.limitSpeedApplyDragAndMoveWithoutRail(this.onGround ? groundSpeedNoRail : this.getMaxSpeedAirLateral());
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

         double deltaYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
         if (deltaYaw < -170.0 || deltaYaw >= 170.0) {
            this.rotationYaw += 180.0F;
            this.isInReverse = !this.isInReverse;
         }

         this.setRotation(this.rotationYaw, this.rotationPitch);
         AxisAlignedBB box = this.boundingBox.expand(0.2, 0.0, 0.2);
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
      }
   }

   public void onActivatorRailPass(int x, int y, int z, boolean powered) {
   }

   protected void limitSpeedApplyDragAndMoveWithoutRail(double maxSpeed) {
      if (this.motionX < -maxSpeed) {
         this.motionX = -maxSpeed;
      }

      if (this.motionX > maxSpeed) {
         this.motionX = maxSpeed;
      }

      if (this.motionZ < -maxSpeed) {
         this.motionZ = -maxSpeed;
      }

      if (this.motionZ > maxSpeed) {
         this.motionZ = maxSpeed;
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

   protected void useRail(int railX, int railY, int railZ, double maxSpeed, double slopeAdjustment, Block rail, int meta) {
      this.fallDistance = 0.0F;
      Vec3 vec3 = this.getClosestPositionOnRail(this.posX, this.posY, this.posZ);
      this.posY = railY;
      boolean flag = false;
      boolean flag1 = false;
      if (rail == Blocks.golden_rail) {
         flag = (this.worldObj.getBlockMetadata(railX, railY, railZ) & 8) != 0;
         flag1 = !flag;
      }

      if (((BlockRailBase)rail).isPowered()) {
         meta &= 7;
      }

      if (meta >= 2 && meta <= 5) {
         this.posY = railY + 1;
      }

      if (meta == 2) {
         this.motionX -= slopeAdjustment;
      }

      if (meta == 3) {
         this.motionX += slopeAdjustment;
      }

      if (meta == 4) {
         this.motionZ += slopeAdjustment;
      }

      if (meta == 5) {
         this.motionZ -= slopeAdjustment;
      }

      int[][] curveData = matrix[meta];
      double sideDeltaX = curveData[1][0] - curveData[0][0];
      double sideDeltaZ = curveData[1][2] - curveData[0][2];
      double sideDelta = Math.sqrt(sideDeltaX * sideDeltaX + sideDeltaZ * sideDeltaZ);
      double d5 = this.motionX * sideDeltaX + this.motionZ * sideDeltaZ;
      if (d5 < 0.0) {
         sideDeltaX = -sideDeltaX;
         sideDeltaZ = -sideDeltaZ;
      }

      double d6 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      if (d6 > 2.0) {
         d6 = 2.0;
      }

      this.motionX = d6 * sideDeltaX / sideDelta;
      this.motionZ = d6 * sideDeltaZ / sideDelta;
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase) {
         double motion = ((EntityLivingBase)this.riddenByEntity).moveForward;
         if (motion > 0.0) {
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
         double motion = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (motion < 0.03) {
            this.motionX *= 0.0;
            this.motionY *= 0.0;
            this.motionZ *= 0.0;
         } else {
            this.motionX *= 0.5;
            this.motionY *= 0.0;
            this.motionZ *= 0.5;
         }
      }

      double motion = 0.0;
      double d8 = railX + 0.5 + curveData[0][0] * 0.5;
      double d9 = railZ + 0.5 + curveData[0][2] * 0.5;
      double d10 = railX + 0.5 + curveData[1][0] * 0.5;
      double d11 = railZ + 0.5 + curveData[1][2] * 0.5;
      sideDeltaX = d10 - d8;
      sideDeltaZ = d11 - d9;
      if (sideDeltaX == 0.0) {
         this.posX = railX + 0.5;
         motion = this.posZ - railZ;
      } else if (sideDeltaZ == 0.0) {
         this.posZ = railZ + 0.5;
         motion = this.posX - railX;
      } else {
         double d12 = this.posX - d8;
         double d13 = this.posZ - d9;
         motion = (d12 * sideDeltaX + d13 * sideDeltaZ) * 2.0;
      }

      this.posX = d8 + sideDeltaX * motion;
      this.posZ = d9 + sideDeltaZ * motion;
      this.setPosition(this.posX, this.posY + this.yOffset, this.posZ);
      this.moveMinecartOnRail(railX, railY, railZ, maxSpeed);
      if (curveData[0][1] != 0
         && MathHelper.floor_double(this.posX) - railX == curveData[0][0]
         && MathHelper.floor_double(this.posZ) - railZ == curveData[0][2]) {
         this.setPosition(this.posX, this.posY + curveData[0][1], this.posZ);
      } else if (curveData[1][1] != 0
         && MathHelper.floor_double(this.posX) - railX == curveData[1][0]
         && MathHelper.floor_double(this.posZ) - railZ == curveData[1][2]) {
         this.setPosition(this.posX, this.posY + curveData[1][1], this.posZ);
      }

      this.applyDrag();
      Vec3 vec31 = this.getClosestPositionOnRail(this.posX, this.posY, this.posZ);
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
      if (j1 != railX || i1 != railZ) {
         d6 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.motionX = d6 * (j1 - railX);
         this.motionZ = d6 * (i1 - railZ);
      }

      if (this.shouldDoRailFunctions()) {
      }

      if (flag && this.shouldDoRailFunctions()) {
         double d15 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (d15 > 0.01) {
            double d16 = 0.06;
            this.motionX = this.motionX + this.motionX / d15 * d16;
            this.motionZ = this.motionZ + this.motionZ / d15 * d16;
         } else if (meta == 1) {
            if (this.worldObj.getBlock(railX - 1, railY, railZ).isNormalCube()) {
               this.motionX = 0.02;
            } else if (this.worldObj.getBlock(railX + 1, railY, railZ).isNormalCube()) {
               this.motionX = -0.02;
            }
         } else if (meta == 0) {
            if (this.worldObj.getBlock(railX, railY, railZ - 1).isNormalCube()) {
               this.motionZ = 0.02;
            } else if (this.worldObj.getBlock(railX, railY, railZ + 1).isNormalCube()) {
               this.motionZ = -0.02;
            }
         }
      }
   }

   protected void applyDrag() {
      if (this.riddenByEntity != null) {
         this.motionX *= 0.997;
         this.motionY *= 0.0;
         this.motionZ *= 0.997;
      } else {
         this.motionX *= 0.96;
         this.motionY *= 0.0;
         this.motionZ *= 0.96;
      }
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getPositionVectorForRendering(double interpX, double interpY, double interpZ, double constant) {
      int x = MathHelper.floor_double(interpX);
      int y = MathHelper.floor_double(interpY);
      int z = MathHelper.floor_double(interpZ);
      if (BlockRailBase.func_150049_b_(this.worldObj, x, y - 1, z)) {
         y--;
      }

      Block block = this.worldObj.getBlock(x, y, z);
      if (!BlockRailBase.func_150051_a(block)) {
         return null;
      } else {
         int meta = this.worldObj.getBlockMetadata(x, y, z);
         interpY = y;
         if (meta >= 2 && meta <= 5) {
            interpY = y + 1;
         }

         int[][] curveData = matrix[meta];
         double curveX = curveData[1][0] - curveData[0][0];
         double curveZ = curveData[1][2] - curveData[0][2];
         double curveSq = Math.sqrt(curveX * curveX + curveZ * curveZ);
         curveX /= curveSq;
         curveZ /= curveSq;
         interpX += curveX * constant;
         interpZ += curveZ * constant;
         if (curveData[0][1] != 0 && MathHelper.floor_double(interpX) - x == curveData[0][0] && MathHelper.floor_double(interpZ) - z == curveData[0][2]) {
            interpY += curveData[0][1];
         } else if (curveData[1][1] != 0 && MathHelper.floor_double(interpX) - x == curveData[1][0] && MathHelper.floor_double(interpZ) - z == curveData[1][2]) {
            interpY += curveData[1][1];
         }

         return this.getClosestPositionOnRail(interpX, interpY, interpZ);
      }
   }

   public Vec3 getClosestPositionOnRail(double x, double y, double z) {
      int railX = MathHelper.floor_double(x);
      int railY = MathHelper.floor_double(y);
      int railZ = MathHelper.floor_double(z);
      if (BlockRailBase.func_150049_b_(this.worldObj, railX, railY - 1, railZ)) {
         railY--;
      }

      Block block = this.worldObj.getBlock(railX, railY, railZ);
      if (BlockRailBase.func_150051_a(block)) {
         int l = this.worldObj.getBlockMetadata(railX, railY, railZ);
         y = railY;
         if (l >= 2 && l <= 5) {
            y = railY + 1;
         }

         int[][] aint = matrix[l];
         double delta = 0.0;
         double side1X = railX + 0.5 + aint[0][0] * 0.5;
         double side1Y = railY + 0.5 + aint[0][1] * 0.5;
         double side1Z = railZ + 0.5 + aint[0][2] * 0.5;
         double side2X = railX + 0.5 + aint[1][0] * 0.5;
         double side2Y = railY + 0.5 + aint[1][1] * 0.5;
         double side2Z = railZ + 0.5 + aint[1][2] * 0.5;
         double sideDeltaX = side2X - side1X;
         double sideDeltaYx2 = (side2Y - side1Y) * 2.0;
         double sideDeltaZ = side2Z - side1Z;
         if (sideDeltaX == 0.0) {
            x = railX + 0.5;
            delta = z - railZ;
         } else if (sideDeltaZ == 0.0) {
            z = railZ + 0.5;
            delta = x - railX;
         } else {
            double deltaX = x - side1X;
            double deltaZ = z - side1Z;
            delta = (deltaX * sideDeltaX + deltaZ * sideDeltaZ) * 2.0;
         }

         x = side1X + sideDeltaX * delta;
         y = side1Y + sideDeltaYx2 * delta;
         z = side1Z + sideDeltaZ * delta;
         if (sideDeltaYx2 < 0.0) {
            y++;
         }

         if (sideDeltaYx2 > 0.0) {
            y += 0.5;
         }

         return Vec3.createVectorHelper(x, y, z);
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

   public void applyEntityCollision(Entity entity) {
      if (!this.worldObj.isRemote && entity != this.riddenByEntity) {
         if (entity instanceof EntityLivingBase
            && !(entity instanceof EntityPlayer)
            && !(entity instanceof EntityIronGolem)
            && this.canBeRidden()
            && this.motionX * this.motionX + this.motionZ * this.motionZ > 0.01
            && this.riddenByEntity == null
            && entity.ridingEntity == null) {
            entity.mountEntity(this);
         }

         double deltaX = entity.posX - this.posX;
         double deltaZ = entity.posZ - this.posZ;
         double delta = deltaX * deltaX + deltaZ * deltaZ;
         if (delta >= 1.0E-4) {
            delta = MathHelper.sqrt_double(delta);
            deltaX /= delta;
            deltaZ /= delta;
            double pushForce = 1.0 / delta;
            if (pushForce > 1.0) {
               pushForce = 1.0;
            }

            deltaX *= pushForce;
            deltaZ *= pushForce;
            deltaX *= 0.1;
            deltaZ *= 0.1;
            deltaX *= 1.0F - this.entityCollisionReduction;
            deltaZ *= 1.0F - this.entityCollisionReduction;
            deltaX *= 0.5;
            deltaZ *= 0.5;
            if (entity instanceof EntityMinecart) {
               double d4 = entity.posX - this.posX;
               double d5 = entity.posZ - this.posZ;
               Vec3 vec3 = Vec3.createVectorHelper(d4, 0.0, d5).normalize();
               Vec3 vec31 = Vec3.createVectorHelper(
                     MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F), 0.0, MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F)
                  )
                  .normalize();
               double d6 = Math.abs(vec3.dotProduct(vec31));
               if (d6 < 0.8) {
                  return;
               }

               double totalMotionX = entity.motionX + this.motionX;
               double totalMotionZ = entity.motionZ + this.motionZ;
               if (((EntityMinecart)entity).isPoweredCart() && !this.isPoweredCart()) {
                  this.motionX *= 0.2;
                  this.motionZ *= 0.2;
                  this.addVelocity(entity.motionX - deltaX, 0.0, entity.motionZ - deltaZ);
                  entity.motionX *= 0.95;
                  entity.motionZ *= 0.95;
               } else if (((EntityMinecart)entity).isPoweredCart() && !this.isPoweredCart()) {
                  entity.motionX *= 0.2;
                  entity.motionZ *= 0.2;
                  entity.addVelocity(this.motionX + deltaX, 0.0, this.motionZ + deltaZ);
                  this.motionX *= 0.95;
                  this.motionZ *= 0.95;
               } else {
                  totalMotionX /= 2.0;
                  totalMotionZ /= 2.0;
                  this.motionX *= 0.2;
                  this.motionZ *= 0.2;
                  this.addVelocity(totalMotionX - deltaX, 0.0, totalMotionZ - deltaZ);
                  entity.motionX *= 0.2;
                  entity.motionZ *= 0.2;
                  entity.addVelocity(totalMotionX + deltaX, 0.0, totalMotionZ + deltaZ);
               }
            } else {
               this.addVelocity(-deltaX, 0.0, -deltaZ);
               entity.addVelocity(deltaX / 4.0, 0.0, deltaZ / 4.0);
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int theNumberThree) {
      this.syncPosX = x;
      this.syncPosY = y;
      this.syncPosZ = z;
      this.minecartYaw = yaw;
      this.minecartPitch = pitch;
      this.turnProgress = theNumberThree + 2;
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

   public void moveMinecartOnRail(int x, int y, int z, double maxSpeed) {
      double motionX = this.motionX;
      double motionZ = this.motionZ;
      if (this.riddenByEntity != null) {
         motionX *= 0.75;
         motionZ *= 0.75;
      }

      if (motionX < -maxSpeed) {
         motionX = -maxSpeed;
      }

      if (motionX > maxSpeed) {
         motionX = maxSpeed;
      }

      if (motionZ < -maxSpeed) {
         motionZ = -maxSpeed;
      }

      if (motionZ > maxSpeed) {
         motionZ = maxSpeed;
      }

      this.moveEntity(motionX, 0.0, motionZ);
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

   public final float getCurrentCartSpeedCapOnRail() {
      return this.currentSpeedRail;
   }

   public final void setCurrentCartSpeedCapOnRail(float value) {
      value = Math.min(value, this.getMaxCartSpeedOnRail());
      this.currentSpeedRail = value;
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
