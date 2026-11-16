package com.hbm.entity.train;

import com.hbm.blocks.rail.IRailNTM;
import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class TrainCargoTramTrailer extends EntityRailCarCargo implements IGUIProvider {
   public TrainCargoTramTrailer(World world) {
      super(world);
      this.setSize(5.0F, 2.0F);
   }

   @Override
   public double getMaxRailSpeed() {
      return 1.0;
   }

   @Override
   public IRailNTM.TrackGauge getGauge() {
      return IRailNTM.TrackGauge.STANDARD;
   }

   @Override
   public double getLengthSpan() {
      return 1.5;
   }

   @Override
   public double getCollisionSpan() {
      return 2.5;
   }

   public int getSizeInventory() {
      return 45;
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.getEntityName() : "container.trainTramTrailer";
   }

   @Override
   public double getCouplingDist(EntityRailCarBase.TrainCoupling coupling) {
      return coupling != null ? 2.75 : 0.0;
   }

   @Override
   public double getCurrentSpeed() {
      return 0.0;
   }

   @Override
   public EntityRailCarBase.DummyConfig[] getDummies() {
      return new EntityRailCarBase.DummyConfig[]{
         new EntityRailCarBase.DummyConfig(2.0F, 1.0F, Vec3.createVectorHelper(0.0, 0.0, 1.5)),
         new EntityRailCarBase.DummyConfig(2.0F, 1.0F, Vec3.createVectorHelper(0.0, 0.0, 0.0)),
         new EntityRailCarBase.DummyConfig(2.0F, 1.0F, Vec3.createVectorHelper(0.0, 0.0, -1.5))
      };
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (!this.worldObj.isRemote && !this.isDead) {
         this.setDead();
      }

      return true;
   }

   @Override
   public boolean interactFirst(EntityPlayer player) {
      if (super.interactFirst(player)) {
         return false;
      } else {
         if (!this.worldObj.isRemote) {
            FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, this.worldObj, this.getEntityId(), 0, 0);
         }

         return true;
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new TrainCargoTramTrailer.ContainerTrainCargoTramTrailer(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new TrainCargoTramTrailer.GUITrainCargoTramTrailer(player.inventory, this);
   }

   public static class ContainerTrainCargoTramTrailer extends Container {
      private TrainCargoTramTrailer train;

      public ContainerTrainCargoTramTrailer(InventoryPlayer invPlayer, TrainCargoTramTrailer train) {
         this.train = train;

         for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 9; j++) {
               this.addSlotToContainer(new Slot(train, i * 9 + j, 8 + j * 18, 18 + i * 18));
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

      public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
         ItemStack stackCopy = null;
         Slot slot = (Slot)this.inventorySlots.get(slotIndex);
         if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            stackCopy = stack.copy();
            if (slotIndex < this.train.getSizeInventory()) {
               if (!this.mergeItemStack(stack, this.train.getSizeInventory(), this.inventorySlots.size(), true)) {
                  return null;
               }
            } else if (!this.mergeItemStack(stack, 0, 45, false)) {
               return null;
            }

            if (stack.stackSize == 0) {
               slot.putStack((ItemStack)null);
            } else {
               slot.onSlotChanged();
            }
         }

         return stackCopy;
      }

      public boolean canInteractWith(EntityPlayer player) {
         return this.train.isUseableByPlayer(player);
      }
   }

   @SideOnly(Side.CLIENT)
   public static class GUITrainCargoTramTrailer extends GuiInfoContainer {
      private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/vehicles/gui_cargo_tram_trailer.png");
      private TrainCargoTramTrailer train;

      public GUITrainCargoTramTrailer(InventoryPlayer invPlayer, TrainCargoTramTrailer train) {
         super(new TrainCargoTramTrailer.ContainerTrainCargoTramTrailer(invPlayer, train));
         this.train = train;
         this.xSize = 176;
         this.ySize = 222;
      }

      protected void drawGuiContainerForegroundLayer(int i, int j) {
         String name = this.train.hasCustomInventoryName() ? this.train.getInventoryName() : I18n.format(this.train.getInventoryName(), new Object[0]);
         this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
         this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      }

      protected void drawGuiContainerBackgroundLayer(float intero, int x, int y) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
         this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      }
   }
}
