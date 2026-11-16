package com.hbm.blocks.generic;

import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockNetherCoal extends BlockOutgas {
   public BlockNetherCoal(Material mat, boolean randomTick, int rate, boolean onBreak) {
      super(mat, randomTick, rate, onBreak);
   }

   @Override
   public Item getItemDropped(int i, Random rand, int j) {
      return ModItems.coal_infernal;
   }

   @Override
   public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
      entity.setFire(3);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
      super.randomDisplayTick(world, x, y, z, rand);

      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         if (dir != ForgeDirection.DOWN && world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ).getMaterial() == Material.air) {
            double ix = x + 0.5F + dir.offsetX + rand.nextDouble() - 0.5;
            double iy = y + 0.5F + dir.offsetY + rand.nextDouble() - 0.5;
            double iz = z + 0.5F + dir.offsetZ + rand.nextDouble() - 0.5;
            if (dir.offsetX != 0) {
               ix = x + 0.5F + dir.offsetX * 0.5 + rand.nextDouble() * 0.125 * dir.offsetX;
            }

            if (dir.offsetY != 0) {
               iy = y + 0.5F + dir.offsetY * 0.5 + rand.nextDouble() * 0.125 * dir.offsetY;
            }

            if (dir.offsetZ != 0) {
               iz = z + 0.5F + dir.offsetZ * 0.5 + rand.nextDouble() * 0.125 * dir.offsetZ;
            }

            world.spawnParticle("flame", ix, iy, iz, 0.0, 0.0, 0.0);
            world.spawnParticle("smoke", ix, iy, iz, 0.0, 0.0, 0.0);
            world.spawnParticle("smoke", ix, iy, iz, 0.0, 0.1, 0.0);
         }
      }
   }
}
