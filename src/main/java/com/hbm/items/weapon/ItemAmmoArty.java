package com.hbm.items.weapon;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityMist;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.entity.projectile.EntityArtilleryShell;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNukeSmall;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorDebris;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCross;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.SpentCasing;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.potion.HbmPotion;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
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
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class ItemAmmoArty extends Item {
   public static Random rand = new Random();
   public static ItemAmmoArty.ArtilleryShell[] itemTypes = new ItemAmmoArty.ArtilleryShell[12];
   public final int NORMAL = 0;
   public final int CLASSIC = 1;
   public final int EXPLOSIVE = 2;
   public final int MINI_NUKE = 3;
   public final int NUKE = 4;
   public final int PHOSPHORUS = 5;
   public final int MINI_NUKE_MULTI = 6;
   public final int PHOSPHORUS_MULTI = 7;
   public final int CARGO = 8;
   public final int CHLORINE = 9;
   public final int PHOSGENE = 10;
   public final int MUSTARD = 11;
   private IIcon[] icons = new IIcon[itemTypes.length];
   private IIcon iconCargo;
   protected static SpentCasing SIXTEEN_INCH_CASE = new SpentCasing(SpentCasing.CasingType.STRAIGHT)
      .setScale(15.0F, 15.0F, 10.0F)
      .setupSmoke(1.0F, 1.0, 200, 60)
      .setMaxAge(300)
      .setBounceMotion(1.0F, 0.5F);

   public ItemAmmoArty() {
      this.setHasSubtypes(true);
      this.setCreativeTab(MainRegistry.weaponTab);
      this.init();
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, 0));
      list.add(new ItemStack(item, 1, 1));
      list.add(new ItemStack(item, 1, 2));
      list.add(new ItemStack(item, 1, 5));
      list.add(new ItemStack(item, 1, 7));
      list.add(new ItemStack(item, 1, 3));
      list.add(new ItemStack(item, 1, 6));
      list.add(new ItemStack(item, 1, 4));
      list.add(new ItemStack(item, 1, 8));
      list.add(new ItemStack(item, 1, 9));
      list.add(new ItemStack(item, 1, 10));
      list.add(new ItemStack(item, 1, 11));
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      String r = EnumChatFormatting.RED + "";
      String y = EnumChatFormatting.YELLOW + "";
      String b = EnumChatFormatting.BLUE + "";
      switch (stack.getItemDamage()) {
         case 0:
            list.add(y + "Strength: 10");
            list.add(y + "Damage modifier: 3x");
            list.add(b + "Does not destroy blocks");
            break;
         case 1:
            list.add(y + "Strength: 15");
            list.add(y + "Damage modifier: 5x");
            list.add(b + "Does not destroy blocks");
            break;
         case 2:
            list.add(y + "Strength: 15");
            list.add(y + "Damage modifier: 3x");
            list.add(r + "Destroys blocks");
            break;
         case 3:
            list.add(y + "Strength: 20");
            list.add(r + "Deals nuclear damage");
            list.add(r + "Destroys blocks");
            break;
         case 4:
            list.add(r + "\u2620");
            list.add(r + "(that is the best skull and crossbones");
            list.add(r + "minecraft's unicode has to offer)");
            break;
         case 5:
            list.add(y + "Strength: 10");
            list.add(y + "Damage modifier: 3x");
            list.add(r + "Phosphorus splash");
            list.add(b + "Does not destroy blocks");
            break;
         case 6:
            list.add(r + "Splits x5");
            break;
         case 7:
            list.add(r + "Splits x10");
            break;
         case 8:
            if (stack.hasTagCompound() && stack.stackTagCompound.getCompoundTag("cargo") != null) {
               ItemStack cargo = ItemStack.loadItemStackFromNBT(stack.stackTagCompound.getCompoundTag("cargo"));
               list.add(y + cargo.getDisplayName());
            } else {
               list.add(r + "Empty");
            }
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      this.icons = new IIcon[itemTypes.length];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = reg.registerIcon("hbm:" + itemTypes[i].name);
      }

      this.iconCargo = reg.registerIcon("hbm:ammo_arty_cargo_full");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconIndex(ItemStack stack) {
      return stack.getItemDamage() == 8 && stack.hasTagCompound() && stack.stackTagCompound.getCompoundTag("cargo") != null
         ? this.iconCargo
         : this.getIconFromDamage(stack.getItemDamage());
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      return this.icons[meta];
   }

   public String getUnlocalizedName(ItemStack stack) {
      return "item." + itemTypes[Math.abs(stack.getItemDamage()) % itemTypes.length].name;
   }

   public static void standardExplosion(EntityArtilleryShell shell, MovingObjectPosition mop, float size, float rangeMod, boolean breaksBlocks) {
      Vec3 vec = Vec3.createVectorHelper(shell.motionX, shell.motionY, shell.motionZ).normalize();
      ExplosionVNT xnt = new ExplosionVNT(shell.worldObj, mop.hitVec.xCoord - vec.xCoord, mop.hitVec.yCoord - vec.yCoord, mop.hitVec.zCoord - vec.zCoord, size);
      if (breaksBlocks) {
         xnt.setBlockAllocator(new BlockAllocatorStandard(48));
         xnt.setBlockProcessor(new BlockProcessorStandard().setNoDrop().withBlockEffect(new BlockMutatorDebris(ModBlocks.block_slag, 1)));
      }

      xnt.setEntityProcessor(new EntityProcessorCross(7.5).withRangeMod(rangeMod));
      xnt.setPlayerProcessor(new PlayerProcessorStandard());
      xnt.explode();
      shell.killAndClear();
   }

   public static void standardCluster(EntityArtilleryShell shell, int clusterType, int amount, double splitHeight, double deviation) {
      if (shell.getWhistle() && !(shell.motionY > 0.0)) {
         if (!(shell.getTargetHeight() + splitHeight < shell.posY)) {
            shell.killAndClear();
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "plasmablast");
            data.setFloat("r", 1.0F);
            data.setFloat("g", 1.0F);
            data.setFloat("b", 1.0F);
            data.setFloat("scale", 50.0F);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, shell.posX, shell.posY, shell.posZ), new TargetPoint(shell.dimension, shell.posX, shell.posY, shell.posZ, 500.0)
            );

            for (int i = 0; i < amount; i++) {
               EntityArtilleryShell cluster = new EntityArtilleryShell(shell.worldObj);
               cluster.setType(clusterType);
               cluster.motionX = i == 0 ? shell.motionX : shell.motionX + rand.nextGaussian() * deviation;
               cluster.motionY = shell.motionY;
               cluster.motionZ = i == 0 ? shell.motionZ : shell.motionZ + rand.nextGaussian() * deviation;
               cluster.setPositionAndRotation(shell.posX, shell.posY, shell.posZ, shell.rotationYaw, shell.rotationPitch);
               double[] target = shell.getTarget();
               cluster.setTarget(target[0], target[1], target[2]);
               cluster.setWhistle(shell.getWhistle() && !shell.didWhistle());
               shell.worldObj.spawnEntityInWorld(cluster);
            }
         }
      }
   }

   private void init() {
      itemTypes[0] = new ItemAmmoArty.ArtilleryShell("ammo_arty", 14192936) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            ItemAmmoArty.standardExplosion(shell, mop, 10.0F, 3.0F, false);
            ExplosionCreator.composeEffect(
               shell.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 10, 2.0F, 0.5F, 25.0F, 5, 0, 20, 0.75F, 1.0F, -2.0F, 150.0F
            );
         }
      };
      itemTypes[1] = new ItemAmmoArty.ArtilleryShell("ammo_arty_classic", 14192936) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            ItemAmmoArty.standardExplosion(shell, mop, 15.0F, 5.0F, false);
            ExplosionCreator.composeEffect(
               shell.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 15, 5.0F, 1.0F, 45.0F, 10, 0, 50, 1.0F, 3.0F, -2.0F, 200.0F
            );
         }
      };
      itemTypes[2] = new ItemAmmoArty.ArtilleryShell("ammo_arty_he", 14192936) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            ItemAmmoArty.standardExplosion(shell, mop, 15.0F, 3.0F, true);
            ExplosionCreator.composeEffect(
               shell.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 15, 5.0F, 1.0F, 45.0F, 10, 16, 50, 1.0F, 3.0F, -2.0F, 200.0F
            );
         }
      };
      itemTypes[3] = new ItemAmmoArty.ArtilleryShell("ammo_arty_mini_nuke", 4805699) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            shell.killAndClear();
            Vec3 vec = Vec3.createVectorHelper(shell.motionX, shell.motionY, shell.motionZ).normalize();
            ExplosionNukeSmall.explode(
               shell.worldObj, mop.hitVec.xCoord - vec.xCoord, mop.hitVec.yCoord - vec.yCoord, mop.hitVec.zCoord - vec.zCoord, ExplosionNukeSmall.PARAMS_MEDIUM
            );
         }
      };
      itemTypes[4] = new ItemAmmoArty.ArtilleryShell("ammo_arty_nuke", 4805699) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            shell.worldObj
               .spawnEntityInWorld(
                  EntityNukeExplosionMK5.statFac(shell.worldObj, BombConfig.missileRadius, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord)
               );
            EntityNukeTorex.statFacStandard(shell.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, BombConfig.missileRadius);
            shell.setDead();
         }
      };
      itemTypes[5] = new ItemAmmoArty.ArtilleryShell("ammo_arty_phosphorus", 13158600) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            shell.worldObj
               .playSoundEffect(shell.posX, shell.posY, shell.posZ, "hbm:weapon.explosionMedium", 20.0F, 0.9F + ItemAmmoArty.rand.nextFloat() * 0.2F);
            ItemAmmoArty.standardExplosion(shell, mop, 10.0F, 3.0F, false);
            ExplosionLarge.spawnShrapnels(shell.worldObj, (int)mop.hitVec.xCoord, (int)mop.hitVec.yCoord, (int)mop.hitVec.zCoord, 15);
            ExplosionChaos.igniteAllBlocks(shell.worldObj, (int)mop.hitVec.xCoord, (int)mop.hitVec.yCoord, (int)mop.hitVec.zCoord, 12);
            int radius = 15;

            for (Entity e : shell.worldObj
               .getEntitiesWithinAABBExcludingEntity(
                  shell,
                  AxisAlignedBB.getBoundingBox(
                     shell.posX - radius, shell.posY - radius, shell.posZ - radius, shell.posX + radius, shell.posY + radius, shell.posZ + radius
                  )
               )) {
               e.setFire(5);
               if (e instanceof EntityLivingBase) {
                  PotionEffect eff = new PotionEffect(HbmPotion.phosphorus.id, 600, 0, true);
                  eff.getCurativeItems().clear();
                  ((EntityLivingBase)e).addPotionEffect(eff);
               }
            }

            for (int i = 0; i < 5; i++) {
               NBTTagCompound haze = new NBTTagCompound();
               haze.setString("type", "haze");
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(
                     haze,
                     mop.hitVec.xCoord + shell.worldObj.rand.nextGaussian() * 10.0,
                     mop.hitVec.yCoord,
                     mop.hitVec.zCoord + shell.worldObj.rand.nextGaussian() * 10.0
                  ),
                  new TargetPoint(shell.dimension, shell.posX, shell.posY, shell.posZ, 150.0)
               );
            }

            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "rbmkmush");
            data.setFloat("scale", 10.0F);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord),
               new TargetPoint(shell.dimension, shell.posX, shell.posY, shell.posZ, 250.0)
            );
         }
      };
      itemTypes[8] = new ItemAmmoArty.ArtilleryShell("ammo_arty_cargo", 14192936) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            if (mop.typeOfHit == MovingObjectType.BLOCK) {
               shell.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
               shell.getStuck(mop.blockX, mop.blockY, mop.blockZ, mop.sideHit);
            }
         }
      };
      itemTypes[9] = new ItemAmmoArty.ArtilleryShell("ammo_arty_chlorine", 14192936) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            shell.killAndClear();
            Vec3 vec = Vec3.createVectorHelper(shell.motionX, shell.motionY, shell.motionZ).normalize();
            shell.worldObj.createExplosion(shell, mop.hitVec.xCoord - vec.xCoord, mop.hitVec.yCoord - vec.yCoord, mop.hitVec.zCoord - vec.zCoord, 5.0F, false);
            EntityMist mist = new EntityMist(shell.worldObj);
            mist.setType(Fluids.CHLORINE);
            mist.setPosition(mop.hitVec.xCoord - vec.xCoord, mop.hitVec.yCoord - vec.yCoord - 3.0, mop.hitVec.zCoord - vec.zCoord);
            mist.setArea(15.0F, 7.5F);
            shell.worldObj.spawnEntityInWorld(mist);
            PollutionHandler.incrementPollution(shell.worldObj, mop.blockX, mop.blockY, mop.blockZ, PollutionHandler.PollutionType.HEAVYMETAL, 5.0F);
         }
      };
      itemTypes[10] = new ItemAmmoArty.ArtilleryShell("ammo_arty_phosgene", 4805699) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            shell.killAndClear();
            Vec3 vec = Vec3.createVectorHelper(shell.motionX, shell.motionY, shell.motionZ).normalize();
            shell.worldObj.createExplosion(shell, mop.hitVec.xCoord - vec.xCoord, mop.hitVec.yCoord - vec.yCoord, mop.hitVec.zCoord - vec.zCoord, 5.0F, false);

            for (int i = 0; i < 3; i++) {
               EntityMist mist = new EntityMist(shell.worldObj);
               mist.setType(Fluids.PHOSGENE);
               double x = mop.hitVec.xCoord - vec.xCoord;
               double z = mop.hitVec.zCoord - vec.zCoord;
               if (i > 0) {
                  x += ItemAmmoArty.rand.nextGaussian() * 15.0;
                  z += ItemAmmoArty.rand.nextGaussian() * 15.0;
               }

               mist.setPosition(x, mop.hitVec.yCoord - vec.yCoord - 5.0, z);
               mist.setArea(15.0F, 10.0F);
               shell.worldObj.spawnEntityInWorld(mist);
            }

            PollutionHandler.incrementPollution(shell.worldObj, mop.blockX, mop.blockY, mop.blockZ, PollutionHandler.PollutionType.HEAVYMETAL, 10.0F);
            PollutionHandler.incrementPollution(shell.worldObj, mop.blockX, mop.blockY, mop.blockZ, PollutionHandler.PollutionType.POISON, 15.0F);
         }
      };
      itemTypes[11] = new ItemAmmoArty.ArtilleryShell("ammo_arty_mustard_gas", 4805699) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            shell.killAndClear();
            Vec3 vec = Vec3.createVectorHelper(shell.motionX, shell.motionY, shell.motionZ).normalize();
            shell.worldObj.createExplosion(shell, mop.hitVec.xCoord - vec.xCoord, mop.hitVec.yCoord - vec.yCoord, mop.hitVec.zCoord - vec.zCoord, 5.0F, false);

            for (int i = 0; i < 5; i++) {
               EntityMist mist = new EntityMist(shell.worldObj);
               mist.setType(Fluids.MUSTARDGAS);
               double x = mop.hitVec.xCoord - vec.xCoord;
               double z = mop.hitVec.zCoord - vec.zCoord;
               if (i > 0) {
                  x += ItemAmmoArty.rand.nextGaussian() * 25.0;
                  z += ItemAmmoArty.rand.nextGaussian() * 25.0;
               }

               mist.setPosition(x, mop.hitVec.yCoord - vec.yCoord - 5.0, z);
               mist.setArea(20.0F, 10.0F);
               shell.worldObj.spawnEntityInWorld(mist);
            }

            PollutionHandler.incrementPollution(shell.worldObj, mop.blockX, mop.blockY, mop.blockZ, PollutionHandler.PollutionType.HEAVYMETAL, 15.0F);
            PollutionHandler.incrementPollution(shell.worldObj, mop.blockX, mop.blockY, mop.blockZ, PollutionHandler.PollutionType.POISON, 30.0F);
         }
      };
      itemTypes[7] = new ItemAmmoArty.ArtilleryShell("ammo_arty_phosphorus_multi", 13158600) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            ItemAmmoArty.itemTypes[5].onImpact(shell, mop);
         }

         @Override
         public void onUpdate(EntityArtilleryShell shell) {
            ItemAmmoArty.standardCluster(shell, 5, 10, 300.0, 5.0);
         }
      };
      itemTypes[6] = new ItemAmmoArty.ArtilleryShell("ammo_arty_mini_nuke_multi", 4805699) {
         @Override
         public void onImpact(EntityArtilleryShell shell, MovingObjectPosition mop) {
            ItemAmmoArty.itemTypes[3].onImpact(shell, mop);
         }

         @Override
         public void onUpdate(EntityArtilleryShell shell) {
            ItemAmmoArty.standardCluster(shell, 3, 5, 300.0, 5.0);
         }
      };
   }

   public abstract class ArtilleryShell {
      String name;
      public SpentCasing casing;

      public ArtilleryShell(String name, int casingColor) {
         this.name = name;
         this.casing = ItemAmmoArty.SIXTEEN_INCH_CASE.clone().register(name).setColor(casingColor);
      }

      public abstract void onImpact(EntityArtilleryShell var1, MovingObjectPosition var2);

      public void onUpdate(EntityArtilleryShell shell) {
      }
   }
}
