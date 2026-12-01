// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockOre.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class SpaceBlockOre extends Block implements IBlockMultiPass, IBlockMulti, ITooltipProvider {
   protected IIcon[] stoneIcons;
   public Set<SolarSystem.Body> spawnsOn = new HashSet<>();
   public static Map<Block, SpaceBlockOre> vanillaMap = new HashMap<>();
   public boolean allowFortune = true;

   public SpaceBlockOre(Material mat) {
      super(mat);
   }

   public static void addValidBody(Block ore, SolarSystem.Body body) {
      if (ore instanceof SpaceBlockOre) {
         ((SpaceBlockOre)ore).spawnsOn.add(body);
      }
   }

   public static void addAllBodies(Block ore) {
      for (SolarSystem.Body celestial : SolarSystem.Body.values()) {
         addValidBody(ore, celestial);
      }
   }

   public static void addAllExcept(Block ore, SolarSystem.Body body) {
      for (SolarSystem.Body celestial : SolarSystem.Body.values()) {
         if (celestial != body) {
            addValidBody(ore, celestial);
         }
      }
   }

   public SpaceBlockOre(Material mat, Block vanillaBlock) {
      this(mat);
      vanillaMap.put(vanillaBlock, this);
   }

   public Item getItemDropped(int i, Random rand, int j) {
      if (this == ModBlocks.ore_fluorite) {
         return ModItems.fluorite;
      } else if (this == ModBlocks.ore_niter) {
         return ModItems.niter;
      } else if (this == ModBlocks.ore_sulfur) {
         return ModItems.sulfur;
      } else if (this == SpacePlanetBlocks.ore_glowstone) {
         return Items.glowstone_dust;
      } else if (this != SpacePlanetBlocks.ore_fire) {
         if (this == ModBlocks.ore_rare) {
            return ModItems.chunk_ore;
         } else if (this == ModBlocks.ore_asbestos) {
            return ModItems.ingot_asbestos;
         } else if (this == ModBlocks.ore_lignite) {
            return ModItems.lignite;
         } else if (this == ModBlocks.ore_cinnebar) {
            return ModItems.cinnebar;
         } else if (this == ModBlocks.ore_coltan) {
            return ModItems.fragment_coltan;
         } else if (this == ModBlocks.ore_cobalt) {
            return ModItems.fragment_cobalt;
         } else if (this == SpacePlanetBlocks.ore_redstone) {
            return Items.redstone;
         } else if (this == SpacePlanetBlocks.ore_lapis) {
            return Items.dye;
         } else if (this == SpacePlanetBlocks.ore_emerald) {
            return Items.emerald;
         } else if (this == SpacePlanetBlocks.ore_quartz) {
            return Items.quartz;
         } else {
            return this == SpacePlanetBlocks.ore_diamond ? Items.diamond : Item.getItemFromBlock(this);
         }
      } else {
         return rand != null && rand.nextInt(10) == 0 ? ModItems.ingot_phosphorus : ModItems.powder_fire;
      }
   }

   public int quantityDropped(Random rand) {
      if (this == ModBlocks.ore_fluorite) {
         return 2 + rand.nextInt(3);
      } else if (this == ModBlocks.ore_niter) {
         return 2 + rand.nextInt(3);
      } else if (this == ModBlocks.ore_sulfur) {
         return 2 + rand.nextInt(3);
      } else if (this == SpacePlanetBlocks.ore_glowstone) {
         return 1 + rand.nextInt(3);
      } else if (this == ModBlocks.ore_cobalt) {
         return 4 + rand.nextInt(6);
      } else if (this == SpacePlanetBlocks.ore_redstone) {
         return 4 + rand.nextInt(2);
      } else {
         return this == SpacePlanetBlocks.ore_lapis ? 4 + rand.nextInt(5) : 1;
      }
   }

   public SpaceBlockOre noFortune() {
      this.allowFortune = false;
      return this;
   }

   public int quantityDroppedWithBonus(int fortune, Random rand) {
      if (fortune > 0 && Item.getItemFromBlock(this) != this.getItemDropped(0, rand, fortune) && this.allowFortune) {
         int mult = rand.nextInt(fortune + 2) - 1;
         if (mult < 0) {
            mult = 0;
         }

         return this.quantityDropped(rand) * (mult + 1);
      } else {
         return this.quantityDropped(rand);
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.stoneIcons = new IIcon[SolarSystem.Body.values().length];
      this.stoneIcons[0] = reg.registerIcon("stone");

      for (int i = 1; i < SolarSystem.Body.values().length; i++) {
         SolarSystem.Body body = SolarSystem.Body.values()[i];
         this.stoneIcons[i] = reg.registerIcon(body.getStoneTexture().toString().replaceAll("textures/blocks/", "").replaceAll("\\.png", ""));
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      if (RenderBlockMultipass.currentPass == 0) {
         int meta = world.getBlockMetadata(x, y, z);
         return this.stoneIcons[meta % this.stoneIcons.length];
      } else {
         return this.blockIcon;
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return RenderBlockMultipass.currentPass == 0 ? this.stoneIcons[meta % this.stoneIcons.length] : this.blockIcon;
   }

   public int damageDropped(int meta) {
      if (this == ModBlocks.ore_rare) {
         return ItemEnums.EnumChunkType.RARE.ordinal();
      } else if (this == SpacePlanetBlocks.ore_lapis) {
         return 4;
      } else {
         return this.getItemDropped(0, null, 0) != Item.getItemFromBlock(this) ? 0 : this.rectify(meta);
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < this.getSubCount(); i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      if (SpaceConfig.showOreLocations) {
         if (!this.spawnsOn.isEmpty()) {
            if (this.spawnsOn.size() == SolarSystem.Body.values().length) {
               list.add(EnumChatFormatting.GOLD + "Can be found anywhere");
            } else if (this.spawnsOn.size() == SolarSystem.Body.values().length - 1) {
               list.add(EnumChatFormatting.GOLD + "Can be found anywhere except:");

               for (SolarSystem.Body body : SolarSystem.Body.values()) {
                  if (!this.spawnsOn.contains(body)) {
                     list.add(EnumChatFormatting.RED + " - " + I18nUtil.resolveKey("body." + body.name));
                  }
               }
            } else {
               list.add(EnumChatFormatting.GOLD + "Can be found on:");

               for (SolarSystem.Body bodyx : this.spawnsOn) {
                  list.add(EnumChatFormatting.AQUA + " - " + I18nUtil.resolveKey("body." + bodyx.name));
               }
            }
         }
      }
   }

   @Override
   public EnumRarity getRarity(ItemStack stack) {
      if (this == ModBlocks.ore_australium) {
         return EnumRarity.uncommon;
      } else {
         return this == ModBlocks.ore_rare ? EnumRarity.uncommon : EnumRarity.common;
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int meta = stack.getItemDamage();
      world.setBlockMetadataWithNotify(x, y, z, meta, 2);
   }

   @Override
   public int getPasses() {
      return 2;
   }

   @Override
   public boolean shouldRenderItemMulti() {
      return true;
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   @Override
   public int getSubCount() {
      return SolarSystem.Body.values().length;
   }
}
