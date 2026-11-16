package com.hbm.world.generator.room;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.TrappedBrick;
import com.hbm.world.generator.CellularDungeon;
import com.hbm.world.generator.TimedGenerator;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class JungleDungeonRoomRubble extends JungleDungeonRoom {
   public JungleDungeonRoomRubble(CellularDungeon parent) {
      super(parent);
   }

   @Override
   public void generateMain(final World world, final int x, final int y, final int z) {
      super.generateMain(world, x, y, z);
      TimedGenerator.ITimedJob job = new TimedGenerator.ITimedJob() {
         @Override
         public void work() {
            Block bl = world.getBlock(x + 2, y + 4, z + 2);
            if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
               world.setBlock(x + 2, y + 4, z + 2, ModBlocks.brick_jungle_trap, TrappedBrick.Trap.FALLING_ROCKS.ordinal(), 3);
            }
         }
      };
      TimedGenerator.addOp(world, job);
   }
}
