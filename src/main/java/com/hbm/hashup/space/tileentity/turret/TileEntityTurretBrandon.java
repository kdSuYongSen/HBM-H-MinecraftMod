// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/turret/TileEntityTurretBrandon.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.turret;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.world.World;
import com.hbm.tileentity.turret.TileEntityTurretBaseNT;

public class TileEntityTurretBrandon extends TileEntityTurretBaseNT {
   @Override
   public long getMaxPower() {
      return 0L;
   }

   @Override
   public void updateFiringTick() {
   }

   /**
    * 本分支的 TileEntityTurretBaseNT 把 getBaseDamage() 声明成抽象方法，Space 版没有；
    * Brandon 是纯展示炮塔（不装弹、不开火），伤害路径永远走不到，返回 0 即可。
    */
   @Override
   public float getBaseDamage() {
      return 0.0F;
   }

   @Override
   protected List<Integer> getAmmoList() {
      return null;
   }

   @Override
   public String getName() {
      return null;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }
}
