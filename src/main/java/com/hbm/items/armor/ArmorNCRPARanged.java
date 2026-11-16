package com.hbm.items.armor;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.XFactoryPA;
import com.hbm.items.weapon.sedna.factory.XFactoryRocket;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ArmorNCRPARanged implements IPARanged {
   public static MagazineBelt rocketSteerMag = new MagazineBelt();
   public static MagazineBelt rocketMag = new MagazineBelt();

   @Override
   public void clickPrimary(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
      fireRocket(stack, ctx, true);
   }

   @Override
   public void clickSecondary(ItemStack stack, ItemGunBaseNT.LambdaContext ctx) {
      fireRocket(stack, ctx, false);
   }

   public static void fireRocket(ItemStack stack, ItemGunBaseNT.LambdaContext ctx, boolean steer) {
      EntityPlayer player = ctx.getPlayer();
      ItemGunBaseNT.GunState state = ItemGunBaseNT.getState(stack, 0);
      MagazineBelt mag = steer ? rocketSteerMag : rocketMag;
      if (state == ItemGunBaseNT.GunState.IDLE) {
         if (mag.acceptedBullets.isEmpty()) {
            mag.addConfigs(steer ? XFactoryRocket.rocket_ncrpa_steer : XFactoryRocket.rocket_ncrpa);
         }

         BulletConfig cfg = mag.getType(stack, player.inventory);
         int amount = mag.getAmount(stack, player.inventory);
         if (amount > 0) {
            mag.useUpAmmo(stack, player.inventory, 1);
            EntityBulletBaseMK4 mk4 = new EntityBulletBaseMK4(
               player, cfg, XFactoryPA.RANGED_NCRPA_DAMAGE.get(), 0.0F, 0.25F * (player.getRNG().nextBoolean() ? -1 : 1), 0.0, 0.0
            );
            player.worldObj.spawnEntityInWorld(mk4);
            ItemGunBaseNT.setState(stack, 0, ItemGunBaseNT.GunState.COOLDOWN);
            ItemGunBaseNT.setTimer(stack, 0, 10);
            player.worldObj.playSoundAtEntity(player, "hbm:weapon.rpgShoot", 0.5F, 0.9F + player.getRNG().nextFloat() * 0.2F);
            player.inventoryContainer.detectAndSendChanges();
         } else {
            ItemGunBaseNT.setState(stack, 0, ItemGunBaseNT.GunState.COOLDOWN);
            ItemGunBaseNT.setTimer(stack, 0, 10);
            player.worldObj.playSoundAtEntity(player, "hbm:weapon.reload.dryFireClick", 1.0F, 1.0F);
         }
      }
   }
}
