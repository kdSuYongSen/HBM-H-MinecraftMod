package com.hbm.entity.effect;

import com.hbm.entity.projectile.EntityRubble;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityBlackHole extends Entity {
   public boolean breaksBlocks = true;

   public EntityBlackHole(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
      this.noClip = true;
   }

   public EntityBlackHole(World world, float size) {
      this(world);
      this.dataWatcher.updateObject(16, size);
   }

   public EntityBlackHole noBreak() {
      this.breaksBlocks = false;
      return this;
   }

   public void onUpdate() {
      super.onUpdate();
      float size = this.dataWatcher.getWatchableObjectFloat(16);
      if (!this.worldObj.isRemote && this.breaksBlocks) {
         for (int k = 0; k < size * 2.0F; k++) {
            double phi = this.rand.nextDouble() * (Math.PI * 2);
            double costheta = this.rand.nextDouble() * 2.0 - 1.0;
            double theta = Math.acos(costheta);
            double x = Math.sin(theta) * Math.cos(phi);
            double y = Math.sin(theta) * Math.sin(phi);
            double z = Math.cos(theta);
            Vec3 vec = Vec3.createVectorHelper(x, y, z);
            int length = (int)Math.ceil(size * 15.0F);

            for (int i = 0; i < length; i++) {
               int x0 = (int)(this.posX + vec.xCoord * i);
               int y0 = (int)(this.posY + vec.yCoord * i);
               int z0 = (int)(this.posZ + vec.zCoord * i);
               if (this.worldObj.getBlock(x0, y0, z0).getMaterial().isLiquid()) {
                  this.worldObj.setBlock(x0, y0, z0, Blocks.air);
               }

               if (this.worldObj.getBlock(x0, y0, z0) != Blocks.air) {
                  EntityRubble rubble = new EntityRubble(this.worldObj);
                  rubble.posX = x0 + 0.5F;
                  rubble.posY = y0;
                  rubble.posZ = z0 + 0.5F;
                  rubble.setMetaBasedOnBlock(this.worldObj.getBlock(x0, y0, z0), this.worldObj.getBlockMetadata(x0, y0, z0));
                  this.worldObj.spawnEntityInWorld(rubble);
                  this.worldObj.setBlock(x0, y0, z0, Blocks.air);
                  break;
               }
            }
         }
      }

      double range = size * 15.0F;

      for (Entity e : this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            this,
            AxisAlignedBB.getBoundingBox(this.posX - range, this.posY - range, this.posZ - range, this.posX + range, this.posY + range, this.posZ + range)
         )) {
         if (!(e instanceof EntityPlayer) || !((EntityPlayer)e).capabilities.isCreativeMode) {
            if (e instanceof EntityFallingBlock && !this.worldObj.isRemote && e.ticksExisted > 1) {
               double x = e.posX;
               double y = e.posY;
               double z = e.posZ;
               Block b = ((EntityFallingBlock)e).func_145805_f();
               int meta = ((EntityFallingBlock)e).field_145814_a;
               e.setDead();
               EntityRubble rubble = new EntityRubble(this.worldObj);
               rubble.setMetaBasedOnBlock(b, meta);
               rubble.setPositionAndRotation(x, y, z, 0.0F, 0.0F);
               rubble.motionX = e.motionX;
               rubble.motionY = e.motionY;
               rubble.motionZ = e.motionZ;
               this.worldObj.spawnEntityInWorld(rubble);
            }

            Vec3 vec = Vec3.createVectorHelper(this.posX - e.posX, this.posY - e.posY, this.posZ - e.posZ);
            double dist = vec.lengthVector();
            if (!(dist > range)) {
               vec = vec.normalize();
               if (!(e instanceof EntityItem)) {
                  vec.rotateAroundY((float)Math.toRadians(15.0));
               }

               double speed = 0.1;
               e.motionX = e.motionX + vec.xCoord * speed;
               e.motionY = e.motionY + vec.yCoord * speed * 2.0;
               e.motionZ = e.motionZ + vec.zCoord * speed;
               if (!(e instanceof EntityBlackHole) && dist < size * 1.5) {
                  e.attackEntityFrom(ModDamageSource.blackhole, 1000.0F);
                  if (!(e instanceof EntityLivingBase)) {
                     e.setDead();
                  }

                  if (!this.worldObj.isRemote && e instanceof EntityItem) {
                     EntityItem item = (EntityItem)e;
                     ItemStack stack = item.getEntityItem();
                     if (stack.getItem() == ModItems.pellet_antimatter || stack.getItem() == ModItems.flame_pony) {
                        this.setDead();
                        this.worldObj.createExplosion(null, this.posX, this.posY, this.posZ, 5.0F, true);
                        return;
                     }
                  }
               }
            }
         }
      }

      this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      this.motionX *= 0.99;
      this.motionY *= 0.99;
      this.motionZ *= 0.99;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(16, 0.5F);
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.dataWatcher.updateObject(16, nbt.getFloat("size"));
      this.breaksBlocks = nbt.getBoolean("breaksBlocks");
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setFloat("size", this.dataWatcher.getWatchableObjectFloat(16));
      nbt.setBoolean("breaksBlocks", this.breaksBlocks);
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      return 15728880;
   }

   public float getBrightness(float p_70013_1_) {
      return 1.0F;
   }
}
