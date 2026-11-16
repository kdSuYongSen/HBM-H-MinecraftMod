package com.hbm.items.special;

import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModItems;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemBedrockOreNew extends Item {
   public IIcon[] icons = new IIcon[ItemBedrockOreNew.BedrockOreType.values().length * ItemBedrockOreNew.BedrockOreGrade.values().length];
   public IIcon[] overlays = new IIcon[ItemBedrockOreNew.ProcessingTrait.values().length];
   public static final int none = 16777215;
   public static final int roasted = 13619151;
   public static final int arc = 12821154;
   public static final int washed = 14410443;

   public ItemBedrockOreNew() {
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      if (reg instanceof TextureMap) {
         TextureMap map = (TextureMap)reg;

         for (int i = 0; i < ItemBedrockOreNew.BedrockOreGrade.values().length; i++) {
            ItemBedrockOreNew.BedrockOreGrade grade = ItemBedrockOreNew.BedrockOreGrade.values()[i];

            for (int j = 0; j < ItemBedrockOreNew.BedrockOreType.values().length; j++) {
               ItemBedrockOreNew.BedrockOreType type = ItemBedrockOreNew.BedrockOreType.values()[j];
               String placeholderName = "hbm:bedrock_ore_"
                  + grade.prefix
                  + "_"
                  + type.suffix
                  + "-"
                  + (i * ItemBedrockOreNew.BedrockOreType.values().length + j);
               TextureAtlasSpriteMutatable mutableIcon = new TextureAtlasSpriteMutatable(
                  placeholderName, new RGBMutatorInterpolatedComponentRemap(16777215, 5263440, type.light, type.dark)
               );
               map.setTextureEntry(placeholderName, mutableIcon);
               this.icons[i * ItemBedrockOreNew.BedrockOreType.values().length + j] = mutableIcon;
            }
         }
      }

      for (int i = 0; i < this.overlays.length; i++) {
         ItemBedrockOreNew.ProcessingTrait trait = ItemBedrockOreNew.ProcessingTrait.values()[i];
         this.overlays[i] = reg.registerIcon("hbm:bedrock_ore_overlay." + trait.name().toLowerCase(Locale.US));
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (int j = 0; j < ItemBedrockOreNew.BedrockOreType.values().length; j++) {
         ItemBedrockOreNew.BedrockOreType type = ItemBedrockOreNew.BedrockOreType.values()[j];

         for (int i = 0; i < ItemBedrockOreNew.BedrockOreGrade.values().length; i++) {
            ItemBedrockOreNew.BedrockOreGrade grade = ItemBedrockOreNew.BedrockOreGrade.values()[i];
            list.add(make(grade, type));
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   public int getRenderPasses(int metadata) {
      return 1 + this.getGrade(metadata).traits.length;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
      return pass == 0 ? this.getIconFromDamage(meta) : this.overlays[this.getGrade(meta).traits[pass - 1].ordinal()];
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      int icon = this.getGrade(meta).ordinal() * ItemBedrockOreNew.BedrockOreType.values().length + this.getType(meta).ordinal();
      return this.icons[Math.abs(icon % this.icons.length)];
   }

   public String getItemStackDisplayName(ItemStack stack) {
      int meta = stack.getItemDamage();
      String type = StatCollector.translateToLocalFormatted(
         this.getUnlocalizedNameInefficiently(stack) + ".type." + this.getType(meta).suffix + ".name", new Object[0]
      );
      return StatCollector.translateToLocalFormatted(
         this.getUnlocalizedNameInefficiently(stack) + ".grade." + this.getGrade(meta).name().toLowerCase(Locale.US) + ".name", new Object[]{type}
      );
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      for (ItemBedrockOreNew.ProcessingTrait trait : this.getGrade(stack.getItemDamage()).traits) {
         list.add(I18nUtil.resolveKey(this.getUnlocalizedNameInefficiently(stack) + ".trait." + trait.name().toLowerCase(Locale.US)));
      }
   }

   public static ItemBedrockOreNew.BedrockOreOutput o(NTMMaterial mat, int amount) {
      return new ItemBedrockOreNew.BedrockOreOutput(mat, amount);
   }

   public static Mats.MaterialStack toFluid(ItemBedrockOreNew.BedrockOreOutput o, double amount) {
      return o.mat != null && o.mat.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE
         ? new Mats.MaterialStack(o.mat, (int)Math.ceil(MaterialShapes.FRAGMENT.q(o.amount) * amount))
         : null;
   }

   public static ItemStack extract(ItemBedrockOreNew.BedrockOreOutput o, double amount) {
      return new ItemStack(ModItems.bedrock_ore_fragment, Math.min((int)Math.ceil(o.amount * amount), 64), o.mat.id);
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      if (pass != 0) {
         return 16777215;
      } else {
         ItemBedrockOreNew.BedrockOreGrade grade = this.getGrade(stack.getItemDamage());
         return grade.tint;
      }
   }

   public static ItemStack make(ItemBedrockOreNew.BedrockOreGrade grade, ItemBedrockOreNew.BedrockOreType type) {
      return make(grade, type, 1);
   }

   public static ItemStack make(ItemBedrockOreNew.BedrockOreGrade grade, ItemBedrockOreNew.BedrockOreType type, int amount) {
      return new ItemStack(ModItems.bedrock_ore, amount, grade.ordinal() << 4 | type.ordinal());
   }

   public ItemBedrockOreNew.BedrockOreGrade getGrade(int meta) {
      return EnumUtil.grabEnumSafely(ItemBedrockOreNew.BedrockOreGrade.class, meta >> 4);
   }

   public ItemBedrockOreNew.BedrockOreType getType(int meta) {
      return EnumUtil.grabEnumSafely(ItemBedrockOreNew.BedrockOreType.class, meta & 15);
   }

   public static enum BedrockOreGrade {
      BASE(16777215, "base"),
      BASE_ROASTED(13619151, "base", ItemBedrockOreNew.ProcessingTrait.ROASTED),
      BASE_WASHED(14410443, "base", ItemBedrockOreNew.ProcessingTrait.WASHED),
      PRIMARY(16777215, "primary", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED),
      PRIMARY_ROASTED(13619151, "primary", ItemBedrockOreNew.ProcessingTrait.ROASTED),
      PRIMARY_SULFURIC(16777171, "primary", ItemBedrockOreNew.ProcessingTrait.SULFURIC),
      PRIMARY_NOSULFURIC(13882623, "primary", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED, ItemBedrockOreNew.ProcessingTrait.SULFURIC),
      PRIMARY_SOLVENT(13889791, "primary", ItemBedrockOreNew.ProcessingTrait.SOLVENT),
      PRIMARY_NOSOLVENT(16768723, "primary", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED, ItemBedrockOreNew.ProcessingTrait.SOLVENT),
      PRIMARY_RAD(15531987, "primary", ItemBedrockOreNew.ProcessingTrait.RAD),
      PRIMARY_NORAD(15455231, "primary", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED, ItemBedrockOreNew.ProcessingTrait.RAD),
      PRIMARY_FIRST(16765908, "primary", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED),
      PRIMARY_SECOND(13893611, "primary", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED),
      CRUMBS(16777215, "crumbs", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED),
      SULFURIC_BYPRODUCT(16777215, "sulfuric", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED, ItemBedrockOreNew.ProcessingTrait.SULFURIC),
      SULFURIC_ROASTED(13619151, "sulfuric", ItemBedrockOreNew.ProcessingTrait.ROASTED, ItemBedrockOreNew.ProcessingTrait.SULFURIC),
      SULFURIC_ARC(12821154, "sulfuric", ItemBedrockOreNew.ProcessingTrait.ARC, ItemBedrockOreNew.ProcessingTrait.SULFURIC),
      SULFURIC_WASHED(14410443, "sulfuric", ItemBedrockOreNew.ProcessingTrait.WASHED, ItemBedrockOreNew.ProcessingTrait.SULFURIC),
      SOLVENT_BYPRODUCT(16777215, "solvent", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED, ItemBedrockOreNew.ProcessingTrait.SOLVENT),
      SOLVENT_ROASTED(13619151, "solvent", ItemBedrockOreNew.ProcessingTrait.ROASTED, ItemBedrockOreNew.ProcessingTrait.SOLVENT),
      SOLVENT_ARC(12821154, "solvent", ItemBedrockOreNew.ProcessingTrait.ARC, ItemBedrockOreNew.ProcessingTrait.SOLVENT),
      SOLVENT_WASHED(14410443, "solvent", ItemBedrockOreNew.ProcessingTrait.WASHED, ItemBedrockOreNew.ProcessingTrait.SOLVENT),
      RAD_BYPRODUCT(16777215, "rad", ItemBedrockOreNew.ProcessingTrait.CENTRIFUGED, ItemBedrockOreNew.ProcessingTrait.RAD),
      RAD_ROASTED(13619151, "rad", ItemBedrockOreNew.ProcessingTrait.ROASTED, ItemBedrockOreNew.ProcessingTrait.RAD),
      RAD_ARC(12821154, "rad", ItemBedrockOreNew.ProcessingTrait.ARC, ItemBedrockOreNew.ProcessingTrait.RAD),
      RAD_WASHED(14410443, "rad", ItemBedrockOreNew.ProcessingTrait.WASHED, ItemBedrockOreNew.ProcessingTrait.RAD);

      public int tint;
      public String prefix;
      public ItemBedrockOreNew.ProcessingTrait[] traits;

      private BedrockOreGrade(int tint, String prefix, ItemBedrockOreNew.ProcessingTrait... traits) {
         this.tint = tint;
         this.prefix = prefix;
         this.traits = traits;
      }
   }

   public static class BedrockOreOutput {
      public NTMMaterial mat;
      public int amount;

      public BedrockOreOutput(NTMMaterial mat, int amount) {
         this.mat = mat;
         this.amount = amount;
      }
   }

   public static enum BedrockOreType {
      LIGHT_METAL(
         16777215,
         3487029,
         "light",
         ItemBedrockOreNew.o(Mats.MAT_IRON, 9),
         ItemBedrockOreNew.o(Mats.MAT_COPPER, 9),
         ItemBedrockOreNew.o(Mats.MAT_ILMENITE, 6),
         ItemBedrockOreNew.o(Mats.MAT_BAUXITE, 9),
         ItemBedrockOreNew.o(Mats.MAT_CRYOLITE, 3),
         ItemBedrockOreNew.o(Mats.MAT_CHLOROCALCITE, 5),
         ItemBedrockOreNew.o(Mats.MAT_LITHIUM, 5),
         ItemBedrockOreNew.o(Mats.MAT_SODIUM, 3),
         ItemBedrockOreNew.o(Mats.MAT_CHLOROCALCITE, 6),
         ItemBedrockOreNew.o(Mats.MAT_LITHIUM, 6),
         ItemBedrockOreNew.o(Mats.MAT_SODIUM, 6)
      ),
      HEAVY_METAL(
         8816262,
         0,
         "heavy",
         ItemBedrockOreNew.o(Mats.MAT_TUNGSTEN, 9),
         ItemBedrockOreNew.o(Mats.MAT_LEAD, 9),
         ItemBedrockOreNew.o(Mats.MAT_GOLD, 2),
         ItemBedrockOreNew.o(Mats.MAT_GOLD, 2),
         ItemBedrockOreNew.o(Mats.MAT_BERYLLIUM, 3),
         ItemBedrockOreNew.o(Mats.MAT_TUNGSTEN, 9),
         ItemBedrockOreNew.o(Mats.MAT_LEAD, 9),
         ItemBedrockOreNew.o(Mats.MAT_GOLD, 5),
         ItemBedrockOreNew.o(Mats.MAT_BISMUTH, 2),
         ItemBedrockOreNew.o(Mats.MAT_TANTALIUM, 2),
         ItemBedrockOreNew.o(Mats.MAT_GOLD, 6)
      ),
      RARE_EARTH(
         15132342,
         1842176,
         "rare",
         ItemBedrockOreNew.o(Mats.MAT_COBALT, 5),
         ItemBedrockOreNew.o(Mats.MAT_RAREEARTH, 5),
         ItemBedrockOreNew.o(Mats.MAT_BORON, 5),
         ItemBedrockOreNew.o(Mats.MAT_LANTHANIUM, 3),
         ItemBedrockOreNew.o(Mats.MAT_NIOBIUM, 4),
         ItemBedrockOreNew.o(Mats.MAT_NEODYMIUM, 3),
         ItemBedrockOreNew.o(Mats.MAT_STRONTIUM, 3),
         ItemBedrockOreNew.o(Mats.MAT_ZIRCONIUM, 3),
         ItemBedrockOreNew.o(Mats.MAT_NIOBIUM, 5),
         ItemBedrockOreNew.o(Mats.MAT_NEODYMIUM, 5),
         ItemBedrockOreNew.o(Mats.MAT_STRONTIUM, 3)
      ),
      ACTINIDE(
         12699581,
         2830887,
         "actinide",
         ItemBedrockOreNew.o(Mats.MAT_URANIUM, 4),
         ItemBedrockOreNew.o(Mats.MAT_THORIUM, 4),
         ItemBedrockOreNew.o(Mats.MAT_RADIUM, 2),
         ItemBedrockOreNew.o(Mats.MAT_RADIUM, 2),
         ItemBedrockOreNew.o(Mats.MAT_POLONIUM, 2),
         ItemBedrockOreNew.o(Mats.MAT_RADIUM, 2),
         ItemBedrockOreNew.o(Mats.MAT_RADIUM, 2),
         ItemBedrockOreNew.o(Mats.MAT_POLONIUM, 2),
         ItemBedrockOreNew.o(Mats.MAT_TECHNETIUM, 1),
         ItemBedrockOreNew.o(Mats.MAT_TECHNETIUM, 1),
         ItemBedrockOreNew.o(Mats.MAT_U238, 1)
      ),
      NON_METAL(
         11513775,
         986895,
         "nonmetal",
         ItemBedrockOreNew.o(Mats.MAT_COAL, 9),
         ItemBedrockOreNew.o(Mats.MAT_SULFUR, 9),
         ItemBedrockOreNew.o(Mats.MAT_LIGNITE, 9),
         ItemBedrockOreNew.o(Mats.MAT_KNO, 6),
         ItemBedrockOreNew.o(Mats.MAT_FLUORITE, 6),
         ItemBedrockOreNew.o(Mats.MAT_PHOSPHORUS, 5),
         ItemBedrockOreNew.o(Mats.MAT_FLUORITE, 6),
         ItemBedrockOreNew.o(Mats.MAT_SULFUR, 6),
         ItemBedrockOreNew.o(Mats.MAT_CHLOROCALCITE, 6),
         ItemBedrockOreNew.o(Mats.MAT_SILICON, 2),
         ItemBedrockOreNew.o(Mats.MAT_SILICON, 2)
      ),
      CRYSTALLINE(
         14876666,
         2001527,
         "crystal",
         ItemBedrockOreNew.o(Mats.MAT_REDSTONE, 9),
         ItemBedrockOreNew.o(Mats.MAT_CINNABAR, 4),
         ItemBedrockOreNew.o(Mats.MAT_SODALITE, 9),
         ItemBedrockOreNew.o(Mats.MAT_ASBESTOS, 6),
         ItemBedrockOreNew.o(Mats.MAT_DIAMOND, 3),
         ItemBedrockOreNew.o(Mats.MAT_CINNABAR, 3),
         ItemBedrockOreNew.o(Mats.MAT_ASBESTOS, 5),
         ItemBedrockOreNew.o(Mats.MAT_EMERALD, 3),
         ItemBedrockOreNew.o(Mats.MAT_BORAX, 3),
         ItemBedrockOreNew.o(Mats.MAT_MOLYSITE, 3),
         ItemBedrockOreNew.o(Mats.MAT_SODALITE, 9)
      );

      public int light;
      public int dark;
      public String suffix;
      public ItemBedrockOreNew.BedrockOreOutput primary1;
      public ItemBedrockOreNew.BedrockOreOutput primary2;
      public ItemBedrockOreNew.BedrockOreOutput byproductAcid1;
      public ItemBedrockOreNew.BedrockOreOutput byproductAcid2;
      public ItemBedrockOreNew.BedrockOreOutput byproductAcid3;
      public ItemBedrockOreNew.BedrockOreOutput byproductSolvent1;
      public ItemBedrockOreNew.BedrockOreOutput byproductSolvent2;
      public ItemBedrockOreNew.BedrockOreOutput byproductSolvent3;
      public ItemBedrockOreNew.BedrockOreOutput byproductRad1;
      public ItemBedrockOreNew.BedrockOreOutput byproductRad2;
      public ItemBedrockOreNew.BedrockOreOutput byproductRad3;

      private BedrockOreType(
         int light,
         int dark,
         String suffix,
         ItemBedrockOreNew.BedrockOreOutput p1,
         ItemBedrockOreNew.BedrockOreOutput p2,
         ItemBedrockOreNew.BedrockOreOutput bA1,
         ItemBedrockOreNew.BedrockOreOutput bA2,
         ItemBedrockOreNew.BedrockOreOutput bA3,
         ItemBedrockOreNew.BedrockOreOutput bS1,
         ItemBedrockOreNew.BedrockOreOutput bS2,
         ItemBedrockOreNew.BedrockOreOutput bS3,
         ItemBedrockOreNew.BedrockOreOutput bR1,
         ItemBedrockOreNew.BedrockOreOutput bR2,
         ItemBedrockOreNew.BedrockOreOutput bR3
      ) {
         this.light = light;
         this.dark = dark;
         this.suffix = suffix;
         this.primary1 = p1;
         this.primary2 = p2;
         this.byproductAcid1 = bA1;
         this.byproductAcid2 = bA2;
         this.byproductAcid3 = bA3;
         this.byproductSolvent1 = bS1;
         this.byproductSolvent2 = bS2;
         this.byproductSolvent3 = bS3;
         this.byproductRad1 = bR1;
         this.byproductRad2 = bR2;
         this.byproductRad3 = bR3;
      }
   }

   public static enum ProcessingTrait {
      ROASTED,
      ARC,
      WASHED,
      CENTRIFUGED,
      SULFURIC,
      SOLVENT,
      RAD;
   }
}
