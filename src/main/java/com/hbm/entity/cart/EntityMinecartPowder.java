package com.hbm.entity.cart;

import com.hbm.items.tool.ItemModMinecart;
import com.hbm.main.ResourceManager;
import com.hbm.render.entity.item.RenderNeoCart;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityMinecartPowder extends EntityMinecartNTM {
   public EntityMinecartPowder(World world) {
      super(world);
   }

   public EntityMinecartPowder(World world, double x, double y, double z, ItemModMinecart.EnumCartBase type) {
      super(world, x, y, z, type);
   }

   public ItemStack getCartItem() {
      return ItemModMinecart.createCartItem(this.getBase(), ItemModMinecart.EnumMinecart.POWDER);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void renderSpecialContent(RenderNeoCart renderer) {
      renderer.bindTexture(ResourceManager.cart_powder_tex);
      ResourceManager.cart_powder.renderPart("Powder");
   }
}
