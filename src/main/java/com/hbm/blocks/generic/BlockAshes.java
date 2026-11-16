package com.hbm.blocks.generic;

import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class BlockAshes extends BlockFalling {
   public static int ashes = 0;

   public BlockAshes(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(World p_149734_1_, int p_149734_2_, int p_149734_3_, int p_149734_4_, Random p_149734_5_) {
      super.randomDisplayTick(p_149734_1_, p_149734_2_, p_149734_3_, p_149734_4_, p_149734_5_);
      if (p_149734_5_.nextInt(25) == 0) {
         if (ArmorUtil.checkArmorPiece(MainRegistry.proxy.me(), ModItems.ashglasses, 3)) {
            if (ashes < 64.0) {
               ashes++;
            }
         } else if (ArmorRegistry.hasAnyProtection(MainRegistry.proxy.me(), 3, ArmorRegistry.HazardClass.SAND, ArmorRegistry.HazardClass.LIGHT)) {
            if (ashes < 192.0) {
               ashes++;
            }
         } else if (ashes < 243.2) {
            ashes++;
         }
      }
   }
}
