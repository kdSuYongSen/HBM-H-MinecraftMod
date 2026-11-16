package com.hbm.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.IBlockMulti;
import com.hbm.handler.radiation.ChunkRadiationManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class BlockAbsorber extends BlockEnumMulti implements IBlockMulti {
   public BlockAbsorber(Material mat) {
      super(mat, BlockAbsorber.EnumAbsorberTier.class, true, true);
      this.setTickRandomly(true);
      this.setBlockName("rad_absorber");
   }

   public BlockAbsorber.EnumAbsorberTier getTier(int meta) {
      return BlockAbsorber.EnumAbsorberTier.values()[this.rectify(meta)];
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      BlockAbsorber.EnumAbsorberTier tier = this.getTier(stack.getItemDamage());
      return StatCollector.translateToLocal("tile.rad_absorber." + tier.name().toLowerCase());
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister reg) {
      this.icons = new IIcon[BlockAbsorber.EnumAbsorberTier.values().length];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = reg.registerIcon("hbm:" + BlockAbsorber.EnumAbsorberTier.values()[i].textureName);
      }
   }

   public int tickRate(World world) {
      return 10;
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      BlockAbsorber.EnumAbsorberTier tier = this.getTier(world.getBlockMetadata(x, y, z));
      ChunkRadiationManager.proxy.decrementRad(world, x, y, z, tier.absorbAmount);
      world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
      world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
   }

   public static enum EnumAbsorberTier {
      BASE(2.5F, "absorber"),
      RED(10.0F, "absorber_red"),
      GREEN(100.0F, "absorber_green"),
      PINK(10000.0F, "absorber_pink");

      public final float absorbAmount;
      public final String textureName;

      private EnumAbsorberTier(float absorb, String texture) {
         this.absorbAmount = absorb;
         this.textureName = texture;
      }
   }
}
