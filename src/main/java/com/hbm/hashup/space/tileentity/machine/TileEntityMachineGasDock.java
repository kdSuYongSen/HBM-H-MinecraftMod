// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineGasDock.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.lib.Library;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.ParticleUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityMachineGasDock extends TileEntityMachineBase implements IFluidStandardTransceiver {
   public FluidTank[] tanks;
   public boolean hasRocket = true;
   public int launchTicks = 0;
   private AxisAlignedBB renderBoundingBox;
   private DirPos[] conPos;

   public TileEntityMachineGasDock() {
      super(0);
      this.tanks = new FluidTank[3];
      this.tanks[0] = new FluidTank(SpaceFluids.JOOLGAS, 64000);
      this.tanks[1] = new FluidTank(Fluids.HYDROGEN, 32000);
      this.tanks[2] = new FluidTank(Fluids.OXYGEN, 32000);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      nbt.setBoolean("hasRocker", this.hasRocket);
      this.tanks[0].readFromNBT(nbt, "gas");
      this.tanks[1].readFromNBT(nbt, "f1");
      this.tanks[2].readFromNBT(nbt, "f2");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.getBoolean("hasRocker");
      this.tanks[0].writeToNBT(nbt, "gas");
      this.tanks[1].writeToNBT(nbt, "f1");
      this.tanks[2].writeToNBT(nbt, "f2");
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.updateConnections();

         for (DirPos pos : this.getConPos()) {
            if (this.tanks[0].getFill() > 0) {
               com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[0], this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
            }
         }

         CelestialBody planet = CelestialBody.getPlanet(this.worldObj);
         this.launchTicks = MathHelper.clamp_int(this.launchTicks + (this.hasRocket ? -1 : 1), this.hasRocket ? -20 : 0, 100);
         if (planet.gas != null) {
            this.tanks[0].setTankType(planet.gas);
            if (this.hasFuel() && this.launchTicks <= -20) {
               this.hasRocket = false;
               this.collectGas();
            } else if (this.launchTicks >= 100) {
               this.hasRocket = true;
            }
         }

         this.networkPackNT(150);
      } else {
         this.launchTicks = MathHelper.clamp_int(this.launchTicks + (this.hasRocket ? -1 : 1), this.hasRocket ? -20 : 0, 100);
         if (this.launchTicks > 0 && this.launchTicks < 100) {
            ParticleUtil.spawnGasFlame(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5 + this.launchTicks, this.zCoord + 0.5, 0.0, -1.0, 0.0);
            if (this.launchTicks < 10) {
               ExplosionLarge.spawnShock(
                  this.worldObj, this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, 1 + this.worldObj.rand.nextInt(3), 1.0 + this.worldObj.rand.nextGaussian()
               );
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.hasRocket);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.hasRocket = buf.readBoolean();

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   private void updateConnections() {
      for (DirPos pos : this.getConPos()) {
         for (int i = 1; i < this.tanks.length; i++) {
            if (this.tanks[i].getTankType() != Fluids.NONE) {
               com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[i].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
            }
         }
      }
   }

   private void collectGas() {
      if (this.tanks[1].getFill() >= 500) {
         if (this.tanks[2].getFill() >= 500) {
            if (this.tanks[0].getFill() + 8000 <= this.tanks[0].getMaxFill()) {
               this.tanks[1].setFill(this.tanks[1].getFill() - 500);
               this.tanks[2].setFill(this.tanks[2].getFill() - 500);
               this.tanks[0].setFill(this.tanks[0].getFill() + 8000);
            }
         }
      }
   }

   private boolean hasFuel() {
      return this.tanks[1].getFill() >= 500 && this.tanks[2].getFill() >= 500;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.renderBoundingBox == null) {
         this.renderBoundingBox = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.renderBoundingBox;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2]};
   }

   protected DirPos[] getConPos() {
      if (this.conPos == null) {
         List<DirPos> list = new ArrayList<>();

         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               list.add(new DirPos(this.xCoord + x, this.yCoord - 1, this.zCoord + z, Library.NEG_Y));
            }
         }

         for (int i = -1; i <= 1; i++) {
            list.add(new DirPos(this.xCoord + i, this.yCoord, this.zCoord + 2, Library.POS_Z));
            list.add(new DirPos(this.xCoord + i, this.yCoord, this.zCoord - 2, Library.NEG_Z));
            list.add(new DirPos(this.xCoord + 2, this.yCoord, this.zCoord + i, Library.POS_X));
            list.add(new DirPos(this.xCoord - 2, this.yCoord, this.zCoord + i, Library.NEG_X));
         }

         this.conPos = list.toArray(new DirPos[0]);
      }

      return this.conPos;
   }

   @Override
   public String getName() {
      return "container.gasDock";
   }
}
