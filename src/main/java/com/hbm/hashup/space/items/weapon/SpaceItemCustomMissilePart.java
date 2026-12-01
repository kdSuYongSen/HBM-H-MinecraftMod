// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/items/weapon/ItemCustomMissilePart.java（1:1，仅重写包名）
package com.hbm.hashup.space.items.weapon;

import com.hbm.entity.missile.EntityMissileCustom;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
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
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.content.SpaceMissileParts;

public class SpaceItemCustomMissilePart extends Item {
   public SpaceItemCustomMissilePart.PartType type;
   public SpaceItemCustomMissilePart.PartSize top;
   public SpaceItemCustomMissilePart.PartSize bottom;
   public SpaceItemCustomMissilePart.Rarity rarity;
   public float health;
   public int mass = 0;
   private String title;
   private String author;
   private String witty;
   public static HashMap<Integer, SpaceItemCustomMissilePart> parts = new HashMap<>();
   public Object[] attributes;

   public SpaceItemCustomMissilePart() {
      this.setCreativeTab(MainRegistry.missileTab);
   }

   public SpaceItemCustomMissilePart makeChip(float inaccuracy) {
      this.type = SpaceItemCustomMissilePart.PartType.CHIP;
      this.top = SpaceItemCustomMissilePart.PartSize.ANY;
      this.bottom = SpaceItemCustomMissilePart.PartSize.ANY;
      this.attributes = new Object[]{inaccuracy};
      parts.put(this.hashCode(), this);
      return this;
   }

   public SpaceItemCustomMissilePart makeWarhead(SpaceItemCustomMissilePart.WarheadType type, float punch, int mass, SpaceItemCustomMissilePart.PartSize size) {
      this.type = SpaceItemCustomMissilePart.PartType.WARHEAD;
      this.top = SpaceItemCustomMissilePart.PartSize.NONE;
      this.bottom = size;
      this.mass = mass;
      this.attributes = new Object[]{type, punch};
      this.setTextureName("hbm:mp_warhead");
      parts.put(this.hashCode(), this);
      return this;
   }

   public SpaceItemCustomMissilePart makeFuselage(
      SpaceItemCustomMissilePart.FuelType type, int fuel, int mass, SpaceItemCustomMissilePart.PartSize top, SpaceItemCustomMissilePart.PartSize bottom
   ) {
      this.type = SpaceItemCustomMissilePart.PartType.FUSELAGE;
      this.top = top;
      this.bottom = bottom;
      this.mass = mass;
      this.attributes = new Object[]{type, fuel};
      this.setTextureName("hbm:mp_fuselage");
      parts.put(this.hashCode(), this);
      return this;
   }

   public SpaceItemCustomMissilePart makeStability(float inaccuracy, SpaceItemCustomMissilePart.PartSize size) {
      this.type = SpaceItemCustomMissilePart.PartType.FINS;
      this.top = size;
      this.bottom = size;
      this.attributes = new Object[]{inaccuracy};
      this.setTextureName("hbm:mp_stability");
      parts.put(this.hashCode(), this);
      return this;
   }

