package com.hbm.handler.ability;

import com.hbm.config.ToolConfig;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemToolAbility;
import com.hbm.util.EnchantmentUtil;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.world.World;

public interface IToolHarvestAbility extends IBaseAbility {
   int SORT_ORDER_BASE = 100;
   IToolHarvestAbility NONE = new IToolHarvestAbility() {
      @Override
      public String getName() {
         return "";
      }

      @Override
      public int sortOrder() {
         return 100;
      }
   };
   IToolHarvestAbility SILK = new IToolHarvestAbility() {
      @Override
      public String getName() {
         return "tool.ability.silktouch";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilitySilk;
      }

      @Override
      public int sortOrder() {
         return 101;
      }

      @Override
      public void preHarvestAll(int level, World world, EntityPlayer player) {
         ItemStack stack = player.getHeldItem();
         if (stack != null) {
            EnchantmentUtil.addEnchantment(stack, Enchantment.silkTouch, 1);
         }
      }

      @Override
      public void postHarvestAll(int level, World world, EntityPlayer player) {
         ItemStack stack = player.getHeldItem();
         if (stack != null) {
            EnchantmentUtil.removeEnchantment(stack, Enchantment.silkTouch);
         }
      }
   };
   IToolHarvestAbility LUCK = new IToolHarvestAbility() {
      public final int[] powerAtLevel = new int[]{1, 2, 3, 4, 5, 9};

      @Override
      public String getName() {
         return "tool.ability.luck";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityLuck;
      }

      @Override
      public int levels() {
         return this.powerAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.powerAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 102;
      }

      @Override
      public void preHarvestAll(int level, World world, EntityPlayer player) {
         ItemStack stack = player.getHeldItem();
         if (stack != null) {
            EnchantmentUtil.addEnchantment(stack, Enchantment.fortune, this.powerAtLevel[level]);
         }
      }

      @Override
      public void postHarvestAll(int level, World world, EntityPlayer player) {
         ItemStack stack = player.getHeldItem();
         if (stack != null) {
            EnchantmentUtil.removeEnchantment(stack, Enchantment.fortune);
         }
      }
   };
   IToolHarvestAbility SMELTER = new IToolHarvestAbility() {
      @Override
      public String getName() {
         return "tool.ability.smelter";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityFurnace;
      }

      @Override
      public int sortOrder() {
         return 103;
      }

      @Override
      public void onHarvestBlock(int level, World world, int x, int y, int z, EntityPlayer player, Block block, int meta) {
         List<ItemStack> drops = block.getDrops(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         boolean doesSmelt = false;

         for (int i = 0; i < drops.size(); i++) {
            ItemStack stack = drops.get(i).copy();
            ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(stack);
            if (result != null) {
               result = result.copy();
               result.stackSize = result.stackSize * stack.stackSize;
               drops.set(i, result);
               doesSmelt = true;
            }
         }

         IToolHarvestAbility.harvestBlock(doesSmelt, world, x, y, z, player);
         if (doesSmelt) {
            for (ItemStack stack : drops) {
               world.spawnEntityInWorld(
                  new EntityItem(world, ItemToolAbility.dropX + 0.5, ItemToolAbility.dropY + 0.5, ItemToolAbility.dropZ + 0.5, stack.copy())
               );
            }
         }
      }
   };
   IToolHarvestAbility SHREDDER = new IToolHarvestAbility() {
      @Override
      public String getName() {
         return "tool.ability.shredder";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityShredder;
      }

      @Override
      public int sortOrder() {
         return 104;
      }

      @Override
      public void onHarvestBlock(int level, World world, int x, int y, int z, EntityPlayer player, Block block, int meta) {
         if (block == Blocks.lit_redstone_ore) {
            block = Blocks.redstone_ore;
         }

         ItemStack stack = new ItemStack(block, 1, meta);
         ItemStack result = ShredderRecipes.getShredderResult(stack);
         boolean doesShred = result != null && result.getItem() != ModItems.scrap;
         IToolHarvestAbility.harvestBlock(doesShred, world, x, y, z, player);
         if (doesShred) {
            world.spawnEntityInWorld(
               new EntityItem(world, ItemToolAbility.dropX + 0.5, ItemToolAbility.dropY + 0.5, ItemToolAbility.dropZ + 0.5, result.copy())
            );
         }
      }
   };
   IToolHarvestAbility CENTRIFUGE = new IToolHarvestAbility() {
      @Override
      public String getName() {
         return "tool.ability.centrifuge";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityCentrifuge;
      }

      @Override
      public int sortOrder() {
         return 105;
      }

      @Override
      public void onHarvestBlock(int level, World world, int x, int y, int z, EntityPlayer player, Block block, int meta) {
         if (block == Blocks.lit_redstone_ore) {
            block = Blocks.redstone_ore;
         }

         ItemStack stack = new ItemStack(block, 1, meta);
         ItemStack[] result = CentrifugeRecipes.getOutput(stack);
         boolean doesCentrifuge = result != null;
         IToolHarvestAbility.harvestBlock(doesCentrifuge, world, x, y, z, player);
         if (doesCentrifuge) {
            for (ItemStack st : result) {
               if (st != null) {
                  world.spawnEntityInWorld(
                     new EntityItem(world, ItemToolAbility.dropX + 0.5, ItemToolAbility.dropY + 0.5, ItemToolAbility.dropZ + 0.5, st.copy())
                  );
               }
            }
         }
      }
   };
   IToolHarvestAbility CRYSTALLIZER = new IToolHarvestAbility() {
      @Override
      public String getName() {
         return "tool.ability.crystallizer";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityCrystallizer;
      }

      @Override
      public int sortOrder() {
         return 106;
      }

      @Override
      public void onHarvestBlock(int level, World world, int x, int y, int z, EntityPlayer player, Block block, int meta) {
         if (block == Blocks.lit_redstone_ore) {
            block = Blocks.redstone_ore;
         }

         ItemStack stack = new ItemStack(block, 1, meta);
         CrystallizerRecipes.CrystallizerRecipe result = CrystallizerRecipes.getOutput(stack, Fluids.PEROXIDE);
         boolean doesCrystallize = result != null;
         IToolHarvestAbility.harvestBlock(doesCrystallize, world, x, y, z, player);
         if (doesCrystallize) {
            world.spawnEntityInWorld(
               new EntityItem(world, ItemToolAbility.dropX + 0.5, ItemToolAbility.dropY + 0.5, ItemToolAbility.dropZ + 0.5, result.output.copy())
            );
         }
      }
   };
   IToolHarvestAbility MERCURY = new IToolHarvestAbility() {
      @Override
      public String getName() {
         return "tool.ability.mercury";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityMercury;
      }

      @Override
      public int sortOrder() {
         return 107;
      }

      @Override
      public void onHarvestBlock(int level, World world, int x, int y, int z, EntityPlayer player, Block block, int meta) {
         if (block == Blocks.lit_redstone_ore) {
            block = Blocks.redstone_ore;
         }

         int mercury = 0;
         if (block == Blocks.redstone_ore) {
            mercury = player.getRNG().nextInt(5) + 4;
         }

         if (block == Blocks.redstone_block) {
            mercury = player.getRNG().nextInt(7) + 8;
         }

         boolean doesConvert = mercury > 0;
         IToolHarvestAbility.harvestBlock(doesConvert, world, x, y, z, player);
         if (doesConvert) {
            world.spawnEntityInWorld(
               new EntityItem(
                  world, ItemToolAbility.dropX + 0.5, ItemToolAbility.dropY + 0.5, ItemToolAbility.dropZ + 0.5, new ItemStack(ModItems.ingot_mercury, mercury)
               )
            );
         }
      }
   };
   IToolHarvestAbility[] abilities = new IToolHarvestAbility[]{NONE, SILK, LUCK, SMELTER, SHREDDER, CENTRIFUGE, CRYSTALLIZER, MERCURY};

   default void preHarvestAll(int level, World world, EntityPlayer player) {
   }

   default void postHarvestAll(int level, World world, EntityPlayer player) {
   }

   default void onHarvestBlock(int level, World world, int x, int y, int z, EntityPlayer player, Block block, int meta) {
      harvestBlock(false, world, x, y, z, player);
   }

   static void harvestBlock(boolean skipDefaultDrops, World world, int x, int y, int z, EntityPlayer player) {
      if (skipDefaultDrops) {
         world.setBlockToAir(x, y, z);
         ItemStack stack = player.getHeldItem();
         if (stack != null) {
            stack.damageItem(1, player);
         }
      } else if (player instanceof EntityPlayerMP) {
         ItemToolAbility.standardDigPost(world, x, y, z, (EntityPlayerMP)player);
      }
   }

   static IToolHarvestAbility getByName(String name) {
      for (IToolHarvestAbility ability : abilities) {
         if (ability.getName().equals(name)) {
            return ability;
         }
      }

      return NONE;
   }
}
