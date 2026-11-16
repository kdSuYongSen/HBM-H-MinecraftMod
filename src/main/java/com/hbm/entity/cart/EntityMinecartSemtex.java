package com.hbm.entity.cart;

import com.hbm.items.tool.ItemModMinecart;
import com.hbm.main.ResourceManager;
import com.hbm.render.entity.item.RenderNeoCart;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityMinecartSemtex extends EntityMinecartNTM {
   public EntityMinecartSemtex(World world) {
      super(world);
   }

   public EntityMinecartSemtex(World world, double x, double y, double z, ItemModMinecart.EnumCartBase type) {
      super(world, x, y, z, type);
   }

   public ItemStack getCartItem() {
      return ItemModMinecart.createCartItem(this.getBase(), ItemModMinecart.EnumMinecart.SEMTEX);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void renderSpecialContent(RenderNeoCart renderer) {
      renderer.bindTexture(ResourceManager.cart_semtex_top);
      ResourceManager.cart_powder.renderPart("SemtexTop");
      renderer.bindTexture(ResourceManager.cart_semtex_side);
      ResourceManager.cart_powder.renderPart("SemtexSide");
   }
}
