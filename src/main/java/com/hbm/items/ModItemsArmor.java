package com.hbm.items;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.armor.ArmorAJR;
import com.hbm.items.armor.ArmorAJRO;
import com.hbm.items.armor.ArmorAshGlasses;
import com.hbm.items.armor.ArmorBJ;
import com.hbm.items.armor.ArmorBJJetpack;
import com.hbm.items.armor.ArmorBismuth;
import com.hbm.items.armor.ArmorDNT;
import com.hbm.items.armor.ArmorDesh;
import com.hbm.items.armor.ArmorDiesel;
import com.hbm.items.armor.ArmorDigamma;
import com.hbm.items.armor.ArmorEnvsuit;
import com.hbm.items.armor.ArmorEuphemium;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.armor.ArmorGasMask;
import com.hbm.items.armor.ArmorHEV;
import com.hbm.items.armor.ArmorHat;
import com.hbm.items.armor.ArmorModel;
import com.hbm.items.armor.ArmorNCRPA;
import com.hbm.items.armor.ArmorNo9;
import com.hbm.items.armor.ArmorRPA;
import com.hbm.items.armor.ArmorT51;
import com.hbm.items.armor.ArmorTaurun;
import com.hbm.items.armor.ArmorTrenchmaster;
import com.hbm.items.armor.IArmorDisableModel;
import com.hbm.items.armor.ModArmor;
import com.hbm.items.special.ItemDrop;
import com.hbm.main.MainRegistry;
import com.hbm.potion.HbmPotion;
import com.hbm.util.ArmorUtil;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.common.util.EnumHelper;

