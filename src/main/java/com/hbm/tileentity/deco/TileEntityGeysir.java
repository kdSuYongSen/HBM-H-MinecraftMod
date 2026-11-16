package com.hbm.tileentity.deco;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.particle.EntityOrangeFX;
import com.hbm.entity.projectile.EntityShrapnel;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityGeysir extends TileEntity {
   int timer;

   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord) == Blocks.air) {
         this.timer--;
         int meta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
         if (this.timer <= 0) {
            this.timer = this.getDelay();
            if (meta == 0) {
               this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, 1, 2);
            } else {
               this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, 0, 2);
            }
         }

         if (meta == 1) {
            this.perform();
         }
      }
   }

   private void chlorine() {
      for (int i = 0; i < 3; i++) {
         EntityOrangeFX fx = new EntityOrangeFX(this.worldObj, this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, 0.0, 0.0, 0.0);
         fx.motionX = this.worldObj.rand.nextGaussian() * 0.45;
         fx.motionZ = this.worldObj.rand.nextGaussian() * 0.45;
         fx.motionY = this.timer * 0.3;
         this.worldObj.spawnEntityInWorld(fx);
      }
   }

   private void fire() {
      int range = 32;
      if (!this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
               .expand(range, range, range)
         )
         .isEmpty()) {
         if (this.worldObj.rand.nextInt(3) == 0) {
            EntityShrapnel fx = new EntityShrapnel(this.worldObj, this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5);
            fx.motionX = this.worldObj.rand.nextGaussian() * 0.05;
            fx.motionZ = this.worldObj.rand.nextGaussian() * 0.05;
            fx.motionY = 0.5 + this.worldObj.rand.nextDouble() * this.timer * 0.01;
            this.worldObj.spawnEntityInWorld(fx);
         }

         if (this.timer % 2 == 0) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "gasfire");
            data.setDouble("mX", this.worldObj.rand.nextGaussian() * 0.05);
            data.setDouble("mY", 0.2);
            data.setDouble("mZ", this.worldObj.rand.nextGaussian() * 0.05);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, this.xCoord + 0.5F, this.yCoord + 1.1F, this.zCoord + 0.5F),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 75.0)
            );
         }
      }
   }

   private int getDelay() {
      Block b = this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord);
      int meta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
      Random rand = this.worldObj.rand;
      if (b == ModBlocks.geysir_chlorine) {
         return meta == 0 ? 20 : 400 + rand.nextInt(100);
      } else if (b == ModBlocks.geysir_nether) {
         return meta == 0 ? (rand.nextBoolean() ? 300 : 450) : 80 + rand.nextInt(60);
      } else {
         return 0;
      }
   }

   private void perform() {
      Block b = this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord);
      if (b == ModBlocks.geysir_chlorine) {
         this.chlorine();
      } else if (b == ModBlocks.geysir_nether) {
         this.fire();
      }
   }
}
