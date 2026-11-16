package com.hbm.blocks.machine;

import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class FloodlightBeam extends BlockBeamBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      return new FloodlightBeam.TileEntityFloodlightBeam();
   }

   public static class TileEntityFloodlightBeam extends TileEntity {
      public Floodlight.TileEntityFloodlight cache;
      public int sourceX;
      public int sourceY;
      public int sourceZ;
      public int index;

      public void updateEntity() {
         if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 5L == 0L) {
            if (this.cache == null && this.worldObj.getChunkProvider().chunkExists(this.sourceX >> 4, this.sourceZ >> 4)) {
               TileEntity tile = this.worldObj.getTileEntity(this.sourceX, this.sourceY, this.sourceZ);
               if (tile instanceof Floodlight.TileEntityFloodlight) {
                  this.cache = (Floodlight.TileEntityFloodlight)tile;
               } else {
                  this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, Blocks.air, 0, 2);
               }
            }

            if (this.cache != null
                  && (
                     this.cache.isInvalid() || !this.cache.isOn || !new BlockPos(this.xCoord, this.yCoord, this.zCoord).equals(this.cache.lightPos[this.index])
                  )
               || this.sourceY == 0) {
               this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, Blocks.air, 0, 2);
            }
         }
      }

      public void setSource(Floodlight.TileEntityFloodlight floodlight, int x, int y, int z, int i) {
         this.cache = floodlight;
         this.sourceX = x;
         this.sourceY = y;
         this.sourceZ = z;
         this.index = i;
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.sourceX = nbt.getInteger("sourceX");
         this.sourceY = nbt.getInteger("sourceY");
         this.sourceZ = nbt.getInteger("sourceZ");
         this.index = nbt.getInteger("index");
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("sourceX", this.sourceX);
         nbt.setInteger("sourceY", this.sourceY);
         nbt.setInteger("sourceZ", this.sourceZ);
         nbt.setInteger("index", this.index);
      }
   }
}
