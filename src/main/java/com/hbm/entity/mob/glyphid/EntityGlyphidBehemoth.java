package com.hbm.entity.mob.glyphid;

import com.hbm.entity.effect.EntityMist;
import com.hbm.entity.projectile.EntityChemical;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityGlyphidBehemoth extends EntityGlyphid {
   public int timer = 120;
   int breathTime = 0;

   public EntityGlyphidBehemoth(World world) {
      super(world);
      this.setSize(2.5F, 1.5F);
   }

   @Override
   public ResourceLocation getSkin() {
      return ResourceManager.glyphid_behemoth_tex;
   }

   @Override
   public double getScale() {
      return 1.5;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(GlyphidStats.getStats().getBehemoth().health);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(GlyphidStats.getStats().getBehemoth().speed);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(GlyphidStats.getStats().getBehemoth().damage);
   }

   @Override
   public GlyphidStats.StatBundle getStats() {
      return GlyphidStats.getStats().statsBehemoth;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      Entity e = this.getEntityToAttack();
      if (e == null) {
         this.timer = 120;
         this.breathTime = 0;
      } else if (this.breathTime > 0) {
         if (!this.isSwingInProgress) {
            this.swingItem();
         }

         this.acidAttack();
         this.rotationYaw = this.prevRotationYaw;
         this.breathTime--;
      } else if (--this.timer <= 0) {
         this.breathTime = 120;
         this.timer = 120;
      }
   }

   @Override
   public void onDeath(DamageSource source) {
      super.onDeath(source);
      if (!this.worldObj.isRemote) {
         EntityMist mist = new EntityMist(this.worldObj);
         mist.setType(Fluids.SULFURIC_ACID);
         mist.setPosition(this.posX, this.posY, this.posZ);
         mist.setArea(10.0F, 4.0F);
         mist.setDuration(120);
         this.worldObj.spawnEntityInWorld(mist);
      }
   }

   public void acidAttack() {
      if (!this.worldObj.isRemote && this.entityToAttack instanceof EntityLivingBase && this.getDistanceToEntity(this.entityToAttack) < 20.0F) {
         this.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 6));
         EntityChemical chem = new EntityChemical(this.worldObj, this, 0.0, 0.0, 0.0);
         chem.setFluid(Fluids.SULFURIC_ACID);
         this.worldObj.spawnEntityInWorld(chem);
      }
   }

   @Override
   protected void dropFewItems(boolean byPlayer, int looting) {
      this.entityDropItem(new ItemStack(ModItems.glyphid_gland, 1, Fluids.SULFURIC_ACID.getID()), 1.0F);
      super.dropFewItems(byPlayer, looting);
   }

   @Override
   public boolean isArmorBroken(float amount) {
      return this.rand.nextInt(100) <= Math.min(Math.pow(amount * 0.15, 2.0), 100.0);
   }

   @Override
   public int swingDuration() {
      return 100;
   }
}
