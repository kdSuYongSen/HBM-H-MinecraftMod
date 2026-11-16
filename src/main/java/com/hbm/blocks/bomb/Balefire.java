package com.hbm.blocks.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.potion.HbmPotion;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import java.util.Random;
import net.minecraft.block.BlockFire;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class Balefire extends BlockFire {
   private IIcon icon;

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister register) {
      this.icon = register.registerIcon(this.getTextureName());
   }

   @SideOnly(Side.CLIENT)
   public IIcon getFireIcon(int i) {
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return this.icon;
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      if (world.getGameRules().getGameRuleBooleanValue("doFireTick")) {
         if (!this.canPlaceBlockAt(world, x, y, z)) {
            world.setBlockToAir(x, y, z);
         }

         int meta = world.getBlockMetadata(x, y, z);
         if (meta < 15) {
            world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world) + rand.nextInt(10));
         }

         if (!this.canNeighborBurn(world, x, y, z) && !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
            world.setBlockToAir(x, y, z);
         } else if (meta < 15) {
            this.tryCatchFire(world, x + 1, y, z, 500, rand, meta, ForgeDirection.WEST);
            this.tryCatchFire(world, x - 1, y, z, 500, rand, meta, ForgeDirection.EAST);
            this.tryCatchFire(world, x, y - 1, z, 300, rand, meta, ForgeDirection.UP);
            this.tryCatchFire(world, x, y + 1, z, 300, rand, meta, ForgeDirection.DOWN);
            this.tryCatchFire(world, x, y, z - 1, 500, rand, meta, ForgeDirection.SOUTH);
            this.tryCatchFire(world, x, y, z + 1, 500, rand, meta, ForgeDirection.NORTH);
            int h = 3;

            for (int ix = x - h; ix <= x + h; ix++) {
               for (int iz = z - h; iz <= z + h; iz++) {
                  for (int iy = y - 1; iy <= y + 4; iy++) {
                     if (ix != x || iy != y || iz != z) {
                        int fireLimit = 100;
                        if (iy > y + 1) {
                           fireLimit += (iy - (y + 1)) * 100;
                        }

                        if (world.getBlock(ix, iy, iz) == ModBlocks.balefire && world.getBlockMetadata(ix, iy, iz) > meta + 1) {
                           world.setBlock(ix, iy, iz, this, meta + 1, 3);
                        } else {
                           int neighborFireChance = this.getChanceOfNeighborsEncouragingFire(world, ix, iy, iz);
                           if (neighborFireChance > 0) {
                              int adjustedFireChance = (neighborFireChance + 40 + world.difficultySetting.getDifficultyId() * 7) / (meta + 30);
                              if (adjustedFireChance > 0 && rand.nextInt(fireLimit) <= adjustedFireChance) {
                                 world.setBlock(ix, iy, iz, this, meta + 1, 3);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void tryCatchFire(World world, int x, int y, int z, int chance, Random rand, int fireMetadata, ForgeDirection face) {
      int flammability = world.getBlock(x, y, z).getFlammability(world, x, y, z, face);
      if (rand.nextInt(chance) < flammability) {
         boolean flag = world.getBlock(x, y, z) == Blocks.tnt;
         world.setBlock(x, y, z, this, fireMetadata + 1, 3);
         if (flag) {
            Blocks.tnt.onBlockDestroyedByPlayer(world, x, y, z, 1);
         }
      }
   }

   private boolean canNeighborBurn(World world, int x, int y, int z) {
      return this.canCatchFire(world, x + 1, y, z, ForgeDirection.WEST)
         || this.canCatchFire(world, x - 1, y, z, ForgeDirection.EAST)
         || this.canCatchFire(world, x, y - 1, z, ForgeDirection.UP)
         || this.canCatchFire(world, x, y + 1, z, ForgeDirection.DOWN)
         || this.canCatchFire(world, x, y, z - 1, ForgeDirection.SOUTH)
         || this.canCatchFire(world, x, y, z + 1, ForgeDirection.NORTH);
   }

   private int getChanceOfNeighborsEncouragingFire(World world, int x, int y, int z) {
      if (!world.isAirBlock(x, y, z)) {
         return 0;
      } else {
         int spread = 0;
         spread = this.getChanceToEncourageFire(world, x + 1, y, z, spread, ForgeDirection.WEST);
         spread = this.getChanceToEncourageFire(world, x - 1, y, z, spread, ForgeDirection.EAST);
         spread = this.getChanceToEncourageFire(world, x, y - 1, z, spread, ForgeDirection.UP);
         spread = this.getChanceToEncourageFire(world, x, y + 1, z, spread, ForgeDirection.DOWN);
         spread = this.getChanceToEncourageFire(world, x, y, z - 1, spread, ForgeDirection.SOUTH);
         return this.getChanceToEncourageFire(world, x, y, z + 1, spread, ForgeDirection.NORTH);
      }
   }

   public boolean canCatchFire(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
      return world.getBlock(x, y, z).isFlammable(world, x, y, z, face);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      entity.setFire(10);
      if (entity instanceof EntityLivingBase) {
         ((EntityLivingBase)entity).addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 100, 9));
      }
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      return Color.HSBtoRGB(0.0F, 0.0F, 1.0F - meta / 30.0F);
   }

   public int getRenderType() {
      return 1;
   }
}
