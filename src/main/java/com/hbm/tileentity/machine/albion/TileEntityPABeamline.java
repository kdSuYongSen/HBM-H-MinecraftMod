package com.hbm.tileentity.machine.albion;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPABeamline extends TileEntityLoadedBase implements IParticleUser {
   public boolean window = false;
   public boolean didPass = false;
   public float light;
   public float prevLight;
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.prevLight = this.light;
         if (this.light > 0.0F) {
            this.light -= 0.25F;
         }

         if (this.light > this.prevLight) {
            this.prevLight = this.light;
         }
      } else {
         this.networkPackNT(150);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.window);
      buf.writeBoolean(this.didPass);
      this.didPass = false;
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.window = buf.readBoolean();
      this.didPass = buf.readBoolean();
      if (this.didPass) {
         this.light = 2.0F;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.window = nbt.getBoolean("window");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("window", this.window);
   }

   @Override
   public boolean canParticleEnter(TileEntityPASource.Particle particle, ForgeDirection dir, int x, int y, int z) {
      ForgeDirection beamlineDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
      BlockPos input = new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(beamlineDir, -1);
      return input.compare(x, y, z) && beamlineDir == dir;
   }

   @Override
   public void onEnter(TileEntityPASource.Particle particle, ForgeDirection dir) {
      particle.addDistance(3);
      this.didPass = true;
   }

   @Override
   public BlockPos getExitPos(TileEntityPASource.Particle particle) {
      ForgeDirection beamlineDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
      return new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(beamlineDir, 2);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
