package com.hbm.main;

import com.hbm.animloader.AnimatedModel;
import com.hbm.animloader.Animation;
import com.hbm.animloader.ColladaLoader;
import com.hbm.render.anim.AnimationLoader;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.HFRWavefrontObjectVBO;
import com.hbm.render.loader.IModelCustomNamed;
import java.util.HashMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

public class ResourceManager {
   public static final IModelCustom turret_chekhov = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_chekhov.obj")).asVBO();
   public static final IModelCustom turret_jeremy = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_jeremy.obj")).asVBO();
   public static final IModelCustom turret_tauon = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_tauon.obj")).asVBO();
   public static final IModelCustom turret_richard = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_richard.obj")).asVBO();
   public static final IModelCustom turret_howard = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_howard.obj")).asVBO();
   public static final IModelCustom turret_maxwell = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_microwave.obj")).asVBO();
   public static final IModelCustom turret_fritz = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_fritz.obj")).asVBO();
   public static final IModelCustom turret_arty = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_arty.obj")).asVBO();
   public static final IModelCustom turret_himars = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_himars.obj")).asVBO();
   public static final IModelCustom turret_sentry = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_sentry.obj")).asVBO();
   public static final IModelCustom turret_howard_damaged = new HFRWavefrontObject(new ResourceLocation("hbm", "models/turrets/turret_howard_damaged.obj"))
      .asVBO();
   public static final IModelCustom heater_firebox = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/firebox.obj")).noSmooth().asVBO();
   public static final IModelCustom heater_oven = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/heating_oven.obj")).noSmooth().asVBO();
   public static final IModelCustom heater_oilburner = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/oilburner.obj")).asVBO();
   public static final IModelCustom heater_electric = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/electric_heater.obj"))
      .noSmooth()
      .asVBO();
   public static final IModelCustom heater_heatex = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/heatex.obj")).asVBO();
   public static final IModelCustom stirling = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/stirling.obj"));
   public static final IModelCustom sawmill = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/sawmill.obj"));
   public static final IModelCustom crucible_heat = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/crucible.obj"));
   public static final IModelCustom boiler = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/boiler.obj")).asVBO();
   public static final IModelCustom boiler_burst = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/boiler_burst.obj")).asVBO();
   public static final IModelCustom boiler_industrial = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/industrial_boiler.obj")).asVBO();
   public static final IModelCustom hephaestus = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/hephaestus.obj")).asVBO();
   public static final IModelCustom strand_caster = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/strand_caster.obj"));
   public static final IModelCustom furnace_iron = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/furnace_iron.obj"));
   public static final IModelCustom furnace_steel = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/furnace_steel.obj"));
   public static final IModelCustom combination_oven = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/combination_oven.obj"));
   public static final IModelCustom blast_furnace = new HFRWavefrontObject("models/machines/blast_furnace.obj").noSmooth().asVBO();
   public static final IModelCustom mine_ap = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/ap_mine.obj")).asVBO();
   public static final IModelCustom mine_marelet = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/marelet.obj")).asVBO();
   public static final IModelCustom mine_fat = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/bombs/mine_fat.obj"));
   public static final IModelCustom mine_naval = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/naval_mine.obj")).asVBO();
   public static final IModelCustom derrick = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/derrick.obj")).asVBO();
   public static final IModelCustom pumpjack = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/pumpjack.obj")).asVBO();
   public static final IModelCustom fracking_tower = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/fracking_tower.obj")).asVBO();
   public static final IModelCustom refinery = new HFRWavefrontObject(new ResourceLocation("hbm", "models/refinery.obj")).asVBO();
   public static final IModelCustom vacuum_distill = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/vacuum_distill.obj")).asVBO();
   public static final IModelCustom refinery_exploded = new HFRWavefrontObject(new ResourceLocation("hbm", "models/refinery_exploded.obj")).asVBO();
   public static final IModelCustom fraction_tower = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/fraction_tower.obj"));
   public static final IModelCustom fraction_spacer = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/fraction_spacer.obj"));
   public static final IModelCustom cracking_tower = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/catalytic_cracker.obj")).asVBO();
   public static final IModelCustom catalytic_reformer = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/catalytic_reformer.obj")).asVBO();
   public static final IModelCustom hydrotreater = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/hydrotreater.obj")).asVBO();
   public static final IModelCustom liquefactor = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/liquefactor.obj")).asVBO();
   public static final IModelCustom solidifier = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/solidifier.obj")).asVBO();
   public static final IModelCustom compressor = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/compressor.obj")).asVBO();
   public static final IModelCustom compressor_compact = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/compressor_compact.obj")).asVBO();
   public static final IModelCustom coker = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/coker.obj")).asVBO();
   public static final IModelCustom pyrooven = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/pyrooven.obj")).asVBO();
   public static final IModelCustom oilflare = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/flare_stack.obj")).asVBO();
   public static final IModelCustom chimney_brick = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/chimney_brick.obj")).asVBO();
   public static final IModelCustom chimney_industrial = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/chimney_industrial.obj")).asVBO();
   public static final IModelCustom fluidtank = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fluidtank.obj")).asVBO();
   public static final IModelCustom fluidtank_exploded = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fluidtank_exploded.obj")).asVBO();
   public static final IModelCustom bat9000 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/bat9000.obj")).asVBO();
   public static final IModelCustom bigasstank = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/bigasstank.obj")).asVBO();
   public static final IModelCustom orbus = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/orbus.obj")).asVBO();
   public static final IModelCustom turbofan = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/turbofan.obj")).asVBO();
   public static final IModelCustom turbinegas = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/turbinegas.obj")).asVBO();
   public static final IModelCustom pump = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/pump.obj")).asVBO();
   public static final IModelCustom steam_engine = new HFRWavefrontObject("models/machines/steam_engine.obj").asVBO();
   public static final IModelCustom turbine = new HFRWavefrontObject("models/machines/turbine.obj").asVBO();
   public static final IModelCustom industrial_turbine = new HFRWavefrontObject("models/machines/industrial_turbine.obj").asVBO();
   public static final IModelCustom chungus = new HFRWavefrontObject("models/machines/chungus.obj").asVBO();
   public static final IModelCustom tower_small = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/tower_small.obj")).asVBO();
   public static final IModelCustom tower_large = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/tower_large.obj")).asVBO();
   public static final IModelCustom intake = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/intake.obj")).asVBO();
   public static final IModelCustom condenser = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/condenser.obj")).asVBO();
   public static final IModelCustom wood_burner = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/wood_burner.obj")).asVBO();
   public static final IModelCustom igen = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/igen.obj"));
   public static final IModelCustom dieselgen = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/dieselgen.obj")).asVBO();
   public static final IModelCustom combustion_engine = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/combustion_engine.obj")).asVBO();
   public static final IModelCustom press_body = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/press_body.obj"));
   public static final IModelCustom press_head = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/press_head.obj"));
   public static final IModelCustom epress_body = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/epress_body.obj"));
   public static final IModelCustom epress_head = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/epress_head.obj"));
   public static final IModelCustom conveyor_press = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/conveyor_press.obj"));
   public static final IModelCustom ammo_press = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/ammo_press.obj")).asVBO();
   public static final IModelCustom annihilator = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/annihilator.obj")).asVBO();
   public static final IModelCustom rock_mill = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/rockmill.obj")).asVBO();
   public static final IModelCustom assembly_machine = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/assembly_machine.obj")).asVBO();
   public static final IModelCustom assembly_factory = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/assembly_factory.obj")).asVBO();
   public static final IModelCustom chemical_plant = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/chemical_plant.obj")).asVBO();
   public static final IModelCustom chemical_factory = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/chemical_factory.obj")).asVBO();
   public static final IModelCustom purex = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/purex.obj")).asVBO();
   public static final IModelCustom supercomputer = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/supercomputer.obj")).asVBO();
   public static final IModelCustom mixer = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/mixer.obj")).asVBO();
   public static final IModelCustom arc_welder = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/arc_welder.obj")).noSmooth().asVBO();
   public static final IModelCustom soldering_station = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/soldering_station.obj"))
      .noSmooth()
      .asVBO();
   public static final IModelCustom arc_furnace = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/arc_furnace.obj")).asVBO();
   public static final IModelCustom tank = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/tank.obj"));
   public static final IModelCustom centrifuge = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/centrifuge.obj")).asVBO();
   public static final IModelCustom gascent = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/gascent.obj")).asVBO();
   public static final IModelCustom silex = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/silex.obj")).asVBO();
   public static final IModelCustom fel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/fel.obj")).asVBO();
   public static final IModelCustom microwave = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/microwave.obj"));
   public static final IModelCustom autosaw = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/autosaw.obj")).noSmooth().asVBO();
   public static final IModelCustom thresher = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/thresher.obj")).asVBO();
   public static final IModelCustom mining_drill = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/mining_drill.obj")).asVBO();
   public static final IModelCustom ore_slopper = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/ore_slopper.obj")).asVBO();
   public static final IModelCustom mining_laser = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/mining_laser.obj")).asVBO();
   public static final IModelCustom crystallizer = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/acidizer.obj")).asVBO();
   public static final IModelCustom cyclotron = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/cyclotron.obj")).asVBO();
   public static final IModelCustom pa_source = new HFRWavefrontObject(new ResourceLocation("hbm", "models/particleaccelerator/source.obj")).asVBO();
   public static final IModelCustom pa_beamline = new HFRWavefrontObject(new ResourceLocation("hbm", "models/particleaccelerator/beamline.obj")).asVBO();
   public static final IModelCustom pa_rfc = new HFRWavefrontObject(new ResourceLocation("hbm", "models/particleaccelerator/rfc.obj")).asVBO();
   public static final IModelCustom pa_quadrupole = new HFRWavefrontObject(new ResourceLocation("hbm", "models/particleaccelerator/quadrupole.obj")).asVBO();
   public static final IModelCustom pa_dipole = new HFRWavefrontObject(new ResourceLocation("hbm", "models/particleaccelerator/dipole.obj")).asVBO();
   public static final IModelCustom pa_detector = new HFRWavefrontObject(new ResourceLocation("hbm", "models/particleaccelerator/detector.obj")).asVBO();
   public static final IModelCustom exposure_chamber = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/exposure_chamber.obj")).asVBO();
   public static final IModelCustom rtg = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/rtg.obj")).noSmooth();
   public static final IModelCustom waste_drum = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/drum.obj"));
   public static final IModelCustom deuterium_tower = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/machine_deuterium_tower.obj"))
      .asVBO();
   public static final IModelCustom dfc_emitter = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/core_emitter.obj"));
   public static final IModelCustom dfc_receiver = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/core_receiver.obj"));
   public static final IModelCustom dfc_injector = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/core_injector.obj"));
   public static final IModelCustom fan = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/fan.obj"));
   public static final IModelCustom piston_inserter = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/piston_inserter.obj"));
   public static final IModelCustom sphere_ruv = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/sphere_ruv.obj"));
   public static final IModelCustom sphere_iuv = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/sphere_iuv.obj"));
   public static final IModelCustom sphere_uv = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/sphere_uv.obj"));
   public static final IModelCustom sphere_new = new HFRWavefrontObject(new ResourceLocation("hbm", "models/sphere_new.obj")).asVBO();
   public static final IModelCustom meteor = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/weapons/meteor.obj"));
   public static final IModelCustom radgen = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/radgen.obj"));
   public static final IModelCustom geiger = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/geiger_counter.obj")).asVBO();
   public static final IModelCustom reactor_small_base = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/reactors/reactor_small_base.obj"));
   public static final IModelCustom reactor_small_rods = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/reactors/reactor_small_rods.obj"));
   public static final IModelCustom breeder = new HFRWavefrontObject(new ResourceLocation("hbm", "models/reactors/breeder.obj"));
   public static final IModelCustom fusion_torus = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/torus.obj")).asVBO();
   public static final IModelCustom fusion_klystron = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/klystron.obj")).asVBO();
   public static final IModelCustom fusion_breeder = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/breeder.obj")).asVBO();
   public static final IModelCustom fusion_collector = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/collector.obj")).asVBO();
   public static final IModelCustom fusion_boiler = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/boiler.obj")).asVBO();
   public static final IModelCustom fusion_mhdt = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/mhdt.obj")).asVBO();
   public static final IModelCustom fusion_coupler = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/coupler.obj")).asVBO();
   public static final IModelCustom fusion_plasma_forge = new HFRWavefrontObject(new ResourceLocation("hbm", "models/fusion/plasma_forge.obj")).asVBO();
   public static final IModelCustom icf = new HFRWavefrontObject(new ResourceLocation("hbm", "models/reactors/icf.obj")).asVBO();
   public static final IModelCustom lpw2 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/lpw2.obj")).asVBO();
   public static final IModelCustom watz = new HFRWavefrontObject(new ResourceLocation("hbm", "models/reactors/watz.obj")).asVBO();
   public static final IModelCustom watz_pump = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/watz_pump.obj")).asVBO();
   public static final IModelCustom battery_socket = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/battery.obj")).asVBO();
   public static final IModelCustom battery_redd = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/fensu2.obj")).asVBO();
   public static final IModelCustom radar_body = new HFRWavefrontObject(new ResourceLocation("hbm", "models/radar_base.obj")).noSmooth().asVBO();
   public static final IModelCustom radar = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/radar.obj")).noSmooth().asVBO();
   public static final IModelCustom radar_large = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/radar_large.obj")).noSmooth().asVBO();
   public static final IModelCustom radar_screen = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/radar_screen.obj")).noSmooth().asVBO();
   public static final IModelCustom satlink = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/satlink.obj")).noSmooth().asVBO();
   public static final IModelCustom tape_drive = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/tape_drive.obj")).noSmooth().asVBO();
   public static final IModelCustom forcefield_top = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/forcefield_top.obj"));
   public static final IModelCustom bomb_gadget = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/gadget.obj")).asVBO();
   public static final IModelCustom bomb_boy = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/LilBoy1.obj"));
   public static final IModelCustom bomb_man = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/fat_man.obj")).asVBO();
   public static final IModelCustom bomb_mike = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/ivymike.obj"));
   public static final IModelCustom bomb_tsar = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/tsar.obj")).asVBO();
   public static final IModelCustom bomb_prototype = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/Prototype.obj")).asVBO();
   public static final IModelCustom bomb_fleija = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/fleija.obj")).asVBO();
   public static final IModelCustom bomb_solinium = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/ufp.obj")).asVBO();
   public static final IModelCustom n2 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/n2.obj")).asVBO();
   public static final IModelCustom bomb_multi = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/BombGeneric.obj"));
   public static final IModelCustom fstbmb = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/fstbmb.obj")).asVBO();
   public static final IModelCustom dud_balefire = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/dud_balefire.obj")).asVBO();
   public static final IModelCustom dud_conventional = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/dud_conventional.obj")).asVBO();
   public static final IModelCustom dud_nuke = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/dud_nuke.obj")).asVBO();
   public static final IModelCustom dud_salted = new HFRWavefrontObject(new ResourceLocation("hbm", "models/bombs/dud_salted.obj")).asVBO();
   public static final IModelCustom sat_foeq_burning = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/sat_foeq_burning.obj"));
   public static final IModelCustom sat_foeq_fire = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/sat_foeq_fire.obj"));
   public static final IModelCustom satDock = new HFRWavefrontObject("models/machines/cargo_pad.obj").noSmooth().asVBO();
   public static final IModelCustom solar_boiler = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/solar_boiler.obj")).asVBO();
   public static final IModelCustom solar_mirror = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/solar_mirror.obj")).noSmooth();
   public static final IModelCustom drain = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/drain.obj"));
   public static final IModelCustom cargo_elevator = new HFRWavefrontObject("models/machines/elevator.obj").asVBO();
   public static final IModelCustom blast_door_base = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/blast_door_base.obj"));
   public static final IModelCustom blast_door_tooth = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/blast_door_tooth.obj"));
   public static final IModelCustom blast_door_slider = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/blast_door_slider.obj"));
   public static final IModelCustom blast_door_block = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/blast_door_block.obj"));
   public static AnimatedModel transition_seal = ColladaLoader.load(new ResourceLocation("hbm", "models/doors/seal.dae"), true);
   public static Animation transition_seal_anim = ColladaLoader.loadAnim(24040, new ResourceLocation("hbm", "models/doors/seal.dae"));
   public static final ResourceLocation pheo_fire_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/fire_door.png");
   public static final ResourceLocation pheo_fire_door_black_tex = new ResourceLocation("hbm", "textures/models/pheodoors/fire_door_black.png");
   public static final ResourceLocation pheo_fire_door_orange_tex = new ResourceLocation("hbm", "textures/models/pheodoors/fire_door_orange.png");
   public static final ResourceLocation pheo_fire_door_yellow_tex = new ResourceLocation("hbm", "textures/models/pheodoors/fire_door_yellow.png");
   public static final ResourceLocation pheo_fire_door_trefoil_tex = new ResourceLocation("hbm", "textures/models/pheodoors/fire_door_trefoil.png");
   public static IModelCustomNamed pheo_fire_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/fire_door.obj")).asVBO();
   public static final ResourceLocation pheo_airlock_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/airlock_door.png");
   public static final ResourceLocation pheo_airlock_door_clean_tex = new ResourceLocation("hbm", "textures/models/pheodoors/airlock_door_clean.png");
   public static final ResourceLocation pheo_airlock_door_green_tex = new ResourceLocation("hbm", "textures/models/pheodoors/airlock_door_green.png");
   public static IModelCustomNamed pheo_airlock_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/airlock_door.obj")).asVBO();
   public static final ResourceLocation pheo_blast_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/blast_door.png");
   public static final ResourceLocation pheo_blast_door_industrial_tex = new ResourceLocation("hbm", "textures/models/pheodoors/blast_door_industrial.png");
   public static IModelCustomNamed pheo_blast_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/blast_door.obj")).asVBO();
   public static final ResourceLocation pheo_containment_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/containment_door.png");
   public static final ResourceLocation pheo_containment_door_trefoil_tex = new ResourceLocation(
      "hbm", "textures/models/pheodoors/containment_door_trefoil.png"
   );
   public static final ResourceLocation pheo_containment_door_trefoil_yellow_tex = new ResourceLocation(
      "hbm", "textures/models/pheodoors/containment_door_trefoil_yellow.png"
   );
   public static IModelCustomNamed pheo_containment_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/containment_door.obj")).asVBO();
   public static final ResourceLocation pheo_seal_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/seal_door.png");
   public static final ResourceLocation pheo_seal_door_clean_tex = new ResourceLocation("hbm", "textures/models/pheodoors/seal_door_clean.png");
   public static final ResourceLocation pheo_seal_door_trefoil_tex = new ResourceLocation("hbm", "textures/models/pheodoors/seal_door_trefoil.png");
   public static IModelCustomNamed pheo_seal_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/seal_door.obj")).asVBO();
   public static final ResourceLocation pheo_secure_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/secure_door.png");
   public static final ResourceLocation pheo_secure_door_grey_tex = new ResourceLocation("hbm", "textures/models/pheodoors/secure_door_grey.png");
   public static final ResourceLocation pheo_secure_door_black_tex = new ResourceLocation("hbm", "textures/models/pheodoors/secure_door_black.png");
   public static final ResourceLocation pheo_secure_door_yellow_tex = new ResourceLocation("hbm", "textures/models/pheodoors/secure_door_yellow.png");
   public static IModelCustomNamed pheo_secure_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/secure_door.obj")).asVBO();
   public static final ResourceLocation pheo_sliding_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/sliding_door.png");
   public static final ResourceLocation pheo_sliding_door_black_tex = new ResourceLocation("hbm", "textures/models/pheodoors/sliding_door_black.png");
   public static final ResourceLocation pheo_sliding_door_grid_tex = new ResourceLocation("hbm", "textures/models/pheodoors/sliding_door_grid.png");
   public static final ResourceLocation pheo_sliding_door_plate_tex = new ResourceLocation("hbm", "textures/models/pheodoors/sliding_door_plate.png");
   public static final ResourceLocation pheo_sliding_door_white_tex = new ResourceLocation("hbm", "textures/models/pheodoors/sliding_door_white.png");
   public static IModelCustomNamed pheo_sliding_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/sliding_door.obj")).asVBO();
   public static final ResourceLocation pheo_vehicle_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/vehicle_door.png");
   public static final ResourceLocation pheo_vehicle_door_black_tex = new ResourceLocation("hbm", "textures/models/pheodoors/vehicle_door_black.png");
   public static final ResourceLocation pheo_vehicle_door_blue_tex = new ResourceLocation("hbm", "textures/models/pheodoors/vehicle_door_blue.png");
   public static final ResourceLocation pheo_vehicle_door_red_tex = new ResourceLocation("hbm", "textures/models/pheodoors/vehicle_door_red.png");
   public static IModelCustomNamed pheo_vehicle_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/vehicle_door.obj")).asVBO();
   public static final ResourceLocation pheo_water_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/water_door.png");
   public static final ResourceLocation pheo_water_door_clean_tex = new ResourceLocation("hbm", "textures/models/pheodoors/water_door_clean.png");
   public static IModelCustomNamed pheo_water_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/water_door.obj")).asVBO();
   public static final ResourceLocation pheo_vault_door_3 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/vault_door_3.png");
   public static final ResourceLocation pheo_vault_door_4 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/vault_door_4.png");
   public static final ResourceLocation pheo_vault_door_s = new ResourceLocation("hbm", "textures/models/pheodoors/vault/vault_door_s.png");
   public static final ResourceLocation pheo_label_2 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/label_2.png");
   public static final ResourceLocation pheo_label_81 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/label_81.png");
   public static final ResourceLocation pheo_label_87 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/label_87.png");
   public static final ResourceLocation pheo_label_99 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/label_99.png");
   public static final ResourceLocation pheo_label_101 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/label_101.png");
   public static final ResourceLocation pheo_label_106 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/label_106.png");
   public static final ResourceLocation pheo_label_111 = new ResourceLocation("hbm", "textures/models/pheodoors/vault/label_111.png");
   public static IModelCustomNamed pheo_vault_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/vault_door.obj")).asVBO();
   public static final ResourceLocation pheo_cargo_door_tex = new ResourceLocation("hbm", "textures/models/pheodoors/cargo_door.png");
   public static IModelCustomNamed pheo_cargo_door = new HFRWavefrontObject(new ResourceLocation("hbm", "models/pheodoors/cargo_door.obj")).asVBO();
   public static final ResourceLocation silo_hatch_tex = new ResourceLocation("hbm", "textures/models/doors/silo_hatch.png");
   public static IModelCustomNamed silo_hatch = new HFRWavefrontObject(new ResourceLocation("hbm", "models/doors/silo_hatch.obj")).asVBO();
   public static final ResourceLocation silo_hatch_large_tex = new ResourceLocation("hbm", "textures/models/doors/silo_hatch_large.png");
   public static IModelCustomNamed silo_hatch_large = new HFRWavefrontObject(new ResourceLocation("hbm", "models/doors/silo_hatch_large.obj")).asVBO();
   public static final IModelCustom vending_machine = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/vending_machine.obj"))
      .noSmooth()
      .asVBO();
   public static final IModelCustom skeleton_holder = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/skeleton_holder.obj"))
      .noSmooth()
      .asVBO();
   public static final IModelCustom lantern = new HFRWavefrontObject(new ResourceLocation("hbm", "models/trinkets/lantern.obj")).noSmooth();
   public static final IModelCustom cage_lamp = new HFRWavefrontObject(new ResourceLocation("hbm", "models/lights/cage_lamp.obj")).noSmooth();
   public static final IModelCustom fluorescent_lamp = new HFRWavefrontObject(new ResourceLocation("hbm", "models/lights/fluorescent_lamp.obj")).noSmooth();
   public static final IModelCustom flood_lamp = new HFRWavefrontObject(new ResourceLocation("hbm", "models/lights/flood_lamp.obj")).noSmooth();
   public static final IModelCustom tesla = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/tesla.obj"));
   public static final IModelCustom teslacrab = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/mobs/teslacrab.obj"));
   public static final IModelCustom taintcrab = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/mobs/taintcrab.obj"));
   public static final IModelCustom maskman = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/mobs/maskman.obj"));
   public static final IModelCustom spider = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/mobs/blockspider.obj"));
   public static final IModelCustom ufo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/mobs/ufo.obj"));
   public static final IModelCustom mini_ufo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/mobs/mini_ufo.obj"));
   public static final IModelCustom siege_ufo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/mobs/siege_ufo.obj"));
   public static final IModelCustom glyphid = new HFRWavefrontObject(new ResourceLocation("hbm", "models/mobs/glyphid.obj"));
   public static final IModelCustom drone = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/mobs/quadcopter.obj"));
   public static final IModelCustom pile_loader = new HFRWavefrontObject("models/pile/pile_loader.obj").asVBO();
   public static final IModelCustom pile_vent = new HFRWavefrontObject("models/pile/pile_vent.obj").asVBO();
   public static final IModelCustom pile_control = new HFRWavefrontObject("models/pile/pile_control.obj").asVBO();
   public static final IModelCustom zirnox = new HFRWavefrontObject(new ResourceLocation("hbm", "models/zirnox.obj")).asVBO();
   public static final IModelCustom zirnox_destroyed = new HFRWavefrontObject(new ResourceLocation("hbm", "models/zirnox_destroyed.obj")).asVBO();
   public static final IModelCustom connector = new HFRWavefrontObject("models/network/connector.obj").noSmooth().asVBO();
   public static final IModelCustom connector_super = new HFRWavefrontObject("models/network/connector_super.obj").noSmooth().asVBO();
   public static final IModelCustom pylon = new HFRWavefrontObject("models/network/pylon.obj").noSmooth().asVBO();
   public static final IModelCustom pylon_medium = new HFRWavefrontObject("models/network/pylon_medium.obj").noSmooth().asVBO();
   public static final IModelCustom pylon_large = new HFRWavefrontObject("models/network/pylon_large.obj").noSmooth().asVBO();
   public static final IModelCustom substation = new HFRWavefrontObject("models/network/substation.obj").asVBO();
   public static final IModelCustom pipe_anchor = new HFRWavefrontObject("models/network/pipe_anchor.obj").asVBO();
   public static final IModelCustom fluid_pump = new HFRWavefrontObject("models/network/fluid_diode.obj").asVBO();
   public static final IModelCustom flow_control_pump = new HFRWavefrontObject("models/network/flow_control_pump.obj").asVBO();
   public static final IModelCustom network_separator = new HFRWavefrontObject("models/network/network_separator.obj").asVBO();
   public static final IModelCustom radiolysis = new HFRWavefrontObject(new ResourceLocation("hbm", "models/radiolysis.obj"));
   public static final IModelCustom rotary_furnace = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/rotary_furnace.obj")).asVBO();
   public static final IModelCustom electrolyser = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/electrolyser.obj")).asVBO();
   public static final IModelCustom charger = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/charger.obj"));
   public static final IModelCustom refueler = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/refueler.obj"));
   public static final IModelCustom file_cabinet = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/file_cabinet.obj"));
   public static final IModelCustom telex = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/telex.obj"));
   public static final IModelCustom autocal = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/machines/autocal.obj"));
   public static final ResourceLocation universal = new ResourceLocation("hbm", "textures/models/TheGadget3_.png");
   public static final ResourceLocation universal_bright = new ResourceLocation("hbm", "textures/models/turbofan_blades.png");
   public static final ResourceLocation turret_base_tex = new ResourceLocation("hbm", "textures/models/turrets/base.png");
   public static final ResourceLocation turret_base_friendly_tex = new ResourceLocation("hbm", "textures/models/turrets/base_friendly.png");
   public static final ResourceLocation turret_carriage_tex = new ResourceLocation("hbm", "textures/models/turrets/carriage.png");
   public static final ResourceLocation turret_carriage_ciws_tex = new ResourceLocation("hbm", "textures/models/turrets/carriage_ciws.png");
   public static final ResourceLocation turret_carriage_friendly_tex = new ResourceLocation("hbm", "textures/models/turrets/carriage_friendly.png");
   public static final ResourceLocation turret_connector_tex = new ResourceLocation("hbm", "textures/models/turrets/connector.png");
   public static final ResourceLocation turret_chekhov_tex = new ResourceLocation("hbm", "textures/models/turrets/chekhov.png");
   public static final ResourceLocation turret_chekhov_barrels_tex = new ResourceLocation("hbm", "textures/models/turrets/chekhov_barrels.png");
   public static final ResourceLocation turret_jeremy_tex = new ResourceLocation("hbm", "textures/models/turrets/jeremy.png");
   public static final ResourceLocation turret_tauon_tex = new ResourceLocation("hbm", "textures/models/turrets/tauon.png");
   public static final ResourceLocation turret_richard_tex = new ResourceLocation("hbm", "textures/models/turrets/richard.png");
   public static final ResourceLocation turret_howard_tex = new ResourceLocation("hbm", "textures/models/turrets/howard.png");
   public static final ResourceLocation turret_howard_barrels_tex = new ResourceLocation("hbm", "textures/models/turrets/howard_barrels.png");
   public static final ResourceLocation turret_maxwell_tex = new ResourceLocation("hbm", "textures/models/turrets/maxwell.png");
   public static final ResourceLocation turret_fritz_tex = new ResourceLocation("hbm", "textures/models/turrets/fritz.png");
   public static final ResourceLocation turret_arty_tex = new ResourceLocation("hbm", "textures/models/turrets/arty.png");
   public static final ResourceLocation turret_himars_tex = new ResourceLocation("hbm", "textures/models/turrets/himars.png");
   public static final ResourceLocation turret_sentry_tex = new ResourceLocation("hbm", "textures/models/turrets/sentry.png");
   public static final ResourceLocation turret_sentry_damaged_tex = new ResourceLocation("hbm", "textures/models/turrets/sentry_damaged.png");
   public static final ResourceLocation himars_standard_tex = new ResourceLocation("hbm", "textures/models/projectiles/himars_standard.png");
   public static final ResourceLocation himars_single_tex = new ResourceLocation("hbm", "textures/models/projectiles/himars_single.png");
   public static final ResourceLocation turret_base_rusted = new ResourceLocation("hbm", "textures/models/turrets/rusted/base.png");
   public static final ResourceLocation turret_carriage_ciws_rusted = new ResourceLocation("hbm", "textures/models/turrets/rusted/carriage_ciws.png");
   public static final ResourceLocation turret_howard_rusted = new ResourceLocation("hbm", "textures/models/turrets/rusted/howard.png");
   public static final ResourceLocation turret_howard_barrels_rusted = new ResourceLocation("hbm", "textures/models/turrets/rusted/howard_barrels.png");
   public static final ResourceLocation mine_ap_grass_tex = new ResourceLocation("hbm", "textures/models/bombs/mine_ap_grass.png");
   public static final ResourceLocation mine_ap_desert_tex = new ResourceLocation("hbm", "textures/models/bombs/mine_ap_desert.png");
   public static final ResourceLocation mine_ap_snow_tex = new ResourceLocation("hbm", "textures/models/bombs/mine_ap_snow.png");
   public static final ResourceLocation mine_ap_stone_tex = new ResourceLocation("hbm", "textures/models/bombs/mine_ap_stone.png");
   public static final ResourceLocation mine_marelet_tex = new ResourceLocation("hbm", "textures/models/bombs/mine_marelet.png");
   public static final ResourceLocation mine_shrap_tex = new ResourceLocation("hbm", "textures/models/bombs/mine_shrapnel.png");
   public static final ResourceLocation mine_fat_tex = new ResourceLocation("hbm", "textures/models/bombs/mine_fat.png");
   public static final ResourceLocation mine_naval_tex = new ResourceLocation("hbm", "textures/models/NMine.png");
   public static final ResourceLocation heater_firebox_tex = new ResourceLocation("hbm", "textures/models/machines/firebox.png");
   public static final ResourceLocation heater_oven_tex = new ResourceLocation("hbm", "textures/models/machines/heating_oven.png");
   public static final ResourceLocation ashpit_tex = new ResourceLocation("hbm", "textures/models/machines/ashpit.png");
   public static final ResourceLocation heater_oilburner_tex = new ResourceLocation("hbm", "textures/models/machines/oilburner.png");
   public static final ResourceLocation heater_electric_tex = new ResourceLocation("hbm", "textures/models/machines/electric_heater.png");
   public static final ResourceLocation heater_heatex_tex = new ResourceLocation("hbm", "textures/models/machines/heater_heatex.png");
   public static final ResourceLocation stirling_tex = new ResourceLocation("hbm", "textures/models/machines/stirling.png");
   public static final ResourceLocation stirling_steel_tex = new ResourceLocation("hbm", "textures/models/machines/stirling_steel.png");
   public static final ResourceLocation stirling_creative_tex = new ResourceLocation("hbm", "textures/models/machines/stirling_creative.png");
   public static final ResourceLocation sawmill_tex = new ResourceLocation("hbm", "textures/models/machines/sawmill.png");
   public static final ResourceLocation crucible_tex = new ResourceLocation("hbm", "textures/models/machines/crucible_heat.png");
   public static final ResourceLocation boiler_tex = new ResourceLocation("hbm", "textures/models/machines/boiler.png");
   public static final ResourceLocation boiler_industrial_tex = new ResourceLocation("hbm", "textures/models/machines/industrial_boiler.png");
   public static final ResourceLocation hephaestus_tex = new ResourceLocation("hbm", "textures/models/machines/hephaestus.png");
   public static final ResourceLocation strand_caster_tex = new ResourceLocation("hbm", "textures/models/machines/strand_caster.png");
   public static final ResourceLocation furnace_iron_tex = new ResourceLocation("hbm", "textures/models/machines/furnace_iron.png");
   public static final ResourceLocation furnace_steel_tex = new ResourceLocation("hbm", "textures/models/machines/furnace_steel.png");
   public static final ResourceLocation combination_oven_tex = new ResourceLocation("hbm", "textures/models/machines/combination_oven.png");
   public static final ResourceLocation blast_furnace_tex = new ResourceLocation("hbm", "textures/models/machines/blast_furnace.png");
   public static final ResourceLocation derrick_tex = new ResourceLocation("hbm", "textures/models/machines/derrick.png");
   public static final ResourceLocation pumpjack_tex = new ResourceLocation("hbm", "textures/models/machines/pumpjack.png");
   public static final ResourceLocation fracking_tower_tex = new ResourceLocation("hbm", "textures/models/machines/fracking_tower.png");
   public static final ResourceLocation refinery_tex = new ResourceLocation("hbm", "textures/models/refinery.png");
   public static final ResourceLocation vacuum_distill_tex = new ResourceLocation("hbm", "textures/models/machines/vacuum_distill.png");
   public static final ResourceLocation fraction_tower_tex = new ResourceLocation("hbm", "textures/models/machines/fraction_tower.png");
   public static final ResourceLocation fraction_spacer_tex = new ResourceLocation("hbm", "textures/models/machines/fraction_spacer.png");
   public static final ResourceLocation cracking_tower_tex = new ResourceLocation("hbm", "textures/models/machines/catalytic_cracker.png");
   public static final ResourceLocation catalytic_reformer_tex = new ResourceLocation("hbm", "textures/models/machines/catalytic_reformer.png");
   public static final ResourceLocation hydrotreater_tex = new ResourceLocation("hbm", "textures/models/machines/hydrotreater.png");
   public static final ResourceLocation liquefactor_tex = new ResourceLocation("hbm", "textures/models/machines/liquefactor.png");
   public static final ResourceLocation solidifier_tex = new ResourceLocation("hbm", "textures/models/machines/solidifier.png");
   public static final ResourceLocation intake_tex = new ResourceLocation("hbm", "textures/models/machines/intake.png");
   public static final ResourceLocation compressor_tex = new ResourceLocation("hbm", "textures/models/machines/compressor.png");
   public static final ResourceLocation compressor_compact_tex = new ResourceLocation("hbm", "textures/models/machines/compressor_compact.png");
   public static final ResourceLocation coker_tex = new ResourceLocation("hbm", "textures/models/machines/coker.png");
   public static final ResourceLocation pyrooven_tex = new ResourceLocation("hbm", "textures/models/machines/pyrooven.png");
   public static final ResourceLocation oilflare_tex = new ResourceLocation("hbm", "textures/models/machines/flare_stack.png");
   public static final ResourceLocation chimney_brick_tex = new ResourceLocation("hbm", "textures/models/machines/chimney_brick.png");
   public static final ResourceLocation chimney_industrial_tex = new ResourceLocation("hbm", "textures/models/machines/chimney_industrial.png");
   public static final ResourceLocation tank_tex = new ResourceLocation("hbm", "textures/models/tank.png");
   public static final ResourceLocation tank_inner_tex = new ResourceLocation("hbm", "textures/models/tank/tank_inner.png");
   public static final ResourceLocation tank_label_tex = new ResourceLocation("hbm", "textures/models/tank/tank_NONE.png");
   public static final ResourceLocation bat9000_tex = new ResourceLocation("hbm", "textures/models/machines/bat9000.png");
   public static final ResourceLocation bigasstank_tex = new ResourceLocation("hbm", "textures/models/machines/bigasstank.png");
   public static final ResourceLocation orbus_tex = new ResourceLocation("hbm", "textures/models/machines/orbus.png");
   public static final ResourceLocation turbofan_tex = new ResourceLocation("hbm", "textures/models/machines/turbofan.png");
   public static final ResourceLocation turbofan_back_tex = new ResourceLocation("hbm", "textures/models/machines/turbofan_back.png");
   public static final ResourceLocation turbofan_afterburner_tex = new ResourceLocation("hbm", "textures/models/machines/turbofan_afterburner.png");
   public static final ResourceLocation turbinegas_tex = new ResourceLocation("hbm", "textures/models/machines/turbinegas.png");
   public static final ResourceLocation pump_steam_tex = new ResourceLocation("hbm", "textures/models/machines/pump_steam.png");
   public static final ResourceLocation pump_electric_tex = new ResourceLocation("hbm", "textures/models/machines/pump_electric.png");
   public static final ResourceLocation steam_engine_tex = new ResourceLocation("hbm", "textures/models/machines/steam_engine.png");
   public static final ResourceLocation turbine_tex = new ResourceLocation("hbm", "textures/models/machines/turbine.png");
   public static final ResourceLocation industrial_turbine_tex = new ResourceLocation("hbm", "textures/models/machines/industrial_turbine.png");
   public static final ResourceLocation chungus_tex = new ResourceLocation("hbm", "textures/models/machines/chungus.png");
   public static final ResourceLocation tower_small_tex = new ResourceLocation("hbm", "textures/models/machines/tower_small.png");
   public static final ResourceLocation tower_large_tex = new ResourceLocation("hbm", "textures/models/machines/tower_large.png");
   public static final ResourceLocation condenser_tex = new ResourceLocation("hbm", "textures/models/machines/condenser.png");
   public static final ResourceLocation deuterium_tower_tex = new ResourceLocation("hbm", "textures/models/machines/machine_deuterium_tower.png");
   public static final ResourceLocation wood_burner_tex = new ResourceLocation("hbm", "textures/models/machines/wood_burner.png");
   public static final ResourceLocation igen_tex = new ResourceLocation("hbm", "textures/models/machines/igen.png");
   public static final ResourceLocation igen_rotor = new ResourceLocation("hbm", "textures/models/machines/igen_rotor.png");
   public static final ResourceLocation igen_cog = new ResourceLocation("hbm", "textures/models/machines/igen_cog.png");
   public static final ResourceLocation igen_arm = new ResourceLocation("hbm", "textures/models/machines/igen_arm.png");
   public static final ResourceLocation igen_pistons = new ResourceLocation("hbm", "textures/models/machines/igen_pistons.png");
   public static final ResourceLocation dieselgen_tex = new ResourceLocation("hbm", "textures/models/machines/dieselgen.png");
   public static final ResourceLocation combustion_engine_tex = new ResourceLocation("hbm", "textures/models/machines/combustion_engine.png");
   public static final ResourceLocation press_body_tex = new ResourceLocation("hbm", "textures/models/press_body.png");
   public static final ResourceLocation press_head_tex = new ResourceLocation("hbm", "textures/models/press_head.png");
   public static final ResourceLocation epress_body_tex = new ResourceLocation("hbm", "textures/models/epress_body.png");
   public static final ResourceLocation epress_head_tex = new ResourceLocation("hbm", "textures/models/epress_head.png");
   public static final ResourceLocation conveyor_press_tex = new ResourceLocation("hbm", "textures/models/machines/conveyor_press.png");
   public static final ResourceLocation conveyor_press_belt_tex = new ResourceLocation("hbm", "textures/models/machines/conveyor_press_belt.png");
   public static final ResourceLocation ammo_press_tex = new ResourceLocation("hbm", "textures/models/machines/ammo_press.png");
   public static final ResourceLocation annihilator_tex = new ResourceLocation("hbm", "textures/models/machines/annihilator.png");
   public static final ResourceLocation annihilator_belt_tex = new ResourceLocation("hbm", "textures/models/machines/annihilator_belt.png");
   public static final ResourceLocation rock_mill_tex = new ResourceLocation("hbm", "textures/models/machines/rockmill.png");
   public static final ResourceLocation assembly_machine_tex = new ResourceLocation("hbm", "textures/models/machines/assembly_machine.png");
   public static final ResourceLocation assemfac_tex = new ResourceLocation("hbm", "textures/models/machines/assemfac.png");
   public static final ResourceLocation assembly_factory_tex = new ResourceLocation("hbm", "textures/models/machines/assembly_factory.png");
   public static final ResourceLocation assembly_factory_sparks_tex = new ResourceLocation("hbm", "textures/models/machines/assembly_factory_sparks.png");
   public static final ResourceLocation precass_tex = new ResourceLocation("hbm", "textures/models/machines/precass.png");
   public static final ResourceLocation chemical_plant_tex = new ResourceLocation("hbm", "textures/models/machines/chemical_plant.png");
   public static final ResourceLocation chemical_plant_fluid_tex = new ResourceLocation("hbm", "textures/models/machines/chemical_plant_fluid.png");
   public static final ResourceLocation chemfac_tex = new ResourceLocation("hbm", "textures/models/machines/chemfac.png");
   public static final ResourceLocation chemical_factory_tex = new ResourceLocation("hbm", "textures/models/machines/chemical_factory.png");
   public static final ResourceLocation purex_tex = new ResourceLocation("hbm", "textures/models/machines/purex.png");
   public static final ResourceLocation supercomputer_tex = new ResourceLocation("hbm", "textures/models/machines/supercomputer.png");
   public static final ResourceLocation supercomputer_scan_tex = new ResourceLocation("hbm", "textures/models/machines/supercomputer_scan.png");
   public static final ResourceLocation mixer_tex = new ResourceLocation("hbm", "textures/models/machines/mixer.png");
   public static final ResourceLocation arc_welder_tex = new ResourceLocation("hbm", "textures/models/machines/arc_welder.png");
   public static final ResourceLocation soldering_station_tex = new ResourceLocation("hbm", "textures/models/machines/soldering_station.png");
   public static final ResourceLocation arc_furnace_tex = new ResourceLocation("hbm", "textures/models/machines/arc_furnace.png");
   public static final ResourceLocation uf6_tex = new ResourceLocation("hbm", "textures/models/UF6Tank.png");
   public static final ResourceLocation puf6_tex = new ResourceLocation("hbm", "textures/models/PUF6Tank.png");
   public static final ResourceLocation centrifuge_tex = new ResourceLocation("hbm", "textures/models/machines/centrifuge.png");
   public static final ResourceLocation gascent_tex = new ResourceLocation("hbm", "textures/models/machines/gascent.png");
   public static final ResourceLocation fel_tex = new ResourceLocation("hbm", "textures/models/machines/fel.png");
   public static final ResourceLocation silex_tex = new ResourceLocation("hbm", "textures/models/machines/silex.png");
   public static final ResourceLocation microwave_tex = new ResourceLocation("hbm", "textures/models/machines/microwave.png");
   public static final ResourceLocation autosaw_tex = new ResourceLocation("hbm", "textures/models/machines/autosaw.png");
   public static final ResourceLocation thresher_tex = new ResourceLocation("hbm", "textures/models/machines/thresher.png");
   public static final ResourceLocation mining_drill_tex = new ResourceLocation("hbm", "textures/models/machines/mining_drill.png");
   public static final ResourceLocation ore_slopper_tex = new ResourceLocation("hbm", "textures/models/machines/ore_slopper.png");
   public static final ResourceLocation mining_laser_base_tex = new ResourceLocation("hbm", "textures/models/machines/mining_laser_base.png");
   public static final ResourceLocation mining_laser_pivot_tex = new ResourceLocation("hbm", "textures/models/machines/mining_laser_pivot.png");
   public static final ResourceLocation mining_laser_laser_tex = new ResourceLocation("hbm", "textures/models/machines/mining_laser_laser.png");
   public static final ResourceLocation crystallizer_tex = new ResourceLocation("hbm", "textures/models/machines/acidizer.png");
   public static final ResourceLocation cyclotron_tex = new ResourceLocation("hbm", "textures/models/machines/cyclotron.png");
   public static final ResourceLocation cyclotron_ashes = new ResourceLocation("hbm", "textures/models/machines/cyclotron_ashes.png");
   public static final ResourceLocation cyclotron_ashes_filled = new ResourceLocation("hbm", "textures/models/machines/cyclotron_ashes_filled.png");
   public static final ResourceLocation cyclotron_book = new ResourceLocation("hbm", "textures/models/machines/cyclotron_book.png");
   public static final ResourceLocation cyclotron_book_filled = new ResourceLocation("hbm", "textures/models/machines/cyclotron_book_filled.png");
   public static final ResourceLocation cyclotron_gavel = new ResourceLocation("hbm", "textures/models/machines/cyclotron_gavel.png");
   public static final ResourceLocation cyclotron_gavel_filled = new ResourceLocation("hbm", "textures/models/machines/cyclotron_gavel_filled.png");
   public static final ResourceLocation cyclotron_coin = new ResourceLocation("hbm", "textures/models/machines/cyclotron_coin.png");
   public static final ResourceLocation cyclotron_coin_filled = new ResourceLocation("hbm", "textures/models/machines/cyclotron_coin_filled.png");
   public static final ResourceLocation pa_source_tex = new ResourceLocation("hbm", "textures/models/particleaccelerator/source.png");
   public static final ResourceLocation pa_beamline_tex = new ResourceLocation("hbm", "textures/models/particleaccelerator/beamline.png");
   public static final ResourceLocation pa_rfc_tex = new ResourceLocation("hbm", "textures/models/particleaccelerator/rfc.png");
   public static final ResourceLocation pa_quadrupole_tex = new ResourceLocation("hbm", "textures/models/particleaccelerator/quadrupole.png");
   public static final ResourceLocation pa_dipole_tex = new ResourceLocation("hbm", "textures/models/particleaccelerator/dipole.png");
   public static final ResourceLocation pa_detector_tex = new ResourceLocation("hbm", "textures/models/particleaccelerator/detector.png");
   public static final ResourceLocation exposure_chamber_tex = new ResourceLocation("hbm", "textures/models/machines/exposure_chamber.png");
   public static final ResourceLocation rtg_tex = new ResourceLocation("hbm", "textures/models/machines/rtg.png");
   public static final ResourceLocation waste_drum_tex = new ResourceLocation("hbm", "textures/models/machines/drum_gray.png");
   public static final ResourceLocation dfc_emitter_tex = new ResourceLocation("hbm", "textures/models/core_emitter.png");
   public static final ResourceLocation dfc_receiver_tex = new ResourceLocation("hbm", "textures/models/core_receiver.png");
   public static final ResourceLocation dfc_injector_tex = new ResourceLocation("hbm", "textures/models/core_injector.png");
   public static final ResourceLocation dfc_stabilizer_tex = new ResourceLocation("hbm", "textures/models/core_stabilizer.png");
   public static final ResourceLocation fan_tex = new ResourceLocation("hbm", "textures/models/machines/fan.png");
   public static final ResourceLocation piston_inserter_tex = new ResourceLocation("hbm", "textures/models/machines/piston_inserter.png");
   public static final ResourceLocation radgen_tex = new ResourceLocation("hbm", "textures/models/machines/radgen.png");
   public static final ResourceLocation geiger_tex = new ResourceLocation("hbm", "textures/blocks/geiger.png");
   public static final ResourceLocation reactor_small_base_tex = new ResourceLocation("hbm", "textures/models/reactor_small_base.png");
   public static final ResourceLocation reactor_small_rods_tex = new ResourceLocation("hbm", "textures/models/reactor_small_rods.png");
   public static final ResourceLocation breeder_tex = new ResourceLocation("hbm", "textures/models/machines/breeder.png");
   public static final ResourceLocation fusion_torus_tex = new ResourceLocation("hbm", "textures/models/fusion/torus.png");
   public static final ResourceLocation fusion_plasma_tex = new ResourceLocation("hbm", "textures/models/fusion/plasma.png");
   public static final ResourceLocation fusion_plasma_glow_tex = new ResourceLocation("hbm", "textures/models/fusion/plasma_glow.png");
   public static final ResourceLocation fusion_plasma_sparkle_tex = new ResourceLocation("hbm", "textures/models/fusion/plasma_sparkle.png");
   public static final ResourceLocation fusion_klystron_tex = new ResourceLocation("hbm", "textures/models/fusion/klystron.png");
   public static final ResourceLocation fusion_klystron_creative_tex = new ResourceLocation("hbm", "textures/models/fusion/klystron_creative.png");
   public static final ResourceLocation fusion_breeder_tex = new ResourceLocation("hbm", "textures/models/fusion/breeder.png");
   public static final ResourceLocation fusion_collector_tex = new ResourceLocation("hbm", "textures/models/fusion/collector.png");
   public static final ResourceLocation fusion_boiler_tex = new ResourceLocation("hbm", "textures/models/fusion/boiler.png");
   public static final ResourceLocation fusion_mhdt_tex = new ResourceLocation("hbm", "textures/models/fusion/mhdt.png");
   public static final ResourceLocation fusion_coupler_tex = new ResourceLocation("hbm", "textures/models/fusion/coupler.png");
   public static final ResourceLocation fusion_plasma_forge_tex = new ResourceLocation("hbm", "textures/models/fusion/plasma_forge.png");
   public static final ResourceLocation icf_tex = new ResourceLocation("hbm", "textures/models/machines/icf.png");
   public static final ResourceLocation lpw2_tex = new ResourceLocation("hbm", "textures/models/machines/lpw2.png");
   public static final ResourceLocation lpw2_term_tex = new ResourceLocation("hbm", "textures/models/machines/lpw2_term.png");
   public static final ResourceLocation lpw2_error_tex = new ResourceLocation("hbm", "textures/models/machines/lpw2_term_error.png");
   public static final ResourceLocation watz_tex = new ResourceLocation("hbm", "textures/models/machines/watz.png");
   public static final ResourceLocation watz_pump_tex = new ResourceLocation("hbm", "textures/models/machines/watz_pump.png");
   public static final ResourceLocation battery_socket_tex = new ResourceLocation("hbm", "textures/models/machines/battery_socket.png");
   public static final ResourceLocation battery_sc_tex = new ResourceLocation("hbm", "textures/models/machines/battery_sc.png");
   public static final ResourceLocation battery_redd_tex = new ResourceLocation("hbm", "textures/models/machines/fensu2.png");
   public static final ResourceLocation radar_body_tex = new ResourceLocation("hbm", "textures/models/radar_base.png");
   public static final ResourceLocation radar_head_tex = new ResourceLocation("hbm", "textures/models/radar_head.png");
   public static final ResourceLocation radar_base_tex = new ResourceLocation("hbm", "textures/models/machines/radar_base.png");
   public static final ResourceLocation radar_dish_tex = new ResourceLocation("hbm", "textures/models/machines/radar_dish.png");
   public static final ResourceLocation radar_large_tex = new ResourceLocation("hbm", "textures/models/machines/radar_large.png");
   public static final ResourceLocation radar_screen_tex = new ResourceLocation("hbm", "textures/models/machines/radar_screen.png");
   public static final ResourceLocation satlink_tex = new ResourceLocation("hbm", "textures/models/machines/satlink.png");
   public static final ResourceLocation tape_drive_tex = new ResourceLocation("hbm", "textures/models/machines/tape_drive.png");
   public static final ResourceLocation forcefield_base_tex = new ResourceLocation("hbm", "textures/models/forcefield_base.png");
   public static final ResourceLocation forcefield_top_tex = new ResourceLocation("hbm", "textures/models/forcefield_top.png");
   public static final ResourceLocation bomb_gadget_tex = new ResourceLocation("hbm", "textures/models/bombs/gadget.png");
   public static final ResourceLocation bomb_boy_tex = new ResourceLocation("hbm", "textures/models/lilboy.png");
   public static final ResourceLocation bomb_man_tex = new ResourceLocation("hbm", "textures/models/FatMan.png");
   public static final ResourceLocation bomb_mike_tex = new ResourceLocation("hbm", "textures/models/bombs/ivymike.png");
   public static final ResourceLocation bomb_tsar_tex = new ResourceLocation("hbm", "textures/models/bombs/tsar.png");
   public static final ResourceLocation bomb_prototype_tex = new ResourceLocation("hbm", "textures/models/bombs/Prototype.png");
   public static final ResourceLocation bomb_fleija_tex = new ResourceLocation("hbm", "textures/models/bombs/fleija.png");
   public static final ResourceLocation bomb_solinium_tex = new ResourceLocation("hbm", "textures/models/bombs/ufp.png");
   public static final ResourceLocation n2_tex = new ResourceLocation("hbm", "textures/models/bombs/n2.png");
   public static final ResourceLocation bomb_custom_tex = new ResourceLocation("hbm", "textures/models/CustomNuke.png");
   public static final ResourceLocation bomb_multi_tex = new ResourceLocation("hbm", "textures/models/BombGeneric.png");
   public static final ResourceLocation n45_globe_tex = new ResourceLocation("hbm", "textures/models/bombs/n45_globe.png");
   public static final ResourceLocation n45_knob_tex = new ResourceLocation("hbm", "textures/models/bombs/n45_knob.png");
   public static final ResourceLocation n45_rod_tex = new ResourceLocation("hbm", "textures/models/bombs/n45_rod.png");
   public static final ResourceLocation n45_stand_tex = new ResourceLocation("hbm", "textures/models/n45_stand.png");
   public static final ResourceLocation n45_chain_tex = new ResourceLocation("hbm", "textures/models/bombs/n45_chain.png");
   public static final ResourceLocation fstbmb_tex = new ResourceLocation("hbm", "textures/models/bombs/fstbmb.png");
   public static final ResourceLocation dud_balefire_tex = new ResourceLocation("hbm", "textures/models/bombs/dud_balefire.png");
   public static final ResourceLocation dud_conventional_tex = new ResourceLocation("hbm", "textures/models/bombs/dud_conventional.png");
   public static final ResourceLocation dud_nuke_tex = new ResourceLocation("hbm", "textures/models/bombs/dud_nuke.png");
   public static final ResourceLocation dud_salted_tex = new ResourceLocation("hbm", "textures/models/bombs/dud_salted.png");
   public static final ResourceLocation sat_base_tex = new ResourceLocation("hbm", "textures/models/sat_base.png");
   public static final ResourceLocation sat_radar_tex = new ResourceLocation("hbm", "textures/models/sat_radar.png");
   public static final ResourceLocation sat_resonator_tex = new ResourceLocation("hbm", "textures/models/sat_resonator.png");
   public static final ResourceLocation sat_scanner_tex = new ResourceLocation("hbm", "textures/models/sat_scanner.png");
   public static final ResourceLocation sat_mapper_tex = new ResourceLocation("hbm", "textures/models/sat_mapper.png");
   public static final ResourceLocation sat_laser_tex = new ResourceLocation("hbm", "textures/models/sat_laser.png");
   public static final ResourceLocation sat_foeq_tex = new ResourceLocation("hbm", "textures/models/sat_foeq.png");
   public static final ResourceLocation sat_foeq_burning_tex = new ResourceLocation("hbm", "textures/models/sat_foeq_burning.png");
   public static final ResourceLocation satdock_tex = new ResourceLocation("hbm", "textures/models/machines/cargo_pad.png");
   public static final ResourceLocation cargo_elevator_tex = new ResourceLocation("hbm", "textures/models/machines/elevator.png");
   public static final ResourceLocation vault_cog_tex = new ResourceLocation("hbm", "textures/models/vault_cog.png");
   public static final ResourceLocation vault_frame_tex = new ResourceLocation("hbm", "textures/models/vault_frame.png");
   public static final ResourceLocation vault_label_101_tex = new ResourceLocation("hbm", "textures/models/vault_label_101.png");
   public static final ResourceLocation vault_label_87_tex = new ResourceLocation("hbm", "textures/models/vault_label_87.png");
   public static final ResourceLocation vault_label_106_tex = new ResourceLocation("hbm", "textures/models/vault_label_106.png");
   public static final ResourceLocation stable_cog_tex = new ResourceLocation("hbm", "textures/models/stable_cog.png");
   public static final ResourceLocation stable_label_tex = new ResourceLocation("hbm", "textures/models/stable_label.png");
   public static final ResourceLocation stable_label_99_tex = new ResourceLocation("hbm", "textures/models/stable_label_99.png");
   public static final ResourceLocation vault4_cog_tex = new ResourceLocation("hbm", "textures/models/vault4_cog.png");
   public static final ResourceLocation vault4_label_111_tex = new ResourceLocation("hbm", "textures/models/vault4_label_111.png");
   public static final ResourceLocation vault4_label_81_tex = new ResourceLocation("hbm", "textures/models/vault4_label_81.png");
   public static final ResourceLocation solar_tex = new ResourceLocation("hbm", "textures/models/machines/solar_boiler.png");
   public static final ResourceLocation solar_mirror_tex = new ResourceLocation("hbm", "textures/models/machines/solar_mirror.png");
   public static final ResourceLocation drain_tex = new ResourceLocation("hbm", "textures/models/machines/drain.png");
   public static final ResourceLocation blast_door_base_tex = new ResourceLocation("hbm", "textures/models/blast_door_base.png");
   public static final ResourceLocation blast_door_tooth_tex = new ResourceLocation("hbm", "textures/models/blast_door_tooth.png");
   public static final ResourceLocation blast_door_slider_tex = new ResourceLocation("hbm", "textures/models/blast_door_slider.png");
   public static final ResourceLocation blast_door_block_tex = new ResourceLocation("hbm", "textures/models/blast_door_block.png");
   public static final ResourceLocation transition_seal_tex = new ResourceLocation("hbm", "textures/models/doors/transition_seal.png");
   public static final ResourceLocation vending_machine_tex = new ResourceLocation("hbm", "textures/models/machines/vending_machine.png");
   public static final ResourceLocation skeleton_holder_tex = new ResourceLocation("hbm", "textures/particle/skeleton.png");
   public static final ResourceLocation lantern_tex = new ResourceLocation("hbm", "textures/models/trinkets/lantern.png");
   public static final ResourceLocation lantern_rusty_tex = new ResourceLocation("hbm", "textures/models/trinkets/lantern_rusty.png");
   public static final ResourceLocation tesla_tex = new ResourceLocation("hbm", "textures/models/tesla.png");
   public static final ResourceLocation teslacrab_tex = new ResourceLocation("hbm", "textures/entity/teslacrab.png");
   public static final ResourceLocation taintcrab_tex = new ResourceLocation("hbm", "textures/entity/taintcrab.png");
   public static final ResourceLocation maskman_tex = new ResourceLocation("hbm", "textures/entity/maskman.png");
   public static final ResourceLocation iou = new ResourceLocation("hbm", "textures/entity/iou.png");
   public static final ResourceLocation spider_tex = new ResourceLocation("hbm", "textures/entity/blockspider.png");
   public static final ResourceLocation ufo_tex = new ResourceLocation("hbm", "textures/entity/ufo.png");
   public static final ResourceLocation glyphid_tex = new ResourceLocation("hbm", "textures/entity/glyphid.png");
   public static final ResourceLocation glyphid_brawler_tex = new ResourceLocation("hbm", "textures/entity/glyphid_brawler.png");
   public static final ResourceLocation glyphid_behemoth_tex = new ResourceLocation("hbm", "textures/entity/glyphid_behemoth.png");
   public static final ResourceLocation glyphid_brenda_tex = new ResourceLocation("hbm", "textures/entity/glyphid_brenda.png");
   public static final ResourceLocation glyphid_bombardier_tex = new ResourceLocation("hbm", "textures/entity/glyphid_bombardier.png");
   public static final ResourceLocation glyphid_blaster_tex = new ResourceLocation("hbm", "textures/entity/glyphid_blaster.png");
   public static final ResourceLocation glyphid_scout_tex = new ResourceLocation("hbm", "textures/entity/glyphid_scout.png");
   public static final ResourceLocation glyphid_nuclear_tex = new ResourceLocation("hbm", "textures/entity/glyphid_nuclear.png");
   public static final ResourceLocation glyphid_digger_tex = new ResourceLocation("hbm", "textures/entity/glyphid_digger.png");
   public static final ResourceLocation pile_loader_tex = new ResourceLocation("hbm", "textures/models/pile/pile_loader.png");
   public static final ResourceLocation pile_vent_tex = new ResourceLocation("hbm", "textures/models/pile/pile_vent.png");
   public static final ResourceLocation pile_control_tex = new ResourceLocation("hbm", "textures/models/pile/pile_control.png");
   public static final ResourceLocation zirnox_tex = new ResourceLocation("hbm", "textures/models/zirnox.png");
   public static final ResourceLocation zirnox_destroyed_tex = new ResourceLocation("hbm", "textures/models/zirnox_destroyed.png");
   public static final ResourceLocation connector_tex = new ResourceLocation("hbm", "textures/models/network/connector.png");
   public static final ResourceLocation connector_super_tex = new ResourceLocation("hbm", "textures/models/network/connector_super.png");
   public static final ResourceLocation pylon_tex = new ResourceLocation("hbm", "textures/models/network/pylon.png");
   public static final ResourceLocation pylon_steel_tex = new ResourceLocation("hbm", "textures/models/network/pylon_steel.png");
   public static final ResourceLocation pylon_medium_tex = new ResourceLocation("hbm", "textures/models/network/pylon_medium.png");
   public static final ResourceLocation pylon_medium_steel_tex = new ResourceLocation("hbm", "textures/models/network/pylon_medium_steel.png");
   public static final ResourceLocation pylon_large_tex = new ResourceLocation("hbm", "textures/models/network/pylon_large.png");
   public static final ResourceLocation substation_tex = new ResourceLocation("hbm", "textures/models/network/substation.png");
   public static final ResourceLocation wire_tex = new ResourceLocation("hbm", "textures/models/network/wire.png");
   public static final ResourceLocation wire_greyscale_tex = new ResourceLocation("hbm", "textures/models/network/wire_greyscale.png");
   public static final ResourceLocation network_separator_tex = new ResourceLocation("hbm", "textures/models/network/network_separator.png");
   public static final ResourceLocation pipe_anchor_tex = new ResourceLocation("hbm", "textures/models/network/pipe_anchor.png");
   public static final ResourceLocation pipe_anchor_exhaust_tex = new ResourceLocation("hbm", "textures/models/network/pipe_anchor_exhaust.png");
   public static final ResourceLocation pipe_anchor_pneumatic_tex = new ResourceLocation("hbm", "textures/models/network/pipe_anchor_pneumatic.png");
   public static final ResourceLocation fluid_pump_tex = new ResourceLocation("hbm", "textures/models/network/fluid_diode.png");
   public static final ResourceLocation flow_control_pump_tex = new ResourceLocation("hbm", "textures/models/network/flow_control_pump.png");
   public static ResourceLocation barrel_plastic_tex = new ResourceLocation("hbm", "textures/blocks/barrel_plastic.png");
   public static ResourceLocation barrel_steel_tex = new ResourceLocation("hbm", "textures/blocks/barrel_steel.png");
   public static ResourceLocation barrel_tcalloy_tex = new ResourceLocation("hbm", "textures/blocks/barrel_tcalloy.png");
   public static ResourceLocation barrel_antimatter_tex = new ResourceLocation("hbm", "textures/blocks/barrel_antimatter.png");
   public static final ResourceLocation radiolysis_tex = new ResourceLocation("hbm", "textures/models/radiolysis.png");
   public static final ResourceLocation rotary_furnace_tex = new ResourceLocation("hbm", "textures/models/machines/rotary_furnace.png");
   public static final ResourceLocation electrolyser_tex = new ResourceLocation("hbm", "textures/models/machines/electrolyser.png");
   public static final ResourceLocation charger_tex = new ResourceLocation("hbm", "textures/models/machines/charger.png");
   public static final ResourceLocation refueler_tex = new ResourceLocation("hbm", "textures/models/machines/refueler.png");
   public static final ResourceLocation file_cabinet_tex = new ResourceLocation("hbm", "textures/models/file_cabinet.png");
   public static final ResourceLocation file_cabinet_steel_tex = new ResourceLocation("hbm", "textures/models/file_cabinet_steel.png");
   public static final ResourceLocation telex_tex = new ResourceLocation("hbm", "textures/models/machines/telex.png");
   public static final ResourceLocation autocal_tex = new ResourceLocation("hbm", "textures/models/machines/autocal.png");
   public static final IModelCustom shimmer_sledge = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/shimmer_sledge.obj"));
   public static final IModelCustom shimmer_axe = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/shimmer_axe.obj"));
   public static final IModelCustom stopsign = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/weapons/stopsign.obj"));
   public static final IModelCustom gavel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/gavel.obj")).asVBO();
   public static final IModelCustom crucible = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/crucible.obj")).asVBO();
   public static final IModelCustom chainsaw = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/chainsaw.obj")).noSmooth().asVBO();
   public static final IModelCustom boltgun = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/boltgun.obj")).asVBO();
   public static final IModelCustom bolter = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/bolter.obj")).asVBO();
   public static final IModelCustom detonator_laser = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/detonator_laser.obj")).asVBO();
   public static final IModelCustom fireext = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/fireext.obj")).asVBO();
   public static final IModelCustom coilgun = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/coilgun.obj")).asVBO();
   public static final IModelCustom pepperbox = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/pepperbox.obj")).asVBO();
   public static final IModelCustom bio_revolver = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/bio_revolver.obj")).asVBO();
   public static final IModelCustom henry = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/henry.obj")).asVBO();
   public static final IModelCustom greasegun = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/greasegun.obj")).asVBO();
   public static final IModelCustom maresleg = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/maresleg.obj")).asVBO();
   public static final IModelCustom flaregun = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/flaregun.obj")).asVBO();
   public static final IModelCustom am180 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/am180.obj")).asVBO();
   public static final IModelCustom liberator = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/liberator.obj")).asVBO();
   public static final IModelCustom congolake = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/congolake.obj")).asVBO();
   public static final IModelCustom flamethrower = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/flamethrower.obj")).asVBO();
   public static final IModelCustom lilmac = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/lilmac.obj")).asVBO();
   public static final IModelCustom carbine = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/carbine.obj")).asVBO();
   public static final IModelCustom uzi = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/uzi.obj")).asVBO();
   public static final IModelCustom spas_12 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/spas-12.obj")).asVBO();
   public static final IModelCustom panzerschreck = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/panzerschreck.obj")).asVBO();
   public static final IModelCustom star_f = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/star_f.obj")).asVBO();
   public static final IModelCustom g3 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/g3.obj")).asVBO();
   public static final IModelCustom stinger = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/stinger.obj")).asVBO();
   public static final IModelCustom mk108 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/mk108.obj")).asVBO();
   public static final IModelCustom chemthrower = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/chemthrower.obj")).asVBO();
   public static final IModelCustom amat = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/amat.obj")).asVBO();
   public static final IModelCustom m2 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/m2_browning.obj")).asVBO();
   public static final IModelCustom shredder = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/shredder.obj")).asVBO();
   public static final IModelCustom sexy = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/sexy.obj")).asVBO();
   public static final IModelCustom whiskey = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/whiskey.obj")).asVBO();
   public static final IModelCustom quadro = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/quadro.obj")).asVBO();
   public static final IModelCustom fliegerfaust = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/fliegerfaust.obj")).asVBO();
   public static final IModelCustom mike_hawk = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/mike_hawk.obj")).asVBO();
   public static final IModelCustom minigun = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/minigun.obj")).asVBO();
   public static final IModelCustom missile_launcher = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/missile_launcher.obj")).asVBO();
   public static final IModelCustom tesla_cannon = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/tesla_cannon.obj")).asVBO();
   public static final IModelCustom laser_pistol = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/laser_pistol.obj")).asVBO();
   public static final IModelCustom stg77 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/stg77.obj")).asVBO();
   public static final IModelCustom tau = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/tau.obj")).asVBO();
   public static final IModelCustom fatman = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/fatman.obj")).asVBO();
   public static final IModelCustom lasrifle = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/lasrifle.obj")).asVBO();
   public static final IModelCustom lasrifle_mods = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/lasrifle_mods.obj")).asVBO();
   public static final IModelCustom hangman = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/hangman.obj")).asVBO();
   public static final IModelCustom folly = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/folly.obj")).asVBO();
   public static final IModelCustom double_barrel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/sacred_dragon.obj")).asVBO();
   public static final IModelCustom aberrator = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/aberrator.obj")).asVBO();
   public static final IModelCustom mas36 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/mas36.obj")).asVBO();
   public static final IModelCustom charge_thrower = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/charge_thrower.obj")).asVBO();
   public static final IModelCustom drill = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/drill.obj")).asVBO();
   public static final IModelCustom n_i_4_n_i = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/n_i_4_n_i.obj")).asVBO();
   public static final HashMap<String, BusAnimation> spas_12_anim = AnimationLoader.load(new ResourceLocation("hbm", "models/weapons/animations/spas12.json"));
   public static final HashMap<String, BusAnimation> congolake_anim = AnimationLoader.load(
      new ResourceLocation("hbm", "models/weapons/animations/congolake.json")
   );
   public static final HashMap<String, BusAnimation> am180_anim = AnimationLoader.load(new ResourceLocation("hbm", "models/weapons/animations/am180.json"));
   public static final HashMap<String, BusAnimation> flamethrower_anim = AnimationLoader.load(
      new ResourceLocation("hbm", "models/weapons/animations/flamethrower.json")
   );
   public static final HashMap<String, BusAnimation> stg77_anim = AnimationLoader.load(new ResourceLocation("hbm", "models/weapons/animations/stg77.json"));
   public static final HashMap<String, BusAnimation> lag_anim = AnimationLoader.load(new ResourceLocation("hbm", "models/weapons/animations/lag.json"));
   public static final IModelCustom lance = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/lance.obj"));
   public static final IModelCustom grenades = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/grenades.obj"));
   public static final IModelCustom armor_bj = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/BJ.obj")).asVBO();
   public static final IModelCustom armor_hev = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/hev.obj")).asVBO();
   public static final IModelCustom armor_ajr = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/AJR.obj")).asVBO();
   public static final IModelCustom armor_t51 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/t51.obj")).asVBO();
   public static final IModelCustom armor_hat = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/hat.obj")).asVBO();
   public static final IModelCustom armor_no9 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/no9.obj")).asVBO();
   public static final IModelCustom armor_goggles = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/goggles.obj")).asVBO();
   public static final IModelCustom armor_fau = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/fau.obj")).asVBO();
   public static final IModelCustom armor_dnt = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/dnt.obj")).asVBO();
   public static final IModelCustom armor_steamsuit = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/steamsuit.obj")).asVBO();
   public static final IModelCustom armor_dieselsuit = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/bnuuy.obj")).asVBO();
   public static final IModelCustom armor_remnant = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/remnant.obj")).asVBO();
   public static final IModelCustom armor_ncr = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/ncrpa.obj")).asVBO();
   public static final IModelCustom armor_bismuth = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/bismuth.obj")).asVBO();
   public static final IModelCustom armor_mod_tesla = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/mod_tesla.obj")).asVBO();
   public static final IModelCustom armor_wings = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/murk.obj")).asVBO();
   public static final IModelCustom armor_axepack = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/wings_pheo.obj")).asVBO();
   public static final IModelCustom armor_tail = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/tail_peep.obj")).asVBO();
   public static final IModelCustom player_manly_af = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/player_fem.obj")).noSmooth().asVBO();
   public static final IModelCustom armor_envsuit = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/envsuit.obj")).asVBO();
   public static final IModelCustom armor_taurun = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/taurun.obj")).asVBO();
   public static final IModelCustom armor_trenchmaster = new HFRWavefrontObject(new ResourceLocation("hbm", "models/armor/trenchmaster.obj")).asVBO();
   public static final ResourceLocation shimmer_sledge_tex = new ResourceLocation("hbm", "textures/models/shimmer_sledge.png");
   public static final ResourceLocation shimmer_axe_tex = new ResourceLocation("hbm", "textures/models/shimmer_axe.png");
   public static final ResourceLocation stopsign_tex = new ResourceLocation("hbm", "textures/models/weapons/stopsign.png");
   public static final ResourceLocation sopsign_tex = new ResourceLocation("hbm", "textures/models/weapons/sopsign.png");
   public static final ResourceLocation chernobylsign_tex = new ResourceLocation("hbm", "textures/models/weapons/chernobylsign.png");
   public static final ResourceLocation pch_tex = new ResourceLocation("hbm", "textures/models/weapons/pch.png");
   public static final ResourceLocation gavel_wood = new ResourceLocation("hbm", "textures/models/weapons/gavel_wood.png");
   public static final ResourceLocation gavel_lead = new ResourceLocation("hbm", "textures/models/weapons/gavel_lead.png");
   public static final ResourceLocation gavel_diamond = new ResourceLocation("hbm", "textures/models/weapons/gavel_diamond.png");
   public static final ResourceLocation gavel_mese = new ResourceLocation("hbm", "textures/models/weapons/gavel_mese.png");
   public static final ResourceLocation crucible_hilt = new ResourceLocation("hbm", "textures/models/weapons/crucible_hilt.png");
   public static final ResourceLocation crucible_guard = new ResourceLocation("hbm", "textures/models/weapons/crucible_guard.png");
   public static final ResourceLocation crucible_blade = new ResourceLocation("hbm", "textures/models/weapons/crucible_blade.png");
   public static final ResourceLocation chainsaw_tex = new ResourceLocation("hbm", "textures/models/weapons/chainsaw.png");
   public static final ResourceLocation boltgun_tex = new ResourceLocation("hbm", "textures/models/weapons/boltgun.png");
   public static final ResourceLocation bolter_tex = new ResourceLocation("hbm", "textures/models/weapons/bolter.png");
   public static final ResourceLocation bolter_digamma_tex = new ResourceLocation("hbm", "textures/models/weapons/bolter_digamma.png");
   public static final ResourceLocation fireext_tex = new ResourceLocation("hbm", "textures/models/weapons/fireext_normal.png");
   public static final ResourceLocation fireext_foam_tex = new ResourceLocation("hbm", "textures/models/weapons/fireext_foam.png");
   public static final ResourceLocation fireext_sand_tex = new ResourceLocation("hbm", "textures/models/weapons/fireext_sand.png");
   public static final ResourceLocation stinger_tex = new ResourceLocation("hbm", "textures/models/weapons/stinger.png");
   public static final ResourceLocation sky_stinger_tex = new ResourceLocation("hbm", "textures/models/weapons/sky_stinger.png");
   public static final ResourceLocation detonator_laser_tex = new ResourceLocation("hbm", "textures/models/weapons/detonator_laser.png");
   public static final ResourceLocation spas_12_tex = new ResourceLocation("hbm", "textures/models/weapons/spas-12.png");
   public static final ResourceLocation chemthrower_tex = new ResourceLocation("hbm", "textures/models/weapons/chemthrower.png");
   public static final ResourceLocation m2_tex = new ResourceLocation("hbm", "textures/models/weapons/m2_browning.png");
   public static final ResourceLocation coilgun_tex = new ResourceLocation("hbm", "textures/models/weapons/coilgun.png");
   public static final ResourceLocation congolake_tex = new ResourceLocation("hbm", "textures/models/weapons/congolake.png");
   public static final ResourceLocation debug_gun_tex = new ResourceLocation("hbm", "textures/models/weapons/debug_gun.png");
   public static final ResourceLocation pepperbox_tex = new ResourceLocation("hbm", "textures/models/weapons/pepperbox.png");
   public static final ResourceLocation bio_revolver_tex = new ResourceLocation("hbm", "textures/models/weapons/bio_revolver.png");
   public static final ResourceLocation bio_revolver_atlas_tex = new ResourceLocation("hbm", "textures/models/weapons/bio_revolver_atlas.png");
   public static final ResourceLocation dani_celestial_tex = new ResourceLocation("hbm", "textures/models/weapons/dani_celestial.png");
   public static final ResourceLocation dani_lunar_tex = new ResourceLocation("hbm", "textures/models/weapons/dani_lunar.png");
   public static final ResourceLocation henry_tex = new ResourceLocation("hbm", "textures/models/weapons/henry.png");
   public static final ResourceLocation henry_lincoln_tex = new ResourceLocation("hbm", "textures/models/weapons/henry_lincoln.png");
   public static final ResourceLocation greasegun_tex = new ResourceLocation("hbm", "textures/models/weapons/greasegun.png");
   public static final ResourceLocation greasegun_clean_tex = new ResourceLocation("hbm", "textures/models/weapons/greasegun_clean.png");
   public static final ResourceLocation maresleg_tex = new ResourceLocation("hbm", "textures/models/weapons/maresleg.png");
   public static final ResourceLocation maresleg_broken_tex = new ResourceLocation("hbm", "textures/models/weapons/maresleg_broken.png");
   public static final ResourceLocation flaregun_tex = new ResourceLocation("hbm", "textures/models/weapons/flaregun.png");
   public static final ResourceLocation heavy_revolver_tex = new ResourceLocation("hbm", "textures/models/weapons/heavy_revolver.png");
   public static final ResourceLocation heavy_revolver_protege_tex = new ResourceLocation("hbm", "textures/models/weapons/protege.png");
   public static final ResourceLocation lilmac_tex = new ResourceLocation("hbm", "textures/models/weapons/lilmac.png");
   public static final ResourceLocation lilmac_scope_tex = new ResourceLocation("hbm", "textures/models/weapons/lilmac_scope.png");
   public static final ResourceLocation carbine_tex = new ResourceLocation("hbm", "textures/models/weapons/huntsman.png");
   public static final ResourceLocation carbine_bayonet_tex = new ResourceLocation("hbm", "textures/models/weapons/carbine_bayonet.png");
   public static final ResourceLocation carbine_scope_tex = new ResourceLocation("hbm", "textures/models/weapons/carbine_scope.png");
   public static final ResourceLocation am180_tex = new ResourceLocation("hbm", "textures/models/weapons/am180.png");
   public static final ResourceLocation liberator_tex = new ResourceLocation("hbm", "textures/models/weapons/liberator.png");
   public static final ResourceLocation flamethrower_tex = new ResourceLocation("hbm", "textures/models/weapons/flamethrower.png");
   public static final ResourceLocation flamethrower_topaz_tex = new ResourceLocation("hbm", "textures/models/weapons/flamethrower_topaz.png");
   public static final ResourceLocation flamethrower_daybreaker_tex = new ResourceLocation("hbm", "textures/models/weapons/flamethrower_daybreaker.png");
   public static final ResourceLocation mike_hawk_tex = new ResourceLocation("hbm", "textures/models/weapons/lag.png");
   public static final ResourceLocation uzi_tex = new ResourceLocation("hbm", "textures/models/weapons/uzi.png");
   public static final ResourceLocation uzi_saturnite_tex = new ResourceLocation("hbm", "textures/models/weapons/uzi_saturnite.png");
   public static final ResourceLocation panzerschreck_tex = new ResourceLocation("hbm", "textures/models/weapons/panzerschreck.png");
   public static final ResourceLocation star_f_tex = new ResourceLocation("hbm", "textures/models/weapons/star_f.png");
   public static final ResourceLocation star_f_elite_tex = new ResourceLocation("hbm", "textures/models/weapons/star_f_elite.png");
   public static final ResourceLocation g3_tex = new ResourceLocation("hbm", "textures/models/weapons/g3.png");
   public static final ResourceLocation g3_zebra_tex = new ResourceLocation("hbm", "textures/models/weapons/g3_zebra.png");
   public static final ResourceLocation g3_green_tex = new ResourceLocation("hbm", "textures/models/weapons/g3_polymer_green.png");
   public static final ResourceLocation g3_black_tex = new ResourceLocation("hbm", "textures/models/weapons/g3_polymer_black.png");
   public static final ResourceLocation g3_attachments = new ResourceLocation("hbm", "textures/models/weapons/g3_attachments.png");
   public static final ResourceLocation mk108_tex = new ResourceLocation("hbm", "textures/models/weapons/mk108.png");
   public static final ResourceLocation amat_tex = new ResourceLocation("hbm", "textures/models/weapons/amat.png");
   public static final ResourceLocation amat_subtlety_tex = new ResourceLocation("hbm", "textures/models/weapons/amat_subtlety.png");
   public static final ResourceLocation amat_penance_tex = new ResourceLocation("hbm", "textures/models/weapons/amat_penance.png");
   public static final ResourceLocation shredder_tex = new ResourceLocation("hbm", "textures/models/weapons/shredder.png");
   public static final ResourceLocation shredder_orig_tex = new ResourceLocation("hbm", "textures/models/weapons/shredder_orig.png");
   public static final ResourceLocation sexy_tex = new ResourceLocation("hbm", "textures/models/weapons/sexy_real_no_fake.png");
   public static final ResourceLocation heretic_tex = new ResourceLocation("hbm", "textures/models/weapons/sexy_heretic.png");
   public static final ResourceLocation whiskey_tex = new ResourceLocation("hbm", "textures/models/weapons/whiskey.png");
   public static final ResourceLocation quadro_tex = new ResourceLocation("hbm", "textures/models/weapons/quadro.png");
   public static final ResourceLocation quadro_rocket_tex = new ResourceLocation("hbm", "textures/models/weapons/quadro_rocket.png");
   public static final ResourceLocation fliegerfaust_tex = new ResourceLocation("hbm", "textures/models/weapons/fliegerfaust.png");
   public static final ResourceLocation minigun_tex = new ResourceLocation("hbm", "textures/models/weapons/minigun.png");
   public static final ResourceLocation minigun_lacunae_tex = new ResourceLocation("hbm", "textures/models/weapons/minigun_lacunae.png");
   public static final ResourceLocation minigun_dual_tex = new ResourceLocation("hbm", "textures/models/weapons/minigun_dual.png");
   public static final ResourceLocation missile_launcher_tex = new ResourceLocation("hbm", "textures/models/weapons/missile_launcher.png");
   public static final ResourceLocation tesla_cannon_tex = new ResourceLocation("hbm", "textures/models/weapons/tesla_cannon.png");
   public static final ResourceLocation laser_pistol_tex = new ResourceLocation("hbm", "textures/models/weapons/laser_pistol.png");
   public static final ResourceLocation laser_pistol_pew_pew_tex = new ResourceLocation("hbm", "textures/models/weapons/laser_pistol_pew_pew.png");
   public static final ResourceLocation laser_pistol_morning_glory_tex = new ResourceLocation("hbm", "textures/models/weapons/laser_pistol_morning_glory.png");
   public static final ResourceLocation stg77_tex = new ResourceLocation("hbm", "textures/models/weapons/stg77.png");
   public static final ResourceLocation tau_tex = new ResourceLocation("hbm", "textures/models/weapons/tau.png");
   public static final ResourceLocation fatman_tex = new ResourceLocation("hbm", "textures/models/weapons/fatman.png");
   public static final ResourceLocation fatman_mininuke_tex = new ResourceLocation("hbm", "textures/models/weapons/fatman_mininuke.png");
   public static final ResourceLocation fatman_balefire_tex = new ResourceLocation("hbm", "textures/models/weapons/fatman_balefire.png");
   public static final ResourceLocation cluster_submunition_tex = new ResourceLocation("hbm", "textures/models/weapons/fatman_submunition.png");
   public static final ResourceLocation lasrifle_tex = new ResourceLocation("hbm", "textures/models/weapons/lasrifle.png");
   public static final ResourceLocation lasrifle_mods_tex = new ResourceLocation("hbm", "textures/models/weapons/lasrifle_mods.png");
   public static final ResourceLocation hangman_tex = new ResourceLocation("hbm", "textures/models/weapons/hangman.png");
   public static final ResourceLocation folly_tex = new ResourceLocation("hbm", "textures/models/weapons/moonlight.png");
   public static final ResourceLocation double_barrel_tex = new ResourceLocation("hbm", "textures/models/weapons/double_barrel.png");
   public static final ResourceLocation double_barrel_sacred_dragon_tex = new ResourceLocation("hbm", "textures/models/weapons/double_barrel_sacred_dragon.png");
   public static final ResourceLocation aberrator_tex = new ResourceLocation("hbm", "textures/models/weapons/aberrator.png");
   public static final ResourceLocation eott_tex = new ResourceLocation("hbm", "textures/models/weapons/eott.png");
   public static final ResourceLocation mas36_tex = new ResourceLocation("hbm", "textures/models/weapons/mas36.png");
   public static final ResourceLocation charge_thrower_tex = new ResourceLocation("hbm", "textures/models/weapons/charge_thrower.png");
   public static final ResourceLocation charge_thrower_hook_tex = new ResourceLocation("hbm", "textures/models/weapons/charge_thrower_hook.png");
   public static final ResourceLocation charge_thrower_mortar_tex = new ResourceLocation("hbm", "textures/models/weapons/charge_thrower_mortar.png");
   public static final ResourceLocation charge_thrower_rocket_tex = new ResourceLocation("hbm", "textures/models/weapons/charge_thrower_rocket.png");
   public static final ResourceLocation drill_tex = new ResourceLocation("hbm", "textures/models/weapons/drill.png");
   public static final ResourceLocation n_i_4_n_i_tex = new ResourceLocation("hbm", "textures/models/weapons/n_i_4_n_i.png");
   public static final ResourceLocation n_i_4_n_i_greyscale_tex = new ResourceLocation("hbm", "textures/models/weapons/n_i_4_n_i_greyscale.png");
   public static final ResourceLocation lance_tex = new ResourceLocation("hbm", "textures/models/weapons/lance.png");
   public static final ResourceLocation ff_gun_bright = new ResourceLocation("hbm", "textures/models/weapons/ff/gun_bright.png");
   public static final ResourceLocation ff_gun_dark = new ResourceLocation("hbm", "textures/models/weapons/ff/gun_dark.png");
   public static final ResourceLocation ff_gun_normal = new ResourceLocation("hbm", "textures/models/weapons/ff/gun_normal.png");
   public static final ResourceLocation grenade_frag_tex = new ResourceLocation("hbm", "textures/models/grenades/frag.png");
   public static final ResourceLocation grenade_frag_body_tex = new ResourceLocation("hbm", "textures/models/grenades/frag_body.png");
   public static final ResourceLocation grenade_frag_label_tex = new ResourceLocation("hbm", "textures/models/grenades/frag_label.png");
   public static final ResourceLocation grenade_frag_fuze_tex = new ResourceLocation("hbm", "textures/models/grenades/frag_fuze.png");
   public static final ResourceLocation grenade_stick_tex = new ResourceLocation("hbm", "textures/models/grenades/stick.png");
   public static final ResourceLocation grenade_stick_body_tex = new ResourceLocation("hbm", "textures/models/grenades/stick_body.png");
   public static final ResourceLocation grenade_stick_label_tex = new ResourceLocation("hbm", "textures/models/grenades/stick_label.png");
   public static final ResourceLocation grenade_stick_fuze_tex = new ResourceLocation("hbm", "textures/models/grenades/stick_fuze.png");
   public static final ResourceLocation grenade_tech_tex = new ResourceLocation("hbm", "textures/models/grenades/tech.png");
   public static final ResourceLocation grenade_tech_body_tex = new ResourceLocation("hbm", "textures/models/grenades/tech_body.png");
   public static final ResourceLocation grenade_tech_lights_tex = new ResourceLocation("hbm", "textures/models/grenades/tech_lights.png");
   public static final ResourceLocation grenade_tech_fuze_tex = new ResourceLocation("hbm", "textures/models/grenades/tech_fuze.png");
   public static final ResourceLocation grenade_nuka_tex = new ResourceLocation("hbm", "textures/models/grenades/nuka.png");
   public static final ResourceLocation grenade_nuka_body_tex = new ResourceLocation("hbm", "textures/models/grenades/nuka_body.png");
   public static final ResourceLocation grenade_nuka_label_tex = new ResourceLocation("hbm", "textures/models/grenades/nuka_label.png");
   public static final ResourceLocation grenade_nuka_fuze_tex = new ResourceLocation("hbm", "textures/models/grenades/nuka_fuze.png");
   public static final ResourceLocation bj_eyepatch = new ResourceLocation("hbm", "textures/armor/bj_eyepatch.png");
   public static final ResourceLocation bj_leg = new ResourceLocation("hbm", "textures/armor/bj_leg.png");
   public static final ResourceLocation bj_chest = new ResourceLocation("hbm", "textures/armor/bj_chest.png");
   public static final ResourceLocation bj_jetpack = new ResourceLocation("hbm", "textures/armor/bj_jetpack.png");
   public static final ResourceLocation bj_arm = new ResourceLocation("hbm", "textures/armor/bj_arm.png");
   public static final ResourceLocation envsuit_helmet = new ResourceLocation("hbm", "textures/armor/envsuit_helmet.png");
   public static final ResourceLocation envsuit_leg = new ResourceLocation("hbm", "textures/armor/envsuit_leg.png");
   public static final ResourceLocation envsuit_chest = new ResourceLocation("hbm", "textures/armor/envsuit_chest.png");
   public static final ResourceLocation envsuit_arm = new ResourceLocation("hbm", "textures/armor/envsuit_arm.png");
   public static final ResourceLocation envsuit_tail = new ResourceLocation("hbm", "textures/armor/envsuit_tail.png");
   public static final ResourceLocation hev_helmet = new ResourceLocation("hbm", "textures/armor/hev_helmet.png");
   public static final ResourceLocation hev_leg = new ResourceLocation("hbm", "textures/armor/hev_leg.png");
   public static final ResourceLocation hev_chest = new ResourceLocation("hbm", "textures/armor/hev_chest.png");
   public static final ResourceLocation hev_arm = new ResourceLocation("hbm", "textures/armor/hev_arm.png");
   public static final ResourceLocation ajr_helmet = new ResourceLocation("hbm", "textures/armor/ajr_helmet.png");
   public static final ResourceLocation ajr_leg = new ResourceLocation("hbm", "textures/armor/ajr_leg.png");
   public static final ResourceLocation ajr_chest = new ResourceLocation("hbm", "textures/armor/ajr_chest.png");
   public static final ResourceLocation ajr_arm = new ResourceLocation("hbm", "textures/armor/ajr_arm.png");
   public static final ResourceLocation ajro_helmet = new ResourceLocation("hbm", "textures/armor/ajro_helmet.png");
   public static final ResourceLocation ajro_leg = new ResourceLocation("hbm", "textures/armor/ajro_leg.png");
   public static final ResourceLocation ajro_chest = new ResourceLocation("hbm", "textures/armor/ajro_chest.png");
   public static final ResourceLocation ajro_arm = new ResourceLocation("hbm", "textures/armor/ajro_arm.png");
   public static final ResourceLocation t51_helmet = new ResourceLocation("hbm", "textures/armor/t51_helmet.png");
   public static final ResourceLocation t51_leg = new ResourceLocation("hbm", "textures/armor/t51_leg.png");
   public static final ResourceLocation t51_chest = new ResourceLocation("hbm", "textures/armor/t51_chest.png");
   public static final ResourceLocation t51_arm = new ResourceLocation("hbm", "textures/armor/t51_arm.png");
   public static final ResourceLocation fau_helmet = new ResourceLocation("hbm", "textures/armor/fau_helmet.png");
   public static final ResourceLocation fau_leg = new ResourceLocation("hbm", "textures/armor/fau_leg.png");
   public static final ResourceLocation fau_chest = new ResourceLocation("hbm", "textures/armor/fau_chest.png");
   public static final ResourceLocation fau_cassette = new ResourceLocation("hbm", "textures/armor/fau_cassette.png");
   public static final ResourceLocation fau_arm = new ResourceLocation("hbm", "textures/armor/fau_arm.png");
   public static final ResourceLocation dnt_helmet = new ResourceLocation("hbm", "textures/armor/dnt_helmet.png");
   public static final ResourceLocation dnt_leg = new ResourceLocation("hbm", "textures/armor/dnt_leg.png");
   public static final ResourceLocation dnt_chest = new ResourceLocation("hbm", "textures/armor/dnt_chest.png");
   public static final ResourceLocation dnt_arm = new ResourceLocation("hbm", "textures/armor/dnt_arm.png");
   public static final ResourceLocation steamsuit_helmet = new ResourceLocation("hbm", "textures/armor/steamsuit_helmet.png");
   public static final ResourceLocation steamsuit_leg = new ResourceLocation("hbm", "textures/armor/steamsuit_leg.png");
   public static final ResourceLocation steamsuit_chest = new ResourceLocation("hbm", "textures/armor/steamsuit_chest.png");
   public static final ResourceLocation steamsuit_arm = new ResourceLocation("hbm", "textures/armor/steamsuit_arm.png");
   public static final ResourceLocation dieselsuit_helmet = new ResourceLocation("hbm", "textures/armor/bnuuy_helmet.png");
   public static final ResourceLocation dieselsuit_leg = new ResourceLocation("hbm", "textures/armor/bnuuy_leg.png");
   public static final ResourceLocation dieselsuit_chest = new ResourceLocation("hbm", "textures/armor/bnuuy_chest.png");
   public static final ResourceLocation dieselsuit_arm = new ResourceLocation("hbm", "textures/armor/bnuuy_arm.png");
   public static final ResourceLocation rpa_helmet = new ResourceLocation("hbm", "textures/armor/rpa_helmet.png");
   public static final ResourceLocation rpa_leg = new ResourceLocation("hbm", "textures/armor/rpa_leg.png");
   public static final ResourceLocation rpa_chest = new ResourceLocation("hbm", "textures/armor/rpa_chest.png");
   public static final ResourceLocation rpa_arm = new ResourceLocation("hbm", "textures/armor/rpa_arm.png");
   public static final ResourceLocation ncrpa_helmet = new ResourceLocation("hbm", "textures/armor/ncrpa_helmet.png");
   public static final ResourceLocation ncrpa_leg = new ResourceLocation("hbm", "textures/armor/ncrpa_leg.png");
   public static final ResourceLocation ncrpa_chest = new ResourceLocation("hbm", "textures/armor/ncrpa_chest.png");
   public static final ResourceLocation ncrpa_arm = new ResourceLocation("hbm", "textures/armor/ncrpa_arm.png");
   public static final ResourceLocation taurun_helmet = new ResourceLocation("hbm", "textures/armor/taurun_helmet.png");
   public static final ResourceLocation taurun_leg = new ResourceLocation("hbm", "textures/armor/taurun_leg.png");
   public static final ResourceLocation taurun_chest = new ResourceLocation("hbm", "textures/armor/taurun_chest.png");
   public static final ResourceLocation taurun_arm = new ResourceLocation("hbm", "textures/armor/taurun_arm.png");
   public static final ResourceLocation trenchmaster_helmet = new ResourceLocation("hbm", "textures/armor/trenchmaster_helmet.png");
   public static final ResourceLocation trenchmaster_leg = new ResourceLocation("hbm", "textures/armor/trenchmaster_leg.png");
   public static final ResourceLocation trenchmaster_chest = new ResourceLocation("hbm", "textures/armor/trenchmaster_chest.png");
   public static final ResourceLocation trenchmaster_arm = new ResourceLocation("hbm", "textures/armor/trenchmaster_arm.png");
   public static final ResourceLocation mod_tesla = new ResourceLocation("hbm", "textures/armor/mod_tesla.png");
   public static final ResourceLocation armor_bismuth_tex = new ResourceLocation("hbm", "textures/armor/bismuth.png");
   public static final ResourceLocation wings_murk = new ResourceLocation("hbm", "textures/armor/wings_murk.png");
   public static final ResourceLocation wings_bob = new ResourceLocation("hbm", "textures/armor/wings_bob.png");
   public static final ResourceLocation wings_black = new ResourceLocation("hbm", "textures/armor/wings_black.png");
   public static final ResourceLocation wings_pheo = new ResourceLocation("hbm", "textures/armor/axepack.png");
   public static final ResourceLocation tail_peep = new ResourceLocation("hbm", "textures/armor/tail_peep.png");
   public static final ResourceLocation hat = new ResourceLocation("hbm", "textures/armor/hat.png");
   public static final ResourceLocation no9 = new ResourceLocation("hbm", "textures/armor/no9.png");
   public static final ResourceLocation no9_insignia = new ResourceLocation("hbm", "textures/armor/no9_insignia.png");
   public static final ResourceLocation goggles = new ResourceLocation("hbm", "textures/armor/goggles.png");
   public static final ResourceLocation player_manly_tex = new ResourceLocation("hbm", "textures/entity/player_fem.png");
   public static final IModelCustom boxcar = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/boxcar.obj"));
   public static final IModelCustom duchessgambit = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/duchessgambit.obj"));
   public static final IModelCustom building = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/weapons/building.obj"));
   public static final IModelCustom torpedo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/torpedo.obj"));
   public static final IModelCustom tom_main = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/weapons/tom_main.obj"));
   public static final IModelCustom tom_flame = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/weapons/tom_flame.hmf"));
   public static final IModelCustom nikonium = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/nikonium.obj"));
   public static final IModelCustom projectiles = new HFRWavefrontObject(new ResourceLocation("hbm", "models/projectiles/projectiles.obj"));
   public static final IModelCustom leadburster = new HFRWavefrontObject(new ResourceLocation("hbm", "models/projectiles/leadburster.obj"));
   public static final IModelCustom casings = new HFRWavefrontObject(new ResourceLocation("hbm", "models/effect/casings.obj")).asVBO();
   public static final IModelCustom dornier = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/dornier.obj"));
   public static final IModelCustom b29 = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/b29.obj"));
   public static final IModelCustom c130 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/c130.obj")).asVBO();
   public static final IModelCustom missileV2 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/missile_v2.obj")).asVBO();
   public static final IModelCustom missileABM = new HFRWavefrontObject(new ResourceLocation("hbm", "models/missile_abm.obj")).asVBO();
   public static final IModelCustom missileStealth = new HFRWavefrontObject(new ResourceLocation("hbm", "models/missile_stealth.obj")).noSmooth().asVBO();
   public static final IModelCustom missileStrong = new HFRWavefrontObject(new ResourceLocation("hbm", "models/missile_strong.obj")).asVBO();
   public static final IModelCustom missileHuge = new HFRWavefrontObject(new ResourceLocation("hbm", "models/missile_huge.obj")).asVBO();
   public static final IModelCustom missileNuclear = new HFRWavefrontObject(new ResourceLocation("hbm", "models/missile_atlas.obj")).asVBO();
   public static final IModelCustom missileMicro = new HFRWavefrontObject(new ResourceLocation("hbm", "models/missile_micro.obj")).asVBO();
   public static final IModelCustom missileShuttle = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missileShuttle.obj"));
   public static final IModelCustom minerRocket = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/minerRocket.obj"));
   public static final IModelCustom dropship = new HFRWavefrontObject("models/dropship.obj").asVBO();
   public static final IModelCustom soyuz = new HFRWavefrontObject(new ResourceLocation("hbm", "models/soyuz.obj")).asVBO();
   public static final IModelCustom soyuz_lander = new HFRWavefrontObject(new ResourceLocation("hbm", "models/soyuz_lander.obj")).asVBO();
   public static final IModelCustom soyuz_module = new HFRWavefrontObject(new ResourceLocation("hbm", "models/soyuz_module.obj")).asVBO();
   public static final IModelCustom soyuz_launcher_legs = new HFRWavefrontObject(new ResourceLocation("hbm", "models/launch_table/soyuz_launcher_legs.obj"))
      .noSmooth()
      .asVBO();
   public static final IModelCustom soyuz_launcher_table = new HFRWavefrontObject(new ResourceLocation("hbm", "models/launch_table/soyuz_launcher_table.obj"))
      .noSmooth()
      .asVBO();
   public static final IModelCustom soyuz_launcher_tower_base = new HFRWavefrontObject(
         new ResourceLocation("hbm", "models/launch_table/soyuz_launcher_tower_base.obj")
      )
      .noSmooth()
      .asVBO();
   public static final IModelCustom soyuz_launcher_tower = new HFRWavefrontObject(new ResourceLocation("hbm", "models/launch_table/soyuz_launcher_tower.obj"))
      .noSmooth()
      .asVBO();
   public static final IModelCustom soyuz_launcher_support_base = new HFRWavefrontObject(
         new ResourceLocation("hbm", "models/launch_table/soyuz_launcher_support_base.obj")
      )
      .noSmooth()
      .asVBO();
   public static final IModelCustom soyuz_launcher_support = new HFRWavefrontObject(
         new ResourceLocation("hbm", "models/launch_table/soyuz_launcher_support.obj")
      )
      .noSmooth()
      .asVBO();
   public static final IModelCustom launchpad_soyuz = new HFRWavefrontObject("models/machines/launchpad_soyuz.obj").asVBO();
   public static final IModelCustom launchpad_lambda = new HFRWavefrontObject("models/machines/launchpad_lambda.obj").asVBO();
   public static final IModelCustom lambda_rocket = new HFRWavefrontObject("models/lambda_rocket.obj").asVBO();
   public static final IModelCustom missile_pad = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/weapons/launch_pad_silo.obj"));
   public static final IModelCustom missile_erector = new HFRWavefrontObject(new ResourceLocation("hbm", "models/weapons/launch_pad_erector.obj")).asVBO();
   public static final IModelCustom missile_assembly = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_assembly.obj"));
   public static final IModelCustom strut = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/strut.obj"));
   public static final IModelCustom compact_launcher = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/compact_launcher.obj"));
   public static final IModelCustom launch_table_base = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/launch_table/launch_table_base.obj"));
   public static final IModelCustom launch_table_large_pad = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_large_pad.obj")
   );
   public static final IModelCustom launch_table_small_pad = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_small_pad.obj")
   );
   public static final IModelCustom launch_table_large_scaffold_base = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_large_scaffold_base.obj")
   );
   public static final IModelCustom launch_table_large_scaffold_connector = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_large_scaffold_connector.obj")
   );
   public static final IModelCustom launch_table_large_scaffold_empty = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_large_scaffold_empty.obj")
   );
   public static final IModelCustom launch_table_small_scaffold_base = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_small_scaffold_base.obj")
   );
   public static final IModelCustom launch_table_small_scaffold_connector = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_small_scaffold_connector.obj")
   );
   public static final IModelCustom launch_table_small_scaffold_empty = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/launch_table/launch_table_small_scaffold_empty.obj")
   );
   public static final IModelCustom mp_t_10_kerosene = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_10_kerosene.obj"));
   public static final IModelCustom mp_t_10_solid = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_10_solid.obj"));
   public static final IModelCustom mp_t_10_xenon = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_10_xenon.obj"));
   public static final IModelCustom mp_t_15_kerosene = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_15_kerosene.obj"));
   public static final IModelCustom mp_t_15_kerosene_dual = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_15_kerosene_dual.obj")
   );
   public static final IModelCustom mp_t_15_kerosene_triple = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_15_kerosene_triple.obj")
   );
   public static final IModelCustom mp_t_15_solid = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_15_solid.obj"));
   public static final IModelCustom mp_t_15_solid_hexdecuple = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_15_solid_hexdecuple.obj")
   );
   public static final IModelCustom mp_t_15_balefire_short = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_15_balefire_short.obj")
   );
   public static final IModelCustom mp_t_15_balefire = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_15_balefire.obj"));
   public static final IModelCustom mp_t_15_balefire_large = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_15_balefire_large.obj")
   );
   public static final IModelCustom mp_t_20_kerosene = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_20_kerosene.obj"));
   public static final IModelCustom mp_t_20_kerosene_dual = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_20_kerosene_dual.obj")
   );
   public static final IModelCustom mp_t_20_kerosene_triple = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_20_kerosene_triple.obj")
   );
   public static final IModelCustom mp_t_20_solid = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_t_20_solid.obj"));
   public static final IModelCustom mp_t_20_solid_multi = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_t_20_solid_multi.obj")
   );
   public static final IModelCustom mp_s_10_flat = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_s_10_flat.obj"));
   public static final IModelCustom mp_s_10_cruise = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_s_10_cruise.obj"));
   public static final IModelCustom mp_s_10_space = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_s_10_space.obj"));
   public static final IModelCustom mp_s_15_flat = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_s_15_flat.obj"));
   public static final IModelCustom mp_s_15_thin = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_s_15_thin.obj"));
   public static final IModelCustom mp_s_15_soyuz = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_s_15_soyuz.obj"));
   public static final IModelCustom mp_s_20 = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_s_20.obj"));
   public static final IModelCustom mp_f_10_kerosene = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_f_10_kerosene.obj"));
   public static final IModelCustom mp_f_10_long_kerosene = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_f_10_long_kerosene.obj")
   );
   public static final IModelCustom mp_f_10_15_kerosene = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_f_10_15_kerosene.obj")
   );
   public static final IModelCustom mp_f_15_kerosene = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_f_15_kerosene.obj"));
   public static final IModelCustom mp_f_15_hydrogen = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_f_15_hydrogen.obj"));
   public static final IModelCustom mp_f_15_20_kerosene = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_f_15_20_kerosene.obj")
   );
   public static final IModelCustom mp_w_10_he = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_10_he.obj"));
   public static final IModelCustom mp_w_10_incendiary = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_w_10_incendiary.obj")
   );
   public static final IModelCustom mp_w_10_buster = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_10_buster.obj"));
   public static final IModelCustom mp_w_10_nuclear = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_10_nuclear.obj"));
   public static final IModelCustom mp_w_10_nuclear_large = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_w_10_nuclear_large.obj")
   );
   public static final IModelCustom mp_w_10_taint = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_10_taint.obj"));
   public static final IModelCustom mp_w_15_he = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_15_he.obj"));
   public static final IModelCustom mp_w_15_incendiary = AdvancedModelLoader.loadModel(
      new ResourceLocation("hbm", "models/missile_parts/mp_w_15_incendiary.obj")
   );
   public static final IModelCustom mp_w_15_nuclear = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_15_nuclear.obj"));
   public static final IModelCustom mp_w_15_boxcar = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_15_boxcar.obj"));
   public static final IModelCustom mp_w_15_n2 = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_15_n2.obj"));
   public static final IModelCustom mp_w_15_balefire = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_15_balefire.obj"));
   public static final IModelCustom mp_w_15_turbine = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/missile_parts/mp_w_15_turbine.obj"));
   public static final IModelCustom cart = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/vehicles/cart.obj"));
   public static final IModelCustom cart_destroyer = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/vehicles/cart_destroyer.obj"));
   public static final IModelCustom cart_powder = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/vehicles/cart_powder.obj"));
   public static final IModelCustom train_cargo_tram = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/vehicles/tram.obj"));
   public static final IModelCustom train_cargo_tram_trailer = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/vehicles/tram_trailer.obj"));
   public static final IModelCustom delivery_drone = new HFRWavefrontObject(new ResourceLocation("hbm", "models/machines/drone.obj"));
   public static final ResourceLocation tomblast = new ResourceLocation("hbm", "textures/models/explosion/tomblast.png");
   public static final ResourceLocation boxcar_tex = new ResourceLocation("hbm", "textures/models/boxcar.png");
   public static final ResourceLocation duchessgambit_tex = new ResourceLocation("hbm", "textures/models/duchessgambit.png");
   public static final ResourceLocation building_tex = new ResourceLocation("hbm", "textures/models/weapons/building.png");
   public static final ResourceLocation torpedo_tex = new ResourceLocation("hbm", "textures/models/weapons/torpedo.png");
   public static final ResourceLocation tom_main_tex = new ResourceLocation("hbm", "textures/models/weapons/tom_main.png");
   public static final ResourceLocation tom_flame_tex = new ResourceLocation("hbm", "textures/models/weapons/tom_flame.png");
   public static final ResourceLocation nikonium_tex = new ResourceLocation("hbm", "textures/models/misc/nikonium.png");
   public static final ResourceLocation bullet_pistol_tex = new ResourceLocation("hbm", "textures/models/projectiles/bullet_pistol.png");
   public static final ResourceLocation bullet_rifle_tex = new ResourceLocation("hbm", "textures/models/projectiles/bullet_rifle.png");
   public static final ResourceLocation buckshot_tex = new ResourceLocation("hbm", "textures/models/projectiles/pellet_buckshot.png");
   public static final ResourceLocation flechette_tex = new ResourceLocation("hbm", "textures/models/projectiles/flechette.png");
   public static final ResourceLocation grenade_tex = new ResourceLocation("hbm", "textures/models/projectiles/grenade.png");
   public static final ResourceLocation rocket_tex = new ResourceLocation("hbm", "textures/models/projectiles/rocket.png");
   public static final ResourceLocation rocket_mirv_tex = new ResourceLocation("hbm", "textures/models/projectiles/rocket_mirv.png");
   public static final ResourceLocation mini_nuke_tex = new ResourceLocation("hbm", "textures/models/projectiles/mini_nuke.png");
   public static final ResourceLocation mini_mirv_tex = new ResourceLocation("hbm", "textures/models/projectiles/mini_mirv.png");
   public static final ResourceLocation leadburster_tex = new ResourceLocation("hbm", "textures/models/projectiles/leadburster.png");
   public static final ResourceLocation casings_tex = new ResourceLocation("hbm", "textures/particle/casings.png");
   public static final ResourceLocation dornier_1_tex = new ResourceLocation("hbm", "textures/models/dornier_1.png");
   public static final ResourceLocation dornier_2_tex = new ResourceLocation("hbm", "textures/models/dornier_2.png");
   public static final ResourceLocation dornier_4_tex = new ResourceLocation("hbm", "textures/models/dornier_4.png");
   public static final ResourceLocation b29_0_tex = new ResourceLocation("hbm", "textures/models/b29_0.png");
   public static final ResourceLocation b29_1_tex = new ResourceLocation("hbm", "textures/models/b29_1.png");
   public static final ResourceLocation b29_2_tex = new ResourceLocation("hbm", "textures/models/b29_2.png");
   public static final ResourceLocation b29_3_tex = new ResourceLocation("hbm", "textures/models/b29_3.png");
   public static final ResourceLocation c130_0_tex = new ResourceLocation("hbm", "textures/models/weapons/c130_0.png");
   public static final ResourceLocation missileV2_HE_tex = new ResourceLocation("hbm", "textures/models/missile/missile_v2.png");
   public static final ResourceLocation missileV2_IN_tex = new ResourceLocation("hbm", "textures/models/missile/missile_v2_inc.png");
   public static final ResourceLocation missileV2_CL_tex = new ResourceLocation("hbm", "textures/models/missile/missile_v2_cl.png");
   public static final ResourceLocation missileV2_BU_tex = new ResourceLocation("hbm", "textures/models/missile/missile_v2_bu.png");
   public static final ResourceLocation missileV2_decoy_tex = new ResourceLocation("hbm", "textures/models/missile/missile_v2_decoy.png");
   public static final ResourceLocation missileAA_tex = new ResourceLocation("hbm", "textures/models/missile/missile_abm.png");
   public static final ResourceLocation missileStealth_tex = new ResourceLocation("hbm", "textures/models/missile/missile_stealth.png");
   public static final ResourceLocation missileStrong_HE_tex = new ResourceLocation("hbm", "textures/models/missile/missile_strong.png");
   public static final ResourceLocation missileStrong_EMP_tex = new ResourceLocation("hbm", "textures/models/missile/missile_strong_emp.png");
   public static final ResourceLocation missileStrong_IN_tex = new ResourceLocation("hbm", "textures/models/missile/missile_strong_inc.png");
   public static final ResourceLocation missileStrong_CL_tex = new ResourceLocation("hbm", "textures/models/missile/missile_strong_cl.png");
   public static final ResourceLocation missileStrong_BU_tex = new ResourceLocation("hbm", "textures/models/missile/missile_strong_bu.png");
   public static final ResourceLocation missileHuge_HE_tex = new ResourceLocation("hbm", "textures/models/missile/missile_huge.png");
   public static final ResourceLocation missileHuge_IN_tex = new ResourceLocation("hbm", "textures/models/missile/missile_huge_inc.png");
   public static final ResourceLocation missileHuge_CL_tex = new ResourceLocation("hbm", "textures/models/missile/missile_huge_cl.png");
   public static final ResourceLocation missileHuge_BU_tex = new ResourceLocation("hbm", "textures/models/missile/missile_huge_bu.png");
   public static final ResourceLocation missileNuclear_tex = new ResourceLocation("hbm", "textures/models/missile/missile_atlas_nuclear.png");
   public static final ResourceLocation missileThermo_tex = new ResourceLocation("hbm", "textures/models/missile/missile_atlas_thermo.png");
   public static final ResourceLocation missileVolcano_tex = new ResourceLocation("hbm", "textures/models/missile/missile_atlas_tectonic.png");
   public static final ResourceLocation missileDoomsday_tex = new ResourceLocation("hbm", "textures/models/missile/missile_atlas_doomsday.png");
   public static final ResourceLocation missileDoomsdayRusted_tex = new ResourceLocation("hbm", "textures/models/missile/missile_atlas_doomsday_weathered.png");
   public static final ResourceLocation missileMicroTaint_tex = new ResourceLocation("hbm", "textures/models/missile/missile_micro_taint.png");
   public static final ResourceLocation missileMicro_tex = new ResourceLocation("hbm", "textures/models/missile/missile_micro.png");
   public static final ResourceLocation missileMicroBHole_tex = new ResourceLocation("hbm", "textures/models/missile/missile_micro_bhole.png");
   public static final ResourceLocation missileMicroSchrab_tex = new ResourceLocation("hbm", "textures/models/missile/missile_micro_schrab.png");
   public static final ResourceLocation missileMicroEMP_tex = new ResourceLocation("hbm", "textures/models/missile/missile_micro_emp.png");
   public static final ResourceLocation missileMicroTest_tex = new ResourceLocation("hbm", "textures/models/missile/missile_test.png");
   public static final ResourceLocation missileShuttle_tex = new ResourceLocation("hbm", "textures/models/missile/missile_shuttle.png");
   public static final ResourceLocation minerRocket_tex = new ResourceLocation("hbm", "textures/models/minerRocket.png");
   public static final ResourceLocation dropship_tex = new ResourceLocation("hbm", "textures/entity/dropship.png");
   public static final ResourceLocation bobmazon_tex = new ResourceLocation("hbm", "textures/models/bobmazon.png");
   public static final ResourceLocation soyuz_engineblock = new ResourceLocation("hbm", "textures/models/soyuz/engineblock.png");
   public static final ResourceLocation soyuz_bottomstage = new ResourceLocation("hbm", "textures/models/soyuz/bottomstage.png");
   public static final ResourceLocation soyuz_topstage = new ResourceLocation("hbm", "textures/models/soyuz/topstage.png");
   public static final ResourceLocation soyuz_payload = new ResourceLocation("hbm", "textures/models/soyuz/payload.png");
   public static final ResourceLocation soyuz_payloadblocks = new ResourceLocation("hbm", "textures/models/soyuz/payloadblocks.png");
   public static final ResourceLocation soyuz_les = new ResourceLocation("hbm", "textures/models/soyuz/les.png");
   public static final ResourceLocation soyuz_lesthrusters = new ResourceLocation("hbm", "textures/models/soyuz/lesthrusters.png");
   public static final ResourceLocation soyuz_mainengines = new ResourceLocation("hbm", "textures/models/soyuz/mainengines.png");
   public static final ResourceLocation soyuz_sideengines = new ResourceLocation("hbm", "textures/models/soyuz/sideengines.png");
   public static final ResourceLocation soyuz_booster = new ResourceLocation("hbm", "textures/models/soyuz/booster.png");
   public static final ResourceLocation soyuz_boosterside = new ResourceLocation("hbm", "textures/models/soyuz/boosterside.png");
   public static final ResourceLocation soyuz_luna_engineblock = new ResourceLocation("hbm", "textures/models/soyuz_luna/engineblock.png");
   public static final ResourceLocation soyuz_luna_bottomstage = new ResourceLocation("hbm", "textures/models/soyuz_luna/bottomstage.png");
   public static final ResourceLocation soyuz_luna_topstage = new ResourceLocation("hbm", "textures/models/soyuz_luna/topstage.png");
   public static final ResourceLocation soyuz_luna_payload = new ResourceLocation("hbm", "textures/models/soyuz_luna/payload.png");
   public static final ResourceLocation soyuz_luna_payloadblocks = new ResourceLocation("hbm", "textures/models/soyuz_luna/payloadblocks.png");
   public static final ResourceLocation soyuz_luna_les = new ResourceLocation("hbm", "textures/models/soyuz_luna/les.png");
   public static final ResourceLocation soyuz_luna_lesthrusters = new ResourceLocation("hbm", "textures/models/soyuz_luna/lesthrusters.png");
   public static final ResourceLocation soyuz_luna_mainengines = new ResourceLocation("hbm", "textures/models/soyuz_luna/mainengines.png");
   public static final ResourceLocation soyuz_luna_sideengines = new ResourceLocation("hbm", "textures/models/soyuz_luna/sideengines.png");
   public static final ResourceLocation soyuz_luna_booster = new ResourceLocation("hbm", "textures/models/soyuz_luna/booster.png");
   public static final ResourceLocation soyuz_luna_boosterside = new ResourceLocation("hbm", "textures/models/soyuz_luna/boosterside.png");
   public static final ResourceLocation soyuz_authentic_engineblock = new ResourceLocation("hbm", "textures/models/soyuz_authentic/engineblock.png");
   public static final ResourceLocation soyuz_authentic_bottomstage = new ResourceLocation("hbm", "textures/models/soyuz_authentic/bottomstage.png");
   public static final ResourceLocation soyuz_authentic_topstage = new ResourceLocation("hbm", "textures/models/soyuz_authentic/topstage.png");
   public static final ResourceLocation soyuz_authentic_payload = new ResourceLocation("hbm", "textures/models/soyuz_authentic/payload.png");
   public static final ResourceLocation soyuz_authentic_payloadblocks = new ResourceLocation("hbm", "textures/models/soyuz_authentic/payloadblocks.png");
   public static final ResourceLocation soyuz_authentic_les = new ResourceLocation("hbm", "textures/models/soyuz_authentic/les.png");
   public static final ResourceLocation soyuz_authentic_lesthrusters = new ResourceLocation("hbm", "textures/models/soyuz_authentic/lesthrusters.png");
   public static final ResourceLocation soyuz_authentic_mainengines = new ResourceLocation("hbm", "textures/models/soyuz_authentic/mainengines.png");
   public static final ResourceLocation soyuz_authentic_sideengines = new ResourceLocation("hbm", "textures/models/soyuz_authentic/sideengines.png");
   public static final ResourceLocation soyuz_authentic_booster = new ResourceLocation("hbm", "textures/models/soyuz_authentic/booster.png");
   public static final ResourceLocation soyuz_authentic_boosterside = new ResourceLocation("hbm", "textures/models/soyuz_authentic/boosterside.png");
   public static final ResourceLocation soyuz_memento = new ResourceLocation("hbm", "textures/items/polaroid_memento.png");
   public static final ResourceLocation soyuz_lander_tex = new ResourceLocation("hbm", "textures/models/soyuz_capsule/soyuz_lander.png");
   public static final ResourceLocation soyuz_lander_rust_tex = new ResourceLocation("hbm", "textures/models/soyuz_capsule/soyuz_lander_rust.png");
   public static final ResourceLocation soyuz_chute_tex = new ResourceLocation("hbm", "textures/models/soyuz_capsule/soyuz_chute.png");
   public static final ResourceLocation supply_crate = new ResourceLocation("hbm", "textures/blocks/crate_can.png");
   public static final ResourceLocation soyuz_module_dome_tex = new ResourceLocation("hbm", "textures/models/soyuz_capsule/module_dome.png");
   public static final ResourceLocation soyuz_module_lander_tex = new ResourceLocation("hbm", "textures/models/soyuz_capsule/module_lander.png");
   public static final ResourceLocation soyuz_module_propulsion_tex = new ResourceLocation("hbm", "textures/models/soyuz_capsule/module_propulsion.png");
   public static final ResourceLocation soyuz_module_solar_tex = new ResourceLocation("hbm", "textures/models/soyuz_capsule/module_solar.png");
   public static final ResourceLocation soyuz_launcher_legs_tex = new ResourceLocation("hbm", "textures/models/soyuz_launcher/launcher_leg.png");
   public static final ResourceLocation soyuz_launcher_table_tex = new ResourceLocation("hbm", "textures/models/soyuz_launcher/launcher_table.png");
   public static final ResourceLocation soyuz_launcher_tower_base_tex = new ResourceLocation("hbm", "textures/models/soyuz_launcher/launcher_tower_base.png");
   public static final ResourceLocation soyuz_launcher_tower_tex = new ResourceLocation("hbm", "textures/models/soyuz_launcher/launcher_tower.png");
   public static final ResourceLocation soyuz_launcher_support_base_tex = new ResourceLocation(
      "hbm", "textures/models/soyuz_launcher/launcher_support_base.png"
   );
   public static final ResourceLocation soyuz_launcher_support_tex = new ResourceLocation("hbm", "textures/models/soyuz_launcher/launcher_support.png");
   public static final ResourceLocation launchpad_soyuz_tex = new ResourceLocation("hbm", "textures/models/machines/launchpad_soyuz.png");
   public static final ResourceLocation launchpad_lambda_tex = new ResourceLocation("hbm", "textures/models/machines/launchpad_lambda.png");
   public static final ResourceLocation lambda_rocket_tex = new ResourceLocation("hbm", "textures/models/lambda_rocket.png");
   public static final ResourceLocation missile_pad_tex = new ResourceLocation("hbm", "textures/models/launchpad/silo.png");
   public static final ResourceLocation missile_pad_rusted_tex = new ResourceLocation("hbm", "textures/models/launchpad/silo_rusted.png");
   public static final ResourceLocation missile_erector_tex = new ResourceLocation("hbm", "textures/models/launchpad/pad.png");
   public static final ResourceLocation missile_erector_micro_tex = new ResourceLocation("hbm", "textures/models/launchpad/erector_micro.png");
   public static final ResourceLocation missile_erector_v2_tex = new ResourceLocation("hbm", "textures/models/launchpad/erector_v2.png");
   public static final ResourceLocation missile_erector_strong_tex = new ResourceLocation("hbm", "textures/models/launchpad/erector_strong.png");
   public static final ResourceLocation missile_erector_huge_tex = new ResourceLocation("hbm", "textures/models/launchpad/erector_huge.png");
   public static final ResourceLocation missile_erector_atlas_tex = new ResourceLocation("hbm", "textures/models/launchpad/erector_atlas.png");
   public static final ResourceLocation missile_erector_abm_tex = new ResourceLocation("hbm", "textures/models/launchpad/erector_abm.png");
   public static final ResourceLocation missile_assembly_tex = new ResourceLocation("hbm", "textures/models/missile_assembly.png");
   public static final ResourceLocation strut_tex = new ResourceLocation("hbm", "textures/models/strut.png");
   public static final ResourceLocation compact_launcher_tex = new ResourceLocation("hbm", "textures/models/compact_launcher.png");
   public static final ResourceLocation launch_table_base_tex = new ResourceLocation("hbm", "textures/models/missile_parts/launch_table.png");
   public static final ResourceLocation launch_table_large_pad_tex = new ResourceLocation("hbm", "textures/models/missile_parts/launch_table_large_pad.png");
   public static final ResourceLocation launch_table_small_pad_tex = new ResourceLocation("hbm", "textures/models/missile_parts/launch_table_small_pad.png");
   public static final ResourceLocation launch_table_large_scaffold_base_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/launch_table_large_scaffold_base.png"
   );
   public static final ResourceLocation launch_table_large_scaffold_connector_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/launch_table_large_scaffold_connector.png"
   );
   public static final ResourceLocation launch_table_small_scaffold_base_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/launch_table_small_scaffold_base.png"
   );
   public static final ResourceLocation launch_table_small_scaffold_connector_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/launch_table_small_scaffold_connector.png"
   );
   public static final ResourceLocation mp_t_10_kerosene_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_10_kerosene.png");
   public static final ResourceLocation mp_t_10_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_10_solid.png");
   public static final ResourceLocation mp_t_10_xenon_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_10_xenon.png");
   public static final ResourceLocation mp_t_15_kerosene_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_15_kerosene.png");
   public static final ResourceLocation mp_t_15_kerosene_dual_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_15_kerosene_dual.png"
   );
   public static final ResourceLocation mp_t_15_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_15_solid.png");
   public static final ResourceLocation mp_t_15_solid_hexdecuple_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_15_solid_hexdecuple.png"
   );
   public static final ResourceLocation mp_t_15_hydrogen_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_15_hydrogen.png");
   public static final ResourceLocation mp_t_15_hydrogen_dual_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_15_hydrogen_dual.png"
   );
   public static final ResourceLocation mp_t_15_balefire_short_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_15_balefire_short.png"
   );
   public static final ResourceLocation mp_t_15_balefire_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_15_balefire.png");
   public static final ResourceLocation mp_t_15_balefire_large_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_15_balefire_large.png"
   );
   public static final ResourceLocation mp_t_15_balefire_large_rad_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_15_balefire_large_rad.png"
   );
   public static final ResourceLocation mp_t_20_kerosene_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_20_kerosene.png");
   public static final ResourceLocation mp_t_20_kerosene_dual_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_20_kerosene_dual.png"
   );
   public static final ResourceLocation mp_t_20_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_20_solid.png");
   public static final ResourceLocation mp_t_20_solid_multi_tex = new ResourceLocation("hbm", "textures/models/missile_parts/thrusters/mp_t_20_solid_multi.png");
   public static final ResourceLocation mp_t_20_solid_multier_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/thrusters/mp_t_20_solid_multier.png"
   );
   public static final ResourceLocation mp_s_10_flat_tex = new ResourceLocation("hbm", "textures/models/missile_parts/stability/mp_s_10_flat.png");
   public static final ResourceLocation mp_s_10_cruise_tex = new ResourceLocation("hbm", "textures/models/missile_parts/stability/mp_s_10_cruise.png");
   public static final ResourceLocation mp_s_10_space_tex = new ResourceLocation("hbm", "textures/models/missile_parts/stability/mp_s_10_space.png");
   public static final ResourceLocation mp_s_15_flat_tex = new ResourceLocation("hbm", "textures/models/missile_parts/stability/mp_s_15_flat.png");
   public static final ResourceLocation mp_s_15_thin_tex = new ResourceLocation("hbm", "textures/models/missile_parts/stability/mp_s_15_thin.png");
   public static final ResourceLocation mp_s_15_soyuz_tex = new ResourceLocation("hbm", "textures/models/missile_parts/stability/mp_s_15_soyuz.png");
   public static final ResourceLocation mp_f_10_kerosene_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene.png");
   public static final ResourceLocation mp_f_10_kerosene_camo_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene_camo.png"
   );
   public static final ResourceLocation mp_f_10_kerosene_desert_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene_desert.png"
   );
   public static final ResourceLocation mp_f_10_kerosene_sky_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene_sky.png"
   );
   public static final ResourceLocation mp_f_10_kerosene_flames_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene_flames.png"
   );
   public static final ResourceLocation mp_f_10_kerosene_insulation_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene_insulation.png"
   );
   public static final ResourceLocation mp_f_10_kerosene_sleek_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene_sleek.png"
   );
   public static final ResourceLocation mp_f_10_kerosene_metal_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_kerosene_metal.png"
   );
   public static final ResourceLocation mp_f_10_kerosene_taint_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_kerosene_taint.png"
   );
   public static final ResourceLocation mp_f_10_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_solid.png");
   public static final ResourceLocation mp_f_10_solid_flames_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_solid_flames.png"
   );
   public static final ResourceLocation mp_f_10_solid_insulation_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_solid_insulation.png"
   );
   public static final ResourceLocation mp_f_10_solid_sleek_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_solid_sleek.png");
   public static final ResourceLocation mp_f_10_solid_soviet_glory_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_solid_soviet_glory.png"
   );
   public static final ResourceLocation mp_f_10_solid_moonlit_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_solid_moonlit.png"
   );
   public static final ResourceLocation mp_f_10_solid_cathedral_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_solid_cathedral.png"
   );
   public static final ResourceLocation mp_f_10_solid_battery_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_solid_battery.png"
   );
   public static final ResourceLocation mp_f_10_solid_duracell_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_solid_duracell.png"
   );
   public static final ResourceLocation mp_f_10_xenon_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_xenon.png");
   public static final ResourceLocation mp_f_10_xenon_bhole_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_xenon_bhole.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_camo_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene_camo.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_desert_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene_desert.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_sky_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene_sky.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_flames_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene_flames.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_insulation_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene_insulation.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_sleek_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene_sleek.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_metal_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_kerosene_metal.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_dash_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_long_kerosene_dash.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_taint_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_long_kerosene_taint.png"
   );
   public static final ResourceLocation mp_f_10_long_kerosene_vap_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_long_kerosene_vap.png"
   );
   public static final ResourceLocation mp_f_10_long_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_solid.png");
   public static final ResourceLocation mp_f_10_long_solid_flames_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_solid_flames.png"
   );
   public static final ResourceLocation mp_f_10_long_solid_insulation_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_solid_insulation.png"
   );
   public static final ResourceLocation mp_f_10_long_solid_sleek_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_solid_sleek.png"
   );
   public static final ResourceLocation mp_f_10_long_solid_soviet_glory_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_10_long_solid_soviet_glory.png"
   );
   public static final ResourceLocation mp_f_10_long_solid_bullet_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_long_solid_bullet.png"
   );
   public static final ResourceLocation mp_f_10_long_solid_silvermoonlight_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_10_long_solid_silvermoonlight.png"
   );
   public static final ResourceLocation mp_f_10_15_kerosene_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_15_kerosene.png");
   public static final ResourceLocation mp_f_10_15_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_15_solid.png");
   public static final ResourceLocation mp_f_10_15_hydrogen_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_15_hydrogen.png");
   public static final ResourceLocation mp_f_10_15_balefire_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_10_15_balefire.png");
   public static final ResourceLocation mp_f_15_kerosene_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene.png");
   public static final ResourceLocation mp_f_15_kerosene_camo_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_camo.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_desert_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_desert.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_sky_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_sky.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_insulation_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_insulation.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_metal_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_metal.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_decorated_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_decorated.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_steampunk_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_steampunk.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_polite_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_polite.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_blackjack_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/base/mp_f_15_kerosene_blackjack.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_lambda_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_kerosene_lambda.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_minuteman_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_kerosene_minuteman.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_pip_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_kerosene_pip.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_taint_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_kerosene_taint.png"
   );
   public static final ResourceLocation mp_f_15_kerosene_yuck_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_kerosene_yuck.png"
   );
   public static final ResourceLocation mp_f_15_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid.png");
   public static final ResourceLocation mp_f_15_solid_insulation_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid_insulation.png"
   );
   public static final ResourceLocation mp_f_15_solid_desh_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid_desh.png");
   public static final ResourceLocation mp_f_15_solid_soviet_glory_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid_soviet_glory.png"
   );
   public static final ResourceLocation mp_f_15_solid_soviet_stank_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid_soviet_stank.png"
   );
   public static final ResourceLocation mp_f_15_solid_faust_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_solid_faust.png"
   );
   public static final ResourceLocation mp_f_15_solid_silvermoonlight_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_solid_silvermoonlight.png"
   );
   public static final ResourceLocation mp_f_15_solid_snowy_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_solid_snowy.png"
   );
   public static final ResourceLocation mp_f_15_solid_panorama_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid_panorama.png"
   );
   public static final ResourceLocation mp_f_15_solid_roses_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid_roses.png");
   public static final ResourceLocation mp_f_15_solid_mimi_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_solid_mimi.png");
   public static final ResourceLocation mp_f_15_hydrogen_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_hydrogen.png");
   public static final ResourceLocation mp_f_15_hydrogen_cathedral_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/contest/mp_f_15_hydrogen_cathedral.png"
   );
   public static final ResourceLocation mp_f_15_balefire_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_balefire.png");
   public static final ResourceLocation mp_f_15_20_kerosene_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_20_kerosene.png");
   public static final ResourceLocation mp_f_15_20_kerosene_magnusson_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/fuselages/mp_f_15_20_kerosene_magnusson.png"
   );
   public static final ResourceLocation mp_f_15_20_solid_tex = new ResourceLocation("hbm", "textures/models/missile_parts/fuselages/mp_f_15_20_solid.png");
   public static final ResourceLocation mp_w_10_he_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_10_he.png");
   public static final ResourceLocation mp_w_10_incendiary_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_10_incendiary.png");
   public static final ResourceLocation mp_w_10_buster_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_10_buster.png");
   public static final ResourceLocation mp_w_10_nuclear_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_10_nuclear.png");
   public static final ResourceLocation mp_w_10_nuclear_large_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/warheads/mp_w_10_nuclear_large.png"
   );
   public static final ResourceLocation mp_w_10_taint_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_10_taint.png");
   public static final ResourceLocation mp_w_10_cloud_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_10_cloud.png");
   public static final ResourceLocation mp_w_15_he_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_15_he.png");
   public static final ResourceLocation mp_w_15_incendiary_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_15_incendiary.png");
   public static final ResourceLocation mp_w_15_nuclear_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_15_nuclear.png");
   public static final ResourceLocation mp_w_15_nuclear_shark_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/warheads/mp_w_15_nuclear_shark.png"
   );
   public static final ResourceLocation mp_w_15_nuclear_mimi_tex = new ResourceLocation(
      "hbm", "textures/models/missile_parts/warheads/mp_w_15_nuclear_mimi.png"
   );
   public static final ResourceLocation mp_w_15_n2_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_15_n2.png");
   public static final ResourceLocation mp_w_15_balefire_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_15_balefire.png");
   public static final ResourceLocation mp_w_15_turbine_tex = new ResourceLocation("hbm", "textures/models/missile_parts/warheads/mp_w_15_turbine.png");
   public static final ResourceLocation cart_metal = new ResourceLocation("hbm", "textures/entity/cart_metal.png");
   public static final ResourceLocation cart_blank = new ResourceLocation("hbm", "textures/entity/cart_metal_naked.png");
   public static final ResourceLocation cart_wood = new ResourceLocation("hbm", "textures/entity/cart_wood.png");
   public static final ResourceLocation cart_destroyer_tex = new ResourceLocation("hbm", "textures/entity/cart_destroyer.png");
   public static final ResourceLocation cart_powder_tex = new ResourceLocation("hbm", "textures/blocks/block_gunpowder.png");
   public static final ResourceLocation cart_semtex_side = new ResourceLocation("hbm", "textures/blocks/semtex_side.png");
   public static final ResourceLocation cart_semtex_top = new ResourceLocation("hbm", "textures/blocks/semtex_bottom.png");
   public static final ResourceLocation train_tram = new ResourceLocation("hbm", "textures/models/trains/tram.png");
   public static final ResourceLocation tram_trailer = new ResourceLocation("hbm", "textures/models/trains/tram_trailer.png");
   public static final ResourceLocation delivery_drone_tex = new ResourceLocation("hbm", "textures/models/machines/drone.png");
   public static final ResourceLocation delivery_drone_express_tex = new ResourceLocation("hbm", "textures/models/machines/drone_express.png");
   public static final ResourceLocation delivery_drone_request_tex = new ResourceLocation("hbm", "textures/models/machines/drone_request.png");
   public static final HFRWavefrontObject scaffold = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/scaffold.obj")).noSmooth();
   public static final HFRWavefrontObject taperecorder = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/taperecorder.obj")).noSmooth();
   public static final HFRWavefrontObject beam = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/beam.obj")).noSmooth();
   public static final HFRWavefrontObject barrel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/barrel.obj")).noSmooth();
   public static final HFRWavefrontObject pole = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/pole.obj")).noSmooth();
   public static final HFRWavefrontObject barbed_wire = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/barbed_wire.obj")).noSmooth();
   public static final HFRWavefrontObject spikes = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/spikes.obj")).noSmooth();
   public static final HFRWavefrontObject antenna_top = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/antenna_top.obj")).noSmooth();
   public static final HFRWavefrontObject conservecrate = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/conservecrate.obj")).noSmooth();
   public static final HFRWavefrontObject pipe = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/pipe.obj")).noSmooth();
   public static final HFRWavefrontObject pipe_rim = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/pipe_rim.obj")).noSmooth();
   public static final HFRWavefrontObject pipe_quad = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/pipe_quad.obj")).noSmooth();
   public static final HFRWavefrontObject pipe_frame = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/pipe_frame.obj")).noSmooth();
   public static final HFRWavefrontObject rtty = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rtty.obj")).noSmooth();
   public static final HFRWavefrontObject crt = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/crt.obj")).noSmooth();
   public static final HFRWavefrontObject toaster = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/toaster.obj")).noSmooth();
   public static final IModelCustom deco_computer = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/puter.obj")).noSmooth();
   public static final HFRWavefrontObject rbmk_element = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/rbmk_element.obj"), true).noSmooth();
   public static final HFRWavefrontObject rbmk_element_rods = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/rbmk_element_rods.obj"))
      .noSmooth();
   public static final HFRWavefrontObjectVBO rbmk_element_rods_vbo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/rbmk_element_rods.obj"))
      .noSmooth()
      .asVBO();
   public static final HFRWavefrontObject rbmk_rods = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/rbmk_rods.obj")).noSmooth();
   public static final HFRWavefrontObjectVBO rbmk_rods_vbo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/rbmk_rods.obj"))
      .noSmooth()
      .asVBO();
   public static final HFRWavefrontObjectVBO rbmk_crane_console = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/crane_console.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_crane = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/crane.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_autoloader = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/autoloader.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_console = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/rbmk_console.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_button = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/button.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_gauge = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/gauge.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_numitron = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/numitron.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_lever = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/lever.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_indicator = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/indicator.obj")).asVBO();
   public static final HFRWavefrontObjectVBO rbmk_terminal = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/terminal.obj")).asVBO();
   public static final HFRWavefrontObject rbmk_debris = new HFRWavefrontObject(new ResourceLocation("hbm", "models/rbmk/debris.obj")).noSmooth();
   public static final ResourceLocation rbmk_crane_console_tex = new ResourceLocation("hbm", "textures/models/machines/crane_console.png");
   public static final ResourceLocation rbmk_crane_tex = new ResourceLocation("hbm", "textures/models/machines/rbmk_crane.png");
   public static final ResourceLocation rbmk_autoloader_tex = new ResourceLocation("hbm", "textures/models/machines/rbmk_autoloader.png");
   public static final ResourceLocation rbmk_console_tex = new ResourceLocation("hbm", "textures/models/machines/rbmk_control.png");
   public static final ResourceLocation rbmk_keypad_tex = new ResourceLocation("hbm", "textures/models/network/keypad.png");
   public static final ResourceLocation rbmk_gauge_tex = new ResourceLocation("hbm", "textures/models/network/gauge.png");
   public static final ResourceLocation rbmk_numitron_tex = new ResourceLocation("hbm", "textures/models/network/numitron.png");
   public static final ResourceLocation rbmk_numitron_lights_tex = new ResourceLocation("hbm", "textures/models/network/numitron_lights.png");
   public static final ResourceLocation rbmk_lever_tex = new ResourceLocation("hbm", "textures/models/network/lever.png");
   public static final ResourceLocation rbmk_indicator_tex = new ResourceLocation("hbm", "textures/models/network/indicator.png");
   public static final ResourceLocation rbmk_terminal_tex = new ResourceLocation("hbm", "textures/models/network/terminal.png");
   public static final HFRWavefrontObject hev_battery = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/battery.obj")).noSmooth();
   public static final HFRWavefrontObject anvil = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/anvil.obj")).noSmooth();
   public static final HFRWavefrontObject crystal_power = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/crystals_power.obj")).noSmooth();
   public static final HFRWavefrontObject crystal_energy = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/crystals_energy.obj")).noSmooth();
   public static final HFRWavefrontObject crystal_robust = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/crystals_robust.obj")).noSmooth();
   public static final HFRWavefrontObject crystal_trixite = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/crystals_trixite.obj"))
      .noSmooth();
   public static final HFRWavefrontObject cable_neo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/cable_neo.obj")).noSmooth();
   public static final HFRWavefrontObject pipe_neo = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/pipe_neo.obj"));
   public static final HFRWavefrontObject difurnace_extension = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/difurnace_extension.obj"))
      .noSmooth();
   public static final HFRWavefrontObject splitter = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/splitter.obj")).noSmooth();
   public static final HFRWavefrontObject crane_buffer = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/crane_buffer.obj")).noSmooth();
   public static final HFRWavefrontObject rail_narrow_straight = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rail_narrow.obj"))
      .noSmooth();
   public static final HFRWavefrontObject rail_narrow_curve = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rail_narrow_bend.obj"))
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_straight = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rail_standard.obj"))
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_straight_short = new HFRWavefrontObject(
         new ResourceLocation("hbm", "models/blocks/rail_standard_short.obj")
      )
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_curve = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rail_standard_bend.obj"))
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_curve_wide7 = new HFRWavefrontObject(
         new ResourceLocation("hbm", "models/blocks/rail_standard_bend_wide.obj")
      )
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_curve_wide9 = new HFRWavefrontObject(
         new ResourceLocation("hbm", "models/blocks/rail_standard_bend_wide9.obj")
      )
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_ramp = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rail_standard_ramp.obj"))
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_buffer = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rail_standard_buffer.obj"))
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_switch = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/rail_standard_switch.obj"))
      .noSmooth();
   public static final HFRWavefrontObject rail_standard_switch_flipped = new HFRWavefrontObject(
         new ResourceLocation("hbm", "models/blocks/rail_standard_switch_flipped.obj")
      )
      .noSmooth();
   public static final HFRWavefrontObject capacitor = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/capacitor.obj")).noSmooth();
   public static final HFRWavefrontObject funnel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/funnel.obj")).noSmooth();
   public static final IModelCustom charge_dynamite = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/charge_dynamite.obj")).noSmooth();
   public static final IModelCustom charge_c4 = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/charge_c4.obj")).noSmooth();
   public static final IModelCustom deb_blank = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/projectiles/deb_blank.obj"));
   public static final IModelCustom deb_element = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/projectiles/deb_element.obj"));
   public static final IModelCustom deb_fuel = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/projectiles/deb_fuel.obj"));
   public static final IModelCustom deb_rod = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/projectiles/deb_rod.obj"));
   public static final IModelCustom deb_lid = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/projectiles/deb_lid.obj"));
   public static final IModelCustom deb_graphite = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/projectiles/deb_graphite.obj"));
   public static final IModelCustom deb_zirnox_blank = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/zirnox/deb_blank.obj"));
   public static final IModelCustom deb_zirnox_concrete = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/zirnox/deb_concrete.obj"));
   public static final IModelCustom deb_zirnox_element = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/zirnox/deb_element.obj"));
   public static final IModelCustom deb_zirnox_exchanger = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/zirnox/deb_exchanger.obj"));
   public static final IModelCustom deb_zirnox_shrapnel = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/zirnox/deb_shrapnel.obj"));
}
