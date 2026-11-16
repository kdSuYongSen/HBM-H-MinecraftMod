package com.hbm.items.weapon;

import com.hbm.entity.missile.EntityMissileCustom;
import com.hbm.items.special.ItemLootCrate;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemCustomMissilePart extends Item {
   public ItemCustomMissilePart.PartType type;
   public ItemCustomMissilePart.PartSize top;
   public ItemCustomMissilePart.PartSize bottom;
   public ItemCustomMissilePart.Rarity rarity;
   public float health;
   private String title;
   private String author;
   private String witty;
   public static HashMap<Integer, ItemCustomMissilePart> parts = new HashMap<>();
   public Object[] attributes;

   public ItemCustomMissilePart() {
      this.setMaxStackSize(1);
      this.setCreativeTab(MainRegistry.missileTab);
   }

   public ItemCustomMissilePart makeChip(float inaccuracy) {
      this.type = ItemCustomMissilePart.PartType.CHIP;
      this.top = ItemCustomMissilePart.PartSize.ANY;
      this.bottom = ItemCustomMissilePart.PartSize.ANY;
      this.attributes = new Object[]{inaccuracy};
      parts.put(this.hashCode(), this);
      return this;
   }

   public ItemCustomMissilePart makeWarhead(ItemCustomMissilePart.WarheadType type, float punch, float weight, ItemCustomMissilePart.PartSize size) {
      this.type = ItemCustomMissilePart.PartType.WARHEAD;
      this.top = ItemCustomMissilePart.PartSize.NONE;
      this.bottom = size;
      this.attributes = new Object[]{type, punch, weight};
      this.setTextureName("hbm:mp_warhead");
      parts.put(this.hashCode(), this);
      return this;
   }

   public ItemCustomMissilePart makeFuselage(
      ItemCustomMissilePart.FuelType type, float fuel, ItemCustomMissilePart.PartSize top, ItemCustomMissilePart.PartSize bottom
   ) {
      this.type = ItemCustomMissilePart.PartType.FUSELAGE;
      this.top = top;
      this.bottom = bottom;
      this.attributes = new Object[]{type, fuel};
      this.setTextureName("hbm:mp_fuselage");
      parts.put(this.hashCode(), this);
      return this;
   }

   public ItemCustomMissilePart makeStability(float inaccuracy, ItemCustomMissilePart.PartSize size) {
      this.type = ItemCustomMissilePart.PartType.FINS;
      this.top = size;
      this.bottom = size;
      this.attributes = new Object[]{inaccuracy};
      this.setTextureName("hbm:mp_stability");
      parts.put(this.hashCode(), this);
      return this;
   }

   public ItemCustomMissilePart makeThruster(ItemCustomMissilePart.FuelType type, float consumption, float lift, ItemCustomMissilePart.PartSize size) {
      this.type = ItemCustomMissilePart.PartType.THRUSTER;
      this.top = size;
      this.bottom = ItemCustomMissilePart.PartSize.NONE;
      this.attributes = new Object[]{type, consumption, lift};
      this.setTextureName("hbm:mp_thruster");
      parts.put(this.hashCode(), this);
      return this;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (this.title != null) {
         list.add(EnumChatFormatting.DARK_PURPLE + "\"" + this.title + "\"");
      }

      try {
         switch (this.type) {
            case CHIP:
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.inaccuracy")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + (Float)this.attributes[0] * 100.0F
                     + "%"
               );
               break;
            case WARHEAD:
               list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.size") + ": " + EnumChatFormatting.GRAY + this.getSize(this.bottom));
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.type")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + this.getWarhead((ItemCustomMissilePart.WarheadType)this.attributes[0])
               );
               list.add(
                  EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.strength") + ": " + EnumChatFormatting.GRAY + (Float)this.attributes[1]
               );
               list.add(
                  EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.weight") + ": " + EnumChatFormatting.GRAY + (Float)this.attributes[2] + "t"
               );
               break;
            case FUSELAGE:
               list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.topSize") + ": " + EnumChatFormatting.GRAY + this.getSize(this.top));
               list.add(
                  EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.bottomSize") + ": " + EnumChatFormatting.GRAY + this.getSize(this.bottom)
               );
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.fuelType")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + this.getFuel((ItemCustomMissilePart.FuelType)this.attributes[0])
               );
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.fuelAmount")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + (Float)this.attributes[1]
                     + "l"
               );
               break;
            case FINS:
               list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.size") + ": " + EnumChatFormatting.GRAY + this.getSize(this.top));
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.inaccuracy")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + (Float)this.attributes[0] * 100.0F
                     + "%"
               );
               break;
            case THRUSTER:
               list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.size") + ": " + EnumChatFormatting.GRAY + this.getSize(this.top));
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.fuelType")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + this.getFuel((ItemCustomMissilePart.FuelType)this.attributes[0])
               );
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.fuelConsumption")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + (Float)this.attributes[1]
                     + "l/tick"
               );
               list.add(
                  EnumChatFormatting.BOLD
                     + I18nUtil.resolveKey("item.missile.part.maxPayload")
                     + ": "
                     + EnumChatFormatting.GRAY
                     + (Float)this.attributes[2]
                     + "t"
               );
         }
      } catch (Exception var6) {
         list.add(I18nUtil.resolveKey("error.generic"));
      }

      if (this.type != ItemCustomMissilePart.PartType.CHIP) {
         list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.health") + ": " + EnumChatFormatting.GRAY + this.health + "HP");
      }

      if (this.rarity != null) {
         list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.rarity") + ": " + EnumChatFormatting.GRAY + this.rarity.getDisplay());
      }

      if (this.author != null) {
         list.add(EnumChatFormatting.WHITE + "   " + I18nUtil.resolveKey("item.missile.part.by") + " " + this.author);
      }

      if (this.witty != null) {
         list.add(EnumChatFormatting.GOLD + "   " + EnumChatFormatting.ITALIC + "\"" + this.witty + "\"");
      }
   }

   public String getSize(ItemCustomMissilePart.PartSize size) {
      switch (size) {
         case ANY:
            return I18nUtil.resolveKey("item.missile.part.size.any");
         case SIZE_10:
            return "1.0m";
         case SIZE_15:
            return "1.5m";
         case SIZE_20:
            return "2.0m";
         default:
            return I18nUtil.resolveKey("item.missile.part.size.none");
      }
   }

   public String getWarhead(ItemCustomMissilePart.WarheadType type) {
      if (type.labelCustom != null) {
         return type.labelCustom;
      } else {
         switch (type) {
            case HE:
               return EnumChatFormatting.YELLOW + I18nUtil.resolveKey("item.warhead.desc.he");
            case INC:
               return EnumChatFormatting.GOLD + I18nUtil.resolveKey("item.warhead.desc.incendiary");
            case CLUSTER:
               return EnumChatFormatting.GRAY + I18nUtil.resolveKey("item.warhead.desc.cluster");
            case BUSTER:
               return EnumChatFormatting.WHITE + I18nUtil.resolveKey("item.warhead.desc.bunker_buster");
            case NUCLEAR:
               return EnumChatFormatting.DARK_GREEN + I18nUtil.resolveKey("item.warhead.desc.nuclear");
            case TX:
               return EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey("item.warhead.desc.thermonuclear");
            case N2:
               return EnumChatFormatting.RED + I18nUtil.resolveKey("item.warhead.desc.n2");
            case BALEFIRE:
               return EnumChatFormatting.GREEN + I18nUtil.resolveKey("item.warhead.desc.balefire");
            case SCHRAB:
               return EnumChatFormatting.AQUA + I18nUtil.resolveKey("item.warhead.desc.schrabidium");
            case TAINT:
               return EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey("item.warhead.desc.taint");
            case CLOUD:
               return EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("item.warhead.desc.cloud");
            case TURBINE:
               return (System.currentTimeMillis() % 1000L < 500L ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE)
                  + I18nUtil.resolveKey("item.warhead.desc.turbine");
            default:
               return EnumChatFormatting.BOLD + I18nUtil.resolveKey("general.na");
         }
      }
   }

   public String getFuel(ItemCustomMissilePart.FuelType type) {
      switch (type) {
         case KEROSENE:
            return EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("item.missile.fuel.kerosene_peroxide");
         case SOLID:
            return EnumChatFormatting.GOLD + I18nUtil.resolveKey("item.missile.fuel.solid");
         case HYDROGEN:
            return EnumChatFormatting.DARK_AQUA + I18nUtil.resolveKey("item.missile.fuel.hydrogen");
         case XENON:
            return EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey("item.missile.fuel.xenon");
         case BALEFIRE:
            return EnumChatFormatting.GREEN + I18nUtil.resolveKey("item.missile.fuel.balefire");
         default:
            return EnumChatFormatting.BOLD + I18nUtil.resolveKey("general.na");
      }
   }

   public ItemCustomMissilePart copy() {
      ItemCustomMissilePart part = new ItemCustomMissilePart();
      part.type = this.type;
      part.top = this.top;
      part.bottom = this.bottom;
      part.health = this.health;
      part.attributes = this.attributes;
      part.health = this.health;
      part.setTextureName(this.iconString);
      return part;
   }

   public ItemCustomMissilePart setAuthor(String author) {
      this.author = author;
      return this;
   }

   public ItemCustomMissilePart setTitle(String title) {
      this.title = title;
      return this;
   }

   public ItemCustomMissilePart setWittyText(String witty) {
      this.witty = witty;
      return this;
   }

   public ItemCustomMissilePart setHealth(float health) {
      this.health = health;
      return this;
   }

   public ItemCustomMissilePart setRarity(ItemCustomMissilePart.Rarity rarity) {
      this.rarity = rarity;
      if (this.type == ItemCustomMissilePart.PartType.FUSELAGE) {
         if (this.top == ItemCustomMissilePart.PartSize.SIZE_10) {
            ItemLootCrate.list10.add(this);
         }

         if (this.top == ItemCustomMissilePart.PartSize.SIZE_15) {
            ItemLootCrate.list15.add(this);
         }
      } else {
         ItemLootCrate.listMisc.add(this);
      }

      return this;
   }

   public static enum FuelType {
      KEROSENE,
      SOLID,
      HYDROGEN,
      XENON,
      BALEFIRE;
   }

   public static enum PartSize {
      ANY,
      NONE,
      SIZE_10,
      SIZE_15,
      SIZE_20;
   }

   public static enum PartType {
      CHIP,
      WARHEAD,
      FUSELAGE,
      FINS,
      THRUSTER;
   }

   public static enum Rarity {
      COMMON("item.missile.part.rarity.common", EnumChatFormatting.GRAY),
      UNCOMMON("item.missile.part.rarity.uncommon", EnumChatFormatting.YELLOW),
      RARE("item.missile.part.rarity.rare", EnumChatFormatting.AQUA),
      EPIC("item.missile.part.rarity.epic", EnumChatFormatting.LIGHT_PURPLE),
      LEGENDARY("item.missile.part.rarity.legendary", EnumChatFormatting.DARK_GREEN),
      SEWS_CLOTHES_AND_SUCKS_HORSE_COCK("item.missile.part.rarity.strange", EnumChatFormatting.DARK_AQUA);

      private final String key;
      private final EnumChatFormatting color;

      private Rarity(String key, EnumChatFormatting color) {
         this.key = key;
         this.color = color;
      }

      public String getDisplay() {
         return this.color + I18nUtil.resolveKey(this.key);
      }
   }

   public static enum WarheadType {
      HE,
      INC,
      BUSTER,
      CLUSTER,
      NUCLEAR,
      TX,
      N2,
      BALEFIRE,
      SCHRAB,
      TAINT,
      CLOUD,
      TURBINE,
      CUSTOM0,
      CUSTOM1,
      CUSTOM2,
      CUSTOM3,
      CUSTOM4,
      CUSTOM5,
      CUSTOM6,
      CUSTOM7,
      CUSTOM8,
      CUSTOM9;

      public Consumer<EntityMissileCustom> impactCustom = null;
      public Consumer<EntityMissileCustom> updateCustom = null;
      public String labelCustom = null;
   }
}
