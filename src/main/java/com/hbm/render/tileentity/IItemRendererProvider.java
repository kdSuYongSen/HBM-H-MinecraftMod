package com.hbm.render.tileentity;

import net.minecraft.item.Item;
import net.minecraftforge.client.IItemRenderer;

public interface IItemRendererProvider {
   Item getItemForRenderer();

   default Item[] getItemsForRenderer() {
      return new Item[]{this.getItemForRenderer()};
   }

   IItemRenderer getRenderer();
}
