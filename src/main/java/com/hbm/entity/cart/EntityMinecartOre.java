package com.hbm.entity.cart;

import com.hbm.items.tool.ItemModMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityMinecartOre extends EntityMinecartNTM {
   public EntityMinecartOre(World p_i1712_1_) {
      super(p_i1712_1_);
   }

   public EntityMinecartOre(World world, double x, double y, double z, ItemModMinecart.EnumCartBase type) {
      super(world, x, y, z, type);
   }

   public ItemStack getCartItem() {
      return ItemModMinecart.createCartItem(this.getBase(), ItemModMinecart.EnumMinecart.EMPTY);
   }
}
