package com.hbm.util;

import api.hbm.item.IGasMask;
import com.hbm.handler.ArmorModHandler;
import com.hbm.handler.HazmatRegistry;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.potion.HbmPotion;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.ForgeEventFactory;

public class ArmorUtil {
   public static List<Tuple.Pair<Item, ArmorRegistry.HazardClass[]>> external = new ArrayList<>();
   public static ArmorRegistry.HazardClass[] FULL_NO_LIGHT = new ArmorRegistry.HazardClass[]{
      ArmorRegistry.HazardClass.PARTICLE_COARSE,
      ArmorRegistry.HazardClass.PARTICLE_FINE,
      ArmorRegistry.HazardClass.GAS_LUNG,
      ArmorRegistry.HazardClass.BACTERIA,
      ArmorRegistry.HazardClass.GAS_BLISTERING,
      ArmorRegistry.HazardClass.GAS_MONOXIDE,
      ArmorRegistry.HazardClass.SAND
   };
   public static ArmorRegistry.HazardClass[] FULL_PACKAGE = new ArmorRegistry.HazardClass[]{
      ArmorRegistry.HazardClass.PARTICLE_COARSE,
      ArmorRegistry.HazardClass.PARTICLE_FINE,
      ArmorRegistry.HazardClass.GAS_LUNG,
      ArmorRegistry.HazardClass.BACTERIA,
      ArmorRegistry.HazardClass.GAS_BLISTERING,
      ArmorRegistry.HazardClass.GAS_MONOXIDE,
      ArmorRegistry.HazardClass.LIGHT,
      ArmorRegistry.HazardClass.SAND
   };
   public static final String[] metals = new String[]{
      "chainmail",
      "iron",
      "silver",
      "gold",
      "platinum",
      "tin",
      "lead",
      "liquidator",
      "schrabidium",
      "euphemium",
      "steel",
      "cmb",
      "titanium",
      "alloy",
      "copper",
      "bronze",
      "electrum",
      "t45",
      "t51",
      "bj",
      "starmetal",
      "hazmat",
      "rubber",
      "hev",
      "ajr",
      "rpa",
      "spacesuit"
   };
   public static final String FILTERK_KEY = "hfrFilter";

