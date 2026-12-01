// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockKelp.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.items.ModItems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class BlockKelp extends Block {
   private IIcon[] icons = new IIcon[2];

   public BlockKelp() {
      super(Material.water);
   }

   public IIcon getIcon(int side, int meta) {
      return meta == 0 && side == 0 ? this.icons[0] : this.icons[1];
   }

   public void registerBlockIcons(IIconRegister iconRegister) {
      this.icons[0] = iconRegister.registerIcon("hbmhashup:laythe_kelp");
      this.icons[1] = iconRegister.registerIcon("hbmhashup:laythe_kelp_top");
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public int getRenderType() {
      return 1;
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      Block below = world.getBlock(x, y - 1, z);
      return below == this || below == SpacePlanetBlocks.laythe_silt;
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      Block below = world.getBlock(x, y - 1, z);
      return below == this || below == SpacePlanetBlocks.laythe_silt;
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      this.updateBlockMeta(world, x, y, z);
   }

   private void updateBlockMeta(World world, int x, int y, int z) {
      Block above = world.getBlock(x, y + 1, z);
      if (above == this) {
         world.setBlockMetadataWithNotify(x, y, z, 0, 2);
      } else {
         world.setBlockMetadataWithNotify(x, y, z, 8, 2);
      }
   }

   public Item getItemDropped(int parMetadata, Random parRand, int parFortune) {
      return SpaceMiscItems.saltleaf;
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return random.nextInt(4);
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (!this.canBlockStay(world, x, y, z)) {
         world.setBlock(x, y, z, Blocks.water);
      } else {
         this.updateBlockMeta(world, x, y, z);
      }
   }
}
