package com.hbm.blocks.machine;

import com.hbm.tileentity.machine.TileEntityFoundrySlagtap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class FoundrySlagtap extends FoundryOutlet {
   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.iconTop = iconRegister.registerIcon("hbm:foundry_slagtap_top");
      this.iconSide = iconRegister.registerIcon("hbm:foundry_slagtap_side");
      this.iconBottom = iconRegister.registerIcon("hbm:foundry_slagtap_bottom");
      this.iconInner = iconRegister.registerIcon("hbm:foundry_slagtap_inner");
      this.iconFront = iconRegister.registerIcon("hbm:foundry_slagtap_front");
   }

   @Override
   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityFoundrySlagtap();
   }
}
