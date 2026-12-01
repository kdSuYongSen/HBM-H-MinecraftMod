// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockCoral.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.items.ModItems;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import com.hbm.blocks.BlockEnumMulti;

public class BlockCoral extends BlockEnumMulti {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public BlockCoral() {
      super(Material.water, BlockCoral.EnumCoral.class, false, true);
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

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z) && world.getBlock(x, y + 1, z).getMaterial().isLiquid();
   }

   public Item getItemDropped(int parMetadata, Random parRand, int parFortune) {
      return ModItems.powder_calcium;
   }

   @Override
   public int damageDropped(int meta) {
      return 0;
   }

   public static enum EnumCoral {
      TUBE,
      BRAIN,
      BUBBLE,
      FIRE,
      HORN;
   }
}
