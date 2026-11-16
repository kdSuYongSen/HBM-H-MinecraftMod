package com.hbm.inventory.gui;

import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.ItemBobmazonPacket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIScreenBobmazon extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_bobmazon.png");
   protected int xSize = 217;
   protected int ySize = 229;
   protected int guiLeft;
   protected int guiTop;
   int currentPage = 0;
   List<GUIScreenBobmazon.Offer> offers = new ArrayList<>();
   List<GUIScreenBobmazon.FolderButton> buttons = new ArrayList<>();
   private final EntityPlayer player;

   public GUIScreenBobmazon(EntityPlayer player, List<GUIScreenBobmazon.Offer> offers) {
      this.player = player;
      this.offers = offers;
   }

   int getPageCount() {
      return (int)Math.ceil((this.offers.size() - 1) / 3);
   }

   public void updateScreen() {
      if (this.currentPage < 0) {
         this.currentPage = 0;
      }

      if (this.currentPage > this.getPageCount()) {
         this.currentPage = this.getPageCount();
      }

      if (this.player.getHeldItem() != null
         && this.player.getHeldItem().getItem() == ModItems.bobmazon_hidden
         && this.player.getDisplayName().equals("SolsticeUnlimitd")) {
         this.mc.thePlayer.closeScreen();
      }
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      this.updateButtons();
   }

   protected void updateButtons() {
      if (!this.buttons.isEmpty()) {
         this.buttons.clear();
      }

      for (int i = this.currentPage * 3; i < Math.min(this.currentPage * 3 + 3, this.offers.size()); i++) {
         this.buttons
            .add(
               new GUIScreenBobmazon.FolderButton(this.guiLeft + 34, this.guiTop + 35 + 54 * (int)Math.floor(i) - this.currentPage * 3 * 54, this.offers.get(i))
            );
      }

      if (this.currentPage != 0) {
         this.buttons.add(new GUIScreenBobmazon.FolderButton(this.guiLeft + 25 - 18, this.guiTop + 26 + 81, 1, "Previous"));
      }

      if (this.currentPage != this.getPageCount()) {
         this.buttons.add(new GUIScreenBobmazon.FolderButton(this.guiLeft + 25 + 108 + 18 + 41, this.guiTop + 26 + 81, 2, "Next"));
      }
   }

   protected void mouseClicked(int i, int j, int k) {
      try {
         for (GUIScreenBobmazon.FolderButton b : this.buttons) {
            if (b.isMouseOnButton(i, j)) {
               b.executeAction();
            }
         }
      } catch (Exception var6) {
         this.updateButtons();
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      this.fontRendererObj
         .drawString(
            I18n.format(this.currentPage + 1 + "/" + (this.getPageCount() + 1), new Object[0]),
            this.guiLeft
               + this.xSize / 2
               - this.fontRendererObj.getStringWidth(I18n.format(this.currentPage + 1 + "/" + (this.getPageCount() + 1), new Object[0])) / 2,
            this.guiTop + 205,
            4210752
         );

      for (GUIScreenBobmazon.FolderButton b : this.buttons) {
         if (b.isMouseOnButton(i, j)) {
            b.drawString(i, j);
         }
      }
   }

   protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

      for (GUIScreenBobmazon.FolderButton b : this.buttons) {
         b.drawButton(b.isMouseOnButton(i, j));
      }

      for (GUIScreenBobmazon.FolderButton b : this.buttons) {
         b.drawIcon(b.isMouseOnButton(i, j));
      }

      for (int d = this.currentPage * 3; d < Math.min(this.currentPage * 3 + 3, this.offers.size()); d++) {
         this.offers.get(d).drawRequirement(this, this.guiLeft + 34, this.guiTop + 53 + 54 * (int)Math.floor(d) - this.currentPage * 3 * 54);
      }
   }

   protected void keyTyped(char p_73869_1_, int p_73869_2_) {
      if (p_73869_2_ == 1 || p_73869_2_ == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   class FolderButton {
      int xPos;
      int yPos;
      int type;
      String info;
      GUIScreenBobmazon.Offer offer;

      public FolderButton(int x, int y, int t, String i) {
         this.xPos = x;
         this.yPos = y;
         this.type = t;
         this.info = i;
      }

      public FolderButton(int x, int y, GUIScreenBobmazon.Offer offer) {
         this.xPos = x;
         this.yPos = y;
         this.type = 0;
         this.offer = offer;
      }

      public void updateButton(int mouseX, int mouseY) {
      }

      public boolean isMouseOnButton(int mouseX, int mouseY) {
         return this.xPos <= mouseX && this.xPos + 18 > mouseX && this.yPos < mouseY && this.yPos + 18 >= mouseY;
      }

      public void drawButton(boolean b) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(GUIScreenBobmazon.texture);
         GUIScreenBobmazon.this.drawTexturedModalRect(this.xPos, this.yPos, b ? 235 : 217, this.type == 1 ? 18 : (this.type == 2 ? 36 : 0), 18, 18);
      }

      public void drawIcon(boolean b) {
         try {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(32826);
            if (this.offer != null) {
               RenderHelper.enableGUIStandardItemLighting();
               GUIScreenBobmazon.itemRender
                  .renderItemAndEffectIntoGUI(
                     GUIScreenBobmazon.this.fontRendererObj, GUIScreenBobmazon.this.mc.getTextureManager(), this.offer.offer, this.xPos + 1, this.yPos + 1
                  );
            }
         } catch (Exception var3) {
         }
      }

      public void drawString(int x, int y) {
         if (this.info != null && !this.info.isEmpty()) {
            GUIScreenBobmazon.this.func_146283_a(Arrays.asList(this.info), x, y);
         }
      }

      public void executeAction() {
         GUIScreenBobmazon.this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         if (this.type == 0) {
            PacketDispatcher.wrapper.sendToServer(new ItemBobmazonPacket(GUIScreenBobmazon.this.player, this.offer));
         } else if (this.type == 1) {
            if (GUIScreenBobmazon.this.currentPage > 0) {
               GUIScreenBobmazon.this.currentPage--;
            }

            GUIScreenBobmazon.this.updateButtons();
         } else if (this.type == 2) {
            if (GUIScreenBobmazon.this.currentPage < GUIScreenBobmazon.this.getPageCount()) {
               GUIScreenBobmazon.this.currentPage++;
            }

            GUIScreenBobmazon.this.updateButtons();
         }
      }
   }

   public static class Offer {
      public ItemStack offer;
      public GUIScreenBobmazon.Requirement requirement;
      public int cost;
      public int rating;
      public String comment;
      public String author;

      public Offer(ItemStack offer, GUIScreenBobmazon.Requirement requirement, int cost, int rating, String comment, String author) {
         this.offer = offer;
         this.requirement = requirement;
         this.cost = cost;
         this.rating = rating * 4 - 1;
         this.comment = comment;
         this.author = author;
      }

      public Offer(ItemStack offer, GUIScreenBobmazon.Requirement requirement, int cost) {
         this(offer, requirement, cost, 0);
      }

      public Offer(ItemStack offer, GUIScreenBobmazon.Requirement requirement, int cost, int rating) {
         this(offer, requirement, cost, rating, "No Ratings", "");
      }

      public void drawRequirement(GUIScreenBobmazon gui, int x, int y) {
         try {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderHelper.enableGUIStandardItemLighting();
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            Minecraft.getMinecraft().getTextureManager().bindTexture(GUIScreenBobmazon.texture);
            gui.drawTexturedModalRect(x + 19, y - 4, 217, 62, 39, 8);
            gui.drawTexturedModalRect(x + 19, y - 4, 217, 54, this.rating, 8);
            String count = "";
            if (this.offer.stackSize > 1) {
               count = " x" + this.offer.stackSize;
            }

            GL11.glPushMatrix();
            float scale = 0.5F;
            GL11.glScalef(scale, scale, scale);
            gui.fontRendererObj
               .drawString(I18n.format(this.offer.getDisplayName(), new Object[0]) + count, (int)((x + 20) / scale), (int)((y - 12) / scale), 4210752);
            GL11.glPopMatrix();
            String price = this.cost + " Cap";
            if (this.cost != 1) {
               price = price + "s";
            }

            gui.fontRendererObj.drawString(price, x + 62, y - 3, 4210752);
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            if (!this.author.isEmpty()) {
               gui.fontRendererObj.drawString("- " + this.author, (x + 20) * 2, (y + 18) * 2, 2236962);
            }

            gui.fontRendererObj.drawString(this.comment, (x + 20) * 2, (y + 8) * 2, 2236962);
            GL11.glPopMatrix();
            if (this.offer != null) {
               GL11.glEnable(2896);
               GUIScreenBobmazon.itemRender
                  .renderItemAndEffectIntoGUI(gui.fontRendererObj, gui.mc.getTextureManager(), this.requirement.achievement.theItemStack, x + 1, y + 1);
            }
         } catch (Exception var7) {
         }
      }
   }

   public static enum Requirement {
      NONE(AchievementList.openInventory),
      STEEL(MainRegistry.achBlastFurnace),
      ASSEMBLY(MainRegistry.achAssembly),
      CHEMICS(MainRegistry.achChemplant),
      OIL(MainRegistry.achDesh),
      NUCLEAR(MainRegistry.achTechnetium),
      HIDDEN(MainRegistry.bobHidden);

      public Achievement achievement;

      private Requirement(Achievement achievement) {
         this.achievement = achievement;
      }

      public boolean fullfills(EntityPlayerMP player) {
         return player.func_147099_x().hasAchievementUnlocked(this.achievement);
      }
   }
}
