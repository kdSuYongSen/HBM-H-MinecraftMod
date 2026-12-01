// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineMagma.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.CrucibleUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityMachineMagma extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardTransceiver {
   public boolean operating;
   public long power;
   public long consumption = 10000L;
   public FluidTank[] tanks;
   public static final int maxLiquid = MaterialShapes.BLOCK.q(16);
   public List<Mats.MaterialStack> liquids = new ArrayList<>();
   public float drillSpeed;
   public float drillRotation;
   public float prevDrillRotation;
   public float lavaHeight;
   public float prevLavaHeight;
   public boolean validPosition = true;
   protected Mats.MaterialStack[] defaultOutputs = new Mats.MaterialStack[]{
      new Mats.MaterialStack(Mats.MAT_SLAG, MaterialShapes.INGOT.q(1))
   };
   AxisAlignedBB bb = null;

   public TileEntityMachineMagma() {
      super(0);
      this.tanks = new FluidTank[0];
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (DirPos pos : this.getConPos()) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         }

         this.operating = this.canOperate();
         if (this.operating) {
            this.power = this.power - this.consumption;
            int timeBetweenOutputs = 10;
            if (this.worldObj.getTotalWorldTime() % timeBetweenOutputs == 0L) {
               for (Mats.MaterialStack mat : this.getOutputs()) {
                  int totalLiquid = 0;

                  for (Mats.MaterialStack m : this.liquids) {
                     totalLiquid += m.amount;
                  }

                  int toAdd = mat.amount;
                  if (totalLiquid + toAdd > maxLiquid) {
                     break;
                  }

                  this.addToStack(mat);
               }
            }
         }

         if (!this.liquids.isEmpty()) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
            Vec3 impact = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Mats.MaterialStack didPour = CrucibleUtil.pourFullStack(
               this.worldObj,
               this.xCoord + 0.5 + dir.offsetX * 3.875,
               this.yCoord + 1.25,
               this.zCoord + 0.5 + dir.offsetZ * 3.875,
               6.0,
               true,
               this.liquids,
               MaterialShapes.INGOT.q(1),
               impact
            );
            if (didPour != null) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "foundry");
               data.setInteger("color", didPour.material.moltenColor);
               data.setByte("dir", (byte)dir.ordinal());
               data.setFloat("off", 0.625F);
               data.setFloat("base", 0.625F);
               data.setFloat("len", Math.max(1.0F, this.yCoord + 1 - (float)(Math.ceil(impact.yCoord) - 0.875)));
               PacketDispatcher.wrapper
                  .sendToAllAround(
                     new AuxParticlePacketNT(data, this.xCoord + 0.5 + dir.offsetX * 3.875, this.yCoord + 1, this.zCoord + 0.5 + dir.offsetZ * 3.875),
                     new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 50.0)
                  );
            }
         }

         this.liquids.removeIf(o -> o.amount <= 0);
         this.networkPackNT(250);
      } else {
         this.prevLavaHeight = this.lavaHeight;
         this.prevDrillRotation = this.drillRotation;
         if (this.operating) {
            this.drillSpeed += 0.15F;
            if (this.drillSpeed > 15.0F) {
               this.drillSpeed = 15.0F;
            }

            this.lavaHeight = (float)(this.lavaHeight + (this.worldObj.rand.nextFloat() - 0.5) * 0.01);
            this.lavaHeight = (float)SpaceMath.lerp(0.02, this.lavaHeight, 0.9);
         } else {
            this.drillSpeed -= 0.3F;
            if (this.drillSpeed < 0.0F) {
               this.drillSpeed = 0.0F;
            }

            this.lavaHeight = (float)SpaceMath.lerp(0.02, this.lavaHeight, 0.0);
         }

         this.drillRotation = this.drillRotation + this.drillSpeed;
         if (this.drillRotation > 360.0F) {
            this.drillRotation -= 360.0F;
            this.prevDrillRotation -= 360.0F;
         }
      }
   }

   private DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord - dir.offsetX * 4, this.yCoord - 1, this.zCoord - dir.offsetZ * 4, dir),
         new DirPos(this.xCoord - dir.offsetX * 4, this.yCoord - 2, this.zCoord - dir.offsetZ * 4, dir),
         new DirPos(this.xCoord - dir.offsetX * 4 + rot.offsetX, this.yCoord - 1, this.zCoord - dir.offsetZ * 4 + rot.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX * 4 + rot.offsetX, this.yCoord - 2, this.zCoord - dir.offsetZ * 4 + rot.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX * 4 - rot.offsetX, this.yCoord - 1, this.zCoord - dir.offsetZ * 4 - rot.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX * 4 - rot.offsetX, this.yCoord - 2, this.zCoord - dir.offsetZ * 4 - rot.offsetZ, dir)
      };
   }

   private boolean canOperate() {
      CelestialBody body = CelestialBody.getBody(this.worldObj);
      if (body.name != "moho") {
         return false;
      } else {
         this.validPosition = this.isValidPosition();
         return !this.validPosition ? false : this.power >= this.consumption;
      }
   }

   private boolean isValidPosition() {
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            if (this.worldObj.getBlock(this.xCoord + x, this.yCoord - 4, this.zCoord + z) != Blocks.lava) {
               return false;
            }
         }
      }

      return true;
   }

   private Mats.MaterialStack[] getOutputs() {
      return this.defaultOutputs;
   }

   private void addToStack(Mats.MaterialStack matStack) {
      for (Mats.MaterialStack mat : this.liquids) {
         if (mat.material == matStack.material) {
            mat.amount = mat.amount + matStack.amount;
            return;
         }
      }

      this.liquids.add(matStack.copy());
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.operating);
      buf.writeLong(this.power);
      buf.writeBoolean(this.validPosition);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }

      buf.writeShort(this.liquids.size());

      for (Mats.MaterialStack sta : this.liquids) {
         buf.writeInt(sta.material.id);
         buf.writeInt(sta.amount);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.operating = buf.readBoolean();
      this.power = buf.readLong();
      this.validPosition = buf.readBoolean();

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }

      this.liquids.clear();
      int mats = buf.readShort();

      for (int i = 0; i < mats; i++) {
         this.liquids.add(new Mats.MaterialStack(Mats.matById.get(buf.readInt()), buf.readInt()));
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }

      int[] liquidData = nbt.getIntArray("liquids");

      for (int i = 0; i < liquidData.length / 2; i++) {
         NTMMaterial mat = Mats.matById.get(liquidData[i * 2]);
         if (mat != null) {
            this.liquids.add(new Mats.MaterialStack(mat, liquidData[i * 2 + 1]));
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }

      int[] liquidData = new int[this.liquids.size() * 2];

      for (int i = 0; i < this.liquids.size(); i++) {
         Mats.MaterialStack sta = this.liquids.get(i);
         liquidData[i * 2] = sta.material.id;
         liquidData[i * 2 + 1] = sta.amount;
      }

      nbt.setIntArray("liquids", liquidData);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }

   @Override
   public String getName() {
      return "container.machineMagma";
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord - 3, this.zCoord - 4, this.xCoord + 5, this.yCoord + 3, this.zCoord + 5);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
