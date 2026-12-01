// 由 tools/gen_space_blocks.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/blocks/ModBlocks.java 生成。
// 内容：76 个星球方块，定义与上游逐字一致；主分支没有的贴图已拷到 assets/hbmhashup。
package com.hbm.hashup.space.content;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.fluid.GenericFluid;
import com.hbm.blocks.fluid.GenericFluidBlock;
import com.hbm.blocks.generic.BlockGeneric;
import com.hbm.blocks.generic.BlockGeysir;
import com.hbm.hashup.space.blocks.BlockCoral;
import com.hbm.hashup.space.blocks.BlockCrop;
import com.hbm.hashup.space.blocks.BlockGeysierDCM;
import com.hbm.hashup.space.blocks.BlockKelp;
import com.hbm.hashup.space.blocks.BlockNTSapling;
import com.hbm.hashup.space.blocks.BlockRubberFarm;
import com.hbm.hashup.space.blocks.BlockRubberLeaves;
import com.hbm.hashup.space.blocks.BlockVinylVine;
import com.hbm.hashup.space.blocks.BlockVolcanoV2;
import com.hbm.hashup.space.blocks.BlockWaterPlant;
import com.hbm.hashup.space.blocks.RubberGrass;
import com.hbm.hashup.space.blocks.generic.BlockFallingTint;
import com.hbm.hashup.space.blocks.generic.BlockGenericDrop;
import com.hbm.hashup.space.blocks.generic.BlockLogNT;
import com.hbm.hashup.space.blocks.generic.BlockOreFluid;
import com.hbm.hashup.space.blocks.generic.BlockRubberCacti;
import com.hbm.hashup.space.blocks.generic.BlockRubberPlant;
import com.hbm.hashup.space.blocks.generic.BlockTallPlantWater;
import com.hbm.hashup.space.blocks.generic.BlockTint;
import com.hbm.hashup.space.blocks.generic.SpaceBlockOre;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.lib.ModDamageSource;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraftforge.fluids.Fluid;

/** 星球岩石、矿石与结构方块。 */
public final class SpacePlanetBlocks {

    public static Fluid bromine_fluid;
    public static Fluid ccl_fluid;
    public static Fluid mercury_fluid;
    public static Block moon_rock;
    public static Block ore_brine;
    public static Block ore_lithium;
    public static Block ore_quartz;
    public static Block ore_shale;
    public static Block ore_brine_empty;
    public static Block ore_glowstone;
    public static Block ore_fire;
    public static Block ore_redstone;
    public static Block ore_lapis;
    public static Block ore_emerald;
    public static Block ore_diamond;
    public static Block bromine_block;
    public static Block ccl_block;
    public static Block dres_rock;
    public static Block duna_cobble;
    public static Block duna_rock;
    public static Block duna_sands;
    public static Block eve_rock;
    public static Block eve_silt;
    public static Block geysir_chloric;
    public static Block ike_regolith;
    public static Block ike_stone;
    public static Block laythe_coral;
    public static Block laythe_coral_block;
    public static Block laythe_glow;
    public static Block laythe_kelp;
    public static Block laythe_short;
    public static Block laythe_silt;
    public static Block mercury_block;
    public static Block minmus_regolith;
    public static Block minmus_smooth;
    public static Block minmus_stone;
    public static Block moho_regolith;
    public static Block moho_stone;
    public static Block ore_gas;
    public static Block ore_gold;
    public static Block ore_iodine;
    public static Block ore_iron;
    public static Block ore_lanthanium;
    public static Block ore_mineral;
    public static Block ore_nickel;
    public static Block ore_niobium;
    public static Block ore_tekto;
    public static Block ore_zinc;
    public static Block pet_leaves;
    public static Block plant_tall_laythe;
    public static Block pvc_log;
    public static Block rubber_grass;
    public static Block rubber_leaves;
    public static Block rubber_plant;
    public static Block rubber_silt;
    public static Block spike_cacti;
    public static Block tumor;
    public static Block vinyl_log;
    public static Block vinyl_sand;
    public static Block vinyl_vines;
    public static Block ferric_clay;
    public static Block sapling_pvc;
    public static Block rubber_farmland;
    public static Block dry_ice;
    public static Block geysir_electric;
    public static Block ore_gas_empty;
    public static Block ore_tekto_empty;
    public static Block geysir_water;
    public static Block geysir_vapor;
    public static Block geysir_volcanic;
    public static Block crop_paraffin;
    public static Block crop_tea;
    public static Block crop_strawberry;
    public static Block crop_mint;
    public static Block crop_coffee;
    public static Block lattice_log;

