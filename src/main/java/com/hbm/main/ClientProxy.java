package com.hbm.main;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBobble;
import com.hbm.blocks.generic.BlockEmitter;
import com.hbm.blocks.generic.BlockLoot;
import com.hbm.blocks.generic.BlockPedestal;
import com.hbm.blocks.generic.BlockPlushie;
import com.hbm.blocks.generic.BlockSkeletonHolder;
import com.hbm.blocks.generic.BlockSnowglobe;
import com.hbm.blocks.generic.BlockWandStructure;
import com.hbm.blocks.machine.BlockVendingMachine;
import com.hbm.blocks.machine.Floodlight;
import com.hbm.blocks.machine.MachineFan;
import com.hbm.blocks.machine.PistonInserter;
import com.hbm.blocks.machine.WatzPump;
import com.hbm.blocks.network.BlockNetworkSeparator;
import com.hbm.blocks.network.FlowControlPump;
import com.hbm.blocks.network.FluidPump;
import com.hbm.config.GeneralConfig;
import com.hbm.entity.cart.EntityMinecartCrate;
import com.hbm.entity.cart.EntityMinecartNTM;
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
import com.hbm.entity.item.EntityBoatRubber;
import com.hbm.entity.item.EntityDeliveryDrone;
import com.hbm.entity.item.EntityFallingBlockNT;
import com.hbm.entity.item.EntityFireworks;
import com.hbm.entity.item.EntityMinecartTest;
import com.hbm.entity.item.EntityMovingItem;
import com.hbm.entity.item.EntityMovingPackage;
import com.hbm.entity.item.EntityParachuteCrate;
import com.hbm.entity.item.EntityRequestDrone;
import com.hbm.entity.item.EntityTNTPrimedBase;
import com.hbm.entity.logic.EntityBomber;
import com.hbm.entity.logic.EntityC130;
import com.hbm.entity.logic.EntityDeathBlast;
import com.hbm.entity.logic.EntityEMP;
import com.hbm.entity.logic.EntityOrbitalLaser;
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
import com.hbm.entity.mob.glyphid.EntityGlyphidNuclear;
import com.hbm.entity.mob.glyphid.EntityGlyphidScout;
import com.hbm.entity.mob.siege.EntitySiegeCraft;
import com.hbm.entity.mob.siege.EntitySiegeTunneler;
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
import com.hbm.handler.CasingEjector;
import com.hbm.handler.HbmKeybinds;
import com.hbm.handler.ImpactWorldHandler;
import com.hbm.handler.imc.IMCHandlerNHNEI;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.GunFactoryClient;
import com.hbm.particle.ParticleAmatFlash;
import com.hbm.particle.ParticleContrail;
import com.hbm.particle.ParticleCoolingTower;
import com.hbm.particle.ParticleDeadLeaf;
import com.hbm.particle.ParticleDebug;
import com.hbm.particle.ParticleDebugLine;
import com.hbm.particle.ParticleDigammaSmoke;
import com.hbm.particle.ParticleExSmoke;
import com.hbm.particle.ParticleFoam;
import com.hbm.particle.ParticleFoundry;
import com.hbm.particle.ParticleGasFlame;
import com.hbm.particle.ParticleGiblet;
import com.hbm.particle.ParticleHadron;
import com.hbm.particle.ParticleHaze;
import com.hbm.particle.ParticleLetter;
import com.hbm.particle.ParticleMukeCloud;
import com.hbm.particle.ParticleMukeCloudBF;
import com.hbm.particle.ParticleMukeFlash;
import com.hbm.particle.ParticleMukeWave;
import com.hbm.particle.ParticlePlasmaBlast;
import com.hbm.particle.ParticleRBMKFlame;
import com.hbm.particle.ParticleRBMKMush;
import com.hbm.particle.ParticleRBMKSteam;
import com.hbm.particle.ParticleRadiationFog;
import com.hbm.particle.ParticleRift;
import com.hbm.particle.ParticleRocketFlame;
import com.hbm.particle.ParticleSmokePlume;
import com.hbm.particle.ParticleSpark;
import com.hbm.particle.ParticleSplash;
import com.hbm.particle.ParticleText;
import com.hbm.particle.SpentCasing;
import com.hbm.particle.helper.ParticleCreators;
import com.hbm.particle.psys.engine.EventHandlerParticleEngine;
import com.hbm.qmaw.QMAWLoader;
import com.hbm.render.block.RenderAntennaTop;
import com.hbm.render.block.RenderAnvil;
import com.hbm.render.block.RenderBarbedWire;
import com.hbm.render.block.RenderBarrel;
import com.hbm.render.block.RenderBattery;
import com.hbm.render.block.RenderBlockCT;
import com.hbm.render.block.RenderBlockDecoModel;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.render.block.RenderBlockRotated;
import com.hbm.render.block.RenderBlockSideRotation;
import com.hbm.render.block.RenderBlockWand;
import com.hbm.render.block.RenderBoxDuct;
import com.hbm.render.block.RenderCRT;
import com.hbm.render.block.RenderCable;
import com.hbm.render.block.RenderCableClassic;
import com.hbm.render.block.RenderCapacitor;
import com.hbm.render.block.RenderChain;
import com.hbm.render.block.RenderConserve;
import com.hbm.render.block.RenderConveyor;
import com.hbm.render.block.RenderConveyorChute;
import com.hbm.render.block.RenderConveyorLift;
import com.hbm.render.block.RenderDetCord;
import com.hbm.render.block.RenderDiFurnaceExtension;
import com.hbm.render.block.RenderDiode;
import com.hbm.render.block.RenderFence;
import com.hbm.render.block.RenderFoundryBasin;
import com.hbm.render.block.RenderFoundryChannel;
import com.hbm.render.block.RenderFoundryMold;
import com.hbm.render.block.RenderFoundryOutlet;
import com.hbm.render.block.RenderFoundryTank;
import com.hbm.render.block.RenderGrate;
import com.hbm.render.block.RenderHangingVine;
import com.hbm.render.block.RenderISBRHUniversal;
import com.hbm.render.block.RenderLight;
import com.hbm.render.block.RenderMirror;
import com.hbm.render.block.RenderPartitioner;
import com.hbm.render.block.RenderPedestal;
import com.hbm.render.block.RenderPipe;
import com.hbm.render.block.RenderPneumoTube;
import com.hbm.render.block.RenderPribris;
import com.hbm.render.block.RenderRBMKControl;
import com.hbm.render.block.RenderRBMKReflector;
import com.hbm.render.block.RenderRBMKRod;
import com.hbm.render.block.RenderRTGBlock;
import com.hbm.render.block.RenderRTTY;
import com.hbm.render.block.RenderRail;
import com.hbm.render.block.RenderReeds;
import com.hbm.render.block.RenderScaffoldBlock;
import com.hbm.render.block.RenderSpikeBlock;
import com.hbm.render.block.RenderSplitter;
import com.hbm.render.block.RenderSteelBeam;
import com.hbm.render.block.RenderSteelCorner;
import com.hbm.render.block.RenderSteelWall;
import com.hbm.render.block.RenderTapeBlock;
import com.hbm.render.block.RenderTestPipe;
import com.hbm.render.block.RenderToaster;
import com.hbm.render.entity.RenderEmpty;
import com.hbm.render.entity.effect.FogRenderer;
import com.hbm.render.entity.effect.MultiCloudRenderer;
import com.hbm.render.entity.effect.RenderBlackHole;
import com.hbm.render.entity.effect.RenderCloudFleija;
import com.hbm.render.entity.effect.RenderCloudRainbow;
import com.hbm.render.entity.effect.RenderCloudSolinium;
import com.hbm.render.entity.effect.RenderCloudTom;
import com.hbm.render.entity.effect.RenderDeathBlast;
import com.hbm.render.entity.effect.RenderEMPBlast;
import com.hbm.render.entity.effect.RenderFallout;
import com.hbm.render.entity.effect.RenderMist;
import com.hbm.render.entity.effect.RenderOrbitalLaser;
import com.hbm.render.entity.effect.RenderQuasar;
import com.hbm.render.entity.effect.RenderSpear;
import com.hbm.render.entity.effect.RenderTorex;
import com.hbm.render.entity.item.RenderBoatRubber;
import com.hbm.render.entity.item.RenderBomber;
import com.hbm.render.entity.item.RenderC130;
import com.hbm.render.entity.item.RenderDeliveryDrone;
import com.hbm.render.entity.item.RenderFallingBlockNT;
import com.hbm.render.entity.item.RenderMinecartTest;
import com.hbm.render.entity.item.RenderMovingItem;
import com.hbm.render.entity.item.RenderMovingPackage;
import com.hbm.render.entity.item.RenderNeoCart;
import com.hbm.render.entity.item.RenderParachuteCrate;
import com.hbm.render.entity.item.RenderTNTPrimedBase;
import com.hbm.render.entity.item.RenderTrainCargoTram;
import com.hbm.render.entity.item.RenderTrainCargoTramTrailer;
import com.hbm.render.entity.mob.RenderBlockSpider;
import com.hbm.render.entity.mob.RenderCreeperUniversal;
import com.hbm.render.entity.mob.RenderCyberCrab;
import com.hbm.render.entity.mob.RenderDrone;
import com.hbm.render.entity.mob.RenderDuck;
import com.hbm.render.entity.mob.RenderDummy;
import com.hbm.render.entity.mob.RenderFBI;
import com.hbm.render.entity.mob.RenderGhost;
import com.hbm.render.entity.mob.RenderGlyphid;
import com.hbm.render.entity.mob.RenderGlyphidNuclear;
import com.hbm.render.entity.mob.RenderHunterChopper;
import com.hbm.render.entity.mob.RenderMaggot;
import com.hbm.render.entity.mob.RenderMaskMan;
import com.hbm.render.entity.mob.RenderPigeon;
import com.hbm.render.entity.mob.RenderPlasticBag;
import com.hbm.render.entity.mob.RenderQuacc;
import com.hbm.render.entity.mob.RenderRADBeast;
import com.hbm.render.entity.mob.RenderSiegeCraft;
import com.hbm.render.entity.mob.RenderSiegeTunneler;
import com.hbm.render.entity.mob.RenderTaintCrab;
import com.hbm.render.entity.mob.RenderTeslaCrab;
import com.hbm.render.entity.mob.RenderUFO;
import com.hbm.render.entity.mob.RenderUndeadSoldier;
import com.hbm.render.entity.mob.RenderWormBody;
import com.hbm.render.entity.mob.RenderWormHead;
import com.hbm.render.entity.projectile.RenderArtilleryRocket;
import com.hbm.render.entity.projectile.RenderArtilleryShell;
import com.hbm.render.entity.projectile.RenderBeam;
import com.hbm.render.entity.projectile.RenderBeam5;
import com.hbm.render.entity.projectile.RenderBombletTheta;
import com.hbm.render.entity.projectile.RenderBoxcar;
import com.hbm.render.entity.projectile.RenderBullet;
import com.hbm.render.entity.projectile.RenderBulletMK4;
import com.hbm.render.entity.projectile.RenderChemical;
import com.hbm.render.entity.projectile.RenderChopperMine;
import com.hbm.render.entity.projectile.RenderCog;
import com.hbm.render.entity.projectile.RenderCoin;
import com.hbm.render.entity.projectile.RenderFOEQ;
import com.hbm.render.entity.projectile.RenderFallingNuke;
import com.hbm.render.entity.projectile.RenderGenericGrenade;
import com.hbm.render.entity.projectile.RenderGrenadeUniversal;
import com.hbm.render.entity.projectile.RenderMeteor;
import com.hbm.render.entity.projectile.RenderRBMKDebris;
import com.hbm.render.entity.projectile.RenderRocket;
import com.hbm.render.entity.projectile.RenderRubble;
import com.hbm.render.entity.projectile.RenderSawblade;
import com.hbm.render.entity.projectile.RenderShrapnel;
import com.hbm.render.entity.projectile.RenderSiegeLaser;
import com.hbm.render.entity.projectile.RenderTom;
import com.hbm.render.entity.projectile.RenderZirnoxDebris;
import com.hbm.render.entity.rocket.RenderDropship;
import com.hbm.render.entity.rocket.RenderLambdaRocket;
import com.hbm.render.entity.rocket.RenderMinerRocket;
import com.hbm.render.entity.rocket.RenderMissileCustom;
import com.hbm.render.entity.rocket.RenderMissileGeneric;
import com.hbm.render.entity.rocket.RenderMissileHuge;
import com.hbm.render.entity.rocket.RenderMissileNuclear;
import com.hbm.render.entity.rocket.RenderMissileShuttle;
import com.hbm.render.entity.rocket.RenderMissileStrong;
import com.hbm.render.entity.rocket.RenderMissileTaint;
import com.hbm.render.entity.rocket.RenderSoyuz;
import com.hbm.render.entity.rocket.RenderSoyuzCapsule;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.item.ItemRenderBatteryPack;
import com.hbm.render.item.ItemRenderBoltgun;
import com.hbm.render.item.ItemRenderDetonatorLaser;
import com.hbm.render.item.ItemRenderGrenade;
import com.hbm.render.item.ItemRenderLibrary;
import com.hbm.render.item.ItemRenderMissile;
import com.hbm.render.item.ItemRenderMissileGeneric;
import com.hbm.render.item.ItemRenderMissilePart;
import com.hbm.render.item.ItemRenderTransformer;
import com.hbm.render.item.ItemRendererHot;
import com.hbm.render.item.ItemRendererMeteorSword;
import com.hbm.render.item.block.ItemRenderBlock;
import com.hbm.render.item.block.ItemRenderDecoBlock;
import com.hbm.render.item.weapon.ItemRenderBigSword;
import com.hbm.render.item.weapon.ItemRenderChainsaw;
import com.hbm.render.item.weapon.ItemRenderCrucible;
import com.hbm.render.item.weapon.ItemRenderFireExt;
import com.hbm.render.item.weapon.ItemRenderGavel;
import com.hbm.render.item.weapon.ItemRenderGunAnim;
import com.hbm.render.item.weapon.ItemRenderRedstoneSword;
import com.hbm.render.item.weapon.ItemRenderShim;
import com.hbm.render.loader.HFRModelReloader;
import com.hbm.render.loader.HmfModelLoader;
import com.hbm.render.model.ModelPigeon;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.render.tileentity.RenderAUTOCAL;
import com.hbm.render.tileentity.RenderAmmoPress;
import com.hbm.render.tileentity.RenderAnnihilator;
import com.hbm.render.tileentity.RenderArcFurnace;
import com.hbm.render.tileentity.RenderArcWelder;
import com.hbm.render.tileentity.RenderAshpit;
import com.hbm.render.tileentity.RenderAssemblyFactory;
import com.hbm.render.tileentity.RenderAssemblyMachine;
import com.hbm.render.tileentity.RenderAutosaw;
import com.hbm.render.tileentity.RenderBAT9000;
import com.hbm.render.tileentity.RenderBatteryREDD;
import com.hbm.render.tileentity.RenderBatterySocket;
import com.hbm.render.tileentity.RenderBigAssTank;
import com.hbm.render.tileentity.RenderBigTurbine;
import com.hbm.render.tileentity.RenderBlastDoor;
import com.hbm.render.tileentity.RenderBlastFurnace;
import com.hbm.render.tileentity.RenderBobble;
import com.hbm.render.tileentity.RenderBoiler;
import com.hbm.render.tileentity.RenderBombMulti;
import com.hbm.render.tileentity.RenderBreeder;
import com.hbm.render.tileentity.RenderCapsule;
import com.hbm.render.tileentity.RenderCargoElevator;
import com.hbm.render.tileentity.RenderCatalyticCracker;
import com.hbm.render.tileentity.RenderCatalyticReformer;
import com.hbm.render.tileentity.RenderCentrifuge;
import com.hbm.render.tileentity.RenderCharger;
import com.hbm.render.tileentity.RenderChemicalFactory;
import com.hbm.render.tileentity.RenderChemicalPlant;
import com.hbm.render.tileentity.RenderChimneyBrick;
import com.hbm.render.tileentity.RenderChimneyIndustrial;
import com.hbm.render.tileentity.RenderChungus;
import com.hbm.render.tileentity.RenderCoker;
import com.hbm.render.tileentity.RenderCombustionEngine;
import com.hbm.render.tileentity.RenderCompactLauncher;
import com.hbm.render.tileentity.RenderCompressor;
import com.hbm.render.tileentity.RenderCompressorCompact;
import com.hbm.render.tileentity.RenderCondenser;
import com.hbm.render.tileentity.RenderConnector;
import com.hbm.render.tileentity.RenderConnectorSuper;
import com.hbm.render.tileentity.RenderConveyorPress;
import com.hbm.render.tileentity.RenderCore;
import com.hbm.render.tileentity.RenderCoreComponent;
import com.hbm.render.tileentity.RenderCraneConsole;
import com.hbm.render.tileentity.RenderCrashedBomb;
import com.hbm.render.tileentity.RenderCrucible;
import com.hbm.render.tileentity.RenderCrystallizer;
import com.hbm.render.tileentity.RenderCustomMachine;
import com.hbm.render.tileentity.RenderCyclotron;
import com.hbm.render.tileentity.RenderDecoBlock;
import com.hbm.render.tileentity.RenderDecoBlockAlt;
import com.hbm.render.tileentity.RenderDemonLamp;
import com.hbm.render.tileentity.RenderDerrick;
import com.hbm.render.tileentity.RenderDeuteriumTower;
import com.hbm.render.tileentity.RenderDieselGen;
import com.hbm.render.tileentity.RenderDoorGeneric;
import com.hbm.render.tileentity.RenderDrain;
import com.hbm.render.tileentity.RenderEPress;
import com.hbm.render.tileentity.RenderElectricHeater;
import com.hbm.render.tileentity.RenderElectrolyser;
import com.hbm.render.tileentity.RenderEmitter;
import com.hbm.render.tileentity.RenderExcavator;
import com.hbm.render.tileentity.RenderExplosiveCharge;
import com.hbm.render.tileentity.RenderExposureChamber;
import com.hbm.render.tileentity.RenderFEL;
import com.hbm.render.tileentity.RenderFan;
import com.hbm.render.tileentity.RenderFileCabinet;
import com.hbm.render.tileentity.RenderFirebox;
import com.hbm.render.tileentity.RenderFloodlight;
import com.hbm.render.tileentity.RenderFlowControlPump;
import com.hbm.render.tileentity.RenderFluidBarrel;
import com.hbm.render.tileentity.RenderFluidPump;
import com.hbm.render.tileentity.RenderFluidTank;
import com.hbm.render.tileentity.RenderForceField;
import com.hbm.render.tileentity.RenderFoundry;
import com.hbm.render.tileentity.RenderFrackingTower;
import com.hbm.render.tileentity.RenderFractionTower;
import com.hbm.render.tileentity.RenderFurnaceCombination;
import com.hbm.render.tileentity.RenderFurnaceIron;
import com.hbm.render.tileentity.RenderFurnaceSteel;
import com.hbm.render.tileentity.RenderFusionBoiler;
import com.hbm.render.tileentity.RenderFusionBreeder;
import com.hbm.render.tileentity.RenderFusionCollector;
import com.hbm.render.tileentity.RenderFusionCoupler;
import com.hbm.render.tileentity.RenderFusionKlystron;
import com.hbm.render.tileentity.RenderFusionKlystronCreative;
import com.hbm.render.tileentity.RenderFusionMHDT;
import com.hbm.render.tileentity.RenderFusionPlasmaForge;
import com.hbm.render.tileentity.RenderFusionTorus;
import com.hbm.render.tileentity.RenderFusionTorusMultiblock;
import com.hbm.render.tileentity.RenderGasFlare;
import com.hbm.render.tileentity.RenderGeiger;
import com.hbm.render.tileentity.RenderHeaterHeatex;
import com.hbm.render.tileentity.RenderHeatingOven;
import com.hbm.render.tileentity.RenderHephaestus;
import com.hbm.render.tileentity.RenderHydrotreater;
import com.hbm.render.tileentity.RenderICF;
import com.hbm.render.tileentity.RenderICFController;
import com.hbm.render.tileentity.RenderICFMultiblock;
import com.hbm.render.tileentity.RenderIGenerator;
import com.hbm.render.tileentity.RenderIndustrialBoiler;
import com.hbm.render.tileentity.RenderIndustrialTurbine;
import com.hbm.render.tileentity.RenderIntake;
import com.hbm.render.tileentity.RenderLPW2;
import com.hbm.render.tileentity.RenderLandmine;
import com.hbm.render.tileentity.RenderLantern;
import com.hbm.render.tileentity.RenderLanternBehemoth;
import com.hbm.render.tileentity.RenderLargeTower;
import com.hbm.render.tileentity.RenderLaserMiner;
import com.hbm.render.tileentity.RenderLaunchPad;
import com.hbm.render.tileentity.RenderLaunchPadLarge;
import com.hbm.render.tileentity.RenderLaunchPadRusted;
import com.hbm.render.tileentity.RenderLaunchTable;
import com.hbm.render.tileentity.RenderLaunchpadLambda;
import com.hbm.render.tileentity.RenderLaunchpadSoyuz;
import com.hbm.render.tileentity.RenderLiquefactor;
import com.hbm.render.tileentity.RenderLoot;
import com.hbm.render.tileentity.RenderMachineForceField;
import com.hbm.render.tileentity.RenderMassStorage;
import com.hbm.render.tileentity.RenderMicrowave;
import com.hbm.render.tileentity.RenderMissileAssembly;
import com.hbm.render.tileentity.RenderMixer;
import com.hbm.render.tileentity.RenderMultiblock;
import com.hbm.render.tileentity.RenderNetworkSeparator;
import com.hbm.render.tileentity.RenderNukeBoy;
import com.hbm.render.tileentity.RenderNukeCustom;
import com.hbm.render.tileentity.RenderNukeFleija;
import com.hbm.render.tileentity.RenderNukeFstbmb;
import com.hbm.render.tileentity.RenderNukeGadget;
import com.hbm.render.tileentity.RenderNukeMan;
import com.hbm.render.tileentity.RenderNukeMike;
import com.hbm.render.tileentity.RenderNukeN2;
import com.hbm.render.tileentity.RenderNukePrototype;
import com.hbm.render.tileentity.RenderNukeSolinium;
import com.hbm.render.tileentity.RenderNukeTsar;
import com.hbm.render.tileentity.RenderOilburner;
import com.hbm.render.tileentity.RenderOrbus;
import com.hbm.render.tileentity.RenderOreSlopper;
import com.hbm.render.tileentity.RenderPABeamline;
import com.hbm.render.tileentity.RenderPADetector;
import com.hbm.render.tileentity.RenderPADipole;
import com.hbm.render.tileentity.RenderPAQuadrupole;
import com.hbm.render.tileentity.RenderPARFC;
import com.hbm.render.tileentity.RenderPASource;
import com.hbm.render.tileentity.RenderPUREX;
import com.hbm.render.tileentity.RenderPedestalTile;
import com.hbm.render.tileentity.RenderPileControl;
import com.hbm.render.tileentity.RenderPileLoader;
import com.hbm.render.tileentity.RenderPileVent;
import com.hbm.render.tileentity.RenderPipeAnchor;
import com.hbm.render.tileentity.RenderPistonInserter;
import com.hbm.render.tileentity.RenderPlushie;
import com.hbm.render.tileentity.RenderPoleSatelliteReceiver;
import com.hbm.render.tileentity.RenderPrecAss;
import com.hbm.render.tileentity.RenderPress;
import com.hbm.render.tileentity.RenderPuF6Tank;
import com.hbm.render.tileentity.RenderPump;
import com.hbm.render.tileentity.RenderPumpjack;
import com.hbm.render.tileentity.RenderPylon;
import com.hbm.render.tileentity.RenderPylonLarge;
import com.hbm.render.tileentity.RenderPylonMedium;
import com.hbm.render.tileentity.RenderPyroOven;
import com.hbm.render.tileentity.RenderRBMKAutoloader;
import com.hbm.render.tileentity.RenderRBMKConsole;
import com.hbm.render.tileentity.RenderRBMKControlRod;
import com.hbm.render.tileentity.RenderRBMKDisplay;
import com.hbm.render.tileentity.RenderRBMKFuelChannel;
import com.hbm.render.tileentity.RenderRBMKGauge;
import com.hbm.render.tileentity.RenderRBMKGraph;
import com.hbm.render.tileentity.RenderRBMKIndicator;
import com.hbm.render.tileentity.RenderRBMKKeyPad;
import com.hbm.render.tileentity.RenderRBMKLever;
import com.hbm.render.tileentity.RenderRBMKNumitron;
import com.hbm.render.tileentity.RenderRBMKTerminal;
import com.hbm.render.tileentity.RenderRTG;
import com.hbm.render.tileentity.RenderRadGen;
import com.hbm.render.tileentity.RenderRadar;
import com.hbm.render.tileentity.RenderRadarLarge;
import com.hbm.render.tileentity.RenderRadarScreen;
import com.hbm.render.tileentity.RenderRadiolysis;
import com.hbm.render.tileentity.RenderRefinery;
import com.hbm.render.tileentity.RenderRefueler;
import com.hbm.render.tileentity.RenderRockMill;
import com.hbm.render.tileentity.RenderRotaryFurnace;
import com.hbm.render.tileentity.RenderSILEX;
import com.hbm.render.tileentity.RenderSatLink;
import com.hbm.render.tileentity.RenderSawmill;
import com.hbm.render.tileentity.RenderSkeletonHolder;
import com.hbm.render.tileentity.RenderSmallReactor;
import com.hbm.render.tileentity.RenderSmallTower;
import com.hbm.render.tileentity.RenderSnowglobe;
import com.hbm.render.tileentity.RenderSolarBoiler;
import com.hbm.render.tileentity.RenderSolderingStation;
import com.hbm.render.tileentity.RenderSolidifier;
import com.hbm.render.tileentity.RenderSoyuzLauncher;
import com.hbm.render.tileentity.RenderSoyuzMultiblock;
import com.hbm.render.tileentity.RenderSpacer;
import com.hbm.render.tileentity.RenderSteamEngine;
import com.hbm.render.tileentity.RenderStirling;
import com.hbm.render.tileentity.RenderStorageDrum;
import com.hbm.render.tileentity.RenderStrandCaster;
import com.hbm.render.tileentity.RenderSubstation;
import com.hbm.render.tileentity.RenderSuperComputer;
import com.hbm.render.tileentity.RenderTapeDrive;
import com.hbm.render.tileentity.RenderTelex;
import com.hbm.render.tileentity.RenderTesla;
import com.hbm.render.tileentity.RenderThresher;
import com.hbm.render.tileentity.RenderTurbineGas;
import com.hbm.render.tileentity.RenderTurbofan;
import com.hbm.render.tileentity.RenderTurretArty;
import com.hbm.render.tileentity.RenderTurretChekhov;
import com.hbm.render.tileentity.RenderTurretFriendly;
import com.hbm.render.tileentity.RenderTurretFritz;
import com.hbm.render.tileentity.RenderTurretHIMARS;
import com.hbm.render.tileentity.RenderTurretHoward;
import com.hbm.render.tileentity.RenderTurretHowardDamaged;
import com.hbm.render.tileentity.RenderTurretJeremy;
import com.hbm.render.tileentity.RenderTurretMaxwell;
import com.hbm.render.tileentity.RenderTurretRichard;
import com.hbm.render.tileentity.RenderTurretSentry;
import com.hbm.render.tileentity.RenderTurretTauon;
import com.hbm.render.tileentity.RenderUF6Tank;
import com.hbm.render.tileentity.RenderVacuumDistill;
import com.hbm.render.tileentity.RenderVendingMachine;
import com.hbm.render.tileentity.RenderWandStructure;
import com.hbm.render.tileentity.RenderWatz;
import com.hbm.render.tileentity.RenderWatzMultiblock;
import com.hbm.render.tileentity.RenderWatzPump;
import com.hbm.render.tileentity.RenderWoodBurner;
import com.hbm.render.tileentity.RenderZirnox;
import com.hbm.render.tileentity.RenderZirnoxDestroyed;
import com.hbm.render.tileentity.RendererObjTester;
import com.hbm.render.util.MissilePart;
import com.hbm.render.util.RenderInfoSystem;
import com.hbm.render.util.RenderOverhead;
import com.hbm.sound.AudioWrapper;
import com.hbm.sound.AudioWrapperClient;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.tileentity.bomb.TileEntityBombMulti;
import com.hbm.tileentity.bomb.TileEntityCharge;
import com.hbm.tileentity.bomb.TileEntityCompactLauncher;
import com.hbm.tileentity.bomb.TileEntityCrashedBomb;
import com.hbm.tileentity.bomb.TileEntityLandmine;
import com.hbm.tileentity.bomb.TileEntityLaunchPad;
import com.hbm.tileentity.bomb.TileEntityLaunchPadLarge;
import com.hbm.tileentity.bomb.TileEntityLaunchPadRusted;
import com.hbm.tileentity.bomb.TileEntityLaunchTable;
import com.hbm.tileentity.bomb.TileEntityNukeBalefire;
import com.hbm.tileentity.bomb.TileEntityNukeBoy;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;
import com.hbm.tileentity.bomb.TileEntityNukeFleija;
import com.hbm.tileentity.bomb.TileEntityNukeGadget;
import com.hbm.tileentity.bomb.TileEntityNukeMan;
import com.hbm.tileentity.bomb.TileEntityNukeMike;
import com.hbm.tileentity.bomb.TileEntityNukeN2;
import com.hbm.tileentity.bomb.TileEntityNukePrototype;
import com.hbm.tileentity.bomb.TileEntityNukeSolinium;
import com.hbm.tileentity.bomb.TileEntityNukeTsar;
import com.hbm.tileentity.deco.TileEntityDecoBlock;
import com.hbm.tileentity.deco.TileEntityDecoBlockAlt;
import com.hbm.tileentity.deco.TileEntityDecoBlockAltF;
import com.hbm.tileentity.deco.TileEntityDecoBlockAltG;
import com.hbm.tileentity.deco.TileEntityDecoBlockAltW;
import com.hbm.tileentity.deco.TileEntityDecoPoleSatelliteReceiver;
import com.hbm.tileentity.deco.TileEntityLantern;
import com.hbm.tileentity.deco.TileEntityLanternBehemoth;
import com.hbm.tileentity.deco.TileEntityObjTester;
import com.hbm.tileentity.machine.TileEntityAshpit;
import com.hbm.tileentity.machine.TileEntityBlastDoor;
import com.hbm.tileentity.machine.TileEntityBroadcaster;
import com.hbm.tileentity.machine.TileEntityCargoElevator;
import com.hbm.tileentity.machine.TileEntityCharger;
import com.hbm.tileentity.machine.TileEntityChimneyBrick;
import com.hbm.tileentity.machine.TileEntityChimneyIndustrial;
import com.hbm.tileentity.machine.TileEntityChungus;
import com.hbm.tileentity.machine.TileEntityCondenserPowered;
import com.hbm.tileentity.machine.TileEntityConveyorPress;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.hbm.tileentity.machine.TileEntityCrucible;
import com.hbm.tileentity.machine.TileEntityCustomMachine;
import com.hbm.tileentity.machine.TileEntityDemonLamp;
import com.hbm.tileentity.machine.TileEntityDeuteriumTower;
import com.hbm.tileentity.machine.TileEntityElectrolyser;
import com.hbm.tileentity.machine.TileEntityFEL;
import com.hbm.tileentity.machine.TileEntityFF;
import com.hbm.tileentity.machine.TileEntityForceField;
import com.hbm.tileentity.machine.TileEntityFoundryBasin;
import com.hbm.tileentity.machine.TileEntityFoundryMold;
import com.hbm.tileentity.machine.TileEntityFurnaceCombination;
import com.hbm.tileentity.machine.TileEntityFurnaceIron;
import com.hbm.tileentity.machine.TileEntityFurnaceSteel;
import com.hbm.tileentity.machine.TileEntityFusionTorusStruct;
import com.hbm.tileentity.machine.TileEntityGeiger;
import com.hbm.tileentity.machine.TileEntityHeatBoiler;
import com.hbm.tileentity.machine.TileEntityHeatBoilerIndustrial;
import com.hbm.tileentity.machine.TileEntityHeaterElectric;
import com.hbm.tileentity.machine.TileEntityHeaterFirebox;
import com.hbm.tileentity.machine.TileEntityHeaterHeatex;
import com.hbm.tileentity.machine.TileEntityHeaterOilburner;
import com.hbm.tileentity.machine.TileEntityHeaterOven;
import com.hbm.tileentity.machine.TileEntityICF;
import com.hbm.tileentity.machine.TileEntityICFController;
import com.hbm.tileentity.machine.TileEntityICFStruct;
import com.hbm.tileentity.machine.TileEntityLaunchpadLambda;
import com.hbm.tileentity.machine.TileEntityLaunchpadSoyuz;
import com.hbm.tileentity.machine.TileEntityMachineAmmoPress;
import com.hbm.tileentity.machine.TileEntityMachineAnnihilator;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import com.hbm.tileentity.machine.TileEntityMachineArcWelder;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyFactory;
import com.hbm.tileentity.machine.TileEntityMachineAssemblyMachine;
import com.hbm.tileentity.machine.TileEntityMachineAutosaw;
import com.hbm.tileentity.machine.TileEntityMachineBlastFurnace;
import com.hbm.tileentity.machine.TileEntityMachineCentrifuge;
import com.hbm.tileentity.machine.TileEntityMachineChemicalFactory;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import com.hbm.tileentity.machine.TileEntityMachineCombustionEngine;
import com.hbm.tileentity.machine.TileEntityMachineCompressor;
import com.hbm.tileentity.machine.TileEntityMachineCompressorCompact;
import com.hbm.tileentity.machine.TileEntityMachineCrystallizer;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
import com.hbm.tileentity.machine.TileEntityMachineDiesel;
import com.hbm.tileentity.machine.TileEntityMachineDrain;
import com.hbm.tileentity.machine.TileEntityMachineEPress;
import com.hbm.tileentity.machine.TileEntityMachineExcavator;
import com.hbm.tileentity.machine.TileEntityMachineExposureChamber;
import com.hbm.tileentity.machine.TileEntityMachineGasCent;
import com.hbm.tileentity.machine.TileEntityMachineHephaestus;
import com.hbm.tileentity.machine.TileEntityMachineIGenerator;
import com.hbm.tileentity.machine.TileEntityMachineIndustrialTurbine;
import com.hbm.tileentity.machine.TileEntityMachineIntake;
import com.hbm.tileentity.machine.TileEntityMachineLPW2;
import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import com.hbm.tileentity.machine.TileEntityMachineMiningLaser;
import com.hbm.tileentity.machine.TileEntityMachineMissileAssembly;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import com.hbm.tileentity.machine.TileEntityMachineOreSlopper;
import com.hbm.tileentity.machine.TileEntityMachinePUREX;
import com.hbm.tileentity.machine.TileEntityMachinePrecAss;
import com.hbm.tileentity.machine.TileEntityMachinePress;
import com.hbm.tileentity.machine.TileEntityMachinePumpElectric;
import com.hbm.tileentity.machine.TileEntityMachinePumpSteam;
import com.hbm.tileentity.machine.TileEntityMachineRTG;
import com.hbm.tileentity.machine.TileEntityMachineRadGen;
import com.hbm.tileentity.machine.TileEntityMachineRadarLarge;
import com.hbm.tileentity.machine.TileEntityMachineRadarNT;
import com.hbm.tileentity.machine.TileEntityMachineRadarScreen;
import com.hbm.tileentity.machine.TileEntityMachineRadiolysis;
import com.hbm.tileentity.machine.TileEntityMachineReactorBreeding;
import com.hbm.tileentity.machine.TileEntityMachineRockMill;
import com.hbm.tileentity.machine.TileEntityMachineRotaryFurnace;
import com.hbm.tileentity.machine.TileEntityMachineSatDock;
import com.hbm.tileentity.machine.TileEntityMachineSatLink;
import com.hbm.tileentity.machine.TileEntityMachineSolderingStation;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import com.hbm.tileentity.machine.TileEntityMachineSuperComputer;
import com.hbm.tileentity.machine.TileEntityMachineTapeDrive;
import com.hbm.tileentity.machine.TileEntityMachineThresher;
import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import com.hbm.tileentity.machine.TileEntityMachineTurbofan;
import com.hbm.tileentity.machine.TileEntityMachineWoodBurner;
import com.hbm.tileentity.machine.TileEntityMicrowave;
import com.hbm.tileentity.machine.TileEntityMultiblock;
import com.hbm.tileentity.machine.TileEntityRadioRec;
import com.hbm.tileentity.machine.TileEntityRadiobox;
import com.hbm.tileentity.machine.TileEntityReactorResearch;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.hbm.tileentity.machine.TileEntityRefueler;
import com.hbm.tileentity.machine.TileEntitySILEX;
import com.hbm.tileentity.machine.TileEntitySawmill;
import com.hbm.tileentity.machine.TileEntitySolarBoiler;
import com.hbm.tileentity.machine.TileEntitySoyuzLauncher;
import com.hbm.tileentity.machine.TileEntitySoyuzStruct;
import com.hbm.tileentity.machine.TileEntitySteamEngine;
import com.hbm.tileentity.machine.TileEntityStirling;
import com.hbm.tileentity.machine.TileEntityStorageDrum;
import com.hbm.tileentity.machine.TileEntityTesla;
import com.hbm.tileentity.machine.TileEntityTowerLarge;
import com.hbm.tileentity.machine.TileEntityTowerSmall;
import com.hbm.tileentity.machine.TileEntityWatz;
import com.hbm.tileentity.machine.TileEntityWatzStruct;
import com.hbm.tileentity.machine.TileEntityZirnoxDestroyed;
import com.hbm.tileentity.machine.albion.TileEntityPABeamline;
import com.hbm.tileentity.machine.albion.TileEntityPADetector;
import com.hbm.tileentity.machine.albion.TileEntityPADipole;
import com.hbm.tileentity.machine.albion.TileEntityPAQuadrupole;
import com.hbm.tileentity.machine.albion.TileEntityPARFC;
import com.hbm.tileentity.machine.albion.TileEntityPASource;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBoiler;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBreeder;
import com.hbm.tileentity.machine.fusion.TileEntityFusionCollector;
import com.hbm.tileentity.machine.fusion.TileEntityFusionCoupler;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystronCreative;
import com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT;
import com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticCracker;
import com.hbm.tileentity.machine.oil.TileEntityMachineCatalyticReformer;
import com.hbm.tileentity.machine.oil.TileEntityMachineCoker;
import com.hbm.tileentity.machine.oil.TileEntityMachineFrackingTower;
import com.hbm.tileentity.machine.oil.TileEntityMachineFractionTower;
import com.hbm.tileentity.machine.oil.TileEntityMachineGasFlare;
import com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater;
import com.hbm.tileentity.machine.oil.TileEntityMachineLiquefactor;
import com.hbm.tileentity.machine.oil.TileEntityMachineOilWell;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier;
import com.hbm.tileentity.machine.oil.TileEntityMachineVacuumDistill;
import com.hbm.tileentity.machine.oil.TileEntitySpacer;
import com.hbm.tileentity.machine.pile.TileEntityPileControl;
import com.hbm.tileentity.machine.pile.TileEntityPileLoader;
import com.hbm.tileentity.machine.pile.TileEntityPileVent;
import com.hbm.tileentity.machine.rbmk.TileEntityCraneConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAutoloader;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlAuto;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlManual;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKGauge;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKGraph;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKIndicator;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKKeyPad;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKLever;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKNumitron;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRodReaSim;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;
import com.hbm.tileentity.machine.storage.TileEntityBarrel;
import com.hbm.tileentity.machine.storage.TileEntityBatteryREDD;
import com.hbm.tileentity.machine.storage.TileEntityBatterySocket;
import com.hbm.tileentity.machine.storage.TileEntityFileCabinet;
import com.hbm.tileentity.machine.storage.TileEntityMachineBAT9000;
import com.hbm.tileentity.machine.storage.TileEntityMachineBigAssTank;
import com.hbm.tileentity.machine.storage.TileEntityMachineFluidTank;
import com.hbm.tileentity.machine.storage.TileEntityMachineOrbus;
import com.hbm.tileentity.machine.storage.TileEntityMachinePuF6Tank;
import com.hbm.tileentity.machine.storage.TileEntityMachineUF6Tank;
import com.hbm.tileentity.machine.storage.TileEntityMassStorage;
import com.hbm.tileentity.machine.storage.TileEntitySoyuzCapsule;
import com.hbm.tileentity.network.TileEntityConnector;
import com.hbm.tileentity.network.TileEntityConnectorSuper;
import com.hbm.tileentity.network.TileEntityFluidPipeAnchor;
import com.hbm.tileentity.network.TileEntityPipeExhaustAnchor;
import com.hbm.tileentity.network.TileEntityPylon;
import com.hbm.tileentity.network.TileEntityPylonLarge;
import com.hbm.tileentity.network.TileEntityPylonMedium;
import com.hbm.tileentity.network.TileEntityRadioAUTOCAL;
import com.hbm.tileentity.network.TileEntityRadioTelex;
import com.hbm.tileentity.network.TileEntitySubstation;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumaticPipeAnchor;
import com.hbm.tileentity.turret.TileEntityTurretArty;
import com.hbm.tileentity.turret.TileEntityTurretChekhov;
import com.hbm.tileentity.turret.TileEntityTurretFriendly;
import com.hbm.tileentity.turret.TileEntityTurretFritz;
import com.hbm.tileentity.turret.TileEntityTurretHIMARS;
import com.hbm.tileentity.turret.TileEntityTurretHoward;
import com.hbm.tileentity.turret.TileEntityTurretHowardDamaged;
import com.hbm.tileentity.turret.TileEntityTurretJeremy;
import com.hbm.tileentity.turret.TileEntityTurretMaxwell;
import com.hbm.tileentity.turret.TileEntityTurretRichard;
import com.hbm.tileentity.turret.TileEntityTurretSentry;
import com.hbm.tileentity.turret.TileEntityTurretSentryDamaged;
import com.hbm.tileentity.turret.TileEntityTurretTauon;
import com.hbm.util.BobMathUtil;
import com.hbm.util.ColorUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nClient;
import com.hbm.util.i18n.ITranslate;
import com.hbm.wiaj.cannery.Jars;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.awt.Color;
import java.awt.Desktop;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.particle.EntityAuraFX;
import net.minecraft.client.particle.EntityBlockDustFX;
import net.minecraft.client.particle.EntityCritFX;
import net.minecraft.client.particle.EntityExplodeFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFireworkSparkFX;
import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.client.particle.EntityLargeExplodeFX;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.Language;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.common.MinecraftForge;
import paulscode.sound.SoundSystemConfig;