public class ModItemsArmor {
   public static void init() {
      ArmorMaterial aMatRags = EnumHelper.addArmorMaterial("HBM_RAGS", 150, new int[]{1, 1, 1, 1}, 0);
      aMatRags.customCraftingMaterial = ModItems.rag;
      ModItems.goggles = new ArmorModel(ArmorMaterial.IRON, 0).setUnlocalizedName("goggles").setMaxStackSize(1).setTextureName("hbm:goggles");
      ModItems.ashglasses = new ArmorAshGlasses(ArmorMaterial.IRON, 0).setUnlocalizedName("ashglasses").setMaxStackSize(1).setTextureName("hbm:ashglasses");
      ModItems.gas_mask = new ArmorGasMask().setUnlocalizedName("gas_mask").setMaxStackSize(1).setTextureName("hbm:gas_mask");
      ModItems.gas_mask_m65 = new ArmorGasMask().setUnlocalizedName("gas_mask_m65").setMaxStackSize(1).setTextureName("hbm:gas_mask_m65");
      ModItems.gas_mask_mono = new ArmorGasMask().setUnlocalizedName("gas_mask_mono").setMaxStackSize(1).setTextureName("hbm:gas_mask_mono");
      ModItems.gas_mask_olde = new ArmorGasMask().setUnlocalizedName("gas_mask_olde").setMaxStackSize(1).setTextureName("hbm:gas_mask_olde");
      ModItems.mask_rag = new ModArmor(aMatRags, 0).setUnlocalizedName("mask_rag").setMaxStackSize(1).setTextureName("hbm:mask_rag");
      ModItems.mask_piss = new ModArmor(aMatRags, 0).setUnlocalizedName("mask_piss").setMaxStackSize(1).setTextureName("hbm:mask_piss");
      ModItems.hat = new ArmorHat(MainRegistry.aMatAlloy, 0).setUnlocalizedName("nossy_hat").setMaxStackSize(1).setTextureName("hbm:hat");
      ModItems.no9 = new ArmorNo9(MainRegistry.aMatSteel, 0).setUnlocalizedName("no9").setMaxStackSize(1).setTextureName("hbm:no9");
      ModItems.beta = new ItemDrop().setUnlocalizedName("beta").setMaxStackSize(1).setTextureName("hbm:beta");
      ModItems.euphemium_helmet = new ArmorEuphemium(MainRegistry.aMatEuph, 0)
         .setUnlocalizedName("euphemium_helmet")
         .setMaxStackSize(1)
         .setTextureName("hbm:euphemium_helmet");
      ModItems.euphemium_plate = new ArmorEuphemium(MainRegistry.aMatEuph, 1)
         .setUnlocalizedName("euphemium_plate")
         .setMaxStackSize(1)
         .setTextureName("hbm:euphemium_plate");
      ModItems.euphemium_legs = new ArmorEuphemium(MainRegistry.aMatEuph, 2)
         .setUnlocalizedName("euphemium_legs")
         .setMaxStackSize(1)
         .setTextureName("hbm:euphemium_legs");
      ModItems.euphemium_boots = new ArmorEuphemium(MainRegistry.aMatEuph, 3)
         .setUnlocalizedName("euphemium_boots")
         .setMaxStackSize(1)
         .setTextureName("hbm:euphemium_boots");
      ModItems.schrabidium_helmet = new ArmorFSB(MainRegistry.aMatSchrab, 0, "hbm:textures/armor/schrabidium_1.png")
         .addEffect(new PotionEffect(Potion.digSpeed.id, 20, 2))
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 2))
         .addEffect(new PotionEffect(Potion.jump.id, 20, 1))
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 2))
         .setUnlocalizedName("schrabidium_helmet")
         .setTextureName("hbm:schrabidium_helmet");
      ModItems.schrabidium_plate = new ArmorFSB(MainRegistry.aMatSchrab, 1, "hbm:textures/armor/schrabidium_1.png")
         .cloneStats((ArmorFSB)ModItems.schrabidium_helmet)
         .setUnlocalizedName("schrabidium_plate")
         .setTextureName("hbm:schrabidium_plate");
      ModItems.schrabidium_legs = new ArmorFSB(MainRegistry.aMatSchrab, 2, "hbm:textures/armor/schrabidium_2.png")
         .cloneStats((ArmorFSB)ModItems.schrabidium_helmet)
         .setUnlocalizedName("schrabidium_legs")
         .setTextureName("hbm:schrabidium_legs");
      ModItems.schrabidium_boots = new ArmorFSB(MainRegistry.aMatSchrab, 3, "hbm:textures/armor/schrabidium_1.png")
         .cloneStats((ArmorFSB)ModItems.schrabidium_helmet)
         .setUnlocalizedName("schrabidium_boots")
         .setTextureName("hbm:schrabidium_boots");
      ModItems.bismuth_helmet = new ArmorBismuth(MainRegistry.aMatBismuth, 0, "hbm:textures/armor/starmetal_1.png")
         .addEffect(new PotionEffect(Potion.jump.id, 20, 6))
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 6))
         .addEffect(new PotionEffect(Potion.regeneration.id, 20, 1))
         .addEffect(new PotionEffect(Potion.nightVision.id, 300, 0))
         .setDashCount(3)
         .setUnlocalizedName("bismuth_helmet")
         .setTextureName("hbm:bismuth_helmet");
      ModItems.bismuth_plate = new ArmorBismuth(MainRegistry.aMatBismuth, 1, "hbm:textures/armor/starmetal_2.png")
         .cloneStats((ArmorFSB)ModItems.bismuth_helmet)
         .setUnlocalizedName("bismuth_plate")
         .setTextureName("hbm:bismuth_plate");
      ModItems.bismuth_legs = new ArmorBismuth(MainRegistry.aMatBismuth, 2, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.bismuth_helmet)
         .setUnlocalizedName("bismuth_legs")
         .setTextureName("hbm:bismuth_legs");
      ModItems.bismuth_boots = new ArmorBismuth(MainRegistry.aMatBismuth, 3, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.bismuth_helmet)
         .setUnlocalizedName("bismuth_boots")
         .setTextureName("hbm:bismuth_boots");
      ModItems.titanium_helmet = new ArmorFSB(MainRegistry.aMatTitan, 0, "hbm:textures/armor/titanium_1.png")
         .setUnlocalizedName("titanium_helmet")
         .setMaxStackSize(1)
         .setTextureName("hbm:titanium_helmet");
      ModItems.titanium_plate = new ArmorFSB(MainRegistry.aMatTitan, 1, "hbm:textures/armor/titanium_1.png")
         .cloneStats((ArmorFSB)ModItems.titanium_helmet)
         .setUnlocalizedName("titanium_plate")
         .setMaxStackSize(1)
         .setTextureName("hbm:titanium_plate");
      ModItems.titanium_legs = new ArmorFSB(MainRegistry.aMatTitan, 2, "hbm:textures/armor/titanium_2.png")
         .cloneStats((ArmorFSB)ModItems.titanium_helmet)
         .setUnlocalizedName("titanium_legs")
         .setMaxStackSize(1)
         .setTextureName("hbm:titanium_legs");
      ModItems.titanium_boots = new ArmorFSB(MainRegistry.aMatTitan, 3, "hbm:textures/armor/titanium_1.png")
         .cloneStats((ArmorFSB)ModItems.titanium_helmet)
         .setUnlocalizedName("titanium_boots")
         .setTextureName("hbm:titanium_boots");
      ModItems.steel_helmet = new ArmorFSB(MainRegistry.aMatSteel, 0, "hbm:textures/armor/steel_1.png")
         .setUnlocalizedName("steel_helmet")
         .setTextureName("hbm:steel_helmet");
      ModItems.steel_plate = new ArmorFSB(MainRegistry.aMatSteel, 1, "hbm:textures/armor/steel_1.png")
         .cloneStats((ArmorFSB)ModItems.steel_helmet)
         .setUnlocalizedName("steel_plate")
         .setTextureName("hbm:steel_plate");
      ModItems.steel_legs = new ArmorFSB(MainRegistry.aMatSteel, 2, "hbm:textures/armor/steel_2.png")
         .cloneStats((ArmorFSB)ModItems.steel_helmet)
         .setUnlocalizedName("steel_legs")
         .setTextureName("hbm:steel_legs");
      ModItems.steel_boots = new ArmorFSB(MainRegistry.aMatSteel, 3, "hbm:textures/armor/steel_1.png")
         .cloneStats((ArmorFSB)ModItems.steel_helmet)
         .setUnlocalizedName("steel_boots")
         .setTextureName("hbm:steel_boots");
      ModItems.alloy_helmet = new ArmorFSB(MainRegistry.aMatAlloy, 0, "hbm:textures/armor/alloy_1.png")
         .setUnlocalizedName("alloy_helmet")
         .setTextureName("hbm:alloy_helmet");
      ModItems.alloy_plate = new ArmorFSB(MainRegistry.aMatAlloy, 1, "hbm:textures/armor/alloy_1.png")
         .cloneStats((ArmorFSB)ModItems.alloy_helmet)
         .setUnlocalizedName("alloy_plate")
         .setTextureName("hbm:alloy_plate");
      ModItems.alloy_legs = new ArmorFSB(MainRegistry.aMatAlloy, 2, "hbm:textures/armor/alloy_2.png")
         .cloneStats((ArmorFSB)ModItems.alloy_helmet)
         .setUnlocalizedName("alloy_legs")
         .setTextureName("hbm:alloy_legs");
      ModItems.alloy_boots = new ArmorFSB(MainRegistry.aMatAlloy, 3, "hbm:textures/armor/alloy_1.png")
         .cloneStats((ArmorFSB)ModItems.alloy_helmet)
         .setUnlocalizedName("alloy_boots")
         .setTextureName("hbm:alloy_boots");
      ModItems.cmb_helmet = new ArmorFSB(MainRegistry.aMatCMB, 0, "hbm:textures/armor/cmb_1.png")
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 2))
         .addEffect(new PotionEffect(Potion.digSpeed.id, 20, 2))
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 4))
         .setUnlocalizedName("cmb_helmet")
         .setTextureName("hbm:cmb_helmet");
      ModItems.cmb_plate = new ArmorFSB(MainRegistry.aMatCMB, 1, "hbm:textures/armor/cmb_1.png")
         .cloneStats((ArmorFSB)ModItems.cmb_helmet)
         .setUnlocalizedName("cmb_plate")
         .setTextureName("hbm:cmb_plate");
      ModItems.cmb_legs = new ArmorFSB(MainRegistry.aMatCMB, 2, "hbm:textures/armor/cmb_2.png")
         .cloneStats((ArmorFSB)ModItems.cmb_helmet)
         .setUnlocalizedName("cmb_legs")
         .setTextureName("hbm:cmb_legs");
      ModItems.cmb_boots = new ArmorFSB(MainRegistry.aMatCMB, 3, "hbm:textures/armor/cmb_1.png")
         .cloneStats((ArmorFSB)ModItems.cmb_helmet)
         .setUnlocalizedName("cmb_boots")
         .setTextureName("hbm:cmb_boots");
      ModItems.paa_plate = new ArmorFSB(MainRegistry.aMatPaa, 1, "hbm:textures/armor/paa_1.png")
         .setNoHelmet(true)
         .addEffect(new PotionEffect(Potion.digSpeed.id, 20, 0))
         .setUnlocalizedName("paa_plate")
         .setTextureName("hbm:paa_plate");
      ModItems.paa_legs = new ArmorFSB(MainRegistry.aMatPaa, 2, "hbm:textures/armor/paa_2.png")
         .cloneStats((ArmorFSB)ModItems.paa_plate)
         .setUnlocalizedName("paa_legs")
         .setTextureName("hbm:paa_legs");
      ModItems.paa_boots = new ArmorFSB(MainRegistry.aMatPaa, 3, "hbm:textures/armor/paa_1.png")
         .cloneStats((ArmorFSB)ModItems.paa_plate)
         .setUnlocalizedName("paa_boots")
         .setTextureName("hbm:paa_boots");
      ModItems.asbestos_helmet = new ArmorFSB(MainRegistry.aMatAsbestos, 0, "hbm:textures/armor/asbestos_1.png")
         .setOverlay("hbm:textures/misc/overlay_asbestos.png")
         .setUnlocalizedName("asbestos_helmet")
         .setTextureName("hbm:asbestos_helmet");
      ModItems.asbestos_plate = new ArmorFSB(MainRegistry.aMatAsbestos, 1, "hbm:textures/armor/asbestos_1.png")
         .setUnlocalizedName("asbestos_plate")
         .setTextureName("hbm:asbestos_plate");
      ModItems.asbestos_legs = new ArmorFSB(MainRegistry.aMatAsbestos, 2, "hbm:textures/armor/asbestos_2.png")
         .setUnlocalizedName("asbestos_legs")
         .setTextureName("hbm:asbestos_legs");
      ModItems.asbestos_boots = new ArmorFSB(MainRegistry.aMatAsbestos, 3, "hbm:textures/armor/asbestos_1.png")
         .setUnlocalizedName("asbestos_boots")
         .setTextureName("hbm:asbestos_boots");
      ModItems.security_helmet = new ArmorFSB(MainRegistry.aMatSecurity, 0, "hbm:textures/armor/security_1.png")
         .setUnlocalizedName("security_helmet")
         .setTextureName("hbm:security_helmet");
      ModItems.security_plate = new ArmorFSB(MainRegistry.aMatSecurity, 1, "hbm:textures/armor/security_1.png")
         .cloneStats((ArmorFSB)ModItems.security_helmet)
         .setUnlocalizedName("security_plate")
         .setTextureName("hbm:security_plate");
      ModItems.security_legs = new ArmorFSB(MainRegistry.aMatSecurity, 2, "hbm:textures/armor/security_2.png")
         .cloneStats((ArmorFSB)ModItems.security_helmet)
         .setUnlocalizedName("security_legs")
         .setTextureName("hbm:security_legs");
      ModItems.security_boots = new ArmorFSB(MainRegistry.aMatSecurity, 3, "hbm:textures/armor/security_1.png")
         .cloneStats((ArmorFSB)ModItems.security_helmet)
         .setUnlocalizedName("security_boots")
         .setTextureName("hbm:security_boots");
      ModItems.cobalt_helmet = new ArmorFSB(MainRegistry.aMatCobalt, 0, "hbm:textures/armor/cobalt_1.png")
         .setUnlocalizedName("cobalt_helmet")
         .setTextureName("hbm:cobalt_helmet");
      ModItems.cobalt_plate = new ArmorFSB(MainRegistry.aMatCobalt, 1, "hbm:textures/armor/cobalt_1.png")
         .cloneStats((ArmorFSB)ModItems.cobalt_helmet)
         .setUnlocalizedName("cobalt_plate")
         .setTextureName("hbm:cobalt_plate");
      ModItems.cobalt_legs = new ArmorFSB(MainRegistry.aMatCobalt, 2, "hbm:textures/armor/cobalt_2.png")
         .cloneStats((ArmorFSB)ModItems.cobalt_helmet)
         .setUnlocalizedName("cobalt_legs")
         .setTextureName("hbm:cobalt_legs");
      ModItems.cobalt_boots = new ArmorFSB(MainRegistry.aMatCobalt, 3, "hbm:textures/armor/cobalt_1.png")
         .cloneStats((ArmorFSB)ModItems.cobalt_helmet)
         .setUnlocalizedName("cobalt_boots")
         .setTextureName("hbm:cobalt_boots");
      ModItems.starmetal_helmet = new ArmorFSB(MainRegistry.aMatStarmetal, 0, "hbm:textures/armor/starmetal_1.png")
         .setUnlocalizedName("starmetal_helmet")
         .setTextureName("hbm:starmetal_helmet");
      ModItems.starmetal_plate = new ArmorFSB(MainRegistry.aMatStarmetal, 1, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.starmetal_helmet)
         .setUnlocalizedName("starmetal_plate")
         .setTextureName("hbm:starmetal_plate");
      ModItems.starmetal_legs = new ArmorFSB(MainRegistry.aMatStarmetal, 2, "hbm:textures/armor/starmetal_2.png")
         .cloneStats((ArmorFSB)ModItems.starmetal_helmet)
         .setUnlocalizedName("starmetal_legs")
         .setTextureName("hbm:starmetal_legs");
      ModItems.starmetal_boots = new ArmorFSB(MainRegistry.aMatStarmetal, 3, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.starmetal_helmet)
         .setUnlocalizedName("starmetal_boots")
         .setTextureName("hbm:starmetal_boots");
      ModItems.robes_helmet = new ArmorFSB(ArmorMaterial.CHAIN, 0, "hbm:textures/armor/robes_1.png")
         .setUnlocalizedName("robes_helmet")
         .setTextureName("hbm:robes_helmet");
      ModItems.robes_plate = new ArmorFSB(ArmorMaterial.CHAIN, 1, "hbm:textures/armor/robes_1.png")
         .cloneStats((ArmorFSB)ModItems.robes_helmet)
         .setUnlocalizedName("robes_plate")
         .setTextureName("hbm:robes_plate");
      ModItems.robes_legs = new ArmorFSB(ArmorMaterial.CHAIN, 2, "hbm:textures/armor/robes_2.png")
         .cloneStats((ArmorFSB)ModItems.robes_helmet)
         .setUnlocalizedName("robes_legs")
         .setTextureName("hbm:robes_legs");
      ModItems.robes_boots = new ArmorFSB(ArmorMaterial.CHAIN, 3, "hbm:textures/armor/robes_1.png")
         .cloneStats((ArmorFSB)ModItems.robes_helmet)
         .setUnlocalizedName("robes_boots")
         .setTextureName("hbm:robes_boots");
      ArmorMaterial aMatZirconium = EnumHelper.addArmorMaterial("HBM_ZIRCONIUM", 1000, new int[]{2, 5, 3, 1}, 1000);
      aMatZirconium.customCraftingMaterial = ModItems.ingot_zirconium;
      ModItems.zirconium_legs = new ArmorFSB(aMatZirconium, 2, "hbm:textures/armor/zirconium_2.png")
         .setUnlocalizedName("zirconium_legs")
         .setTextureName("hbm:zirconium_legs");
      ArmorMaterial aMatDNT = EnumHelper.addArmorMaterial("HBM_DNT_LOLOLOL", 3, new int[]{1, 1, 1, 1}, 0);
      aMatDNT.customCraftingMaterial = ModItems.ingot_dineutronium;
      ModItems.dnt_helmet = new ArmorFSB(aMatDNT, 0, "hbm:textures/armor/dnt_1.png").setUnlocalizedName("dnt_helmet").setTextureName("hbm:dnt_helmet");
      ModItems.dnt_plate = new ArmorFSB(aMatDNT, 1, "hbm:textures/armor/dnt_1.png")
         .cloneStats((ArmorFSB)ModItems.dnt_helmet)
         .setUnlocalizedName("dnt_plate")
         .setTextureName("hbm:dnt_plate");
      ModItems.dnt_legs = new ArmorFSB(aMatDNT, 2, "hbm:textures/armor/dnt_2.png")
         .cloneStats((ArmorFSB)ModItems.dnt_helmet)
         .setUnlocalizedName("dnt_legs")
         .setTextureName("hbm:dnt_legs");
      ModItems.dnt_boots = new ArmorFSB(aMatDNT, 3, "hbm:textures/armor/dnt_1.png")
         .cloneStats((ArmorFSB)ModItems.dnt_helmet)
         .setUnlocalizedName("dnt_boots")
         .setTextureName("hbm:dnt_boots");
      ArmorMaterial aMatT51 = EnumHelper.addArmorMaterial("HBM_T51", 150, new int[]{3, 8, 6, 3}, 0);
      aMatT51.customCraftingMaterial = ModItems.plate_armor_titanium;
      ModItems.t51_helmet = new ArmorT51(aMatT51, 0, "hbm:textures/armor/starmetal_1.png", 1000000L, 10000L, 1000L, 5L)
         .enableVATS(true)
         .setHasGeigerSound(true)
         .setHasHardLanding(true)
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 0))
         .setStep("hbm:step.metal")
         .setJump("hbm:step.iron_jump")
         .setFall("hbm:step.iron_land")
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_NO_LIGHT)
         .setRadResist(1.0)
         .setUnlocalizedName("t51_helmet")
         .setMaxStackSize(1)
         .setTextureName("hbm:armor");
      ModItems.t51_plate = new ArmorT51(aMatT51, 1, "hbm:textures/armor/starmetal_1.png", 1000000L, 10000L, 1000L, 5L)
         .cloneStats((ArmorFSB)ModItems.t51_helmet)
         .setUnlocalizedName("t51_plate")
         .setMaxStackSize(1)
         .setTextureName("hbm:armor");
      ModItems.t51_legs = new ArmorT51(aMatT51, 2, "hbm:textures/armor/starmetal_1.png", 1000000L, 10000L, 1000L, 5L)
         .cloneStats((ArmorFSB)ModItems.t51_helmet)
         .setUnlocalizedName("t51_legs")
         .setMaxStackSize(1)
         .setTextureName("hbm:armor");
      ModItems.t51_boots = new ArmorT51(aMatT51, 3, "hbm:textures/armor/starmetal_1.png", 1000000L, 10000L, 1000L, 5L)
         .cloneStats((ArmorFSB)ModItems.t51_helmet)
         .setUnlocalizedName("t51_boots")
         .setMaxStackSize(1)
         .setTextureName("hbm:armor");
      ArmorMaterial aMatDesh = EnumHelper.addArmorMaterial("HBM_DESH", 150, new int[]{3, 8, 6, 3}, 0);
      aMatDesh.customCraftingMaterial = ModItems.ingot_desh;
      ModItems.steamsuit_helmet = new ArmorDesh(aMatDesh, 0, "hbm:textures/armor/starmetal_1.png", Fluids.STEAM, 64000, 500, 50, 1)
         .setHasHardLanding(true)
         .addEffect(new PotionEffect(Potion.digSpeed.id, 20, 4))
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(1.3)
         .setUnlocalizedName("steamsuit_helmet")
         .setMaxStackSize(1)
         .setTextureName("hbm:steamsuit_helmet");
      ModItems.steamsuit_plate = new ArmorDesh(aMatDesh, 1, "hbm:textures/armor/starmetal_1.png", Fluids.STEAM, 64000, 500, 50, 1)
         .cloneStats((ArmorFSB)ModItems.steamsuit_helmet)
         .setUnlocalizedName("steamsuit_plate")
         .setMaxStackSize(1)
         .setTextureName("hbm:steamsuit_plate");
      ModItems.steamsuit_legs = new ArmorDesh(aMatDesh, 2, "hbm:textures/armor/starmetal_2.png", Fluids.STEAM, 64000, 500, 50, 1)
         .cloneStats((ArmorFSB)ModItems.steamsuit_helmet)
         .setUnlocalizedName("steamsuit_legs")
         .setMaxStackSize(1)
         .setTextureName("hbm:steamsuit_legs");
      ModItems.steamsuit_boots = new ArmorDesh(aMatDesh, 3, "hbm:textures/armor/starmetal_1.png", Fluids.STEAM, 64000, 500, 50, 1)
         .cloneStats((ArmorFSB)ModItems.steamsuit_helmet)
         .setUnlocalizedName("steamsuit_boots")
         .setMaxStackSize(1)
         .setTextureName("hbm:steamsuit_boots");
      ArmorMaterial aMatDiesel = EnumHelper.addArmorMaterial("HBM_BNUUY", 150, new int[]{3, 8, 6, 3}, 0);
      aMatDiesel.customCraftingMaterial = ModItems.plate_copper;
      ModItems.dieselsuit_helmet = new ArmorDiesel(aMatDiesel, 0, "hbm:textures/armor/starmetal_1.png", Fluids.DIESEL, 64000, 500, 50, 1)
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 2))
         .addEffect(new PotionEffect(Potion.jump.id, 20, 2))
         .enableThermalSight(true)
         .enableVATS(true)
         .setUnlocalizedName("dieselsuit_helmet")
         .setMaxStackSize(1)
         .setTextureName("hbm:dieselsuit_helmet");
      ModItems.dieselsuit_plate = new ArmorDiesel(aMatDiesel, 1, "hbm:textures/armor/starmetal_1.png", Fluids.DIESEL, 64000, 500, 50, 1)
         .cloneStats((ArmorFSB)ModItems.dieselsuit_helmet)
         .setUnlocalizedName("dieselsuit_plate")
         .setMaxStackSize(1)
         .setTextureName("hbm:dieselsuit_plate");
      ModItems.dieselsuit_legs = new ArmorDiesel(aMatDiesel, 2, "hbm:textures/armor/starmetal_2.png", Fluids.DIESEL, 64000, 500, 50, 1)
         .cloneStats((ArmorFSB)ModItems.dieselsuit_helmet)
         .setUnlocalizedName("dieselsuit_legs")
         .setMaxStackSize(1)
         .setTextureName("hbm:dieselsuit_legs");
      ModItems.dieselsuit_boots = new ArmorDiesel(aMatDiesel, 3, "hbm:textures/armor/starmetal_1.png", Fluids.DIESEL, 64000, 500, 50, 1)
         .cloneStats((ArmorFSB)ModItems.dieselsuit_helmet)
         .setUnlocalizedName("dieselsuit_boots")
         .setMaxStackSize(1)
         .setTextureName("hbm:dieselsuit_boots");
      ArmorMaterial aMatAJR = EnumHelper.addArmorMaterial("HBM_T45AJR", 150, new int[]{3, 8, 6, 3}, 0);
      aMatAJR.customCraftingMaterial = ModItems.plate_armor_ajr;
      ModItems.ajr_helmet = new ArmorAJR(aMatAJR, 0, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .enableVATS(true)
         .setHasGeigerSound(true)
         .setHasHardLanding(true)
         .addEffect(new PotionEffect(Potion.jump.id, 20, 0))
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 0))
         .setStep("hbm:step.metal")
         .setJump("hbm:step.iron_jump")
         .setFall("hbm:step.iron_land")
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(1.3)
         .setUnlocalizedName("ajr_helmet")
         .setTextureName("hbm:ajr_helmet");
      ModItems.ajr_plate = new ArmorAJR(aMatAJR, 1, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ajr_helmet)
         .setUnlocalizedName("ajr_plate")
         .setTextureName("hbm:ajr_plate");
      ModItems.ajr_legs = new ArmorAJR(aMatAJR, 2, "hbm:textures/armor/starmetal_2.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ajr_helmet)
         .setUnlocalizedName("ajr_legs")
         .setTextureName("hbm:ajr_legs");
      ModItems.ajr_boots = new ArmorAJR(aMatAJR, 3, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ajr_helmet)
         .setUnlocalizedName("ajr_boots")
         .setTextureName("hbm:ajr_boots");
      ModItems.ajro_helmet = new ArmorAJRO(aMatAJR, 0, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .enableVATS(true)
         .setHasGeigerSound(true)
         .setHasHardLanding(true)
         .addEffect(new PotionEffect(Potion.jump.id, 20, 0))
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 0))
         .setStep("hbm:step.metal")
         .setJump("hbm:step.iron_jump")
         .setFall("hbm:step.iron_land")
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(1.3)
         .setUnlocalizedName("ajro_helmet")
         .setTextureName("hbm:ajro_helmet");
      ModItems.ajro_plate = new ArmorAJRO(aMatAJR, 1, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ajro_helmet)
         .setUnlocalizedName("ajro_plate")
         .setTextureName("hbm:ajro_plate");
      ModItems.ajro_legs = new ArmorAJRO(aMatAJR, 2, "hbm:textures/armor/starmetal_2.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ajro_helmet)
         .setUnlocalizedName("ajro_legs")
         .setTextureName("hbm:ajro_legs");
      ModItems.ajro_boots = new ArmorAJRO(aMatAJR, 3, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ajro_helmet)
         .setUnlocalizedName("ajro_boots")
         .setTextureName("hbm:ajro_boots");
      ModItems.rpa_helmet = new ArmorRPA(aMatAJR, 0, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .enableVATS(true)
         .setHasGeigerSound(true)
         .setHasHardLanding(true)
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 3))
         .setStep("hbm:step.powered")
         .setJump("hbm:step.powered")
         .setFall("hbm:step.powered")
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(2.0)
         .setUnlocalizedName("rpa_helmet")
         .setTextureName("hbm:rpa_helmet");
      ModItems.rpa_plate = new ArmorRPA(aMatAJR, 1, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.rpa_helmet)
         .setUnlocalizedName("rpa_plate")
         .setTextureName("hbm:rpa_plate");
      ModItems.rpa_legs = new ArmorRPA(aMatAJR, 2, "hbm:textures/armor/starmetal_2.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.rpa_helmet)
         .setUnlocalizedName("rpa_legs")
         .setTextureName("hbm:rpa_legs");
      ModItems.rpa_boots = new ArmorRPA(aMatAJR, 3, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.rpa_helmet)
         .setUnlocalizedName("rpa_boots")
         .setTextureName("hbm:rpa_boots");
      ModItems.ncrpa_helmet = new ArmorNCRPA(aMatAJR, 0, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .enableVATS(true)
         .setHasGeigerSound(true)
         .setHasHardLanding(true)
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 3))
         .setStep("hbm:step.powered")
         .setJump("hbm:step.powered")
         .setFall("hbm:step.powered")
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(1.7)
         .setUnlocalizedName("ncrpa_helmet")
         .setTextureName("hbm:rpa_helmet");
      ModItems.ncrpa_plate = new ArmorNCRPA(aMatAJR, 1, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ncrpa_helmet)
         .setUnlocalizedName("ncrpa_plate")
         .setTextureName("hbm:rpa_plate");
      ModItems.ncrpa_legs = new ArmorNCRPA(aMatAJR, 2, "hbm:textures/armor/starmetal_2.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ncrpa_helmet)
         .setUnlocalizedName("ncrpa_legs")
         .setTextureName("hbm:rpa_legs");
      ModItems.ncrpa_boots = new ArmorNCRPA(aMatAJR, 3, "hbm:textures/armor/starmetal_1.png", 2500000L, 10000L, 2000L, 25L)
         .cloneStats((ArmorFSB)ModItems.ncrpa_helmet)
         .setUnlocalizedName("ncrpa_boots")
         .setTextureName("hbm:rpa_boots");
      ArmorMaterial aMatBJ = EnumHelper.addArmorMaterial("HBM_BLACKJACK", 150, new int[]{3, 8, 6, 3}, 0);
      aMatBJ.customCraftingMaterial = ModItems.plate_armor_lunar;
      ModItems.bj_helmet = new ArmorBJ(aMatBJ, 0, "hbm:textures/armor/starmetal_1.png", 10000000L, 10000L, 1000L, 100L)
         .enableVATS(true)
         .enableThermalSight(true)
         .setHasGeigerSound(true)
         .setHasHardLanding(true)
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 1))
         .addEffect(new PotionEffect(Potion.jump.id, 20, 0))
         .addEffect(new PotionEffect(Potion.field_76443_y.id, 20, 0))
         .addEffect(new PotionEffect(HbmPotion.radx.id, 20, 0))
         .setStep("hbm:step.metal")
         .setJump("hbm:step.iron_jump")
         .setFall("hbm:step.iron_land")
         .setRadResist(1.0)
         .setUnlocalizedName("bj_helmet")
         .setTextureName("hbm:bj_helmet");
      ModItems.bj_plate = new ArmorBJ(aMatBJ, 1, "hbm:textures/armor/starmetal_1.png", 10000000L, 10000L, 1000L, 100L)
         .cloneStats((ArmorFSB)ModItems.bj_helmet)
         .setUnlocalizedName("bj_plate")
         .setTextureName("hbm:bj_plate");
      ModItems.bj_plate_jetpack = new ArmorBJJetpack(aMatBJ, 1, "hbm:textures/armor/starmetal_1.png", 10000000L, 10000L, 1000L, 100L)
         .cloneStats((ArmorFSB)ModItems.bj_helmet)
         .setUnlocalizedName("bj_plate_jetpack")
         .setTextureName("hbm:bj_plate_jetpack");
      ModItems.bj_legs = new ArmorBJ(aMatBJ, 2, "hbm:textures/armor/starmetal_2.png", 10000000L, 10000L, 1000L, 100L)
         .cloneStats((ArmorFSB)ModItems.bj_helmet)
         .setUnlocalizedName("bj_legs")
         .setTextureName("hbm:bj_legs");
      ModItems.bj_boots = new ArmorBJ(aMatBJ, 3, "hbm:textures/armor/starmetal_1.png", 10000000L, 10000L, 1000L, 100L)
         .cloneStats((ArmorFSB)ModItems.bj_helmet)
         .setUnlocalizedName("bj_boots")
         .setTextureName("hbm:bj_boots");
      ArmorMaterial aMatEnv = EnumHelper.addArmorMaterial("HBM_ENV", 150, new int[]{3, 8, 6, 3}, 10);
      aMatEnv.customCraftingMaterial = ModItems.plate_armor_hev;
      ModItems.envsuit_helmet = new ArmorEnvsuit(aMatEnv, 0, "hbm:textures/armor/starmetal_1.png", 100000L, 1000L, 250L, 0L)
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 1))
         .addEffect(new PotionEffect(Potion.jump.id, 20, 0))
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(1.0)
         .setUnlocalizedName("envsuit_helmet")
         .setTextureName("hbm:envsuit_helmet");
      ModItems.envsuit_plate = new ArmorEnvsuit(aMatEnv, 1, "hbm:textures/armor/starmetal_1.png", 100000L, 1000L, 250L, 0L)
         .cloneStats((ArmorFSB)ModItems.envsuit_helmet)
         .setUnlocalizedName("envsuit_plate")
         .setTextureName("hbm:envsuit_plate");
      ModItems.envsuit_legs = new ArmorEnvsuit(aMatEnv, 2, "hbm:textures/armor/starmetal_2.png", 100000L, 1000L, 250L, 0L)
         .cloneStats((ArmorFSB)ModItems.envsuit_helmet)
         .setUnlocalizedName("envsuit_legs")
         .setTextureName("hbm:envsuit_legs");
      ModItems.envsuit_boots = new ArmorEnvsuit(aMatEnv, 3, "hbm:textures/armor/starmetal_1.png", 100000L, 1000L, 250L, 0L)
         .cloneStats((ArmorFSB)ModItems.envsuit_helmet)
         .setUnlocalizedName("envsuit_boots")
         .setTextureName("hbm:envsuit_boots");
      ArmorMaterial aMatHEV = EnumHelper.addArmorMaterial("HBM_HEV", 150, new int[]{3, 8, 6, 3}, 0);
      aMatHEV.customCraftingMaterial = ModItems.plate_armor_hev;
      ModItems.hev_helmet = new ArmorHEV(aMatHEV, 0, "hbm:textures/armor/starmetal_1.png", 1000000L, 10000L, 2500L, 0L)
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 1))
         .addEffect(new PotionEffect(Potion.jump.id, 20, 0))
         .setHasGeigerSound(true)
         .setHasCustomGeiger(true)
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(2.3)
         .setUnlocalizedName("hev_helmet")
         .setTextureName("hbm:hev_helmet");
      ModItems.hev_plate = new ArmorHEV(aMatHEV, 1, "hbm:textures/armor/starmetal_1.png", 1000000L, 10000L, 2500L, 0L)
         .cloneStats((ArmorFSB)ModItems.hev_helmet)
         .setUnlocalizedName("hev_plate")
         .setTextureName("hbm:hev_plate");
      ModItems.hev_legs = new ArmorHEV(aMatHEV, 2, "hbm:textures/armor/starmetal_2.png", 1000000L, 10000L, 2500L, 0L)
         .cloneStats((ArmorFSB)ModItems.hev_helmet)
         .setUnlocalizedName("hev_legs")
         .setTextureName("hbm:hev_legs");
      ModItems.hev_boots = new ArmorHEV(aMatHEV, 3, "hbm:textures/armor/starmetal_1.png", 1000000L, 10000L, 2500L, 0L)
         .cloneStats((ArmorFSB)ModItems.hev_helmet)
         .setUnlocalizedName("hev_boots")
         .setTextureName("hbm:hev_boots");
      ModItems.jackt = new ModArmor(MainRegistry.aMatSteel, 1).setUnlocalizedName("jackt").setTextureName("hbm:jackt");
      ModItems.jackt2 = new ModArmor(MainRegistry.aMatSteel, 1).setUnlocalizedName("jackt2").setTextureName("hbm:jackt2");
      ArmorMaterial aMatFau = EnumHelper.addArmorMaterial("HBM_DIGAMMA", 150, new int[]{3, 8, 6, 3}, 0);
      aMatFau.customCraftingMaterial = ModItems.plate_armor_fau;
      ModItems.fau_helmet = new ArmorDigamma(aMatFau, 0, "hbm:textures/armor/starmetal_1.png", 10000000L, 10000L, 2500L, 0L)
         .addEffect(new PotionEffect(Potion.jump.id, 20, 1))
         .setHasGeigerSound(true)
         .enableThermalSight(true)
         .setHasHardLanding(true)
         .setStep("hbm:step.metal")
         .setJump("hbm:step.iron_jump")
         .setFall("hbm:step.iron_land")
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(4.0)
         .setUnlocalizedName("fau_helmet")
         .setTextureName("hbm:fau_helmet");
      ModItems.fau_plate = new ArmorDigamma(aMatFau, 1, "hbm:textures/armor/starmetal_1.png", 10000000L, 10000L, 2500L, 0L)
         .cloneStats((ArmorFSB)ModItems.fau_helmet)
         .setFullSetForHide()
         .setUnlocalizedName("fau_plate")
         .setTextureName("hbm:fau_plate");
      ModItems.fau_legs = new ArmorDigamma(aMatFau, 2, "hbm:textures/armor/starmetal_2.png", 10000000L, 10000L, 2500L, 0L)
         .cloneStats((ArmorFSB)ModItems.fau_helmet)
         .hides(IArmorDisableModel.EnumPlayerPart.LEFT_LEG, IArmorDisableModel.EnumPlayerPart.RIGHT_LEG)
         .setFullSetForHide()
         .setUnlocalizedName("fau_legs")
         .setTextureName("hbm:fau_legs");
      ModItems.fau_boots = new ArmorDigamma(aMatFau, 3, "hbm:textures/armor/starmetal_1.png", 10000000L, 10000L, 2500L, 0L)
         .cloneStats((ArmorFSB)ModItems.fau_helmet)
         .setUnlocalizedName("fau_boots")
         .setTextureName("hbm:fau_boots");
      ArmorMaterial aMatDNS = EnumHelper.addArmorMaterial("HBM_DNT_NANO", 150, new int[]{3, 8, 6, 3}, 0);
      aMatDNS.customCraftingMaterial = ModItems.plate_armor_dnt;
      ModItems.dns_helmet = new ArmorDNT(aMatDNS, 0, "hbm:textures/armor/starmetal_1.png", 1000000000L, 1000000L, 100000L, 115L)
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 9))
         .addEffect(new PotionEffect(Potion.digSpeed.id, 20, 7))
         .addEffect(new PotionEffect(Potion.jump.id, 20, 2))
         .setHasGeigerSound(true)
         .enableVATS(true)
         .enableThermalSight(true)
         .setHasHardLanding(true)
         .setStep("hbm:step.metal")
         .setJump("hbm:step.iron_jump")
         .setFall("hbm:step.iron_land")
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(5.0)
         .setUnlocalizedName("dns_helmet")
         .setTextureName("hbm:dns_helmet");
      ModItems.dns_plate = new ArmorDNT(aMatDNS, 1, "hbm:textures/armor/starmetal_1.png", 1000000000L, 1000000L, 100000L, 115L)
         .cloneStats((ArmorFSB)ModItems.dns_helmet)
         .setUnlocalizedName("dns_plate")
         .setTextureName("hbm:dns_plate");
      ModItems.dns_legs = new ArmorDNT(aMatDNS, 2, "hbm:textures/armor/starmetal_2.png", 1000000000L, 1000000L, 100000L, 115L)
         .cloneStats((ArmorFSB)ModItems.dns_helmet)
         .setUnlocalizedName("dns_legs")
         .setTextureName("hbm:dns_legs");
      ModItems.dns_boots = new ArmorDNT(aMatDNS, 3, "hbm:textures/armor/starmetal_1.png", 1000000000L, 1000000L, 100000L, 115L)
         .cloneStats((ArmorFSB)ModItems.dns_helmet)
         .setUnlocalizedName("dns_boots")
         .setTextureName("hbm:dns_boots");
      ArmorMaterial aMatTaurun = EnumHelper.addArmorMaterial("HBM_TRENCH", 150, new int[]{3, 8, 6, 3}, 10);
      aMatTaurun.customCraftingMaterial = ModItems.plate_iron;
      ModItems.taurun_helmet = new ArmorTaurun(aMatTaurun, 0, "hbm:textures/armor/starmetal_1.png")
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 0))
         .setStepSize(1)
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setRadResist(0.125)
         .setUnlocalizedName("taurun_helmet")
         .setTextureName("hbm:taurun_helmet");
      ModItems.taurun_plate = new ArmorTaurun(aMatTaurun, 1, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.taurun_helmet)
         .setUnlocalizedName("taurun_plate")
         .setTextureName("hbm:taurun_plate");
      ModItems.taurun_legs = new ArmorTaurun(aMatTaurun, 2, "hbm:textures/armor/starmetal_2.png")
         .cloneStats((ArmorFSB)ModItems.taurun_helmet)
         .setUnlocalizedName("taurun_legs")
         .setTextureName("hbm:taurun_legs");
      ModItems.taurun_boots = new ArmorTaurun(aMatTaurun, 3, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.taurun_helmet)
         .setUnlocalizedName("taurun_boots")
         .setTextureName("hbm:taurun_boots");
      ArmorMaterial aMatTrench = EnumHelper.addArmorMaterial("HBM_TRENCH", 150, new int[]{3, 8, 6, 3}, 0);
      aMatTrench.customCraftingMaterial = ModItems.plate_iron;
      ModItems.trenchmaster_helmet = new ArmorTrenchmaster(aMatTrench, 0, "hbm:textures/armor/starmetal_1.png")
         .addEffect(new PotionEffect(Potion.damageBoost.id, 20, 2))
         .addEffect(new PotionEffect(Potion.digSpeed.id, 20, 1))
         .addEffect(new PotionEffect(Potion.jump.id, 20, 1))
         .addEffect(new PotionEffect(Potion.moveSpeed.id, 20, 0))
         .enableVATS(true)
         .setStepSize(1)
         .hides(IArmorDisableModel.EnumPlayerPart.HAT)
         .setRadResist(1.0)
         .setHazardClass(ArmorUtil.FULL_PACKAGE)
         .setUnlocalizedName("trenchmaster_helmet")
         .setTextureName("hbm:trenchmaster_helmet");
      ModItems.trenchmaster_plate = new ArmorTrenchmaster(aMatTrench, 1, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.trenchmaster_helmet)
         .setUnlocalizedName("trenchmaster_plate")
         .setTextureName("hbm:trenchmaster_plate");
      ModItems.trenchmaster_legs = new ArmorTrenchmaster(aMatTrench, 2, "hbm:textures/armor/starmetal_2.png")
         .cloneStats((ArmorFSB)ModItems.trenchmaster_helmet)
         .setUnlocalizedName("trenchmaster_legs")
         .setTextureName("hbm:trenchmaster_legs");
      ModItems.trenchmaster_boots = new ArmorTrenchmaster(aMatTrench, 3, "hbm:textures/armor/starmetal_1.png")
         .cloneStats((ArmorFSB)ModItems.trenchmaster_helmet)
         .setUnlocalizedName("trenchmaster_boots")
         .setTextureName("hbm:trenchmaster_boots");
      ModItems.jackt = new ModArmor(MainRegistry.aMatSteel, 1).setUnlocalizedName("jackt").setTextureName("hbm:jackt");
      ModItems.jackt2 = new ModArmor(MainRegistry.aMatSteel, 1).setUnlocalizedName("jackt2").setTextureName("hbm:jackt2");
   }
}
