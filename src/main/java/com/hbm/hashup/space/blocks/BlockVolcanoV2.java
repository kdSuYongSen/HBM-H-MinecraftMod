// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockVolcanoV2.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.lib.ModDamageSource;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.packet.toclient.BufPacket;
import com.hbm.tileentity.IBufPacketReceiver;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockVolcanoV2 extends BlockContainer {
   public BlockVolcanoV2(Material rock) {
      super(rock);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockVolcanoV2.TileEntityLightningVolcano();
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public static class TileEntityLightningVolcano extends TileEntity implements IBufPacketReceiver {
      public int chargetime = new Random().nextInt(400) + 100;
      public float flashd;

      public void updateEntity() {
         if (this.chargetime > 0) {
            this.flashd = 0.0F;
         } else {
            this.flashd += 0.3F;
            this.flashd = Math.min(100.0F, this.flashd + 0.3F * (100.0F - this.flashd) * 0.15F);
         }

         if (!this.worldObj.isRemote) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
            if (this.chargetime == 1) {
               double x = (int)(this.xCoord + dir.offsetX * (this.worldObj.getTotalWorldTime() / 5L) % 1L) + 0.5;
               double y = (int)(this.yCoord + dir.offsetY * (this.worldObj.getTotalWorldTime() / 5L) % 1L) + 20.5;
               double z = (int)(this.zCoord + dir.offsetZ * (this.worldObj.getTotalWorldTime() / 5L) % 1L) + 0.5;
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "plasmablast");
               data.setFloat("r", 1.0F);
               data.setFloat("g", 1.0F);
               data.setFloat("b", 1.0F);
               data.setFloat("scale", 40.0F);
               data.setFloat("yaw", 90.0F);
               PacketDispatcher.wrapper
                  .sendToAllAround(new AuxParticlePacketNT(data, x, y, z), new TargetPoint(this.worldObj.provider.dimensionId, x, y, z, 256.0));
               this.worldObj.playSoundEffect(x, y, z, "ambient.weather.thunder", 200.0F, 0.8F + this.worldObj.rand.nextFloat() * 0.2F);
               this.vapor();
            }

            if (this.chargetime > 0) {
               this.chargetime--;
            }

            if (this.flashd >= 100.0F) {
               this.chargetime = this.worldObj.rand.nextInt(400) + 100;
            }

            PacketDispatcher.wrapper
               .sendToAllAround(
                  new BufPacket(this.xCoord, this.yCoord, this.zCoord, this),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 256.0)
               );
         }
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.chargetime = nbt.getInteger("charge");
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("charge", this.chargetime);
      }

      public AxisAlignedBB getRenderBoundingBox() {
         return TileEntity.INFINITE_EXTENT_AABB;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeInt(this.chargetime);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.chargetime = buf.readInt();
      }

      private void vapor() {
         List<Entity> entities = this.worldObj
            .getEntitiesWithinAABB(
               Entity.class,
               AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord + 0.5, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 60, this.zCoord + 1.5)
            );
         if (!entities.isEmpty()) {
            for (Entity e : entities) {
               if (e instanceof EntityLivingBase
                  && e.attackEntityFrom(ModDamageSource.electricity, MathHelper.clamp_float(((EntityLivingBase)e).getMaxHealth() * 1.0F, 3.0F, 20.0F))) {
                  this.worldObj.playSoundAtEntity(e, "hbm:weapon.tesla", 1.0F, 1.0F);
               }
            }
         }
      }
   }
}
