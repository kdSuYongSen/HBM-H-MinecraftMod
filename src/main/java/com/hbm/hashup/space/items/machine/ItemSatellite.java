// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/items/machine/ItemSatellite.java（1:1，仅重写包名）
package com.hbm.hashup.space.items.machine;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import com.hbm.hashup.space.content.SpaceItems;

public class ItemSatellite extends SpaceItemCustomMissilePart implements ISatChip {
   private boolean canLaunchByHand;

   public ItemSatellite() {
      this(16000);
   }

   public ItemSatellite(int mass) {
      this.makeWarhead(SpaceItemCustomMissilePart.WarheadType.SATELLITE, 15.0F, mass, SpaceItemCustomMissilePart.PartSize.SIZE_20);
      if (mass <= 16000) {
         this.canLaunchByHand = true;
      }
   }

   public ItemSatellite(int mass, SpaceItemCustomMissilePart.WarheadType type) {
      this.makeWarhead(type, 15.0F, mass, SpaceItemCustomMissilePart.PartSize.SIZE_20);
   }

   @Override
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      super.addInformation(itemstack, player, list, bool);
      list.add(I18nUtil.resolveKey("item.sat.desc.frequency") + ": " + this.getFreq(itemstack));
      if (this == ModItems.sat_foeq) {
         list.add(I18nUtil.resolveKey("item.sat.desc.foeq"));
      }

      if (this == ModItems.sat_gerald) {
         list.add(I18nUtil.resolveKey("item.sat.desc.gerald.single_use"));
         list.add(I18nUtil.resolveKey("item.sat.desc.gerald.orbital_module"));
         list.add(I18nUtil.resolveKey("item.sat.desc.gerald.melter"));
      }

      if (this == ModItems.sat_laser) {
         list.add(I18nUtil.resolveKey("item.sat.desc.laser"));
      }

      if (this == ModItems.sat_mapper) {
         list.add(I18nUtil.resolveKey("item.sat.desc.mapper"));
      }

      if (this == ModItems.sat_miner) {
         list.add(I18nUtil.resolveKey("item.sat.desc.miner"));
      }

      if (this == ModItems.sat_lunar_miner) {
         list.add(I18nUtil.resolveKey("item.sat.desc.lunar_miner"));
      }

      if (this == ModItems.sat_radar) {
         list.add(I18nUtil.resolveKey("item.sat.desc.radar"));
      }

      if (this == ModItems.sat_resonator) {
         list.add(I18nUtil.resolveKey("item.sat.desc.resonator"));
      }

      if (this == ModItems.sat_scanner) {
         list.add(I18nUtil.resolveKey("item.sat.desc.scanner"));
      }

      if (this == SpaceItems.sat_war) {
         list.add(I18nUtil.resolveKey("item.sat.desc.war"));
      }

      if (this == SpaceItems.sat_dyson_relay) {
         list.add(I18nUtil.resolveKey("item.sat.desc.dyson_relay"));
      }

      if (this.canLaunchByHand) {
         list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("item.sat.desc.launch_by_hand"));
         if (CelestialBody.inOrbit(player.worldObj)) {
            list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.sat.desc.deploy_orbit"));
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!this.canLaunchByHand) {
         return stack;
      } else if (!CelestialBody.inOrbit(world)) {
         return stack;
      } else {
         if (!world.isRemote) {
            int targetDimensionId = CelestialBody.getTarget(world, (int)player.posX, (int)player.posZ).body.dimensionId;
            WorldServer targetWorld = DimensionManager.getWorld(targetDimensionId);
            if (targetWorld == null) {
               DimensionManager.initDimension(targetDimensionId);
               targetWorld = DimensionManager.getWorld(targetDimensionId);
               if (targetWorld == null) {
                  return stack;
               }
            }

            Satellite.orbit(targetWorld, Satellite.getIDFromItem(stack.getItem()), this.getFreq(stack), player.posX, player.posY, player.posZ);
            player.addChatMessage(new ChatComponentText("Satellite launched successfully!"));
         }

         stack.stackSize--;
         return stack;
      }
   }
}
