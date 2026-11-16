package com.hbm.world.generator.room;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.TrappedBrick;
import com.hbm.world.generator.CellularDungeon;
import com.hbm.world.generator.TimedGenerator;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class JungleDungeonRoomPoison extends JungleDungeonRoom {
   public JungleDungeonRoomPoison(CellularDungeon parent) {
      super(parent);
   }

   @Override
   public void generateMain(final World world, final int x, final int y, final int z) {
      super.generateMain(world, x, y, z);
      TimedGenerator.ITimedJob job = new TimedGenerator.ITimedJob() {
         @Override
         public void work() {
            TimedGenerator.ITimedJob jobx = new TimedGenerator.ITimedJob() {
               @Override
               public void work() {
                  for (int i = 1; i < 4; i++) {
                     Block bl = world.getBlock(x, y + 2, z + i);
                     if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                        world.setBlock(x, y + 2, z + i, ModBlocks.brick_jungle_trap, TrappedBrick.Trap.POISON_DART.ordinal(), 3);
                     }
                  }

                  for (int ix = 1; ix < 4; ix++) {
                     Block bl = world.getBlock(x + JungleDungeonRoomPoison.this.parent.width - 1, y + 2, z + ix);
                     if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                        world.setBlock(
                           x + JungleDungeonRoomPoison.this.parent.width - 1,
                           y + 2,
                           z + ix,
                           ModBlocks.brick_jungle_trap,
                           TrappedBrick.Trap.POISON_DART.ordinal(),
                           3
                        );
                     }
                  }

                  for (int ixx = 1; ixx < 4; ixx++) {
                     Block bl = world.getBlock(x + ixx, y + 2, z);
                     if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                        world.setBlock(x + ixx, y + 2, z, ModBlocks.brick_jungle_trap, TrappedBrick.Trap.POISON_DART.ordinal(), 3);
                     }
                  }

                  for (int ixxx = 1; ixxx < 4; ixxx++) {
                     Block bl = world.getBlock(x + ixxx, y + 2, z + JungleDungeonRoomPoison.this.parent.width - 1);
                     if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                        world.setBlock(
                           x + ixxx,
                           y + 2,
                           z + JungleDungeonRoomPoison.this.parent.width - 1,
                           ModBlocks.brick_jungle_trap,
                           TrappedBrick.Trap.POISON_DART.ordinal(),
                           3
                        );
                     }
                  }
               }
            };
            TimedGenerator.addOp(world, jobx);
         }
      };
      TimedGenerator.addOp(world, job);
   }
}
