package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IBlockMutator;
import com.hbm.explosion.vanillant.interfaces.IBlockProcessor;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

public class BlockProcessorNoDamage implements IBlockProcessor {
   protected IBlockMutator convert;

   public BlockProcessorNoDamage withBlockEffect(IBlockMutator convert) {
      this.convert = convert;
      return this;
   }

   @Override
   public void process(ExplosionVNT explosion, World world, double x, double y, double z, HashSet<ChunkPosition> affectedBlocks) {
      for (ChunkPosition chunkposition : affectedBlocks) {
         int blockX = chunkposition.chunkPosX;
         int blockY = chunkposition.chunkPosY;
         int blockZ = chunkposition.chunkPosZ;
         Block block = world.getBlock(blockX, blockY, blockZ);
         if (block.getMaterial() != Material.air && this.convert != null) {
            this.convert.mutatePre(explosion, block, world.getBlockMetadata(blockX, blockY, blockZ), blockX, blockY, blockZ);
         }
      }

      if (this.convert != null) {
         for (ChunkPosition chunkpositionx : affectedBlocks) {
            int blockX = chunkpositionx.chunkPosX;
            int blockY = chunkpositionx.chunkPosY;
            int blockZ = chunkpositionx.chunkPosZ;
            Block block = world.getBlock(blockX, blockY, blockZ);
            if (block.getMaterial() == Material.air) {
               this.convert.mutatePost(explosion, blockX, blockY, blockZ);
            }
         }
      }

      affectedBlocks.clear();
   }
}
