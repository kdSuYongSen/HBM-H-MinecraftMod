// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityTransporterRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.hashup.space.inventory.container.ContainerTransporterRocket;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Rocket;
import com.hbm.hashup.space.inventory.gui.GUITransporterRocket;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.util.ParticleUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityTransporterRocket extends TileEntityTransporterBase {
   public boolean hasRocket = true;
   public int launchTicks = 0;
   public int threshold = 0;
   private final int MASS_MULT = 100;
   AxisAlignedBB bb = null;

   public TileEntityTransporterRocket() {
      super(16, 8, 128000, 0, 2, 64000);
      this.tanks[8].setTankType(Fluids.HYDROGEN);
      this.tanks[9].setTankType(Fluids.OXYGEN);
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote
         && this.linkedTransporter != null
         && this.linkedTransporter instanceof TileEntityTransporterRocket
         && this.hasRocket == ((TileEntityTransporterRocket)this.linkedTransporter).hasRocket) {
         this.hasRocket = !this.hasRocket;
      }

      this.launchTicks = MathHelper.clamp_int(this.launchTicks + (this.hasRocket ? -1 : 1), this.hasRocket ? -20 : 0, 100);
      if (this.worldObj.isRemote && this.launchTicks > 0 && this.launchTicks < 100) {
         ParticleUtil.spawnGasFlame(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5 + this.launchTicks, this.zCoord + 0.5, 0.0, -1.0, 0.0);
         if (this.launchTicks < 10) {
            ExplosionLarge.spawnShock(
               this.worldObj, this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, 1 + this.worldObj.rand.nextInt(3), 1.0 + this.worldObj.rand.nextGaussian()
            );
         }
      }
   }

   public int getThreshold() {
      return this.threshold == 0 ? 0 : (int)Math.pow(2.0, this.threshold - 1);
   }

   @Override
   protected boolean canSend(TileEntityTransporterBase linkedTransporter) {
      if (this.launchTicks > -20) {
         return false;
      } else if (((TileEntityTransporterRocket)linkedTransporter).launchTicks < 100) {
         return false;
      } else if (!this.hasRocket) {
         return false;
      } else {
         int mass = this.itemCount();
         if (mass < this.getThreshold()) {
            return false;
         } else {
            FT_Rocket fuelStats = this.tanks[8].getTankType().getTrait(FT_Rocket.class);
            if (fuelStats == null) {
               fuelStats = this.tanks[9].getTankType().getTrait(FT_Rocket.class);
            }

            if (fuelStats == null) {
               return false;
            } else {
               ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, this.xCoord, this.zCoord);
               ItemVOTVdrive.Target to = CelestialBody.getTarget(linkedTransporter.getWorldObj(), linkedTransporter.xCoord, linkedTransporter.zCoord);
               int sendCost = Math.min(
                  64000, SolarSystem.getCostBetween(from.body, to.body, mass * 100, (int)fuelStats.getThrust(), fuelStats.getISP(), from.inOrbit, to.inOrbit)
               );
               return this.tanks[8].getFill() >= sendCost && this.tanks[9].getFill() >= sendCost;
            }
         }
      }
   }

   @Override
   protected void hasSent(TileEntityTransporterBase linkedTransporter, int quantitySent) {
      FT_Rocket fuelStats = this.tanks[8].getTankType().getTrait(FT_Rocket.class);
      if (fuelStats == null) {
         fuelStats = this.tanks[9].getTankType().getTrait(FT_Rocket.class);
      }

      ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, this.xCoord, this.zCoord);
      ItemVOTVdrive.Target to = CelestialBody.getTarget(linkedTransporter.getWorldObj(), linkedTransporter.xCoord, linkedTransporter.zCoord);
      int sendCost = Math.min(
         64000, SolarSystem.getCostBetween(from.body, to.body, quantitySent * 100, (int)fuelStats.getThrust(), fuelStats.getISP(), from.inOrbit, to.inOrbit)
      );
      this.tanks[8].setFill(this.tanks[8].getFill() - sendCost);
      this.tanks[9].setFill(this.tanks[9].getFill() - sendCost);
      this.hasRocket = false;
      ((TileEntityTransporterRocket)linkedTransporter).hasRocket = true;
   }

   @Override
   protected void hasConnected(TileEntityTransporterBase linkedTransporter) {
      this.hasRocket = true;
      ((TileEntityTransporterRocket)linkedTransporter).hasRocket = false;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerTransporterRocket(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITransporterRocket(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return INFINITE_EXTENT_AABB;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.hasRocket);
      buf.writeInt(this.threshold);
      super.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.hasRocket = buf.readBoolean();
      this.threshold = buf.readInt();
      super.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.hasRocket = nbt.getBoolean("rocket");
      this.threshold = nbt.getInteger("threshold");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("rocket", this.hasRocket);
      nbt.setInteger("threshold", this.threshold);
   }

   @Override
   protected DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + dir.offsetX * 2 - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 2 - rot.offsetZ, dir.getOpposite()),
         new DirPos(this.xCoord + dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ, dir.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 2 - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 2 - rot.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ, dir),
         new DirPos(this.xCoord + dir.offsetX - rot.offsetX, this.yCoord + 1, this.zCoord + dir.offsetZ - rot.offsetZ, ForgeDirection.UP),
         new DirPos(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord + 1, this.zCoord + dir.offsetZ + rot.offsetZ, ForgeDirection.UP),
         new DirPos(this.xCoord - dir.offsetX - rot.offsetX, this.yCoord + 1, this.zCoord - dir.offsetZ - rot.offsetZ, ForgeDirection.UP),
         new DirPos(this.xCoord - dir.offsetX + rot.offsetX, this.yCoord + 1, this.zCoord - dir.offsetZ + rot.offsetZ, ForgeDirection.UP)
      };
   }

   @Override
   protected DirPos[] getTankPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + dir.offsetX - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ * 3, rot),
         new DirPos(this.xCoord - dir.offsetX - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ * 3, rot)
      };
   }

   @Override
   protected DirPos[] getInsertPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return new DirPos[]{new DirPos(this.xCoord - dir.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2, dir)};
   }

   @Override
   protected DirPos[] getExtractPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return new DirPos[]{new DirPos(this.xCoord + dir.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 2, dir.getOpposite())};
   }

   @Override
   public void receiveControl(NBTTagCompound nbt) {
      super.receiveControl(nbt);
      if (nbt.hasKey("threshold")) {
         this.threshold = nbt.getInteger("threshold");
      }
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
