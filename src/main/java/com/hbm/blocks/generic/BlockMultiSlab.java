package com.hbm.blocks.generic;

import com.hbm.blocks.IStepTickReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockMultiSlab extends BlockSlab implements IStepTickReceiver {
   public static List<Object[]> recipeGen = new ArrayList<>();
   public Block[] slabMaterials;
   public Block single;

   public BlockMultiSlab(Block single, Material mat, Block... slabMaterials) {
      super(single != null, mat);
      this.single = single;
      this.slabMaterials = slabMaterials;
      this.useNeighborBrightness = true;
      if (single == null) {
         for (int i = 0; i < slabMaterials.length; i++) {
            recipeGen.add(new Object[]{slabMaterials[i], 0, this, i});
         }
      }

      this.setBlockTextureName("hbm:concrete");
   }

   public BlockMultiSlab(boolean b, Material mat) {
      super(b, mat);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      meta = (meta & 7) % this.slabMaterials.length;
      Block block = this.slabMaterials[meta];
      return block.getIcon(side, meta);
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return Item.getItemFromBlock((Block)(this.single != null ? this.single : this));
   }

   protected ItemStack createStackedBlock(int meta) {
      return new ItemStack(Item.getItemFromBlock((Block)(this.single != null ? this.single : this)), 2, (meta & 7) % this.slabMaterials.length);
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(World world, int x, int y, int z) {
      return Item.getItemFromBlock((Block)(this.single != null ? this.single : this));
   }

   public String func_150002_b(int meta) {
      meta = (meta & 7) % this.slabMaterials.length;
      Block block = this.slabMaterials[meta];
      return super.getUnlocalizedName() + "." + block.getUnlocalizedName().substring(5);
   }

   public int getDamageValue(World world, int x, int y, int z) {
      return (super.getDamageValue(world, x, y, z) & 7) % this.slabMaterials.length;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      if (this.single == null) {
         for (int i = 0; i < this.slabMaterials.length; i++) {
            list.add(new ItemStack(item, 1, i));
         }
      }
   }

   public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double explosionX, double explosionY, double explosionZ) {
      int meta = world.getBlockMetadata(x, y, z);
      meta = (meta & 7) % this.slabMaterials.length;
      Block block = this.slabMaterials[meta];
      return block.getExplosionResistance(entity);
   }

   public float getBlockHardness(World world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      meta = (meta & 7) % this.slabMaterials.length;
      Block block = this.slabMaterials[meta];
      return block.getBlockHardness(world, x, y, z);
   }

   @Override
   public void onPlayerStep(World world, int x, int y, int z, EntityPlayer player) {
      int meta = world.getBlockMetadata(x, y, z);
      meta = (meta & 7) % this.slabMaterials.length;
      Block block = this.slabMaterials[meta];
      if (world.isRemote && block instanceof BlockSpeedy) {
         if (player.moveForward != 0.0F || player.moveStrafing != 0.0F) {
            player.motionX *= 1.5;
            player.motionZ *= 1.5;
         }
      }
   }
}