public class ClientProxy extends ServerProxy {
   private static final I18nClient I18N = new I18nClient();
   public RenderInfoSystem theInfoSystem = new RenderInfoSystem();
   private static HashMap<Integer, Long> vanished = new HashMap<>();

   @Override
   public ITranslate getI18n() {
      return I18N;
   }

   @Override
   public void registerPreRenderInfo() {
      AdvancedModelLoader.registerModelHandler(new HmfModelLoader());
      QMAWLoader.registerModFileURL(FMLCommonHandler.instance().findContainerFor("hbm").getSource());
   }

   @Override
   public void registerRenderInfo() {
      this.registerClientEventHandler(new ModEventHandlerClient());
      this.registerClientEventHandler(new ModEventHandlerRenderer());
      this.registerClientEventHandler(new EventHandlerParticleEngine());
      this.registerClientEventHandler(this.theInfoSystem);
      this.registerTileEntitySpecialRenderer();
      this.registerItemRenderer();
      this.registerEntityRenderer();
      this.registerBlockRenderer();
      Jars.initJars();
      IReloadableResourceManager resourceMan = (IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager();
      resourceMan.registerReloadListener(new QMAWLoader());
      resourceMan.registerReloadListener(new HFRModelReloader());
      if (GeneralConfig.enableSoundExtension) {
         SoundSystemConfig.setNumberNormalChannels(GeneralConfig.normalSoundChannels);
         SoundSystemConfig.setNumberStreamingChannels(50);
      }
   }

   private void registerClientEventHandler(Object handler) {
      MinecraftForge.EVENT_BUS.register(handler);
      FMLCommonHandler.instance().bus().register(handler);
   }

   @Override
   public void handleNHNEICompat() {
      IMCHandlerNHNEI.IMCSender();
   }

   @Override
   public void registerGunCfg() {
      GunFactoryClient.init();
   }

   @Override
   public boolean advancedTooltips() {
      return Minecraft.getMinecraft().gameSettings.advancedItemTooltips;
   }

   @Override
   public void registerTileEntitySpecialRenderer() {
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityObjTester.class, new RendererObjTester());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoPoleSatelliteReceiver.class, new RenderPoleSatelliteReceiver());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoBlock.class, new RenderDecoBlock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBroadcaster.class, new RenderDecoBlock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityGeiger.class, new RenderDecoBlock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRadioRec.class, new RenderDecoBlock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRadiobox.class, new RenderDecoBlock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineSatDock.class, new RenderDecoBlock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoBlockAlt.class, new RenderDecoBlockAlt());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoBlockAltG.class, new RenderDecoBlockAlt());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoBlockAltW.class, new RenderDecoBlockAlt());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoBlockAltF.class, new RenderDecoBlockAlt());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDemonLamp.class, new RenderDemonLamp());
      ClientRegistry.bindTileEntitySpecialRenderer(Floodlight.TileEntityFloodlight.class, new RenderFloodlight());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockLoot.TileEntityLoot.class, new RenderLoot());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockPedestal.TileEntityPedestal.class, new RenderPedestalTile());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockSkeletonHolder.TileEntitySkeletonHolder.class, new RenderSkeletonHolder());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockBobble.TileEntityBobble.class, new RenderBobble());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockSnowglobe.TileEntitySnowglobe.class, new RenderSnowglobe());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockPlushie.TileEntityPlushie.class, new RenderPlushie());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockVendingMachine.TileEntityVendingMachine.class, new RenderVendingMachine());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockEmitter.TileEntityEmitter.class, new RenderEmitter());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLantern.class, new RenderLantern());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLanternBehemoth.class, new RenderLanternBehemoth());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeGadget.class, new RenderNukeGadget());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeBoy.class, new RenderNukeBoy());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeCustom.class, new RenderNukeCustom());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeSolinium.class, new RenderNukeSolinium());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeN2.class, new RenderNukeN2());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeMan.class, new RenderNukeMan());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeBalefire.class, new RenderNukeFstbmb());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBombMulti.class, new RenderBombMulti());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeMike.class, new RenderNukeMike());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeTsar.class, new RenderNukeTsar());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukeFleija.class, new RenderNukeFleija());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrashedBomb.class, new RenderCrashedBomb());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNukePrototype.class, new RenderNukePrototype());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCharge.class, new RenderExplosiveCharge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretChekhov.class, new RenderTurretChekhov());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretFriendly.class, new RenderTurretFriendly());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretJeremy.class, new RenderTurretJeremy());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretTauon.class, new RenderTurretTauon());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretRichard.class, new RenderTurretRichard());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretHoward.class, new RenderTurretHoward());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretHowardDamaged.class, new RenderTurretHowardDamaged());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretMaxwell.class, new RenderTurretMaxwell());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretFritz.class, new RenderTurretFritz());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretArty.class, new RenderTurretArty());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretHIMARS.class, new RenderTurretHIMARS());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretSentry.class, new RenderTurretSentry());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTurretSentryDamaged.class, new RenderTurretSentry());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLandmine.class, new RenderLandmine());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineBlastFurnace.class, new RenderBlastFurnace());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCentrifuge.class, new RenderCentrifuge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineGasCent.class, new RenderCentrifuge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFEL.class, new RenderFEL());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySILEX.class, new RenderSILEX());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineUF6Tank.class, new RenderUF6Tank());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePuF6Tank.class, new RenderPuF6Tank());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineIGenerator.class, new RenderIGenerator());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCyclotron.class, new RenderCyclotron());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPASource.class, new RenderPASource());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPABeamline.class, new RenderPABeamline());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPARFC.class, new RenderPARFC());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPAQuadrupole.class, new RenderPAQuadrupole());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPADipole.class, new RenderPADipole());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPADetector.class, new RenderPADetector());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineExposureChamber.class, new RenderExposureChamber());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineOilWell.class, new RenderDerrick());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineGasFlare.class, new RenderGasFlare());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityChimneyBrick.class, new RenderChimneyBrick());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityChimneyIndustrial.class, new RenderChimneyIndustrial());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineMiningLaser.class, new RenderLaserMiner());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineAnnihilator.class, new RenderAnnihilator());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRockMill.class, new RenderRockMill());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineAssemblyMachine.class, new RenderAssemblyMachine());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineAssemblyFactory.class, new RenderAssemblyFactory());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePrecAss.class, new RenderPrecAss());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineChemicalPlant.class, new RenderChemicalPlant());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineChemicalFactory.class, new RenderChemicalFactory());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePUREX.class, new RenderPUREX());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineSuperComputer.class, new RenderSuperComputer());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineFluidTank.class, new RenderFluidTank());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineBAT9000.class, new RenderBAT9000());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineBigAssTank.class, new RenderBigAssTank());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineOrbus.class, new RenderOrbus());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRefinery.class, new RenderRefinery());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineFractionTower.class, new RenderFractionTower());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySpacer.class, new RenderSpacer());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePumpjack.class, new RenderPumpjack());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineFrackingTower.class, new RenderFrackingTower());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineTurbofan.class, new RenderTurbofan());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineTurbineGas.class, new RenderTurbineGas());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineLPW2.class, new RenderLPW2());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePress.class, new RenderPress());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineEPress.class, new RenderEPress());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineAmmoPress.class, new RenderAmmoPress());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRadGen.class, new RenderRadGen());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityGeiger.class, new RenderGeiger());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRadarNT.class, new RenderRadar());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRadarLarge.class, new RenderRadarLarge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRadarScreen.class, new RenderRadarScreen());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineSatLink.class, new RenderSatLink());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineTapeDrive.class, new RenderTapeDrive());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityReactorResearch.class, new RenderSmallReactor());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTesla.class, new RenderTesla());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBarrel.class, new RenderFluidBarrel());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRotaryFurnace.class, new RenderRotaryFurnace());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCrystallizer.class, new RenderCrystallizer());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMicrowave.class, new RenderMicrowave());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRTG.class, new RenderRTG());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFF.class, new RenderForceField());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityForceField.class, new RenderMachineForceField());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBatterySocket.class, new RenderBatterySocket());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBatteryREDD.class, new RenderBatteryREDD());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineLargeTurbine.class, new RenderBigTurbine());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineIndustrialTurbine.class, new RenderIndustrialTurbine());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineReactorBreeding.class, new RenderBreeder());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySolarBoiler.class, new RenderSolarBoiler());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityStorageDrum.class, new RenderStorageDrum());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityChungus.class, new RenderChungus());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTowerLarge.class, new RenderLargeTower());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTowerSmall.class, new RenderSmallTower());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCondenserPowered.class, new RenderCondenser());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDeuteriumTower.class, new RenderDeuteriumTower());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCatalyticCracker.class, new RenderCatalyticCracker());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineLiquefactor.class, new RenderLiquefactor());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineSolidifier.class, new RenderSolidifier());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineIntake.class, new RenderIntake());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCompressor.class, new RenderCompressor());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCompressorCompact.class, new RenderCompressorCompact());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineDrain.class, new RenderDrain());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineRadiolysis.class, new RenderRadiolysis());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityElectrolyser.class, new RenderElectrolyser());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFurnaceIron.class, new RenderFurnaceIron());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFurnaceSteel.class, new RenderFurnaceSteel());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFurnaceCombination.class, new RenderFurnaceCombination());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeaterFirebox.class, new RenderFirebox());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeaterOven.class, new RenderHeatingOven());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityAshpit.class, new RenderAshpit());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeaterOilburner.class, new RenderOilburner());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeaterElectric.class, new RenderElectricHeater());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeaterHeatex.class, new RenderHeaterHeatex());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityStirling.class, new RenderStirling());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySawmill.class, new RenderSawmill());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrucible.class, new RenderCrucible());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeatBoiler.class, new RenderBoiler());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeatBoilerIndustrial.class, new RenderIndustrialBoiler());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySteamEngine.class, new RenderSteamEngine());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineDiesel.class, new RenderDieselGen());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCombustionEngine.class, new RenderCombustionEngine());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineExcavator.class, new RenderExcavator());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineOreSlopper.class, new RenderOreSlopper());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineMixer.class, new RenderMixer());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineHephaestus.class, new RenderHephaestus());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineAutosaw.class, new RenderAutosaw());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineThresher.class, new RenderThresher());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineVacuumDistill.class, new RenderVacuumDistill());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCatalyticReformer.class, new RenderCatalyticReformer());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineHydrotreater.class, new RenderHydrotreater());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineCoker.class, new RenderCoker());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePyroOven.class, new RenderPyroOven());
      ClientRegistry.bindTileEntitySpecialRenderer(MachineFan.TileEntityFan.class, new RenderFan());
      ClientRegistry.bindTileEntitySpecialRenderer(PistonInserter.TileEntityPistonInserter.class, new RenderPistonInserter());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityConveyorPress.class, new RenderConveyorPress());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRadioTelex.class, new RenderTelex());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRadioAUTOCAL.class, new RenderAUTOCAL());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePumpSteam.class, new RenderPump());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachinePumpElectric.class, new RenderPump());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineArcWelder.class, new RenderArcWelder());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineSolderingStation.class, new RenderSolderingStation());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineArcFurnaceLarge.class, new RenderArcFurnace());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineWoodBurner.class, new RenderWoodBurner());
      ClientRegistry.bindTileEntitySpecialRenderer(FluidPump.TileEntityFluidPump.class, new RenderFluidPump());
      ClientRegistry.bindTileEntitySpecialRenderer(FlowControlPump.TileEntityFlowControlPump.class, new RenderFlowControlPump());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockNetworkSeparator.TileEntityNetworkSeparator.class, new RenderNetworkSeparator());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFoundryBasin.class, new RenderFoundry());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFoundryMold.class, new RenderFoundry());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineStrandCaster.class, new RenderStrandCaster());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPileLoader.class, new RenderPileLoader());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPileVent.class, new RenderPileVent());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPileControl.class, new RenderPileControl());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityReactorZirnox.class, new RenderZirnox());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityZirnoxDestroyed.class, new RenderZirnoxDestroyed());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCoreEmitter.class, new RenderCoreComponent());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCoreReceiver.class, new RenderCoreComponent());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCoreInjector.class, new RenderCoreComponent());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCoreStabilizer.class, new RenderCoreComponent());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCore.class, new RenderCore());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLaunchPad.class, new RenderLaunchPad());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLaunchPadRusted.class, new RenderLaunchPadRusted());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLaunchPadLarge.class, new RenderLaunchPadLarge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineMissileAssembly.class, new RenderMissileAssembly());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCompactLauncher.class, new RenderCompactLauncher());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLaunchTable.class, new RenderLaunchTable());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySoyuzLauncher.class, new RenderSoyuzLauncher());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLaunchpadSoyuz.class, new RenderLaunchpadSoyuz());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLaunchpadLambda.class, new RenderLaunchpadLambda());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySoyuzCapsule.class, new RenderCapsule());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPylon.class, new RenderPylon());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityConnector.class, new RenderConnector());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityConnectorSuper.class, new RenderConnectorSuper());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPylonMedium.class, new RenderPylonMedium());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPylonLarge.class, new RenderPylonLarge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySubstation.class, new RenderSubstation());
      ClientRegistry.bindTileEntitySpecialRenderer(
         TileEntityFluidPipeAnchor.class, new RenderPipeAnchor(Item.getItemFromBlock(ModBlocks.pipe_anchor), ResourceManager.pipe_anchor_tex)
      );
      ClientRegistry.bindTileEntitySpecialRenderer(
         TileEntityPipeExhaustAnchor.class, new RenderPipeAnchor(Item.getItemFromBlock(ModBlocks.pipe_anchor_exhaust), ResourceManager.pipe_anchor_exhaust_tex)
      );
      ClientRegistry.bindTileEntitySpecialRenderer(
         TileEntityPneumaticPipeAnchor.class,
         new RenderPipeAnchor(Item.getItemFromBlock(ModBlocks.pipe_anchor_pneumatic), ResourceManager.pipe_anchor_pneumatic_tex)
      );
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCharger.class, new RenderCharger());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRefueler.class, new RenderRefueler());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFileCabinet.class, new RenderFileCabinet());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMultiblock.class, new RenderMultiblock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySoyuzStruct.class, new RenderSoyuzMultiblock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityWatzStruct.class, new RenderWatzMultiblock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityICFStruct.class, new RenderICFMultiblock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCustomMachine.class, new RenderCustomMachine());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKControlManual.class, new RenderRBMKControlRod());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKControlAuto.class, new RenderRBMKControlRod());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCraneConsole.class, new RenderCraneConsole());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKConsole.class, new RenderRBMKConsole());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKDisplay.class, new RenderRBMKDisplay());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKKeyPad.class, new RenderRBMKKeyPad());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKGauge.class, new RenderRBMKGauge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKNumitron.class, new RenderRBMKNumitron());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKGraph.class, new RenderRBMKGraph());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKLever.class, new RenderRBMKLever());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKIndicator.class, new RenderRBMKIndicator());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKTerminal.class, new RenderRBMKTerminal());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKRod.class, new RenderRBMKFuelChannel());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKRodReaSim.class, new RenderRBMKFuelChannel());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityRBMKAutoloader.class, new RenderRBMKAutoloader());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityICF.class, new RenderICF());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityICFController.class, new RenderICFController());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionTorusStruct.class, new RenderFusionTorusMultiblock());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionTorus.class, new RenderFusionTorus());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionKlystron.class, new RenderFusionKlystron());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionKlystronCreative.class, new RenderFusionKlystronCreative());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionBreeder.class, new RenderFusionBreeder());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionCollector.class, new RenderFusionCollector());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionBoiler.class, new RenderFusionBoiler());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionMHDT.class, new RenderFusionMHDT());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionCoupler.class, new RenderFusionCoupler());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityFusionPlasmaForge.class, new RenderFusionPlasmaForge());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityWatz.class, new RenderWatz());
      ClientRegistry.bindTileEntitySpecialRenderer(WatzPump.TileEntityWatzPump.class, new RenderWatzPump());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCargoElevator.class, new RenderCargoElevator());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBlastDoor.class, new RenderBlastDoor());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDoorGeneric.class, new RenderDoorGeneric());
      ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMassStorage.class, new RenderMassStorage());
      ClientRegistry.bindTileEntitySpecialRenderer(BlockWandStructure.TileEntityWandStructure.class, new RenderWandStructure());
   }

   @Override
   public void registerItemRenderer() {
      ItemRenderLibrary.init();

      for (Entry<Item, ItemRenderBase> entry : ItemRenderLibrary.renderers.entrySet()) {
         MinecraftForgeClient.registerItemRenderer(entry.getKey(), entry.getValue());
      }

      for (Object renderer : TileEntityRendererDispatcher.instance.mapSpecialRenderers.values()) {
         if (renderer instanceof IItemRendererProvider) {
            IItemRendererProvider prov = (IItemRendererProvider)renderer;

            for (Item item : prov.getItemsForRenderer()) {
               MinecraftForgeClient.registerItemRenderer(item, prov.getRenderer());
            }
         }
      }

      for (Object o : Item.itemRegistry) {
         if (o instanceof IItemRendererProvider) {
            IItemRendererProvider prov = (IItemRendererProvider)o;

            for (Item item : prov.getItemsForRenderer()) {
               MinecraftForgeClient.registerItemRenderer(item, prov.getRenderer());
            }
         }
      }

      double[] rtp = new double[]{0.0, 180.0, -90.0};
      double[] ttp_high = new double[]{0.125, 0.625, 0.0};
      double[] ttp_low = new double[]{0.0, 0.75, 0.0};
      double[] stp = new double[]{1.7, 1.7, 0.85};
      double[] rfp = new double[]{0.0, 180.0, -90.0};
      double[] tfp = new double[]{1.13, 5.2, -0.26};
      double[] sfp = new double[]{1.36, 1.36, 0.68};
      double[] rir = new double[]{0.0, 0.0, 0.0};
      double[] tir = new double[]{0.0, 0.0, 0.0};
      double[] sir = new double[]{1.0, 1.0, 1.0};
      MinecraftForgeClient.registerItemRenderer(ModItems.steel_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.titanium_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.alloy_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.desh_sword, new ItemRenderTransformer(rtp, ttp_low, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.cobalt_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.cobalt_decorated_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.starmetal_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.schrabidium_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.cmb_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      MinecraftForgeClient.registerItemRenderer(ModItems.dnt_sword, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp, sfp, rir, tir, sir));
      double[] sfp_default = new double[]{1.0, 1.0, 1.0};
      double[] tfp_default = new double[]{0.0, 0.0, 0.0};
      double[] sir_default = new double[]{1.0, 1.0, 1.0};
      MinecraftForgeClient.registerItemRenderer(
         ModItems.bismuth_pickaxe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.bismuth_axe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.volcanic_pickaxe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.volcanic_axe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.chlorophyte_pickaxe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.chlorophyte_axe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.mese_pickaxe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.mese_axe, new ItemRenderTransformer(rtp, ttp_high, stp, rfp, tfp_default, sfp_default, rir, tir, sir_default)
      );
      ItemRenderMissileGeneric.init();
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_test, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER0));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_taint, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER0));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_micro, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER0));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_bhole, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER0));
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_schrabidium, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER0)
      );
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_emp, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER0));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_stealth, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_STEALTH));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_generic, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER1));
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_incendiary, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER1)
      );
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_cluster, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER1));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_buster, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER1));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_decoy, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER1));
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_anti_ballistic, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_ABM)
      );
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_strong, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER2));
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_incendiary_strong, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER2)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_cluster_strong, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER2)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_buster_strong, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER2)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_emp_strong, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER2)
      );
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_burst, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER3));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_inferno, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER3));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_rain, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER3));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_drill, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_TIER3));
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_nuclear, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_NUCLEAR));
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_nuclear_cluster, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_NUCLEAR)
      );
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_volcano, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_NUCLEAR));
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_doomsday, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_NUCLEAR)
      );
      MinecraftForgeClient.registerItemRenderer(
         ModItems.missile_doomsday_rusted, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_NUCLEAR)
      );
      MinecraftForgeClient.registerItemRenderer(ModItems.missile_shuttle, new ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType.TYPE_ROBIN));
      MinecraftForgeClient.registerItemRenderer(ModItems.battery_pack, new ItemRenderBatteryPack());
      MinecraftForgeClient.registerItemRenderer(ModItems.ingot_steel_dusted, new ItemRendererHot());
      MinecraftForgeClient.registerItemRenderer(ModItems.ingot_chainsteel, new ItemRendererHot());
      MinecraftForgeClient.registerItemRenderer(ModItems.ingot_meteorite, new ItemRendererHot());
      MinecraftForgeClient.registerItemRenderer(ModItems.ingot_meteorite_forged, new ItemRendererHot());
      MinecraftForgeClient.registerItemRenderer(ModItems.blade_meteorite, new ItemRendererHot());
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_seared, new ItemRendererMeteorSword(1.0F, 0.5F, 0.0F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_reforged, new ItemRendererMeteorSword(0.5F, 1.0F, 1.0F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_hardened, new ItemRendererMeteorSword(0.25F, 0.25F, 0.25F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_alloyed, new ItemRendererMeteorSword(0.0F, 0.5F, 1.0F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_machined, new ItemRendererMeteorSword(1.0F, 1.0F, 0.0F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_treated, new ItemRendererMeteorSword(0.5F, 1.0F, 0.5F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_etched, new ItemRendererMeteorSword(1.0F, 1.0F, 0.5F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_bred, new ItemRendererMeteorSword(0.5F, 0.5F, 0.0F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_irradiated, new ItemRendererMeteorSword(0.75F, 1.0F, 0.0F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_fused, new ItemRendererMeteorSword(1.0F, 0.0F, 0.5F));
      MinecraftForgeClient.registerItemRenderer(ModItems.meteorite_sword_baleful, new ItemRendererMeteorSword(0.0F, 1.0F, 0.0F));
      MinecraftForgeClient.registerItemRenderer(ModItems.redstone_sword, new ItemRenderRedstoneSword());
      MinecraftForgeClient.registerItemRenderer(ModItems.big_sword, new ItemRenderBigSword());
      MinecraftForgeClient.registerItemRenderer(ModItems.shimmer_sledge, new ItemRenderShim());
      MinecraftForgeClient.registerItemRenderer(ModItems.shimmer_axe, new ItemRenderShim());
      MinecraftForgeClient.registerItemRenderer(ModItems.stopsign, new ItemRenderShim());
      MinecraftForgeClient.registerItemRenderer(ModItems.sopsign, new ItemRenderShim());
      MinecraftForgeClient.registerItemRenderer(ModItems.chernobylsign, new ItemRenderShim());
      MinecraftForgeClient.registerItemRenderer(ModItems.wood_gavel, new ItemRenderGavel());
      MinecraftForgeClient.registerItemRenderer(ModItems.lead_gavel, new ItemRenderGavel());
      MinecraftForgeClient.registerItemRenderer(ModItems.diamond_gavel, new ItemRenderGavel());
      MinecraftForgeClient.registerItemRenderer(ModItems.mese_gavel, new ItemRenderGavel());
      MinecraftForgeClient.registerItemRenderer(ModItems.crucible, new ItemRenderCrucible());
      MinecraftForgeClient.registerItemRenderer(ModItems.chainsaw, new ItemRenderChainsaw());
      MinecraftForgeClient.registerItemRenderer(ModItems.boltgun, new ItemRenderBoltgun());
      MinecraftForgeClient.registerItemRenderer(ModItems.gun_b92, new ItemRenderGunAnim());
      MinecraftForgeClient.registerItemRenderer(ModItems.gun_fireext, new ItemRenderFireExt());
      MinecraftForgeClient.registerItemRenderer(ModItems.detonator_laser, new ItemRenderDetonatorLaser());
      MinecraftForgeClient.registerItemRenderer(ModItems.grenade_universal, new ItemRenderGrenade());
      MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ModBlocks.steel_roof), new ItemRenderDecoBlock());
      MinecraftForgeClient.registerItemRenderer(
         ModItems.conveyor_wand, new ItemRenderBlock(ModBlocks.conveyor, ModBlocks.conveyor_express, ModBlocks.conveyor_double, ModBlocks.conveyor_triple)
      );
   }

   @Override
   public void registerEntityRenderer() {
      RenderingRegistry.registerEntityRenderingHandler(EntityBullet.class, new RenderRocket());
      RenderingRegistry.registerEntityRenderingHandler(EntityBulletBaseNT.class, new RenderBullet());
      RenderingRegistry.registerEntityRenderingHandler(EntityBulletBaseMK4.class, new RenderBulletMK4());
      RenderingRegistry.registerEntityRenderingHandler(EntityBulletBaseMK4CL.class, new RenderBulletMK4());
      RenderingRegistry.registerEntityRenderingHandler(EntityBulletBeamBase.class, new RenderBeam());
      RenderingRegistry.registerEntityRenderingHandler(EntityB92Beam.class, new RenderBeam5());
      RenderingRegistry.registerEntityRenderingHandler(EntitySiegeLaser.class, new RenderSiegeLaser());
      RenderingRegistry.registerEntityRenderingHandler(EntityBombletZeta.class, new RenderBombletTheta());
      RenderingRegistry.registerEntityRenderingHandler(EntityMeteor.class, new RenderMeteor());
      RenderingRegistry.registerEntityRenderingHandler(EntityBoxcar.class, new RenderBoxcar());
      RenderingRegistry.registerEntityRenderingHandler(EntityDuchessGambit.class, new RenderBoxcar());
      RenderingRegistry.registerEntityRenderingHandler(EntityBuilding.class, new RenderBoxcar());
      RenderingRegistry.registerEntityRenderingHandler(EntityTorpedo.class, new RenderBoxcar());
      RenderingRegistry.registerEntityRenderingHandler(EntityBomber.class, new RenderBomber());
      RenderingRegistry.registerEntityRenderingHandler(EntityC130.class, new RenderC130());
      RenderingRegistry.registerEntityRenderingHandler(EntityBurningFOEQ.class, new RenderFOEQ());
      RenderingRegistry.registerEntityRenderingHandler(EntityFallingNuke.class, new RenderFallingNuke());
      RenderingRegistry.registerEntityRenderingHandler(EntitySatellitePod.class, new RenderDropship());
      RenderingRegistry.registerEntityRenderingHandler(EntityBobmazon.class, new RenderMinerRocket());
      RenderingRegistry.registerEntityRenderingHandler(EntityTom.class, new RenderTom());
      RenderingRegistry.registerEntityRenderingHandler(EntityChopperMine.class, new RenderChopperMine());
      RenderingRegistry.registerEntityRenderingHandler(EntityRubble.class, new RenderRubble());
      RenderingRegistry.registerEntityRenderingHandler(EntityShrapnel.class, new RenderShrapnel());
      RenderingRegistry.registerEntityRenderingHandler(EntityFireworks.class, new RenderShrapnel());
      RenderingRegistry.registerEntityRenderingHandler(EntityEMP.class, new RenderEmpty());
      RenderingRegistry.registerEntityRenderingHandler(EntityRBMKDebris.class, new RenderRBMKDebris());
      RenderingRegistry.registerEntityRenderingHandler(EntityZirnoxDebris.class, new RenderZirnoxDebris());
      RenderingRegistry.registerEntityRenderingHandler(EntityArtilleryShell.class, new RenderArtilleryShell());
      RenderingRegistry.registerEntityRenderingHandler(EntityArtilleryRocket.class, new RenderArtilleryRocket());
      RenderingRegistry.registerEntityRenderingHandler(EntityCog.class, new RenderCog());
      RenderingRegistry.registerEntityRenderingHandler(EntitySawblade.class, new RenderSawblade());
      RenderingRegistry.registerEntityRenderingHandler(EntityCoin.class, new RenderCoin());
      RenderingRegistry.registerEntityRenderingHandler(EntityChemical.class, new RenderChemical());
      RenderingRegistry.registerEntityRenderingHandler(EntityMist.class, new RenderMist());
      RenderingRegistry.registerEntityRenderingHandler(EntityFireLingering.class, new RenderMist());
      RenderingRegistry.registerEntityRenderingHandler(EntityWaypoint.class, new RenderMist());
      RenderingRegistry.registerEntityRenderingHandler(EntityAcidBomb.class, new RenderSnowball(Items.slime_ball));
      RenderingRegistry.registerEntityRenderingHandler(EntityGrenadeBouncyGeneric.class, new RenderGenericGrenade());
      RenderingRegistry.registerEntityRenderingHandler(EntityDisperserCanister.class, new RenderGenericGrenade());
      RenderingRegistry.registerEntityRenderingHandler(EntityGrenadeUniversal.class, new RenderGrenadeUniversal());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileCustom.class, new RenderMissileCustom());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier1.EntityMissileGeneric.class, new RenderMissileGeneric());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier1.EntityMissileDecoy.class, new RenderMissileGeneric());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileStealth.class, new RenderMissileGeneric());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileAntiBallistic.class, new RenderMissileGeneric());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier1.EntityMissileIncendiary.class, new RenderMissileGeneric());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier1.EntityMissileCluster.class, new RenderMissileGeneric());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier1.EntityMissileBunkerBuster.class, new RenderMissileGeneric());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier2.EntityMissileStrong.class, new RenderMissileStrong());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier2.EntityMissileIncendiaryStrong.class, new RenderMissileStrong());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier2.EntityMissileClusterStrong.class, new RenderMissileStrong());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier2.EntityMissileBusterStrong.class, new RenderMissileStrong());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier2.EntityMissileEMPStrong.class, new RenderMissileStrong());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier3.EntityMissileBurst.class, new RenderMissileHuge());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier3.EntityMissileInferno.class, new RenderMissileHuge());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier3.EntityMissileRain.class, new RenderMissileHuge());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier3.EntityMissileDrill.class, new RenderMissileHuge());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier4.EntityMissileNuclear.class, new RenderMissileNuclear());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier4.EntityMissileMirv.class, new RenderMissileNuclear());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier4.EntityMissileVolcano.class, new RenderMissileNuclear());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier4.EntityMissileDoomsday.class, new RenderMissileNuclear());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier4.EntityMissileDoomsdayRusted.class, new RenderMissileNuclear());
      RenderingRegistry.registerEntityRenderingHandler(EntityRocketSoyuz.class, new RenderSoyuz());
      RenderingRegistry.registerEntityRenderingHandler(EntityRocketLambda.class, new RenderLambdaRocket());
      RenderingRegistry.registerEntityRenderingHandler(EntitySoyuzCapsule.class, new RenderSoyuzCapsule());
      RenderingRegistry.registerEntityRenderingHandler(EntityParachuteCrate.class, new RenderParachuteCrate());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier0.EntityMissileTaint.class, new RenderMissileTaint());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier0.EntityMissileMicro.class, new RenderMissileTaint());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier0.EntityMissileBHole.class, new RenderMissileTaint());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier0.EntityMissileSchrabidium.class, new RenderMissileTaint());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier0.EntityMissileEMP.class, new RenderMissileTaint());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileShuttle.class, new RenderMissileShuttle());
      RenderingRegistry.registerEntityRenderingHandler(EntityMissileTier0.EntityMissileTest.class, new RenderMissileTaint());
      RenderingRegistry.registerEntityRenderingHandler(EntityCloudFleija.class, new RenderCloudFleija());
      RenderingRegistry.registerEntityRenderingHandler(EntityCloudFleijaRainbow.class, new RenderCloudRainbow());
      RenderingRegistry.registerEntityRenderingHandler(EntityCloudSolinium.class, new RenderCloudSolinium());
      RenderingRegistry.registerEntityRenderingHandler(EntityCloudTom.class, new RenderCloudTom());
      RenderingRegistry.registerEntityRenderingHandler(EntityFalloutRain.class, new RenderFallout());
      RenderingRegistry.registerEntityRenderingHandler(EntityBlackHole.class, new RenderBlackHole());
      RenderingRegistry.registerEntityRenderingHandler(EntityVortex.class, new RenderBlackHole());
      RenderingRegistry.registerEntityRenderingHandler(EntityRagingVortex.class, new RenderBlackHole());
      RenderingRegistry.registerEntityRenderingHandler(EntityQuasar.class, new RenderQuasar());
      RenderingRegistry.registerEntityRenderingHandler(EntityDeathBlast.class, new RenderDeathBlast());
      RenderingRegistry.registerEntityRenderingHandler(EntityOrbitalLaser.class, new RenderOrbitalLaser());
      RenderingRegistry.registerEntityRenderingHandler(EntitySpear.class, new RenderSpear());
      RenderingRegistry.registerEntityRenderingHandler(EntityNukeTorex.class, new RenderTorex());
      RenderingRegistry.registerEntityRenderingHandler(EntityMinecartTest.class, new RenderMinecartTest());
      RenderingRegistry.registerEntityRenderingHandler(EntityMinecartCrate.class, new RenderMinecart());
      RenderingRegistry.registerEntityRenderingHandler(EntityMinecartNTM.class, new RenderNeoCart());
      RenderingRegistry.registerEntityRenderingHandler(EntityBoatRubber.class, new RenderBoatRubber());
      RenderingRegistry.registerEntityRenderingHandler(EntityRailCarRidable.SeatDummyEntity.class, new RenderEmpty());
      RenderingRegistry.registerEntityRenderingHandler(EntityRailCarBase.BoundingBoxDummyEntity.class, new RenderEmpty());
      RenderingRegistry.registerEntityRenderingHandler(TrainCargoTram.class, new RenderTrainCargoTram());
      RenderingRegistry.registerEntityRenderingHandler(TrainCargoTramTrailer.class, new RenderTrainCargoTramTrailer());
      RenderingRegistry.registerEntityRenderingHandler(EntityMovingItem.class, new RenderMovingItem());
      RenderingRegistry.registerEntityRenderingHandler(EntityMovingPackage.class, new RenderMovingPackage());
      RenderingRegistry.registerEntityRenderingHandler(EntityTNTPrimedBase.class, new RenderTNTPrimedBase());
      RenderingRegistry.registerEntityRenderingHandler(EntityDeliveryDrone.class, new RenderDeliveryDrone());
      RenderingRegistry.registerEntityRenderingHandler(EntityRequestDrone.class, new RenderDeliveryDrone());
      RenderingRegistry.registerEntityRenderingHandler(EntityFallingBlockNT.class, new RenderFallingBlockNT());
      RenderingRegistry.registerEntityRenderingHandler(
         EntityCreeperNuclear.class, new RenderCreeperUniversal("hbm:textures/entity/creeper.png", "hbm:textures/entity/creeper_armor.png").setSwellMod(5.0F)
      );
      RenderingRegistry.registerEntityRenderingHandler(
         EntityCreeperTainted.class, new RenderCreeperUniversal("hbm:textures/entity/creeper_tainted.png", "hbm:textures/entity/creeper_armor_taint.png")
      );
      RenderingRegistry.registerEntityRenderingHandler(
         EntityCreeperPhosgene.class, new RenderCreeperUniversal("hbm:textures/entity/creeper_phosgene.png", "textures/entity/creeper/creeper_armor.png")
      );
      RenderingRegistry.registerEntityRenderingHandler(
         EntityCreeperVolatile.class, new RenderCreeperUniversal("hbm:textures/entity/creeper_volatile.png", "textures/entity/creeper/creeper_armor.png")
      );
      RenderingRegistry.registerEntityRenderingHandler(
         EntityCreeperGold.class, new RenderCreeperUniversal("hbm:textures/entity/creeper_gold.png", "textures/entity/creeper/creeper_armor.png")
      );
      RenderingRegistry.registerEntityRenderingHandler(EntityHunterChopper.class, new RenderHunterChopper());
      RenderingRegistry.registerEntityRenderingHandler(EntityCyberCrab.class, new RenderCyberCrab());
      RenderingRegistry.registerEntityRenderingHandler(EntityTeslaCrab.class, new RenderTeslaCrab());
      RenderingRegistry.registerEntityRenderingHandler(EntityTaintCrab.class, new RenderTaintCrab());
      RenderingRegistry.registerEntityRenderingHandler(EntityMaskMan.class, new RenderMaskMan());
      RenderingRegistry.registerEntityRenderingHandler(EntityBOTPrimeHead.class, new RenderWormHead());
      RenderingRegistry.registerEntityRenderingHandler(EntityBOTPrimeBody.class, new RenderWormBody());
      RenderingRegistry.registerEntityRenderingHandler(EntityDuck.class, new RenderDuck(new ModelChicken(), 0.3F));
      RenderingRegistry.registerEntityRenderingHandler(EntityQuackos.class, new RenderQuacc(new ModelChicken(), 7.5F));
      RenderingRegistry.registerEntityRenderingHandler(EntityFBI.class, new RenderFBI());
      RenderingRegistry.registerEntityRenderingHandler(EntityRADBeast.class, new RenderRADBeast());
      RenderingRegistry.registerEntityRenderingHandler(EntityBlockSpider.class, new RenderBlockSpider());
      RenderingRegistry.registerEntityRenderingHandler(EntityUFO.class, new RenderUFO());
      RenderingRegistry.registerEntityRenderingHandler(EntitySiegeCraft.class, new RenderSiegeCraft());
      RenderingRegistry.registerEntityRenderingHandler(EntitySiegeTunneler.class, new RenderSiegeTunneler());
      RenderingRegistry.registerEntityRenderingHandler(EntityGhost.class, new RenderGhost());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphid.class, new RenderGlyphid());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphidBrawler.class, new RenderGlyphid());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphidBehemoth.class, new RenderGlyphid());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphidBrenda.class, new RenderGlyphid());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphidBombardier.class, new RenderGlyphid());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphidBlaster.class, new RenderGlyphid());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphidScout.class, new RenderGlyphid());
      RenderingRegistry.registerEntityRenderingHandler(EntityGlyphidNuclear.class, new RenderGlyphidNuclear());
      RenderingRegistry.registerEntityRenderingHandler(EntityParasiteMaggot.class, new RenderMaggot());
      RenderingRegistry.registerEntityRenderingHandler(EntityFBIDrone.class, new RenderDrone());
      RenderingRegistry.registerEntityRenderingHandler(EntityPlasticBag.class, new RenderPlasticBag());
      RenderingRegistry.registerEntityRenderingHandler(EntityPigeon.class, new RenderPigeon(new ModelPigeon(), 0.3F));
      RenderingRegistry.registerEntityRenderingHandler(EntityDummy.class, new RenderDummy());
      RenderingRegistry.registerEntityRenderingHandler(EntityUndeadSoldier.class, new RenderUndeadSoldier());
      RenderingRegistry.registerEntityRenderingHandler(
         EntityChlorineFX.class,
         new MultiCloudRenderer(
            new Item[]{
               ModItems.chlorine1,
               ModItems.chlorine2,
               ModItems.chlorine3,
               ModItems.chlorine4,
               ModItems.chlorine5,
               ModItems.chlorine6,
               ModItems.chlorine7,
               ModItems.chlorine8
            }
         )
      );
      RenderingRegistry.registerEntityRenderingHandler(
         EntityPinkCloudFX.class,
         new MultiCloudRenderer(new Item[]{ModItems.pc1, ModItems.pc2, ModItems.pc3, ModItems.pc4, ModItems.pc5, ModItems.pc6, ModItems.pc7, ModItems.pc8})
      );
      RenderingRegistry.registerEntityRenderingHandler(
         EntityCloudFX.class,
         new MultiCloudRenderer(
            new Item[]{ModItems.cloud1, ModItems.cloud2, ModItems.cloud3, ModItems.cloud4, ModItems.cloud5, ModItems.cloud6, ModItems.cloud7, ModItems.cloud8}
         )
      );
      RenderingRegistry.registerEntityRenderingHandler(
         EntityOrangeFX.class,
         new MultiCloudRenderer(
            new Item[]{
               ModItems.orange1, ModItems.orange2, ModItems.orange3, ModItems.orange4, ModItems.orange5, ModItems.orange6, ModItems.orange7, ModItems.orange8
            }
         )
      );
      RenderingRegistry.registerEntityRenderingHandler(EntityFogFX.class, new FogRenderer());
      RenderingRegistry.registerEntityRenderingHandler(EntityEMPBlast.class, new RenderEMPBlast());
   }

   @Override
   public void registerBlockRenderer() {
      RenderingRegistry.registerBlockHandler(new RenderISBRHUniversal());
      RenderingRegistry.registerBlockHandler(new RenderScaffoldBlock());
      RenderingRegistry.registerBlockHandler(new RenderTapeBlock());
      RenderingRegistry.registerBlockHandler(new RenderSteelBeam());
      RenderingRegistry.registerBlockHandler(new RenderSteelWall());
      RenderingRegistry.registerBlockHandler(new RenderSteelCorner());
      RenderingRegistry.registerBlockHandler(new RenderBarrel());
      RenderingRegistry.registerBlockHandler(new RenderFence());
      RenderingRegistry.registerBlockHandler(new RenderBarbedWire());
      RenderingRegistry.registerBlockHandler(new RenderAntennaTop());
      RenderingRegistry.registerBlockHandler(new RenderConserve());
      RenderingRegistry.registerBlockHandler(new RenderConveyor());
      RenderingRegistry.registerBlockHandler(new RenderConveyorChute());
      RenderingRegistry.registerBlockHandler(new RenderConveyorLift());
      RenderingRegistry.registerBlockHandler(new RenderRTGBlock());
      RenderingRegistry.registerBlockHandler(new RenderSpikeBlock());
      RenderingRegistry.registerBlockHandler(new RenderChain());
      RenderingRegistry.registerBlockHandler(new RenderMirror());
      RenderingRegistry.registerBlockHandler(new RenderGrate());
      RenderingRegistry.registerBlockHandler(new RenderPipe());
      RenderingRegistry.registerBlockHandler(new RenderBattery());
      RenderingRegistry.registerBlockHandler(new RenderAnvil());
      RenderingRegistry.registerBlockHandler(new RenderCable());
      RenderingRegistry.registerBlockHandler(new RenderCableClassic());
      RenderingRegistry.registerBlockHandler(new RenderTestPipe());
      RenderingRegistry.registerBlockHandler(new RenderBlockCT());
      RenderingRegistry.registerBlockHandler(new RenderDetCord());
      RenderingRegistry.registerBlockHandler(new RenderBlockMultipass());
      RenderingRegistry.registerBlockHandler(new RenderBlockSideRotation());
      RenderingRegistry.registerBlockHandler(new RenderDiode());
      RenderingRegistry.registerBlockHandler(new RenderBoxDuct());
      RenderingRegistry.registerBlockHandler(new RenderBlockDecoModel(ModBlocks.deco_computer.getRenderType(), ResourceManager.deco_computer));
      RenderingRegistry.registerBlockHandler(new RenderReeds());
      RenderingRegistry.registerBlockHandler(new RenderHangingVine());
      RenderingRegistry.registerBlockHandler(new RenderRTTY());
      RenderingRegistry.registerBlockHandler(new RenderDiFurnaceExtension());
      RenderingRegistry.registerBlockHandler(new RenderSplitter());
      RenderingRegistry.registerBlockHandler(new RenderCapacitor());
      RenderingRegistry.registerBlockHandler(new RenderPedestal());
      RenderingRegistry.registerBlockHandler(new RenderLight());
      RenderingRegistry.registerBlockHandler(new RenderCRT());
      RenderingRegistry.registerBlockHandler(new RenderToaster());
      RenderingRegistry.registerBlockHandler(new RenderPartitioner());
      RenderingRegistry.registerBlockHandler(new RenderPneumoTube());
      RenderingRegistry.registerBlockHandler(new RenderFoundryBasin());
      RenderingRegistry.registerBlockHandler(new RenderFoundryMold());
      RenderingRegistry.registerBlockHandler(new RenderFoundryChannel());
      RenderingRegistry.registerBlockHandler(new RenderFoundryTank());
      RenderingRegistry.registerBlockHandler(new RenderFoundryOutlet());
      RenderingRegistry.registerBlockHandler(new RenderRail());
      RenderingRegistry.registerBlockHandler(new RenderBlockRotated(ModBlocks.charge_dynamite.getRenderType(), ResourceManager.charge_dynamite));
      RenderingRegistry.registerBlockHandler(new RenderBlockRotated(ModBlocks.charge_c4.getRenderType(), ResourceManager.charge_c4));
      RenderingRegistry.registerBlockHandler(new RenderRBMKRod());
      RenderingRegistry.registerBlockHandler(new RenderRBMKReflector());
      RenderingRegistry.registerBlockHandler(new RenderRBMKControl());
      RenderingRegistry.registerBlockHandler(new RenderPribris());
      RenderingRegistry.registerBlockHandler(new RenderBlockWand());
   }

   @Override
   public void registerMissileItems() {
      MissilePart.registerAllParts();

      for (Entry pair : MissilePart.parts.entrySet()) {
         MissilePart part = (MissilePart)pair.getValue();
         MinecraftForgeClient.registerItemRenderer(part.part, new ItemRenderMissilePart(part));
      }

      MinecraftForgeClient.registerItemRenderer(ModItems.missile_custom, new ItemRenderMissile());
   }

   @Override
   public void effectNT(NBTTagCompound data) {
      World world = Minecraft.getMinecraft().theWorld;
      if (world != null) {
         TextureManager man = Minecraft.getMinecraft().renderEngine;
         EntityPlayer player = Minecraft.getMinecraft().thePlayer;
         int particleSetting = Minecraft.getMinecraft().gameSettings.particleSetting;
         Random rand = world.rand;
         String type = data.getString("type");
         double x = data.getDouble("posX");
         double y = data.getDouble("posY");
         double z = data.getDouble("posZ");
         if (ParticleCreators.particleCreators.containsKey(type)) {
            ParticleCreators.particleCreators.get(type).makeParticle(world, player, man, rand, x, y, z, data);
         } else {
            if ("waterSplash".equals(type)) {
               for (int i = 0; i < 10; i++) {
                  net.minecraft.client.particle.EntityCloudFX smoke = new net.minecraft.client.particle.EntityCloudFX(
                     world, x + world.rand.nextGaussian(), y + world.rand.nextGaussian(), z + world.rand.nextGaussian(), 0.0, 0.0, 0.0
                  );
                  Minecraft.getMinecraft().effectRenderer.addEffect(smoke);
               }
            }

            if ("cloudFX2".equals(type)) {
               net.minecraft.client.particle.EntityCloudFX smoke = new net.minecraft.client.particle.EntityCloudFX(world, x, y, z, 0.0, 0.1, 0.0);
               Minecraft.getMinecraft().effectRenderer.addEffect(smoke);
            }

            if ("ABMContrail".equals(type)) {
               ParticleContrail contrail = new ParticleContrail(man, world, x, y, z);
               Minecraft.getMinecraft().effectRenderer.addEffect(contrail);
            }

            if ("launchSmoke".equals(type)) {
               ParticleSmokePlume contrail = new ParticleSmokePlume(man, world, x, y, z);
               contrail.motionX = data.getDouble("moX");
               contrail.motionY = data.getDouble("moY");
               contrail.motionZ = data.getDouble("moZ");
               Minecraft.getMinecraft().effectRenderer.addEffect(contrail);
            }

            if ("exKerosene".equals(type)) {
               ParticleContrail contrail = new ParticleContrail(man, world, x, y, z, 0.0F, 0.0F, 0.0F, 1.0F);
               Minecraft.getMinecraft().effectRenderer.addEffect(contrail);
            }

            if ("exSolid".equals(type)) {
               ParticleContrail contrail = new ParticleContrail(man, world, x, y, z, 0.3F, 0.2F, 0.05F, 1.0F);
               Minecraft.getMinecraft().effectRenderer.addEffect(contrail);
            }

            if ("exHydrogen".equals(type)) {
               ParticleContrail contrail = new ParticleContrail(man, world, x, y, z, 0.7F, 0.7F, 0.7F, 1.0F);
               Minecraft.getMinecraft().effectRenderer.addEffect(contrail);
            }

            if ("exBalefire".equals(type)) {
               ParticleContrail contrail = new ParticleContrail(man, world, x, y, z, 0.2F, 0.7F, 0.2F, 1.0F);
               Minecraft.getMinecraft().effectRenderer.addEffect(contrail);
            }

            if ("radFog".equals(type)) {
               ParticleRadiationFog contrail = new ParticleRadiationFog(man, world, x, y, z);
               Minecraft.getMinecraft().effectRenderer.addEffect(contrail);
            }

            if ("missileContrail".equals(type)) {
               if (Vec3.createVectorHelper(player.posX - x, player.posY - y, player.posZ - z).lengthVector() > 350.0) {
                  return;
               }

               float scale = data.hasKey("scale") ? data.getFloat("scale") : 1.0F;
               double mX = data.getDouble("moX");
               double mY = data.getDouble("moY");
               double mZ = data.getDouble("moZ");
               ParticleRocketFlame fx = new ParticleRocketFlame(man, world, x, y, z).setScale(scale);
               fx.motionX = mX;
               fx.motionY = mY;
               fx.motionZ = mZ;
               if (data.hasKey("maxAge")) {
                  fx.setMaxAge(data.getInteger("maxAge"));
               }

               Minecraft.getMinecraft().effectRenderer.addEffect(fx);
            }

            if ("smoke".equals(type)) {
               String mode = data.getString("mode");
               int count = Math.max(1, data.getInteger("count"));
               if ("cloud".equals(mode)) {
                  for (int i = 0; i < count; i++) {
                     ParticleExSmoke fx = new ParticleExSmoke(man, world, x, y, z);
                     fx.motionY = rand.nextGaussian() * (1 + count / 100);
                     fx.motionX = rand.nextGaussian() * (1 + count / 150);
                     fx.motionZ = rand.nextGaussian() * (1 + count / 150);
                     if (rand.nextBoolean()) {
                        fx.motionY = Math.abs(fx.motionY);
                     }

                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                  }
               }

               if ("radial".equals(mode)) {
                  for (int i = 0; i < count; i++) {
                     ParticleExSmoke fx = new ParticleExSmoke(man, world, x, y, z);
                     fx.motionY = rand.nextGaussian() * (1 + count / 50);
                     fx.motionX = rand.nextGaussian() * (1 + count / 50);
                     fx.motionZ = rand.nextGaussian() * (1 + count / 50);
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                  }
               }

               if ("radialDigamma".equals(mode)) {
                  Vec3 vec = Vec3.createVectorHelper(2.0, 0.0, 0.0);
                  vec.rotateAroundY(rand.nextFloat() * (float) Math.PI * 2.0F);

                  for (int i = 0; i < count; i++) {
                     ParticleDigammaSmoke fx = new ParticleDigammaSmoke(man, world, x, y, z);
                     fx.motionY = 0.0;
                     fx.motionX = vec.xCoord;
                     fx.motionZ = vec.zCoord;
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                     vec.rotateAroundY((float) (Math.PI * 2) / count);
                  }
               }

               if ("shock".equals(mode)) {
                  double strength = data.getDouble("strength");
                  Vec3 vec = Vec3.createVectorHelper(strength, 0.0, 0.0);
                  vec.rotateAroundY(rand.nextInt(360));

                  for (int i = 0; i < count; i++) {
                     ParticleExSmoke fx = new ParticleExSmoke(man, world, x, y, z);
                     fx.motionY = 0.0;
                     fx.motionX = vec.xCoord;
                     fx.motionZ = vec.zCoord;
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                     vec.rotateAroundY((float) (Math.PI * 2) / count);
                  }
               }

               if ("shockRand".equals(mode)) {
                  double strength = data.getDouble("strength");
                  Vec3 vec = Vec3.createVectorHelper(strength, 0.0, 0.0);
                  vec.rotateAroundY(rand.nextInt(360));

                  for (int i = 0; i < count; i++) {
                     double r = rand.nextDouble();
                     ParticleExSmoke fx = new ParticleExSmoke(man, world, x, y, z);
                     fx.motionY = 0.0;
                     fx.motionX = vec.xCoord * r;
                     fx.motionZ = vec.zCoord * r;
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                     vec.rotateAroundY(360 / count);
                  }
               }

               if ("wave".equals(mode)) {
                  double strength = data.getDouble("range");
                  Vec3 vec = Vec3.createVectorHelper(strength, 0.0, 0.0);

                  for (int i = 0; i < count; i++) {
                     vec.rotateAroundY((float)Math.toRadians(rand.nextFloat() * 360.0F));
                     ParticleExSmoke fx = new ParticleExSmoke(man, world, x + vec.xCoord, y, z + vec.zCoord);
                     fx.maxAge = 50;
                     fx.motionY = 0.0;
                     fx.motionX = 0.0;
                     fx.motionZ = 0.0;
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                     vec.rotateAroundY(360 / count);
                  }
               }

               if ("foamSplash".equals(mode)) {
                  double strength = data.getDouble("range");
                  Vec3 vec = Vec3.createVectorHelper(strength, 0.0, 0.0);

                  for (int i = 0; i < count; i++) {
                     vec.rotateAroundY((float)Math.toRadians(rand.nextFloat() * 360.0F));
                     ParticleFoam fx = new ParticleFoam(man, world, x + vec.xCoord, y, z + vec.zCoord);
                     fx.maxAge = 50;
                     fx.motionY = 0.0;
                     fx.motionX = 0.0;
                     fx.motionZ = 0.0;
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                     vec.rotateAroundY(360 / count);
                  }
               }
            }

            if ("exhaust".equals(type)) {
               String modex = data.getString("mode");
               int countx = Math.max(1, data.getInteger("count"));
               double width = data.getDouble("width");
               if (Vec3.createVectorHelper(player.posX - x, player.posY - y, player.posZ - z).lengthVector() > 350.0) {
                  return;
               }

               if ("soyuz".equals(modex)) {
                  for (int i = 0; i < countx; i++) {
                     ParticleRocketFlame fx = new ParticleRocketFlame(man, world, x + rand.nextGaussian() * width, y, z + rand.nextGaussian() * width);
                     fx.motionY = -0.75 + rand.nextDouble() * 0.5;
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                  }
               }

               if ("lambda".equals(modex)) {
                  for (int i = 0; i < countx; i++) {
                     ParticleRocketFlame fx = new ParticleRocketFlame(man, world, x + rand.nextGaussian() * width, y, z + rand.nextGaussian() * width)
                        .setScale(1.5F);
                     fx.motionY = -1.0 + rand.nextDouble() * 0.25;
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                  }
               }

               if ("meteor".equals(modex)) {
                  for (int i = 0; i < countx; i++) {
                     ParticleRocketFlame fx = new ParticleRocketFlame(
                        man, world, x + rand.nextGaussian() * width, y + rand.nextGaussian() * width, z + rand.nextGaussian() * width
                     );
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                  }
               }
            }

            if ("fireworks".equals(type)) {
               int color = data.getInteger("color");
               char c = (char)data.getInteger("char");
               ParticleLetter fx = new ParticleLetter(world, x, y, z, color, c);
               Minecraft.getMinecraft().effectRenderer.addEffect(fx);

               for (int i = 0; i < 50; i++) {
                  EntityFireworkSparkFX blast = new EntityFireworkSparkFX(
                     world,
                     x,
                     y,
                     z,
                     0.4 * world.rand.nextGaussian(),
                     0.4 * world.rand.nextGaussian(),
                     0.4 * world.rand.nextGaussian(),
                     Minecraft.getMinecraft().effectRenderer
                  );
                  blast.setColour(color);
                  Minecraft.getMinecraft().effectRenderer.addEffect(blast);
               }
            }

            if ("vanillaburst".equals(type)) {
               double motion = data.getDouble("motion");

               for (int i = 0; i < data.getInteger("count"); i++) {
                  double mX = rand.nextGaussian() * motion;
                  double mY = rand.nextGaussian() * motion;
                  double mZ = rand.nextGaussian() * motion;
                  EntityFX fx = null;
                  if ("flame".equals(data.getString("mode"))) {
                     fx = new EntityFlameFX(world, x, y, z, mX, mY, mZ);
                  }

                  if ("cloud".equals(data.getString("mode"))) {
                     fx = new net.minecraft.client.particle.EntityCloudFX(world, x, y, z, mX, mY, mZ);
                  }

                  if ("reddust".equals(data.getString("mode"))) {
                     fx = new EntityReddustFX(world, x, y, z, 0.0F, 0.0F, 0.0F);
                     fx.motionX = mX;
                     fx.motionY = mY;
                     fx.motionZ = mZ;
                  }

                  if ("bluedust".equals(data.getString("mode"))) {
                     fx = new EntityReddustFX(world, x, y, z, 0.01F, 0.01F, 1.0F);
                  }

                  if ("greendust".equals(data.getString("mode"))) {
                     fx = new EntityReddustFX(world, x, y, z, 0.01F, 0.5F, 0.1F);
                  }

                  if ("blockdust".equals(data.getString("mode"))) {
                     Block b = Block.getBlockById(data.getInteger("block"));
                     int m = data.getByte("meta");
                     fx = new EntityBlockDustFX(world, x, y, z, mX, mY + 0.2, mZ, b, m);
                     ReflectionHelper.setPrivateValue(EntityFX.class, fx, 50 + rand.nextInt(50), new String[]{"particleMaxAge", "field_70547_e"});
                  }

                  if (fx != null) {
                     Minecraft.getMinecraft().effectRenderer.addEffect(fx);
                  }
               }
            }

            if ("vanillaExt".equals(type)) {
               double mXx = data.getDouble("mX");
               double mYx = data.getDouble("mY");
               double mZx = data.getDouble("mZ");
               EntityFX fxx = null;
               if ("flame".equals(data.getString("mode"))) {
                  fxx = new EntityFlameFX(world, x, y, z, mXx, mYx, mZx);
               }

               if ("smoke".equals(data.getString("mode"))) {
                  fxx = new EntitySmokeFX(world, x, y, z, mXx, mYx, mZx);
               }

               if ("volcano".equals(data.getString("mode"))) {
                  fxx = new EntitySmokeFX(world, x, y, z, mXx, mYx, mZx);
                  float scale = 100.0F;
                  ReflectionHelper.setPrivateValue(EntitySmokeFX.class, (EntitySmokeFX)fxx, scale, new String[]{"smokeParticleScale", "field_70587_a"});
                  ReflectionHelper.setPrivateValue(EntityFX.class, fxx, 200 + rand.nextInt(50), new String[]{"particleMaxAge", "field_70547_e"});
                  fxx.noClip = true;
                  fxx.motionY = 2.5 + rand.nextDouble();
                  fxx.motionX = rand.nextGaussian() * 0.2;
                  fxx.motionZ = rand.nextGaussian() * 0.2;
               }

               if ("cloud".equals(data.getString("mode"))) {
                  fxx = new net.minecraft.client.particle.EntityCloudFX(world, x, y, z, mXx, mYx, mZx);
                  if (data.hasKey("r")) {
                     float rng = rand.nextFloat() * 0.1F;
                     fxx.setRBGColorF(data.getFloat("r") + rng, data.getFloat("g") + rng, data.getFloat("b") + rng);
                     ReflectionHelper.setPrivateValue(
                        net.minecraft.client.particle.EntityCloudFX.class,
                        (net.minecraft.client.particle.EntityCloudFX)fxx,
                        7.5F,
                        new String[]{"field_70569_a"}
                     );
                     fxx.motionX = 0.0;
                     fxx.motionY = 0.0;
                     fxx.motionZ = 0.0;
                  }
               }

               if ("reddust".equals(data.getString("mode"))) {
                  fxx = new EntityReddustFX(world, x, y, z, (float)mXx, (float)mYx, (float)mZx);
               }

               if ("bluedust".equals(data.getString("mode"))) {
                  fxx = new EntityReddustFX(world, x, y, z, 0.01F, 0.01F, 1.0F);
               }

               if ("greendust".equals(data.getString("mode"))) {
                  fxx = new EntityReddustFX(world, x, y, z, 0.01F, 0.5F, 0.1F);
               }

               if ("fireworks".equals(data.getString("mode"))) {
                  fxx = new EntityFireworkSparkFX(world, x, y, z, 0.0, 0.0, 0.0, Minecraft.getMinecraft().effectRenderer);
               }

               if ("largeexplode".equals(data.getString("mode"))) {
                  fxx = new EntityLargeExplodeFX(man, world, x, y, z, data.getFloat("size"), 0.0, 0.0);
                  float r = 1.0F - rand.nextFloat() * 0.2F;
                  fxx.setRBGColorF(1.0F * r, 0.9F * r, 0.5F * r);

                  for (int i = 0; i < data.getByte("count"); i++) {
                     EntityExplodeFX sec = new EntityExplodeFX(world, x, y, z, 0.0, 0.0, 0.0);
                     float r2 = 1.0F - rand.nextFloat() * 0.5F;
                     sec.setRBGColorF(0.5F * r2, 0.5F * r2, 0.5F * r2);
                     sec.multipleParticleScaleBy(i + 1);
                     Minecraft.getMinecraft().effectRenderer.addEffect(sec);
                  }
               }

               if ("townaura".equals(data.getString("mode"))) {
                  fxx = new EntityAuraFX(world, x, y, z, 0.0, 0.0, 0.0);
                  float color = 0.5F + rand.nextFloat() * 0.5F;
                  fxx.setRBGColorF(0.8F * color, 0.9F * color, 1.0F * color);
                  fxx.setVelocity(mXx, mYx, mZx);
               }

               if ("blockdust".equals(data.getString("mode"))) {
                  Block b = Block.getBlockById(data.getInteger("block"));
                  byte meta = data.getByte("meta");
                  fxx = new EntityBlockDustFX(world, x, y, z, mXx, mYx + 0.2, mZx, b, meta);
                  ReflectionHelper.setPrivateValue(EntityFX.class, fxx, 10 + rand.nextInt(20), new String[]{"particleMaxAge", "field_70547_e"});
                  fxx.setRBGColorF(0.8F, 0.8F, 0.8F);
               }

               if ("colordust".equals(data.getString("mode"))) {
                  Block b = Blocks.wool;
                  fxx = new EntityBlockDustFX(world, x, y, z, mXx, mYx + 0.2, mZx, b, 0);
                  fxx.setRBGColorF(data.getFloat("r"), data.getFloat("g"), data.getFloat("b"));
                  ReflectionHelper.setPrivateValue(EntityFX.class, fxx, 10 + rand.nextInt(20), new String[]{"particleMaxAge", "field_70547_e"});
               }

               if (fxx != null) {
                  if (data.getBoolean("noclip")) {
                     fxx.noClip = true;
                  }

                  if (data.getInteger("overrideAge") > 0) {
                     ReflectionHelper.setPrivateValue(EntityFX.class, fxx, data.getInteger("overrideAge"), new String[]{"particleMaxAge", "field_70547_e"});
                  }

                  Minecraft.getMinecraft().effectRenderer.addEffect(fxx);
               }
            }

            if ("vanilla".equals(type)) {
               double mXxx = data.getDouble("mX");
               double mYxx = data.getDouble("mY");
               double mZxx = data.getDouble("mZ");
               world.spawnParticle(data.getString("mode"), x, y, z, mXxx, mYxx, mZxx);
            }

            if ("jetpack".equals(type)) {
               if (particleSetting == 2) {
                  return;
               }

               Entity ent = world.getEntityByID(data.getInteger("player"));
               if (ent instanceof EntityPlayer) {
                  EntityPlayer p = (EntityPlayer)ent;
                  Vec3 vec = Vec3.createVectorHelper(0.0, 0.0, -0.25);
                  Vec3 offset = Vec3.createVectorHelper(0.125, 0.0, 0.0);
                  float angle = (float)(-Math.toRadians(p.rotationYawHead - (p.rotationYawHead - p.renderYawOffset)));
                  vec.rotateAroundY(angle);
                  offset.rotateAroundY(angle);
                  double ix = p.posX + vec.xCoord;
                  double iy = p.posY + p.eyeHeight - 1.0;
                  double iz = p.posZ + vec.zCoord;
                  double ox = offset.xCoord;
                  double oz = offset.zCoord;
                  double moX = 0.0;
                  double moY = 0.0;
                  double moZ = 0.0;
                  int modexx = data.getInteger("mode");
                  if (modexx == 0) {
                     moY -= 0.2;
                  }

                  if (modexx == 1) {
                     Vec3 look = p.getLookVec();
                     moX -= look.xCoord * 0.1;
                     moY -= look.yCoord * 0.1;
                     moZ -= look.zCoord * 0.1;
                  }

                  if (particleSetting == 0) {
                     Vec3 pos = Vec3.createVectorHelper(ix, iy, iz);
                     Vec3 thrust = Vec3.createVectorHelper(moX, moY, moZ);
                     thrust = thrust.normalize();
                     Vec3 target = pos.addVector(thrust.xCoord * 10.0, thrust.yCoord * 10.0, thrust.zCoord * 10.0);
                     MovingObjectPosition mop = player.worldObj.func_147447_a(pos, target, false, false, true);
                     if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.sideHit == 1) {
                        Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);
                        int meta = world.getBlockMetadata(mop.blockX, mop.blockY, mop.blockZ);
                        Vec3 delta = Vec3.createVectorHelper(ix - mop.hitVec.xCoord, iy - mop.hitVec.yCoord, iz - mop.hitVec.zCoord);
                        Vec3 vel = Vec3.createVectorHelper(0.75 - delta.lengthVector() * 0.075, 0.0, 0.0);

                        for (int i = 0; i < 10.0 - delta.lengthVector(); i++) {
                           vel.rotateAroundY(world.rand.nextFloat() * (float) Math.PI * 2.0F);
                           Minecraft.getMinecraft()
                              .effectRenderer
                              .addEffect(
                                 new EntityBlockDustFX(
                                    world, mop.hitVec.xCoord, mop.hitVec.yCoord + 0.1, mop.hitVec.zCoord, vel.xCoord, 0.1, vel.zCoord, b, meta
                                 )
                              );
                        }
                     }
                  }

                  double mX2 = BobMathUtil.safeClamp(p.motionX + moX * 2.0, -5.0, 5.0);
                  double mY2 = BobMathUtil.safeClamp(p.motionY + moY * 2.0, -5.0, 5.0);
                  double mZ2 = BobMathUtil.safeClamp(p.motionZ + moZ * 2.0, -5.0, 5.0);
                  double mX3 = BobMathUtil.safeClamp(p.motionX + moX * 2.0, -10.0, 10.0);
                  double mY3 = BobMathUtil.safeClamp(p.motionY + moY * 2.0, -10.0, 10.0);
                  double mZ3 = BobMathUtil.safeClamp(p.motionZ + moZ * 2.0, -10.0, 10.0);
                  Minecraft.getMinecraft().effectRenderer.addEffect(new EntityFlameFX(world, ix + ox, iy, iz + oz, mX2, mY2, mZ2));
                  Minecraft.getMinecraft().effectRenderer.addEffect(new EntityFlameFX(world, ix - ox, iy, iz - oz, mX2, mY2, mZ2));
                  if (particleSetting == 0) {
                     Minecraft.getMinecraft().effectRenderer.addEffect(new EntitySmokeFX(world, ix + ox, iy, iz + oz, mX3, mY3, mZ3));
                     Minecraft.getMinecraft().effectRenderer.addEffect(new EntitySmokeFX(world, ix - ox, iy, iz - oz, mX3, mY3, mZ3));
                  }
               }
            }

            if ("bnuuy".equals(type)) {
               if (particleSetting == 2) {
                  return;
               }

               Entity ent = world.getEntityByID(data.getInteger("player"));
               if (ent instanceof EntityPlayer) {
                  EntityPlayer px = (EntityPlayer)ent;
                  Vec3 vecx = Vec3.createVectorHelper(0.0, 0.0, -0.6);
                  Vec3 offsetx = Vec3.createVectorHelper(0.275, 0.0, 0.0);
                  float anglex = (float)(-Math.toRadians(px.rotationYawHead - (px.rotationYawHead - px.renderYawOffset)));
                  vecx.rotateAroundY(anglex);
                  offsetx.rotateAroundY(anglex);
                  double ixx = px.posX + vecx.xCoord;
                  double iyx = px.posY + px.eyeHeight - 1.0 + 0.4;
                  double izx = px.posZ + vecx.zCoord;
                  double oxx = offsetx.xCoord;
                  double ozx = offsetx.zCoord;
                  if (player.isSneaking()) {
                     iyx += 0.25;
                  }

                  vecx = vecx.normalize();
                  double mult = 0.025;
                  double mXxx = vecx.xCoord * mult;
                  double mZxx = vecx.zCoord * mult;

                  for (int i = 0; i < 2; i++) {
                     EntitySmokeFX fxxx = new EntitySmokeFX(world, ixx + oxx * (i == 0 ? -1 : 1), iyx, izx + ozx * (i == 0 ? -1 : 1), mXxx, 0.0, mZxx);
                     float scale = 0.5F;
                     ReflectionHelper.setPrivateValue(EntitySmokeFX.class, fxxx, scale, new String[]{"smokeParticleScale", "field_70587_a"});
                     Minecraft.getMinecraft().effectRenderer.addEffect(fxxx);
                  }
               }
            }

            if ("jetpack_bj".equals(type)) {
               if (particleSetting == 2) {
                  return;
               }

               Entity ent = world.getEntityByID(data.getInteger("player"));
               if (ent instanceof EntityPlayer) {
                  EntityPlayer px = (EntityPlayer)ent;
                  Vec3 vecx = Vec3.createVectorHelper(0.0, 0.0, -0.3125);
                  Vec3 offsetx = Vec3.createVectorHelper(0.125, 0.0, 0.0);
                  float anglex = (float)(-Math.toRadians(px.rotationYawHead - (px.rotationYawHead - px.renderYawOffset)));
                  vecx.rotateAroundY(anglex);
                  offsetx.rotateAroundY(anglex);
                  double ixx = px.posX + vecx.xCoord;
                  double iyx = px.posY + px.eyeHeight - 0.9375;
                  double izx = px.posZ + vecx.zCoord;
                  double oxx = offsetx.xCoord;
                  double ozx = offsetx.zCoord;
                  if (particleSetting == 0) {
                     Vec3 pos = Vec3.createVectorHelper(ixx, iyx, izx);
                     Vec3 thrust = Vec3.createVectorHelper(0.0, -1.0, 0.0);
                     Vec3 target = pos.addVector(thrust.xCoord * 10.0, thrust.yCoord * 10.0, thrust.zCoord * 10.0);
                     MovingObjectPosition mop = player.worldObj.func_147447_a(pos, target, false, false, true);
                     if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.sideHit == 1) {
                        Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);
                        int meta = world.getBlockMetadata(mop.blockX, mop.blockY, mop.blockZ);
                        Vec3 delta = Vec3.createVectorHelper(ixx - mop.hitVec.xCoord, iyx - mop.hitVec.yCoord, izx - mop.hitVec.zCoord);
                        Vec3 vel = Vec3.createVectorHelper(0.75 - delta.lengthVector() * 0.075, 0.0, 0.0);

                        for (int i = 0; i < 10.0 - delta.lengthVector(); i++) {
                           vel.rotateAroundY(world.rand.nextFloat() * (float) Math.PI * 2.0F);
                           Minecraft.getMinecraft()
                              .effectRenderer
                              .addEffect(
                                 new EntityBlockDustFX(
                                    world, mop.hitVec.xCoord, mop.hitVec.yCoord + 0.1, mop.hitVec.zCoord, vel.xCoord, 0.1, vel.zCoord, b, meta
                                 )
                              );
                        }
                     }
                  }

                  EntityReddustFX dust1 = new EntityReddustFX(world, ixx + oxx, iyx, izx + ozx, 0.8F, 0.5F, 1.0F);
                  EntityReddustFX dust2 = new EntityReddustFX(world, ixx - oxx, iyx, izx - ozx, 0.8F, 0.5F, 1.0F);
                  dust1.setVelocity(px.motionX, px.motionY, px.motionZ);
                  dust2.setVelocity(px.motionX, px.motionY, px.motionZ);
                  Minecraft.getMinecraft().effectRenderer.addEffect(dust1);
                  Minecraft.getMinecraft().effectRenderer.addEffect(dust2);
               }
            }

            if ("jetpack_dns".equals(type)) {
               if (particleSetting == 2) {
                  return;
               }

               Entity ent = world.getEntityByID(data.getInteger("player"));
               if (ent instanceof EntityPlayer) {
                  EntityPlayer px = (EntityPlayer)ent;
                  Vec3 offsetx = Vec3.createVectorHelper(0.125, 0.0, 0.0);
                  float anglex = (float)(-Math.toRadians(px.rotationYawHead - (px.rotationYawHead - px.renderYawOffset)));
                  offsetx.rotateAroundY(anglex);
                  double ixx = px.posX;
                  double iyx = px.posY - px.getYOffset() - 0.5;
                  double izx = px.posZ;
                  double oxx = offsetx.xCoord;
                  double ozx = offsetx.zCoord;
                  if (particleSetting == 0) {
                     Vec3 pos = Vec3.createVectorHelper(ixx, iyx, izx);
                     Vec3 thrust = Vec3.createVectorHelper(0.0, -1.0, 0.0);
                     Vec3 target = pos.addVector(thrust.xCoord * 10.0, thrust.yCoord * 10.0, thrust.zCoord * 10.0);
                     MovingObjectPosition mop = player.worldObj.func_147447_a(pos, target, false, false, true);
                     if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.sideHit == 1) {
                        Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);
                        int meta = world.getBlockMetadata(mop.blockX, mop.blockY, mop.blockZ);
                        Vec3 delta = Vec3.createVectorHelper(ixx - mop.hitVec.xCoord, iyx - mop.hitVec.yCoord, izx - mop.hitVec.zCoord);
                        Vec3 vel = Vec3.createVectorHelper(0.75 - delta.lengthVector() * 0.075, 0.0, 0.0);

                        for (int i = 0; i < 10.0 - delta.lengthVector(); i++) {
                           vel.rotateAroundY(world.rand.nextFloat() * (float) Math.PI * 2.0F);
                           Minecraft.getMinecraft()
                              .effectRenderer
                              .addEffect(
                                 new EntityBlockDustFX(
                                    world, mop.hitVec.xCoord, mop.hitVec.yCoord + 0.1, mop.hitVec.zCoord, vel.xCoord, 0.1, vel.zCoord, b, meta
                                 )
                              );
                        }
                     }
                  }

                  EntityReddustFX dust1 = new EntityReddustFX(world, ixx + oxx, iyx, izx + ozx, 0.01F, 1.0F, 1.0F);
                  EntityReddustFX dust2 = new EntityReddustFX(world, ixx - oxx, iyx, izx - ozx, 0.01F, 1.0F, 1.0F);
                  dust1.setVelocity(px.motionX, px.motionY, px.motionZ);
                  dust2.setVelocity(px.motionX, px.motionY, px.motionZ);
                  Minecraft.getMinecraft().effectRenderer.addEffect(dust1);
                  Minecraft.getMinecraft().effectRenderer.addEffect(dust2);
               }
            }

            if ("muke".equals(type)) {
               ParticleMukeWave wave = new ParticleMukeWave(man, world, x, y, z);
               ParticleMukeFlash flash = new ParticleMukeFlash(man, world, x, y, z, data.getBoolean("balefire"));
               Minecraft.getMinecraft().effectRenderer.addEffect(wave);
               Minecraft.getMinecraft().effectRenderer.addEffect(flash);
               player.hurtTime = 15;
               player.maxHurtTime = 15;
               player.attackedAtYaw = 0.0F;
            }

            if ("tinytot".equals(type)) {
               ParticleMukeWave wave = new ParticleMukeWave(man, world, x, y, z);
               Minecraft.getMinecraft().effectRenderer.addEffect(wave);

               for (double d = 0.0; d <= 1.6; d += 0.1) {
                  ParticleMukeCloud cloud = new ParticleMukeCloud(
                     man, world, x, y, z, rand.nextGaussian() * 0.05, d + rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.05
                  );
                  Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
               }

               for (int i = 0; i < 50; i++) {
                  ParticleMukeCloud cloud = new ParticleMukeCloud(
                     man, world, x, y + 0.5, z, rand.nextGaussian() * 0.5, rand.nextInt(5) == 0 ? 0.02 : 0.0, rand.nextGaussian() * 0.5
                  );
                  Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
               }

               for (int i = 0; i < 15; i++) {
                  double ixx = rand.nextGaussian() * 0.2;
                  double izx = rand.nextGaussian() * 0.2;
                  if (ixx * ixx + izx * izx > 0.75) {
                     ixx *= 0.5;
                     izx *= 0.5;
                  }

                  double iyx = 1.6 + (rand.nextDouble() * 2.0 - 1.0) * (0.75 - (ixx * ixx + izx * izx)) * 0.5;
                  ParticleMukeCloud cloud = new ParticleMukeCloud(man, world, x, y, z, ixx, iyx + rand.nextGaussian() * 0.02, izx);
                  Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
               }

               player.hurtTime = 15;
               player.maxHurtTime = 15;
               player.attackedAtYaw = 0.0F;
            }

            if ("ufo".equals(type)) {
               double motion = data.getDouble("motion");
               ParticleMukeCloud cloud = new ParticleMukeCloud(man, world, x, y, z, rand.nextGaussian() * motion, 0.0, rand.nextGaussian() * motion);
               Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
            }

            if ("bf".equals(type)) {
               ParticleMukeCloud cloud = new ParticleMukeCloudBF(man, world, x, y, z, 0.0, 0.0, 0.0);
               Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
            }

            if ("haze".equals(type)) {
               ParticleHaze fog = new ParticleHaze(man, world, x, y, z);
               Minecraft.getMinecraft().effectRenderer.addEffect(fog);
            }

            if ("plasmablast".equals(type)) {
               ParticlePlasmaBlast cloud = new ParticlePlasmaBlast(
                  man, world, x, y, z, data.getFloat("r"), data.getFloat("g"), data.getFloat("b"), data.getFloat("pitch"), data.getFloat("yaw")
               );
               cloud.setScale(data.getFloat("scale"));
               Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
            }

            if ("justTilt".equals(type)) {
               player.hurtTime = player.maxHurtTime = data.getInteger("time");
               player.attackedAtYaw = 0.0F;
            }

            if ("properJolt".equals(type)) {
               player.hurtTime = data.getInteger("time");
               player.maxHurtTime = data.getInteger("maxTime");
               player.attackedAtYaw = 0.0F;
            }

            if ("sweat".equals(type)) {
               Entity e = world.getEntityByID(data.getInteger("entity"));
               Block b = Block.getBlockById(data.getInteger("block"));
               int meta = data.getInteger("meta");
               if (e instanceof EntityLivingBase) {
                  for (int i = 0; i < data.getInteger("count"); i++) {
                     double ixx = e.boundingBox.minX - 0.2 + (e.boundingBox.maxX - e.boundingBox.minX + 0.4) * rand.nextDouble();
                     double iyx = e.boundingBox.minY + (e.boundingBox.maxY - e.boundingBox.minY + 0.2) * rand.nextDouble();
                     double izx = e.boundingBox.minZ - 0.2 + (e.boundingBox.maxZ - e.boundingBox.minZ + 0.4) * rand.nextDouble();
                     EntityFX fxxx = new EntityBlockDustFX(world, ixx, iyx, izx, 0.0, 0.0, 0.0, b, meta);
                     ReflectionHelper.setPrivateValue(EntityFX.class, fxxx, 150 + rand.nextInt(50), new String[]{"particleMaxAge", "field_70547_e"});
                     Minecraft.getMinecraft().effectRenderer.addEffect(fxxx);
                  }
               }
            }

            if ("vomit".equals(type)) {
               Entity e = world.getEntityByID(data.getInteger("entity"));
               int countxx = data.getInteger("count") / (particleSetting + 1);
               if (e instanceof EntityLivingBase) {
                  double ixx = e.posX;
                  double iyx = e.posY - e.getYOffset() + e.getEyeHeight() + (e instanceof EntityPlayer ? 1 : 0);
                  double izx = e.posZ;
                  Vec3 vecx = e.getLookVec();

                  for (int i = 0; i < countxx; i++) {
                     if ("normal".equals(data.getString("mode"))) {
                        EntityFX fxxx = new EntityBlockDustFX(
                           world,
                           ixx,
                           iyx,
                           izx,
                           (vecx.xCoord + rand.nextGaussian() * 0.2) * 0.2,
                           (vecx.yCoord + rand.nextGaussian() * 0.2) * 0.2,
                           (vecx.zCoord + rand.nextGaussian() * 0.2) * 0.2,
                           Blocks.stained_hardened_clay,
                           rand.nextBoolean() ? 5 : 13
                        );
                        ReflectionHelper.setPrivateValue(EntityFX.class, fxxx, 150 + rand.nextInt(50), new String[]{"particleMaxAge", "field_70547_e"});
                        Minecraft.getMinecraft().effectRenderer.addEffect(fxxx);
                     }

                     if ("blood".equals(data.getString("mode"))) {
                        EntityFX fxxx = new EntityBlockDustFX(
                           world,
                           ixx,
                           iyx,
                           izx,
                           (vecx.xCoord + rand.nextGaussian() * 0.2) * 0.2,
                           (vecx.yCoord + rand.nextGaussian() * 0.2) * 0.2,
                           (vecx.zCoord + rand.nextGaussian() * 0.2) * 0.2,
                           Blocks.redstone_block,
                           0
                        );
                        ReflectionHelper.setPrivateValue(EntityFX.class, fxxx, 150 + rand.nextInt(50), new String[]{"particleMaxAge", "field_70547_e"});
                        Minecraft.getMinecraft().effectRenderer.addEffect(fxxx);
                     }

                     if ("smoke".equals(data.getString("mode"))) {
                        EntityFX fxxx = new EntitySmokeFX(
                           world,
                           ixx,
                           iyx,
                           izx,
                           (vecx.xCoord + rand.nextGaussian() * 0.1) * 0.05,
                           (vecx.yCoord + rand.nextGaussian() * 0.1) * 0.05,
                           (vecx.zCoord + rand.nextGaussian() * 0.1) * 0.05,
                           0.2F
                        );
                        ReflectionHelper.setPrivateValue(EntityFX.class, fxxx, 10 + rand.nextInt(10), new String[]{"particleMaxAge", "field_70547_e"});
                        Minecraft.getMinecraft().effectRenderer.addEffect(fxxx);
                     }
                  }
               }
            }

            if ("radiation".equals(type)) {
               for (int i = 0; i < data.getInteger("count"); i++) {
                  EntityAuraFX flash = new EntityAuraFX(
                     world,
                     player.posX + rand.nextGaussian() * 4.0,
                     player.posY + rand.nextGaussian() * 2.0,
                     player.posZ + rand.nextGaussian() * 4.0,
                     0.0,
                     0.0,
                     0.0
                  );
                  flash.setRBGColorF(0.0F, 0.75F, 1.0F);
                  flash.setVelocity(rand.nextGaussian(), rand.nextGaussian(), rand.nextGaussian());
                  Minecraft.getMinecraft().effectRenderer.addEffect(flash);
               }
            }

            if ("schrabfog".equals(type)) {
               EntityAuraFX flash = new EntityAuraFX(world, x, y, z, 0.0, 0.0, 0.0);
               flash.setRBGColorF(0.0F, 1.0F, 1.0F);
               Minecraft.getMinecraft().effectRenderer.addEffect(flash);
            }

            if ("hadron".equals(type)) {
               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleHadron(man, world, x, y, z));
            }

            if ("rift".equals(type)) {
               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleRift(man, world, x, y, z));
            }

            if ("rbmkflame".equals(type)) {
               int maxAge = data.getInteger("maxAge");
               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleRBMKFlame(man, world, x, y, z, maxAge));
            }

            if ("rbmksteam".equals(type)) {
               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleRBMKSteam(man, world, x, y, z));
            }

            if ("rbmkmush".equals(type)) {
               float scale = data.getFloat("scale");
               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleRBMKMush(man, world, x, y, z, scale));
            }

            if ("tower".equals(type) && (particleSetting == 0 || particleSetting == 1 && rand.nextBoolean())) {
               ParticleCoolingTower fxxx = new ParticleCoolingTower(man, world, x, y, z);
               fxxx.setLift(data.getFloat("lift"));
               fxxx.setBaseScale(data.getFloat("base"));
               fxxx.setMaxScale(data.getFloat("max"));
               fxxx.setLife(data.getInteger("life") / (particleSetting + 1));
               if (data.hasKey("noWind")) {
                  fxxx.noWind();
               }

               if (data.hasKey("strafe")) {
                  fxxx.setStrafe(data.getFloat("strafe"));
               }

               if (data.hasKey("alpha")) {
                  fxxx.alphaMod(data.getFloat("alpha"));
               }

               if (data.hasKey("color")) {
                  Color color = new Color(data.getInteger("color"));
                  fxxx.setRBGColorF(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
               }

               Minecraft.getMinecraft().effectRenderer.addEffect(fxxx);
            }

            if ("splash".equals(type) && (particleSetting == 0 || particleSetting == 1 && rand.nextBoolean())) {
               ParticleSplash fxxxx = new ParticleSplash(man, world, x, y, z);
               if (data.hasKey("color")) {
                  Color color = new Color(data.getInteger("color"));
                  float f = 1.0F - rand.nextFloat() * 0.2F;
                  fxxxx.setRBGColorF(color.getRed() / 255.0F * f, color.getGreen() / 255.0F * f, color.getBlue() / 255.0F * f);
               }

               Minecraft.getMinecraft().effectRenderer.addEffect(fxxxx);
            }

            if ("fluidfill".equals(type)) {
               double mXxx = data.getDouble("mX");
               double mYxx = data.getDouble("mY");
               double mZxx = data.getDouble("mZ");
               EntityFX fxxxx = new EntityCritFX(world, x, y, z, mXxx, mYxx, mZxx);
               fxxxx.nextTextureIndexX();
               if (data.hasKey("color")) {
                  Color color = new Color(data.getInteger("color"));
                  fxxxx.setRBGColorF(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
               }

               Minecraft.getMinecraft().effectRenderer.addEffect(fxxxx);
            }

            if ("deadleaf".equals(type) && (particleSetting == 0 || particleSetting == 1 && rand.nextBoolean())) {
               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleDeadLeaf(man, world, x, y, z));
            }

            if ("tau".equals(type)) {
               boolean small = data.getBoolean("small");

               for (int i = 0; i < data.getByte("count"); i++) {
                  Minecraft.getMinecraft()
                     .effectRenderer
                     .addEffect(new ParticleSpark(world, x, y, z, rand.nextGaussian() * 0.05, 0.05, rand.nextGaussian() * 0.05).makeSmall(small));
               }

               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleHadron(man, world, x, y, z).makeSmall(small));
            }

            if ("vanish".equals(type)) {
               int ent = data.getInteger("ent");
               vanish(ent);
            }

            if ("giblets".equals(type)) {
               int ent = data.getInteger("ent");
               int gibType = data.getInteger("gibType");
               vanish(ent);
               Entity e = world.getEntityByID(ent);
               if (e == null) {
                  return;
               }

               float widthx = e.width;
               float height = e.height;
               int gW = (int)(widthx / 0.25F);
               int gH = (int)(height / 0.25F);
               int countxx = (int)(gW * 1.5 * gH);
               if (data.hasKey("cDiv")) {
                  countxx = (int)Math.ceil((double)countxx / data.getInteger("cDiv"));
               }

               boolean blowMeIntoTheGodDamnStratosphere = rand.nextInt(15) == 0;
               double mult = 1.0;
               if (blowMeIntoTheGodDamnStratosphere) {
                  mult *= 10.0;
               }

               for (int i = 0; i < countxx; i++) {
                  Minecraft.getMinecraft()
                     .effectRenderer
                     .addEffect(
                        new ParticleGiblet(
                           man, world, x, y, z, rand.nextGaussian() * 0.25 * mult, rand.nextDouble() * mult, rand.nextGaussian() * 0.25 * mult, gibType
                        )
                     );
               }
            }

            if ("amat".equals(type)) {
               Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleAmatFlash(world, x, y, z, data.getFloat("scale")));
            }

            if ("debug".equals(type)) {
               String t = data.getString("text");
               int color = data.getInteger("color");
               float scale = data.getFloat("scale");
               ParticleText text = new ParticleText(world, x, y, z, color, t);
               text.multipleParticleScaleBy(scale);
               Minecraft.getMinecraft().effectRenderer.addEffect(text);
            }

            if ("debugline".equals(type)) {
               double mXxx = data.getDouble("mX");
               double mYxx = data.getDouble("mY");
               double mZxx = data.getDouble("mZ");
               int color = data.getInteger("color");
               ParticleDebugLine text = new ParticleDebugLine(world, x, y, z, mXxx, mYxx, mZxx, color);
               Minecraft.getMinecraft().effectRenderer.addEffect(text);
            }

            if ("debugdrone".equals(type)) {
               Item held = player.getHeldItem() == null ? null : player.getHeldItem().getItem();
               if (held == ModItems.drone
                  || held == Item.getItemFromBlock(ModBlocks.drone_crate_provider)
                  || held == Item.getItemFromBlock(ModBlocks.drone_crate_requester)
                  || held == Item.getItemFromBlock(ModBlocks.drone_dock)
                  || held == Item.getItemFromBlock(ModBlocks.drone_waypoint_request)
                  || held == Item.getItemFromBlock(ModBlocks.drone_waypoint)
                  || held == ModItems.drone_linker) {
                  double mXxx = data.getDouble("mX");
                  double mYxx = data.getDouble("mY");
                  double mZxx = data.getDouble("mZ");
                  int color = data.getInteger("color");
                  ParticleDebugLine text = new ParticleDebugLine(world, x, y, z, mXxx, mYxx, mZxx, color);
                  Minecraft.getMinecraft().effectRenderer.addEffect(text);
               }
            }

            if ("network".equals(type)) {
               ParticleDebug debug = null;
               double mXxx = data.getDouble("mX");
               double mYxx = data.getDouble("mY");
               double mZxx = data.getDouble("mZ");
               if ("power".equals(data.getString("mode"))) {
                  debug = new ParticleDebug(man, world, x, y, z, mXxx, mYxx, mZxx);
               }

               if ("fluid".equals(data.getString("mode"))) {
                  int color = data.getInteger("color");
                  debug = new ParticleDebug(man, world, x, y, z, mXxx, mYxx, mZxx, color);
               }

               if (debug != null) {
                  Minecraft.getMinecraft().effectRenderer.addEffect(debug);
               }
            }

            if ("gasfire".equals(type)) {
               double mXxxx = data.getDouble("mX");
               double mYxxx = data.getDouble("mY");
               double mZxxx = data.getDouble("mZ");
               float scale = data.getFloat("scale");
               ParticleGasFlame text = new ParticleGasFlame(world, x, y, z, mXxxx, mYxxx, mZxxx, scale > 0.0F ? scale : 6.5F);
               Minecraft.getMinecraft().effectRenderer.addEffect(text);
            }

            if ("marker".equals(type)) {
               int color = data.getInteger("color");
               String label = data.getString("label");
               int expires = data.getInteger("expires");
               double dist = data.getDouble("dist");
               RenderOverhead.queuedMarkers
                  .put(
                     new BlockPos(x, y, z),
                     new RenderOverhead.Marker(color)
                        .setDist(dist)
                        .setExpire(expires > 0 ? System.currentTimeMillis() + expires : 0L)
                        .withLabel(label.isEmpty() ? null : label)
                  );
            }

            if ("casing".equals(type)) {
               CasingEjector ejector = CasingEjector.fromId(data.getInteger("ej"));
               if (ejector == null) {
                  return;
               }

               SpentCasing casingConfig = SpentCasing.fromName(data.getString("name"));
               if (casingConfig == null) {
                  return;
               }

               for (int i = 0; i < ejector.getAmount(); i++) {
                  ejector.spawnCasing(man, casingConfig, world, x, y, z, data.getFloat("pitch"), data.getFloat("yaw"), data.getBoolean("crouched"));
               }
            }

            if ("foundry".equals(type)) {
               int color = data.getInteger("color");
               byte dir = data.getByte("dir");
               float length = data.getFloat("len");
               float base = data.getFloat("base");
               float offsetx = data.getFloat("off");
               ParticleFoundry sploosh = new ParticleFoundry(man, world, x, y, z, color, dir, length, base, offsetx);
               Minecraft.getMinecraft().effectRenderer.addEffect(sploosh);
            }

            if ("frozen".equals(type)) {
               player.motionX = 0.0;
               player.motionZ = 0.0;
               player.motionY = Math.min(player.motionY, 0.0);
               player.moveForward = 0.0F;
               player.moveStrafing = 0.0F;
            }
         }
      }
   }

   public static void vanish(int ent) {
      vanished.put(ent, System.currentTimeMillis() + 2000L);
   }

   public static void vanish(int ent, int duration) {
      vanished.put(ent, System.currentTimeMillis() + duration);
   }

   @Override
   public boolean isVanished(Entity e) {
      if (e == null) {
         return false;
      } else {
         return !vanished.containsKey(e.getEntityId()) ? false : vanished.get(e.getEntityId()) > System.currentTimeMillis();
      }
   }

   @Override
   public AudioWrapper getLoopedSound(String sound, float x, float y, float z, float volume, float range, float pitch) {
      AudioWrapperClient audio = new AudioWrapperClient(new ResourceLocation(sound));
      audio.updatePosition(x, y, z);
      audio.updateVolume(volume);
      audio.updateRange(range);
      return audio;
   }

   @Override
   public AudioWrapper getLoopedSound(String sound, float x, float y, float z, float volume, float range, float pitch, int keepAlive) {
      AudioWrapper audio = this.getLoopedSound(sound, x, y, z, volume, range, pitch);
      audio.setKeepAlive(keepAlive);
      return audio;
   }

   @Override
   public void playSound(String sound, Object data) {
   }

   @Override
   public void displayTooltip(String msg, int time, int id) {
      if (id != 0) {
         RenderInfoSystem.push(new RenderInfoSystem.InfoEntry(msg, time), id);
      } else {
         RenderInfoSystem.push(new RenderInfoSystem.InfoEntry(msg, time));
      }
   }

   @Override
   public boolean getIsKeyPressed(HbmKeybinds.EnumKeybind key) {
      switch (key) {
         case JETPACK:
            return Minecraft.getMinecraft().gameSettings.keyBindJump.getIsKeyPressed();
         case TOGGLE_JETPACK:
            return HbmKeybinds.jetpackKey.getIsKeyPressed();
         case TOGGLE_MAGNET:
            return HbmKeybinds.magnetKey.getIsKeyPressed();
         case TOGGLE_HEAD:
            return HbmKeybinds.hudKey.getIsKeyPressed();
         case RELOAD:
            return HbmKeybinds.reloadKey.getIsKeyPressed();
         case DASH:
            return HbmKeybinds.dashKey.getIsKeyPressed();
         case TRAIN:
            return HbmKeybinds.trainKey.getIsKeyPressed();
         case CRANE_UP:
            return HbmKeybinds.craneUpKey.getIsKeyPressed();
         case CRANE_DOWN:
            return HbmKeybinds.craneDownKey.getIsKeyPressed();
         case CRANE_LEFT:
            return HbmKeybinds.craneLeftKey.getIsKeyPressed();
         case CRANE_RIGHT:
            return HbmKeybinds.craneRightKey.getIsKeyPressed();
         case CRANE_LOAD:
            return HbmKeybinds.craneLoadKey.getIsKeyPressed();
         case ABILITY_CYCLE:
            return HbmKeybinds.abilityCycle.getIsKeyPressed();
         case ABILITY_ALT:
            return HbmKeybinds.abilityAlt.getIsKeyPressed();
         case TOOL_ALT:
            return HbmKeybinds.copyToolAlt.getIsKeyPressed();
         case TOOL_CTRL:
            return HbmKeybinds.copyToolCtrl.getIsKeyPressed();
         case GUN_PRIMARY:
            return HbmKeybinds.gunPrimaryKey.getIsKeyPressed();
         case GUN_SECONDARY:
            return HbmKeybinds.gunSecondaryKey.getIsKeyPressed();
         case GUN_TERTIARY:
            return HbmKeybinds.gunTertiaryKey.getIsKeyPressed();
         default:
            return false;
      }
   }

   @Override
   public EntityPlayer me() {
      return Minecraft.getMinecraft().thePlayer;
   }

   @Override
   public void openLink(String url) {
      try {
         Desktop.getDesktop().browse(new URI(url));
      } catch (Exception var3) {
      }
   }

   @Override
   public List<ItemStack> getSubItems(ItemStack stack) {
      List<ItemStack> list = new ArrayList<>();
      stack.getItem().getSubItems(stack.getItem(), stack.getItem().getCreativeTab(), list);

      for (ItemStack sta : list) {
         sta.stackSize = stack.stackSize;
      }

      return list;
   }

   @Override
   public float getImpactDust(World world) {
      return ImpactWorldHandler.getDustForClient(world);
   }

   @Override
   public float getImpactFire(World world) {
      return ImpactWorldHandler.getFireForClient(world);
   }

   @Override
   public boolean getImpact(World world) {
      return ImpactWorldHandler.getImpactForClient(world);
   }

   @Override
   public void playSoundClient(double x, double y, double z, String sound, float volume, float pitch) {
      Minecraft.getMinecraft().getSoundHandler().playSound(new PositionedSoundRecord(new ResourceLocation(sound), volume, pitch, (float)x, (float)y, (float)z));
   }

   @Override
   public String getLanguageCode() {
      Language lang = Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage();
      return lang.getLanguageCode();
   }

   @Override
   public int getStackColor(ItemStack stack, boolean amplify) {
      if (stack == null) {
         return 0;
      } else if (stack.getItem() instanceof ItemBlock) {
         Block b = Block.getBlockFromItem(stack.getItem());
         return b.getMaterial().getMaterialMapColor().colorValue;
      } else {
         int color = ColorUtil.getAverageColorFromStack(stack);
         if (amplify) {
            color = ColorUtil.amplifyColor(color);
         }

         return color;
      }
   }
}
