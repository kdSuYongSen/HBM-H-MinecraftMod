package com.hbm.tileentity.machine;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityZirnoxDestroyed extends TileEntity {
   public boolean onFire = true;

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.onFire = nbt.getBoolean("fire");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("onFire", this.onFire);
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.radiate(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         if (this.worldObj.rand.nextInt(5000) == 0) {
            this.onFire = false;
         }

         if (this.onFire && this.worldObj.getTotalWorldTime() % 50L == 0L) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "rbmkflame");
            data.setInteger("maxAge", 90);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(
                  data,
                  this.xCoord + 0.25 + this.worldObj.rand.nextDouble() * 0.5,
                  this.yCoord + 1.75,
                  this.zCoord + 0.25 + this.worldObj.rand.nextDouble() * 0.5
               ),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1.75, this.zCoord + 0.5, 75.0)
            );
            MainRegistry.proxy.effectNT(data);
            this.worldObj
               .playSoundEffect(
                  this.xCoord + 0.5F,
                  this.yCoord + 0.5,
                  this.zCoord + 0.5,
                  "fire.fire",
                  1.0F + this.worldObj.rand.nextFloat(),
                  this.worldObj.rand.nextFloat() * 0.7F + 0.3F
               );
         }
      }
   }

   private void radiate(World world, int x, int y, int z) {
      float rads = this.onFire ? 500000.0F : 75000.0F;
      double range = 100.0;

      for (EntityLivingBase e : world.getEntitiesWithinAABB(
         EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x + 0.5, y + 0.5, z + 0.5, x + 0.5, y + 0.5, z + 0.5).expand(range, range, range)
      )) {
         Vec3 vec = Vec3.createVectorHelper(e.posX - (x + 0.5), e.posY + e.getEyeHeight() - (y + 0.5), e.posZ - (z + 0.5));
         double len = vec.lengthVector();
         vec = vec.normalize();
         float res = 0.0F;

         for (int i = 1; i < len; i++) {
            int ix = (int)Math.floor(x + 0.5 + vec.xCoord * i);
            int iy = (int)Math.floor(y + 0.5 + vec.yCoord * i);
            int iz = (int)Math.floor(z + 0.5 + vec.zCoord * i);
            res += world.getBlock(ix, iy, iz).getExplosionResistance(null);
         }

         if (res < 1.0F) {
            res = 1.0F;
         }

         float var20 = rads / res;
         var20 /= (float)(len * len);
         ContaminationUtil.contaminate(e, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, var20);
         if (this.onFire && len < 5.0) {
            e.attackEntityFrom(DamageSource.onFire, 2.0F);
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 3, this.zCoord + 4);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
