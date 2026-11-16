package com.hbm.items.weapon.sedna.mods;

import com.google.common.collect.HashBiMap;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.items.weapon.sedna.factory.XFactory22lr;
import com.hbm.items.weapon.sedna.factory.XFactory357;
import com.hbm.items.weapon.sedna.factory.XFactory44;
import com.hbm.items.weapon.sedna.factory.XFactory45;
import com.hbm.items.weapon.sedna.factory.XFactory50;
import com.hbm.items.weapon.sedna.factory.XFactory556mm;
import com.hbm.items.weapon.sedna.factory.XFactory762mm;
import com.hbm.items.weapon.sedna.factory.XFactory9mm;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

public class XWeaponModManager {
   public static final String KEY_MOD_LIST = "KEY_MOD_LIST_";
   public static HashBiMap<Integer, IWeaponMod> idToMod = HashBiMap.create();
   public static HashMap<RecipesCommon.ComparableStack, XWeaponModManager.WeaponModDefinition> stackToMod = new HashMap<>();
   public static HashMap<IWeaponMod, ItemStack> modToStack = new HashMap<>();
   public static final int ID_SILENCER = 201;
   public static final int ID_SCOPE = 202;
   public static final int ID_SAWED_OFF = 203;
   public static final int ID_NO_SHIELD = 204;
   public static final int ID_NO_STOCK = 205;
   public static final int ID_GREASEGUN_CLEAN = 206;
   public static final int ID_MINIGUN_SPEED = 208;
   public static final int ID_FURNITURE_GREEN = 211;
   public static final int ID_FURNITURE_BLACK = 212;
   public static final int ID_MAS_BAYONET = 213;
   public static final int ID_UZI_SATURN = 215;
   public static final int ID_LAS_SHOTGUN = 216;
   public static final int ID_LAS_CAPACITOR = 217;
   public static final int ID_LAS_AUTO = 218;
   public static final int ID_CARBINE_BAYONET = 219;
   public static final int ID_NI4NI_NICKEL = 220;
   public static final int ID_NI4NI_DOUBLOONS = 221;
   public static final int ID_DRILL_HSS = 222;
   public static final int ID_DRILL_WSTEEL = 223;
   public static final int ID_DRILL_TCALLOY = 224;
   public static final int ID_DRILL_SATURN = 225;
   public static final int ID_ENGINE_DIESEL = 226;
   public static final int ID_ENGINE_AVIATION = 227;
   public static final int ID_ENGINE_ELECTRIC = 228;
   public static final int ID_ENGINE_TURBO = 229;
   private static Object prevMagType;
   private static int prevMagCount;
   private static boolean changedMagState = false;
   public static Comparator<IWeaponMod> modSorter = new Comparator<IWeaponMod>() {
      public int compare(IWeaponMod o1, IWeaponMod o2) {
         return o2.getModPriority() - o1.getModPriority();
      }
   };

