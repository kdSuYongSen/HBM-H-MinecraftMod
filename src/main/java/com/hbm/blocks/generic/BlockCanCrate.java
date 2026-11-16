package com.hbm.blocks.generic;

import com.hbm.items.ModItems;
import com.hbm.items.food.ItemConserve;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BlockCanCrate extends Block {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();
   Random rand = new Random();

   public BlockCanCrate(Material p_i45394_1_) {
      super(p_i45394_1_);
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

   public boolean onBlockActivated(
      World world, int x, int y, int z, EntityPlayer player, int p_149727_6_, float p_149727_7_, float p_149727_8_, float p_149727_9_
   ) {
      if (player.getHeldItem() != null && player.getHeldItem().getItem().equals(ModItems.crowbar)) {
         if (!world.isRemote) {
            this.dropContents(world, x, y, z);
            world.setBlockToAir(x, y, z);
            world.playSoundEffect(x, y, z, "hbm:block.crateBreak", 0.5F, 1.0F);
         }

         return true;
      } else {
         return false;
      }
   }

   public void dropContents(World world, int x, int y, int z) {
      for (ItemStack item : this.getContents(world, x, y, z)) {
         this.dropBlockAsItem(world, x, y, z, item);
      }
   }

   public ArrayList<ItemStack> getContents(World world, int x, int y, int z) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      int count = this.getContentAmount(world.rand);

      for (int i = 0; i < count; i++) {
         ret.add(this.getRandomItem(world.rand));
      }

      return ret;
   }

   public ItemStack getRandomItem(Random rand) {
      List<ItemStack> items = new ArrayList<>();

      for (int a = 0; a < ItemConserve.EnumFoodType.values().length; a++) {
         items.add(new ItemStack(ModItems.canned_conserve, 1, a));
      }

      items.add(new ItemStack(ModItems.can_smart));
      items.add(new ItemStack(ModItems.can_creature));
      items.add(new ItemStack(ModItems.can_redbomb));
      items.add(new ItemStack(ModItems.can_mrsugar));
      items.add(new ItemStack(ModItems.can_overcharge));
      items.add(new ItemStack(ModItems.can_luna));
      items.add(new ItemStack(ModItems.can_breen));
      items.add(new ItemStack(ModItems.can_bepis));
      items.add(new ItemStack(ModItems.pudding));
      return items.get(rand.nextInt(items.size()));
   }

   public int getContentAmount(Random rand) {
      return 5 + rand.nextInt(4);
   }
}
