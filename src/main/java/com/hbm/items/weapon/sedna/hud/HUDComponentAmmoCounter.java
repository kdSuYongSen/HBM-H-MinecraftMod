package com.hbm.items.weapon.sedna.hud;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import org.lwjgl.opengl.GL11;

public class HUDComponentAmmoCounter implements IHUDComponent {
   private static final ResourceLocation misc = new ResourceLocation("hbm:textures/misc/overlay_misc.png");
   protected static final RenderItem itemRenderer = RenderItem.getInstance();
   protected int receiver;
   protected boolean mirrored;
   protected boolean noCounter;

   public HUDComponentAmmoCounter(int receiver) {
      this.receiver = receiver;
   }

   public HUDComponentAmmoCounter mirror() {
      this.mirrored = true;
      return this;
   }

   public HUDComponentAmmoCounter noCounter() {
      this.noCounter = true;
      return this;
   }

   @Override
   public int getComponentHeight(EntityPlayer player, ItemStack stack) {
      return 17;
   }

   @Override
   public void renderHUDComponent(Pre event, ElementType type, EntityPlayer player, ItemStack stack, int bottomOffset, int gunIndex) {
      if (type == ElementType.HOTBAR) {
         ScaledResolution resolution = event.resolution;
         Minecraft mc = Minecraft.getMinecraft();
         int pX = resolution.getScaledWidth() / 2 + (this.mirrored ? -150 : 98) + (this.noCounter ? 14 : 0);
         int pZ = resolution.getScaledHeight() - bottomOffset - 18;
         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         IMagazine mag = gun.getConfig(stack, gunIndex).getReceivers(stack)[this.receiver].getMagazine(stack);
         if (!this.noCounter) {
            mc.fontRenderer.drawString(mag.reportAmmoStateForHUD(stack, player), pX + 17, pZ + 6, 16777215);
         }

         GL11.glDisable(3042);
         GL11.glEnable(32826);
         RenderHelper.enableGUIStandardItemLighting();
         itemRenderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), mag.getIconForHUD(stack, player), pX, pZ);
         RenderHelper.disableStandardItemLighting();
         GL11.glEnable(3008);
         GL11.glDisable(32826);
         mc.renderEngine.bindTexture(misc);
      }
   }
}
