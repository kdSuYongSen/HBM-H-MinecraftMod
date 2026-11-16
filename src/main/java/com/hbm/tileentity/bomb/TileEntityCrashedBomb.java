package com.hbm.tileentity.bomb;

import com.hbm.blocks.bomb.BlockCrashedBomb;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.function.BiConsumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityCrashedBomb extends TileEntity {
   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 2L == 0L) {
         BlockCrashedBomb.EnumDudType type = EnumUtil.grabEnumSafely(BlockCrashedBomb.EnumDudType.class, this.getBlockMetadata());
         if (type == BlockCrashedBomb.EnumDudType.BALEFIRE) {
            this.affectEntities(
               (entity, intensity) -> ContaminationUtil.contaminate(
                  entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 1.0F * intensity
               ),
               15.0
            );
         }

         if (type == BlockCrashedBomb.EnumDudType.NUKE) {
            this.affectEntities(
               (entity, intensity) -> ContaminationUtil.contaminate(
                  entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 0.25F * intensity
               ),
               10.0
            );
         }

         if (type == BlockCrashedBomb.EnumDudType.SALTED) {
            this.affectEntities(
               (entity, intensity) -> ContaminationUtil.contaminate(
                  entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 0.5F * intensity
               ),
               10.0
            );
         }
      }
   }

   public void affectEntities(BiConsumer<EntityLivingBase, Float> effect, double range) {
      for (EntityLivingBase entity : this.worldObj
         .getEntitiesWithinAABB(
            EntityLivingBase.class,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
               .expand(range, range, range)
         )) {
         double dist = Math.sqrt(this.getDistanceFrom(entity.posX, entity.posY + entity.height / 2.0F, entity.posZ));
         if (!(dist > range)) {
            float intensity = (float)(1.0 - dist / range);
            effect.accept(entity, intensity);
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
