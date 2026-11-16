package com.hbm.entity;

import com.hbm.entity.cart.EntityMinecartCrate;
import com.hbm.entity.cart.EntityMinecartDestroyer;
import com.hbm.entity.cart.EntityMinecartOre;
import com.hbm.entity.cart.EntityMinecartPowder;
import com.hbm.entity.cart.EntityMinecartSemtex;
import com.hbm.entity.effect.EntityBlackHole;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.effect.EntityCloudSolinium;
import com.hbm.entity.effect.EntityCloudTom;
import com.hbm.entity.effect.EntityEMPBlast;
import com.hbm.entity.effect.EntityFalloutRain;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.effect.EntityMist;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.effect.EntityQuasar;
import com.hbm.entity.effect.EntityRagingVortex;
import com.hbm.entity.effect.EntitySpear;
import com.hbm.entity.effect.EntityVortex;
import com.hbm.entity.grenade.EntityDisperserCanister;
import com.hbm.entity.grenade.EntityGrenadeBouncyGeneric;
import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.entity.grenade.EntityWastePearl;
import com.hbm.entity.item.EntityBoatRubber;
import com.hbm.entity.item.EntityDeliveryDrone;
import com.hbm.entity.item.EntityFallingBlockNT;
import com.hbm.entity.item.EntityFireworks;
import com.hbm.entity.item.EntityItemBuoyant;
import com.hbm.entity.item.EntityItemWaste;
import com.hbm.entity.item.EntityMinecartTest;
import com.hbm.entity.item.EntityMovingItem;
import com.hbm.entity.item.EntityMovingPackage;
import com.hbm.entity.item.EntityParachuteCrate;
import com.hbm.entity.item.EntityRequestDrone;
import com.hbm.entity.item.EntityTNTPrimedBase;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.entity.logic.EntityBomber;
import com.hbm.entity.logic.EntityC130;
import com.hbm.entity.logic.EntityDeathBlast;
import com.hbm.entity.logic.EntityEMP;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.entity.logic.EntityOrbitalLaser;
import com.hbm.entity.logic.EntityTomBlast;
import com.hbm.entity.logic.EntityWaypoint;
import com.hbm.entity.missile.EntityBobmazon;
import com.hbm.entity.missile.EntityMissileAntiBallistic;
import com.hbm.entity.missile.EntityMissileCustom;
import com.hbm.entity.missile.EntityMissileShuttle;
import com.hbm.entity.missile.EntityMissileStealth;
import com.hbm.entity.missile.EntityMissileTier0;
import com.hbm.entity.missile.EntityMissileTier1;
import com.hbm.entity.missile.EntityMissileTier2;
import com.hbm.entity.missile.EntityMissileTier3;
import com.hbm.entity.missile.EntityMissileTier4;
import com.hbm.entity.missile.EntityRocketLambda;
import com.hbm.entity.missile.EntityRocketSoyuz;
import com.hbm.entity.missile.EntitySatellitePod;
import com.hbm.entity.missile.EntitySoyuzCapsule;
import com.hbm.entity.mob.EntityBlockSpider;
import com.hbm.entity.mob.EntityCreeperGold;
import com.hbm.entity.mob.EntityCreeperNuclear;
import com.hbm.entity.mob.EntityCreeperPhosgene;
import com.hbm.entity.mob.EntityCreeperTainted;
import com.hbm.entity.mob.EntityCreeperVolatile;
import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.entity.mob.EntityDuck;
import com.hbm.entity.mob.EntityDummy;
import com.hbm.entity.mob.EntityFBI;
import com.hbm.entity.mob.EntityFBIDrone;
import com.hbm.entity.mob.EntityGhost;
import com.hbm.entity.mob.EntityHunterChopper;
import com.hbm.entity.mob.EntityMaskMan;
import com.hbm.entity.mob.EntityParasiteMaggot;
import com.hbm.entity.mob.EntityPigeon;
import com.hbm.entity.mob.EntityPlasticBag;
import com.hbm.entity.mob.EntityQuackos;
import com.hbm.entity.mob.EntityRADBeast;
import com.hbm.entity.mob.EntityTaintCrab;
import com.hbm.entity.mob.EntityTeslaCrab;
import com.hbm.entity.mob.EntityUFO;
import com.hbm.entity.mob.EntityUndeadSoldier;
import com.hbm.entity.mob.botprime.EntityBOTPrimeBody;
import com.hbm.entity.mob.botprime.EntityBOTPrimeHead;
import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.entity.mob.glyphid.EntityGlyphidBehemoth;
import com.hbm.entity.mob.glyphid.EntityGlyphidBlaster;
import com.hbm.entity.mob.glyphid.EntityGlyphidBombardier;
import com.hbm.entity.mob.glyphid.EntityGlyphidBrawler;
import com.hbm.entity.mob.glyphid.EntityGlyphidBrenda;
import com.hbm.entity.mob.glyphid.EntityGlyphidDigger;
import com.hbm.entity.mob.glyphid.EntityGlyphidNuclear;
import com.hbm.entity.mob.glyphid.EntityGlyphidScout;
import com.hbm.entity.particle.EntityChlorineFX;
import com.hbm.entity.particle.EntityCloudFX;
import com.hbm.entity.particle.EntityFogFX;
import com.hbm.entity.particle.EntityOrangeFX;
import com.hbm.entity.particle.EntityPinkCloudFX;
import com.hbm.entity.projectile.EntityAcidBomb;
import com.hbm.entity.projectile.EntityArtilleryRocket;
import com.hbm.entity.projectile.EntityArtilleryShell;
import com.hbm.entity.projectile.EntityB92Beam;
import com.hbm.entity.projectile.EntityBombletZeta;
import com.hbm.entity.projectile.EntityBoxcar;
import com.hbm.entity.projectile.EntityBuilding;
import com.hbm.entity.projectile.EntityBullet;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBaseMK4CL;
import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.entity.projectile.EntityBurningFOEQ;
import com.hbm.entity.projectile.EntityChemical;
import com.hbm.entity.projectile.EntityChopperMine;
import com.hbm.entity.projectile.EntityCog;
import com.hbm.entity.projectile.EntityCoin;
import com.hbm.entity.projectile.EntityDuchessGambit;
import com.hbm.entity.projectile.EntityFallingNuke;
import com.hbm.entity.projectile.EntityMeteor;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.entity.projectile.EntityRubble;
import com.hbm.entity.projectile.EntitySawblade;
import com.hbm.entity.projectile.EntityShrapnel;
import com.hbm.entity.projectile.EntitySiegeLaser;
import com.hbm.entity.projectile.EntityTom;
import com.hbm.entity.projectile.EntityTorpedo;
import com.hbm.entity.projectile.EntityZirnoxDebris;
import com.hbm.entity.train.EntityRailCarBase;
import com.hbm.entity.train.EntityRailCarRidable;
import com.hbm.entity.train.TrainCargoTram;
import com.hbm.entity.train.TrainCargoTramTrailer;
import com.hbm.main.MainRegistry;
import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMushroomIsland;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

