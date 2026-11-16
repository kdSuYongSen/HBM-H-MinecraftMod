package com.hbm.inventory.gui;

import com.hbm.handler.ability.AvailableAbilities;
import com.hbm.handler.ability.IBaseAbility;
import com.hbm.handler.ability.IToolAreaAbility;
import com.hbm.handler.ability.IToolHarvestAbility;
import com.hbm.handler.ability.ToolPreset;
import com.hbm.items.tool.ItemToolAbility;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTItemControlPacket;
import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIScreenToolAbility extends GuiScreen {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/tool/gui_tool_ability.png");
   protected int guiLeft;
   protected int guiTop;
   protected int xSize;
   protected int ySize;
   protected int insetWidth;
   public static final List<GUIScreenToolAbility.AbilityInfo> abilitiesArea = new ArrayList<>();
   public static final List<GUIScreenToolAbility.AbilityInfo> abilitiesHarvest = new ArrayList<>();
   protected ItemStack toolStack;
   protected AvailableAbilities availableAbilities;
   protected ItemToolAbility.Configuration config;
   protected int hoverIdxHarvest = -1;
   protected int hoverIdxArea = -1;
   protected int hoverIdxExtraBtn = -1;

   public GUIScreenToolAbility(AvailableAbilities availableAbilities) {
      this.availableAbilities = availableAbilities;
      this.xSize = 186;
      this.ySize = 76;
      this.insetWidth = 20 * Math.max(abilitiesArea.size() - 4, abilitiesHarvest.size() - 8);
      this.xSize = this.xSize + this.insetWidth;
   }

   public void initGui() {
      this.toolStack = this.mc.thePlayer.getHeldItem();
      if (this.toolStack == null) {
         this.doClose();
      }

      this.config = ((ItemToolAbility)this.toolStack.getItem()).getConfiguration(this.toolStack);
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawStretchedRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.xSize - this.insetWidth, this.ySize, 74, 87);
      ToolPreset activePreset = this.config.getActivePreset();
      this.hoverIdxArea = this.drawSwitches(
         abilitiesArea, activePreset.areaAbility, activePreset.areaAbilityLevel, this.guiLeft + 15, this.guiTop + 25, mouseX, mouseY
      );
      this.hoverIdxHarvest = this.drawSwitches(
         abilitiesHarvest, activePreset.harvestAbility, activePreset.harvestAbilityLevel, this.guiLeft + 15, this.guiTop + 45, mouseX, mouseY
      );
      this.drawNumber(this.config.currentPreset + 1, this.guiLeft + this.insetWidth + 115, this.guiTop + 25);
      this.drawNumber(this.config.presets.size(), this.guiLeft + this.insetWidth + 149, this.guiTop + 25);
      int extraBtnsX = this.guiLeft + this.xSize - 86;
      this.hoverIdxExtraBtn = -1;

      for (int i = 0; i < 7; i++) {
         if (this.isInAABB(mouseX, mouseY, extraBtnsX + i * 11, this.guiTop + 11, 9, 9)) {
            this.hoverIdxExtraBtn = i;
            this.drawTexturedModalRect(extraBtnsX + i * 11, this.guiTop + 11, 193 + i * 9, 0, 9, 9);
         }
      }

      String tooltipValue = "";
      if (this.hoverIdxArea != -1) {
         int level = 0;
         if (abilitiesArea.get(this.hoverIdxArea).ability == activePreset.areaAbility) {
            level = activePreset.areaAbilityLevel;
         }

         tooltipValue = abilitiesArea.get(this.hoverIdxArea).ability.getFullName(level);
      } else if (this.hoverIdxHarvest != -1) {
         int level = 0;
         if (abilitiesHarvest.get(this.hoverIdxHarvest).ability == activePreset.harvestAbility) {
            level = activePreset.harvestAbilityLevel;
         }

         tooltipValue = abilitiesHarvest.get(this.hoverIdxHarvest).ability.getFullName(level);
      } else if (this.hoverIdxExtraBtn != -1) {
         switch (this.hoverIdxExtraBtn) {
            case 0:
               tooltipValue = "Reset all presets";
               break;
            case 1:
               tooltipValue = "Delete current preset";
               break;
            case 2:
               tooltipValue = "Add new preset";
               break;
            case 3:
               tooltipValue = "Select first preset";
               break;
            case 4:
               tooltipValue = "Next preset";
               break;
            case 5:
               tooltipValue = "Previous preset";
               break;
            case 6:
               tooltipValue = "Close window";
         }
      }

      if (!tooltipValue.isEmpty()) {
         int tooltipWidth = Math.max(6, this.fontRendererObj.getStringWidth(tooltipValue));
         int tooltipX = this.guiLeft + this.xSize / 2 - tooltipWidth / 2;
         int tooltipY = this.guiTop + this.ySize + 1 + 4;
         this.drawStretchedRect(tooltipX - 5, tooltipY - 4, 0, 76, tooltipWidth + 10, 186, 15, 3, 3);
         this.fontRendererObj.drawString(tooltipValue, tooltipX, tooltipY, -1);
      }
   }

   protected void drawStretchedRect(int x, int y, int u, int v, int realWidth, int width, int height, int keepLeft, int keepRight) {
      int midWidth = width - keepLeft - keepRight;
      int realMidWidth = realWidth - keepLeft - keepRight;
      this.drawTexturedModalRect(x, y, u, v, keepLeft, height);

      for (int i = 0; i < realMidWidth; i += midWidth) {
         this.drawTexturedModalRect(x + keepLeft + i, y, u + keepLeft, v, Math.min(midWidth, realMidWidth - i), height);
      }

      this.drawTexturedModalRect(x + keepLeft + realMidWidth, y, u + keepLeft + midWidth, v, keepRight, height);
   }

   protected int drawSwitches(
      List<GUIScreenToolAbility.AbilityInfo> abilities, IBaseAbility selectedAbility, int selectedLevel, int x, int y, int mouseX, int mouseY
   ) {
      int hoverIdx = -1;

      for (int i = 0; i < abilities.size(); i++) {
         GUIScreenToolAbility.AbilityInfo abilityInfo = abilities.get(i);
         boolean available = this.abilityAvailable(abilityInfo.ability);
         boolean selected = abilityInfo.ability == selectedAbility;
         this.drawTexturedModalRect(x + 20 * i, y, abilityInfo.textureU + (available ? 16 : 0), abilityInfo.textureV, 16, 16);
         if (abilityInfo.ability.levels() > 1) {
            int level = 0;
            if (selected) {
               level = selectedLevel + 1;
            }

            int maxLevel = 5;
            if (level > 10 || level < 0) {
               level = -1;
            }

            this.drawTexturedModalRect(x + 20 * i + 17, y + 1, 188 + level * 2, maxLevel * 14, 2, 14);
         }

         boolean isHovered = this.isInAABB(mouseX, mouseY, x + 20 * i, y, 16, 16);
         if (isHovered) {
            hoverIdx = i;
         }

         if (selected) {
            this.drawTexturedModalRect(x + 20 * i - 1, y - 1, 220, 9, 18, 18);
         } else if (available && isHovered) {
            this.drawTexturedModalRect(x + 20 * i - 1, y - 1, 238, 9, 18, 18);
         }
      }

      return hoverIdx;
   }

   protected void drawNumber(int number, int x, int y) {
      number += 100;
      this.drawDigit(number / 10 % 10, x, y);
      this.drawDigit(number % 10, x + 12, y);
   }

   protected void drawDigit(int digit, int x, int y) {
      this.drawTexturedModalRect(x, y, digit * 10, 123, 10, 15);
   }

   private boolean isInAABB(int mouseX, int mouseY, int x, int y, int width, int height) {
      return x <= mouseX && x + width > mouseX && y <= mouseY && y + height > mouseY;
   }

   private boolean abilityAvailable(IBaseAbility ability) {
      if (!this.availableAbilities.supportsAbility(ability)) {
         return false;
      } else {
         ToolPreset activePreset = this.config.getActivePreset();
         return !(ability instanceof IToolHarvestAbility)
            || ability == IToolHarvestAbility.NONE
            || activePreset.areaAbility.allowsHarvest(activePreset.areaAbilityLevel);
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      if (Mouse.getEventButton() == -1) {
         int scroll = Mouse.getEventDWheel();
         if (scroll < 0) {
            this.doPrevPreset(true);
         }

         if (scroll > 0) {
            this.doNextPreset(true);
         }
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      ToolPreset activePreset = this.config.getActivePreset();
      Tuple.Pair<IBaseAbility, Integer> clickResult = this.handleSwitchesClicked(
         abilitiesArea, activePreset.areaAbility, activePreset.areaAbilityLevel, this.hoverIdxArea, mouseX, mouseY
      );
      activePreset.areaAbility = (IToolAreaAbility)clickResult.key;
      activePreset.areaAbilityLevel = clickResult.value;
      clickResult = this.handleSwitchesClicked(
         abilitiesHarvest, activePreset.harvestAbility, activePreset.harvestAbilityLevel, this.hoverIdxHarvest, mouseX, mouseY
      );
      activePreset.harvestAbility = (IToolHarvestAbility)clickResult.key;
      activePreset.harvestAbilityLevel = clickResult.value;
      if (!activePreset.areaAbility.allowsHarvest(activePreset.areaAbilityLevel)) {
         activePreset.harvestAbility = IToolHarvestAbility.NONE;
         activePreset.harvestAbilityLevel = 0;
      }

      if (this.hoverIdxExtraBtn != -1) {
         switch (this.hoverIdxExtraBtn) {
            case 0:
               this.doResetPresets();
               break;
            case 1:
               this.doDelPreset();
               break;
            case 2:
               this.doAddPreset();
               break;
            case 3:
               this.doZeroPreset();
               break;
            case 4:
               this.doNextPreset(false);
               break;
            case 5:
               this.doPrevPreset(false);
               break;
            case 6:
               this.doClose();
         }

         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F));
      }

      if (!this.isInAABB(mouseX, mouseY, this.guiLeft, this.guiTop, this.xSize, this.ySize)) {
         this.doClose();
      }
   }

   protected Tuple.Pair<IBaseAbility, Integer> handleSwitchesClicked(
      List<GUIScreenToolAbility.AbilityInfo> abilities, IBaseAbility selectedAbility, int selectedLevel, int hoverIdx, int mouseX, int mouseY
   ) {
      if (hoverIdx != -1) {
         IBaseAbility hoveredAbility = abilities.get(hoverIdx).ability;
         boolean available = this.abilityAvailable(hoveredAbility);
         if (available) {
            int availableLevels = this.availableAbilities.maxLevel(hoveredAbility) + 1;
            if (hoveredAbility != selectedAbility || availableLevels > 1) {
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:item.techBoop"), 2.0F));
            }

            if (hoveredAbility == selectedAbility) {
               selectedLevel = (selectedLevel + 1) % availableLevels;
            } else {
               selectedLevel = 0;
            }

            selectedAbility = hoveredAbility;
         }
      }

      return new Tuple.Pair<>(selectedAbility, selectedLevel);
   }

   protected void keyTyped(char c, int key) {
      if (key != 1 && key != this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         super.keyTyped(c, key);
      } else {
         this.doClose();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   protected void doResetPresets() {
      this.config.reset(this.availableAbilities);
   }

   protected void doDelPreset() {
      if (this.config.presets.size() > 1) {
         this.config.presets.remove(this.config.currentPreset);
         this.config.currentPreset = Math.min(this.config.currentPreset, this.config.presets.size() - 1);
      }
   }

   protected void doAddPreset() {
      if (this.config.presets.size() < 99) {
         this.config.presets.add(this.config.currentPreset + 1, new ToolPreset());
         this.config.currentPreset++;
      }
   }

   protected void doZeroPreset() {
      this.config.currentPreset = 0;
   }

   protected void doNextPreset(boolean bound) {
      if (bound) {
         if (this.config.currentPreset < this.config.presets.size() - 1) {
            this.config.currentPreset++;
         }
      } else {
         this.config.currentPreset = (this.config.currentPreset + 1) % this.config.presets.size();
      }
   }

   protected void doPrevPreset(boolean bound) {
      if (bound) {
         if (this.config.currentPreset > 0) {
            this.config.currentPreset--;
         }
      } else {
         this.config.currentPreset = (this.config.currentPreset + this.config.presets.size() - 1) % this.config.presets.size();
      }
   }

   protected void doClose() {
      ((ItemToolAbility)this.toolStack.getItem()).setConfiguration(this.toolStack, this.config);
      PacketDispatcher.wrapper.sendToServer(new NBTItemControlPacket(this.toolStack.getTagCompound()));
      this.mc.thePlayer.closeScreen();
      MainRegistry.proxy.displayTooltip(this.config.getActivePreset().getMessage().getFormattedText(), 11);
      this.mc.theWorld.playSoundAtEntity(this.mc.thePlayer, "random.orb", 0.25F, this.config.getActivePreset().isNone() ? 0.75F : 1.25F);
   }

   static {
      abilitiesArea.add(new GUIScreenToolAbility.AbilityInfo(IToolAreaAbility.NONE, 0, 91));
      abilitiesArea.add(new GUIScreenToolAbility.AbilityInfo(IToolAreaAbility.RECURSION, 32, 91));
      abilitiesArea.add(new GUIScreenToolAbility.AbilityInfo(IToolAreaAbility.HAMMER, 64, 91));
      abilitiesArea.add(new GUIScreenToolAbility.AbilityInfo(IToolAreaAbility.HAMMER_FLAT, 96, 91));
      abilitiesArea.add(new GUIScreenToolAbility.AbilityInfo(IToolAreaAbility.EXPLOSION, 128, 91));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.NONE, 0, 107));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.SILK, 32, 107));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.LUCK, 64, 107));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.SMELTER, 96, 107));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.SHREDDER, 128, 107));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.CENTRIFUGE, 160, 107));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.CRYSTALLIZER, 192, 107));
      abilitiesHarvest.add(new GUIScreenToolAbility.AbilityInfo(IToolHarvestAbility.MERCURY, 224, 107));
   }

   public static class AbilityInfo {
      public IBaseAbility ability;
      public int textureU;
      public int textureV;

      public AbilityInfo(IBaseAbility ability, int textureU, int textureV) {
         this.ability = ability;
         this.textureU = textureU;
         this.textureV = textureV;
      }
   }
}
