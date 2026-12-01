// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIMachineStardar.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.trait.CBT_War;
import com.hbm.hashup.space.inventory.container.ContainerStardar;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineStardar;
import com.hbm.util.Clock;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class GUIMachineStardar extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/machine/gui_stardar.png");
   private static final ResourceLocation nightTexture = new ResourceLocation("hbmhashup", "textures/misc/space/night.png");
   private TileEntityMachineStardar star;
   private CelestialBody currentBody;
   private int mX;
   private int mY;
   private int lX;
   private int lY;
   private int sX;
   private int sY;
   private boolean dragging = false;
   private float starX = 0.0F;
   private float starY = 0.0F;
   private float velocityX = 0.0F;
   private float velocityY = 0.0F;
   private List<GUIMachineStardar.POI> pList = new ArrayList<>();
   Random rnd = new Random();
   private final DynamicTexture groundTexture;
   private final ResourceLocation groundMap;
   private final int[] groundColors;

   public void init() {
      this.currentBody = CelestialBody.getBody(this.star.getWorldObj());
      boolean inOrbit = CelestialBody.inOrbit(this.star.getWorldObj());

      for (CelestialBody landable : CelestialBody.getLandableBodies()) {
         if (landable != this.currentBody || inOrbit) {
            int posX = this.rnd.nextInt(400) - 200;
            int posY = this.rnd.nextInt(400) - 200;
            this.pList.add(new GUIMachineStardar.POI(posX, posY, landable));
         }
      }
   }

   public GUIMachineStardar(InventoryPlayer iplayer, TileEntityMachineStardar restard) {
      super(new ContainerStardar(iplayer, restard));
      this.star = restard;
      this.xSize = 176;
      this.ySize = 256;
      this.init();
      this.groundTexture = new DynamicTexture(256, 256);
      this.groundMap = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("groundMap", this.groundTexture);
      this.groundColors = this.groundTexture.getTextureData();
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 129, this.guiTop + 124, 18, 18, mouseX, mouseY, new String[]{"Toggle radar mode"});
      this.drawCustomInfoStat(
         mouseX, mouseY, this.guiLeft + 129, this.guiTop + 143, 18, 18, mouseX, mouseY, new String[]{"Program new orbital station into drive"}
      );
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 149, this.guiTop + 143, 18, 18, mouseX, mouseY, new String[]{"Program current body into drive"});
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.pushScissor(9, 9, 158, 108);
      if (!Mouse.isButtonDown(0)) {
         this.velocityX = (float)(this.velocityX * 0.85);
         this.velocityY = (float)(this.velocityY * 0.85);
         this.starX = this.starX + this.velocityX;
         this.starY = this.starY + this.velocityY;
         this.starX = MathHelper.clamp_float(this.starX, -98.0F, 256.0F);
         this.starY = MathHelper.clamp_float(this.starY, -148.0F, 256.0F);
      }

      if (!this.star.radarMode) {
         if (Keyboard.isKeyDown(200)) {
            this.starY++;
         }

         if (Keyboard.isKeyDown(208)) {
            this.starY--;
         }

         if (Keyboard.isKeyDown(203)) {
            this.starX++;
         }

         if (Keyboard.isKeyDown(205)) {
            this.starX--;
         }

         if (this.star.heightmap == null) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(nightTexture);
            this.drawTexturedModalRect(this.guiLeft, this.guiTop, (int)this.starX * -1, (int)this.starY * -1, 256, 256);
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);

            for (GUIMachineStardar.POI peepee : this.pList) {
               int px = (int)(this.guiLeft + this.starX + peepee.offsetX);
               int py = (int)(this.guiTop + this.starY + peepee.offsetY);
               this.drawTexturedModalRect(px, py, this.xSize + peepee.body.getProcessingLevel(this.currentBody) * 8, 0, 8, 8);
            }
         } else {
            if (this.star.updateHeightmap) {
               for (int i = 0; i < this.star.heightmap.length; i++) {
                  int h = this.star.heightmap[i] % 16 * 16;
                  int r = 0;
                  int b = 0;
                  int a = 255;
                  this.groundColors[i] = a << 24 | r << 16 | h << 8 | b;
               }

               this.groundTexture.updateDynamicTexture();
               this.star.updateHeightmap = false;
            }

            this.mc.getTextureManager().bindTexture(this.groundMap);
            func_146110_a(this.guiLeft, this.guiTop, (int)this.starX * -1 - 256 - 9, (int)this.starY * -1 - 256 - 9, 256, 256, 512.0F, 512.0F);
         }
      } else {
         Minecraft.getMinecraft().getTextureManager().bindTexture(nightTexture);
         this.drawTexturedModalRect(this.guiLeft, this.guiTop, (int)this.starX * -1, (int)this.starY * -1, 256, 256);
         if (CelestialBody.getBody(this.star.getWorldObj()).hasTrait(CBT_War.class)) {
            CBT_War wardat = CelestialBody.getTrait(this.star.getWorldObj(), CBT_War.class);

            for (int i = 0; i < wardat.getProjectiles().size(); i++) {
               CBT_War.Projectile projectile = wardat.getProjectiles().get(i);
               int projvel = (int)projectile.getTravel();
               Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
               float randomAngle = projectile.GUIangle;
               float offsetX = (float)Math.cos(Math.toRadians(randomAngle)) * projvel;
               float offsetY = (float)Math.sin(Math.toRadians(randomAngle)) * projvel;
               Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
               if (Clock.get_ms() % 300L < 120L) {
                  this.drawTexturedModalRect(
                     (int)(this.guiLeft + this.starX + offsetX + 85.0F), (int)(this.guiTop + this.starY + offsetY + 60.0F), this.xSize + 44, 0, 8, 8
                  );
               }
            }
         }

         for (Entry<Integer, Satellite> entry : SpaceSatelliteSavedData.getClientSats().entrySet()) {
            float radius = 20 + entry.getKey() / 1000;
            float initialAngle = entry.getKey() / 1000 * 10.0F;
            double currentTime = Clock.get_ms();
            double angle = (currentTime / radius % 360.0 + initialAngle) % 360.0;
            float offsetX = (float)Math.cos(Math.toRadians(angle)) * radius;
            float offsetY = (float)Math.sin(Math.toRadians(angle)) * radius;
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            this.drawTexturedModalRect(
               (int)(this.guiLeft + this.starX + offsetX + 85.0F), (int)(this.guiTop + this.starY + offsetY + 60.0F), this.xSize + 8, 0, 8, 8
            );
         }

         GL11.glPushMatrix();
         Minecraft.getMinecraft().getTextureManager().bindTexture(CelestialBody.getBody(this.star.getWorldObj()).texture);
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawingQuads();
         int offsetX = 85;
         int offsetY = 60;
         tessellator.addVertexWithUV(this.guiLeft + this.starX + offsetX - 5.0F, this.guiTop + this.starY + offsetY + 11.0F, 0.0, 0.0, 1.0);
         tessellator.addVertexWithUV(this.guiLeft + this.starX + offsetX + 11.0F, this.guiTop + this.starY + offsetY + 11.0F, 0.0, 1.0, 1.0);
         tessellator.addVertexWithUV(this.guiLeft + this.starX + offsetX + 11.0F, this.guiTop + this.starY + offsetY - 5.0F, 0.0, 1.0, 0.0);
         tessellator.addVertexWithUV(this.guiLeft + this.starX + offsetX - 5.0F, this.guiTop + this.starY + offsetY - 5.0F, 0.0, 0.0, 0.0);
         tessellator.draw();
         GL11.glPopMatrix();
      }

      this.popScissor();
   }

   protected void drawGuiContainerForegroundLayer(int mx, int my) {
      ItemStack slotStack = this.inventorySlots.getSlot(0).getStack();
      if (!this.star.radarMode) {
         if (this.checkClick(mx, my, 9, 9, 158, 108)) {
            if (this.star.heightmap == null) {
               for (GUIMachineStardar.POI poi : this.pList) {
                  int px = (int)(this.starX + poi.offsetX);
                  int py = (int)(this.starY + poi.offsetY);
                  this.drawCustomInfoStat(
                     mx - this.guiLeft,
                     my - this.guiTop,
                     px - 2,
                     py - 2,
                     12,
                     12,
                     px + 8,
                     py + 10,
                     new String[]{I18nUtil.resolveKey("body." + poi.body.name), "Processing Tier: " + poi.body.getProcessingLevel(this.currentBody)}
                  );
               }
            } else {
               this.pushScissor(9, 9, 158, 108);
               Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
               int hx = (mx - (int)this.starX - this.guiLeft - 9 + 256) / 2;
               int hz = (my - (int)this.starY - this.guiTop - 9 + 256) / 2;
               String info = this.landingInfo(hx, hz);
               int altitude = this.altitude(hx, hz);
               boolean canLand = info == null;
               int sx = mx - (mx + (int)this.starX) % 2;
               int sy = my - (my + (int)this.starY) % 2;
               this.drawTexturedModalRect(sx - 6 - this.guiLeft, sy - 6 - this.guiTop, this.xSize + (canLand ? 14 : 0), 28, 14, 14);
               this.popScissor();
               this.fontRendererObj.drawString(canLand ? "Valid location" : info, 10, 128, canLand ? '\uff00' : 16711680);
               if (altitude > 0) {
                  this.fontRendererObj.drawString("Target altitude: " + altitude, 10, 148, 65280);
               }
            }
         } else if (this.star.heightmap != null) {
            this.fontRendererObj.drawString("Select landing zone", 10, 128, 65280);
         }

         if (this.star.heightmap == null) {
            if (slotStack == null) {
               this.fontRendererObj.drawString("Insert drive", 10, 128, 65280);
            } else if (slotStack.getItem() == SpaceMiscItems.full_drive) {
               if (ItemVOTVdrive.getDestination(slotStack).body == SolarSystem.Body.ORBIT) {
                  this.fontRendererObj.drawString("Orbital station ready", 10, 128, 65280);
               } else {
                  this.fontRendererObj.drawString("Loading heightmap...", 10, 128, 65280);
                  this.fontRendererObj.drawString("Please wait", 10, 148, 65280);
               }
            } else if (slotStack.getItem() == SpaceMiscItems.hard_drive) {
               this.fontRendererObj.drawString("Select body", 10, 128, 65280);
               this.fontRendererObj.drawString("Drag map to pan", 10, 148, 65280);
            }
         }
      }
   }

   private String landingInfo(int x, int z) {
      if (this.star.heightmap == null) {
         return "No heightmap";
      } else if (x >= 3 && x <= 252 && z >= 3 && z <= 252) {
         for (int ox = x - 2; ox <= x + 2; ox++) {
            for (int oz = z - 2; oz <= z + 2; oz++) {
               if (this.star.heightmap[256 * oz + ox] != this.star.heightmap[256 * z + x]) {
                  return "Area not flat";
               }
            }
         }

         return null;
      } else {
         return "Outside bounds";
      }
   }

   private int altitude(int x, int z) {
      if (this.star.heightmap == null) {
         return -1;
      } else {
         return x >= 0 && x <= 255 && z >= 0 && z <= 255 ? this.star.heightmap[256 * z + x] : -1;
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int button = Mouse.getEventButton();
      if (this.starX > 256.0F) {
         this.velocityX = 0.0F;
         this.starX = 256.0F;
      }

      if (this.starX < -98.0F) {
         this.velocityX = 0.0F;
         this.starX = -98.0F;
      }

      if (this.starY < -148.0F) {
         this.velocityY = 0.0F;
         this.starY = -148.0F;
      }

      if (this.starY > 256.0F) {
         this.velocityY = 0.0F;
         this.starY = 256.0F;
      }

      if (this.dragging && button == 0 && !Mouse.getEventButtonState()) {
         this.velocityX = (this.mX - this.lX) * 0.8F;
         this.velocityY = (this.mY - this.lY) * 0.8F;
         this.dragging = false;
      }
   }

   protected void mouseClickMove(int x, int y, int p_146273_3_, long p_146273_4_) {
      super.mouseClickMove(x, y, p_146273_3_, p_146273_4_);
      if (this.dragging) {
         int deltaX = x - this.mX;
         int deltaY = y - this.mY;
         this.starX += deltaX;
         this.starY += deltaY;
         this.lX = this.mX;
         this.lY = this.mY;
         this.mX = x;
         this.mY = y;
      }
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.checkClick(x, y, 9, 9, 158, 108)) {
         this.dragging = true;
         this.sX = this.mX = this.lX = x;
         this.sY = this.mY = this.lY = y;
      } else {
         this.dragging = false;
      }

      if (this.checkClick(x, y, 129, 143, 18, 18)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setInteger("pid", SpaceConfig.orbitDimension);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.star.xCoord, this.star.yCoord, this.star.zCoord));
      }

      if (this.checkClick(x, y, 129, 123, 18, 18)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("radarmode", true);
         if (this.star.radarMode) {
            data.setBoolean("radarmode", false);
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.star.xCoord, this.star.yCoord, this.star.zCoord));
      }

      if (this.checkClick(x, y, 149, 143, 18, 18)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setInteger("pid", this.star.getWorldObj().provider.dimensionId);
         data.setInteger("ix", this.star.xCoord);
         data.setInteger("iz", this.star.zCoord);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.star.xCoord, this.star.yCoord, this.star.zCoord));
      }
   }

   protected void mouseMovedOrUp(int x, int y, int which) {
      super.mouseMovedOrUp(x, y, which);
      if (which != -1 && which != 1) {
         if (Math.abs(this.sX - x) <= 2 && Math.abs(this.sY - y) <= 2) {
            if (this.checkClick(x, y, 9, 9, 158, 108)) {
               if (this.star.heightmap == null) {
                  for (GUIMachineStardar.POI poi : this.pList) {
                     int poiX = (int)(this.starX + poi.offsetX);
                     int poiY = (int)(this.starY + poi.offsetY);
                     if (this.checkClick(x, y, poiX - 2, poiY - 2, 12, 12)) {
                        this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
                        NBTTagCompound data = new NBTTagCompound();
                        data.setInteger("pid", poi.body.dimensionId);
                        PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.star.xCoord, this.star.yCoord, this.star.zCoord));
                        break;
                     }
                  }
               } else {
                  int hx = (x - (int)this.starX - this.guiLeft - 9 + 256) / 2;
                  int hz = (y - (int)this.starY - this.guiTop - 9 + 256) / 2;
                  boolean canLand = this.landingInfo(hx, hz) == null;
                  if (canLand) {
                     this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
                     NBTTagCompound data = new NBTTagCompound();
                     data.setInteger("px", hx);
                     data.setInteger("pz", hz);
                     PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.star.xCoord, this.star.yCoord, this.star.zCoord));
                  }
               }
            }
         }
      }
   }

   public static class POI {
      int offsetX;
      int offsetY;
      CelestialBody body;

      public POI(int offsetX, int offsetY, CelestialBody body) {
         this.offsetX = offsetX;
         this.offsetY = offsetY;
         this.body = body;
      }
   }

    public void pushScissor(int x, int y, int width, int height) {
        net.minecraft.client.gui.ScaledResolution res =
            new net.minecraft.client.gui.ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        int scale = res.getScaleFactor();
        org.lwjgl.opengl.GL11.glEnable(3089);
        org.lwjgl.opengl.GL11.glScissor((this.guiLeft + x) * scale, (this.guiTop + this.ySize - y - height) * scale, width * scale, height * scale);
    }

    public void popScissor() {
        org.lwjgl.opengl.GL11.glDisable(3089);
    }

}