   public static void register() {
      ArmorRegistry.registerHazard(
         ModItems.gas_mask_filter,
         ArmorRegistry.HazardClass.PARTICLE_COARSE,
         ArmorRegistry.HazardClass.PARTICLE_FINE,
         ArmorRegistry.HazardClass.GAS_LUNG,
         ArmorRegistry.HazardClass.GAS_BLISTERING,
         ArmorRegistry.HazardClass.BACTERIA
      );
      ArmorRegistry.registerHazard(ModItems.gas_mask_filter_mono, ArmorRegistry.HazardClass.PARTICLE_COARSE, ArmorRegistry.HazardClass.GAS_MONOXIDE);
      ArmorRegistry.registerHazard(
         ModItems.gas_mask_filter_combo,
         ArmorRegistry.HazardClass.PARTICLE_COARSE,
         ArmorRegistry.HazardClass.PARTICLE_FINE,
         ArmorRegistry.HazardClass.GAS_LUNG,
         ArmorRegistry.HazardClass.GAS_BLISTERING,
         ArmorRegistry.HazardClass.BACTERIA,
         ArmorRegistry.HazardClass.GAS_MONOXIDE
      );
      ArmorRegistry.registerHazard(ModItems.gas_mask_filter_rag, ArmorRegistry.HazardClass.PARTICLE_COARSE);
      ArmorRegistry.registerHazard(ModItems.gas_mask_filter_piss, ArmorRegistry.HazardClass.PARTICLE_COARSE, ArmorRegistry.HazardClass.GAS_LUNG);
      ArmorRegistry.registerHazard(ModItems.gas_mask, ArmorRegistry.HazardClass.SAND, ArmorRegistry.HazardClass.LIGHT);
      ArmorRegistry.registerHazard(ModItems.gas_mask_m65, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.mask_rag, ArmorRegistry.HazardClass.PARTICLE_COARSE);
      ArmorRegistry.registerHazard(ModItems.mask_piss, ArmorRegistry.HazardClass.PARTICLE_COARSE, ArmorRegistry.HazardClass.GAS_LUNG);
      ArmorRegistry.registerHazard(ModItems.goggles, ArmorRegistry.HazardClass.LIGHT, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.ashglasses, ArmorRegistry.HazardClass.LIGHT, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.attachment_mask, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.asbestos_helmet, ArmorRegistry.HazardClass.SAND, ArmorRegistry.HazardClass.LIGHT);
      ArmorRegistry.registerHazard(ModItems.hazmat_helmet, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.hazmat_helmet_red, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.hazmat_helmet_grey, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.hazmat_paa_helmet, ArmorRegistry.HazardClass.LIGHT, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(ModItems.liquidator_helmet, ArmorRegistry.HazardClass.LIGHT, ArmorRegistry.HazardClass.SAND);
      ArmorRegistry.registerHazard(
         ModItems.schrabidium_helmet,
         ArmorRegistry.HazardClass.PARTICLE_COARSE,
         ArmorRegistry.HazardClass.PARTICLE_FINE,
         ArmorRegistry.HazardClass.GAS_LUNG,
         ArmorRegistry.HazardClass.BACTERIA,
         ArmorRegistry.HazardClass.GAS_BLISTERING,
         ArmorRegistry.HazardClass.GAS_MONOXIDE,
         ArmorRegistry.HazardClass.LIGHT,
         ArmorRegistry.HazardClass.SAND
      );
      ArmorRegistry.registerHazard(
         ModItems.euphemium_helmet,
         ArmorRegistry.HazardClass.PARTICLE_COARSE,
         ArmorRegistry.HazardClass.PARTICLE_FINE,
         ArmorRegistry.HazardClass.GAS_LUNG,
         ArmorRegistry.HazardClass.BACTERIA,
         ArmorRegistry.HazardClass.GAS_BLISTERING,
         ArmorRegistry.HazardClass.GAS_MONOXIDE,
         ArmorRegistry.HazardClass.LIGHT,
         ArmorRegistry.HazardClass.SAND
      );

      for (Tuple.Pair<Item, ArmorRegistry.HazardClass[]> pair : external) {
         ArmorRegistry.registerHazard(pair.getKey(), pair.getValue());
      }

      registerIfExists(
         "gregtech",
         "gt.armor.hazmat.universal.head",
         ArmorRegistry.HazardClass.PARTICLE_COARSE,
         ArmorRegistry.HazardClass.PARTICLE_FINE,
         ArmorRegistry.HazardClass.GAS_LUNG,
         ArmorRegistry.HazardClass.BACTERIA,
         ArmorRegistry.HazardClass.GAS_BLISTERING,
         ArmorRegistry.HazardClass.GAS_MONOXIDE,
         ArmorRegistry.HazardClass.LIGHT,
         ArmorRegistry.HazardClass.SAND
      );
      registerIfExists(
         "gregtech",
         "gt.armor.hazmat.biochemgas.head",
         ArmorRegistry.HazardClass.PARTICLE_COARSE,
         ArmorRegistry.HazardClass.PARTICLE_FINE,
         ArmorRegistry.HazardClass.GAS_LUNG,
         ArmorRegistry.HazardClass.BACTERIA,
         ArmorRegistry.HazardClass.GAS_BLISTERING,
         ArmorRegistry.HazardClass.GAS_MONOXIDE,
         ArmorRegistry.HazardClass.LIGHT,
         ArmorRegistry.HazardClass.SAND
      );
      registerIfExists(
         "gregtech",
         "gt.armor.hazmat.radiation.head",
         ArmorRegistry.HazardClass.PARTICLE_COARSE,
         ArmorRegistry.HazardClass.PARTICLE_FINE,
         ArmorRegistry.HazardClass.GAS_LUNG,
         ArmorRegistry.HazardClass.BACTERIA,
         ArmorRegistry.HazardClass.GAS_BLISTERING,
         ArmorRegistry.HazardClass.GAS_MONOXIDE,
         ArmorRegistry.HazardClass.LIGHT,
         ArmorRegistry.HazardClass.SAND
      );
   }

   private static void registerIfExists(String domain, String name, ArmorRegistry.HazardClass... classes) {
      Item item = Compat.tryLoadItem(domain, name);
      if (item != null) {
         ArmorRegistry.registerHazard(item, classes);
      }
   }

   public static boolean checkArmor(EntityLivingBase entity, Item... armor) {
      for (int i = 0; i < 4; i++) {
         if (!checkArmorPiece(entity, armor[i], 3 - i)) {
            return false;
         }
      }

      return true;
   }

   public static boolean checkArmorPiece(EntityLivingBase entity, Item armor, int slot) {
      return !checkArmorNull(entity, slot) && entity.getEquipmentInSlot(slot + 1).getItem() == armor;
   }

   public static boolean checkArmorNull(EntityLivingBase player, int slot) {
      return player.getEquipmentInSlot(slot + 1) == null;
   }

   public static void damageSuit(EntityLivingBase entity, int slot, int amount) {
      if (entity.getEquipmentInSlot(slot + 1) != null) {
         entity.getEquipmentInSlot(slot + 1).damageItem(amount, entity);
         if (entity.getEquipmentInSlot(slot + 1).stackSize == 0) {
            entity.setCurrentItemOrArmor(slot + 1, null);
         }
      }
   }

   public static void resetFlightTime(EntityPlayer player) {
      if (player instanceof EntityPlayerMP) {
         EntityPlayerMP mp = (EntityPlayerMP)player;
         ReflectionHelper.setPrivateValue(NetHandlerPlayServer.class, mp.playerNetServerHandler, 0, new String[]{"floatingTickCount", "field_147365_f"});
      }
   }

   @Deprecated
   public static boolean checkForHazmat(EntityLivingBase player) {
      return checkArmor(player, ModItems.hazmat_helmet, ModItems.hazmat_plate, ModItems.hazmat_legs, ModItems.hazmat_boots)
            || checkArmor(player, ModItems.hazmat_helmet_red, ModItems.hazmat_plate_red, ModItems.hazmat_legs_red, ModItems.hazmat_boots_red)
            || checkArmor(player, ModItems.hazmat_helmet_grey, ModItems.hazmat_plate_grey, ModItems.hazmat_legs_grey, ModItems.hazmat_boots_grey)
            || checkArmor(player, ModItems.schrabidium_helmet, ModItems.schrabidium_plate, ModItems.schrabidium_legs, ModItems.schrabidium_boots)
            || checkForHaz2(player)
         ? true
         : player.isPotionActive(HbmPotion.mutation);
   }

   @Deprecated
   public static boolean checkForHaz2(EntityLivingBase player) {
      return checkArmor(player, ModItems.hazmat_paa_helmet, ModItems.hazmat_paa_plate, ModItems.hazmat_paa_legs, ModItems.hazmat_paa_boots)
         || checkArmor(player, ModItems.liquidator_helmet, ModItems.liquidator_plate, ModItems.liquidator_legs, ModItems.liquidator_boots)
         || checkArmor(player, ModItems.euphemium_helmet, ModItems.euphemium_plate, ModItems.euphemium_legs, ModItems.euphemium_boots)
         || checkArmor(player, ModItems.rpa_helmet, ModItems.rpa_plate, ModItems.rpa_legs, ModItems.rpa_boots)
         || checkArmor(player, ModItems.fau_helmet, ModItems.fau_plate, ModItems.fau_legs, ModItems.fau_boots)
         || checkArmor(player, ModItems.dns_helmet, ModItems.dns_plate, ModItems.dns_legs, ModItems.dns_boots);
   }

   public static boolean checkForAsbestos(EntityLivingBase player) {
      return checkArmor(player, ModItems.asbestos_helmet, ModItems.asbestos_plate, ModItems.asbestos_legs, ModItems.asbestos_boots);
   }

   public static boolean checkForDigamma(EntityPlayer player) {
      if (checkArmor(player, ModItems.fau_helmet, ModItems.fau_plate, ModItems.fau_legs, ModItems.fau_boots)) {
         return true;
      } else {
         return checkArmor(player, ModItems.dns_helmet, ModItems.dns_plate, ModItems.dns_legs, ModItems.dns_boots)
            ? true
            : player.isPotionActive(HbmPotion.stability.id);
      }
   }

   public static boolean checkForDigamma2(EntityPlayer player) {
      if (!checkArmor(player, ModItems.robes_helmet, ModItems.robes_plate, ModItems.robes_legs, ModItems.robes_boots)) {
         return false;
      } else if (!player.isPotionActive(HbmPotion.stability.id)) {
         return false;
      } else {
         for (int i = 0; i < 4; i++) {
            ItemStack armor = player.getCurrentArmor(i);
            if (armor != null && ArmorModHandler.hasMods(armor)) {
               ItemStack[] mods = ArmorModHandler.pryMods(armor);
               if (mods[5] == null || mods[5].getItem() != ModItems.cladding_iron) {
                  return false;
               }
            }
         }

         return player.getMaxHealth() < 3.0F;
      }
   }

   public static boolean checkForFaraday(EntityPlayer player) {
      ItemStack[] armor = player.inventory.armorInventory;
      return armor[0] == null || armor[1] == null || armor[2] == null || armor[3] == null
         ? false
         : isFaradayArmor(armor[0]) && isFaradayArmor(armor[1]) && isFaradayArmor(armor[2]) && isFaradayArmor(armor[3]);
   }

   public static boolean isFaradayArmor(ItemStack item) {
      String name = item.getUnlocalizedName();

      for (String metal : metals) {
         if (name.toLowerCase(Locale.US).contains(metal)) {
            return true;
         }
      }

      return HazmatRegistry.getCladding(item) > 0.0;
   }

   public static boolean checkForFiend(EntityPlayer player) {
      return checkArmorPiece(player, ModItems.jackt, 2) && Library.checkForHeld(player, ModItems.shimmer_sledge);
   }

   public static boolean checkForFiend2(EntityPlayer player) {
      return checkArmorPiece(player, ModItems.jackt2, 2) && Library.checkForHeld(player, ModItems.shimmer_axe);
   }

   public static void installGasMaskFilter(ItemStack mask, ItemStack filter) {
      if (mask != null && filter != null) {
         if (!mask.hasTagCompound()) {
            mask.stackTagCompound = new NBTTagCompound();
         }

         NBTTagCompound attach = new NBTTagCompound();
         filter.writeToNBT(attach);
         mask.stackTagCompound.setTag("hfrFilter", attach);
      }
   }

   public static void removeFilter(ItemStack mask) {
      if (mask != null) {
         if (mask.hasTagCompound()) {
            mask.stackTagCompound.removeTag("hfrFilter");
         }
      }
   }

   public static ItemStack getGasMaskFilterRecursively(ItemStack mask, EntityLivingBase entity) {
      ItemStack filter = getGasMaskFilter(mask);
      if (filter == null && ArmorModHandler.hasMods(mask)) {
         ItemStack[] mods = ArmorModHandler.pryMods(mask);
         if (mods[0] != null && mods[0].getItem() instanceof IGasMask) {
            filter = ((IGasMask)mods[0].getItem()).getFilter(mods[0], entity);
         }
      }

      return filter;
   }

   public static ItemStack getGasMaskFilter(ItemStack mask) {
      if (mask == null) {
         return null;
      } else if (!mask.hasTagCompound()) {
         return null;
      } else {
         NBTTagCompound attach = mask.stackTagCompound.getCompoundTag("hfrFilter");
         return ItemStack.loadItemStackFromNBT(attach);
      }
   }

   public static void damageGasMaskFilter(EntityLivingBase entity, int damage) {
      ItemStack mask = entity.getEquipmentInSlot(4);
      if (mask != null) {
         if (!(mask.getItem() instanceof IGasMask) && ArmorModHandler.hasMods(mask)) {
            ItemStack[] mods = ArmorModHandler.pryMods(mask);
            if (mods[0] != null && mods[0].getItem() instanceof IGasMask) {
               mask = mods[0];
            }
         }

         if (mask != null) {
            damageGasMaskFilter(mask, damage);
         }
      }
   }

   public static void damageGasMaskFilter(ItemStack mask, int damage) {
      ItemStack filter = getGasMaskFilter(mask);
      if (filter == null && ArmorModHandler.hasMods(mask)) {
         ItemStack[] mods = ArmorModHandler.pryMods(mask);
         if (mods[0] != null && mods[0].getItem() instanceof IGasMask) {
            filter = getGasMaskFilter(mods[0]);
         }
      }

      if (filter != null && filter.getMaxDamage() != 0) {
         filter.setItemDamage(filter.getItemDamage() + damage);
         if (filter.getItemDamage() > filter.getMaxDamage()) {
            removeFilter(mask);
         } else {
            installGasMaskFilter(mask, filter);
         }
      }
   }

   public static void addGasMaskTooltip(ItemStack mask, EntityPlayer player, List list, boolean ext) {
      if (mask != null && mask.getItem() instanceof IGasMask) {
         ItemStack filter = ((IGasMask)mask.getItem()).getFilter(mask, player);
         if (filter == null) {
            list.add(EnumChatFormatting.RED + "No filter installed!");
         } else {
            list.add(EnumChatFormatting.GOLD + "Installed filter:");
            int meta = filter.getItemDamage();
            int max = filter.getMaxDamage();
            String append = "";
            if (max > 0) {
               append = " (" + (max - meta) * 100 / max + "%)";
            }

            List<String> lore = new ArrayList<>();
            list.add("  " + filter.getDisplayName() + append);
            filter.getItem().addInformation(filter, player, lore, ext);
            ForgeEventFactory.onItemTooltip(filter, player, lore, ext);
            lore.forEach(x -> list.add(EnumChatFormatting.YELLOW + "  " + x));
         }
      }
   }

   public static boolean isWearingEmptyMask(EntityPlayer player) {
      ItemStack mask = player.getEquipmentInSlot(4);
      if (mask == null) {
         return false;
      } else if (mask.getItem() instanceof IGasMask) {
         return getGasMaskFilter(mask) == null;
      } else {
         ItemStack mod = ArmorModHandler.pryMods(mask)[0];
         return mod != null && mod.getItem() instanceof IGasMask ? getGasMaskFilter(mod) == null : false;
      }
   }
}
