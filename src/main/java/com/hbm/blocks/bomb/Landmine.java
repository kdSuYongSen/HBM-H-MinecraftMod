package com.hbm.blocks.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.ServerConfig;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockAllocatorWater;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.interfaces.IBomb;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.tileentity.bomb.TileEntityLandmine;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockFence;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class Landmine extends BlockContainer implements IBomb {
   public static boolean safeMode = false;
   public double range;
   public double height;

   public Landmine(Material mat, double range, double height) {
      super(mat);
      this.range = range;
      this.height = height;
   }

   public TileEntity createNewTileEntity(World world, int i) {
      return new TileEntityLandmine();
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

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      float f = 0.0625F;
      if (this == ModBlocks.mine_ap) {
         this.setBlockBounds(5.0F * f, 0.0F, 5.0F * f, 11.0F * f, 1.0F * f, 11.0F * f);
      }

      if (this == ModBlocks.mine_he) {
         this.setBlockBounds(4.0F * f, 0.0F, 4.0F * f, 12.0F * f, 2.0F * f, 12.0F * f);
      }

      if (this == ModBlocks.mine_shrap) {
         this.setBlockBounds(5.0F * f, 0.0F, 5.0F * f, 11.0F * f, 1.0F * f, 11.0F * f);
      }

      if (this == ModBlocks.mine_fat) {
         this.setBlockBounds(5.0F * f, 0.0F, 4.0F * f, 11.0F * f, 6.0F * f, 12.0F * f);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) || BlockFence.func_149825_a(world.getBlock(x, y - 1, z));
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.explode(world, x, y, z);
      }

      if (!World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && !BlockFence.func_149825_a(world.getBlock(x, y - 1, z))) {
         if (!safeMode) {
            this.explode(world, x, y, z);
         } else {
            world.setBlockToAir(x, y, z);
         }
      }
   }

   public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta) {
      if (!safeMode) {
         this.explode(world, x, y, z);
      }

      super.onBlockDestroyedByPlayer(world, x, y, z, meta);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int i, float fx, float fy, float fz) {
      if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.defuser) {
         safeMode = true;
         world.setBlockToAir(x, y, z);
         ItemStack itemstack = new ItemStack(this, 1);
         float f = world.rand.nextFloat() * 0.6F + 0.2F;
         float f1 = world.rand.nextFloat() * 0.2F;
         float f2 = world.rand.nextFloat() * 0.6F + 0.2F;
         EntityItem entityitem = new EntityItem(world, x + f, y + f1 + 1.0F, z + f2, itemstack);
         float f3 = 0.05F;
         entityitem.motionX = (float)world.rand.nextGaussian() * f3;
         entityitem.motionY = (float)world.rand.nextGaussian() * f3 + 0.2F;
         entityitem.motionZ = (float)world.rand.nextGaussian() * f3;
         if (!world.isRemote) {
            world.spawnEntityInWorld(entityitem);
         }

         safeMode = false;
         return true;
      } else {
         return false;
      }
   }

   public boolean isWaterAbove(World world, int x, int y, int z) {
      for (int xo = -1; xo <= 1; xo++) {
         for (int zo = -1; zo <= 1; zo++) {
            Block blockAbove = world.getBlock(x + xo, y + 1, z + zo);
            if (blockAbove == Blocks.water || blockAbove == Blocks.flowing_water) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         safeMode = true;
         world.func_147480_a(x, y, z, false);
         safeMode = false;
         if (this == ModBlocks.mine_ap) {
            ExplosionVNT vnt = new ExplosionVNT(world, x + 0.5, y + 0.5, z + 0.5, 3.0F);
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(0.5, ServerConfig.MINE_AP_DAMAGE.get()).setupPiercing(5.0F, 0.2F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(5, 1.0F, 0.5F));
            vnt.explode();
         } else if (this == ModBlocks.mine_he) {
            ExplosionVNT vnt = new ExplosionVNT(world, x + 0.5, y + 0.5, z + 0.5, 4.0F);
            vnt.setBlockAllocator(new BlockAllocatorStandard());
            vnt.setBlockProcessor(new BlockProcessorStandard());
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, ServerConfig.MINE_HE_DAMAGE.get()).setupPiercing(15.0F, 0.2F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(15, 3.5F, 1.25F));
            vnt.explode();
         } else if (this == ModBlocks.mine_shrap) {
            ExplosionVNT vnt = new ExplosionVNT(world, x + 0.5, y + 0.5, z + 0.5, 3.0F);
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(0.5, ServerConfig.MINE_SHRAP_DAMAGE.get()));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(5, 1.0F, 0.5F));
            vnt.explode();
            ExplosionLarge.spawnShrapnelShower(world, x + 0.5, y + 0.5, z + 0.5, 0.0, 1.0, 0.0, 45, 0.2);
            ExplosionLarge.spawnShrapnels(world, x + 0.5, y + 0.5, z + 0.5, 5);
         } else if (this == ModBlocks.mine_naval) {
            ExplosionVNT vnt = new ExplosionVNT(world, x + 5, y + 5, z + 5, 25.0F);
            vnt.setBlockAllocator(new BlockAllocatorWater(32));
            vnt.setBlockProcessor(new BlockProcessorStandard());
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(0.5, ServerConfig.MINE_NAVAL_DAMAGE.get()).setupPiercing(5.0F, 0.2F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(10, 1.0F, 0.5F));
            vnt.explode();
            ExplosionLarge.spawnParticlesRadial(world, x + 0.5, y + 2, z + 0.5, 30);
            ExplosionLarge.spawnRubble(world, x + 0.5, y + 0.5, z + 0.5, 5);
            if (this.isWaterAbove(world, x, y, z)) {
               ExplosionLarge.spawnFoam(world, x + 0.5, y + 0.5, z + 0.5, 60);
            }
         } else if (this == ModBlocks.mine_fat) {
            ExplosionVNT vnt = new ExplosionVNT(world, x + 0.5, y + 0.5, z + 0.5, 10.0F);
            vnt.setBlockAllocator(new BlockAllocatorStandard(64));
            vnt.setBlockProcessor(new BlockProcessorStandard());
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(2.0, ServerConfig.MINE_NUKE_DAMAGE.get()).withRangeMod(1.5F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.explode();
            XFactoryCatapult.incrementRad(world, x, y, z, 1.5F);
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "muke");
            data.setBoolean("balefire", MainRegistry.polaroidID == 11 || world.rand.nextInt(100) == 0);
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new AuxParticlePacketNT(data, x + 0.5, y + 0.5, z + 0.5), new TargetPoint(world.provider.dimensionId, x + 0.5, y + 0.5, z + 0.5, 250.0)
               );
            SatelliteDetector.reportEvent(world, 300, SatelliteDetector.BurstIntensity.LOW, x + 0.5, z + 0.5);
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:weapon.mukeExplosion", 25.0F, 0.9F);
         }
      }

      return IBomb.BombReturnCode.DETONATED;
   }
}