    private static boolean registered;

    private SpacePlanetBlocks() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        bromine_fluid = new GenericFluid("bromine_fluid").setDensity(3000).setViscosity(3000).setTemperature(273);
        net.minecraftforge.fluids.FluidRegistry.registerFluid(bromine_fluid);
        ccl_fluid = new GenericFluid("ccl_fluid").setDensity(1840).setViscosity(1000).setTemperature(273);
        net.minecraftforge.fluids.FluidRegistry.registerFluid(ccl_fluid);
        mercury_fluid = new GenericFluid("mercury_fluid").setDensity(1840).setViscosity(1000).setTemperature(273);
        net.minecraftforge.fluids.FluidRegistry.registerFluid(mercury_fluid);
        moon_rock = new BlockGeneric(Material.rock)
         .setBlockName("moon_rock")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:moon_rock");
        GameRegistry.registerBlock(moon_rock, "moon_rock");
        ore_brine = new BlockOreFluid(Material.rock, ore_brine_empty, BlockOreFluid.ReserveType.BRINE)
         .setBlockName("ore_brine")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_brine");
        GameRegistry.registerBlock(ore_brine, "ore_brine");
        ore_lithium = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_lithium")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbm:ore_lithium");
        GameRegistry.registerBlock(ore_lithium, "ore_lithium");
        ore_quartz = new SpaceBlockOre(Material.rock, Blocks.quartz_ore)
         .setBlockName("ore_quartz")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(3.0F)
         .setResistance(5.0F)
         .setBlockTextureName("hbmhashup:ore_quartz");
        GameRegistry.registerBlock(ore_quartz, "ore_quartz");
        ore_shale = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_shale")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_shale");
        GameRegistry.registerBlock(ore_shale, "ore_shale");
        ore_brine_empty = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_brine_empty")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbm:ore_oil_empty");
        GameRegistry.registerBlock(ore_brine_empty, "ore_brine_empty");
        ore_glowstone = new SpaceBlockOre(Material.rock)
         .setLightLevel(0.26666668F)
         .setBlockName("ore_glowstone")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_glowstone");
        GameRegistry.registerBlock(ore_glowstone, "ore_glowstone");
        ore_fire = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_fire")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.4F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_fire");
        GameRegistry.registerBlock(ore_fire, "ore_fire");
        ore_redstone = new SpaceBlockOre(Material.rock, Blocks.redstone_ore)
         .setBlockName("ore_redstone")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(3.0F)
         .setResistance(5.0F)
         .setBlockTextureName("hbmhashup:ore_redstone");
        GameRegistry.registerBlock(ore_redstone, "ore_redstone");
        ore_lapis = new SpaceBlockOre(Material.rock, Blocks.lapis_ore)
         .setBlockName("ore_lapis")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(3.0F)
         .setResistance(5.0F)
         .setBlockTextureName("hbmhashup:ore_lapis");
        GameRegistry.registerBlock(ore_lapis, "ore_lapis");
        ore_emerald = new SpaceBlockOre(Material.rock, Blocks.emerald_ore)
         .setBlockName("ore_emerald")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(3.0F)
         .setResistance(5.0F)
         .setBlockTextureName("hbmhashup:ore_emerald");
        GameRegistry.registerBlock(ore_emerald, "ore_emerald");
        ore_diamond = new SpaceBlockOre(Material.rock, Blocks.diamond_ore)
         .setBlockName("ore_diamond")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(3.0F)
         .setResistance(5.0F)
         .setBlockTextureName("hbmhashup:ore_diamond");
        GameRegistry.registerBlock(ore_diamond, "ore_diamond");
        bromine_block = new com.hbm.hashup.space.blocks.fluid.SpaceGenericFluidBlock(bromine_fluid, Material.water, "bromine_still", "bromine_flowing")
         .setDamage(ModDamageSource.acid, 5.0F)
         .setBlockName("bromine_block")
         .setResistance(500.0F);
        GameRegistry.registerBlock(bromine_block, "bromine_block");
        ccl_block = new com.hbm.hashup.space.blocks.fluid.SpaceGenericFluidBlock(ccl_fluid, Material.water, "ccl", "ccl_flowing")
         .setDamage(ModDamageSource.lead, 1.0F)
         .setBlockName("ccl_block")
         .setResistance(500.0F);
        GameRegistry.registerBlock(ccl_block, "ccl_block");
        dres_rock = new BlockGeneric(Material.rock)
         .setBlockName("dres_rock")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:dresbase");
        GameRegistry.registerBlock(dres_rock, "dres_rock");
        duna_cobble = new BlockGeneric(Material.rock)
         .setBlockName("duna_cobble")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(2.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:duna_cobble");
        GameRegistry.registerBlock(duna_cobble, "duna_cobble");
        duna_rock = new BlockGenericDrop(Material.rock, duna_cobble)
         .setBlockName("duna_rock")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:duna_rock");
        GameRegistry.registerBlock(duna_rock, "duna_rock");
        duna_sands = new BlockFalling(Material.sand)
         .setBlockName("duna_sands")
         .setStepSound(Block.soundTypeSand)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setBlockTextureName("hbmhashup:duna_sands");
        GameRegistry.registerBlock(duna_sands, "duna_sands");
        eve_rock = new BlockGeneric(Material.rock)
         .setBlockName("eve_rock")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:eve_stone_2");
        GameRegistry.registerBlock(eve_rock, "eve_rock");
        eve_silt = new BlockFalling(Material.sand)
         .setBlockName("eve_silt")
         .setStepSound(Block.soundTypeSand)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setBlockTextureName("hbmhashup:eve_silt");
        GameRegistry.registerBlock(eve_silt, "eve_silt");
        geysir_chloric = new BlockGeysierDCM(Material.rock)
         .setBlockName("geysir_chloric")
         .setLightLevel(1.0F)
         .setStepSound(Block.soundTypeStone)
         .setHardness(2.0F)
         .setBlockTextureName("hbm:basalt");
        GameRegistry.registerBlock(geysir_chloric, "geysir_chloric");
        ike_regolith = new BlockTint(Material.rock, "ike_regolith2", "ike_regolith3", "ike_regolith4", "ike_regolith5")
         .setBlockName("ike_regolith")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ike_regolith");
        GameRegistry.registerBlock(ike_regolith, "ike_regolith");
        ike_stone = new BlockGeneric(Material.rock)
         .setBlockName("ike_stone")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ike_stone");
        GameRegistry.registerBlock(ike_stone, "ike_stone");
        laythe_coral = new BlockCoral()
         .setBlockName("laythe_coral")
         .setCreativeTab(MainRegistry.blockTab)
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setBlockTextureName("hbmhashup:laythe_coral");
        GameRegistry.registerBlock(laythe_coral, "laythe_coral");
        laythe_coral_block = new BlockEnumMulti(Material.coral, BlockCoral.EnumCoral.class, false, true)
         .setHardness(0.5F)
         .setBlockName("laythe_coral_block")
         .setCreativeTab(MainRegistry.blockTab)
         .setStepSound(Block.soundTypeGrass)
         .setBlockTextureName("hbmhashup:laythe_coral_block");
        GameRegistry.registerBlock(laythe_coral_block, "laythe_coral_block");
        laythe_glow = new BlockWaterPlant()
         .setBlockName("laythe_glowgrass")
         .setCreativeTab(MainRegistry.blockTab)
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setLightLevel(1.0F)
         .setBlockTextureName("hbmhashup:laythe_glowgrass");
        GameRegistry.registerBlock(laythe_glow, "laythe_glow");
        laythe_kelp = new BlockKelp().setBlockName("laythe_kelp").setCreativeTab(MainRegistry.blockTab).setStepSound(Block.soundTypeGrass).setHardness(0.0F);
        GameRegistry.registerBlock(laythe_kelp, "laythe_kelp");
        laythe_short = new BlockWaterPlant()
         .setBlockName("laythe_seagrass")
         .setCreativeTab(MainRegistry.blockTab)
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setBlockTextureName("hbmhashup:laythe_seagrass");
        GameRegistry.registerBlock(laythe_short, "laythe_short");
        laythe_silt = new BlockFallingTint(Material.sand)
         .setBlockName("laythe_silt")
         .setStepSound(Block.soundTypeSand)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setBlockTextureName("hbmhashup:laythe_silt");
        GameRegistry.registerBlock(laythe_silt, "laythe_silt");
        mercury_block = new com.hbm.hashup.space.blocks.fluid.SpaceGenericFluidBlock(mercury_fluid, Material.water, "mercury_still", "mercury_flowing")
         .setDamage(ModDamageSource.lead, 1.0F)
         .setBlockName("mercury_block")
         .setResistance(500.0F);
        GameRegistry.registerBlock(mercury_block, "mercury_block");
        minmus_regolith = new BlockGeneric(Material.rock)
         .setBlockName("minmus_regolith")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:minmus_regolith");
        GameRegistry.registerBlock(minmus_regolith, "minmus_regolith");
        minmus_smooth = new BlockGeneric(Material.rock)
         .setBlockName("minmus_smooth")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:minflat_regolith");
        GameRegistry.registerBlock(minmus_smooth, "minmus_smooth");
        minmus_stone = new BlockGeneric(Material.rock)
         .setBlockName("minmus_stone")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:minmus_stone");
        GameRegistry.registerBlock(minmus_stone, "minmus_stone");
        moho_regolith = new BlockGeneric(Material.rock)
         .setBlockName("moho_regolith")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:moho_regolith");
        GameRegistry.registerBlock(moho_regolith, "moho_regolith");
        moho_stone = new BlockGeneric(Material.rock)
         .setBlockName("moho_stone")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.5F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:moho_stone");
        GameRegistry.registerBlock(moho_stone, "moho_stone");
        ore_gas = new BlockOreFluid(Material.rock, ore_gas_empty, BlockOreFluid.ReserveType.GAS)
         .setBlockName("ore_gas")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_gas");
        GameRegistry.registerBlock(ore_gas, "ore_gas");
        ore_gold = new SpaceBlockOre(Material.rock, Blocks.gold_ore)
         .setBlockName("ore_gold")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(3.0F)
         .setResistance(5.0F)
         .setBlockTextureName("hbmhashup:ore_gold");
        GameRegistry.registerBlock(ore_gold, "ore_gold");
        ore_iodine = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_iodine")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_iodine");
        GameRegistry.registerBlock(ore_iodine, "ore_iodine");
        ore_iron = new SpaceBlockOre(Material.rock, Blocks.iron_ore)
         .setBlockName("ore_iron")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(3.0F)
         .setResistance(5.0F)
         .setBlockTextureName("hbmhashup:ore_iron");
        GameRegistry.registerBlock(ore_iron, "ore_iron");
        ore_lanthanium = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_lanthanium")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(15.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_lanthanium");
        GameRegistry.registerBlock(ore_lanthanium, "ore_lanthanium");
        ore_mineral = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_mineral")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_mineral");
        GameRegistry.registerBlock(ore_mineral, "ore_mineral");
        ore_nickel = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_nickel")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_nickel");
        GameRegistry.registerBlock(ore_nickel, "ore_nickel");
        ore_niobium = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_niobium")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_niobium");
        GameRegistry.registerBlock(ore_niobium, "ore_niobium");
        ore_tekto = new BlockOreFluid(Material.rock, ore_tekto_empty, BlockOreFluid.ReserveType.OIL)
         .setBlockName("ore_tekto")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_tekto");
        GameRegistry.registerBlock(ore_tekto, "ore_tekto");
        ore_zinc = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_zinc")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbmhashup:ore_zinc");
        GameRegistry.registerBlock(ore_zinc, "ore_zinc");
        pet_leaves = new BlockRubberLeaves()
         .setBlockName("pet_leaves")
         .setStepSound(Block.soundTypeGrass)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setResistance(2.5F)
         .setBlockTextureName("hbmhashup:pet_leaves");
        GameRegistry.registerBlock(pet_leaves, "pet_leaves");
        plant_tall_laythe = new BlockTallPlantWater()
         .setBlockName("plant_tall_laythe")
         .setBlockTextureName("hbmhashup:plant_tall_laythe")
         .setCreativeTab(MainRegistry.blockTab)
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F);
        GameRegistry.registerBlock(plant_tall_laythe, "plant_tall_laythe");
        pvc_log = new BlockLogNT("hbmhashup:pvc_log_side", "hbmhashup:pvc_log_top")
         .setBlockName("pvc_log")
         .setStepSound(Block.soundTypeWood)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setResistance(2.5F);
        GameRegistry.registerBlock(pvc_log, "pvc_log");
        rubber_grass = new RubberGrass(Material.grass, false)
         .setBlockName("rubber_grass")
         .setStepSound(Block.soundTypeGrass)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setResistance(2.5F);
        GameRegistry.registerBlock(rubber_grass, "rubber_grass");
        rubber_leaves = new BlockRubberLeaves()
         .setBlockName("rubber_leaves")
         .setStepSound(Block.soundTypeGrass)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setResistance(2.5F)
         .setBlockTextureName("hbmhashup:rubber_leaves");
        GameRegistry.registerBlock(rubber_leaves, "rubber_leaves");
        rubber_plant = new BlockRubberPlant()
         .setBlockName("rubber_plant")
         .setBlockTextureName("hbmhashup:rubber_plant")
         .setCreativeTab(MainRegistry.blockTab)
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F);
        GameRegistry.registerBlock(rubber_plant, "rubber_plant");
        rubber_silt = new BlockGeneric(Material.sand)
         .setBlockName("rubber_silt")
         .setStepSound(Block.soundTypeGravel)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.0F)
         .setResistance(1.0F)
         .setBlockTextureName("hbmhashup:rubber_silt");
        GameRegistry.registerBlock(rubber_silt, "rubber_silt");
        spike_cacti = new BlockRubberCacti(Material.grass)
         .setBlockName("rubber_tall")
         .setBlockTextureName("hbmhashup:rubber_tall")
         .setCreativeTab(MainRegistry.blockTab)
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F);
        GameRegistry.registerBlock(spike_cacti, "spike_cacti");
        tumor = new BlockTint(Material.clay, "tumor_base2", "tumor_base3", "fleshv2")
         .setBlockName("tumor")
         .setStepSound(Block.soundTypeSnow)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.0F)
         .setBlockTextureName("hbmhashup:tumor_base");
        GameRegistry.registerBlock(tumor, "tumor");
        vinyl_log = new BlockLogNT("hbmhashup:vinyl_log_side", "hbmhashup:vinyl_log_top")
         .setBlockName("vinyl_log")
         .setStepSound(Block.soundTypeWood)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setResistance(2.5F);
        GameRegistry.registerBlock(vinyl_log, "vinyl_log");
        vinyl_sand = new BlockFalling(Material.sand)
         .setBlockName("vinyl_sand")
         .setStepSound(Block.soundTypeSand)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.0F)
         .setResistance(1.0F)
         .setBlockTextureName("hbmhashup:sand_vinyl");
        GameRegistry.registerBlock(vinyl_sand, "vinyl_sand");
        vinyl_vines = new BlockVinylVine()
         .setBlockName("vinyl_vine")
         .setStepSound(Block.soundTypeGrass)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.0F)
         .setResistance(1.0F)
         .setBlockTextureName("hbmhashup:vine");
        GameRegistry.registerBlock(vinyl_vines, "vinyl_vines");
        ferric_clay = new BlockGeneric(Material.clay)
         .setBlockName("ferric_clay")
         .setStepSound(Block.soundTypeGravel)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.6F)
         .setBlockTextureName("hbmhashup:ferric_clay");
        GameRegistry.registerBlock(ferric_clay, "ferric_clay");
        sapling_pvc = new BlockNTSapling().setBlockName("sapling").setCreativeTab(MainRegistry.blockTab);
        GameRegistry.registerBlock(sapling_pvc, "sapling_pvc");
        rubber_farmland = new BlockRubberFarm(Material.sand)
         .setBlockName("rubber_farmland")
         .setStepSound(Block.soundTypeGravel)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(1.0F)
         .setResistance(1.0F)
         .setBlockTextureName("hbmhashup:rubber_silt");
        GameRegistry.registerBlock(rubber_farmland, "rubber_farmland");
        dry_ice = new BlockGeneric(Material.ice)
         .setBlockName("dry_ice")
         .setStepSound(Block.soundTypeStone)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setBlockTextureName("hbmhashup:ice_dry");
        GameRegistry.registerBlock(dry_ice, "dry_ice");
        geysir_electric = new BlockVolcanoV2(Material.rock)
         .setBlockName("geysir_electric")
         .setLightLevel(1.0F)
         .setStepSound(Block.soundTypeStone)
         .setHardness(2.0F)
         .setBlockTextureName("hbm:basalt");
        GameRegistry.registerBlock(geysir_electric, "geysir_electric");
        ore_gas_empty = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_gas_empty")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbm:ore_oil_empty");
        GameRegistry.registerBlock(ore_gas_empty, "ore_gas_empty");
        ore_tekto_empty = new SpaceBlockOre(Material.rock)
         .setBlockName("ore_tekto_empty")
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setBlockTextureName("hbm:ore_oil_empty");
        GameRegistry.registerBlock(ore_tekto_empty, "ore_tekto_empty");
        geysir_water = new BlockGeysir(Material.rock).setBlockName("geysir_water").setStepSound(Block.soundTypeStone).setHardness(5.0F);
        GameRegistry.registerBlock(geysir_water, "geysir_water");
        geysir_vapor = new BlockGeysir(Material.rock).setBlockName("geysir_vapor").setStepSound(Block.soundTypeStone).setHardness(5.0F);
        GameRegistry.registerBlock(geysir_vapor, "geysir_vapor");
        geysir_volcanic = new BlockGeysir(Material.rock).setBlockName("geysir_volcanic").setLightLevel(1.0F).setStepSound(Block.soundTypeStone).setHardness(2.0F);
        GameRegistry.registerBlock(geysir_volcanic, "geysir_volcanic");
        crop_paraffin = new BlockCrop(
            rubber_farmland, atmosphere -> atmosphere.hasFluid(SpaceFluids.TEKTOAIR, 0.1) || atmosphere.hasFluid(Fluids.CHLORINE, 0.1), false
         )
         .setBlockName("crop_paraffin")
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setBlockTextureName("hbmhashup:paraffin");
        GameRegistry.registerBlock(crop_paraffin, "crop_paraffin");
        crop_tea = new BlockCrop(Blocks.farmland, atmosphere -> atmosphere.hasFluid(SpaceFluids.EARTHAIR, 0.1) || atmosphere.hasFluid(Fluids.OXYGEN, 0.1), true)
         .setBlockName("crop_tea")
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setBlockTextureName("hbmhashup:tea");
        GameRegistry.registerBlock(crop_tea, "crop_tea");
        crop_strawberry = new BlockCrop(Blocks.farmland, atmosphere -> atmosphere.hasFluid(SpaceFluids.EARTHAIR, 0.1) || atmosphere.hasFluid(Fluids.OXYGEN, 0.1), true)
         .setBlockName("crop_strawberry")
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setBlockTextureName("hbmhashup:strawberry");
        GameRegistry.registerBlock(crop_strawberry, "crop_strawberry");
        crop_mint = new BlockCrop(Blocks.farmland, atmosphere -> atmosphere.hasFluid(SpaceFluids.EARTHAIR, 0.1) || atmosphere.hasFluid(Fluids.OXYGEN, 0.1), true)
         .setBlockName("crop_mint")
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setBlockTextureName("hbmhashup:mint");
        GameRegistry.registerBlock(crop_mint, "crop_mint");
        crop_coffee = new BlockCrop(Blocks.farmland, atmosphere -> atmosphere.hasFluid(SpaceFluids.EARTHAIR, 0.1) || atmosphere.hasFluid(Fluids.OXYGEN, 0.1), true)
         .setBlockName("crop_coffee")
         .setStepSound(Block.soundTypeGrass)
         .setHardness(0.0F)
         .setBlockTextureName("hbmhashup:coffee");
        GameRegistry.registerBlock(crop_coffee, "crop_coffee");
        lattice_log = new BlockLogNT("hbmhashup:rad_log_side", "hbmhashup:rad_log_top")
         .setBlockName("lattice_log")
         .setStepSound(Block.soundTypeWood)
         .setCreativeTab(MainRegistry.blockTab)
         .setHardness(0.5F)
         .setResistance(2.5F);
        GameRegistry.registerBlock(lattice_log, "lattice_log");
    }
}
