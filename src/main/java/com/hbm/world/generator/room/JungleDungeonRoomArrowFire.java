package com.hbm.world.generator.room;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.TrappedBrick;
import com.hbm.world.generator.CellularDungeon;
import com.hbm.world.generator.TimedGenerator;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class JungleDungeonRoomArrowFire extends JungleDungeonRoom {
   public JungleDungeonRoomArrowFire(CellularDungeon parent) {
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
                  Block bl = world.getBlock(x + JungleDungeonRoomArrowFire.this.parent.width / 2, y + 2, z);
                  if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                     world.setBlock(
                        x + JungleDungeonRoomArrowFire.this.parent.width / 2,
                        y + 2,
                        z,
                        ModBlocks.brick_jungle_trap,
                        TrappedBrick.Trap.FLAMING_ARROW.ordinal(),
                        3
                     );
                  }

                  bl = world.getBlock(x + JungleDungeonRoomArrowFire.this.parent.width / 2, y + 2, z + JungleDungeonRoomArrowFire.this.parent.width - 1);
                  if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                     world.setBlock(
                        x + JungleDungeonRoomArrowFire.this.parent.width / 2,
                        y + 2,
                        z + JungleDungeonRoomArrowFire.this.parent.width - 1,
                        ModBlocks.brick_jungle_trap,
                        TrappedBrick.Trap.FLAMING_ARROW.ordinal(),
                        3
                     );
                  }

                  bl = world.getBlock(x, y + 2, z + JungleDungeonRoomArrowFire.this.parent.width / 2);
                  if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                     world.setBlock(
                        x,
                        y + 2,
                        z + JungleDungeonRoomArrowFire.this.parent.width / 2,
                        ModBlocks.brick_jungle_trap,
                        TrappedBrick.Trap.FLAMING_ARROW.ordinal(),
                        3
                     );
                  }

                  bl = world.getBlock(x + JungleDungeonRoomArrowFire.this.parent.width - 1, y + 2, z + JungleDungeonRoomArrowFire.this.parent.width / 2);
                  if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                     world.setBlock(
                        x + JungleDungeonRoomArrowFire.this.parent.width - 1,
                        y + 2,
                        z + JungleDungeonRoomArrowFire.this.parent.width / 2,
                        ModBlocks.brick_jungle_trap,
                        TrappedBrick.Trap.FLAMING_ARROW.ordinal(),
                        3
                     );
                  }
               }
            };
            TimedGenerator.addOp(world, jobx);
         }
      };
      TimedGenerator.addOp(world, job);
   }
}
