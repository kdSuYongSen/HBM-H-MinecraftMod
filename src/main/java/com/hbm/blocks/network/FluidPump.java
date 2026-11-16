package com.hbm.blocks.network;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.EnumUtil;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public class FluidPump extends BlockContainer implements INBTBlockTransformable {
   public FluidPump(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new FluidPump.TileEntityFluidPump();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (i == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }

      if (i == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (i == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (i == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      return INBTBlockTransformable.transformMetaDeco(meta, coordBaseMode);
   }

   @Deprecated
   public static class TileEntityFluidPump extends TileEntityLoadedBase implements IFluidStandardTransceiverMK2, IControlReceiver {
      public int bufferSize = 100;
      public FluidTank[] tank;
      public IEnergyReceiverMK2.ConnectionPriority priority = IEnergyReceiverMK2.ConnectionPriority.NORMAL;
      public boolean redstone = false;
      protected TilePort.PortDef cachedPort;

      public TileEntityFluidPump() {
         this.tank = new FluidTank[1];
         this.tank[0] = new FluidTank(Fluids.NONE, this.bufferSize);
      }

      public TilePort.PortDef getPorts() {
         if (this.cachedPort == null) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getRotation(ForgeDirection.DOWN);
            this.cachedPort = TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, dir, dir.getOpposite());
         }

         return this.cachedPort;
      }

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.setupFluidOutPorts(this.getSendingTanks(), this.getPorts());
            this.setupFluidInPorts(this.getReceivingTanks(), this.getPorts());
            this.updatePortFIFO();
            if (this.bufferMismatch()) {
               int nextBuffer = Math.max(this.tank[0].getFill(), this.bufferSize);
               this.tank[0].changeTankSize(nextBuffer);
            }

            this.redstone = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
            this.networkPackNT(15);
         }
      }

      public boolean bufferMismatch() {
         return this.bufferSize != this.tank[0].getMaxFill();
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         this.tank[0].writeToNBT(nbt, "t");
         nbt.setByte("p", (byte)this.priority.ordinal());
         nbt.setInteger("buffer", this.bufferSize);
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.tank[0].readFromNBT(nbt, "t");
         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, nbt.getByte("p"));
         this.bufferSize = nbt.getInteger("buffer");
      }

      @Override
      public void serialize(ByteBuf buf) {
         super.serialize(buf);
         this.tank[0].serialize(buf);
         buf.writeByte((byte)this.priority.ordinal());
         buf.writeInt(this.bufferSize);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         super.deserialize(buf);
         this.tank[0].deserialize(buf);
         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, buf.readByte());
         this.bufferSize = buf.readInt();
      }

      @Override
      public IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
         return this.priority;
      }

      @Override
      public FluidTank[] getSendingTanks() {
         return this.tank;
      }

      @Override
      public FluidTank[] getReceivingTanks() {
         return this.tank;
      }

      @Override
      public FluidTank[] getAllTanks() {
         return this.tank;
      }

      @Override
      public long getReceiverSpeed(FluidType type, int pressure) {
         return !this.redstone && !this.bufferMismatch() ? 1000000000L : 0L;
      }

      @Override
      public long getProviderSpeed(FluidType type, int pressure) {
         return this.redstone ? 0L : 1000000000L;
      }

      @Override
      public boolean hasPermission(EntityPlayer player) {
         return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 128.0;
      }

      @Override
      public void receiveControl(EntityPlayer player, NBTTagCompound data) {
         if (data.hasKey("capacity")) {
            this.bufferSize = MathHelper.clamp_int(data.getInteger("capacity"), 0, 10000);
         }

         if (data.hasKey("pressure")) {
            this.tank[0].withPressure(MathHelper.clamp_int(data.getByte("pressure"), 0, 5));
         }

         if (data.hasKey("priority")) {
            this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, data.getByte("priority"));
         }

         this.markDirty();
      }
   }
}
