package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerWeaponTable;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.render.item.weapon.sedna.ItemRenderWeaponBase;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIWeaponTable extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_weapon_modifier.png");
   public int left;
   public int top;
   public double yaw = 20.0;
   public double pitch = -10.0;

   public GUIWeaponTable(InventoryPlayer player) {
      super(new ContainerWeaponTable(player));
      this.xSize = 176;
      this.ySize = 240;
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.guiLeft + 8 <= x && this.guiLeft + 8 + 160 > x && this.guiTop + 18 < y && this.guiTop + 18 + 79 >= y && Mouse.isButtonDown(0)) {
         double distX = this.guiLeft + 8 + 80 - x;
         double distY = this.guiTop + 18 + 39.5 - y;
         this.yaw = distX / 80.0 * -180.0;
         this.pitch = distY / 39.5 * 90.0;
      }
   }

   protected void mouseClicked(int x, int y, int key) {
      super.mouseClicked(x, y, key);
      if (this.guiLeft + 26 <= x && this.guiLeft + 26 + 7 > x && this.guiTop + 111 < y && this.guiTop + 111 + 10 >= y) {
         ContainerWeaponTable container = (ContainerWeaponTable)this.inventorySlots;
         ItemStack gun = container.gun.getStackInSlot(0);
         if (gun != null && gun.getItem() instanceof ItemGunBaseNT) {
            int configs = ((ItemGunBaseNT)gun.getItem()).getConfigCount();
            if (configs > 1) {
               container.index++;
               container.index %= configs;
               this.handleMouseClick(null, 0, container.index, 999999);
            }
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int mX, int mY) {
      String name = I18n.format("container.weaponsTable", new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float inter, int mX, int mY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      ContainerWeaponTable container = (ContainerWeaponTable)this.inventorySlots;
      ItemStack gun = container.gun.getStackInSlot(0);
      if (gun != null && gun.getItem() instanceof ItemGunBaseNT) {
         this.drawTexturedModalRect(this.guiLeft + 35, this.guiTop + 112, 176 + 6 * container.index, 0, 6, 8);
         GL11.glPushMatrix();
         GL11.glTranslated(this.guiLeft + 88, this.guiTop + 57, 100.0);
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(gun, ItemRenderType.INVENTORY);
         if (customRenderer instanceof ItemRenderWeaponBase) {
            ItemRenderWeaponBase renderGun = (ItemRenderWeaponBase)customRenderer;
            GL11.glPushMatrix();
            GL11.glRotated(180.0, 1.0, 0.0, 0.0);
            RenderHelper.enableStandardItemLighting();
            GL11.glPopMatrix();
            GL11.glRotated(this.yaw, 0.0, 1.0, 0.0);
            GL11.glRotated(this.pitch, 1.0, 0.0, 0.0);
            GL11.glEnable(32826);
            renderGun.setupModTable(gun);
            renderGun.renderModTable(gun, container.index);
            GL11.glEnable(32826);
         }

         GL11.glPopMatrix();
      }
   }
}
