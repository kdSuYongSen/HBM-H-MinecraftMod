package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMixer;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMixer extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_mixer.png");
   private TileEntityMachineMixer mixer;

   public GUIMixer(InventoryPlayer player, TileEntityMachineMixer mixer) {
      super(new ContainerMixer(player, mixer));
      this.mixer = mixer;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      this.drawElectricityInfo(this, x, y, this.guiLeft + 12, this.guiTop + 18, 16, 52, this.mixer.getPower(), this.mixer.getMaxPower());
      String[] upgradeText = new String[]{
         I18nUtil.resolveKey("desc.gui.upgrade"),
         I18nUtil.resolveKey("desc.gui.upgrade.speed"),
         I18nUtil.resolveKey("desc.gui.upgrade.power"),
         I18nUtil.resolveKey("desc.gui.upgrade.overdrive")
      };
      this.drawCustomInfoStat(x, y, this.guiLeft + 152, this.guiTop + 55, 8, 8, x, y, upgradeText);
      MixerRecipes.MixerRecipe[] recipes = MixerRecipes.getOutput(this.mixer.tanks[2].getTankType());
      if (recipes != null && recipes.length > 1) {
         List<String> label = new ArrayList<>();
         label.add(EnumChatFormatting.YELLOW + "Current recipe (" + (this.mixer.recipeIndex + 1) + "/" + recipes.length + "):");
         MixerRecipes.MixerRecipe recipe = recipes[this.mixer.recipeIndex % recipes.length];
         if (recipe.input1 != null) {
            label.add("-" + recipe.input1.type.getLocalizedName());
         }

         if (recipe.input2 != null) {
            label.add("-" + recipe.input2.type.getLocalizedName());
         }

         if (recipe.solidInput != null) {
            label.add("-" + recipe.solidInput.extractForCyclingDisplay(20).getDisplayName());
         }

         label.add(EnumChatFormatting.RED + "Click to change!");
         this.drawCustomInfoStat(x, y, this.guiLeft + 71, this.guiTop + 17, 12, 12, x, y, label);
      }

      this.mixer.tanks[0].renderTankInfo(this, x, y, this.guiLeft + 52, this.guiTop + 18, 7, 52);
      this.mixer.tanks[1].renderTankInfo(this, x, y, this.guiLeft + 61, this.guiTop + 18, 7, 52);
      this.mixer.tanks[2].renderTankInfo(this, x, y, this.guiLeft + 126, this.guiTop + 18, 16, 52);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 71 <= x && this.guiLeft + 71 + 12 > x && this.guiTop + 17 < y && this.guiTop + 17 + 12 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("toggle", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.mixer.xCoord, this.mixer.yCoord, this.mixer.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.mixer.hasCustomInventoryName() ? this.mixer.getInventoryName() : I18n.format(this.mixer.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 + 20 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int i = (int)(this.mixer.getPower() * 52L / this.mixer.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 12, this.guiTop + 70 - i, 176, 52 - i, 16, i);
      if (this.mixer.processTime > 0 && this.mixer.progress > 0) {
         int j = this.mixer.progress * 52 / this.mixer.processTime;
         this.drawTexturedModalRect(this.guiLeft + 71, this.guiTop + 31, 192, 0, j, 44);
      }

      this.mixer.tanks[0].renderTank(this.guiLeft + 52, this.guiTop + 70, this.zLevel, 7, 52);
      this.mixer.tanks[1].renderTank(this.guiLeft + 61, this.guiTop + 70, this.zLevel, 7, 52);
      this.mixer.tanks[2].renderTank(this.guiLeft + 126, this.guiTop + 70, this.zLevel, 16, 52);
      this.drawInfoPanel(this.guiLeft + 152, this.guiTop + 55, 8, 8, 8);
   }
}
