package com.hbm.blocks.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.entity.projectile.EntityFallingNuke;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.interfaces.IBomb;
import com.hbm.interfaces.NotableComments;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@NotableComments
public class NukeCustom extends BlockContainer implements IBomb {
   private static boolean keepInventory = false;
   private static final Random field_149933_a = new Random();
   public static final int maxTnt = 150;
   public static final int maxNuke = 200;
   public static final int maxHydro = 350;
   public static final int maxAmat = 350;
   public static final int maxSchrab = 250;

   public NukeCustom(Material p_i45386_1_) {
      super(p_i45386_1_);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
      return new TileEntityNukeCustom();
   }

   public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
      return Item.getItemFromBlock(ModBlocks.nuke_custom);
   }

   public void breakBlock(World p_149749_1_, int p_149749_2_, int p_149749_3_, int p_149749_4_, Block p_149749_5_, int p_149749_6_) {
      if (!keepInventory) {
         TileEntityNukeCustom tileentityfurnace = (TileEntityNukeCustom)p_149749_1_.getTileEntity(p_149749_2_, p_149749_3_, p_149749_4_);
         if (tileentityfurnace != null) {
            for (int i1 = 0; i1 < tileentityfurnace.getSizeInventory(); i1++) {
               ItemStack itemstack = tileentityfurnace.getStackInSlot(i1);
               if (itemstack != null) {
                  float f = field_149933_a.nextFloat() * 0.8F + 0.1F;
                  float f1 = field_149933_a.nextFloat() * 0.8F + 0.1F;
                  float f2 = field_149933_a.nextFloat() * 0.8F + 0.1F;

                  while (itemstack.stackSize > 0) {
                     int j1 = field_149933_a.nextInt(21) + 10;
                     if (j1 > itemstack.stackSize) {
                        j1 = itemstack.stackSize;
                     }

                     itemstack.stackSize -= j1;
                     EntityItem entityitem = new EntityItem(
                        p_149749_1_, p_149749_2_ + f, p_149749_3_ + f1, p_149749_4_ + f2, new ItemStack(itemstack.getItem(), j1, itemstack.getItemDamage())
                     );
                     if (itemstack.hasTagCompound()) {
                        entityitem.getEntityItem().setTagCompound((NBTTagCompound)itemstack.getTagCompound().copy());
                     }

                     float f3 = 0.05F;
                     entityitem.motionX = (float)field_149933_a.nextGaussian() * f3;
                     entityitem.motionY = (float)field_149933_a.nextGaussian() * f3 + 0.2F;
                     entityitem.motionZ = (float)field_149933_a.nextGaussian() * f3;
                     p_149749_1_.spawnEntityInWorld(entityitem);
                  }
               }
            }

            p_149749_1_.func_147453_f(p_149749_2_, p_149749_3_, p_149749_4_, p_149749_5_);
         }
      }

      super.breakBlock(p_149749_1_, p_149749_2_, p_149749_3_, p_149749_4_, p_149749_5_, p_149749_6_);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         TileEntityNukeCustom entity = (TileEntityNukeCustom)world.getTileEntity(x, y, z);
         if (entity != null) {
            FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
         }

         return true;
      } else {
         return false;
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block p_149695_5_) {
      if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.explode(world, x, y, z);
      }
   }

   public static void explodeCustom(
      World worldObj, double xCoord, double yCoord, double zCoord, float tnt, float nuke, float hydro, float amat, float dirty, float schrab, float euph
   ) {
      dirty = Math.min(dirty, 100.0F);
      if (euph > 0.0F) {
         EntityNukeExplosionMK3 ex = new EntityNukeExplosionMK3(worldObj);
         ex.posX = xCoord;
         ex.posY = yCoord;
         ex.posZ = zCoord;
         ex.destructionRange = 150;
         ex.speed = BombConfig.blastSpeed;
         ex.coefficient = 1.0F;
         ex.waste = false;
         worldObj.spawnEntityInWorld(ex);
         worldObj.playSoundEffect(xCoord, yCoord, zCoord, "random.explode", 100000.0F, 1.0F);
         EntityCloudFleijaRainbow cloud = new EntityCloudFleijaRainbow(worldObj, 50);
         cloud.posX = xCoord;
         cloud.posY = yCoord;
         cloud.posZ = zCoord;
         worldObj.spawnEntityInWorld(cloud);
      } else if (schrab > 0.0F) {
         schrab += amat / 2.0F + hydro / 4.0F + nuke / 8.0F + tnt / 16.0F;
         schrab = Math.min(schrab, 250.0F);
         EntityNukeExplosionMK3 ex = EntityNukeExplosionMK3.statFacFleija(worldObj, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, (int)schrab);
         if (!ex.isDead) {
            worldObj.spawnEntityInWorld(ex);
            EntityCloudFleija cloud = new EntityCloudFleija(worldObj, (int)schrab);
            cloud.setPosition(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
            worldObj.spawnEntityInWorld(cloud);
         }
      } else if (amat > 0.0F) {
         amat += hydro / 2.0F + nuke / 4.0F + tnt / 8.0F;
         amat = Math.min(amat, 350.0F);
         EntityBalefire bf = new EntityBalefire(worldObj);
         bf.setPosition(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
         bf.destructionRange = (int)amat;
         worldObj.spawnEntityInWorld(bf);
         EntityNukeTorex.statFacBale(worldObj, xCoord + 0.5, yCoord + 5.0, zCoord + 0.5, amat);
      } else if (hydro > 0.0F) {
         hydro += nuke / 2.0F + tnt / 4.0F;
         hydro = Math.min(hydro, 350.0F);
         dirty *= 0.25F;
         worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(worldObj, (int)hydro, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5).moreFallout((int)dirty));
         EntityNukeTorex.statFacStandard(worldObj, xCoord + 0.5, yCoord + 5.0, zCoord + 0.5, hydro);
      } else if (nuke > 0.0F) {
         nuke += tnt / 2.0F;
         nuke = Math.min(nuke, 200.0F);
         worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(worldObj, (int)nuke, xCoord + 0.5, yCoord + 5.0, zCoord + 0.5).moreFallout((int)dirty));
         EntityNukeTorex.statFacStandard(worldObj, xCoord + 0.5, yCoord + 5.0, zCoord + 0.5, nuke);
      } else if (tnt >= 75.0F) {
         tnt = Math.min(tnt, 150.0F);
         worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFacNoRad(worldObj, (int)tnt, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5));
         EntityNukeTorex.statFacStandard(worldObj, xCoord + 0.5, yCoord + 5.0, zCoord + 0.5, tnt);
      } else if (tnt > 0.0F) {
         ExplosionLarge.explode(worldObj, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, tnt, true, true, true);
      }
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (i == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (i == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (i == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }

      if (i == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }
   }

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         TileEntityNukeCustom entity = (TileEntityNukeCustom)world.getTileEntity(x, y, z);
         if (!entity.isFalling()) {
            entity.clearSlots();
            world.func_147480_a(x, y, z, false);
            explodeCustom(world, x + 0.5, y + 0.5, z + 0.5, entity.tnt, entity.nuke, entity.hydro, entity.amat, entity.dirty, entity.schrab, entity.euph);
            return IBomb.BombReturnCode.DETONATED;
         } else {
            EntityFallingNuke bomb = new EntityFallingNuke(world, entity.tnt, entity.nuke, entity.hydro, entity.amat, entity.dirty, entity.schrab, entity.euph);
            bomb.getDataWatcher().updateObject(20, (byte)world.getBlockMetadata(x, y, z));
            bomb.setPositionAndRotation(x + 0.5, y, z + 0.5, 0.0F, 0.0F);
            entity.clearSlots();
            world.setBlockToAir(x, y, z);
            world.spawnEntityInWorld(bomb);
            return IBomb.BombReturnCode.TRIGGERED;
         }
      } else {
         return IBomb.BombReturnCode.UNDEFINED;
      }
   }
}
