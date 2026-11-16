package com.hbm.blocks.generic;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockNTMGlassPane extends BlockPane {
   int renderLayer;
   boolean doesDrop = false;

   public BlockNTMGlassPane(int layer, String name, String rimTextureName, Material material, boolean doesDrop) {
      super(name, rimTextureName, material, false);
      this.renderLayer = layer;
      this.doesDrop = doesDrop;
      this.opaque = true;
      this.setLightOpacity(1);
   }

   public boolean canPaneConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir) {
      Block b = world.getBlock(x, y, z);
      return super.canPaneConnectTo(world, x, y, z, dir) || b instanceof BlockNTMGlass;
   }

   @SideOnly(Side.CLIENT)
   public int getRenderBlockPass() {
      return this.renderLayer;
   }

   public int quantityDropped(Random rand) {
      return this.doesDrop ? 1 : 0;
   }
}
