package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.entity.mob.EntityTaintCrab;
import com.hbm.entity.mob.EntityTeslaCrab;
import com.hbm.lib.Library;
import com.hbm.lib.ModDamageSource;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.ArmorUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTesla extends TileEntityMachineBase implements IEnergyReceiverMK2 {
   public long power;
   public static final long maxPower = 100000L;
   public static int range = 10;
   public static double offset = 1.75;
   public List<double[]> targets = new ArrayList<>();
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityTesla() {
      super(0);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         this.targets.clear();
         if (this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord) == ModBlocks.meteor_battery) {
            this.power = 100000L;
         }

         if (this.power >= 5000L) {
            this.power -= 5000L;
            double dx = this.xCoord + 0.5;
            double dy = this.yCoord + offset;
            double dz = this.zCoord + 0.5;
            this.targets = zap(this.worldObj, dx, dy, dz, range, null);
         }

         this.networkPackNT(100);
      }
   }

   public static List<double[]> zap(World worldObj, double x, double y, double z, double radius, Entity source) {
      List<double[]> ret = new ArrayList<>();
      List<EntityLivingBase> targets = worldObj.getEntitiesWithinAABB(
         EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius)
      );

      for (EntityLivingBase e : targets) {
         if (!(e instanceof EntityOcelot) && e != source) {
            Vec3 vec = Vec3.createVectorHelper(e.posX - x, e.posY + e.height / 2.0F - y, e.posZ - z);
            if (!(vec.lengthVector() > range) && !Library.isObstructed(worldObj, x, y, z, e.posX, e.posY + e.height / 2.0F, e.posZ)) {
               if (e instanceof EntityTaintCrab) {
                  ret.add(new double[]{e.posX, e.posY + 1.25, e.posZ});
                  e.heal(15.0F);
               } else if (e instanceof EntityTeslaCrab) {
                  ret.add(new double[]{e.posX, e.posY + 1.0, e.posZ});
                  e.heal(10.0F);
               } else if (e instanceof EntityCyberCrab) {
                  ret.add(new double[]{e.posX, e.posY + e.height / 2.0F, e.posZ});
               } else if (e instanceof EntityCreeper) {
                  ((EntityCreeper)e).getDataWatcher().updateObject(17, (byte)1);
                  ret.add(new double[]{e.posX, e.posY + e.height / 2.0F, e.posZ});
               } else {
                  if ((!(e instanceof EntityPlayer) || !ArmorUtil.checkForFaraday((EntityPlayer)e))
                     && e.attackEntityFrom(ModDamageSource.electricity, MathHelper.clamp_float(e.getMaxHealth() * 0.5F, 3.0F, 20.0F) / targets.size())) {
                     worldObj.playSoundAtEntity(e, "hbm:weapon.tesla", 1.0F, 1.0F);
                  }

                  double offset = 0.0;
                  if (source != null && e instanceof EntityPlayer && worldObj.isRemote) {
                     offset = e.height;
                  }

                  ret.add(new double[]{e.posX, e.posY + e.height / 2.0F - offset, e.posZ});
               }
            }
         }
      }

      return ret;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeShort((short)this.targets.size());

      for (double[] d : this.targets) {
         buf.writeDouble(d[0]);
         buf.writeDouble(d[1]);
         buf.writeDouble(d[2]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      int s = buf.readShort();
      this.targets.clear();

      for (int i = 0; i < s; i++) {
         this.targets.add(new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()});
      }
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

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
