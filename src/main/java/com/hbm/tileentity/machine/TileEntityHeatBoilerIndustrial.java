package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IHeatSource;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.TomSaveData;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;

public class TileEntityHeatBoilerIndustrial
   extends TileEntityLoadedBase
   implements IBufPacketReceiver,
   IFluidStandardTransceiverMK2,
   IConfigurableMachine,
   IFluidCopiable,
   IRORValueProvider {
   public int heat;
   public FluidTank[] tanks;
   public boolean isOn;
   private AudioWrapper audio;
   private int audioTime;
   public static int maxHeat = 12800000;
   public static double diffusion = 0.1;
   ByteBuf buf;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityHeatBoilerIndustrial() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.WATER, 64000);
      this.tanks[1] = new FluidTank(Fluids.STEAM, 6400000);
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         if (this.buf != null) {
            this.buf.release();
         }

         this.buf = Unpooled.buffer();
         this.setupTanks();
         this.tryPullHeat();
         int lastHeat = this.heat;
         int light = this.worldObj.getSavedLightValue(EnumSkyBlock.Sky, this.xCoord, this.yCoord, this.zCoord);
         if (light > 7 && TomSaveData.forWorld(this.worldObj).fire > 1.0E-5) {
            this.heat = (int)(this.heat + (maxHeat - this.heat) * 5.0E-6);
         }

         this.buf.writeInt(lastHeat);
         this.tanks[0].serialize(this.buf);
         this.isOn = false;
         this.tryConvert();
         this.tanks[1].serialize(this.buf);
         this.buf.writeBoolean(this.isOn);
         this.buf.writeBoolean(this.muffled);
         this.networkPackNT(25);
      } else {
         if (this.isOn) {
            this.audioTime = 20;
         }

         if (this.audioTime > 0) {
            this.audioTime--;
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.updateVolume(this.getVolume(1.0F));
            this.audio.keepAlive();
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.boiler", this.xCoord, this.yCoord, this.zCoord, 0.125F, 10.0F, 1.0F, 20);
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
      buf.writeBytes(this.buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.heat = buf.readInt();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.isOn = buf.readBoolean();
      this.muffled = buf.readBoolean();
   }

   protected void tryPullHeat() {
      TileEntity con = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
      if (con instanceof IHeatSource) {
         IHeatSource source = (IHeatSource)con;
         int diff = source.getHeatStored() - this.heat;
         if (diff == 0) {
            return;
         }

         if (diff > 0) {
            diff = (int)Math.ceil(diff * diffusion);
            diff = Math.min(diff, maxHeat - this.heat);
            source.useUpHeat(diff);
            this.heat += diff;
            if (this.heat > maxHeat) {
               this.heat = maxHeat;
            }

            return;
         }
      }

      this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
   }

   protected void setupTanks() {
      if (this.tanks[0].getTankType().hasTrait(FT_Heatable.class)) {
         FT_Heatable trait = this.tanks[0].getTankType().getTrait(FT_Heatable.class);
         if (trait.getEfficiency(FT_Heatable.HeatingType.BOILER) > 0.0) {
            FT_Heatable.HeatingStep entry = trait.getFirstStep();
            this.tanks[1].setTankType(entry.typeProduced);
            this.tanks[1].changeTankSize(this.tanks[0].getMaxFill() * entry.amountProduced / entry.amountReq);
            return;
         }
      }

      this.tanks[0].setTankType(Fluids.NONE);
      this.tanks[1].setTankType(Fluids.NONE);
   }

   protected void tryConvert() {
      if (this.tanks[0].getTankType().hasTrait(FT_Heatable.class)) {
         FT_Heatable trait = this.tanks[0].getTankType().getTrait(FT_Heatable.class);
         if (trait.getEfficiency(FT_Heatable.HeatingType.BOILER) > 0.0) {
            FT_Heatable.HeatingStep entry = trait.getFirstStep();
            int heatReq = (int)Math.max(entry.heatReq / trait.getEfficiency(FT_Heatable.HeatingType.BOILER), 1.0);
            int inputOps = this.tanks[0].getFill() / entry.amountReq;
            int outputOps = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / entry.amountProduced;
            int heatOps = this.heat / heatReq;
            int ops = Math.min(inputOps, Math.min(outputOps, heatOps));
            this.tanks[0].setFill(this.tanks[0].getFill() - entry.amountReq * ops);
            this.tanks[1].setFill(this.tanks[1].getFill() + entry.amountProduced * ops);
            this.heat -= heatReq * ops;
            if (ops > 0 && this.worldObj.rand.nextInt(400) == 0) {
               this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 2, this.zCoord + 0.5, "hbm:block.boilerGroan", 0.5F, 1.0F);
            }

            if (ops > 0) {
               this.isOn = true;
            }
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord + 1, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord - 1, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 4, this.zCoord, Library.POS_Y)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "steam");
      this.heat = nbt.getInteger("heat");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "steam");
      nbt.setInteger("heat", this.heat);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 5, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public String getConfigName() {
      return "boilerIndustrial";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxHeat = IConfigurableMachine.grab(obj, "I:maxHeat", maxHeat);
      diffusion = IConfigurableMachine.grab(obj, "D:diffusion", diffusion);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:maxHeat").value(maxHeat);
      writer.name("D:diffusion").value(diffusion);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:input", "VAL:output"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:input".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else {
         return "VAL:output".equals(name) ? "" + this.tanks[1].getFill() : null;
      }
   }
}
