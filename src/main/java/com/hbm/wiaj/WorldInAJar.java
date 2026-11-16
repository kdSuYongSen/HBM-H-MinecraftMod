package com.hbm.wiaj;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

public class WorldInAJar implements IBlockAccess {
   public int sizeX;
   public int sizeY;
   public int sizeZ;
   public int lightlevel = 15;
   private Block[][][] blocks;
   private short[][][] meta;
   private TileEntity[][][] tiles;

   public WorldInAJar(int x, int y, int z) {
      this.sizeX = x;
      this.sizeY = y;
      this.sizeZ = z;
      this.blocks = new Block[x][y][z];
      this.meta = new short[x][y][z];
      this.tiles = new TileEntity[x][y][z];
   }

   public void nuke() {
      this.blocks = new Block[this.sizeX][this.sizeY][this.sizeZ];
      this.meta = new short[this.sizeX][this.sizeY][this.sizeZ];
      this.tiles = new TileEntity[this.sizeX][this.sizeY][this.sizeZ];
   }

   public Block getBlock(int x, int y, int z) {
      if (x >= 0 && x < this.sizeX && y >= 0 && y < this.sizeY && z >= 0 && z < this.sizeZ) {
         return this.blocks[x][y][z] != null ? this.blocks[x][y][z] : Blocks.air;
      } else {
         return Blocks.air;
      }
   }

   public void setBlock(int x, int y, int z, Block b, int meta) {
      if (x >= 0 && x < this.sizeX && y >= 0 && y < this.sizeY && z >= 0 && z < this.sizeZ) {
         this.blocks[x][y][z] = b;
         this.meta[x][y][z] = (short)meta;
      }
   }

   public int getBlockMetadata(int x, int y, int z) {
      return x >= 0 && x < this.sizeX && y >= 0 && y < this.sizeY && z >= 0 && z < this.sizeZ ? this.meta[x][y][z] : 0;
   }

   public TileEntity getTileEntity(int x, int y, int z) {
      return x >= 0 && x < this.sizeX && y >= 0 && y < this.sizeY && z >= 0 && z < this.sizeZ ? this.tiles[x][y][z] : null;
   }

   public void setTileEntity(int x, int y, int z, TileEntity tile) {
      if (x >= 0 && x < this.sizeX && y >= 0 && y < this.sizeY && z >= 0 && z < this.sizeZ) {
         this.tiles[x][y][z] = tile;
      }
   }

   @SideOnly(Side.CLIENT)
   public int getLightBrightnessForSkyBlocks(int x, int y, int z, int blockBrightness) {
      return this.lightlevel;
   }

   public int isBlockProvidingPowerTo(int x, int y, int z, int dir) {
      return 0;
   }

   public boolean isAirBlock(int x, int y, int z) {
      return this.getBlock(x, y, z).isAir(this, x, y, z);
   }

   @SideOnly(Side.CLIENT)
   public BiomeGenBase getBiomeGenForCoords(int x, int z) {
      return BiomeGenBase.plains;
   }

   @SideOnly(Side.CLIENT)
   public int getHeight() {
      return this.sizeY;
   }

   public boolean extendedLevelsInChunkCache() {
      return false;
   }

   public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean _default) {
      return this.getBlock(x, y, z).isSideSolid(this, x, y, z, side);
   }
}
