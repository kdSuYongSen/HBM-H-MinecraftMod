package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCompactLauncher;
import com.hbm.items.weapon.ItemCustomMissile;
import com.hbm.render.util.MissileMultipart;
import com.hbm.render.util.MissilePronter;
import com.hbm.tileentity.bomb.TileEntityCompactLauncher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineCompactLauncher extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/gui_launch_table_small.png");
   private TileEntityCompactLauncher launcher;

   public GUIMachineCompactLauncher(InventoryPlayer invPlayer, TileEntityCompactLauncher tedf) {
      super(new ContainerCompactLauncher(invPlayer, tedf));
      this.launcher = tedf;
      this.xSize = 176;
      this.ySize = 222;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.launcher.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 36, 16, 34);
      this.launcher.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 36, 16, 34);
      this.drawCustomInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 88 - 52, 16, 52, new String[]{"Solid Fuel: " + this.launcher.solid + "l"});
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 113, 34, 6, this.launcher.power, 100000L);
      String[] text = new String[]{"Only accepts custom missiles", "of size 10 and 10/15."};
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 16, text);
      String[] text1 = new String[]{"Detonator can only trigger center block."};
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 36 + 16, 16, 16, this.guiLeft - 8, this.guiTop + 36 + 16, text1);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.launcher.hasCustomInventoryName() ? this.launcher.getInventoryName() : I18n.format(this.launcher.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)this.launcher.getPowerScaled(34L);
      this.drawTexturedModalRect(this.guiLeft + 134, this.guiTop + 113, 176, 96, i, 6);
      int j = this.launcher.getSolidScaled(52);
      this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 88 - j, 176, 96 - j, 16, j);
      if (this.launcher.isMissileValid()) {
         this.drawTexturedModalRect(this.guiLeft + 25, this.guiTop + 35, 176, 26, 18, 18);
      }

      if (this.launcher.hasDesignator()) {
         this.drawTexturedModalRect(this.guiLeft + 25, this.guiTop + 71, 176, 26, 18, 18);
      }

      if (this.launcher.liquidState() == 1) {
         this.drawTexturedModalRect(this.guiLeft + 121, this.guiTop + 23, 176, 0, 6, 8);
      }

      if (this.launcher.liquidState() == 0) {
         this.drawTexturedModalRect(this.guiLeft + 121, this.guiTop + 23, 182, 0, 6, 8);
      }

      if (this.launcher.oxidizerState() == 1) {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 23, 176, 0, 6, 8);
      }

      if (this.launcher.oxidizerState() == 0) {
         this.drawTexturedModalRect(this.guiLeft + 139, this.guiTop + 23, 182, 0, 6, 8);
      }

      if (this.launcher.solidState() == 1) {
         this.drawTexturedModalRect(this.guiLeft + 157, this.guiTop + 23, 176, 0, 6, 8);
      }

      if (this.launcher.solidState() == 0) {
         this.drawTexturedModalRect(this.guiLeft + 157, this.guiTop + 23, 182, 0, 6, 8);
      }

      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36, 16, 16, 2);
      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 36 + 16, 16, 16, 11);
      this.launcher.tanks[0].renderTank(this.guiLeft + 116, this.guiTop + 70, this.zLevel, 16, 34);
      this.launcher.tanks[1].renderTank(this.guiLeft + 134, this.guiTop + 70, this.zLevel, 16, 34);
      GL11.glPushMatrix();
      if (this.launcher.isMissileValid()) {
         ItemStack custom = this.launcher.getStackInSlot(0);
         new MissileMultipart();
         MissileMultipart missile = MissileMultipart.loadFromStruct(ItemCustomMissile.getStruct(custom));
         GL11.glTranslatef(this.guiLeft + 88, this.guiTop + 115, 100.0F);
         double size = 90.0;
         double scale = size / Math.max(missile.getHeight(), 6.0);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslated(missile.getHeight() / 2.0 * scale, 0.0, 0.0);
         GL11.glScaled(scale, scale, scale);
         GL11.glScalef(-1.0F, -1.0F, -1.0F);
         MissilePronter.prontMissile(missile, Minecraft.getMinecraft().getTextureManager());
      }

      GL11.glPopMatrix();
   }
}
