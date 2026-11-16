package com.hbm.inventory.gui;

import com.hbm.tileentity.turret.TileEntityTurretBaseNT;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GUITurretMaxwell extends GUITurretBase {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/gui_turret_maxwell.png");

   public GUITurretMaxwell(InventoryPlayer invPlayer, TileEntityTurretBaseNT tedf) {
      super(invPlayer, tedf);
   }

   @Override
   protected ResourceLocation getTexture() {
      return texture;
   }
}
