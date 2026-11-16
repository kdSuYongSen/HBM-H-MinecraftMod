package com.hbm.items.weapon;

import com.hbm.items.ItemAmmoEnums;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;

public class ItemAmmo extends ItemEnumMulti {
   private final String altName;

   public ItemAmmo(Class<? extends Enum<?>> clazz) {
      this(clazz, "");
   }

   public ItemAmmo(Class<? extends Enum<?>> clazz, String altName) {
      super(clazz, true, true);
      this.setCreativeTab(null);
      this.altName = altName;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      super.addInformation(stack, player, list, ext);
      if (!this.altName.isEmpty()) {
         list.add(EnumChatFormatting.ITALIC + I18nUtil.resolveKey(this.altName));
      }

      ItemAmmoEnums.IAmmoItemEnum item = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      Set<ItemAmmo.AmmoItemTrait> ammoTraits = item.getTraits();
      if (ammoTraits.size() > 0) {
         ArrayList<ItemAmmo.AmmoItemTrait> sortedTraits = new ArrayList<>(ammoTraits);
         sortedTraits.sort(Comparator.reverseOrder());

         for (ItemAmmo.AmmoItemTrait trait : sortedTraits) {
            String var11 = trait.toString().substring(0, 3);
            EnumChatFormatting color;
            switch (var11) {
               case "PRO":
                  color = EnumChatFormatting.BLUE;
                  break;
               case "NEU":
                  color = EnumChatFormatting.YELLOW;
                  break;
               case "CON":
                  color = EnumChatFormatting.RED;
                  break;
               default:
                  color = EnumChatFormatting.DARK_GRAY;
            }

            list.add(color + I18nUtil.resolveKey(trait.key));
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister reg) {
      Enum[] enums = this.theEnum.getEnumConstants();
      this.icons = new IIcon[enums.length];

      for (int i = 0; i < this.icons.length; i++) {
         ItemAmmoEnums.IAmmoItemEnum num = (ItemAmmoEnums.IAmmoItemEnum)enums[i];
         this.icons[i] = reg.registerIcon("hbm:" + num.getInternalName());
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      ItemAmmoEnums.IAmmoItemEnum num = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      return "item." + num.getInternalName();
   }

   public ItemEnumMulti setUnlocalizedName(String uloc) {
      this.setTextureName("hbm:" + uloc);
      return (ItemEnumMulti)super.setUnlocalizedName(uloc);
   }

   public static enum AmmoItemTrait {
      CON_ACCURACY2,
      CON_DAMAGE,
      CON_HEAVY_WEAR,
      CON_LING_FIRE,
      CON_NN,
      CON_NO_DAMAGE,
      CON_NO_EXPLODE1,
      CON_NO_EXPLODE2,
      CON_NO_EXPLODE3,
      CON_NO_FIRE,
      CON_NO_MIRV,
      CON_NO_PROJECTILE,
      CON_PENETRATION,
      CON_RADIUS,
      CON_RANGE2,
      CON_SING_PROJECTILE,
      CON_SPEED,
      CON_SUPER_WEAR,
      CON_WEAR,
      NEU_40MM,
      NEU_BLANK,
      NEU_BOAT,
      NEU_BOXCAR,
      NEU_BUILDING,
      NEU_CHLOROPHYTE,
      NEU_ERASER,
      NEU_FUN,
      NEU_HEAVY_METAL,
      NEU_HOMING,
      NEU_JOLT,
      NEU_LESS_BOUNCY,
      NEU_MASKMAN_FLECHETTE,
      NEU_MASKMAN_METEORITE,
      NEU_MORE_BOUNCY,
      NEU_NO_BOUNCE,
      NEU_NO_CON,
      NEU_STARMETAL,
      NEU_TRACER,
      NEU_UHH,
      NEU_LEADBURSTER,
      NEU_WARCRIME1,
      NEU_WARCRIME2,
      PRO_ACCURATE1,
      PRO_ACCURATE2,
      PRO_BALEFIRE,
      PRO_BOMB_COUNT,
      PRO_CAUSTIC,
      PRO_CHAINSAW,
      PRO_CHLORINE,
      PRO_DAMAGE,
      PRO_DAMAGE_SLIGHT,
      PRO_EMP,
      PRO_EXPLOSIVE,
      PRO_FALLOUT,
      PRO_FIT_357,
      PRO_FLAMES,
      PRO_GRAVITY,
      PRO_HEAVY_DAMAGE,
      PRO_INCENDIARY,
      PRO_LUNATIC,
      PRO_MARAUDER,
      PRO_MINING,
      PRO_NO_GRAVITY,
      PRO_NUCLEAR,
      PRO_PENETRATION,
      PRO_PERCUSSION,
      PRO_PHOSPHORUS,
      PRO_PHOSPHORUS_SPLASH,
      PRO_POISON_GAS,
      PRO_RADIUS,
      PRO_RADIUS_HIGH,
      PRO_RANGE,
      PRO_ROCKET,
      PRO_ROCKET_PROPELLED,
      PRO_SHRAPNEL,
      PRO_SPEED,
      PRO_STUNNING,
      PRO_TOXIC,
      PRO_WEAR,
      PRO_WITHERING;

      public String key = "desc.item.ammo.";

      private AmmoItemTrait() {
         this.key = this.key + this.toString().toLowerCase(Locale.US);
      }
   }
}