   public SpaceItemCustomMissilePart makeThruster(
      SpaceItemCustomMissilePart.FuelType type, float consumption, float lift, SpaceItemCustomMissilePart.PartSize size, int thrust, int mass, int isp
   ) {
      this.type = SpaceItemCustomMissilePart.PartType.THRUSTER;
      this.top = size;
      this.bottom = SpaceItemCustomMissilePart.PartSize.NONE;
      this.mass = mass;
      this.attributes = new Object[]{type, consumption, lift, thrust, isp};
      this.setTextureName("hbm:mp_thruster");
      parts.put(this.hashCode(), this);
      return this;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (this != SpaceMissileParts.rp_pod_20) {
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
                  list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.type") + ": " + EnumChatFormatting.GRAY + this.getWarhead());
                  if (this.attributes[0] != SpaceItemCustomMissilePart.WarheadType.APOLLO && this.attributes[0] != SpaceItemCustomMissilePart.WarheadType.SATELLITE) {
                     list.add(
                        EnumChatFormatting.BOLD
                           + I18nUtil.resolveKey("item.missile.part.strength")
                           + ": "
                           + EnumChatFormatting.GRAY
                           + (Float)this.attributes[1]
                     );
                  }

                  list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.mass") + ": " + EnumChatFormatting.GRAY + this.mass + "kg");
                  break;
               case FUSELAGE:
                  list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.topSize") + ": " + EnumChatFormatting.GRAY + this.getSize(this.top));
                  list.add(
                     EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.bottomSize") + ": " + EnumChatFormatting.GRAY + this.getSize(this.bottom)
                  );
                  list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.fuelType") + ": " + EnumChatFormatting.GRAY + this.getFuelName());
                  list.add(
                     EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.fuelAmount") + ": " + EnumChatFormatting.GRAY + this.getTankSize() + "mB"
                  );
                  list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.mass") + ": " + EnumChatFormatting.GRAY + this.mass + "kg");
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
                  list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.fuelType") + ": " + EnumChatFormatting.GRAY + this.getFuelName());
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
                        + "kg"
                  );
                  list.add(
                     EnumChatFormatting.BOLD
                        + I18nUtil.resolveKey("item.missile.part.thrust")
                        + ": "
                        + EnumChatFormatting.GRAY
                        + (Integer)this.attributes[3]
                        + "N"
                  );
                  list.add(
                     EnumChatFormatting.BOLD
                        + I18nUtil.resolveKey("item.missile.part.isp")
                        + ": "
                        + EnumChatFormatting.GRAY
                        + (Integer)this.attributes[4]
                        + "s"
                  );
                  list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.mass") + ": " + EnumChatFormatting.GRAY + this.mass + "kg");
            }
         } catch (Exception var6) {
            list.add(I18nUtil.resolveKey("error.generic"));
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
   }

   public String getSize(SpaceItemCustomMissilePart.PartSize size) {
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

   public String getWarhead() {
      if (!(this.attributes[0] instanceof SpaceItemCustomMissilePart.WarheadType)) {
         return EnumChatFormatting.BOLD + I18nUtil.resolveKey("general.na");
      } else {
         SpaceItemCustomMissilePart.WarheadType type = (SpaceItemCustomMissilePart.WarheadType)this.attributes[0];
         if (type.labelCustom != null) {
            return type.labelCustom;
         } else {
            switch (type) {
               case HE:
                  return EnumChatFormatting.YELLOW + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.HE.unlocalizedName);
               case INC:
                  return EnumChatFormatting.GOLD + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.INC.unlocalizedName);
               case CLUSTER:
                  return EnumChatFormatting.GRAY + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.CLUSTER.unlocalizedName);
               case BUSTER:
                  return EnumChatFormatting.WHITE + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.BUSTER.unlocalizedName);
               case NUCLEAR:
                  return EnumChatFormatting.DARK_GREEN + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.NUCLEAR.unlocalizedName);
               case TX:
                  return EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.TX.unlocalizedName);
               case N2:
                  return EnumChatFormatting.RED + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.N2.unlocalizedName);
               case BALEFIRE:
                  return EnumChatFormatting.GREEN + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.BALEFIRE.unlocalizedName);
               case SCHRAB:
                  return EnumChatFormatting.AQUA + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.SCHRAB.unlocalizedName);
               case TAINT:
                  return EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.TAINT.unlocalizedName);
               case CLOUD:
                  return EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.CLOUD.unlocalizedName);
               case TURBINE:
                  return (System.currentTimeMillis() % 1000L < 500L ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE)
                     + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.TURBINE.unlocalizedName);
               case APOLLO:
                  return (System.currentTimeMillis() % 1000L < 500L ? EnumChatFormatting.GOLD : EnumChatFormatting.RED)
                     + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.APOLLO.unlocalizedName);
               case SATELLITE:
                  return (System.currentTimeMillis() % 1000L < 500L ? EnumChatFormatting.GOLD : EnumChatFormatting.RED)
                     + I18nUtil.resolveKey(SpaceItemCustomMissilePart.WarheadType.SATELLITE.unlocalizedName);
               default:
                  return EnumChatFormatting.BOLD + I18nUtil.resolveKey("general.na");
            }
         }
      }
   }

   public String getFuelName() {
      if (!(this.attributes[0] instanceof SpaceItemCustomMissilePart.FuelType)) {
         return EnumChatFormatting.BOLD + I18nUtil.resolveKey("general.na");
      } else {
         switch ((SpaceItemCustomMissilePart.FuelType)this.attributes[0]) {
            case ANY:
               return EnumChatFormatting.GRAY + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.ANY.unlocalizedName);
            case KEROSENE:
               return EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.KEROSENE.unlocalizedName);
            case METHALOX:
               return EnumChatFormatting.YELLOW + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.METHALOX.unlocalizedName);
            case KEROLOX:
               return EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.KEROLOX.unlocalizedName);
            case SOLID:
               return EnumChatFormatting.GOLD + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.SOLID.unlocalizedName);
            case HYDROGEN:
               return EnumChatFormatting.DARK_AQUA + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.HYDROGEN.unlocalizedName);
            case XENON:
               return EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.XENON.unlocalizedName);
            case BALEFIRE:
               return EnumChatFormatting.GREEN + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.BALEFIRE.unlocalizedName);
            case HYDRAZINE:
               return EnumChatFormatting.AQUA + I18nUtil.resolveKey(SpaceItemCustomMissilePart.FuelType.HYDRAZINE.unlocalizedName);
            default:
               return EnumChatFormatting.BOLD + I18nUtil.resolveKey("general.na");
         }
      }
   }

   public FluidType getFuel() {
      if (!(this.attributes[0] instanceof SpaceItemCustomMissilePart.FuelType)) {
         return null;
      } else {
         switch ((SpaceItemCustomMissilePart.FuelType)this.attributes[0]) {
            case KEROSENE:
               return Fluids.KEROSENE;
            case METHALOX:
               return Fluids.GAS;
            case KEROLOX:
               return Fluids.KEROSENE;
            case SOLID:
               return Fluids.NONE;
            case HYDROGEN:
               return Fluids.HYDROGEN;
            case XENON:
               return Fluids.XENON;
            case BALEFIRE:
               return Fluids.BALEFIRE;
            case HYDRAZINE:
               return SpaceFluids.HYDRAZINE;
            default:
               return null;
         }
      }
   }

   public FluidType getOxidizer() {
      if (!(this.attributes[0] instanceof SpaceItemCustomMissilePart.FuelType)) {
         return null;
      } else {
         switch ((SpaceItemCustomMissilePart.FuelType)this.attributes[0]) {
            case KEROSENE:
            case BALEFIRE:
               return Fluids.PEROXIDE;
            case METHALOX:
            case KEROLOX:
            case HYDROGEN:
               return Fluids.OXYGEN;
            case SOLID:
            case XENON:
            default:
               return null;
         }
      }
   }

   public int getThrust() {
      if (this.type != SpaceItemCustomMissilePart.PartType.THRUSTER) {
         return 0;
      } else {
         return this.attributes[3] != null && this.attributes[3] instanceof Integer ? (Integer)this.attributes[3] : 0;
      }
   }

   public int getISP() {
      if (this.type != SpaceItemCustomMissilePart.PartType.THRUSTER) {
         return 0;
      } else {
         return this.attributes[4] != null && this.attributes[4] instanceof Integer ? (Integer)this.attributes[4] : 0;
      }
   }

   public int getTankSize() {
      if (this.type != SpaceItemCustomMissilePart.PartType.FUSELAGE) {
         return 0;
      } else {
         return !(this.attributes[1] instanceof Integer) ? 0 : (Integer)this.attributes[1];
      }
   }

   public SpaceItemCustomMissilePart copy() {
      SpaceItemCustomMissilePart part = new SpaceItemCustomMissilePart();
      part.type = this.type;
      part.top = this.top;
      part.bottom = this.bottom;
      part.health = this.health;
      part.attributes = this.attributes;
      part.health = this.health;
      part.mass = this.mass;
      part.setTextureName(this.iconString);
      return part;
   }

   public SpaceItemCustomMissilePart setAuthor(String author) {
      this.author = author;
      return this;
   }

   public SpaceItemCustomMissilePart setTitle(String title) {
      this.title = title;
      return this;
   }

   public SpaceItemCustomMissilePart setWittyText(String witty) {
      this.witty = witty;
      return this;
   }

   public SpaceItemCustomMissilePart setHealth(float health) {
      this.health = health;
      return this;
   }

   public SpaceItemCustomMissilePart setRarity(SpaceItemCustomMissilePart.Rarity rarity) {
      this.rarity = rarity;
      if (this.type == SpaceItemCustomMissilePart.PartType.FUSELAGE) {
         if (this.top == SpaceItemCustomMissilePart.PartSize.SIZE_10) {
            
         }

         if (this.top == SpaceItemCustomMissilePart.PartSize.SIZE_15) {
            
         }
      } else {
         
      }

      return this;
   }

   public static enum FuelType {
      ANY("item.custom_missile_part.fuel.any"),
      KEROSENE("item.custom_missile_part.fuel.kerosene"),
      SOLID("item.custom_missile_part.fuel.solid"),
      HYDROGEN("item.custom_missile_part.fuel.hydrogen"),
      XENON("item.custom_missile_part.fuel.xenon"),
      BALEFIRE("item.custom_missile_part.fuel.balefire"),
      HYDRAZINE("item.custom_missile_part.fuel.hydrazine"),
      METHALOX("item.custom_missile_part.fuel.methalox"),
      KEROLOX("item.custom_missile_part.fuel.kerolox");

      public final String unlocalizedName;

      private FuelType(String unlocalizedName) {
         this.unlocalizedName = unlocalizedName;
      }
   }

   public static enum PartSize {
      ANY,
      NONE,
      SIZE_10(1.0),
      SIZE_15(1.5),
      SIZE_20(2.0),
      SIZE_25(2.5),
      SIZE_30(3.0);

      public double radius;

      private PartSize() {
         this.radius = 0.0;
      }

      private PartSize(double radius) {
         this.radius = radius;
      }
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
      HE("item.warhead.desc.he"),
      INC("item.warhead.desc.incendiary"),
      BUSTER("item.warhead.desc.bunker_buster"),
      CLUSTER("item.warhead.desc.cluster"),
      NUCLEAR("item.warhead.desc.nuclear"),
      TX("item.warhead.desc.thermonuclear"),
      N2("item.warhead.desc.n2"),
      BALEFIRE("item.warhead.desc.balefire"),
      SCHRAB("item.warhead.desc.schrab"),
      TAINT("item.warhead.desc.taint"),
      CLOUD("item.warhead.desc.cloud"),
      TURBINE("item.warhead.desc.turbine"),
      APOLLO("item.warhead.desc.apollo"),
      SATELLITE("item.warhead.desc.satellite"),
      CUSTOM0("item.warhead.custom0"),
      CUSTOM1("item.warhead.custom1"),
      CUSTOM2("item.warhead.custom2"),
      CUSTOM3("item.warhead.custom3"),
      CUSTOM4("item.warhead.custom4"),
      CUSTOM5("item.warhead.custom5"),
      CUSTOM6("item.warhead.custom6"),
      CUSTOM7("item.warhead.custom7"),
      CUSTOM8("item.warhead.custom8"),
      CUSTOM9("item.warhead.custom9");

      public final String unlocalizedName;
      public Consumer<EntityMissileCustom> impactCustom = null;
      public Consumer<EntityMissileCustom> updateCustom = null;
      public String labelCustom = null;

      private WarheadType(String unlocalizedName) {
         this.unlocalizedName = unlocalizedName;
      }
   }
}
