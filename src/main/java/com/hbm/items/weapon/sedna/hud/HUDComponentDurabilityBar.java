package com.hbm.items.weapon.sedna.hud;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import org.lwjgl.opengl.GL11;

public class HUDComponentDurabilityBar implements IHUDComponent {
   private static final ResourceLocation misc = new ResourceLocation("hbm:textures/misc/overlay_misc.png");
   protected boolean mirrored = false;

   public HUDComponentDurabilityBar() {
      this(false);
   }

   public HUDComponentDurabilityBar(boolean mirror) {
      this.mirrored = mirror;
   }

   @Override
   public int getComponentHeight(EntityPlayer player, ItemStack stack) {
      return 5;
   }

   @Override
   public void renderHUDComponent(Pre event, ElementType type, EntityPlayer player, ItemStack stack, int bottomOffset, int gunIndex) {
      if (type == ElementType.HOTBAR) {
         ScaledResolution resolution = event.resolution;
         Minecraft mc = Minecraft.getMinecraft();
         int pX = resolution.getScaledWidth() / 2 + (this.mirrored ? -150 : 98);
         int pZ = resolution.getScaledHeight() - 21;
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         int dura = (int)(50.0F * ItemGunBaseNT.getWear(stack, gunIndex) / gun.getConfig(stack, gunIndex).getDurability(stack));
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         mc.renderEngine.bindTexture(misc);
         mc.ingameGUI.drawTexturedModalRect(pX, pZ + 16, 94, 0, 52, 3);
         mc.ingameGUI.drawTexturedModalRect(pX + 1, pZ + 16, 95, 3, 50 - dura, 3);
      }
   }
}
