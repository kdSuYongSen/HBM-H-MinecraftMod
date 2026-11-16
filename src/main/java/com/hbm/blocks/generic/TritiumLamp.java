package com.hbm.blocks.generic;

import com.hbm.blocks.ISpotlight;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.Spotlight;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TritiumLamp extends Block implements ISpotlight {
   private final boolean isOn;

   public TritiumLamp(Material mat, boolean isOn) {
      super(mat);
      this.isOn = isOn;
      if (isOn) {
         this.setLightLevel(1.0F);
      }
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      if (!world.isRemote) {
         if (this.isOn && !world.isBlockIndirectlyGettingPowered(x, y, z)) {
            world.scheduleBlockUpdate(x, y, z, this, 4);
         } else if (!this.isOn && world.isBlockIndirectlyGettingPowered(x, y, z)) {
            world.setBlock(x, y, z, this.getOn(), 0, 2);
         }

         this.updateBeam(world, x, y, z);
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block b) {
      if (!world.isRemote) {
         if (this.isOn && !world.isBlockIndirectlyGettingPowered(x, y, z)) {
            world.scheduleBlockUpdate(x, y, z, this, 4);
         } else if (!this.isOn && world.isBlockIndirectlyGettingPowered(x, y, z)) {
            world.setBlock(x, y, z, this.getOn(), 0, 2);
         }

         this.updateBeam(world, x, y, z);
      }
   }

   public void updateTick(World world, int x, int y, int z, Random p_149674_5_) {
      if (!world.isRemote && this.isOn && !world.isBlockIndirectlyGettingPowered(x, y, z)) {
         world.setBlock(x, y, z, this.getOff(), 0, 2);
      }
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
      super.breakBlock(world, x, y, z, block, metadata);
      if (!world.isRemote) {
         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            Spotlight.unpropagateBeam(world, x, y, z, dir);
         }
      }
   }

   private void updateBeam(World world, int x, int y, int z) {
      if (this.isOn) {
         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            Spotlight.propagateBeam(world, x, y, z, dir, this.getBeamLength(), this.getMeta());
         }
      }
   }

   public Item getItemDropped(int i, Random r, int j) {
      return Item.getItemFromBlock(this.getOff());
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(World world, int x, int y, int z) {
      return Item.getItemFromBlock(this.getOff());
   }

   protected ItemStack createStackedBlock(int e) {
      return new ItemStack(this.getOff());
   }

   protected int getMeta() {
      if (this == ModBlocks.lamp_tritium_green_off || this == ModBlocks.lamp_tritium_green_on) {
         return 1;
      } else {
         return this != ModBlocks.lamp_tritium_blue_off && this != ModBlocks.lamp_tritium_blue_on ? 0 : 2;
      }
   }

   protected Block getOff() {
      if (this == ModBlocks.lamp_tritium_green_on) {
         return ModBlocks.lamp_tritium_green_off;
      } else {
         return (Block)(this == ModBlocks.lamp_tritium_blue_on ? ModBlocks.lamp_tritium_blue_off : this);
      }
   }

   protected Block getOn() {
      if (this == ModBlocks.lamp_tritium_green_off) {
         return ModBlocks.lamp_tritium_green_on;
      } else {
         return (Block)(this == ModBlocks.lamp_tritium_blue_off ? ModBlocks.lamp_tritium_blue_on : this);
      }
   }

   @Override
   public int getBeamLength() {
      return 8;
   }
}
