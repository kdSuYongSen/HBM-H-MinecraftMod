// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockRubberCacti.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class BlockRubberCacti extends BlockEnumMulti {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public BlockRubberCacti(Material material) {
      super(Material.plants, BlockRubberCacti.EnumBushType.class, false, true);
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block == SpacePlanetBlocks.vinyl_sand || block == SpacePlanetBlocks.rubber_grass || block == SpacePlanetBlocks.rubber_silt || block == SpacePlanetBlocks.rubber_farmland;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);
      this.checkAndDropBlock(world, x, y, z);
   }

   protected void checkAndDropBlock(World world, int x, int y, int z) {
      if (!this.canBlockStay(world, x, y, z)) {
         this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlock(x, y, z, getBlockById(0), 0, 2);
      }
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      return this.canPlaceBlockOn(world.getBlock(x, y - 1, z));
   }

   public int getDamageValue(World world, int x, int y, int z) {
      return world.getBlockMetadata(x, y, z) % BlockRubberCacti.EnumBushType.values().length;
   }

   @Override
   public int damageDropped(int meta) {
      return meta % BlockRubberCacti.EnumBushType.values().length;
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return meta % BlockRubberCacti.EnumBushType.values().length == BlockRubberCacti.EnumBushType.FLOWER.ordinal()
         ? SpaceMiscItems.paraffin_seeds
         : Item.getItemFromBlock(this);
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage(), 2);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public static enum EnumBushType {
      CACT,
      BUSH,
      FLOWER;
   }
}
