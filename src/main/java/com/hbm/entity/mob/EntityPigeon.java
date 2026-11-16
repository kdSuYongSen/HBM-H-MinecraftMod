package com.hbm.entity.mob;

import com.hbm.entity.mob.ai.EntityAIEatBread;
import com.hbm.entity.mob.ai.EntityAIStartFlying;
import com.hbm.entity.mob.ai.EntityAIStopFlying;
import com.hbm.entity.mob.ai.EntityAISwimmingConditional;
import com.hbm.entity.mob.ai.EntityAIWanderConditional;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.tool.ItemFertilizer;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;

public class EntityPigeon extends EntityCreature implements IFlyingCreature, IAnimals {
   public float fallTime;
   public float dest;
   public float prevDest;
   public float prevFallTime;
   public float offGroundTimer = 1.0F;

   public EntityPigeon(World world) {
      super(world);
      Predicate noFlyCondition = x -> ((EntityPigeon)x).getFlyingState() == 0;
      this.tasks.addTask(0, new EntityAIStartFlying(this, this));
      this.tasks.addTask(0, new EntityAIStopFlying(this, this));
      this.tasks.addTask(1, new EntityAISwimmingConditional(this, noFlyCondition));
      this.tasks.addTask(2, new EntityAIEatBread(this, 0.4));
      this.tasks.addTask(5, new EntityAIWanderConditional(this, 0.2, noFlyCondition));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
      this.tasks.addTask(7, new EntityAILookIdle(this));
      this.setSize(0.5F, 1.0F);
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (amount >= this.getMaxHealth() * 2.0F && !this.worldObj.isRemote) {
         this.setDead();

         for (int i = 0; i < 10; i++) {
            Vec3 vec = Vec3.createVectorHelper(this.rand.nextGaussian(), this.rand.nextGaussian(), this.rand.nextGaussian()).normalize();
            EntityItem feather = new EntityItem(this.worldObj);
            feather.setEntityItemStack(new ItemStack(Items.feather));
            feather.setPosition(this.posX + vec.xCoord, this.posY + this.height / 2.0 + vec.yCoord, this.posZ + vec.zCoord);
            feather.motionX = vec.xCoord * 0.5;
            feather.motionY = vec.yCoord * 0.5;
            feather.motionZ = vec.zCoord * 0.5;
            this.worldObj.spawnEntityInWorld(feather);
         }

         return true;
      } else {
         return super.attackEntityFrom(source, amount);
      }
   }

   public boolean isAIEnabled() {
      return true;
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(12, (byte)0);
      this.dataWatcher.addObject(13, (byte)0);
   }

   protected Item getDropItem() {
      return Items.feather;
   }

   protected void func_145780_a(int x, int y, int z, Block block) {
      this.playSound("mob.chicken.step", 0.15F, 1.0F);
   }

   protected void dropFewItems(boolean byPlayer, int looting) {
      int j = this.rand.nextInt(3) + this.rand.nextInt(1 + looting);

      for (int k = 0; k < j; k++) {
         this.dropItem(Items.feather, 1);
      }

      if (this.isBurning()) {
         this.dropItem(Items.cooked_chicken, this.isFat() ? 3 : 1);
      } else {
         this.dropItem(Items.chicken, this.isFat() ? 3 : 1);
      }
   }

   @Override
   public int getFlyingState() {
      return this.dataWatcher.getWatchableObjectByte(12);
   }

   @Override
   public void setFlyingState(int state) {
      this.dataWatcher.updateObject(12, (byte)state);
   }

   public boolean isFat() {
      return this.dataWatcher.getWatchableObjectByte(13) == 1;
   }

   public void setFat(boolean fat) {
      this.dataWatcher.updateObject(13, (byte)(fat ? 1 : 0));
   }

   protected String getLivingSound() {
      return null;
   }

   protected String getHurtSound() {
      return null;
   }

   protected String getDeathSound() {
      return null;
   }

   protected void updateAITasks() {
      super.updateAITasks();
      if (this.getFlyingState() == 1) {
         int height = this.worldObj.getHeightValue((int)Math.floor(this.posX), (int)Math.floor(this.posZ));
         boolean ceil = this.posY - height > 10.0;
         this.motionY = this.getRNG().nextGaussian() * 0.05 + (ceil ? 0.0 : 0.04) + (this.isInWater() ? 0.2 : 0.0);
         if (this.onGround) {
            this.motionY = Math.abs(this.motionY) + 0.1;
         }

         this.moveForward = 1.5F;
         if (this.getRNG().nextInt(20) == 0) {
            this.rotationYaw = (float)(this.rotationYaw + this.getRNG().nextGaussian() * 30.0);
         }

         if (this.isFat() && this.getRNG().nextInt(50) == 0) {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setString("type", "sweat");
            nbt.setInteger("count", 3);
            nbt.setInteger("block", Block.getIdFromBlock(Blocks.wool));
            nbt.setInteger("entity", this.getEntityId());
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 50.0)
            );
            int x = (int)Math.floor(this.posX);
            int y = (int)Math.floor(this.posY) - 1;
            int z = (int)Math.floor(this.posZ);
            EntityPlayer player = FakePlayerFactory.getMinecraft((WorldServer)this.worldObj);

            for (int i = 0; i < 25; i++) {
               if (ItemFertilizer.fertilize(this.worldObj, x, y - i, z, player, true)) {
                  this.worldObj.playAuxSFX(2005, x, y - i, z, 0);
                  break;
               }
            }

            if (this.getRNG().nextInt(10) == 0) {
               this.setFat(false);
            }
         }
      } else if (!this.onGround && this.motionY < 0.0) {
         this.motionY *= 0.8;
      }
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.prevFallTime = this.fallTime;
      this.prevDest = this.dest;
      this.dest = (float)(this.dest + (this.onGround ? -1 : 4) * 0.3);
      if (this.dest < 0.0F) {
         this.dest = 0.0F;
      }

      if (this.dest > 1.0F) {
         this.dest = 1.0F;
      }

      if (!this.onGround && this.offGroundTimer < 1.0F) {
         this.offGroundTimer = 1.0F;
      }

      this.offGroundTimer = (float)(this.offGroundTimer * 0.9);
      if (!this.onGround && this.motionY < 0.0) {
         this.motionY *= 0.6;
      }

      this.fallTime = this.fallTime + this.offGroundTimer * 2.0F;
   }

   public boolean doesEntityNotTriggerPressurePlate() {
      return true;
   }

   protected boolean canTriggerWalking() {
      return false;
   }

   protected void fall(float p_70069_1_) {
   }

   protected void updateFallState(double p_70064_1_, boolean p_70064_3_) {
   }
}
