package com.hbm.items.armor;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.render.model.ModelArmorWings;
import com.hbm.util.ArmorUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class WingsMurk extends JetpackBase {
   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
      return ResourceManager.wings_murk.toString();
   }

   @SideOnly(Side.CLIENT)
   @Override
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (armorSlot == 1) {
         if (this.cachedModel == null) {
            this.cachedModel = new ModelArmorWings(this == ModItems.wings_murk ? 0 : 1);
         }

         return this.cachedModel;
      } else {
         return null;
      }
   }

   public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
      if (!player.onGround) {
         ArmorUtil.resetFlightTime(player);
         if (player.fallDistance > 0.0F) {
            player.fallDistance = 0.0F;
         }

         if (this == ModItems.wings_limp) {
            if (player.motionY < -0.4) {
               player.motionY = -0.4;
            }

            if (player.isSneaking() && player.motionY < -0.08) {
               double mo = player.motionY * -0.2;
               player.motionY += mo;
               Vec3 vec = player.getLookVec();
               vec.xCoord *= mo;
               vec.yCoord *= mo;
               vec.zCoord *= mo;
               player.motionX = player.motionX + vec.xCoord;
               player.motionY = player.motionY + vec.yCoord;
               player.motionZ = player.motionZ + vec.zCoord;
            }
         }

         HbmPlayerProps props = HbmPlayerProps.getData(player);
         if (this == ModItems.wings_murk) {
            if (props.isJetpackActive()) {
               if (player.isSneaking()) {
                  if (player.motionY < -1.0) {
                     player.motionY += 0.4;
                  } else if (player.motionY < -0.1) {
                     player.motionY += 0.2;
                  } else if (player.motionY < 0.0) {
                     player.motionY = 0.0;
                  } else if (player.motionY > 1.0) {
                     player.motionY -= 0.4;
                  } else if (player.motionY > 0.1) {
                     player.motionY -= 0.2;
                  } else if (player.motionY > 0.0) {
                     player.motionY = 0.0;
                  }
               } else if (player.motionY < 0.6) {
                  player.motionY += 0.2;
               } else {
                  player.motionY = 0.8;
               }
            } else if (props.enableBackpack && !player.isSneaking()) {
               if (player.motionY < -1.0) {
                  player.motionY += 0.4;
               } else if (player.motionY < -0.1) {
                  player.motionY += 0.2;
               } else if (player.motionY < 0.0) {
                  player.motionY = 0.0;
               }
            }

            if (props.enableBackpack) {
               Vec3 orig = player.getLookVec();
               Vec3 look = Vec3.createVectorHelper(orig.xCoord, 0.0, orig.zCoord).normalize();
               double mod = player.isSprinting() ? 1.0 : 0.25;
               if (player.moveForward != 0.0F) {
                  player.motionX = player.motionX + look.xCoord * 0.35 * player.moveForward * mod;
                  player.motionZ = player.motionZ + look.zCoord * 0.35 * player.moveForward * mod;
               }

               if (player.moveStrafing != 0.0F) {
                  look.rotateAroundY((float) (Math.PI / 2));
                  player.motionX = player.motionX + look.xCoord * 0.15 * player.moveStrafing * mod;
                  player.motionZ = player.motionZ + look.zCoord * 0.15 * player.moveStrafing * mod;
               }
            }
         }
      }
   }
}
