// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/explosion/ExplosionBalefire.java（1:1，仅重写包名）
package com.hbm.hashup.space.explosion;

import com.hbm.blocks.ModBlocks;
import com.hbm.util.ParticleUtil;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceBlocks;

public class SpaceExplosionBalefire {
   public int posX;
   public int posY;
   public int posZ;
   public int lastposX = 0;
   public int lastposZ = 0;
   public int radius;
   public int radius2;
   public World worldObj;
   private int n = 1;
   private int nlimit;
   private int shell;
   private int leg;
   private int element;
   private boolean antimatter = false;

   public void saveToNbt(NBTTagCompound nbt, String name) {
      nbt.setInteger(name + "posX", this.posX);
      nbt.setInteger(name + "posY", this.posY);
      nbt.setInteger(name + "posZ", this.posZ);
      nbt.setInteger(name + "lastposX", this.lastposX);
      nbt.setInteger(name + "lastposZ", this.lastposZ);
      nbt.setInteger(name + "radius", this.radius);
      nbt.setInteger(name + "radius2", this.radius2);
      nbt.setInteger(name + "n", this.n);
      nbt.setInteger(name + "nlimit", this.nlimit);
      nbt.setInteger(name + "shell", this.shell);
      nbt.setInteger(name + "leg", this.leg);
      nbt.setInteger(name + "element", this.element);
      nbt.setBoolean(name + "antimatter", this.antimatter);
   }

   public void readFromNbt(NBTTagCompound nbt, String name) {
      this.posX = nbt.getInteger(name + "posX");
      this.posY = nbt.getInteger(name + "posY");
      this.posZ = nbt.getInteger(name + "posZ");
      this.lastposX = nbt.getInteger(name + "lastposX");
      this.lastposZ = nbt.getInteger(name + "lastposZ");
      this.radius = nbt.getInteger(name + "radius");
      this.radius2 = nbt.getInteger(name + "radius2");
      this.n = Math.max(nbt.getInteger(name + "n"), 1);
      this.nlimit = nbt.getInteger(name + "nlimit");
      this.shell = nbt.getInteger(name + "shell");
      this.leg = nbt.getInteger(name + "leg");
      this.element = nbt.getInteger(name + "element");
      this.antimatter = nbt.getBoolean(name + "antimatter");
   }

   public SpaceExplosionBalefire(int x, int y, int z, World world, int rad, boolean antimatter) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      this.worldObj = world;
      this.radius = rad;
      this.radius2 = this.radius * this.radius;
      this.nlimit = this.radius2 * 4;
      this.antimatter = antimatter;
   }

   public boolean update() {
      if (this.n == 0) {
         return true;
      } else {
         this.breakColumn(this.lastposX, this.lastposZ);
         this.shell = (int)Math.floor((Math.sqrt(this.n) + 1.0) / 2.0);
         int shell2 = this.shell * 2;
         if (shell2 == 0) {
            return true;
         } else {
            this.leg = (int)Math.floor((this.n - (shell2 - 1) * (shell2 - 1)) / shell2);
            this.element = this.n - (shell2 - 1) * (shell2 - 1) - shell2 * this.leg - this.shell + 1;
            this.lastposX = this.leg == 0 ? this.shell : (this.leg == 1 ? -this.element : (this.leg == 2 ? -this.shell : this.element));
            this.lastposZ = this.leg == 0 ? this.element : (this.leg == 1 ? this.shell : (this.leg == 2 ? -this.element : -this.shell));
            this.n++;
            return this.n > this.nlimit;
         }
      }
   }

   private void breakColumn(int x, int z) {
      int dist = (int)(this.radius - Math.sqrt(x * x + z * z));
      if (dist > 0) {
         int pX = this.posX + x;
         int pZ = this.posZ + z;
         int y = this.worldObj.getHeightValue(pX, pZ);
         int maxdepth = (int)(10.0 + this.radius * 0.25);
         int depth = (int)(maxdepth * dist / this.radius + Math.sin(dist * 0.15 + 2.0) * 2.0);
         depth = Math.max(y - depth, 0);

         while (y > depth) {
            if (this.worldObj.getBlock(pX, y, pZ) == ModBlocks.block_schrabidium_cluster && !this.antimatter) {
               if (this.worldObj.rand.nextInt(10) == 0) {
                  this.worldObj.setBlock(pX, y + 1, pZ, ModBlocks.balefire);
                  this.worldObj.setBlock(pX, y, pZ, ModBlocks.block_euphemium_cluster, this.worldObj.getBlockMetadata(pX, y, pZ), 3);
               }

               return;
            }

            Material m = this.worldObj.getBlock(pX, y, pZ).getMaterial();
            if ((m == Material.craftedSnow || m == Material.snow || m == Material.ice || m == Material.packedIce) && this.antimatter) {
               ParticleUtil.spawnGasFlame(this.worldObj, pX, y, pZ, x, y, z);
            } else {
               if (this.worldObj.getBlock(pX, y, pZ) != SpaceBlocks.plasma) {
                  this.worldObj.setBlockToAir(pX, y, pZ);
               }

               y--;
            }
         }

         if (this.worldObj.rand.nextInt(10) == 0 && !this.antimatter) {
            this.worldObj.setBlock(pX, depth + 1, pZ, ModBlocks.balefire);
            if (this.worldObj.getBlock(pX, y, pZ) == ModBlocks.block_schrabidium_cluster && !this.antimatter) {
               this.worldObj.setBlock(pX, y, pZ, ModBlocks.block_euphemium_cluster, this.worldObj.getBlockMetadata(pX, y, pZ), 3);
            }
         }

         for (int i = depth; i > depth - 5; i--) {
            Random rand = new Random();
            double d = dist / 100;
            double chance = 1.0 - d;
            if (rand.nextInt(dist) == 0 && this.antimatter) {
               this.worldObj.setBlock(pX, depth, pZ, ModBlocks.volcanic_lava_block);
            }

            if (this.worldObj.getBlock(pX, i, pZ) == Blocks.stone) {
               this.worldObj.setBlock(pX, i, pZ, ModBlocks.sellafield_slaked);
            }
         }
      }
   }
}
