package com.hbm.tileentity.bomb;

import com.hbm.blocks.bomb.Landmine;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityLandmine extends TileEntity {
   private boolean isPrimed = false;
   public boolean waitingForPlayer = false;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         Block block = this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord);
         if (block instanceof Landmine) {
            Landmine landmine = (Landmine)block;
            double range = landmine.range;
            double height = landmine.height;
            if (this.waitingForPlayer) {
               range = 25.0;
               height = 25.0;
            } else if (!this.isPrimed) {
               range *= 2.0;
               height *= 2.0;
            }

            if (this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 1, this.zCoord)) {
               for (Entity entity : this.worldObj
                  .getEntitiesWithinAABB(
                     Entity.class,
                     AxisAlignedBB.getBoundingBox(
                        this.xCoord - range,
                        this.yCoord - height,
                        this.zCoord - range,
                        this.xCoord + range + 1.0,
                        this.yCoord + height,
                        this.zCoord + range + 1.0
                     )
                  )) {
                  if (!entity.isCreatureType(EnumCreatureType.waterCreature, false) && !entity.isCreatureType(EnumCreatureType.ambient, false)) {
                     if (this.waitingForPlayer) {
                        if (entity instanceof EntityPlayer) {
                           this.waitingForPlayer = false;
                           return;
                        }
                     } else if (entity instanceof EntityLivingBase) {
                        if (this.isPrimed) {
                           landmine.explode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
                           if (entity instanceof EntityPlayer) {
                              ((EntityPlayer)entity).addStat(MainRegistry.statMines, 1);
                           }
                        }

                        return;
                     }
                  }
               }

               if (!this.isPrimed && !this.waitingForPlayer) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.fstbmbStart", 3.0F, 1.0F);
                  this.isPrimed = true;
               }
            }
         }
      }
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isPrimed = nbt.getBoolean("primed");
      this.waitingForPlayer = nbt.getBoolean("waiting");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("primed", this.isPrimed);
      nbt.setBoolean("waiting", this.waitingForPlayer);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
