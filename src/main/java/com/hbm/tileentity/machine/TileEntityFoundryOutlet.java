package com.hbm.tileentity.machine;

import api.hbm.block.ICrucibleAcceptor;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.CrucibleUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.ArrayList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFoundryOutlet extends TileEntityFoundryBase {
   public NTMMaterial filter = null;
   public NTMMaterial lastFilter = null;
   public boolean invertFilter = false;
   public boolean invertRedstone = false;
   public boolean lastClosed = false;

   public boolean isClosed() {
      return this.invertRedstone ^ this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (this.worldObj.isRemote) {
         boolean isClosed = this.isClosed();
         if (this.lastClosed != isClosed || this.filter != this.lastFilter) {
            this.lastFilter = this.filter;
            this.lastClosed = isClosed;
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
         }
      }
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      return false;
   }

   @Override
   public Mats.MaterialStack pour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      return stack;
   }

   @Override
   public boolean canAcceptPartialFlow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      if (this.filter != null && this.filter != stack.material ^ this.invertFilter) {
         return false;
      } else if (this.isClosed()) {
         return false;
      } else if (side != ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite()) {
         return false;
      } else {
         Vec3 start = Vec3.createVectorHelper(x + 0.5, y - 0.125, z + 0.5);
         Vec3 end = Vec3.createVectorHelper(x + 0.5, y + 0.125 - 4.0, z + 0.5);
         MovingObjectPosition[] mop = new MovingObjectPosition[1];
         ICrucibleAcceptor acc = CrucibleUtil.getPouringTarget(world, start, end, mop);
         return acc == null
            ? false
            : acc.canAcceptPartialPour(
               world, mop[0].blockX, mop[0].blockY, mop[0].blockZ, mop[0].hitVec.xCoord, mop[0].hitVec.yCoord, mop[0].hitVec.zCoord, ForgeDirection.UP, stack
            );
      }
   }

   @Override
   public Mats.MaterialStack flow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      Vec3 start = Vec3.createVectorHelper(x + 0.5, y - 0.125, z + 0.5);
      Vec3 end = Vec3.createVectorHelper(x + 0.5, y + 0.125 - 4.0, z + 0.5);
      MovingObjectPosition[] mop = new MovingObjectPosition[1];
      ICrucibleAcceptor acc = CrucibleUtil.getPouringTarget(world, start, end, mop);
      if (acc == null) {
         return stack;
      } else {
         Mats.MaterialStack didPour = acc.pour(
            world, mop[0].blockX, mop[0].blockY, mop[0].blockZ, mop[0].hitVec.xCoord, mop[0].hitVec.yCoord, mop[0].hitVec.zCoord, ForgeDirection.UP, stack
         );
         if (stack != null) {
            ForgeDirection dir = side.getOpposite();
            double hitY = mop[0].blockY + 1;
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "foundry");
            data.setInteger("color", stack.material.moltenColor);
            data.setByte("dir", (byte)dir.ordinal());
            data.setFloat("off", 0.375F);
            data.setFloat("base", 0.0F);
            data.setFloat("len", Math.max(1.0F, this.yCoord - (float)(Math.ceil(hitY) - 0.875)));
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, this.xCoord + 0.5 - dir.offsetX * 0.125, this.yCoord + 0.125, this.zCoord + 0.5 - dir.offsetZ * 0.125),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, 50.0)
            );
         }

         return didPour;
      }
   }

   @Override
   public int getCapacity() {
      return 0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.invertRedstone = nbt.getBoolean("invert");
      this.invertFilter = nbt.getBoolean("invertFilter");
      this.filter = Mats.matById.get(Integer.valueOf(nbt.getShort("filter")));
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("invert", this.invertRedstone);
      nbt.setBoolean("invertFilter", this.invertFilter);
      nbt.setShort("filter", this.filter == null ? -1 : (short)this.filter.id);
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setBoolean("invert", this.invertRedstone);
      nbt.setBoolean("invertFilter", this.invertFilter);
      if (this.filter != null) {
         nbt.setIntArray("matFilter", new int[]{this.filter.id});
      }

      return nbt;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (nbt.hasKey("invert")) {
         this.invertRedstone = nbt.getBoolean("invert");
      }

      if (nbt.hasKey("invertFilter")) {
         this.invertFilter = nbt.getBoolean("invertFilter");
      }

      if (nbt.hasKey("matFilter")) {
         int[] ids = nbt.getIntArray("matFilter");
         if (ids.length > 0 && index < ids.length) {
            this.filter = Mats.matById.get(ids[index]);
         }
      }
   }

   @Override
   public String[] infoForDisplay(World world, int x, int y, int z) {
      ArrayList<String> info = new ArrayList<>();
      info.add("copytool.invertRedstone");
      info.add("copytool.invertFilter");
      if (this.filter != null) {
         info.add(this.filter.getUnlocalizedName());
      }

      return info.toArray(new String[0]);
   }
}
