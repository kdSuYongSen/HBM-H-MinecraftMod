package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.tile.IHeatSource;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityCog;
import com.hbm.lib.Library;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityStirling extends TileEntityLoadedBase implements IBufPacketReceiver, IEnergyProviderMK2, IConfigurableMachine {
   public long powerBuffer;
   public int heat;
   private int warnCooldown = 0;
   private int overspeed = 0;
   public boolean hasCog = true;
   public float spin;
   public float lastSpin;
   public static double diffusion = 0.1;
   public static double efficiency = 0.5;
   public static int maxHeatNormal = 300;
   public static int maxHeatSteel = 1500;
   public static int overspeedLimit = 300;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord, Library.POS_X),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord - 1, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord + 1, Library.POS_Z)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public long getProviderSpeed() {
      return this.hasCog ? this.getMaxPower() : 0L;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.providePower();
         if (this.hasCog) {
            this.powerBuffer = 0L;
            this.tryPullHeat();
            this.powerBuffer = (long)(this.heat * (this.isCreative() ? 1.0 : efficiency));
            if (this.warnCooldown > 0) {
               this.warnCooldown--;
            }

            if (this.heat > this.maxHeat() && !this.isCreative()) {
               this.overspeed++;
               if (this.overspeed > 60 && this.warnCooldown == 0) {
                  this.warnCooldown = 100;
                  this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, "hbm:block.warnOverspeed", 2.0F, 1.0F);
               }

               if (this.overspeed > overspeedLimit) {
                  this.hasCog = false;
                  this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 5.0F, false, false);
                  int orientation = this.getBlockMetadata() - 10;
                  ForgeDirection dir = ForgeDirection.getOrientation(orientation);
                  EntityCog cog = new EntityCog(this.worldObj, this.xCoord + 0.5 + dir.offsetX, this.yCoord + 1, this.zCoord + 0.5 + dir.offsetZ)
                     .setOrientation(orientation)
                     .setMeta(this.getGeatMeta());
                  ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
                  cog.motionX = rot.offsetX;
                  cog.motionY = 1.0 + (this.heat - this.maxHeat()) * 1.0E-4;
                  cog.motionZ = rot.offsetZ;
                  this.worldObj.spawnEntityInWorld(cog);
                  this.markDirty();
               }
            } else {
               this.overspeed = 0;
            }
         } else {
            this.overspeed = 0;
            this.warnCooldown = 0;
         }

         this.networkPackNT(150);
         if (!this.hasCog && this.powerBuffer > 0L) {
            this.powerBuffer--;
         }

         this.heat = 0;
      } else {
         float momentum = (float)this.powerBuffer * 50.0F / this.maxHeat();
         if (this.isCreative()) {
            momentum = Math.min(momentum, 45.0F);
         }

         this.lastSpin = this.spin;
         this.spin += momentum;
         if (this.spin >= 360.0F) {
            this.spin -= 360.0F;
            this.lastSpin -= 360.0F;
         }
      }
   }

   public int getGeatMeta() {
      return this.getBlockType() == ModBlocks.machine_stirling ? 0 : (this.getBlockType() == ModBlocks.machine_stirling_creative ? 2 : 1);
   }

   public int maxHeat() {
      return this.getBlockType() == ModBlocks.machine_stirling ? 300 : 1500;
   }

   public boolean isCreative() {
      return this.getBlockType() == ModBlocks.machine_stirling_creative;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.powerBuffer);
      buf.writeInt(this.heat);
      buf.writeBoolean(this.hasCog);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.powerBuffer = buf.readLong();
      this.heat = buf.readInt();
      this.hasCog = buf.readBoolean();
   }

   protected void tryPullHeat() {
      TileEntity con = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
      if (con instanceof IHeatSource) {
         IHeatSource source = (IHeatSource)con;
         int heatSrc = (int)(source.getHeatStored() * diffusion);
         if (heatSrc > 0) {
            source.useUpHeat(heatSrc);
            this.heat += heatSrc;
            return;
         }
      }

      this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.powerBuffer = nbt.getLong("powerBuffer");
      this.hasCog = nbt.getBoolean("hasCog");
      this.overspeed = nbt.getInteger("overspeed");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("powerBuffer", this.powerBuffer);
      nbt.setBoolean("hasCog", this.hasCog);
      nbt.setInteger("overspeed", this.overspeed);
   }

   @Override
   public void setPower(long power) {
      this.powerBuffer = power;
   }

   @Override
   public long getPower() {
      return this.powerBuffer;
   }

   @Override
   public long getMaxPower() {
      return this.powerBuffer;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public String getConfigName() {
      return "stirling";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      diffusion = IConfigurableMachine.grab(obj, "D:diffusion", diffusion);
      efficiency = IConfigurableMachine.grab(obj, "D:efficiency", efficiency);
      maxHeatNormal = IConfigurableMachine.grab(obj, "I:maxHeatNormal", maxHeatNormal);
      maxHeatSteel = IConfigurableMachine.grab(obj, "I:maxHeatSteel", maxHeatSteel);
      overspeedLimit = IConfigurableMachine.grab(obj, "I:overspeedLimit", overspeedLimit);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("D:diffusion").value(diffusion);
      writer.name("D:efficiency").value(efficiency);
      writer.name("I:maxHeatNormal").value(maxHeatNormal);
      writer.name("I:maxHeatSteel").value(maxHeatSteel);
      writer.name("I:overspeedLimit").value(overspeedLimit);
   }
}
