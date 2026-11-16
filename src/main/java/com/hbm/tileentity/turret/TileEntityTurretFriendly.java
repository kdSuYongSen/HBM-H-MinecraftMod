package com.hbm.tileentity.turret;

import com.hbm.handler.CasingEjector;
import com.hbm.inventory.gui.GUITurretFriendly;
import com.hbm.items.weapon.sedna.factory.XFactory556mm;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class TileEntityTurretFriendly extends TileEntityTurretChekhov {
   static List<Integer> configs = new ArrayList<>();
   protected static CasingEjector ejector = new CasingEjector().setMotion(-0.3, 0.6, 0.0).setAngleRange(0.02F, 0.05F);

   @Override
   protected List<Integer> getAmmoList() {
      return configs;
   }

   @Override
   public String getName() {
      return "container.turretFriendly";
   }

   @Override
   public int getDelay() {
      return 5;
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_FRIENDLY_DAMAGE.get();
   }

   @Override
   protected CasingEjector getEjector() {
      return ejector;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretFriendly(player.inventory, this);
   }

   static {
      configs.add(XFactory556mm.r556_sp.id);
      configs.add(XFactory556mm.r556_fmj.id);
      configs.add(XFactory556mm.r556_jhp.id);
      configs.add(XFactory556mm.r556_ap.id);
   }
}
