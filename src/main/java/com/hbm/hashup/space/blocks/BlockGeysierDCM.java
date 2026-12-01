// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockGeysierDCM.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockGeysierDCM extends BlockContainer {
   public BlockGeysierDCM(Material rock) {
      super(rock);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockGeysierDCM.TileEntityDCM();
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public static class TileEntityDCM extends TileEntity {
      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            NBTTagCompound data = new NBTTagCompound();
            data.setDouble("posX", this.xCoord + 0.5);
            data.setDouble("posY", this.yCoord + 0);
            data.setDouble("posZ", this.zCoord + 0.5);
            data.setString("type", "missileContrail");
            data.setFloat("scale", 1.5F);
            data.setDouble("moX", 0.0);
            data.setDouble("moY", 4.0);
            data.setDouble("moZ", 0.0);
            data.setInteger("maxAge", 100 + this.worldObj.rand.nextInt(20));
            data.setInteger("color", 10803165);
            MainRegistry.proxy.effectNT(data);
            this.vapor();
         }
      }

      public AxisAlignedBB getRenderBoundingBox() {
         return TileEntity.INFINITE_EXTENT_AABB;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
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
                  && e.attackEntityFrom(ModDamageSource.acid, MathHelper.clamp_float(((EntityLivingBase)e).getMaxHealth() * 0.1F, 3.0F, 20.0F))) {
                  this.worldObj.playSoundAtEntity(e, "random.fizz", 1.0F, 1.0F);
               }
            }
         }
      }
   }
}
