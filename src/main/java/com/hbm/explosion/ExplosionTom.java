package com.hbm.explosion;

import com.hbm.blocks.ModBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ExplosionTom {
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
   }

   public void readFromNbt(NBTTagCompound nbt, String name) {
      this.posX = nbt.getInteger(name + "posX");
      this.posY = nbt.getInteger(name + "posY");
      this.posZ = nbt.getInteger(name + "posZ");
      this.lastposX = nbt.getInteger(name + "lastposX");
      this.lastposZ = nbt.getInteger(name + "lastposZ");
      this.radius = nbt.getInteger(name + "radius");
      this.radius2 = nbt.getInteger(name + "radius2");
      this.n = nbt.getInteger(name + "n");
      this.nlimit = nbt.getInteger(name + "nlimit");
      this.shell = nbt.getInteger(name + "shell");
      this.leg = nbt.getInteger(name + "leg");
      this.element = nbt.getInteger(name + "element");
   }

   public ExplosionTom(int x, int y, int z, World world, int rad) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      this.worldObj = world;
      this.radius = rad;
      this.radius2 = this.radius * this.radius;
      this.nlimit = this.radius2 * 4;
   }

   public boolean update() {
      this.breakColumn(this.lastposX, this.lastposZ);
      this.shell = (int)Math.floor((Math.sqrt(this.n) + 1.0) / 2.0);
      int shell2 = this.shell * 2;
      this.leg = (int)Math.floor((this.n - (shell2 - 1) * (shell2 - 1)) / shell2);
      this.element = this.n - (shell2 - 1) * (shell2 - 1) - shell2 * this.leg - this.shell + 1;
      this.lastposX = this.leg == 0 ? this.shell : (this.leg == 1 ? -this.element : (this.leg == 2 ? -this.shell : this.element));
      this.lastposZ = this.leg == 0 ? this.element : (this.leg == 1 ? this.shell : (this.leg == 2 ? -this.element : -this.shell));
      this.n++;
      return this.n > this.nlimit;
   }

   private void breakColumn(int x, int z) {
      int dist = this.radius2 - (x * x + z * z);
      if (dist > 0) {
         int pX = this.posX + x;
         int pZ = this.posZ + z;
         double X = Math.pow(this.posX - pX, 2.0);
         double Z = Math.pow(this.posZ - pZ, 2.0);
         double distance = MathHelper.sqrt_double(X + Z);
         int y = 256;
         int terrain = 63;
         double cA = terrain - Math.pow(Math.E, -Math.pow(Math.sqrt(x * x + z * z), 2.0) / 40000.0) * 13.0 + this.worldObj.rand.nextInt(2);
         double cB = cA + Math.pow(Math.E, -Math.pow(Math.sqrt(x * x + z * z) - 200.0, 2.0) / 400.0) * 13.0;
         int craterFloor = (int)(cB + Math.pow(Math.E, -Math.pow(Math.sqrt(x * x + z * z) - 500.0, 2.0) / 2000.0) * 37.0);

         for (int i = 256; i > 0; i--) {
            if (i == craterFloor || this.worldObj.getBlock(pX, i, pZ) != Blocks.air) {
               y = i;
               break;
            }
         }

         int height = terrain - 14;
         int offset = 20;

         for (int threshold = (int)((float)Math.sqrt(x * x + z * z) * (height + offset) / this.radius) + this.worldObj.rand.nextInt(2) - offset;
            y > threshold && y != 0;
            y--
         ) {
            if (y <= craterFloor) {
               if (this.worldObj.rand.nextInt(200) == 0) {
                  this.worldObj.setBlock(pX, y, pZ, ModBlocks.ore_tektite_osmiridium, 0, 2);
               } else {
                  this.worldObj.setBlock(pX, y, pZ, ModBlocks.tektite, 0, 2);
               }
            } else if (y > terrain + 1) {
               if (distance < 500.0) {
                  for (int ix = -2; ix < 3; ix++) {
                     for (int j = -2; j < 3; j++) {
                        for (int k = -2; k < 3; k++) {
                           if (this.worldObj.getBlock(pX + ix, y + j, pZ + k).getMaterial() == Material.water
                              || this.worldObj.getBlock(pX + ix, y + j, pZ + k).getMaterial() == Material.ice
                              || this.worldObj.getBlock(pX + ix, y + j, pZ + k).getMaterial() == Material.snow
                              || this.worldObj.getBlock(pX + ix, y + j, pZ + k).getMaterial().getCanBurn()) {
                              this.worldObj.setBlockToAir(pX + ix, y + j, pZ + k);
                              this.worldObj.setBlockToAir(pX, y, pZ);
                           }
                        }
                     }
                  }

                  this.worldObj.setBlock(pX, y, pZ, Blocks.air, 0, 2);
               }
            } else {
               for (int ix = -2; ix < 3; ix++) {
                  for (int j = -2; j < 3; j++) {
                     for (int kx = -2; kx < 3; kx++) {
                        if (this.worldObj.getBlock(pX + ix, y + j, pZ + kx).getMaterial() == Material.water
                           || this.worldObj.getBlock(pX + ix, y + j, pZ + kx).getMaterial() == Material.ice
                           || this.worldObj.getBlock(pX + ix, y, pZ + kx) == Blocks.air) {
                           this.worldObj.setBlock(pX + ix, y, pZ + kx, Blocks.lava, 0, 2);
                           this.worldObj.setBlock(pX, y, pZ, Blocks.lava, 0, 2);
                        }
                     }
                  }
               }

               this.worldObj.setBlock(pX, y, pZ, Blocks.lava, 0, 2);
            }
         }
      }
   }
}
