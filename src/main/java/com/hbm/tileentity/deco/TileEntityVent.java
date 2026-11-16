package com.hbm.tileentity.deco;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.particle.EntityChlorineFX;
import com.hbm.entity.particle.EntityCloudFX;
import com.hbm.entity.particle.EntityPinkCloudFX;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;

public class TileEntityVent extends TileEntity {
   Random rand = new Random();

   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)) {
         Block b = this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord);
         if (b == ModBlocks.vent_chlorine) {
            double x = this.rand.nextGaussian() * 1.5;
            double y = this.rand.nextGaussian() * 1.5;
            double z = this.rand.nextGaussian() * 1.5;
            if (!this.worldObj.getBlock(this.xCoord + (int)x, this.yCoord + (int)y, this.zCoord + (int)z).isNormalCube()) {
               this.worldObj
                  .spawnEntityInWorld(
                     new EntityChlorineFX(this.worldObj, this.xCoord + (int)x, this.yCoord + (int)y, this.zCoord + (int)z, x / 2.0, y / 2.0, z / 2.0)
                  );
            }
         }

         if (b == ModBlocks.vent_cloud) {
            double x = this.rand.nextGaussian() * 1.75;
            double y = this.rand.nextGaussian() * 1.75;
            double z = this.rand.nextGaussian() * 1.75;
            if (!this.worldObj.getBlock(this.xCoord + (int)x, this.yCoord + (int)y, this.zCoord + (int)z).isNormalCube()) {
               this.worldObj
                  .spawnEntityInWorld(
                     new EntityCloudFX(this.worldObj, this.xCoord + (int)x, this.yCoord + (int)y, this.zCoord + (int)z, x / 2.0, y / 2.0, z / 2.0)
                  );
            }
         }

         if (b == ModBlocks.vent_pink_cloud) {
            double x = this.rand.nextGaussian() * 2.0;
            double y = this.rand.nextGaussian() * 2.0;
            double z = this.rand.nextGaussian() * 2.0;
            if (!this.worldObj.getBlock(this.xCoord + (int)x, this.yCoord + (int)y, this.zCoord + (int)z).isNormalCube()) {
               this.worldObj
                  .spawnEntityInWorld(
                     new EntityPinkCloudFX(this.worldObj, this.xCoord + (int)x, this.yCoord + (int)y, this.zCoord + (int)z, x / 2.0, y / 2.0, z / 2.0)
                  );
            }
         }
      }
   }
}
