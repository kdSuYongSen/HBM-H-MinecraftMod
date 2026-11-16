package com.hbm.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.tool.ItemBlowtorch;
import com.hbm.util.InventoryUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public interface IRepairable {
   boolean isDamaged();

   List<RecipesCommon.AStack> getRepairMaterials();

   void repair(EntityPlayer var1);

   static List<RecipesCommon.AStack> getRepairMaterials(World world, int x, int y, int z, BlockDummyable dummy, EntityPlayer player) {
      ItemStack held = player.getHeldItem();
      if (held != null && held.getItem() instanceof ItemBlowtorch) {
         int[] pos = dummy.findCore(world, x, y, z);
         if (pos == null) {
            return null;
         } else {
            TileEntity core = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(core instanceof IRepairable)) {
               return null;
            } else {
               IRepairable repairable = (IRepairable)core;
               return !repairable.isDamaged() ? null : repairable.getRepairMaterials();
            }
         }
      } else {
         return null;
      }
   }

   static boolean tryRepairMultiblock(World world, int x, int y, int z, BlockDummyable dummy, EntityPlayer player) {
      int[] pos = dummy.findCore(world, x, y, z);
      if (pos == null) {
         return false;
      } else {
         TileEntity core = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (!(core instanceof IRepairable)) {
            return false;
         } else {
            IRepairable repairable = (IRepairable)core;
            if (!repairable.isDamaged()) {
               return false;
            } else {
               List<RecipesCommon.AStack> list = repairable.getRepairMaterials();
               if (list != null && !list.isEmpty() && !InventoryUtil.doesPlayerHaveAStacks(player, list, true)) {
                  return false;
               } else {
                  if (!world.isRemote) {
                     repairable.repair(player);
                  }

                  return true;
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   static void addGenericOverlay(Pre event, World world, int x, int y, int z, BlockDummyable dummyable) {
      List<RecipesCommon.AStack> materials = getRepairMaterials(world, x, y, z, dummyable, Minecraft.getMinecraft().thePlayer);
      if (materials != null) {
         List<String> text = new ArrayList<>();
         text.add(EnumChatFormatting.GOLD + "Repair with:");

         for (RecipesCommon.AStack stack : materials) {
            try {
               ItemStack display = stack.extractForCyclingDisplay(20);
               text.add("- " + display.getDisplayName() + " x" + display.stackSize);
            } catch (Exception var11) {
               text.add(EnumChatFormatting.RED + "- ERROR");
            }
         }

         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(dummyable.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   void tryExtinguish(World var1, int var2, int var3, int var4, IRepairable.EnumExtinguishType var5);

   public static enum EnumExtinguishType {
      WATER,
      FOAM,
      SAND,
      CO2;
   }
}
