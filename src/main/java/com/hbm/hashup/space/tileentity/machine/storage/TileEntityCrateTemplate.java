// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/storage/TileEntityCrateTemplate.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine.storage;

import com.hbm.hashup.space.inventory.container.ContainerCrateTemplate;
import com.hbm.hashup.space.inventory.gui.GUICrateTemplate;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.world.World;
import com.hbm.tileentity.machine.storage.TileEntityCrateBase;

public class TileEntityCrateTemplate extends TileEntityCrateBase {
   public TileEntityCrateTemplate() {
      super(27);
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : "container.crateTemplate";
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCrateTemplate(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICrateTemplate(player.inventory, this);
   }
}
