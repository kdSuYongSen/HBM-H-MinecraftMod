package com.hbm.blocks.test;

import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class TestEventTester extends BlockContainer {
   public static final int SLOT_CLICK_ID_REFRESH = -666;

   public TestEventTester(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World worlb, int mettaton) {
      return new TestEventTester.TileEntityTestStorage();
   }

   public boolean onBlockActivated(World worlb, int x, int y, int z, EntityPlayer playor, int side, float hitX, float hitY, float hitZ) {
      if (!worlb.isRemote) {
         FMLNetworkHandler.openGui(playor, MainRegistry.instance, 0, worlb, x, y, z);
      }

      return true;
   }

   public static class ContainerTestStorage extends Container {
      protected TestEventTester.TileEntityTestStorage tile;

      public ContainerTestStorage(InventoryPlayer invPlayer, TestEventTester.TileEntityTestStorage tile) {
         this.tile = tile;
         this.setupWithScroll(tile, invPlayer, 0);
      }

      public ItemStack slotClick(int slotIndex, int button, int mode, EntityPlayer player) {
         if (slotIndex == -666) {
            this.setupWithScroll(this.tile, player.inventory, mode);
            return null;
         } else {
            return super.slotClick(slotIndex, button, mode, player);
         }
      }

      public void setupWithScroll(TestEventTester.TileEntityTestStorage tile, InventoryPlayer invPlayer, int rowOffset) {
         this.inventorySlots.clear();
         this.inventoryItemStacks.clear();

         for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 8; col++) {
               int index = col + (row + rowOffset) * 8;
               if (index < tile.slots.length) {
                  this.addSlotToContainer(new Slot(tile, index, 8 + col * 18, 18 + row * 18));
               }
            }
         }

         for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
               this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 140 + i * 18));
            }
         }

         for (int i = 0; i < 9; i++) {
            this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 198));
         }
      }

      public ItemStack transferStackInSlot(EntityPlayer player, int index) {
         return null;
      }

      public boolean canInteractWith(EntityPlayer player) {
         return this.tile.isUseableByPlayer(player);
      }
   }

   public static class GUITestStorage extends GuiContainer {
      public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/gui_test_storage.png");
      protected int scrollIndex = 0;
      protected static final int scrollBounds = 43;
      protected boolean wasClicking = false;
      protected boolean draggingScroll = false;

      public GUITestStorage(InventoryPlayer invPlayer, TestEventTester.TileEntityTestStorage tile) {
         super(new TestEventTester.ContainerTestStorage(invPlayer, tile));
         this.xSize = 176;
         this.ySize = 222;
      }

      public void drawScreen(int x, int y, float interp) {
         boolean isClicking = Mouse.isButtonDown(0);
         if (!isClicking) {
            this.draggingScroll = false;
         }

         if (!this.wasClicking && isClicking && this.guiLeft + 153 <= x && this.guiLeft + 153 + 14 > x && this.guiTop + 17 < y && this.guiTop + 17 + 108 >= y) {
            this.draggingScroll = true;
         }

         if (this.draggingScroll) {
            int range = 92;
            int sY = MathHelper.clamp_int(y - this.guiTop - 25, 0, 92);
            double scrollFrac = (double)sY / range;
            int row = (int)(43.0 * scrollFrac);
            this.setScroll(row);
         }

         this.wasClicking = isClicking;
         super.drawScreen(x, y, interp);
      }

      protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
         this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
         this.drawTexturedModalRect(this.guiLeft + this.getScrollBarXPos(), this.guiTop + this.getScrollBarYPos(), this.draggingScroll ? 188 : 176, 0, 12, 15);
      }

      public void handleMouseInput() {
         super.handleMouseInput();
         int scrollDir = Mouse.getEventDWheel();
         if (scrollDir != 0) {
            if (scrollDir > 0) {
               scrollDir = 1;
            }

            if (scrollDir < 0) {
               scrollDir = -1;
            }

            this.setScroll(this.getScroll() - scrollDir);
         }
      }

      public int getScrollBarXPos() {
         return 154;
      }

      public int getScrollBarYPos() {
         int scrollArea = 91;
         double scrollProgress = this.scrollIndex / 43.0;
         return 18 + (int)(scrollProgress * scrollArea);
      }

      public int getScroll() {
         return MathHelper.clamp_int(this.scrollIndex, 0, 43);
      }

      public void setScroll(int scroll) {
         int prevScroll = this.getScroll();
         this.scrollIndex = MathHelper.clamp_int(scroll, 0, 43);
         if (prevScroll != this.scrollIndex) {
            this.refreshContainer();
         }
      }

      public void refreshContainer() {
         this.mc.playerController.windowClick(this.inventorySlots.windowId, -666, 0, this.scrollIndex, this.mc.thePlayer);
      }
   }

   public static class TileEntityTestStorage extends TileEntityMachineBase implements IGUIProvider {
      public TileEntityTestStorage() {
         super(400);
      }

      @Override
      public String getName() {
         return "Balls";
      }

      @Override
      public void updateEntity() {
      }

      @Override
      public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
         return new TestEventTester.ContainerTestStorage(player.inventory, this);
      }

      @Override
      public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
         return new TestEventTester.GUITestStorage(player.inventory, this);
      }
   }
}
