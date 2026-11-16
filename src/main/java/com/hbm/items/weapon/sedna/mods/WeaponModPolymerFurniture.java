package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import java.util.function.BiConsumer;
import net.minecraft.item.ItemStack;

public class WeaponModPolymerFurniture extends WeaponModBase {
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_G3 = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.125), (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.125)
   );

   public WeaponModPolymerFurniture(int id) {
      super(id, "FURNITURE");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return (T)(key == "CON_ONRECOIL" ? LAMBDA_RECOIL_G3 : base);
   }
}