public class EntityMappings {
   public static List<Tuple.Quartet<Class<? extends Entity>, String, Integer, Boolean>> entityMappings = new ArrayList<>();
   public static List<Tuple.Quartet<Class<? extends Entity>, String, Integer, Integer>> mobMappings = new ArrayList<>();

   public static void writeMappings() {
      addEntity(EntityBullet.class, "entity_bullet", 250);
      addEntity(EntityMissileTier1.EntityMissileGeneric.class, "entity_missile_generic", 1000);
      addEntity(EntityMissileTier1.EntityMissileDecoy.class, "entity_missile_decoy", 1000);
      addEntity(EntityMissileTier2.EntityMissileStrong.class, "entity_missile_strong", 1000);
      addEntity(EntityMissileTier4.EntityMissileNuclear.class, "entity_missile_nuclear", 1000);
      addEntity(EntityMissileTier1.EntityMissileCluster.class, "entity_missile_cluster", 1000);
      addEntity(EntityMissileTier1.EntityMissileIncendiary.class, "entity_missile_incendiary", 1000);
      addEntity(EntityMissileAntiBallistic.class, "entity_missile_anti", 1000);
      addEntity(EntityMissileTier1.EntityMissileBunkerBuster.class, "entity_missile_buster", 1000);
      addEntity(EntityMissileTier2.EntityMissileIncendiaryStrong.class, "entity_missile_incendiary_strong", 1000);
      addEntity(EntityMissileTier2.EntityMissileClusterStrong.class, "entity_missile_cluster_strong", 1000);
      addEntity(EntityMissileTier2.EntityMissileBusterStrong.class, "entity_missile_buster_strong", 1000);
      addEntity(EntityMissileTier3.EntityMissileBurst.class, "entity_missile_burst", 1000);
      addEntity(EntityMissileTier3.EntityMissileInferno.class, "entity_missile_inferno", 1000);
      addEntity(EntityMissileTier3.EntityMissileRain.class, "entity_missile_rain", 1000);
      addEntity(EntityMissileTier3.EntityMissileDrill.class, "entity_missile_drill", 1000);
      addEntity(EntityMissileTier4.EntityMissileMirv.class, "entity_missile_mirv", 1000);
      addEntity(EntityChopperMine.class, "entity_chopper_mine", 1000);
      addEntity(EntityCloudFleija.class, "entity_cloud_fleija", 500);
      addEntity(EntityFalloutRain.class, "entity_fallout", 1000);
      addEntity(EntityEMPBlast.class, "entity_emp_blast", 1000);
      addEntity(EntityRubble.class, "entity_rubble", 1000);
      addEntity(EntityShrapnel.class, "entity_shrapnel", 1000);
      addEntity(EntityBlackHole.class, "entity_black_hole", 250);
      addEntity(EntityMinecartTest.class, "entity_minecart_test", 1000);
      addEntity(EntityMissileTier4.EntityMissileDoomsday.class, "entity_missile_doomsday", 1000);
      addEntity(EntityMissileTier4.EntityMissileDoomsdayRusted.class, "entity_missile_doomsday_rusted", 1000);
      addEntity(EntityNukeExplosionMK3.class, "entity_nuke_mk3", 1000);
      addEntity(EntityVortex.class, "entity_vortex", 250);
      addEntity(EntityMeteor.class, "entity_meteor", 250);
      addEntity(EntityBoxcar.class, "entity_boxcar", 1000);
      addEntity(EntityTorpedo.class, "entity_torpedo", 1000);
      addEntity(EntityMissileTier0.EntityMissileTaint.class, "entity_missile_taint", 1000);
      addEntity(EntityNukeExplosionMK5.class, "entity_nuke_mk5", 1000);
      addEntity(EntityCloudFleijaRainbow.class, "entity_cloud_rainbow", 1000);
      addEntity(EntityB92Beam.class, "entity_beam_bomb", 1000);
      addEntity(EntityMissileTier0.EntityMissileTest.class, "entity_missile_test_mk2", 1000);
      addEntity(EntityMissileTier0.EntityMissileMicro.class, "entity_missile_micronuclear", 1000);
      addEntity(EntityCloudSolinium.class, "entity_cloud_rainbow", 1000);
      addEntity(EntityRagingVortex.class, "entity_raging_vortex", 250);
      addEntity(EntityMissileTier0.EntityMissileBHole.class, "entity_missile_blackhole", 1000);
      addEntity(EntityMissileTier0.EntityMissileSchrabidium.class, "entity_missile_schrabidium", 1000);
      addEntity(EntityMissileTier0.EntityMissileEMP.class, "entity_missile_emp", 1000);
      addEntity(EntityChlorineFX.class, "entity_chlorine_fx", 1000);
      addEntity(EntityPinkCloudFX.class, "entity_pink_cloud_fx", 1000);
      addEntity(EntityCloudFX.class, "entity_cloud_fx", 1000);
      addEntity(EntityBomber.class, "entity_bomber", 1000);
      addEntity(EntityC130.class, "entity_c130", 1000);
      addEntity(EntityBombletZeta.class, "entity_zeta", 1000);
      addEntity(EntityOrangeFX.class, "entity_agent_orange", 1000);
      addEntity(EntityDeathBlast.class, "entity_laser_blast", 1000);
      addEntity(EntityOrbitalLaser.class, "entity_orbital_laser", 1000);
      addEntity(EntityBurningFOEQ.class, "entity_burning_foeq", 1000);
      addEntity(EntityFallingNuke.class, "entity_falling_bomb", 1000);
      addEntity(EntityBulletBaseNT.class, "entity_bullet_mk3", 250, false);
      addEntity(EntityBulletBaseMK4.class, "entity_bullet_mk4", 250, false);
      addEntity(EntityBulletBaseMK4CL.class, "entity_bullet_mk4_cl", 250, false);
      addEntity(EntityBulletBeamBase.class, "entity_beam_mk4", 250, false);
      addEntity(EntityGrenadeUniversal.class, "entity_grenade_universal", 250, false);
      addEntity(EntitySatellitePod.class, "entity_miner_lander", 1000);
      addEntity(EntityFogFX.class, "entity_nuclear_fog", 1000);
      addEntity(EntityDuchessGambit.class, "entity_duchessgambit", 1000);
      addEntity(EntityMissileTier2.EntityMissileEMPStrong.class, "entity_missile_emp_strong", 1000);
      addEntity(EntityEMP.class, "entity_emp_logic", 1000);
      addEntity(EntityBobmazon.class, "entity_bobmazon_delivery", 1000);
      addEntity(EntityMissileCustom.class, "entity_custom_missile", 1000);
      addEntity(EntityBalefire.class, "entity_balefire", 1000);
      addEntity(EntityTom.class, "entity_tom_the_moonstone", 1000);
      addEntity(EntityTomBlast.class, "entity_tom_bust", 1000);
      addEntity(EntityBuilding.class, "entity_falling_building", 1000);
      addEntity(EntityRocketSoyuz.class, "entity_soyuz", 1000);
      addEntity(EntityRocketLambda.class, "entity_lambda_rocket", 1000);
      addEntity(EntitySoyuzCapsule.class, "entity_soyuz_capsule", 1000);
      addEntity(EntityParachuteCrate.class, "entity_parachute_crate", 1000);
      addEntity(EntityMovingItem.class, "entity_c_item", 1000);
      addEntity(EntityMovingPackage.class, "entity_c_package", 1000);
      addEntity(EntityDeliveryDrone.class, "entity_delivery_drone", 250, false);
      addEntity(EntityRequestDrone.class, "entity_request_drone", 250, false);
      addEntity(EntityCloudTom.class, "entity_moonstone_blast", 1000);
      addEntity(EntityFireworks.class, "entity_firework_ball", 1000);
      addEntity(EntityWastePearl.class, "entity_waste_pearl", 1000);
      addEntity(EntityBOTPrimeHead.class, "entity_balls_o_tron", 1000);
      addEntity(EntityBOTPrimeBody.class, "entity_balls_o_tron_seg", 1000);
      addEntity(EntityBlockSpider.class, "entity_taintcrawler", 1000);
      addEntity(EntityRBMKDebris.class, "entity_rbmk_debris", 1000);
      addEntity(EntityUFO.class, "entity_ntm_ufo", 1000);
      addEntity(EntityQuasar.class, "entity_digamma_quasar", 250);
      addEntity(EntitySpear.class, "entity_digamma_spear", 1000);
      addEntity(EntityMissileTier4.EntityMissileVolcano.class, "entity_missile_volcano", 1000);
      addEntity(EntityMissileShuttle.class, "entity_missile_shuttle", 1000);
      addEntity(EntityZirnoxDebris.class, "entity_zirnox_debris", 1000);
      addEntity(EntityGhost.class, "entity_ntm_ghost", 1000);
      addEntity(EntitySiegeLaser.class, "entity_ntm_siege_laser", 1000);
      addEntity(EntityTNTPrimedBase.class, "entity_ntm_tnt_primed", 1000);
      addEntity(EntityGrenadeBouncyGeneric.class, "entity_grenade_bouncy_generic", 250);
      addEntity(EntityMinecartCrate.class, "entity_ntm_cart_crate", 250, false);
      addEntity(EntityMinecartDestroyer.class, "entity_ntm_cart_destroyer", 250, false);
      addEntity(EntityMinecartOre.class, "entity_ntm_cart_ore", 250, false);
      addEntity(EntityMinecartPowder.class, "entity_ntm_cart_powder", 250, false);
      addEntity(EntityMinecartSemtex.class, "entity_ntm_cart_semtex", 250, false);
      addEntity(EntityNukeTorex.class, "entity_effect_torex", 250, false);
      addEntity(EntityArtilleryShell.class, "entity_artillery_shell", 1000);
      addEntity(EntityArtilleryRocket.class, "entity_himars", 1000);
      addEntity(EntityCog.class, "entity_stray_cog", 1000);
      addEntity(EntitySawblade.class, "entity_stray_saw", 1000);
      addEntity(EntityChemical.class, "entity_chemthrower_splash", 1000);
      addEntity(EntityMist.class, "entity_mist", 250, false);
      addEntity(EntityFireLingering.class, "entity_fire_lingering", 250, false);
      addEntity(EntityAcidBomb.class, "entity_acid_bomb", 1000);
      addEntity(EntityFallingBlockNT.class, "entity_falling_block_nt", 1000);
      addEntity(EntityBoatRubber.class, "entity_rubber_boat", 250, false);
      addEntity(EntityMissileStealth.class, "entity_missile_stealth", 1000);
      addEntity(EntityCoin.class, "entity_coin", 1000);
      addEntity(EntityItemWaste.class, "entity_item_waste", 100);
      addEntity(EntityItemBuoyant.class, "entity_item_buoyant", 100);
      addEntity(EntityRailCarRidable.SeatDummyEntity.class, "entity_ntm_seat_dummy", 250, false);
      addEntity(EntityRailCarBase.BoundingBoxDummyEntity.class, "entity_ntm_bounding_dummy", 250, false);
      addEntity(TrainCargoTram.class, "entity_ntm_cargo_tram", 250, false);
      addEntity(TrainCargoTramTrailer.class, "entity_ntm_cargo_tram_trailer", 250, false);
      addEntity(EntityDisperserCanister.class, "entity_disperser", 250);
      addEntity(EntityWaypoint.class, "entity_waypoint", 250, false);
      addMob(EntityCreeperNuclear.class, "entity_mob_nuclear_creeper", 2113841, 7720448);
      addMob(EntityCreeperTainted.class, "entity_mob_tainted_creeper", 8469403, 14098397);
      addMob(EntityCreeperPhosgene.class, "entity_mob_phosgene_creeper", 14930840, 12099691);
      addMob(EntityCreeperVolatile.class, "entity_mob_volatile_creeper", 12747091, 5060652);
      addMob(EntityCreeperGold.class, "entity_mob_gold_creeper", 15515958, 10390334);
      addMob(EntityHunterChopper.class, "entity_mob_hunter_chopper", 32, 2960754);
      addMob(EntityCyberCrab.class, "entity_cyber_crab", 11184810, 4473924);
      addMob(EntityTeslaCrab.class, "entity_tesla_crab", 11184810, 4456448);
      addMob(EntityTaintCrab.class, "entity_taint_crab", 11184810, 16711935);
      addMob(EntityMaskMan.class, "entity_mob_mask_man", 8488306, 13091255);
      addMob(EntityDuck.class, "entity_fucc_a_ducc", 13684944, 16760576);
      addMob(EntityQuackos.class, "entity_elder_one", 13684944, 16760576);
      addMob(EntityPigeon.class, "entity_pigeon", 13158861, 8751252);
      addMob(EntityFBI.class, "entity_ntm_fbi", 32768, 4210752);
      addMob(EntityFBIDrone.class, "entity_ntm_fbi_drone", 32768, 4210752);
      addMob(EntityRADBeast.class, "entity_ntm_radiation_blaze", 3158064, 32768);
      addMob(EntityGlyphid.class, "entity_glyphid", 7490081, 13810546);
      addMob(EntityGlyphidBrawler.class, "entity_glyphid_brawler", 2568248, 13810546);
      addMob(EntityGlyphidBehemoth.class, "entity_glyphid_behemoth", 2522880, 13810546);
      addMob(EntityGlyphidBrenda.class, "entity_glyphid_brenda", 5226688, 10526880);
      addMob(EntityGlyphidBombardier.class, "entity_glyphid_bombardier", 14539033, 14399389);
      addMob(EntityGlyphidBlaster.class, "entity_glyphid_blaster", 14169911, 14399389);
      addMob(EntityGlyphidScout.class, "entity_glyphid_scout", 2568248, 12182379);
      addMob(EntityGlyphidNuclear.class, "entity_glyphid_nuclear", 2522880, 10526880);
      addMob(EntityGlyphidDigger.class, "entity_glyphid_digger", 2568248, 7490081);
      addMob(EntityPlasticBag.class, "entity_plastic_bag", 13684944, 8421504);
      addMob(EntityParasiteMaggot.class, "entity_parasite_maggot", 13684944, 8421504);
      addMob(EntityDummy.class, "entity_ntm_test_dummy", 16777215, 0);
      addMob(EntityUndeadSoldier.class, "entity_ntm_undead_soldier", 7642928, 7101252);
      addSpawn(EntityCreeperPhosgene.class, 5, 1, 1, EnumCreatureType.monster, BiomeGenBase.getBiomeGenArray());
      addSpawn(EntityCreeperVolatile.class, 10, 1, 1, EnumCreatureType.monster, BiomeGenBase.getBiomeGenArray());
      addSpawn(EntityCreeperGold.class, 1, 1, 1, EnumCreatureType.monster, BiomeGenBase.getBiomeGenArray());
      addSpawn(EntityPlasticBag.class, 1, 1, 3, EnumCreatureType.waterCreature, BiomeDictionary.getBiomesForType(Type.OCEAN));
      addSpawn(EntityPigeon.class, 1, 5, 10, EnumCreatureType.creature, BiomeDictionary.getBiomesForType(Type.PLAINS));
      int id = 0;

      for (Tuple.Quartet<Class<? extends Entity>, String, Integer, Boolean> entry : entityMappings) {
         ModEntityList.registerEntity(entry.getW(), entry.getX(), id++, MainRegistry.instance, entry.getY(), 1, entry.getZ());
      }

      for (Tuple.Quartet<Class<? extends Entity>, String, Integer, Integer> entry : mobMappings) {
         ModEntityList.registerEntity(entry.getW(), entry.getX(), id++, MainRegistry.instance, entry.getY(), entry.getZ());
      }
   }

