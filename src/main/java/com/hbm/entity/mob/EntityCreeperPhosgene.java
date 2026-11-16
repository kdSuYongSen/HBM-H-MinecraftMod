package com.hbm.entity.mob;

import com.hbm.entity.effect.EntityMist;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityCreeperPhosgene extends EntityCreeper {
   public EntityCreeperPhosgene(World world) {
      super(world);
      this.fuseTime = 20;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (!source.isDamageAbsolute() && !source.isUnblockable()) {
         amount -= 4.0F;
      }

      return amount < 0.0F ? false : super.attackEntityFrom(source, amount);
   }

   public boolean getCanSpawnHere() {
      return super.getCanSpawnHere() && this.dimension == 0;
   }

   public void func_146077_cc() {
      if (!this.worldObj.isRemote) {
         this.setDead();
         this.worldObj.createExplosion(this, this.posX, this.posY + this.height / 2.0F, this.posZ, 2.0F, false);
         EntityMist mist = new EntityMist(this.worldObj);
         mist.setType(Fluids.PHOSGENE);
         mist.setPosition(this.posX, this.posY, this.posZ);
         mist.setArea(10.0F, 5.0F);
         mist.setDuration(150);
         this.worldObj.spawnEntityInWorld(mist);
      }
   }
}
