package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineHephaestus extends TileEntityLoadedBase implements IBufPacketReceiver, IFluidStandardTransceiverMK2, IFluidCopiable {
   public FluidTank input;
   public FluidTank output;
   public int bufferedHeat;
   public float rot;
   public float prevRot;
   private int[] heat = new int[10];
   private long fissureScanTime;
   private AudioWrapper audio;
   ByteBuf buf;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineHephaestus() {
      this.input = new FluidTank(Fluids.OIL, 24000);
      this.output = new FluidTank(Fluids.HOTOIL, 24000);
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
         int height = (int)(this.worldObj.getTotalWorldTime() % 10L);
         int range = 7;
         int y = this.yCoord - 1 - height;
         this.heat[height] = 0;
         if (y >= 0) {
            for (int x = -range; x <= range; x++) {
               for (int z = -range; z <= range; z++) {
                  this.heat[height] = this.heat[height] + this.heatFromBlock(this.xCoord + x, y, this.zCoord + z);
               }
            }
         }

         this.input.serialize(this.buf);
         this.heatFluid();
         this.output.serialize(this.buf);
         this.buf.writeInt(this.getTotalHeat());
         this.networkPackNT(150);
      } else {
         this.prevRot = this.rot;
         if (this.bufferedHeat > 0) {
            this.rot += 0.5F;
            if (this.worldObj.rand.nextInt(7) == 0) {
               double x = this.worldObj.rand.nextGaussian() * 2.0;
               double y = this.worldObj.rand.nextGaussian() * 3.0;
               double z = this.worldObj.rand.nextGaussian() * 2.0;
               this.worldObj.spawnParticle("cloud", this.xCoord + 0.5 + x, this.yCoord + 6 + y, this.zCoord + 0.5 + z, 0.0, 0.0, 0.0);
            }

            if (this.audio == null) {
               this.audio = MainRegistry.proxy.getLoopedSound("hbm:block.hephaestusRunning", this.xCoord, this.yCoord + 5.0F, this.zCoord, 0.75F, 10.0F, 1.0F);
               this.audio.startSound();
            }
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }

         if (this.rot >= 360.0F) {
            this.prevRot -= 360.0F;
            this.rot -= 360.0F;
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
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord + 11, this.zCoord, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord + 11, this.zCoord, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 11, this.zCoord + 1, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 11, this.zCoord - 1, Library.NEG_Z)
         };
      }

      return this.cachedPorts;
   }

   protected void heatFluid() {
      FluidType type = this.input.getTankType();
      if (type.hasTrait(FT_Heatable.class)) {
         FT_Heatable trait = type.getTrait(FT_Heatable.class);
         int heat = this.getTotalHeat();
         FT_Heatable.HeatingStep step = trait.getFirstStep();
         int inputOps = this.input.getFill() / step.amountReq;
         int outputOps = (this.output.getMaxFill() - this.output.getFill()) / step.amountProduced;
         int heatOps = heat / step.heatReq;
         int ops = Math.min(Math.min(inputOps, outputOps), heatOps);
         this.input.setFill(this.input.getFill() - step.amountReq * ops);
         this.output.setFill(this.output.getFill() + step.amountProduced * ops);
         this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
      }
   }

   protected void setupTanks() {
      FluidType type = this.input.getTankType();
      if (type.hasTrait(FT_Heatable.class)) {
         FT_Heatable trait = type.getTrait(FT_Heatable.class);
         if (trait.getEfficiency(FT_Heatable.HeatingType.HEATEXCHANGER) > 0.0) {
            FluidType outType = trait.getFirstStep().typeProduced;
            this.output.setTankType(outType);
            return;
         }
      }

      this.input.setTankType(Fluids.NONE);
      this.output.setTankType(Fluids.NONE);
   }

   protected int heatFromBlock(int x, int y, int z) {
      Block b = this.worldObj.getBlock(x, y, z);
      if (b == Blocks.lava || b == Blocks.flowing_lava) {
         return 5;
      } else if (b == ModBlocks.volcanic_lava_block) {
         return 150;
      } else if (b == ModBlocks.ore_volcano) {
         this.fissureScanTime = this.worldObj.getTotalWorldTime();
         return 300;
      } else {
         return 0;
      }
   }

   public int getTotalHeat() {
      boolean fissure = this.worldObj.getTotalWorldTime() - this.fissureScanTime < 20L;
      int heat = 0;

      for (int h : this.heat) {
         heat += h;
      }

      if (fissure) {
         heat *= 3;
      }

      return heat;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBytes(this.buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.input.deserialize(buf);
      this.output.deserialize(buf);
      this.bufferedHeat = buf.readInt();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.input.readFromNBT(nbt, "0");
      this.output.readFromNBT(nbt, "1");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.input.writeToNBT(nbt, "0");
      this.output.writeToNBT(nbt, "1");
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.input, this.output};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.output};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.input};
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.UP && dir != ForgeDirection.DOWN;
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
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

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 12, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
