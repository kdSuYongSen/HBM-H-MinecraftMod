package com.hbm.blocks.machine.pile;

import api.hbm.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.pile.TileEntityPileSource;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Deprecated
public class BlockGraphiteSource extends BlockGraphiteDrilledTE implements IToolable {
   public TileEntity createNewTileEntity(World world, int mets) {
      return new TileEntityPileSource();
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      if (this == ModBlocks.block_graphite_plutonium) {
         this.blockIconAluminum = iconRegister.registerIcon("hbm:block_graphite_plutonium_aluminum");
      } else if (this == ModBlocks.block_graphite_source) {
         this.blockIconAluminum = iconRegister.registerIcon("hbm:block_graphite_source_aluminum");
      }
   }

   @Override
   protected Item getInsertedItem() {
      return this == ModBlocks.block_graphite_plutonium ? ModItems.pile_rod_plutonium : ModItems.pile_rod_source;
   }
}
