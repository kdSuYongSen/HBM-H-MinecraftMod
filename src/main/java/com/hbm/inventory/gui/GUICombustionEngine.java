package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerCombustionEngine;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPistons;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineCombustionEngine;
import com.hbm.util.EnumUtil;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUICombustionEngine extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/generators/gui_combustion.png");
   private TileEntityMachineCombustionEngine engine;
   private int setting = 0;
   private boolean isMouseLocked = false;

   public GUICombustionEngine(InventoryPlayer invPlayer, TileEntityMachineCombustionEngine tedf) {
      super(new ContainerCombustionEngine(invPlayer, tedf));
      this.engine = tedf;
      this.setting = this.engine.setting;
      this.xSize = 176;
      this.ySize = 203;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (!this.isMouseLocked) {
         this.drawElectricityInfo(this, x, y, this.guiLeft + 143, this.guiTop + 17, 16, 52, this.engine.getPower(), TileEntityMachineCombustionEngine.maxPower);
         this.engine.tank.renderTankInfo(this, x, y, this.guiLeft + 35, this.guiTop + 17, 16, 52);
      }

      if (this.isMouseLocked || this.guiLeft + 80 <= x && this.guiLeft + 80 + 34 > x && this.guiTop + 38 < y && this.guiTop + 38 + 8 >= y) {
         this.drawCreativeTabHoveringText(
            this.setting * 2 / 10.0 + "mB/t",
            MathHelper.clamp_int(x, this.guiLeft + 80, this.guiLeft + 114),
            MathHelper.clamp_int(y, this.guiTop + 38, this.guiTop + 46)
         );
      }

      if (this.engine.slots[2] != null && this.engine.slots[2].getItem() == ModItems.piston_set) {
         double power = 0.0;
         if (this.engine.tank.getTankType().hasTrait(FT_Combustible.class)) {
            FT_Combustible trait = this.engine.tank.getTankType().getTrait(FT_Combustible.class);
            int i = this.engine.slots[2].getItemDamage();
            ItemPistons.EnumPistonType piston = EnumUtil.grabEnumSafely(ItemPistons.EnumPistonType.class, i);
            power = this.setting * 0.2 * trait.getCombustionEnergy() / 1000.0 * piston.eff[trait.getGrade().ordinal()];
         }

         String c = EnumChatFormatting.YELLOW + "";
         this.drawCustomInfoStat(
            x,
            y,
            this.guiLeft + 79,
            this.guiTop + 50,
            35,
            14,
            x,
            y,
            new String[]{c + String.format(Locale.US, "%,d", (int)power) + " HE/t", c + String.format(Locale.US, "%,d", (int)(power * 20.0)) + " HE/s"}
         );
      }

      this.drawCustomInfoStat(x, y, this.guiLeft + 79, this.guiTop + 13, 35, 15, x, y, new String[]{"Ignition"});
      if (this.isMouseLocked) {
         int setting = (x - this.guiLeft - 81) * 30 / 32;
         setting = MathHelper.clamp_int(setting, 0, 30);
         if (this.setting != setting) {
            this.setting = setting;
            NBTTagCompound data = new NBTTagCompound();
            data.setInteger("setting", setting);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.engine.xCoord, this.engine.yCoord, this.engine.zCoord));
         }
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 89 <= x && this.guiLeft + 89 + 16 > x && this.guiTop + 13 < y && this.guiTop + 13 + 14 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("turnOn", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.engine.xCoord, this.engine.yCoord, this.engine.zCoord));
      }

      if (this.guiLeft + 79 <= x && this.guiLeft + 79 + 36 > x && this.guiTop + 38 < y && this.guiTop + 38 + 8 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         this.isMouseLocked = true;
      }
   }

   protected void mouseMovedOrUp(int x, int y, int i) {
      super.mouseMovedOrUp(x, y, i);
      if (this.isMouseLocked && (i == 0 || i == 1)) {
         this.isMouseLocked = false;
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.engine.slots[2] != null && this.engine.slots[2].getItem() == ModItems.piston_set) {
         int i = this.engine.slots[2].getItemDamage();
         this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 51, 176, 52 + i * 12, 25, 12);
      }

      this.drawTexturedModalRect(this.guiLeft + 79 + this.setting * 32 / 30, this.guiTop + 38, 192, 15, 4, 8);
      if (this.engine.isOn) {
         this.drawTexturedModalRect(this.guiLeft + 79, this.guiTop + 13, 192, 0, 35, 15);
      }

      int i = (int)(this.engine.power * 53L / TileEntityMachineCombustionEngine.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 143, this.guiTop + 69 - i, 176, 52 - i, 16, i);
      this.engine.tank.renderTank(this.guiLeft + 35, this.guiTop + 69, this.zLevel, 16, 52);
   }
}
