package com.hbm.blocks.generic;

import api.hbm.block.IToolable;
import com.hbm.blocks.BlockMulti;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.util.InventoryUtil;
import com.hbm.util.Tuple;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class BlockToolConversion extends BlockMulti implements IToolable, ILookOverlay {
   public IIcon[] icons;
   public String[] names;
   public static HashMap<Tuple.Pair<IToolable.ToolType, RecipesCommon.MetaBlock>, Tuple.Pair<RecipesCommon.AStack[], RecipesCommon.MetaBlock>> conversions = new HashMap<>();
   public static HashMap<Object[], Object> bufferedRecipes = new HashMap<>();
   public static HashMap<Object[], Object> bufferedTools = new HashMap<>();

   public BlockToolConversion(Material mat) {
      super(mat);
   }

   public BlockToolConversion addVariant(String... name) {
      this.names = name;
      return this;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      if (this.names != null) {
         this.icons = new IIcon[this.names.length];

         for (int i = 0; i < this.names.length; i++) {
            this.icons[i] = iconRegister.registerIcon(this.getTextureName() + this.names[i]);
         }
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      int meta = stack.getItemDamage() - 1;
      return meta != -1 && this.names != null && meta < this.names.length ? this.getUnlocalizedName() + this.names[meta] : this.getUnlocalizedName();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      metadata--;
      return metadata != -1 && this.icons != null && metadata < this.icons.length ? this.icons[metadata] : super.getIcon(side, metadata);
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (world.isRemote) {
         return false;
      } else {
         Tuple.Pair<RecipesCommon.AStack[], RecipesCommon.MetaBlock> result = conversions.get(
            new Tuple.Pair<>(tool, new RecipesCommon.MetaBlock(this, world.getBlockMetadata(x, y, z)))
         );
         if (result == null) {
            return false;
         } else {
            List<RecipesCommon.AStack> list = new ArrayList<>();

            for (RecipesCommon.AStack stack : result.key) {
               list.add(stack);
            }

            if (list != null && !list.isEmpty() && !InventoryUtil.doesPlayerHaveAStacks(player, list, true)) {
               return false;
            } else {
               world.setBlock(x, y, z, result.value.block, result.value.meta, 3);
               return true;
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      ItemStack held = Minecraft.getMinecraft().thePlayer.getHeldItem();
      if (held != null) {
         IToolable.ToolType tool = quickLookup(held);
         if (tool != null) {
            Tuple.Pair<RecipesCommon.AStack[], RecipesCommon.MetaBlock> result = conversions.get(
               new Tuple.Pair<>(tool, new RecipesCommon.MetaBlock(this, world.getBlockMetadata(x, y, z)))
            );
            if (result != null) {
               List<String> text = new ArrayList<>();
               text.add(EnumChatFormatting.GOLD + "Requires:");
               List<RecipesCommon.AStack> materials = new ArrayList<>();

               for (RecipesCommon.AStack stack : result.key) {
                  materials.add(stack);
               }

               List<ItemStack> tools = tool.stacksForDisplay;
               ItemStack displayTool = tools.get((int)(Math.abs(System.currentTimeMillis() / 1000L) % tools.size()));
               text.add(EnumChatFormatting.BLUE + "- " + displayTool.getDisplayName());

               for (RecipesCommon.AStack stack : materials) {
                  try {
                     ItemStack display = stack.extractForCyclingDisplay(20);
                     text.add("- " + display.getDisplayName() + " x" + display.stackSize);
                  } catch (Exception var16) {
                     text.add(EnumChatFormatting.RED + "- ERROR");
                  }
               }

               if (!materials.isEmpty()) {
                  int meta = world.getBlockMetadata(x, y, z);
                  ILookOverlay.printGeneric(
                     event, I18nUtil.resolveKey(this.getUnlocalizedName(new ItemStack(this, 1, meta)) + ".name"), 16776960, 4210688, text
                  );
               }
            }
         }
      }
   }

   @Override
   public int getSubCount() {
      return this.names != null ? this.names.length + 1 : 1;
   }

   public static IToolable.ToolType quickLookup(ItemStack stack) {
      return IToolable.ToolType.getType(stack);
   }

   public static void registerRecipes() {
      conversions.put(
         new Tuple.Pair<>(IToolable.ToolType.BOLT, new RecipesCommon.MetaBlock(ModBlocks.watz_end, 0)),
         new Tuple.Pair<>(
            new RecipesCommon.AStack[]{new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 4)}, new RecipesCommon.MetaBlock(ModBlocks.watz_end, 1)
         )
      );
      conversions.put(
         new Tuple.Pair<>(IToolable.ToolType.TORCH, new RecipesCommon.MetaBlock(ModBlocks.fusion_component, 0)),
         new Tuple.Pair<>(
            new RecipesCommon.AStack[]{new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast())},
            new RecipesCommon.MetaBlock(ModBlocks.fusion_component, 1)
         )
      );
      conversions.put(
         new Tuple.Pair<>(IToolable.ToolType.TORCH, new RecipesCommon.MetaBlock(ModBlocks.icf_component, 1)),
         new Tuple.Pair<>(
            new RecipesCommon.AStack[]{new RecipesCommon.OreDictStack(OreDictManager.ANY_BISMOIDBRONZE.plateCast())},
            new RecipesCommon.MetaBlock(ModBlocks.icf_component, 2)
         )
      );
      conversions.put(
         new Tuple.Pair<>(IToolable.ToolType.BOLT, new RecipesCommon.MetaBlock(ModBlocks.icf_component, 3)),
         new Tuple.Pair<>(
            new RecipesCommon.AStack[]{
               new RecipesCommon.OreDictStack(OreDictManager.STEEL.plateCast()), new RecipesCommon.OreDictStack(OreDictManager.DURA.bolt(), 4)
            },
            new RecipesCommon.MetaBlock(ModBlocks.icf_component, 4)
         )
      );
   }

   public static HashMap<Object[], Object> getRecipes(boolean recipes) {
      if (!bufferedRecipes.isEmpty()) {
         return recipes ? bufferedRecipes : bufferedTools;
      } else {
         for (Entry<Tuple.Pair<IToolable.ToolType, RecipesCommon.MetaBlock>, Tuple.Pair<RecipesCommon.AStack[], RecipesCommon.MetaBlock>> entry : conversions.entrySet()) {
            List<RecipesCommon.AStack> list = new ArrayList<>();

            for (RecipesCommon.AStack stack : entry.getValue().getKey()) {
               list.add(stack);
            }

            list.add(new RecipesCommon.ComparableStack(entry.getKey().getValue().block, 1, entry.getKey().getValue().meta));
            Object[] inputInstance = list.toArray(new RecipesCommon.AStack[0]);
            bufferedRecipes.put(inputInstance, new ItemStack(entry.getValue().getValue().block, 1, entry.getValue().getValue().meta));
            bufferedTools.put(inputInstance, entry.getKey().getKey().stacksForDisplay.toArray(new ItemStack[0]));
         }

         return recipes ? bufferedRecipes : bufferedTools;
      }
   }
}
