package com.hbm.blocks.machine.pile;

import api.hbm.block.IToolable;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;

@Deprecated
public class BlockGraphiteBreedingProduct extends BlockGraphiteDrilledBase implements IToolable {
   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.blockIconAluminum = iconRegister.registerIcon("hbm:block_graphite_tritium_aluminum");
   }

   @Override
   protected Item getInsertedItem() {
      return ModItems.cell_tritium;
   }
}
