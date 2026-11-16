package com.hbm.entity.missile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityBobmazon extends Entity {
   public ItemStack payload;

   public EntityBobmazon(World p_i1582_1_) {
      super(p_i1582_1_);
      this.ignoreFrustumCheck = true;
      this.setSize(1.0F, 3.0F);
   }

   protected void entityInit() {
      this.dataWatcher.addObject(16, 0);
   }

   public void onUpdate() {
      this.motionY = -0.5;
      this.motionX = 0.0;
      this.motionZ = 0.0;
      this.lastTickPosX = this.prevPosX = this.posX;
      this.lastTickPosY = this.prevPosY = this.posY;
      this.lastTickPosZ = this.prevPosZ = this.posZ;

      for (int i = 0; i < 4; i++) {
         if (this.worldObj.getBlock((int)(this.posX - 0.5), (int)(this.posY + 1.0), (int)(this.posZ - 0.5)).getMaterial() != Material.air
            && !this.worldObj.isRemote
            && this.dataWatcher.getWatchableObjectInt(16) != 1) {
            ExplosionLarge.spawnParticles(this.worldObj, this.posX, this.posY + 1.0, this.posZ, 50);
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:entity.oldExplosion", 10.0F, 0.5F + this.rand.nextFloat() * 0.1F);
            if (this.payload != null) {
               EntityItem pack = new EntityItem(this.worldObj, this.posX, this.posY + 2.0, this.posZ, this.payload);
               pack.motionX = 0.0;
               pack.motionZ = 0.0;
               this.worldObj.spawnEntityInWorld(pack);
            }

            this.setDead();
            break;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
      }

      if (this.worldObj.isRemote) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "exhaust");
         data.setString("mode", "meteor");
         data.setInteger("count", 1);
         data.setDouble("width", 0.0);
         data.setDouble("posX", this.posX);
         data.setDouble("posY", this.posY + 1.0);
         data.setDouble("posZ", this.posZ);
         MainRegistry.proxy.effectNT(data);
      }
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      NBTTagCompound nbt1 = (NBTTagCompound)nbt.getTag("payload");
      this.payload = ItemStack.loadItemStackFromNBT(nbt1);
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      NBTTagCompound nbt1 = new NBTTagCompound();
      this.payload.writeToNBT(nbt1);
      nbt.setTag("payload", nbt1);
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 500000.0;
   }
}
