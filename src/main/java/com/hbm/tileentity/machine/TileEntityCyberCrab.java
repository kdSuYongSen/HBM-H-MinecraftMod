package com.hbm.tileentity.machine;

import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.entity.mob.EntityTeslaCrab;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityCyberCrab extends TileEntity {
   int age = 0;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.age++;
         if (this.age > 200
            && this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord) == Blocks.air
            && this.worldObj.getClosestPlayer(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 25.0) != null) {
            List<Entity> entities = (List<Entity>)(List) this.worldObj
               .getEntitiesWithinAABB(
                  EntityCyberCrab.class,
                  AxisAlignedBB.getBoundingBox(this.xCoord - 5, this.yCoord - 2, this.zCoord - 5, this.xCoord + 6, this.yCoord + 4, this.zCoord + 6)
               );
            if (entities.size() < 5) {
               EntityCyberCrab crab;
               if (this.worldObj.rand.nextInt(5) == 0) {
                  crab = new EntityTeslaCrab(this.worldObj);
               } else {
                  crab = new EntityCyberCrab(this.worldObj);
               }

               crab.setPosition(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5);
               this.worldObj.spawnEntityInWorld(crab);
            }

            this.age = 0;
         }
      }
   }
}
