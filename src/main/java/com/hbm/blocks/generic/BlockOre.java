package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.interfaces.Spaghetti;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.potion.HbmPotion;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class BlockOre extends Block {
   private float rad = 0.0F;
   public boolean allowFortune = true;

   public BlockOre(Material mat) {
      super(mat);
   }

   public BlockOre(Material mat, boolean tick) {
      super(mat);
      this.setTickRandomly(tick);
   }

   @Deprecated
   public BlockOre(Material mat, float rad, float max) {
      super(mat);
      this.setTickRandomly(true);
      this.rad = rad;
   }

   public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
      return this == ModBlocks.ore_oil ? false : super.canSilkHarvest(world, player, x, y, z, meta);
   }

   @Spaghetti("*throws up*")
   public Item getItemDropped(int i, Random rand, int j) {
      if (this == ModBlocks.ore_fluorite) {
         return ModItems.fluorite;
      } else if (this == ModBlocks.ore_niter) {
         return ModItems.niter;
      } else if (this == ModBlocks.ore_sulfur || this == ModBlocks.ore_nether_sulfur) {
         return ModItems.sulfur;
      } else if (this == ModBlocks.waste_trinitite || this == ModBlocks.waste_trinitite_red) {
         return ModItems.trinitite;
      } else if (this == ModBlocks.waste_planks) {
         return Items.coal;
      } else if (this == ModBlocks.frozen_dirt) {
         return Items.snowball;
      } else if (this == ModBlocks.frozen_planks) {
         return Items.snowball;
      } else if (this == ModBlocks.ore_nether_fire) {
         return rand.nextInt(10) == 0 ? ModItems.ingot_phosphorus : ModItems.powder_fire;
      } else if (this == ModBlocks.block_meteor_cobble) {
         return ModItems.fragment_meteorite;
      } else if (this == ModBlocks.block_meteor_broken) {
         return ModItems.fragment_meteorite;
      } else if (this == ModBlocks.ore_rare || this == ModBlocks.ore_gneiss_rare) {
         return ModItems.chunk_ore;
      } else if (this == ModBlocks.ore_asbestos || this == ModBlocks.ore_gneiss_asbestos) {
         return ModItems.ingot_asbestos;
      } else if (this == ModBlocks.ore_lignite) {
         return ModItems.lignite;
      } else if (this == ModBlocks.ore_cinnebar) {
         return ModItems.cinnebar;
      } else if (this == ModBlocks.ore_coltan) {
         return ModItems.fragment_coltan;
      } else if (this == ModBlocks.ore_cobalt || this == ModBlocks.ore_nether_cobalt) {
         return ModItems.fragment_cobalt;
      } else if (this == ModBlocks.block_meteor_molten) {
         return null;
      } else {
         return this == ModBlocks.ore_oil ? ModItems.oil_tar : Item.getItemFromBlock(this);
      }
   }

   public int quantityDropped(Random rand) {
      if (this == ModBlocks.ore_fluorite) {
         return 2 + rand.nextInt(3);
      } else if (this == ModBlocks.ore_niter) {
         return 2 + rand.nextInt(3);
      } else if (this == ModBlocks.ore_sulfur || this == ModBlocks.ore_nether_sulfur) {
         return 2 + rand.nextInt(3);
      } else if (this == ModBlocks.block_meteor_broken) {
         return 1 + rand.nextInt(3);
      } else if (this == ModBlocks.block_meteor_treasure) {
         return 1 + rand.nextInt(3);
      } else if (this == ModBlocks.ore_cobalt) {
         return 4 + rand.nextInt(6);
      } else {
         return this == ModBlocks.ore_nether_cobalt ? 5 + rand.nextInt(8) : 1;
      }
   }

   public BlockOre noFortune() {
      this.allowFortune = false;
      return this;
   }

   public int quantityDroppedWithBonus(int fortune, Random rand) {
      if (fortune > 0 && Item.getItemFromBlock(this) != this.getItemDropped(0, rand, fortune) && this.allowFortune) {
         int mult = rand.nextInt(fortune + 2) - 1;
         return this.quantityDropped(rand) * (Math.max(mult, 0) + 1);
      } else {
         return this.quantityDropped(rand);
      }
   }

   public int damageDropped(int meta) {
      if (this != ModBlocks.ore_rare && this != ModBlocks.ore_gneiss_rare) {
         return this == ModBlocks.waste_planks ? 1 : 0;
      } else {
         return ItemEnums.EnumChunkType.RARE.ordinal();
      }
   }

   public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
      if (entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)entity;
         if (this == ModBlocks.frozen_dirt) {
            living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 2400, 2));
         }

         if (this == ModBlocks.block_trinitite) {
            living.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 600, 2));
         }

         if (this == ModBlocks.block_waste) {
            living.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 600, 2));
         }

         if (this == ModBlocks.waste_trinitite || this == ModBlocks.waste_trinitite_red) {
            living.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 100, 2));
         }

         if (this == ModBlocks.brick_jungle_ooze) {
            living.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 300, 9));
         }

         if (this == ModBlocks.brick_jungle_mystic) {
            living.addPotionEffect(new PotionEffect(HbmPotion.taint.id, 300, 2));
         }
      }

      if (this == ModBlocks.block_meteor_molten) {
         entity.setFire(5);
      }
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
      super.randomDisplayTick(world, x, y, z, rand);
      if (this == ModBlocks.block_trinitite || this == ModBlocks.block_waste) {
         world.spawnParticle("townaura", x + rand.nextFloat(), y + 1.0625, z + rand.nextFloat(), 0.0, 0.0, 0.0);
      }

      if ((this == ModBlocks.waste_trinitite || this == ModBlocks.waste_trinitite_red) && rand.nextInt(5) == 0) {
         world.spawnParticle("townaura", x + rand.nextFloat(), y + 1.0625, z + rand.nextFloat(), 0.0, 0.0, 0.0);
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (world.getBlock(x, y - 1, z) == ModBlocks.ore_oil_empty) {
         world.setBlock(x, y, z, ModBlocks.ore_oil_empty);
         world.setBlock(x, y - 1, z, ModBlocks.ore_oil);
      }
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      if (this == ModBlocks.block_meteor_molten) {
         if (!world.isRemote) {
            world.setBlock(x, y, z, ModBlocks.block_meteor_cobble);
         }

         world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.fizz", 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
      } else {
         if (this.rad > 0.0F) {
            ChunkRadiationManager.proxy.incrementRad(world, x, y, z, this.rad);
            world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
         }
      }
   }

   public int tickRate(World world) {
      return this.rad > 0.0F ? 20 : 100;
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
      if (this.rad > 0.0F) {
         world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
      }
   }

   public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int i) {
      if (this == ModBlocks.block_meteor_molten && !world.isRemote) {
         world.setBlock(x, y, z, Blocks.lava);
      }
   }
}
