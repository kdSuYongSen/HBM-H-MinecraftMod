package com.hbm.entity.train;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.blocks.rail.IRailNTM;
import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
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

public class TrainCargoTram extends EntityRailCarElectric implements IGUIProvider {
   public TrainCargoTram(World world) {
      super(world);
      this.setSize(5.0F, 2.0F);
   }

   @Override
   public double getPoweredAcceleration() {
      return 0.01;
   }

   @Override
   public double getPassivBrake() {
      return 0.95;
   }

   @Override
   public boolean shouldUseEngineBrake(EntityPlayer player) {
      return Math.abs(this.engineSpeed) < 0.1;
   }

   @Override
   public double getMaxPoweredSpeed() {
      return 0.5;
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

   @Override
   public Vec3 getRiderSeatPosition() {
      return Vec3.createVectorHelper(0.375, 2.375, 0.5);
   }

   public boolean shouldRiderSit() {
      return false;
   }

   public int getSizeInventory() {
      return 29;
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.getEntityName() : "container.trainTram";
   }

   @Override
   public double getCouplingDist(EntityRailCarBase.TrainCoupling coupling) {
      return coupling != null ? 2.75 : 0.0;
   }

   @Override
   public int getMaxPower() {
      return this.getPowerConsumption() * 100;
   }

   @Override
   public int getPowerConsumption() {
      return 10;
   }

   @Override
   public boolean hasChargeSlot() {
      return true;
   }

   @Override
   public int getChargeSlot() {
      return 28;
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
   public Vec3[] getPassengerSeats() {
      return new Vec3[]{Vec3.createVectorHelper(0.5, 1.75, -1.5), Vec3.createVectorHelper(-0.5, 1.75, -1.5)};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new TrainCargoTram.ContainerTrainCargoTram(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new TrainCargoTram.GUITrainCargoTram(player.inventory, this);
   }

   public static class ContainerTrainCargoTram extends Container {
      private TrainCargoTram train;

      public ContainerTrainCargoTram(InventoryPlayer invPlayer, TrainCargoTram train) {
         this.train = train;

         for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 7; j++) {
               this.addSlotToContainer(new Slot(train, i * 7 + j, 8 + j * 18, 18 + i * 18));
            }
         }

         this.addSlotToContainer(new Slot(train, 28, 152, 72));

         for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
               this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 122 + i * 18));
            }
         }

         for (int i = 0; i < 9; i++) {
            this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 180));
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
            } else if (stackCopy.getItem() instanceof IBatteryItem) {
               if (!this.mergeItemStack(stack, 28, 29, false)) {
                  return null;
               }
            } else if (!this.mergeItemStack(stack, 0, 28, false)) {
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
   public static class GUITrainCargoTram extends GuiInfoContainer {
      private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/vehicles/gui_cargo_tram.png");
      private TrainCargoTram train;

      public GUITrainCargoTram(InventoryPlayer invPlayer, TrainCargoTram train) {
         super(new TrainCargoTram.ContainerTrainCargoTram(invPlayer, train));
         this.train = train;
         this.xSize = 176;
         this.ySize = 204;
      }

      public void drawScreen(int x, int y, float interp) {
         super.drawScreen(x, y, interp);
         this.drawElectricityInfo(this, x, y, this.guiLeft + 152, this.guiTop + 18, 16, 52, this.train.getPower(), this.train.getMaxPower());
      }

      protected void drawGuiContainerForegroundLayer(int i, int j) {
         String name = this.train.hasCustomInventoryName() ? this.train.getInventoryName() : I18nUtil.format(this.train.getInventoryName());
         this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
         this.fontRendererObj.drawString(I18nUtil.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
      }

      protected void drawGuiContainerBackgroundLayer(float intero, int x, int y) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
         this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
         int i = this.train.getPower() * 53 / this.train.getMaxPower();
         this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 70 - i, 176, 52 - i, 16, i);
         if (this.train.getPower() > this.train.getPowerConsumption()) {
            this.drawTexturedModalRect(this.guiLeft + 156, this.guiTop + 4, 176, 52, 9, 12);
         }
      }
   }
}