   private static void addEntity(Class<? extends Entity> clazz, String name, int trackingRange) {
      addEntity(clazz, name, trackingRange, true);
   }

   private static void addEntity(Class<? extends Entity> clazz, String name, int trackingRange, boolean velocityUpdates) {
      entityMappings.add(new Tuple.Quartet<>(clazz, name, trackingRange, velocityUpdates));
   }

   private static void addMob(Class<? extends Entity> clazz, String name, int color1, int color2) {
      mobMappings.add(new Tuple.Quartet<>(clazz, name, color1, color2));
   }

   public static void addSpawn(
      Class<? extends EntityLiving> entityClass, int weightedProb, int min, int max, EnumCreatureType typeOfCreature, BiomeGenBase... biomes
   ) {
      for (BiomeGenBase biome : biomes) {
         if (biome != null && !(biome instanceof BiomeGenMushroomIsland)) {
            List<SpawnListEntry> spawns = biome.getSpawnableList(typeOfCreature);

            for (SpawnListEntry entry : spawns) {
               if (entry.entityClass == entityClass) {
                  entry.itemWeight = weightedProb;
                  entry.minGroupCount = min;
                  entry.maxGroupCount = max;
                  break;
               }
            }

            spawns.add(new SpawnListEntry(entityClass, weightedProb, min, max));
         }
      }
   }
}
