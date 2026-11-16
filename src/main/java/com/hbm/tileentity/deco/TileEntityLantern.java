package com.hbm.tileentity.deco;

import com.hbm.entity.mob.glyphid.EntityGlyphid;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityLantern extends TileEntity {
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 20L == 0L) {
         for (EntityGlyphid glyphid : this.worldObj
            .getEntitiesWithinAABB(
               EntityGlyphid.class,
               AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 5.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 5.5, this.zCoord + 0.5)
                  .expand(7.5, 7.5, 7.5)
            )) {
            glyphid.addPotionEffect(new PotionEffect(Potion.blindness.id, 100, 0));
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 6, this.zCoord + 1);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
