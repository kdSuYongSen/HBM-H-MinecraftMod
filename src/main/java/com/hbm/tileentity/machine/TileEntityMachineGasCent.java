package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.inventory.container.ContainerMachineGasCent;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineGasCent;
import com.hbm.inventory.recipes.GasCentrifugeRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BufferUtil;
import com.hbm.util.InventoryUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineGasCent extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardReceiverMK2, IGUIProvider, IInfoProviderEC {
   public long power;
   public int progress;
   public boolean isProgressing;
   public static final int maxPower = 100000;
   public static final int processingSpeed = 150;
   public FluidTank tank;
   public TileEntityMachineGasCent.PseudoFluidTank inputTank;
   public TileEntityMachineGasCent.PseudoFluidTank outputTank;
   private int audioDuration = 0;
   private AudioWrapper audio;
   private static final int[] slots_io = new int[]{0, 1, 2, 3};
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineGasCent() {
      super(7);
      this.tank = new FluidTank(Fluids.UF6, 2000);
      this.inputTank = new TileEntityMachineGasCent.PseudoFluidTank(GasCentrifugeRecipes.PseudoFluidType.NUF6, 8000);
      this.outputTank = new TileEntityMachineGasCent.PseudoFluidTank(GasCentrifugeRecipes.PseudoFluidType.LEUF6, 8000);
   }

   @Override
   public String getName() {
      return "container.gasCentrifuge";
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i < 4;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slots_io;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.progress = nbt.getShort("progress");
      this.tank.readFromNBT(nbt, "tank");
      this.inputTank.readFromNBT(nbt, "inputTank");
      this.outputTank.readFromNBT(nbt, "outputTank");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setShort("progress", (short)this.progress);
      this.tank.writeToNBT(nbt, "tank");
      this.inputTank.writeToNBT(nbt, "inputTank");
      this.outputTank.writeToNBT(nbt, "outputTank");
   }

   public int getCentrifugeProgressScaled(int i) {
      return this.progress * i / this.getProcessingSpeed();
   }

   public long getPowerRemainingScaled(int i) {
      return this.power * i / 100000L;
   }

   private boolean canEnrich() {
      if (this.power > 0L
         && this.inputTank.getFill() >= this.inputTank.getTankType().getFluidConsumed()
         && this.outputTank.getFill() + this.inputTank.getTankType().getFluidProduced() <= this.outputTank.getMaxFill()) {
         ItemStack[] list = this.inputTank.getTankType().getOutput();
         if (this.inputTank.getTankType().getIfHighSpeed() && (this.slots[6] == null || this.slots[6].getItem() != ModItems.upgrade_gc_speed)) {
            return false;
         }

         if (list == null) {
            return false;
         }

         if (list.length < 1) {
            return false;
         }

         if (InventoryUtil.doesArrayHaveSpace(this.slots, 0, 3, list)) {
            return true;
         }
      }

      return false;
   }

   private void enrich() {
      ItemStack[] output = this.inputTank.getTankType().getOutput();
      this.progress = 0;
      this.inputTank.setFill(this.inputTank.getFill() - this.inputTank.getTankType().getFluidConsumed());
      this.outputTank.setFill(this.outputTank.getFill() + this.inputTank.getTankType().getFluidProduced());

      for (byte i = 0; i < output.length; i++) {
         InventoryUtil.tryAddItemToInventory(this.slots, 0, 3, output[i].copy());
      }
   }

   private void attemptConversion() {
      if (this.inputTank.getFill() < this.inputTank.getMaxFill() && this.tank.getFill() > 0) {
         int fill = Math.min(this.inputTank.getMaxFill() - this.inputTank.getFill(), this.tank.getFill());
         this.tank.setFill(this.tank.getFill() - fill);
         this.inputTank.setFill(this.inputTank.getFill() + fill);
      }
   }

   private boolean attemptTransfer(TileEntity te) {
      if (te instanceof TileEntityMachineGasCent) {
         TileEntityMachineGasCent cent = (TileEntityMachineGasCent)te;
         if (cent.tank.getTankType() == this.tank.getTankType()) {
            if (cent.inputTank.getTankType() != this.outputTank.getTankType() && this.outputTank.getTankType() != GasCentrifugeRecipes.PseudoFluidType.NONE) {
               cent.inputTank.setTankType(this.outputTank.getTankType());
               cent.outputTank.setTankType(this.outputTank.getTankType().getOutputType());
            }

            if (cent.inputTank.getFill() < cent.inputTank.getMaxFill() && this.outputTank.getFill() > 0) {
               int fill = Math.min(cent.inputTank.getMaxFill() - cent.inputTank.getFill(), this.outputTank.getFill());
               this.outputTank.setFill(this.outputTank.getFill() - fill);
               cent.inputTank.setFill(cent.inputTank.getFill() + fill);
            }

            return true;
         }
      }

      return false;
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 4, this.power, 100000L);
         this.setTankType(5);
         if (GasCentrifugeRecipes.fluidConversions.containsValue(this.inputTank.getTankType())) {
            this.attemptConversion();
         }

         if (!this.canEnrich()) {
            this.isProgressing = false;
            this.progress = 0;
         } else {
            this.isProgressing = true;
            this.progress++;
            if (this.slots[6] != null && this.slots[6].getItem() == ModItems.upgrade_gc_speed) {
               this.power -= 300L;
            } else {
               this.power -= 200L;
            }

            if (this.power < 0L) {
               this.power = 0L;
               this.progress = 0;
            }

            if (this.progress >= this.getProcessingSpeed()) {
               this.enrich();
            }
         }

         if (this.worldObj.getTotalWorldTime() % 10L == 0L) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
            TileEntity te = this.worldObj.getTileEntity(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ);
            if (!this.attemptTransfer(te) && this.inputTank.getTankType() == GasCentrifugeRecipes.PseudoFluidType.LEUF6) {
               ItemStack[] converted = new ItemStack[]{new ItemStack(ModItems.nugget_uranium_fuel, 6), new ItemStack(ModItems.fluorite)};
               if (this.outputTank.getFill() >= 600 && InventoryUtil.doesArrayHaveSpace(this.slots, 0, 3, converted)) {
                  this.outputTank.setFill(this.outputTank.getFill() - 600);

                  for (ItemStack stack : converted) {
                     InventoryUtil.tryAddItemToInventory(this.slots, 0, 3, stack);
                  }
               }
            }
         }

         this.networkPackNT(50);
      } else {
         if (this.isProgressing) {
            this.audioDuration += 2;
         } else {
            this.audioDuration -= 3;
         }

         this.audioDuration = MathHelper.clamp_int(this.audioDuration, 0, 60);
         if (this.audioDuration > 10 && MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 25.0) {
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.updateVolume(this.getVolume(1.0F));
            this.audio.updatePitch((this.audioDuration - 10) / 100.0F + 0.5F);
            this.audio.keepAlive();
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.centrifugeOperate", this.xCoord, this.yCoord, this.zCoord, 1.0F, 10.0F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.progress);
      buf.writeBoolean(this.isProgressing);
      buf.writeInt(this.inputTank.getFill());
      buf.writeInt(this.outputTank.getFill());
      BufferUtil.writeString(buf, this.inputTank.getTankType().name);
      BufferUtil.writeString(buf, this.outputTank.getTankType().name);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.progress = buf.readInt();
      this.isProgressing = buf.readBoolean();
      this.inputTank.setFill(buf.readInt());
      this.outputTank.setFill(buf.readInt());
      this.inputTank.setTankType(GasCentrifugeRecipes.PseudoFluidType.types.get(BufferUtil.readString(buf)));
      this.outputTank.setTankType(GasCentrifugeRecipes.PseudoFluidType.types.get(BufferUtil.readString(buf)));
      this.tank.deserialize(buf);
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   public int getProcessingSpeed() {
      return this.slots[6] != null && this.slots[6].getItem() == ModItems.upgrade_gc_speed ? 80 : 150;
   }

   public void setTankType(int in) {
      if (this.slots[in] != null && this.slots[in].getItem() instanceof IItemFluidIdentifier) {
         IItemFluidIdentifier id = (IItemFluidIdentifier)this.slots[in].getItem();
         FluidType newType = id.getType(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.slots[in]);
         if (this.tank.getTankType() != newType) {
            GasCentrifugeRecipes.PseudoFluidType pseudo = GasCentrifugeRecipes.fluidConversions.get(newType);
            if (pseudo != null) {
               this.inputTank.setTankType(pseudo);
               this.outputTank.setTankType(pseudo.getOutputType());
               this.tank.setTankType(newType);
            }
         }
      }
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 5, this.zCoord + 1);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineGasCent(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineGasCent(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.progress > 0);
      data.setInteger("progress", this.progress);
   }

   public class PseudoFluidTank {
      GasCentrifugeRecipes.PseudoFluidType type;
      int fluid;
      int maxFluid;

      public PseudoFluidTank(GasCentrifugeRecipes.PseudoFluidType type, int maxFluid) {
         this.type = type;
         this.maxFluid = maxFluid;
      }

      public void setFill(int i) {
         this.fluid = i;
      }

      public void setTankType(GasCentrifugeRecipes.PseudoFluidType type) {
         if (!this.type.equals(type)) {
            if (type == null) {
               this.type = GasCentrifugeRecipes.PseudoFluidType.NONE;
            } else {
               this.type = type;
            }

            this.setFill(0);
         }
      }

      public GasCentrifugeRecipes.PseudoFluidType getTankType() {
         return this.type;
      }

      public int getFill() {
         return this.fluid;
      }

      public int getMaxFill() {
         return this.maxFluid;
      }

      public void writeToNBT(NBTTagCompound nbt, String s) {
         nbt.setInteger(s, this.fluid);
         nbt.setInteger(s + "_max", this.maxFluid);
         nbt.setString(s + "_type", this.type.name);
      }

      public void readFromNBT(NBTTagCompound nbt, String s) {
         this.fluid = nbt.getInteger(s);
         int max = nbt.getInteger(s + "_max");
         if (max > 0) {
            this.maxFluid = nbt.getInteger(s + "_max");
         }

         this.type = GasCentrifugeRecipes.PseudoFluidType.types.get(nbt.getString(s + "_type"));
         if (this.type == null) {
            this.type = GasCentrifugeRecipes.PseudoFluidType.NONE;
         }
      }
   }
}
