package com.hbm.tileentity.machine;

import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TilePort;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineCompressor extends TileEntityMachineCompressorBase {
   public float fanSpin;
   public float prevFanSpin;
   public float piston;
   public float prevPiston;
   public boolean pistonDir;
   private float randSpeed = 0.1F;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (this.worldObj.isRemote) {
         this.prevFanSpin = this.fanSpin;
         this.prevPiston = this.piston;
         if (this.isOn) {
            this.fanSpin += 15.0F;
            if (this.fanSpin >= 360.0F) {
               this.prevFanSpin -= 360.0F;
               this.fanSpin -= 360.0F;
            }

            if (this.pistonDir) {
               this.piston = this.piston - this.randSpeed;
               if (this.piston <= 0.0F) {
                  MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "hbm:item.boltgun", this.getVolume(0.5F), 0.75F);
                  this.pistonDir = !this.pistonDir;
               }
            } else {
               this.piston += 0.05F;
               if (this.piston >= 1.0F) {
                  this.randSpeed = 0.085F + this.worldObj.rand.nextFloat() * 0.03F;
                  this.pistonDir = !this.pistonDir;
               }
            }

            this.piston = MathHelper.clamp_float(this.piston, 0.0F, 1.0F);
         }
      }
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX, this.yCoord, this.zCoord + rot.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 9, this.zCoord + 3);
      }

      return this.bb;
   }
}