   public static void init() {
      IWeaponMod TEST_FIRERATE = new WeaponModTestFirerate(0, "FIRERATE");
      IWeaponMod TEST_DAMAGE = new WeaponModTestDamage(1, "DAMAGE");
      IWeaponMod TEST_MULTI = new WeaponModTestMulti(2, "MULTI");
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.FIRERATE.ordinal()))
         .addDefault(TEST_FIRERATE);
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.DAMAGE.ordinal())).addDefault(TEST_DAMAGE);
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.MULTI.ordinal())).addDefault(TEST_MULTI);
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.OVERRIDE_2_5.ordinal()))
         .addDefault(new WeaponModOverride(3, 2.5F, "OVERRIDE"));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.OVERRIDE_5.ordinal()))
         .addDefault(new WeaponModOverride(4, 5.0F, "OVERRIDE"));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.OVERRIDE_7_5.ordinal()))
         .addDefault(new WeaponModOverride(5, 7.5F, "OVERRIDE"));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.OVERRIDE_10.ordinal()))
         .addDefault(new WeaponModOverride(6, 10.0F, "OVERRIDE"));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.OVERRIDE_12_5.ordinal()))
         .addDefault(new WeaponModOverride(7, 125.0F, "OVERRIDE"));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.OVERRIDE_15.ordinal()))
         .addDefault(new WeaponModOverride(8, 15.0F, "OVERRIDE"));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_test, 1, GunFactory.EnumModTest.OVERRIDE_20.ordinal()))
         .addDefault(new WeaponModOverride(9, 20.0F, "OVERRIDE"));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.IRON_DAMAGE.ordinal()))
         .addMod(ModItems.gun_pepperbox, new WeaponModGenericDamage(100));
      new XWeaponModManager.WeaponModDefinition(new ItemStack(ModItems.weapon_mod_generic, 1, GunFactory.EnumModGeneric.IRON_DURA.ordinal()))
         .addMod(ModItems.gun_pepperbox, new WeaponModGenericDurability(101));
      Item[] steelGuns = new Item[]{
         ModItems.gun_light_revolver,
         ModItems.gun_light_revolver_atlas,
         ModItems.gun_henry,
         ModItems.gun_henry_lincoln,
         ModItems.gun_greasegun,
         ModItems.gun_maresleg,
         ModItems.gun_maresleg_akimbo,
         ModItems.gun_flaregun
      };
      Item[] duraGuns = new Item[]{ModItems.gun_am180, ModItems.gun_liberator, ModItems.gun_congolake, ModItems.gun_flamer, ModItems.gun_flamer_topaz};
      Item[] deshGuns = new Item[]{
         ModItems.gun_heavy_revolver, ModItems.gun_carbine, ModItems.gun_uzi, ModItems.gun_uzi_akimbo, ModItems.gun_spas12, ModItems.gun_panzerschreck
      };
      Item[] wsteelGuns = new Item[]{
         ModItems.gun_star_f, ModItems.gun_star_f_akimbo, ModItems.gun_g3, ModItems.gun_g3_zebra, ModItems.gun_mk108, ModItems.gun_chemthrower
      };
      Item[] ferroGuns = new Item[]{ModItems.gun_amat, ModItems.gun_m2, ModItems.gun_autoshotgun, ModItems.gun_autoshotgun_shredder, ModItems.gun_quadro};
      Item[] tcalloyGuns = new Item[]{ModItems.gun_lag, ModItems.gun_minigun, ModItems.gun_missile_launcher, ModItems.gun_tesla_cannon};
      Item[] bigmtGuns = new Item[]{ModItems.gun_laser_pistol, ModItems.gun_laser_pistol_pew_pew, ModItems.gun_stg77, ModItems.gun_fatman, ModItems.gun_tau};
      Item[] bronzeGuns = new Item[]{ModItems.gun_lasrifle};
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.STEEL_DAMAGE).addMod(steelGuns, new WeaponModGenericDamage(102));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.STEEL_DURA).addMod(steelGuns, new WeaponModGenericDurability(103));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.DURA_DAMAGE).addMod(duraGuns, new WeaponModGenericDamage(104));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.DURA_DURA).addMod(duraGuns, new WeaponModGenericDurability(105));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.DESH_DAMAGE).addMod(deshGuns, new WeaponModGenericDamage(106));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.DESH_DURA).addMod(deshGuns, new WeaponModGenericDurability(107));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.WSTEEL_DAMAGE).addMod(wsteelGuns, new WeaponModGenericDamage(108));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.WSTEEL_DURA).addMod(wsteelGuns, new WeaponModGenericDurability(109));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.FERRO_DAMAGE).addMod(ferroGuns, new WeaponModGenericDamage(110));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.FERRO_DURA).addMod(ferroGuns, new WeaponModGenericDurability(111));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.TCALLOY_DAMAGE).addMod(tcalloyGuns, new WeaponModGenericDamage(112));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.TCALLOY_DURA).addMod(tcalloyGuns, new WeaponModGenericDurability(113));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.BIGMT_DAMAGE).addMod(bigmtGuns, new WeaponModGenericDamage(114));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.BIGMT_DURA).addMod(bigmtGuns, new WeaponModGenericDurability(115));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.BRONZE_DAMAGE).addMod(bronzeGuns, new WeaponModGenericDamage(116));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModGeneric.BRONZE_DURA).addMod(bronzeGuns, new WeaponModGenericDurability(117));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SPEEDLOADER).addMod(ModItems.gun_liberator, new WeaponModLiberatorSpeedloader(200));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SILENCER)
         .addMod(
            new Item[]{
               ModItems.gun_am180,
               ModItems.gun_uzi,
               ModItems.gun_uzi_akimbo,
               ModItems.gun_star_f,
               ModItems.gun_star_f_akimbo,
               ModItems.gun_g3,
               ModItems.gun_amat
            },
            new WeaponModSilencer(201)
         );
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SCOPE)
         .addMod(
            new Item[]{ModItems.gun_heavy_revolver, ModItems.gun_carbine, ModItems.gun_g3, ModItems.gun_mas36, ModItems.gun_charge_thrower},
            new WeaponModScope(202)
         );
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SAW)
         .addMod(new Item[]{ModItems.gun_maresleg, ModItems.gun_double_barrel}, new WeaponModSawedOff(203))
         .addMod(ModItems.gun_panzerschreck, new WeaponModPanzerschreckSawedOff(204))
         .addMod(new Item[]{ModItems.gun_g3, ModItems.gun_g3_zebra}, new WeapnModG3SawedOff(205));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.GREASEGUN).addMod(ModItems.gun_greasegun, new WeaponModGreasegun(206));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SLOWDOWN)
         .addMod(new Item[]{ModItems.gun_minigun, ModItems.gun_minigun_dual}, new WeaponModSlowdown(207));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SPEEDUP)
         .addMod(new Item[]{ModItems.gun_minigun, ModItems.gun_minigun_dual}, new WeaponModMinigunSpeedup(208))
         .addMod(new Item[]{ModItems.gun_autoshotgun, ModItems.gun_autoshotgun_shredder, ModItems.gun_mk108}, new WeaponModShredderSpeedup(209));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.CHOKE)
         .addMod(
            new Item[]{
               ModItems.gun_pepperbox,
               ModItems.gun_maresleg,
               ModItems.gun_double_barrel,
               ModItems.gun_liberator,
               ModItems.gun_spas12,
               ModItems.gun_autoshotgun_sexy,
               ModItems.gun_autoshotgun_heretic
            },
            new WeaponModChoke(210)
         );
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.FURNITURE_GREEN).addMod(ModItems.gun_g3, new WeaponModPolymerFurniture(211));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.FURNITURE_BLACK).addMod(ModItems.gun_g3, new WeaponModPolymerFurniture(212));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.BAYONET)
         .addMod(ModItems.gun_mas36, new WeaponModMASBayonet(213))
         .addMod(ModItems.gun_carbine, new WeaponModCarbineBayonet(219));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.STACK_MAG)
         .addMod(
            new Item[]{ModItems.gun_greasegun, ModItems.gun_uzi, ModItems.gun_uzi_akimbo, ModItems.gun_aberrator, ModItems.gun_aberrator_eott},
            new WeaponModStackMag(214)
         );
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SKIN_SATURNITE)
         .addMod(new Item[]{ModItems.gun_uzi, ModItems.gun_uzi_akimbo}, new WeaponModUziSaturnite(215));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.LAS_SHOTGUN).addMod(new Item[]{ModItems.gun_lasrifle}, new WeaponModLasShotgun(216));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.LAS_CAPACITOR)
         .addMod(new Item[]{ModItems.gun_lasrifle}, new WeaponModLasCapacitor(217));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.LAS_AUTO).addMod(new Item[]{ModItems.gun_lasrifle}, new WeaponModLasAuto(218));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.NICKEL).addMod(new Item[]{ModItems.gun_n_i_4_n_i}, new WeaponModNickel(220, "COIN1"));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.DOUBLOONS)
         .addMod(new Item[]{ModItems.gun_n_i_4_n_i}, new WeaponModNickel(221, "COIN2"));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.DRILL_HSS)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModDrill(222).damage(1.25F).dt(3.0F).pierce(0.15F).harvest(ToolMaterial.EMERALD.ordinal()));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.DRILL_WEAPONSTEEL)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModDrill(223).damage(1.5F).dt(5.0F).pierce(0.2F).aoe(2).harvest(ToolMaterial.EMERALD.ordinal()));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.DRILL_TCALLOY)
         .addMod(
            new Item[]{ModItems.gun_drill},
            new WeaponModDrill(224).damage(2.0F).dt(7.5F).pierce(0.2F).reach(2.0).aoe(3).harvest(ToolMaterial.EMERALD.ordinal() + 1)
         );
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.DRILL_SATURNITE)
         .addMod(
            new Item[]{ModItems.gun_drill},
            new WeaponModDrill(225).damage(3.0F).dt(10.0F).pierce(0.25F).reach(2.0).aoe(3).harvest(ToolMaterial.EMERALD.ordinal() + 2)
         );
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.ENGINE_DIESEL)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModEngine(226).mag(WeaponModEngine.ENGINE_DIESEL).delay(15));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.ENGINE_AVIATION)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModEngine(227).mag(WeaponModEngine.ENGINE_AVIATION).delay(10));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.ENGINE_ELECTRIC)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModEngine(228).mag(WeaponModEngine.ENGINE_ELECTRIC).delay(15));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.ENGINE_TURBO)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModEngine(229).mag(WeaponModEngine.ENGINE_TURBO).delay(5));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.MAGNET)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModDrillFortune(230, "MAGNET", 2));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.SIFTER)
         .addMod(new Item[]{ModItems.gun_drill}, new WeaponModDrillFortune(231, "SIFTER", 1));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModSpecial.CANISTERS).addMod(new Item[]{ModItems.gun_drill}, new WeaponModCanisters(232));
      BulletConfig[] p9 = new BulletConfig[]{XFactory9mm.p9_sp, XFactory9mm.p9_fmj, XFactory9mm.p9_jhp, XFactory9mm.p9_ap};
      BulletConfig[] p45 = new BulletConfig[]{XFactory45.p45_sp, XFactory45.p45_fmj, XFactory45.p45_jhp, XFactory45.p45_ap, XFactory45.p45_du};
      BulletConfig[] p22 = new BulletConfig[]{XFactory22lr.p22_sp, XFactory22lr.p22_fmj, XFactory22lr.p22_jhp, XFactory22lr.p22_ap};
      BulletConfig[] m357 = new BulletConfig[]{XFactory357.m357_sp, XFactory357.m357_fmj, XFactory357.m357_jhp, XFactory357.m357_ap, XFactory357.m357_express};
      BulletConfig[] m44 = new BulletConfig[]{XFactory44.m44_sp, XFactory44.m44_fmj, XFactory44.m44_jhp, XFactory44.m44_ap, XFactory44.m44_express};
      BulletConfig[] r556 = new BulletConfig[]{XFactory556mm.r556_sp, XFactory556mm.r556_fmj, XFactory556mm.r556_jhp, XFactory556mm.r556_ap};
      BulletConfig[] r762 = new BulletConfig[]{
         XFactory762mm.r762_sp, XFactory762mm.r762_fmj, XFactory762mm.r762_jhp, XFactory762mm.r762_ap, XFactory762mm.r762_du, XFactory762mm.r762_he
      };
      BulletConfig[] bmg50 = new BulletConfig[]{
         XFactory50.bmg50_sp, XFactory50.bmg50_fmj, XFactory50.bmg50_jhp, XFactory50.bmg50_ap, XFactory50.bmg50_du, XFactory50.bmg50_he
      };
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.P9)
         .addMod(ModItems.gun_henry, new WeaponModCaliber(300, 28, 10.0F, p9))
         .addMod(ModItems.gun_star_f, new WeaponModCaliber(301, 12, 15.0F, p9))
         .addMod(ModItems.gun_star_f_akimbo, new WeaponModCaliber(302, 12, 15.0F, p9));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.P45)
         .addMod(ModItems.gun_henry, new WeaponModCaliber(310, 28, 10.0F, p45))
         .addMod(ModItems.gun_greasegun, new WeaponModCaliber(311, 24, 3.0F, p45))
         .addMod(ModItems.gun_uzi, new WeaponModCaliber(312, 24, 3.0F, p45))
         .addMod(ModItems.gun_uzi_akimbo, new WeaponModCaliber(313, 24, 3.0F, p45))
         .addMod(ModItems.gun_lag, new WeaponModCaliber(314, 15, 25.0F, p45));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.P22)
         .addMod(ModItems.gun_henry, new WeaponModCaliber(320, 28, 10.0F, p22))
         .addMod(ModItems.gun_uzi, new WeaponModCaliber(321, 40, 3.0F, p22))
         .addMod(ModItems.gun_uzi_akimbo, new WeaponModCaliber(322, 40, 3.0F, p22));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.M357)
         .addMod(ModItems.gun_henry, new WeaponModCaliber(330, 20, 10.0F, m357))
         .addMod(ModItems.gun_lag, new WeaponModCaliber(331, 15, 25.0F, m357));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.M44).addMod(ModItems.gun_lag, new WeaponModCaliber(340, 13, 25.0F, m44));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.R556)
         .addMod(ModItems.gun_henry, new WeaponModCaliber(350, 10, 10.0F, r556))
         .addMod(ModItems.gun_carbine, new WeaponModCaliber(351, 20, 15.0F, r556))
         .addMod(new Item[]{ModItems.gun_minigun, ModItems.gun_minigun_dual}, new WeaponModCaliber(352, 0, 6.0F, r556));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.R762)
         .addMod(ModItems.gun_henry, new WeaponModCaliber(360, 8, 10.0F, r762))
         .addMod(ModItems.gun_g3, new WeaponModCaliber(361, 24, 5.0F, r762));
      new XWeaponModManager.WeaponModDefinition(GunFactory.EnumModCaliber.BMG50)
         .addMod(ModItems.gun_henry, new WeaponModCaliber(370, 5, 10.0F, bmg50))
         .addMod(new Item[]{ModItems.gun_minigun, ModItems.gun_minigun_dual}, new WeaponModCaliber(371, 0, 6.0F, bmg50));
   }

   public static ItemStack[] getUpgradeItems(ItemStack stack, int cfg) {
      if (!stack.hasTagCompound()) {
         return new ItemStack[0];
      } else {
         int[] modIds = stack.stackTagCompound.getIntArray("KEY_MOD_LIST_" + cfg);
         if (modIds.length == 0) {
            return new ItemStack[0];
         } else {
            ItemStack[] mods = new ItemStack[modIds.length];

            for (int i = 0; i < mods.length; i++) {
               IWeaponMod mod = (IWeaponMod)idToMod.get(modIds[i]);
               if (mod != null) {
                  mods[i] = mod != null ? modToStack.get(mod) : null;
                  if (mods[i] != null) {
                     mods[i] = mods[i].copy();
                  }
               }
            }

            return mods;
         }
      }
   }

   public static boolean hasUpgrade(ItemStack stack, int cfg, int id) {
      if (!stack.hasTagCompound()) {
         return false;
      } else {
         int[] modIds = stack.stackTagCompound.getIntArray("KEY_MOD_LIST_" + cfg);

         for (int i = 0; i < modIds.length; i++) {
            if (modIds[i] == id) {
               return true;
            }
         }

         return false;
      }
   }

   public static void changedMagState() {
      changedMagState = true;
   }

   private static void saveMagState(ItemStack stack, int cfg) {
      IMagazine mag = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, cfg).getReceivers(stack)[0].getMagazine(stack);
      if (mag != null) {
         prevMagType = mag.getType(stack, null);
         prevMagCount = mag.getAmount(stack, null);
      }
   }

   private static void restoreMagState(ItemStack stack, int cfg) {
      if (changedMagState) {
         changedMagState = false;
         IMagazine mag = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, cfg).getReceivers(stack)[0].getMagazine(stack);
         if (mag != null) {
            if (mag.getType(stack, null) == prevMagType) {
               mag.setAmount(stack, MathHelper.clamp_int(prevMagCount, 0, mag.getCapacity(stack)));
            } else {
               mag.setAmount(stack, 0);
            }
         }
      }
   }

   public static void install(ItemStack stack, int cfg, ItemStack... mods) {
      saveMagState(stack, cfg);
      uninstall(stack, cfg);
      List<IWeaponMod> toInstall = new ArrayList<>();
      RecipesCommon.ComparableStack gun = new RecipesCommon.ComparableStack(stack);

      for (ItemStack mod : mods) {
         if (mod != null) {
            RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(mod);
            XWeaponModManager.WeaponModDefinition def = stackToMod.get(comp);
            if (def != null) {
               IWeaponMod forGun = def.modByGun.get(gun);
               if (forGun != null) {
                  toInstall.add(forGun);
               } else {
                  forGun = def.modByGun.get(null);
                  if (forGun != null) {
                     toInstall.add(forGun);
                  }
               }
            }
         }
      }

      if (!toInstall.isEmpty()) {
         toInstall.sort(modSorter);
         if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
         }

         int[] modIds = new int[toInstall.size()];

         for (int i = 0; i < modIds.length; i++) {
            IWeaponMod modx = toInstall.get(i);
            modIds[i] = (Integer)idToMod.inverse().get(modx);
            onInstallStack(stack, modToStack.get(modx), cfg);
         }

         stack.stackTagCompound.setIntArray("KEY_MOD_LIST_" + cfg, modIds);
         restoreMagState(stack, cfg);
      }
   }

   public static void uninstall(ItemStack stack, int cfg) {
      if (stack != null && stack.hasTagCompound()) {
         for (ItemStack mod : getUpgradeItems(stack, cfg)) {
            onUninstallStack(stack, mod, cfg);
         }

         stack.stackTagCompound.removeTag("KEY_MOD_LIST_" + cfg);
      }
   }

   public static void onInstallStack(ItemStack gun, ItemStack mod, int cfg) {
      IWeaponMod newMod = modFromStack(gun, mod, cfg);
      if (newMod != null) {
         newMod.onInstall(gun, mod, cfg);
      }
   }

   public static void onUninstallStack(ItemStack gun, ItemStack mod, int cfg) {
      IWeaponMod newMod = modFromStack(gun, mod, cfg);
      if (newMod != null) {
         newMod.onUninstall(gun, mod, cfg);
      }
   }

   public static IWeaponMod modFromStack(ItemStack gun, ItemStack mod, int cfg) {
      if (gun != null && mod != null) {
         XWeaponModManager.WeaponModDefinition def = stackToMod.get(new RecipesCommon.ComparableStack(mod));
         if (def == null) {
            return null;
         } else {
            IWeaponMod newMod = def.modByGun.get(new RecipesCommon.ComparableStack(gun).makeSingular());
            if (newMod == null) {
               newMod = def.modByGun.get(null);
            }

            return newMod;
         }
      } else {
         return null;
      }
   }

   public static boolean isApplicable(ItemStack gun, ItemStack mod, int cfg, boolean checkMutex) {
      IWeaponMod newMod = modFromStack(gun, mod, cfg);
      if (newMod == null) {
         return false;
      } else {
         if (checkMutex) {
            for (int i : gun.stackTagCompound.getIntArray("KEY_MOD_LIST_" + cfg)) {
               IWeaponMod iMod = (IWeaponMod)idToMod.get(i);
               if (iMod != null) {
                  for (String mutex0 : newMod.getSlots()) {
                     for (String mutex1 : iMod.getSlots()) {
                        if (mutex0.equals(mutex1)) {
                           return false;
                        }
                     }
                  }
               }
            }
         }

         return true;
      }
   }

   public static <T> T eval(T base, ItemStack stack, String key, Object parent, int cfg) {
      if (stack == null) {
         return base;
      } else if (!stack.hasTagCompound()) {
         return base;
      } else {
         for (int i : stack.stackTagCompound.getIntArray("KEY_MOD_LIST_" + cfg)) {
            IWeaponMod mod = (IWeaponMod)idToMod.get(i);
            if (mod != null) {
               base = mod.eval(base, stack, key, parent);
            }
         }

         return base;
      }
   }

   public static class WeaponModDefinition {
      public HashMap<RecipesCommon.ComparableStack, IWeaponMod> modByGun = new HashMap<>();
      public ItemStack stack;

      public WeaponModDefinition(ItemStack stack) {
         this.stack = stack;
         XWeaponModManager.stackToMod.put(new RecipesCommon.ComparableStack(stack), this);
      }

      public WeaponModDefinition(GunFactory.EnumModGeneric num) {
         this(new ItemStack(ModItems.weapon_mod_generic, 1, num.ordinal()));
      }

      public WeaponModDefinition(GunFactory.EnumModSpecial num) {
         this(new ItemStack(ModItems.weapon_mod_special, 1, num.ordinal()));
      }

      public WeaponModDefinition(GunFactory.EnumModCaliber num) {
         this(new ItemStack(ModItems.weapon_mod_caliber, 1, num.ordinal()));
      }

      public XWeaponModManager.WeaponModDefinition addMod(ItemStack gun, IWeaponMod mod) {
         return this.addMod(new RecipesCommon.ComparableStack(gun), mod);
      }

      public XWeaponModManager.WeaponModDefinition addMod(Item gun, IWeaponMod mod) {
         return this.addMod(new RecipesCommon.ComparableStack(gun), mod);
      }

      public XWeaponModManager.WeaponModDefinition addMod(Item[] gun, IWeaponMod mod) {
         for (Item item : gun) {
            this.addMod(new RecipesCommon.ComparableStack(item), mod);
         }

         return this;
      }

      public XWeaponModManager.WeaponModDefinition addMod(RecipesCommon.ComparableStack gun, IWeaponMod mod) {
         this.modByGun.put(gun, mod);
         XWeaponModManager.modToStack.put(mod, this.stack);
         if (gun != null) {
            ItemGunBaseNT nt = (ItemGunBaseNT)gun.item;
            RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(this.stack);
            if (!nt.recognizedMods.contains(comp)) {
               nt.recognizedMods.add(comp);
            }
         }

         return this;
      }

      public XWeaponModManager.WeaponModDefinition addDefault(IWeaponMod mod) {
         return this.addMod((RecipesCommon.ComparableStack)null, mod);
      }
   }
}
