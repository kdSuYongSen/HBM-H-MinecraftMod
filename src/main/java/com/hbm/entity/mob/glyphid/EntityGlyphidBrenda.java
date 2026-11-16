package com.hbm.entity.mob.glyphid;

import com.hbm.entity.effect.EntityMist;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityGlyphidBrenda extends EntityGlyphid {
   public EntityGlyphidBrenda(World world) {
      super(world);
      this.setSize(2.5F, 1.75F);
      this.isImmuneToFire = true;
   }

   @Override
   public ResourceLocation getSkin() {
      return ResourceManager.glyphid_brenda_tex;
   }

   @Override
   public double getScale() {
      return 2.0;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(GlyphidStats.getStats().getBrenda().health);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(GlyphidStats.getStats().getBrenda().speed);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(GlyphidStats.getStats().getBrenda().damage);
   }

   @Override
   public GlyphidStats.StatBundle getStats() {
      return GlyphidStats.getStats().statsBrenda;
   }

   @Override
   public boolean isArmorBroken(float amount) {
      return this.rand.nextInt(100) <= Math.min(Math.pow(amount * 0.12, 2.0), 100.0);
   }

   @Override
   public void onDeath(DamageSource source) {
      super.onDeath(source);
      if (!this.worldObj.isRemote && this.getHealth() <= 0.0F) {
         EntityMist mist = new EntityMist(this.worldObj);
         mist.setType(Fluids.PHEROMONE);
         mist.setPosition(this.posX, this.posY, this.posZ);
         mist.setArea(14.0F, 6.0F);
         mist.setDuration(80);
         this.worldObj.spawnEntityInWorld(mist);

         for (int i = 0; i < 12; i++) {
            EntityGlyphid glyphid = new EntityGlyphid(this.worldObj);
            glyphid.setLocationAndAngles(this.posX, this.posY + 0.5, this.posZ, this.rand.nextFloat() * 360.0F, 0.0F);
            this.worldObj.spawnEntityInWorld(glyphid);
            glyphid.moveEntity(this.rand.nextGaussian(), 0.0, this.rand.nextGaussian());
         }
      }
   }

   @Override
   protected void dropFewItems(boolean byPlayer, int looting) {
      super.dropFewItems(byPlayer, looting);
      if (this.rand.nextInt(3) == 0) {
         this.entityDropItem(new ItemStack(ModItems.glyphid_gland, 1, Fluids.PHEROMONE.getID()), 1.0F);
      }
   }
}
