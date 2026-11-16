package com.hbm.items.tool;

import api.hbm.block.IToolable;
import com.hbm.entity.mob.glyphid.EntityGlyphidNuclear;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ItemModDefuser;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ItemDefuser extends ItemTooling {
   public ItemDefuser(IToolable.ToolType type, int durability) {
      super(type, durability);
   }

   public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase entity) {
      if (entity instanceof EntityCreeper) {
         return ItemModDefuser.castrateCreeper((EntityCreeper)entity, player, true);
      } else if (entity instanceof EntityGlyphidNuclear) {
         EntityGlyphidNuclear john = (EntityGlyphidNuclear)entity;
         if (!player.worldObj.isRemote && john.deathTicks > 0) {
            john.setDead();
            ExplosionVNT vnt = new ExplosionVNT(john.worldObj, john.posX, john.posY, john.posZ, 5.0F, john);
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 20.0F).setupPiercing(10.0F, 0.2F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
            vnt.explode();
            ConfettiUtil.gib(john);
            john.entityDropItem(OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_DEMO), 1.5F);
         }

         return true;
      } else {
         return false;
      }
   }
}
