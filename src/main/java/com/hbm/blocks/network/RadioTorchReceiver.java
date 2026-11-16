package com.hbm.blocks.network;

import com.hbm.tileentity.network.TileEntityRadioTorchReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class RadioTorchReceiver extends RadioTorchRWBase {
   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm:rtty_rec_off");
      this.iconOn = iconRegister.registerIcon("hbm:rtty_rec_on");
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      TileEntityRadioTorchReceiver tile = new TileEntityRadioTorchReceiver();
      tile.lastUpdate = world.getTotalWorldTime();
      return tile;
   }

   public boolean canProvidePower() {
      return true;
   }

   public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity tile = world.getTileEntity(x, y, z);
      return tile instanceof TileEntityRadioTorchReceiver ? ((TileEntityRadioTorchReceiver)tile).lastState : 0;
   }
}
