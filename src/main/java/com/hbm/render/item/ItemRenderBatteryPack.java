package com.hbm.render.item;

import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.main.ResourceManager;
import com.hbm.util.EnumUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class ItemRenderBatteryPack extends ItemRenderBase {
   @Override
   public void renderInventory() {
      GL11.glTranslated(0.0, -3.0, 0.0);
      GL11.glScaled(5.0, 5.0, 5.0);
   }

   @Override
   public void renderCommonWithStack(ItemStack item) {
      ItemBatteryPack.EnumBatteryPack pack = EnumUtil.grabEnumSafely(ItemBatteryPack.EnumBatteryPack.class, item.getItemDamage());
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().getTextureManager().bindTexture(pack.texture);
      ResourceManager.battery_socket.renderPart(pack.isCapacitor() ? "Capacitor" : "Battery");
      GL11.glShadeModel(7424);
   }
}
