package com.hbm.inventory.gui;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerLaunchPadLarge;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.render.item.ItemRenderMissileGeneric;
import com.hbm.tileentity.bomb.TileEntityLaunchPadBase;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUILaunchPadLarge extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/gui_launch_pad_large.png");
   private TileEntityLaunchPadBase launchpad;

   public GUILaunchPadLarge(InventoryPlayer invPlayer, TileEntityLaunchPadBase tedf) {
      super(new ContainerLaunchPadLarge(invPlayer, tedf));
      this.launchpad = tedf;
      this.xSize = 176;
      this.ySize = 236;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 107, this.guiTop + 88 - 52, 16, 52, this.launchpad.power, 100000L);
      this.launchpad.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 125, this.guiTop + 88 - 52, 16, 52);
      this.launchpad.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 143, this.guiTop + 88 - 52, 16, 52);
      if (this.mc.thePlayer.inventory.getItemStack() == null
         && this.isMouseOverSlot(this.inventorySlots.getSlot(1), mouseX, mouseY)
         && !this.inventorySlots.getSlot(1).getHasStack()) {
         ItemStack[] list = new ItemStack[]{
            new ItemStack(ModItems.designator), new ItemStack(ModItems.designator_range), new ItemStack(ModItems.designator_manual)
         };
         List<Object[]> lines = new ArrayList<>();
         ItemStack selected = list[(int)(System.currentTimeMillis() % (1000 * list.length) / 1000L)];
         selected.stackSize = 0;
         lines.add(list);
         lines.add(new Object[]{I18nUtil.resolveKey(selected.getDisplayName())});
         this.drawStackText(lines, mouseX, mouseY, this.fontRendererObj);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.launchpad.hasCustomInventoryName() ? this.launchpad.getInventoryName() : I18n.format(this.launchpad.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 4, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int fuel = this.launchpad.getFuelState();
      int oxidizer = this.launchpad.getOxidizerState();
      if (fuel == 1) {
         this.drawTexturedModalRect(this.guiLeft + 130, this.guiTop + 23, 192, 0, 6, 8);
      }

      if (fuel == -1) {
         this.drawTexturedModalRect(this.guiLeft + 130, this.guiTop + 23, 198, 0, 6, 8);
      }

      if (oxidizer == 1) {
         this.drawTexturedModalRect(this.guiLeft + 148, this.guiTop + 23, 192, 0, 6, 8);
      }

      if (oxidizer == -1) {
         this.drawTexturedModalRect(this.guiLeft + 148, this.guiTop + 23, 198, 0, 6, 8);
      }

      if (this.launchpad.isMissileValid()) {
         this.drawTexturedModalRect(this.guiLeft + 112, this.guiTop + 23, this.launchpad.power >= 75000L ? 192 : 198, 0, 6, 8);
      }

      int power = (int)(this.launchpad.power * 52L / 100000L);
      this.drawTexturedModalRect(this.guiLeft + 107, this.guiTop + 88 - power, 176, 52 - power, 16, power);
      this.launchpad.tanks[0].renderTank(this.guiLeft + 125, this.guiTop + 88, this.zLevel, 16, 52);
      this.launchpad.tanks[1].renderTank(this.guiLeft + 143, this.guiTop + 88, this.zLevel, 16, 52);
      if (this.launchpad.slots[0] != null) {
         Consumer<TextureManager> renderer = ItemRenderMissileGeneric.renderers.get(new RecipesCommon.ComparableStack(this.launchpad.slots[0]).makeSingular());
         if (renderer != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef(this.guiLeft + 70, this.guiTop + 120, 100.0F);
            double scale = 1.0;
            if (this.launchpad.slots[0].getItem() instanceof ItemMissile) {
               ItemMissile missile = (ItemMissile)this.launchpad.slots[0].getItem();
               switch (missile.formFactor) {
                  case ABM:
                     scale = 1.45;
                     break;
                  case MICRO:
                     scale = 2.5;
                     break;
                  case V2:
                     scale = 1.75;
                     break;
                  case STRONG:
                     scale = 1.375;
                     break;
                  case HUGE:
                     scale = 0.925;
                     break;
                  case ATLAS:
                     scale = 0.875;
                  case OTHER:
               }

               if (missile == ModItems.missile_stealth) {
                  scale = 1.125;
               }
            }

            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScaled(scale, scale, scale);
            GL11.glScalef(-8.0F, -8.0F, -8.0F);
            GL11.glPushMatrix();
            GL11.glRotatef(75.0F, 0.0F, 1.0F, 0.0F);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
            GL11.glEnable(32826);
            renderer.accept(Minecraft.getMinecraft().getTextureManager());
            GL11.glEnable(32826);
            GL11.glPopMatrix();
         }
      }

      GL11.glPushMatrix();
      RenderHelper.disableStandardItemLighting();
      GL11.glTranslated(this.guiLeft + 34, this.guiTop + 107, 0.0);
      String text = "";
      int color = 16777215;
      if (this.launchpad.state == 0) {
         GL11.glScaled(0.5, 0.5, 1.0);
         text = "Not ready";
         color = 16711680;
      }

      if (this.launchpad.state == 1) {
         GL11.glScaled(0.6, 0.6, 1.0);
         text = "Loading...";
         color = 16744448;
      }

      if (this.launchpad.state == 2) {
         GL11.glScaled(0.8, 0.8, 1.0);
         text = "Ready";
         color = 1044480;
      }

      this.fontRendererObj.drawString(text, -this.fontRendererObj.getStringWidth(text) / 2, -this.fontRendererObj.FONT_HEIGHT / 2, color);
      GL11.glPopMatrix();
   }
}
