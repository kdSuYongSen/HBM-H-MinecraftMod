// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityDysonReceiver.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.hashup.space.dim.trait.CBT_Dyson;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorFire;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.hashup.space.explosion.vanillant.standard.CustomDamageHandlerDyson;
import com.hbm.explosion.vanillant.standard.EntityProcessorStandard;
import com.hbm.explosion.vanillant.standard.ExplosionEffectStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.items.ISatChip;
import com.hbm.main.MainRegistry;
import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.hashup.space.saveddata.satellites.SatelliteDysonRelay;
import com.hbm.sound.AudioWrapper;
import com.hbm.hashup.space.tileentity.IDysonConverter;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.ParticleUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityDysonReceiver extends TileEntityMachineBase {
   public boolean isReceiving;
   public int swarmId;
   public int swarmCount;
   public int swarmConsumers;
   public int beamLength;
   private AudioWrapper audio;
   AxisAlignedBB bb = null;

   public TileEntityDysonReceiver() {
      super(1);
   }

   public static long getEnergyOutput(int swarmCount) {
      double adjustedDensity = swarmCount / 1024.0;
      long maxOutput = 922337203685477580L;
      double b = 32.0;
      double c = 1.3;
      double gompertz = Math.exp(-b * Math.exp(-c * adjustedDensity));
      return (long)(maxOutput * gompertz) / 20L;
   }

   @Override
   public String getName() {
      return "container.machineDysonReceiver";
   }

   @Override
   public void updateEntity() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
      if (!this.worldObj.isRemote) {
         this.swarmId = ISatChip.getFreqS(this.slots[0]);
         SpaceSatelliteSavedData data = SpaceSatelliteSavedData.getData(this.worldObj, this.xCoord, this.zCoord);
         Satellite sat = data.getSatFromFreq(this.swarmId);
         int sun = this.worldObj.getSavedLightValue(EnumSkyBlock.Sky, this.xCoord, this.yCoord, this.zCoord) - this.worldObj.skylightSubtracted - 11;
         boolean occluded = false;

         for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
               if (this.worldObj.getHeightValue(this.xCoord + x, this.zCoord + z) > this.yCoord + 10) {
                  occluded = true;
                  break;
               }
            }
         }

         this.swarmCount = CBT_Dyson.count(this.worldObj, this.swarmId);
         this.swarmConsumers = CBT_Dyson.consumers(this.worldObj, this.swarmId);
         this.isReceiving = (sat instanceof SatelliteDysonRelay || sun > 0) && this.swarmId > 0 && !occluded && this.swarmCount > 0 && this.swarmConsumers > 0;
         if (this.isReceiving) {
            long energyOutput = getEnergyOutput(this.swarmCount) / this.swarmConsumers;
            int maxLength = 24;
            this.beamLength = maxLength;

            for (int i = 9; i < maxLength; i++) {
               int x = this.xCoord + dir.offsetX * i;
               int y = this.yCoord + 1;
               int zx = this.zCoord + dir.offsetZ * i;
               Block block = this.worldObj.getBlock(x, y, zx);
               boolean detonate = true;
               TileEntity te = null;
               if (i > 10) {
                  if (block instanceof BlockDummyable) {
                     int[] pos = ((BlockDummyable)block).findCore(this.worldObj, x, y, zx);
                     if (pos != null) {
                        te = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
                     }
                  } else {
                     te = this.worldObj.getTileEntity(x, y, zx);
                  }

                  if (te instanceof IDysonConverter) {
                     detonate = !((IDysonConverter)te).provideEnergy(x, y, zx, energyOutput);
                  }
               }

               if (block.isOpaqueCube() || te != null) {
                  if (detonate) {
                     this.worldObj.setBlockToAir(x, y, zx);
                     ExplosionVNT vnt = new ExplosionVNT(this.worldObj, x, y, zx, 3.0F, null);
                     vnt.setBlockAllocator(new BlockAllocatorStandard());
                     vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(new BlockMutatorFire()));
                     vnt.setEntityProcessor(new EntityProcessorStandard().allowSelfDamage());
                     vnt.setPlayerProcessor(new PlayerProcessorStandard());
                     vnt.setSFX(new ExplosionEffectStandard());
                     vnt.explode();
                  }

                  this.beamLength = i;
                  break;
               }
            }

            double blx = Math.min(this.xCoord, this.xCoord + dir.offsetX * this.beamLength) + 0.2;
            double bux = Math.max(this.xCoord, this.xCoord + dir.offsetX * this.beamLength) + 0.8;
            double bly = Math.min(this.yCoord, 1 + this.yCoord + dir.offsetY * this.beamLength) + 0.2;
            double buy = Math.max(this.yCoord, 1 + this.yCoord + dir.offsetY * this.beamLength) + 0.8;
            double blz = Math.min(this.zCoord, this.zCoord + dir.offsetZ * this.beamLength) + 0.2;
            double buz = Math.max(this.zCoord, this.zCoord + dir.offsetZ * this.beamLength) + 0.8;

            for (EntityLivingBase entity : this.worldObj
               .getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(blx, bly, blz, bux, buy, buz))) {
               ExplosionVNT vnt = new ExplosionVNT(this.worldObj, entity.posX - dir.offsetX, entity.posY + 1.5, entity.posZ - dir.offsetZ, 3.0F, null);
               vnt.setBlockAllocator(new BlockAllocatorStandard());
               vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(new BlockMutatorFire()));
               vnt.setEntityProcessor(new EntityProcessorStandard().withDamageMod(new CustomDamageHandlerDyson(energyOutput)));
               vnt.setPlayerProcessor(new PlayerProcessorStandard());
               vnt.setSFX(new ExplosionEffectStandard());
               vnt.explode();
            }
         }

         this.networkPackNT(250);
      } else if (this.isReceiving) {
         if (this.audio == null) {
            this.audio = MainRegistry.proxy
               .getLoopedSound("hbmhashup:block.dysonBeam", this.xCoord + dir.offsetX * 8, this.yCoord, this.zCoord + dir.offsetZ * 8, 0.75F, 20.0F, 1.0F, 20);
            this.audio.startSound();
         }

         this.audio.keepAlive();
         this.audio.updatePitch(0.85F);
         if (this.worldObj.rand.nextInt(10) == 0) {
            com.hbm.hashup.space.util.SpaceParticleUtil.spawnFlare(
               this.worldObj,
               this.xCoord - 5 + this.worldObj.rand.nextDouble() * 10.0,
               this.yCoord + 11,
               this.zCoord - 5 + this.worldObj.rand.nextDouble() * 10.0,
               0.0,
               0.1 + this.worldObj.rand.nextFloat() * 0.1,
               0.0,
               4.0F + this.worldObj.rand.nextFloat() * 2.0F
            );
         }
      } else if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isReceiving);
      buf.writeInt(this.swarmId);
      buf.writeInt(this.swarmCount);
      buf.writeInt(this.swarmConsumers);
      buf.writeInt(this.beamLength);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isReceiving = buf.readBoolean();
      this.swarmId = buf.readInt();
      this.swarmCount = buf.readInt();
      this.swarmConsumers = buf.readInt();
      this.beamLength = buf.readInt();
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 25, this.yCoord, this.zCoord - 25, this.xCoord + 25, this.yCoord + 19, this.zCoord + 25);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   public static void runTests() {
      for (int i = 1; i < 5000; i *= 2) {
         MainRegistry.logger.info(i + " dyson swarm members produces: " + SpaceMath.getShortNumber(getEnergyOutput(i) * 20L) + "HE/s");
      }
   }
}
