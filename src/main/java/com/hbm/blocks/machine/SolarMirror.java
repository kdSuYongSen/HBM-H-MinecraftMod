package com.hbm.blocks.machine;

import com.hbm.tileentity.machine.TileEntitySolarMirror;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class SolarMirror extends BlockContainer {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public SolarMirror(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntitySolarMirror();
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
}
