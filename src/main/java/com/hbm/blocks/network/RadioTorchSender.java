package com.hbm.blocks.network;

import com.hbm.tileentity.network.TileEntityRadioTorchSender;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RadioTorchSender extends RadioTorchRWBase {
   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm:rtty_sender_off");
      this.iconOn = iconRegister.registerIcon("hbm:rtty_sender_on");
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityRadioTorchSender();
   }
}
