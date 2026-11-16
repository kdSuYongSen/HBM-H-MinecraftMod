package com.hbm.blocks.machine;

import com.hbm.tileentity.machine.TileEntityMachineDetector;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class PowerDetector extends BlockContainer {
   @SideOnly(Side.CLIENT)
   private IIcon iconOn;

   public PowerDetector(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.iconOn = iconRegister.registerIcon("hbm:machine_detector");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return metadata == 1 ? this.iconOn : this.blockIcon;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityMachineDetector();
   }

   public boolean canProvidePower() {
      return true;
   }

   public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
      return world.getBlockMetadata(x, y, z) == 1 ? 15 : 0;
   }
}
