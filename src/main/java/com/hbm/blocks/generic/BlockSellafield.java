package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.main.MainRegistry;
import com.hbm.potion.HbmPotion;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSellafield extends BlockHazard {
   @SideOnly(Side.CLIENT)
   protected IIcon[][] icons;
   public static final int SELLAFITE_LEVELS = 6;
   public static final int TEXTURE_VARIANTS = 4;

   public BlockSellafield(Material mat) {
      super(mat);
      this.setCreativeTab(MainRegistry.blockTab);
      this.needsRandomTick = true;
      this.rad = 0.5F;
   }

   public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
      int meta = world.getBlockMetadata(x, y, z);
      if (entity instanceof EntityLivingBase) {
         ((EntityLivingBase)entity).addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 600, meta < 5 ? meta : meta * 2));
      }
   }

   @Override
   public void updateTick(World world, int x, int y, int z, Random rand) {
      int meta = world.getBlockMetadata(x, y, z);
      ChunkRadiationManager.proxy.incrementRad(world, x, y, z, this.rad * (meta + 1));
      if (rand.nextInt(meta == 0 ? 25 : 15) == 0) {
         if (meta > 0) {
            world.setBlockMetadataWithNotify(x, y, z, meta - 1, 2);
         } else {
            world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
         }
      }
   }

   @Override
   public void onBlockAdded(World world, int x, int y, int z) {
   }

   public int damageDropped(int meta) {
      return meta;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tabs, List list) {
      for (byte i = 0; i < 6; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.icons = new IIcon[6][4];
      String[] names = new String[]{"hbm:sellafield_slaked", "hbm:sellafield_slaked_1", "hbm:sellafield_slaked_2", "hbm:sellafield_slaked_3"};
      if (reg instanceof TextureMap) {
         TextureMap map = (TextureMap)reg;
         int[][] colors = new int[][]{{5011769, 4277823}, {4293155, 4080699}, {3378190, 3888177}, {1875456, 3753779}, {176640, 3623215}, {54016, 3296294}};

         for (int level = 0; level < 6; level++) {
            int[] tint = colors[level];

            for (int subtype = 0; subtype < 4; subtype++) {
               String texName = names[subtype];
               String placeholderName = texName + "-" + level + "-" + subtype;
               TextureAtlasSpriteMutatable mutableIcon = new TextureAtlasSpriteMutatable(
                     placeholderName, new RGBMutatorInterpolatedComponentRemap(8749956, 4408131, tint[0], tint[1])
                  )
                  .setBlockAtlas();
               map.setTextureEntry(placeholderName, mutableIcon);
               this.icons[level][subtype] = mutableIcon;
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      long l = x * 3129871 ^ y * 116129781L ^ z;
      l = l * l * 42317861L + l * 11L;
      int i = (int)(l >> 16 & 3L);
      int meta = world.getBlockMetadata(x, y, z);
      return this.icons[Math.abs(meta) % 6][Math.abs(i) % 4];
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return this.icons[Math.abs(meta) % this.icons.length][0];
   }
}
