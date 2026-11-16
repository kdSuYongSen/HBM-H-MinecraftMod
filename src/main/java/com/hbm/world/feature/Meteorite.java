package com.hbm.world.feature;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.interfaces.Spaghetti;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

@Spaghetti("why")
public class Meteorite {
   public static boolean safeMode = false;
   public static HashSet<Block> replacables = new HashSet<>();

   public void generate(World world, Random rand, int x, int y, int z, boolean safe, boolean allowSpecials, boolean damagingImpact) {
      safeMode = safe;
      if (replacables.isEmpty()) {
         generateReplacables();
      }

      if (damagingImpact) {
         for (Entity e : world.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(x - 7.5, y - 7.5, z - 7.5, x + 7.5, y + 7.5, z + 7.5))) {
            e.attackEntityFrom(ModDamageSource.meteorite, 1000.0F);
         }
      }

      if (WorldConfig.enableSpecialMeteors && allowSpecials) {
         switch (rand.nextInt(300)) {
            case 0:
               List<ItemStack> list0 = new ArrayList<>();
               list0.add(new ItemStack(ModBlocks.block_meteor));
               this.generateBox(world, rand, x, y, z, list0);
               return;
            case 1:
               List<ItemStack> list1 = new ArrayList<>();
               list1.addAll(this.getRandomOre(rand));
               int i = list1.size();

               for (int j = 0; j < i; j++) {
                  list1.add(new ItemStack(ModBlocks.block_meteor_broken));
               }

               this.generateSphere7x7(world, rand, x, y, z, list1);
               return;
            case 2:
               List<ItemStack> list2 = new ArrayList<>();
               list2.addAll(this.getRandomOre(rand));
               int k = list2.size() / 2;

               for (int j = 0; j < k; j++) {
                  list2.add(new ItemStack(ModBlocks.block_meteor_broken));
               }

               this.generateSphere5x5(world, rand, x, y, z, list2);
               return;
            case 3:
               List<ItemStack> list3 = new ArrayList<>();
               list3.addAll(this.getRandomOre(rand));
               this.generateBox(world, rand, x, y, z, list3);
               return;
            case 4:
               world.createExplosion(null, x + 0.5, y + 0.5, z + 0.5, 15.0F, !safe);
               ExplosionLarge.spawnRubble(world, x, y, z, 25);
               return;
            case 5:
               List<ItemStack> list4 = new ArrayList<>();
               list4.add(new ItemStack(ModBlocks.block_meteor_treasure));
               list4.add(new ItemStack(ModBlocks.block_meteor_broken));
               this.generateSphere7x7(world, rand, x, y, z, list4);
               return;
            case 6:
               List<ItemStack> list5 = new ArrayList<>();
               list5.add(new ItemStack(ModBlocks.block_meteor_treasure));
               list5.add(new ItemStack(ModBlocks.block_meteor_treasure));
               list5.add(new ItemStack(ModBlocks.block_meteor_broken));
               this.generateSphere5x5(world, rand, x, y, z, list5);
               return;
            case 7:
               List<ItemStack> list6 = new ArrayList<>();
               list6.add(new ItemStack(ModBlocks.block_meteor_treasure));
               this.generateBox(world, rand, x, y, z, list6);
               return;
            case 8:
               List<ItemStack> list7 = new ArrayList<>();
               list7.add(new ItemStack(ModBlocks.block_meteor_treasure));
               List<ItemStack> list8 = new ArrayList<>();
               list8.add(new ItemStack(ModBlocks.toxic_block));
               this.generateSphere7x7(world, rand, x, y, z, list7);
               this.generateSphere5x5(world, rand, x, y, z, list8);
               return;
            case 9:
               List<ItemStack> list9 = new ArrayList<>();
               list9.add(new ItemStack(ModBlocks.block_meteor_broken));
               this.generateSphere9x9(world, rand, x, y, z, list9);
               this.generateSphere7x7(world, rand, x, y, z, this.getRandomOre(rand));
               return;
            case 10:
               List<ItemStack> list10 = new ArrayList<>();
               list10.add(new ItemStack(ModBlocks.block_meteor_broken));
               this.generateSphere5x5(world, rand, x, y, z, list10);
               this.setBlock(world, x, y, z, ModBlocks.taint, 9, 2);
               return;
            case 11:
            default:
               break;
            case 12:
               world.createExplosion(null, x + 0.5, y + 0.5, z + 0.5, 10.0F, !safe);
               ItemStack stack = new ItemStack(ModItems.gun_b92);
               stack.setStackDisplayName("\u00a79Star Blaster\u00a7r");
               EntityItem blaster = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, stack);
               world.spawnEntityInWorld(blaster);
               return;
         }
      }

      switch (rand.nextInt(3)) {
         case 0:
            this.generateLarge(world, rand, x, y, z);
            break;
         case 1:
            this.generateMedium(world, rand, x, y, z);
            break;
         case 2:
            this.generateSmall(world, rand, x, y, z);
      }
   }

   public void generateLarge(World world, Random rand, int x, int y, int z) {
      int hull = rand.nextInt(4);
      int outerPadding = 0;
      if (hull == 2) {
         outerPadding = 1 + rand.nextInt(2);
      } else if (hull == 3) {
         outerPadding = 2;
      }

      int innerPadding = rand.nextInt(hull == 0 ? 3 : 2);
      int core = rand.nextInt(2);
      if (innerPadding > 0) {
         core = 2;
      }

      List<ItemStack> hullL = new ArrayList<>();
      switch (hull) {
         case 0:
            hullL.add(new ItemStack(ModBlocks.block_meteor_molten));
            break;
         case 1:
            hullL.add(new ItemStack(ModBlocks.block_meteor_cobble));
            break;
         case 2:
            for (int i = 0; i < 99; i++) {
               hullL.add(new ItemStack(ModBlocks.block_meteor_broken));
            }

            hullL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 3:
            hullL.add(new ItemStack(ModBlocks.block_meteor_molten));
            hullL.add(new ItemStack(ModBlocks.block_meteor_broken));
      }

      List<ItemStack> opL = new ArrayList<>();
      switch (outerPadding) {
         case 0:
            opL.add(new ItemStack(ModBlocks.block_meteor_cobble));
            break;
         case 1:
            for (int i = 0; i < 99; i++) {
               opL.add(new ItemStack(ModBlocks.block_meteor_broken));
            }

            opL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 2:
            opL.add(new ItemStack(ModBlocks.block_meteor_cobble));
            opL.add(new ItemStack(ModBlocks.block_meteor_broken));
      }

      List<ItemStack> ipL = new ArrayList<>();
      switch (innerPadding) {
         case 0:
            for (int i = 0; i < 99; i++) {
               ipL.add(new ItemStack(ModBlocks.block_meteor_broken));
            }

            ipL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 1:
            ipL.add(new ItemStack(ModBlocks.block_meteor_broken));
            break;
         case 2:
            ipL.add(new ItemStack(ModBlocks.block_meteor_cobble));
      }

      List<ItemStack> coreL = new ArrayList<>();
      switch (core) {
         case 0:
            coreL.add(new ItemStack(ModBlocks.block_meteor));
            break;
         case 1:
            coreL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 2:
            coreL.addAll(this.getRandomOre(rand));
      }

      switch (rand.nextInt(5)) {
         case 0:
            this.genL1(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 1:
            this.genL2(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 2:
            this.genL3(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 3:
            this.genL4(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 4:
            this.genL5(world, rand, x, y, z, hullL, opL, ipL, coreL);
      }
   }

   public void generateMedium(World world, Random rand, int x, int y, int z) {
      int hull = rand.nextInt(4);
      int outerPadding = 0;
      if (hull == 2) {
         outerPadding = 1 + rand.nextInt(2);
      } else if (hull == 3) {
         outerPadding = 2;
      }

      int innerPadding = rand.nextInt(hull == 0 ? 3 : 2);
      int core = rand.nextInt(2);
      if (innerPadding > 0) {
         core = 2;
      }

      List<ItemStack> hullL = new ArrayList<>();
      switch (hull) {
         case 0:
            hullL.add(new ItemStack(ModBlocks.block_meteor_molten));
            break;
         case 1:
            hullL.add(new ItemStack(ModBlocks.block_meteor_cobble));
            break;
         case 2:
            for (int i = 0; i < 99; i++) {
               hullL.add(new ItemStack(ModBlocks.block_meteor_broken));
            }

            hullL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 3:
            hullL.add(new ItemStack(ModBlocks.block_meteor_molten));
            hullL.add(new ItemStack(ModBlocks.block_meteor_broken));
      }

      List<ItemStack> opL = new ArrayList<>();
      switch (outerPadding) {
         case 0:
            opL.add(new ItemStack(ModBlocks.block_meteor_cobble));
            break;
         case 1:
            for (int i = 0; i < 99; i++) {
               opL.add(new ItemStack(ModBlocks.block_meteor_broken));
            }

            opL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 2:
            opL.add(new ItemStack(ModBlocks.block_meteor_cobble));
            opL.add(new ItemStack(ModBlocks.block_meteor_broken));
      }

      List<ItemStack> ipL = new ArrayList<>();
      switch (innerPadding) {
         case 0:
            for (int i = 0; i < 99; i++) {
               ipL.add(new ItemStack(ModBlocks.block_meteor_broken));
            }

            ipL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 1:
            ipL.add(new ItemStack(ModBlocks.block_meteor_broken));
            break;
         case 2:
            ipL.add(new ItemStack(ModBlocks.block_meteor_cobble));
      }

      List<ItemStack> coreL = new ArrayList<>();
      switch (core) {
         case 0:
            coreL.add(new ItemStack(ModBlocks.block_meteor));
            break;
         case 1:
            coreL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 2:
            coreL.addAll(this.getRandomOre(rand));
      }

      List<ItemStack> sCore = new ArrayList<>();
      switch (core) {
         case 0:
            sCore.add(new ItemStack(ModBlocks.block_meteor));
            break;
         case 1:
            sCore.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 2:
            sCore.add(new ItemStack(ModBlocks.block_meteor_treasure));
            sCore.add(new ItemStack(ModBlocks.block_meteor));
      }

      switch (rand.nextInt(6)) {
         case 0:
            this.genM1(world, rand, x, y, z, hullL, opL, ipL, sCore);
            break;
         case 1:
            this.genM2(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 2:
            this.genM3(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 3:
            this.genM4(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 4:
            this.genM5(world, rand, x, y, z, hullL, opL, ipL, coreL);
            break;
         case 5:
            this.genM6(world, rand, x, y, z, hullL, opL, ipL, coreL);
      }
   }

   public void generateSmall(World world, Random rand, int x, int y, int z) {
      int hull = rand.nextInt(4);
      int core = rand.nextInt(3);
      List<ItemStack> hullL = new ArrayList<>();
      switch (hull) {
         case 0:
            hullL.add(new ItemStack(ModBlocks.block_meteor_molten));
            break;
         case 1:
            hullL.add(new ItemStack(ModBlocks.block_meteor_cobble));
            break;
         case 2:
            for (int i = 0; i < 99; i++) {
               hullL.add(new ItemStack(ModBlocks.block_meteor_broken));
            }

            hullL.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 3:
            hullL.add(new ItemStack(ModBlocks.block_meteor_molten));
            hullL.add(new ItemStack(ModBlocks.block_meteor_broken));
      }

      List<ItemStack> sCore = new ArrayList<>();
      switch (core) {
         case 0:
            sCore.add(new ItemStack(ModBlocks.block_meteor));
            break;
         case 1:
            sCore.add(new ItemStack(ModBlocks.block_meteor_treasure));
            break;
         case 2:
            sCore.add(new ItemStack(ModBlocks.block_meteor_treasure));
            sCore.add(new ItemStack(ModBlocks.block_meteor));
      }

      this.generateBox(world, rand, x, y, z, hullL);
      ItemStack stack = sCore.get(rand.nextInt(sCore.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genL1(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere7x7(world, rand, x, y, z, hull);
      this.generateStar5x5(world, rand, x, y, z, op);
      this.generateStar3x3(world, rand, x, y, z, ip);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genL2(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere7x7(world, rand, x, y, z, hull);
      this.generateSphere5x5(world, rand, x, y, z, op);
      this.generateStar3x3(world, rand, x, y, z, ip);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genL3(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere7x7(world, rand, x, y, z, hull);
      this.generateSphere5x5(world, rand, x, y, z, op);
      this.generateBox(world, rand, x, y, z, ip);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genL4(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere7x7(world, rand, x, y, z, hull);
      this.generateSphere5x5(world, rand, x, y, z, op);
      this.generateBox(world, rand, x, y, z, ip);
      this.generateStar3x3(world, rand, x, y, z, this.getRandomOre(rand));
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genL5(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere7x7(world, rand, x, y, z, hull);
      this.generateSphere5x5(world, rand, x, y, z, op);
      this.generateStar5x5(world, rand, x, y, z, ip);
      this.generateStar3x3(world, rand, x, y, z, this.getRandomOre(rand));
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genM1(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere5x5(world, rand, x, y, z, hull);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genM2(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere5x5(world, rand, x, y, z, hull);
      this.generateStar3x3(world, rand, x, y, z, op);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genM3(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere5x5(world, rand, x, y, z, hull);
      this.generateBox(world, rand, x, y, z, op);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genM4(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere5x5(world, rand, x, y, z, hull);
      this.generateBox(world, rand, x, y, z, op);
      this.generateStar3x3(world, rand, x, y, z, ip);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genM5(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere5x5(world, rand, x, y, z, hull);
      this.generateBox(world, rand, x, y, z, ip);
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void genM6(World world, Random rand, int x, int y, int z, List<ItemStack> hull, List<ItemStack> op, List<ItemStack> ip, List<ItemStack> core) {
      this.generateSphere5x5(world, rand, x, y, z, hull);
      this.generateBox(world, rand, x, y, z, ip);
      this.generateStar3x3(world, rand, x, y, z, this.getRandomOre(rand));
      ItemStack stack = core.get(rand.nextInt(core.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void generateSphere7x7(World world, Random rand, int x, int y, int z, List<ItemStack> set) {
      for (int a = -3; a < 4; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -3; b < 4; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -3; c < 4; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -2; a < 3; a++) {
         for (int b = -2; b < 3; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -2; b < 3; b++) {
            for (int c = -2; c < 3; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -2; a < 3; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -2; c < 3; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }
   }

   public void generateSphere5x5(World world, Random rand, int x, int y, int z, List<ItemStack> set) {
      for (int a = -2; a < 3; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -2; b < 3; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -2; c < 3; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }
   }

   public void generateSphere9x9(World world, Random rand, int x, int y, int z, List<ItemStack> set) {
      for (int a = -4; a < 5; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -4; b < 5; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -4; c < 5; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -1; a < 2; a++) {
         for (int b = -3; b < 4; b++) {
            for (int c = -3; c < 4; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -3; a < 4; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -3; c < 4; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -3; a < 4; a++) {
         for (int b = -3; b < 4; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -3; a < 4; a++) {
         for (int b = -2; b < 3; b++) {
            for (int c = -2; c < 3; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -2; a < 3; a++) {
         for (int b = -3; b < 4; b++) {
            for (int c = -2; c < 3; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      for (int a = -2; a < 3; a++) {
         for (int b = -2; b < 3; b++) {
            for (int c = -3; c < 4; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }
   }

   public void generateBox(World world, Random rand, int x, int y, int z, List<ItemStack> set) {
      for (int a = -1; a < 2; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }
   }

   public void generateStar5x5(World world, Random rand, int x, int y, int z, List<ItemStack> set) {
      for (int a = -1; a < 2; a++) {
         for (int b = -1; b < 2; b++) {
            for (int c = -1; c < 2; c++) {
               ItemStack stack = set.get(rand.nextInt(set.size()));
               this.setBlock(world, x + a, y + b, z + c, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
            }
         }
      }

      ItemStack stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x + 2, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x - 2, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y + 2, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y - 2, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y, z + 2, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y, z - 2, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public void generateStar3x3(World world, Random rand, int x, int y, int z, List<ItemStack> set) {
      ItemStack stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x + 1, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x - 1, y, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y + 1, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y - 1, z, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y, z + 1, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
      stack = set.get(rand.nextInt(set.size()));
      this.setBlock(world, x, y, z - 1, Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 2);
   }

   public List<ItemStack> getRandomOre(Random rand) {
      List<ItemStack> ores = new ArrayList<>();

      for (BlockEnums.EnumMeteorType num : BlockEnums.EnumMeteorType.values()) {
         ores.add(OreDictManager.DictFrame.fromOne(ModBlocks.ore_meteor, num));
      }

      return ores;
   }

   private void setBlock(World world, int x, int y, int z, Block b, int meta, int flag) {
      Block target = world.getBlock(x, y, z);
      if (!safeMode || target.isReplaceable(world, x, y, z) || replacables.contains(target)) {
         float hardness = target.getBlockHardness(world, x, y, z);
         if (hardness != -1.0F && hardness < 10000.0F) {
            world.setBlock(x, y, z, b, meta, flag);
         }
      }
   }

   public static void generateReplacables() {
      replacables.add(ModBlocks.block_meteor);
      replacables.add(ModBlocks.block_meteor_broken);
      replacables.add(ModBlocks.block_meteor_cobble);
      replacables.add(ModBlocks.block_meteor_molten);
      replacables.add(ModBlocks.block_meteor_treasure);
      replacables.add(ModBlocks.ore_meteor);
   }
}
