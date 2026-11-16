package com.hbm.handler.ability;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBobble;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.potion.HbmPotion;
import com.hbm.util.ContaminationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public interface IWeaponAbility extends IBaseAbility {
   int SORT_ORDER_BASE = 200;
   IWeaponAbility NONE = new IWeaponAbility() {
      @Override
      public String getName() {
         return "";
      }

      @Override
      public int sortOrder() {
         return 200;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
      }
   };
   IWeaponAbility RADIATION = new IWeaponAbility() {
      public final float[] radAtLevel = new float[]{15.0F, 50.0F, 500.0F};

      @Override
      public String getName() {
         return "weapon.ability.radiation";
      }

      @Override
      public int levels() {
         return this.radAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.radAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 201;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         if (victim instanceof EntityLivingBase) {
            ContaminationUtil.contaminate(
               (EntityLivingBase)victim, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, this.radAtLevel[level]
            );
         }
      }
   };
   IWeaponAbility VAMPIRE = new IWeaponAbility() {
      public final float[] amountAtLevel = new float[]{2.0F, 3.0F, 5.0F, 10.0F, 50.0F};

      @Override
      public String getName() {
         return "weapon.ability.vampire";
      }

      @Override
      public int levels() {
         return this.amountAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.amountAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 202;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         float amount = this.amountAtLevel[level];
         if (victim instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)victim;
            if (living.getHealth() <= 0.0F) {
               return;
            }

            living.setHealth(living.getHealth() - amount);
            if (living.getHealth() <= 0.0F) {
               living.onDeath(DamageSource.magic);
            }

            player.heal(amount);
         }
      }
   };
   IWeaponAbility STUN = new IWeaponAbility() {
      public final int[] durationAtLevel = new int[]{2, 3, 5, 10, 15};

      @Override
      public String getName() {
         return "weapon.ability.stun";
      }

      @Override
      public int levels() {
         return this.durationAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.durationAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 203;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         int duration = this.durationAtLevel[level];
         if (victim instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)victim;
            living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, duration * 20, 4));
            living.addPotionEffect(new PotionEffect(Potion.weakness.id, duration * 20, 4));
         }
      }
   };
   IWeaponAbility PHOSPHORUS = new IWeaponAbility() {
      public final int[] durationAtLevel = new int[]{60, 90};

      @Override
      public String getName() {
         return "weapon.ability.phosphorus";
      }

      @Override
      public int levels() {
         return this.durationAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.durationAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 204;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         int duration = this.durationAtLevel[level];
         if (victim instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)victim;
            living.addPotionEffect(new PotionEffect(HbmPotion.phosphorus.id, duration * 20, 4));
         }
      }
   };
   IWeaponAbility FIRE = new IWeaponAbility() {
      public final int[] durationAtLevel = new int[]{5, 10};

      @Override
      public String getName() {
         return "weapon.ability.fire";
      }

      @Override
      public int levels() {
         return this.durationAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.durationAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 206;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         if (victim instanceof EntityLivingBase) {
            victim.setFire(this.durationAtLevel[level]);
         }
      }
   };
   IWeaponAbility CHAINSAW = new IWeaponAbility() {
      public final int[] dividerAtLevel = new int[]{15, 10};

      @Override
      public String getName() {
         return "weapon.ability.chainsaw";
      }

      @Override
      public int levels() {
         return this.dividerAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (1:" + this.dividerAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 207;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         int divider = this.dividerAtLevel[level];
         if (victim instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)victim;
            if (living.getHealth() <= 0.0F) {
               int count = Math.min((int)Math.ceil(living.getMaxHealth() / divider), 250);

               for (int i = 0; i < count; i++) {
                  living.entityDropItem(new ItemStack(ModItems.nitra_small), 1.0F);
                  world.spawnEntityInWorld(new EntityXPOrb(world, living.posX, living.posY, living.posZ, 1));
               }

               ConfettiUtil.gib(living);
               world.playSoundEffect(living.posX, living.posY + living.height * 0.5, living.posZ, "hbm:weapon.chainsaw", 0.5F, 1.0F);
            }
         }
      }
   };
   IWeaponAbility BEHEADER = new IWeaponAbility() {
      @Override
      public String getName() {
         return "weapon.ability.beheader";
      }

      @Override
      public int sortOrder() {
         return 208;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         if (victim instanceof EntityLivingBase && ((EntityLivingBase)victim).getHealth() <= 0.0F) {
            EntityLivingBase living = (EntityLivingBase)victim;
            if (living instanceof EntitySkeleton) {
               if (((EntitySkeleton)living).getSkeletonType() == 0) {
                  living.entityDropItem(new ItemStack(Items.skull, 1, 0), 0.0F);
               } else if (world.rand.nextInt(20) == 0) {
                  living.entityDropItem(new ItemStack(Items.skull, 1, 1), 0.0F);
               } else {
                  living.entityDropItem(new ItemStack(Items.coal, 3), 0.0F);
               }
            } else if (living instanceof EntityZombie) {
               living.entityDropItem(new ItemStack(Items.skull, 1, 2), 0.0F);
            } else if (living instanceof EntityCreeper) {
               living.entityDropItem(new ItemStack(Items.skull, 1, 4), 0.0F);
            } else if (living instanceof EntityMagmaCube) {
               living.entityDropItem(new ItemStack(Items.magma_cream, 3), 0.0F);
            } else if (living instanceof EntitySlime) {
               living.entityDropItem(new ItemStack(Items.slime_ball, 3), 0.0F);
            } else if (living instanceof EntityPlayer) {
               ItemStack head = new ItemStack(Items.skull, 1, 3);
               head.stackTagCompound = new NBTTagCompound();
               head.stackTagCompound.setString("SkullOwner", ((EntityPlayer)living).getDisplayName());
               living.entityDropItem(head, 0.0F);
            } else {
               living.entityDropItem(new ItemStack(Items.rotten_flesh, 3, 0), 0.0F);
               living.entityDropItem(new ItemStack(Items.bone, 2, 0), 0.0F);
            }
         }
      }
   };
   IWeaponAbility BOBBLE = new IWeaponAbility() {
      @Override
      public String getName() {
         return "weapon.ability.bobble";
      }

      @Override
      public int sortOrder() {
         return 209;
      }

      @Override
      public void onHit(int level, World world, EntityPlayer player, Entity victim, Item tool) {
         if (victim instanceof EntityMob && ((EntityMob)victim).getHealth() <= 0.0F) {
            EntityMob mob = (EntityMob)victim;
            int chance = 1000;
            if (mob.getMaxHealth() > 20.0F) {
               chance = 750;
            }

            if (world.rand.nextInt(chance) == 0) {
               mob.entityDropItem(new ItemStack(ModBlocks.bobblehead, 1, world.rand.nextInt(BlockBobble.BobbleType.values().length - 1) + 1), 0.0F);
            }
         }
      }
   };
   IWeaponAbility[] abilities = new IWeaponAbility[]{NONE, RADIATION, VAMPIRE, STUN, PHOSPHORUS, FIRE, CHAINSAW, BEHEADER, BOBBLE};

   void onHit(int var1, World var2, EntityPlayer var3, Entity var4, Item var5);

   static IWeaponAbility getByName(String name) {
      for (IWeaponAbility ability : abilities) {
         if (ability.getName().equals(name)) {
            return ability;
         }
      }

      return NONE;
   }
}
