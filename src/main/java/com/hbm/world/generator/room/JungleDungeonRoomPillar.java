package com.hbm.world.generator.room;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.TrappedBrick;
import com.hbm.world.generator.CellularDungeon;
import com.hbm.world.generator.TimedGenerator;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class JungleDungeonRoomPillar extends JungleDungeonRoom {
   public JungleDungeonRoomPillar(CellularDungeon parent) {
      super(parent);
   }

   @Override
   public void generateMain(final World world, final int x, final int y, final int z) {
      super.generateMain(world, x, y, z);
      TimedGenerator.ITimedJob job = new TimedGenerator.ITimedJob() {
         @Override
         public void work() {
            for (int a = 0; a < 3; a++) {
               for (int b = 0; b < 3; b++) {
                  if (a != 1 || b != 1) {
                     Block bl = world.getBlock(x + 1 + a, y + 4, z + 1 + b);
                     if (bl == ModBlocks.brick_jungle
                        || bl == ModBlocks.brick_jungle_cracked
                        || bl == ModBlocks.brick_jungle_lava
                        || bl == ModBlocks.brick_jungle_trap) {
                        world.setBlock(x + 1 + a, y + 4, z + 1 + b, ModBlocks.brick_jungle_trap, TrappedBrick.Trap.PILLAR.ordinal(), 3);
                     }
                  }
               }
            }
         }
      };
      TimedGenerator.addOp(world, job);
   }
}
