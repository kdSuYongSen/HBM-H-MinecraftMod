package com.hbm.tileentity.bomb;

import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityLaunchPad extends TileEntityLaunchPadBase {
   public int delay = 0;
   AxisAlignedBB bb = null;

   @Override
   public boolean isReadyForLaunch() {
      return this.delay <= 0;
   }

   @Override
   public double getLaunchOffset() {
      return 1.0;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.delay > 0) {
            this.delay--;
         }

         if (!this.isMissileValid() || !this.hasFuel()) {
            this.delay = 100;
         }

         if (!this.hasFuel() || !this.isMissileValid()) {
            this.state = 0;
         } else if (this.delay > 0) {
            this.state = 1;
         } else {
            this.state = 2;
         }
      } else {
         List<EntityMissileBaseNT> entities = this.worldObj
            .getEntitiesWithinAABB(
               EntityMissileBaseNT.class,
               AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 10, this.zCoord + 1.5)
            );
         if (!entities.isEmpty()) {
            for (int i = 0; i < 15; i++) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               if (this.worldObj.rand.nextBoolean()) {
                  dir = dir.getOpposite();
               }

               if (this.worldObj.rand.nextBoolean()) {
                  dir = dir.getRotation(ForgeDirection.UP);
               }

               float moX = (float)(this.worldObj.rand.nextGaussian() * 0.15F + 0.75) * dir.offsetX;
               float moZ = (float)(this.worldObj.rand.nextGaussian() * 0.15F + 0.75) * dir.offsetZ;
               NBTTagCompound data = new NBTTagCompound();
               data.setDouble("posX", this.xCoord + 0.5);
               data.setDouble("posY", this.yCoord + 0.25);
               data.setDouble("posZ", this.zCoord + 0.5);
               data.setString("type", "launchSmoke");
               data.setDouble("moX", moX);
               data.setDouble("moY", 0.0);
               data.setDouble("moZ", moZ);
               MainRegistry.proxy.effectNT(data);
            }
         }
      }

      super.updateEntity();
   }

   @Override
   public void finalizeLaunch(Entity missile) {
      super.finalizeLaunch(missile);
      this.delay = 100;
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.refinery(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.delay = nbt.getInteger("delay");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("delay", this.delay);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 15, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
