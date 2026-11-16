package com.hbm.items.weapon;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityArtilleryRocket;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNukeSmall;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorDebris;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCross;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.potion.HbmPotion;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

public class ItemAmmoHIMARS extends Item {
   public static ItemAmmoHIMARS.HIMARSRocket[] itemTypes = new ItemAmmoHIMARS.HIMARSRocket[8];
   public static final int SMALL = 0;
   public static final int LARGE = 1;
   public static final int SMALL_HE = 2;
   public static final int SMALL_WP = 3;
   public static final int SMALL_TB = 4;
   public static final int LARGE_TB = 5;
   public static final int SMALL_MINI_NUKE = 6;
   public static final int SMALL_LAVA = 7;

   public ItemAmmoHIMARS() {
      this.setHasSubtypes(true);
      this.setCreativeTab(MainRegistry.weaponTab);
      this.setTextureName("hbm:ammo_standard.rocket_he");
      this.setMaxStackSize(1);
      this.init();
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 2));
      list.add(new ItemStack(item, 1, 3));
      list.add(new ItemStack(item, 1, 4));
      list.add(new ItemStack(item, 1, 7));
      list.add(new ItemStack(item, 1, 6));
      list.add(new ItemStack(item, 1, 1));
      list.add(new ItemStack(item, 1, 5));
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      String r = EnumChatFormatting.RED + "";
      String y = EnumChatFormatting.YELLOW + "";
      String b = EnumChatFormatting.BLUE + "";
      switch (stack.getItemDamage()) {
         case 0:
            list.add(y + "Strength: 20");
            list.add(y + "Damage modifier: 3x");
            list.add(b + "Does not destroy blocks");
            break;
         case 1:
            list.add(y + "Strength: 50");
            list.add(y + "Damage modifier: 5x");
            list.add(r + "Destroys blocks");
            break;
         case 2:
            list.add(y + "Strength: 20");
            list.add(y + "Damage modifier: 3x");
            list.add(r + "Destroys blocks");
            break;
         case 3:
            list.add(y + "Strength: 20");
            list.add(y + "Damage modifier: 3x");
            list.add(r + "Phosphorus splash");
            list.add(b + "Does not destroy blocks");
            break;
         case 4:
            list.add(y + "Strength: 20");
            list.add(y + "Damage modifier: 10x");
            list.add(r + "Destroys blocks");
            break;
         case 5:
            list.add(y + "Strength: 50");
            list.add(y + "Damage modifier: 12x");
            list.add(r + "Destroys blocks");
            break;
         case 6:
            list.add(y + "Strength: 20");
            list.add(r + "Deals nuclear damage");
            list.add(r + "Destroys blocks");
            break;
         case 7:
            list.add(y + "Strength: 20");
            list.add(r + "Creates volcanic lava");
            list.add(r + "Destroys blocks");
      }
   }

   public String getUnlocalizedName(ItemStack stack) {
      return "item.ammo_himars_" + itemTypes[Math.abs(stack.getItemDamage()) % itemTypes.length].name;
   }

   public static void standardExplosion(
      EntityArtilleryRocket rocket, MovingObjectPosition mop, float size, float rangeMod, boolean breaksBlocks, Block slag, int slagMeta
   ) {
      Vec3 vec = Vec3.createVectorHelper(rocket.motionX, rocket.motionY, rocket.motionZ).normalize();
      ExplosionVNT xnt = new ExplosionVNT(rocket.worldObj, mop.hitVec.xCoord - vec.xCoord, mop.hitVec.yCoord - vec.yCoord, mop.hitVec.zCoord - vec.zCoord, size);
      if (breaksBlocks) {
         xnt.setBlockAllocator(new BlockAllocatorStandard(48));
         xnt.setBlockProcessor(new BlockProcessorStandard().setNoDrop().withBlockEffect(new BlockMutatorDebris(slag, slagMeta)));
      }

      xnt.setEntityProcessor(new EntityProcessorCross(7.5).withRangeMod(rangeMod));
      xnt.setPlayerProcessor(new PlayerProcessorStandard());
      xnt.explode();
      rocket.killAndClear();
   }

   public static void standardMush(EntityArtilleryRocket rocket, MovingObjectPosition mop, float size) {
      NBTTagCompound data = new NBTTagCompound();
      data.setString("type", "rbmkmush");
      data.setFloat("scale", size);
      PacketThreading.createAllAroundThreadedPacket(
         new AuxParticlePacketNT(data, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord),
         new TargetPoint(rocket.dimension, rocket.posX, rocket.posY, rocket.posZ, 250.0)
      );
   }

   private void init() {
      itemTypes[0] = new ItemAmmoHIMARS.HIMARSRocket("standard", "himars_standard", 0) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            ItemAmmoHIMARS.standardExplosion(rocket, mop, 20.0F, 3.0F, false, ModBlocks.block_slag, 1);
            ExplosionCreator.composeEffect(
               rocket.worldObj, mop.blockX + 0.5, mop.blockY + 0.5, mop.blockZ + 0.5, 15, 5.0F, 1.0F, 45.0F, 10, 0, 50, 1.0F, 3.0F, -2.0F, 200.0F
            );
         }
      };
      itemTypes[2] = new ItemAmmoHIMARS.HIMARSRocket("standard_he", "himars_standard_he", 0) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            ItemAmmoHIMARS.standardExplosion(rocket, mop, 20.0F, 3.0F, true, ModBlocks.block_slag, 1);
            ExplosionCreator.composeEffect(
               rocket.worldObj, mop.blockX + 0.5, mop.blockY + 0.5, mop.blockZ + 0.5, 15, 5.0F, 1.0F, 45.0F, 10, 16, 50, 1.0F, 3.0F, -2.0F, 200.0F
            );
         }
      };
      itemTypes[7] = new ItemAmmoHIMARS.HIMARSRocket("standard_lava", "himars_standard_lava", 0) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            ItemAmmoHIMARS.standardExplosion(rocket, mop, 20.0F, 3.0F, true, ModBlocks.volcanic_lava_block, 0);
         }
      };
      itemTypes[1] = new ItemAmmoHIMARS.HIMARSRocket("single", "himars_single", 1) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            ItemAmmoHIMARS.standardExplosion(rocket, mop, 50.0F, 5.0F, true, ModBlocks.block_slag, 1);
            ExplosionCreator.composeEffect(
               rocket.worldObj, mop.blockX + 0.5, mop.blockY + 0.5, mop.blockZ + 0.5, 30, 6.5F, 2.0F, 65.0F, 25, 16, 50, 1.25F, 3.0F, -2.0F, 350.0F
            );
         }
      };
      itemTypes[6] = new ItemAmmoHIMARS.HIMARSRocket("standard_mini_nuke", "himars_standard_mini_nuke", 0) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            rocket.killAndClear();
            Vec3 vec = Vec3.createVectorHelper(rocket.motionX, rocket.motionY, rocket.motionZ).normalize();
            ExplosionNukeSmall.explode(
               rocket.worldObj,
               mop.hitVec.xCoord - vec.xCoord,
               mop.hitVec.yCoord - vec.yCoord,
               mop.hitVec.zCoord - vec.zCoord,
               ExplosionNukeSmall.PARAMS_MEDIUM
            );
         }
      };
      itemTypes[3] = new ItemAmmoHIMARS.HIMARSRocket("standard_wp", "himars_standard_wp", 0) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            rocket.worldObj
               .playSoundEffect(rocket.posX, rocket.posY, rocket.posZ, "hbm:weapon.explosionMedium", 20.0F, 0.9F + rocket.worldObj.rand.nextFloat() * 0.2F);
            ItemAmmoHIMARS.standardExplosion(rocket, mop, 20.0F, 3.0F, false, ModBlocks.block_slag, 1);
            ExplosionLarge.spawnShrapnels(rocket.worldObj, (int)mop.hitVec.xCoord, (int)mop.hitVec.yCoord, (int)mop.hitVec.zCoord, 30);
            ExplosionChaos.igniteAllBlocks(rocket.worldObj, (int)mop.hitVec.xCoord, (int)mop.hitVec.yCoord, (int)mop.hitVec.zCoord, 20);
            int radius = 30;

            for (Entity e : rocket.worldObj
               .getEntitiesWithinAABBExcludingEntity(
                  rocket,
                  AxisAlignedBB.getBoundingBox(
                     rocket.posX - radius, rocket.posY - radius, rocket.posZ - radius, rocket.posX + radius, rocket.posY + radius, rocket.posZ + radius
                  )
               )) {
               e.setFire(5);
               if (e instanceof EntityLivingBase) {
                  PotionEffect eff = new PotionEffect(HbmPotion.phosphorus.id, 600, 0, true);
                  eff.getCurativeItems().clear();
                  ((EntityLivingBase)e).addPotionEffect(eff);
               }
            }

            for (int i = 0; i < 10; i++) {
               NBTTagCompound haze = new NBTTagCompound();
               haze.setString("type", "haze");
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(
                     haze,
                     mop.hitVec.xCoord + rocket.worldObj.rand.nextGaussian() * 15.0,
                     mop.hitVec.yCoord,
                     mop.hitVec.zCoord + rocket.worldObj.rand.nextGaussian() * 15.0
                  ),
                  new TargetPoint(rocket.dimension, rocket.posX, rocket.posY, rocket.posZ, 150.0)
               );
            }

            ItemAmmoHIMARS.standardMush(rocket, mop, 15.0F);
         }
      };
      itemTypes[4] = new ItemAmmoHIMARS.HIMARSRocket("standard_tb", "himars_standard_tb", 0) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            rocket.worldObj
               .playSoundEffect(rocket.posX, rocket.posY, rocket.posZ, "hbm:weapon.explosionMedium", 20.0F, 0.9F + rocket.worldObj.rand.nextFloat() * 0.2F);
            ItemAmmoHIMARS.standardExplosion(rocket, mop, 20.0F, 10.0F, true, ModBlocks.block_slag, 1);
            ExplosionLarge.spawnShrapnels(rocket.worldObj, (int)mop.hitVec.xCoord, (int)mop.hitVec.yCoord, (int)mop.hitVec.zCoord, 30);
            ItemAmmoHIMARS.standardMush(rocket, mop, 20.0F);
         }
      };
      itemTypes[5] = new ItemAmmoHIMARS.HIMARSRocket("single_tb", "himars_single_tb", 1) {
         @Override
         public void onImpact(EntityArtilleryRocket rocket, MovingObjectPosition mop) {
            rocket.worldObj
               .playSoundEffect(rocket.posX, rocket.posY, rocket.posZ, "hbm:weapon.explosionMedium", 20.0F, 0.9F + rocket.worldObj.rand.nextFloat() * 0.2F);
            ItemAmmoHIMARS.standardExplosion(rocket, mop, 50.0F, 12.0F, true, ModBlocks.block_slag, 1);
            ExplosionLarge.spawnShrapnels(rocket.worldObj, (int)mop.hitVec.xCoord, (int)mop.hitVec.yCoord, (int)mop.hitVec.zCoord, 30);
            ItemAmmoHIMARS.standardMush(rocket, mop, 35.0F);
         }
      };
   }

   public abstract class HIMARSRocket {
      public final String name;
      public final ResourceLocation texture;
      public final int amount;
      public final int modelType;

      public HIMARSRocket(String name, String texture, int type) {
         this.name = name;
         this.texture = new ResourceLocation("hbm:textures/models/projectiles/" + texture + ".png");
         this.amount = type == 0 ? 6 : 1;
         this.modelType = type;
      }

      public abstract void onImpact(EntityArtilleryRocket var1, MovingObjectPosition var2);

      public void onUpdate(EntityArtilleryRocket rocket) {
      }
   }
}
