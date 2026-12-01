// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityDysonConverterAnatmogenesis.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Gaseous;
import com.hbm.main.MainRegistry;
import com.hbm.hashup.space.tileentity.IDysonConverter;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityDysonConverterAnatmogenesis extends TileEntityMachineBase implements IDysonConverter {
   public FluidType fluid = Fluids.OXYGEN;
   public boolean isEmitting = true;
   public long gasProduced;
   public boolean isConverting;
   private static final long HE_TO_MB = 28800000L;
   AxisAlignedBB bb = null;

   public TileEntityDysonConverterAnatmogenesis() {
      super(0);
   }

   @Override
   public String getName() {
      return "container.dysonConverterAnatmogenesis";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.isConverting = this.gasProduced > 0L;
         this.networkPackNT(250);
         this.gasProduced = 0L;
      } else if (this.isConverting) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "tower");
         data.setFloat("lift", 0.5F);
         data.setFloat("base", 0.8F);
         data.setFloat("max", 4.0F);
         data.setInteger("life", 100 + this.worldObj.rand.nextInt(50));
         data.setInteger("color", this.fluid.getColor());
         data.setDouble("posX", this.xCoord + 0.5);
         data.setDouble("posZ", this.zCoord + 0.5);
         data.setDouble("posY", this.yCoord + 3.25);
         data.setDouble("mX", this.worldObj.rand.nextDouble() - 0.5);
         data.setDouble("mY", this.worldObj.rand.nextDouble() * 2.0);
         data.setDouble("mZ", this.worldObj.rand.nextDouble() - 0.5);
         MainRegistry.proxy.effectNT(data);
      }
   }

   @Override
   public boolean provideEnergy(int x, int y, int z, long energy) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      int rx = this.xCoord + dir.offsetX * 5;
      int ry = this.yCoord + 1;
      int rz = this.zCoord + dir.offsetZ * 5;
      if (x == rx && y == ry && z == rz) {
         long volume = energy / 28800000L;
         this.gasProduced += volume;
         if (this.isEmitting) {
            FT_Gaseous.release(this.worldObj, this.fluid, volume);
         } else {
            FT_Gaseous.capture(this.worldObj, this.fluid, volume);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public long maximumEnergy() {
      return Long.MAX_VALUE;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isConverting);
      buf.writeLong(this.gasProduced);
      buf.writeInt(this.fluid.getID());
      buf.writeBoolean(this.isEmitting);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isConverting = buf.readBoolean();
      this.gasProduced = buf.readLong();
      this.fluid = Fluids.fromID(buf.readInt());
      this.isEmitting = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.fluid = Fluids.fromID(nbt.getInteger("fluid"));
      this.isEmitting = nbt.getBoolean("emit");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("fluid", this.fluid.getID());
      nbt.setBoolean("emit", this.isEmitting);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 6, this.yCoord, this.zCoord - 6, this.xCoord + 7, this.yCoord + 6, this.zCoord + 7);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
