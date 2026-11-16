package com.hbm.inventory.gui;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIRBMKConsole extends GuiScreen {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_rbmk_console.png");
   private TileEntityRBMKConsole console;
   protected int guiLeft;
   protected int guiTop;
   protected int xSize;
   protected int ySize;
   private boolean[] selection = new boolean[225];
   private boolean az5Lid = true;
   private long lastPress = 0L;
   private GuiTextField field;

   public GUIRBMKConsole(InventoryPlayer invPlayer, TileEntityRBMKConsole tedf) {
      this.console = tedf;
      this.xSize = 244;
      this.ySize = 172;
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      this.field = new GuiTextField(this.fontRendererObj, this.guiLeft + 9, this.guiTop + 84, 35, 9);
      this.field.setTextColor(65280);
      this.field.setDisabledTextColour(32768);
      this.field.setEnableBackgroundDrawing(false);
      this.field.setMaxStringLength(3);
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      int bX = 86;
      int bY = 11;
      int size = 10;
      if (this.guiLeft + 86 <= mouseX && this.guiLeft + 86 + 150 > mouseX && this.guiTop + 11 < mouseY && this.guiTop + 11 + 10150 >= mouseY) {
         int index = (mouseX - bX - this.guiLeft) / size + (mouseY - bY - this.guiTop) / size * 15;
         if (index > 0 && index < this.console.columns.length) {
            TileEntityRBMKConsole.RBMKColumn col = this.console.columns[index];
            if (col != null) {
               List<String> list = new ArrayList<>();
               list.add(col.type.toString());
               list.addAll(col.getFancyStats());
               this.func_146283_a(list, mouseX, mouseY);
            }
         }
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 61, this.guiTop + 70, 10, 10, mouseX, mouseY, new String[]{"Select all control rods"});
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 72, this.guiTop + 70, 10, 10, mouseX, mouseY, new String[]{"Deselect all"});

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 2; j++) {
            int id = i * 2 + j + 1;
            this.drawCustomInfoStat(
               mouseX,
               mouseY,
               this.guiLeft + 6 + 40 * j,
               this.guiTop + 8 + 21 * i,
               18,
               18,
               mouseX,
               mouseY,
               new String[]{
                  EnumChatFormatting.YELLOW + I18nUtil.resolveKey("rbmk.console." + this.console.screens[id - 1].type.name().toLowerCase(Locale.US), id)
               }
            );
            this.drawCustomInfoStat(
               mouseX,
               mouseY,
               this.guiLeft + 24 + 40 * j,
               this.guiTop + 8 + 21 * i,
               18,
               18,
               mouseX,
               mouseY,
               new String[]{I18nUtil.resolveKey("rbmk.console.assign", id)}
            );
         }
      }

      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 6,
         this.guiTop + 70,
         10,
         10,
         mouseX,
         mouseY,
         new String[]{EnumChatFormatting.RED + "Left click: Select red group", EnumChatFormatting.RED + "Right click: Assign red group"}
      );
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 17,
         this.guiTop + 70,
         10,
         10,
         mouseX,
         mouseY,
         new String[]{EnumChatFormatting.YELLOW + "Left click: Select yellow group", EnumChatFormatting.YELLOW + "Right click: Assign yellow group"}
      );
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 28,
         this.guiTop + 70,
         10,
         10,
         mouseX,
         mouseY,
         new String[]{EnumChatFormatting.GREEN + "Left click: Select green group", EnumChatFormatting.GREEN + "Right click: Assign green group"}
      );
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 39,
         this.guiTop + 70,
         10,
         10,
         mouseX,
         mouseY,
         new String[]{EnumChatFormatting.BLUE + "Left click: Select blue group", EnumChatFormatting.BLUE + "Right click: Assign blue group"}
      );
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 50,
         this.guiTop + 70,
         10,
         10,
         mouseX,
         mouseY,
         new String[]{
            EnumChatFormatting.LIGHT_PURPLE + "Left click: Select purple group", EnumChatFormatting.LIGHT_PURPLE + "Right click: Assign purple group"
         }
      );
      this.drawCustomInfoStat(
         mouseX, mouseY, this.guiLeft + 70, this.guiTop + 82, 12, 12, mouseX, mouseY, new String[]{"Cycle steam channel compressor setting"}
      );
   }

   public void drawCustomInfoStat(int mouseX, int mouseY, int x, int y, int width, int height, int tPosX, int tPosY, String[] text) {
      if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
         this.func_146283_a(Arrays.asList(text), tPosX, tPosY);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int key) {
      super.mouseClicked(mouseX, mouseY, key);
      this.field.mouseClicked(mouseX, mouseY, key);
      int LEFT_CLICK = 0;
      int RIGTH_CLICK = 1;
      int bX = 86;
      int bY = 11;
      int size = 10;
      if (this.guiLeft + 86 <= mouseX && this.guiLeft + 86 + 150 > mouseX && this.guiTop + 11 < mouseY && this.guiTop + 11 + 150 >= mouseY) {
         int index = (mouseX - bX - this.guiLeft) / size + (mouseY - bY - this.guiTop) / size * 15;
         if (index >= 0 && index < this.selection.length && this.console.columns[index] != null) {
            this.selection[index] = !this.selection[index];
            this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.75F + (this.selection[index] ? 0.25F : 0.0F)));
            return;
         }
      }

      if (this.guiLeft + 72 <= mouseX && this.guiLeft + 72 + 10 > mouseX && this.guiTop + 70 < mouseY && this.guiTop + 70 + 10 >= mouseY) {
         this.selection = new boolean[225];
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F));
      } else if (this.guiLeft + 61 <= mouseX && this.guiLeft + 61 + 10 > mouseX && this.guiTop + 70 < mouseY && this.guiTop + 70 + 10 >= mouseY) {
         this.selection = new boolean[225];

         for (int j = 0; j < this.console.columns.length; j++) {
            if (this.console.columns[j] != null && this.console.columns[j].type == TileEntityRBMKConsole.ColumnType.CONTROL) {
               this.selection[j] = true;
            }
         }

         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.5F));
      } else {
         if (this.guiLeft + 70 <= mouseX && this.guiLeft + 70 + 12 > mouseX && this.guiTop + 82 < mouseY && this.guiTop + 82 + 12 >= mouseY) {
            NBTTagCompound control = new NBTTagCompound();
            control.setBoolean("compressor", true);
            List<Integer> ints = new ArrayList<>();

            for (int jx = 0; jx < this.console.columns.length; jx++) {
               if (this.console.columns[jx] != null && this.console.columns[jx].type == TileEntityRBMKConsole.ColumnType.BOILER && this.selection[jx]) {
                  ints.add(jx);
               }
            }

            int[] cols = new int[ints.size()];

            for (int i = 0; i < cols.length; i++) {
               cols[i] = ints.get(i);
            }

            control.setIntArray("cols", cols);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.console.xCoord, this.console.yCoord, this.console.zCoord));
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         }

         for (int k = 0; k < 5; k++) {
            if (this.guiLeft + 6 + k * 11 <= mouseX && this.guiLeft + 6 + k * 11 + 10 > mouseX && this.guiTop + 70 < mouseY && this.guiTop + 70 + 10 >= mouseY) {
               if (key == LEFT_CLICK) {
                  this.selection = new boolean[225];

                  for (int jxx = 0; jxx < this.console.columns.length; jxx++) {
                     if (this.console.columns[jxx] != null
                        && this.console.columns[jxx].type == TileEntityRBMKConsole.ColumnType.CONTROL
                        && this.console.columns[jxx].data.getShort("color") == k) {
                        this.selection[jxx] = true;
                     }
                  }
               }

               if (key == RIGTH_CLICK) {
                  NBTTagCompound control = new NBTTagCompound();
                  control.setByte("assignColor", (byte)k);
                  List<Integer> ints = new ArrayList<>();

                  for (int jxxx = 0; jxxx < this.console.columns.length; jxxx++) {
                     if (this.console.columns[jxxx] != null
                        && this.console.columns[jxxx].type == TileEntityRBMKConsole.ColumnType.CONTROL
                        && this.selection[jxxx]) {
                        ints.add(jxxx);
                     }
                  }

                  int[] cols = new int[ints.size()];

                  for (int i = 0; i < cols.length; i++) {
                     cols[i] = ints.get(i);
                  }

                  control.setIntArray("cols", cols);
                  PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.console.xCoord, this.console.yCoord, this.console.zCoord));
               }

               this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.8F + k * 0.1F));
               return;
            }
         }

         if (this.guiLeft + 30 <= mouseX && this.guiLeft + 30 + 28 > mouseX && this.guiTop + 138 < mouseY && this.guiTop + 138 + 28 >= mouseY) {
            if (this.az5Lid) {
               this.az5Lid = false;
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:block.rbmk_az5_cover"), 0.5F));
            } else if (this.lastPress + 3000L < System.currentTimeMillis()) {
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("hbm:block.shutdown"), 1.0F));
               this.lastPress = System.currentTimeMillis();
               NBTTagCompound control = new NBTTagCompound();
               control.setDouble("level", 0.0);

               for (int jxxxx = 0; jxxxx < this.console.columns.length; jxxxx++) {
                  if (this.console.columns[jxxxx] != null && this.console.columns[jxxxx].type == TileEntityRBMKConsole.ColumnType.CONTROL) {
                     control.setInteger("sel_" + jxxxx, jxxxx);
                  }
               }

               PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.console.xCoord, this.console.yCoord, this.console.zCoord));
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            }
         } else {
            if (this.guiLeft + 48 <= mouseX && this.guiLeft + 48 + 12 > mouseX && this.guiTop + 82 < mouseY && this.guiTop + 82 + 12 >= mouseY) {
               if (!NumberUtils.isNumber(this.field.getText())) {
                  return;
               }

               int jxxxxx = (int)MathHelper.clamp_double(Double.parseDouble(this.field.getText()), 0.0, 100.0);
               this.field.setText(jxxxxx + "");
               double level = jxxxxx * 0.01;
               NBTTagCompound control = new NBTTagCompound();
               control.setDouble("level", level);

               for (int var31 = 0; var31 < this.selection.length; var31++) {
                  if (this.selection[var31]) {
                     control.setInteger("sel_" + var31, var31);
                  }
               }

               PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.console.xCoord, this.console.yCoord, this.console.zCoord));
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            }

            for (int jxxxxx = 0; jxxxxx < 3; jxxxxx++) {
               for (int kx = 0; kx < 2; kx++) {
                  int id = jxxxxx * 2 + kx;
                  if (this.guiLeft + 6 + 40 * kx <= mouseX
                     && this.guiLeft + 6 + 40 * kx + 18 > mouseX
                     && this.guiTop + 8 + 21 * jxxxxx < mouseY
                     && this.guiTop + 8 + 21 * jxxxxx + 18 >= mouseY) {
                     NBTTagCompound control = new NBTTagCompound();
                     control.setByte("toggle", (byte)id);
                     PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.console.xCoord, this.console.yCoord, this.console.zCoord));
                     this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.5F));
                     return;
                  }

                  if (this.guiLeft + 24 + 40 * kx <= mouseX
                     && this.guiLeft + 24 + 40 * kx + 18 > mouseX
                     && this.guiTop + 8 + 21 * jxxxxx < mouseY
                     && this.guiTop + 8 + 21 * jxxxxx + 18 >= mouseY) {
                     NBTTagCompound control = new NBTTagCompound();
                     control.setByte("id", (byte)id);

                     for (int s = 0; s < this.selection.length; s++) {
                        if (this.selection[s]) {
                           control.setBoolean("s" + s, true);
                        }
                     }

                     PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, this.console.xCoord, this.console.yCoord, this.console.zCoord));
                     this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 0.75F));
                     return;
                  }
               }
            }
         }
      }
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int mX, int mY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.az5Lid) {
         this.drawTexturedModalRect(this.guiLeft + 30, this.guiTop + 138, 228, 172, 28, 28);
      }

      for (int j = 0; j < 3; j++) {
         for (int k = 0; k < 2; k++) {
            int id = j * 2 + k;
            this.drawTexturedModalRect(this.guiLeft + 6 + 40 * k, this.guiTop + 8 + 21 * j, this.console.screens[id].type.offset, 238, 18, 18);
         }
      }

      int bX = 86;
      int bY = 11;
      int size = 10;

      for (int i = 0; i < this.console.columns.length; i++) {
         TileEntityRBMKConsole.RBMKColumn col = this.console.columns[i];
         if (col != null) {
            int x = bX + size * (i % 15);
            int y = bY + size * (i / 15);
            int tX = col.type.offset;
            int tY = 172;
            this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y, tX, tY, size, size);
            int h = Math.min((int)Math.ceil((col.data.getDouble("heat") - 20.0) * 10.0 / col.data.getDouble("maxHeat")), 10);
            this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y + size - h, 0, 192 - h, 10, h);
            switch (col.type) {
               case ABSORBER:
               case BLANK:
               case MODERATOR:
               case REFLECTOR:
               case OUTGASSER:
               case BREEDER:
               default:
                  break;
               case CONTROL:
                  int color = col.data.getShort("color");
                  if (color > -1) {
                     this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y, color * size, 202, 10, 10);
                  }
               case CONTROL_AUTO:
                  int fr = 8 - (int)Math.ceil(col.data.getDouble("level") * 8.0);
                  this.drawTexturedModalRect(this.guiLeft + x + 4, this.guiTop + y + 1, 24, 183, 2, fr);
                  break;
               case FUEL:
               case FUEL_SIM:
                  if (col.data.hasKey("c_heat")) {
                     int fh = (int)Math.ceil((col.data.getDouble("c_heat") - 20.0) * 8.0 / col.data.getDouble("c_maxHeat"));
                     if (fh > 8) {
                        fh = 8;
                     }

                     this.drawTexturedModalRect(this.guiLeft + x + 1, this.guiTop + y + size - fh - 1, 11, 191 - fh, 2, fh);
                     int fe = (int)Math.ceil(col.data.getDouble("enrichment") * 8.0);
                     if (fe > 8) {
                        fe = 8;
                     }

                     this.drawTexturedModalRect(this.guiLeft + x + 4, this.guiTop + y + size - fe - 1, 14, 191 - fe, 2, fe);
                     int fx = (int)Math.ceil(col.data.getDouble("xenon") * 8.0 / 100.0);
                     if (fx > 8) {
                        fx = 8;
                     }

                     this.drawTexturedModalRect(this.guiLeft + x + 7, this.guiTop + y + size - fx - 1, 17, 191 - fx, 2, fx);
                  }
                  break;
               case BOILER:
                  int fw = (int)Math.ceil(col.data.getInteger("water") * 8 / col.data.getDouble("maxWater"));
                  this.drawTexturedModalRect(this.guiLeft + x + 1, this.guiTop + y + size - fw - 1, 41, 191 - fw, 3, fw);
                  int fs = (int)Math.ceil(col.data.getInteger("steam") * 8 / col.data.getDouble("maxSteam"));
                  this.drawTexturedModalRect(this.guiLeft + x + 6, this.guiTop + y + size - fs - 1, 46, 191 - fs, 3, fs);
                  if (col.data.getShort("type") == Fluids.STEAM.ordinal()) {
                     this.drawTexturedModalRect(this.guiLeft + x + 4, this.guiTop + y + 1, 44, 183, 2, 2);
                  }

                  if (col.data.getShort("type") == Fluids.HOTSTEAM.ordinal()) {
                     this.drawTexturedModalRect(this.guiLeft + x + 4, this.guiTop + y + 3, 44, 185, 2, 2);
                  }

                  if (col.data.getShort("type") == Fluids.SUPERHOTSTEAM.ordinal()) {
                     this.drawTexturedModalRect(this.guiLeft + x + 4, this.guiTop + y + 5, 44, 187, 2, 2);
                  }

                  if (col.data.getShort("type") == Fluids.ULTRAHOTSTEAM.ordinal()) {
                     this.drawTexturedModalRect(this.guiLeft + x + 4, this.guiTop + y + 7, 44, 189, 2, 2);
                  }
                  break;
               case HEATEX:
                  int cc = (int)Math.ceil(col.data.getInteger("water") * 8 / col.data.getDouble("maxWater"));
                  this.drawTexturedModalRect(this.guiLeft + x + 1, this.guiTop + y + size - cc - 1, 131, 191 - cc, 3, cc);
                  int hc = (int)Math.ceil(col.data.getInteger("steam") * 8 / col.data.getDouble("maxSteam"));
                  this.drawTexturedModalRect(this.guiLeft + x + 6, this.guiTop + y + size - hc - 1, 136, 191 - hc, 3, hc);
            }

            if (this.selection[i]) {
               this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y, 0, 192, 10, 10);
            }
         }
      }

      int highest = Integer.MIN_VALUE;
      int lowest = Integer.MAX_VALUE;

      for (int ix : this.console.fluxBuffer) {
         if (ix > highest) {
            highest = ix;
         }

         if (ix < lowest) {
            lowest = ix;
         }
      }

      GL11.glDisable(3553);
      GL11.glLineWidth(2.0F);
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(1);
      tess.setColorOpaque_I(65280);
      int range = highest - lowest;

      for (int ix = 0; ix < this.console.fluxBuffer.length - 1; ix++) {
         for (int j = 0; j < 2; j++) {
            int k = ix + j;
            int flux = this.console.fluxBuffer[k];
            double x = this.guiLeft + 7 + k * 74.0 / this.console.fluxBuffer.length;
            double y = this.guiTop + 127 - (flux - lowest) * 24.0 / Math.max(range, 1);
            tess.addVertex(x, y, this.zLevel + 10.0F);
         }
      }

      tess.draw();
      GL11.glEnable(3553);
      GL11.glPushMatrix();
      double scale = 0.5;
      GL11.glScaled(scale, scale, 1.0);
      this.fontRendererObj.drawString(highest + "", (int)((this.guiLeft + 8) / scale), (int)((this.guiTop + 98) / scale), 65280);
      this.fontRendererObj
         .drawString(
            highest + "",
            (int)((this.guiLeft + 80 - this.fontRendererObj.getStringWidth(highest + "") * scale) / scale),
            (int)((this.guiTop + 98) / scale),
            65280
         );
      this.fontRendererObj
         .drawString(lowest + "", (int)((this.guiLeft + 8) / scale), (int)((this.guiTop + 133 - this.fontRendererObj.FONT_HEIGHT * scale) / scale), 65280);
      this.fontRendererObj
         .drawString(
            lowest + "",
            (int)((this.guiLeft + 80 - this.fontRendererObj.getStringWidth(lowest + "") * scale) / scale),
            (int)((this.guiTop + 133 - this.fontRendererObj.FONT_HEIGHT * scale) / scale),
            65280
         );
      GL11.glPopMatrix();
      this.field.drawTextBox();
   }

   protected void keyTyped(char c, int i) {
      if (!this.field.textboxKeyTyped(c, i)) {
         if (i != 1 && i != this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            super.keyTyped(c, i);
         } else {
            this.mc.thePlayer.closeScreen();
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }
}
