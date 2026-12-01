// 由 tools/gen_space_fluids.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/inventory/fluid/Fluids.java 生成。
// 内容：Space 分支新增的 60 个流体类型，定义与上游逐字一致（仅把 Fluids 内静态常量的裸引用改成 Fluids.X）。
package com.hbm.hashup.space.content;

import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Rocket;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FT_Poison;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.inventory.fluid.trait.FT_VentRadiation;
import com.hbm.render.util.EnumSymbol;

/**
 * Space 独有的流体类型。
 *
 * <p>FluidType 的构造器内部会调用 Fluids.registerSelf(this) 自行注册，所以只要在 HBM 注册完
 * 自己的流体之后调用一次 register()，这些流体就进入全局流体表。注册顺序与上游一致
 * （ID 与上游不保证相同，因为主分支的流体表本来就不同）。</p>
 */
public final class SpaceFluids {

    public static FluidType SUPERHEATED_HYDROGEN;
    public static FluidType URANIUM_BROMIDE;
    public static FluidType AQUEOUS_COPPER;
    public static FluidType COPPERSULFATE;
    public static FluidType THORIUM_BROMIDE;
    public static FluidType GASEOUS_URANIUM_BROMIDE;
    public static FluidType GASEOUS_PLUTONIUM_BROMIDE;
    public static FluidType GASEOUS_SCHRABIDIUM_BROMIDE;
    public static FluidType GASEOUS_THORIUM_BROMIDE;
    public static FluidType GAS_WATZ;
    public static FluidType NITROGEN;
    public static FluidType EARTHAIR;
    public static FluidType MINSOL;
    public static FluidType AMMONIA;
    public static FluidType HYDRAZINE;
    public static FluidType BLOODGAS;
    public static FluidType HCL;
    public static FluidType EVEAIR;
    public static FluidType KMnO4;
    public static FluidType METHANOL;
    public static FluidType CHLOROMETHANE;
    public static FluidType BROMINE;
    public static FluidType CHLOROETHANE;
    public static FluidType POLYTHYLENE;
    public static FluidType NEON;
    public static FluidType ARGON;
    public static FluidType KRYPTON;
    public static FluidType COFFEE;
    public static FluidType TEA;
    public static FluidType HONEY;
    public static FluidType CCL;
    public static FluidType FLUORINE;
    public static FluidType DUNAAIR;
    public static FluidType TEKTOAIR;
    public static FluidType JOOLGAS;
    public static FluidType SARNUSGAS;
    public static FluidType UGAS;
    public static FluidType NGAS;
    public static FluidType MILK;
    public static FluidType SMILK;
    public static FluidType ELBOWGREASE;
    public static FluidType NMASSTETRANOL;
    public static FluidType NMASS;
    public static FluidType SCUTTERBLOOD;
    public static FluidType HTCO4;
    public static FluidType EMILK;
    public static FluidType CMILK;
    public static FluidType CREAM;
    public static FluidType DICYANOACETYLENE;
    public static FluidType MAGMA;
    public static FluidType BRINE;
    public static FluidType CONGLOMERA;
    public static FluidType AQUEOUS_NICKEL;
    public static FluidType HGAS;
    public static FluidType VINYL;
    public static FluidType TCRUDE;
    public static FluidType CBENZ;
    public static FluidType HALOLIGHT;
    public static FluidType LITHYDRO;
    public static FluidType LITHCARBONATE;

    private static boolean registered;

    private SpaceFluids() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        registerSpaceTraits();

        SUPERHEATED_HYDROGEN = new FluidType("SUPERHEATED_HYDROGEN", 14914451, 0, 0, 0, EnumSymbol.NONE)
                 .setTemp(2200)
                 .addTraits(Fluids.GASEOUS, Fluids.NOCON, Fluids.NOID, new FT_Rocket(900, 700000L));
        Fluids.metaOrder.add(SUPERHEATED_HYDROGEN);
        
        URANIUM_BROMIDE = new FluidType("URANIUM_BROMIDE", 13749950, 0, 0, 0, EnumSymbol.NONE)
                 .setTemp(200)
                 .addTraits(Fluids.LIQUID, Fluids.VISCOUS, new FT_Corrosive(65), new FT_VentRadiation(0.1F));
        Fluids.metaOrder.add(URANIUM_BROMIDE);
        
        AQUEOUS_COPPER = new FluidType("AQUEOUS_COPPER", 5030562, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID, Fluids.VISCOUS);
        Fluids.metaOrder.add(AQUEOUS_COPPER);
        
        COPPERSULFATE = new FluidType("COPPERSULFATE", 5629391, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID, Fluids.VISCOUS);
        Fluids.metaOrder.add(COPPERSULFATE);
        
        THORIUM_BROMIDE = new FluidType("THORIUM_BROMIDE", 8017218, 0, 0, 0, EnumSymbol.NONE)
                 .setTemp(200)
                 .addTraits(Fluids.LIQUID, Fluids.VISCOUS, new FT_Corrosive(65), new FT_VentRadiation(0.1F));
        Fluids.metaOrder.add(THORIUM_BROMIDE);
        
        GASEOUS_URANIUM_BROMIDE = new FluidType("GASEOUS_URANIUM_BROMIDE", 13749950, 0, 0, 0, EnumSymbol.NONE)
                 .setTemp(2500)
                 .addTraits(Fluids.GASEOUS, Fluids.NOCON, Fluids.NOID, new FT_Rocket(1500, 700000L));
        Fluids.metaOrder.add(GASEOUS_URANIUM_BROMIDE);
        
        GASEOUS_PLUTONIUM_BROMIDE = new FluidType("GASEOUS_PLUTONIUM_BROMIDE", 5000268, 0, 0, 0, EnumSymbol.NONE)
                 .setTemp(2600)
                 .addTraits(Fluids.GASEOUS, Fluids.NOCON, Fluids.NOID, new FT_Rocket(2000, 700000L));
        Fluids.metaOrder.add(GASEOUS_PLUTONIUM_BROMIDE);
        
        GASEOUS_SCHRABIDIUM_BROMIDE = new FluidType("GASEOUS_SCHRABIDIUM_BROMIDE", 27499, 0, 0, 0, EnumSymbol.NONE)
                 .setTemp(3000)
                 .addTraits(Fluids.GASEOUS, Fluids.NOCON, Fluids.NOID, new FT_Rocket(3000, 700000L));
        Fluids.metaOrder.add(GASEOUS_SCHRABIDIUM_BROMIDE);
        
        GASEOUS_THORIUM_BROMIDE = new FluidType("GASEOUS_THORIUM_BROMIDE", 8017218, 0, 0, 0, EnumSymbol.NONE)
                 .setTemp(2300)
                 .addTraits(Fluids.GASEOUS, Fluids.NOCON, Fluids.NOID, new FT_Rocket(1300, 700000L));
        Fluids.metaOrder.add(GASEOUS_THORIUM_BROMIDE);
        
        GAS_WATZ = new FluidType("GAS_WATZ", 8807742, 4, 0, 3, EnumSymbol.ACID)
                 .setTemp(2500)
                 .addTraits(Fluids.GASEOUS, Fluids.NOCON, Fluids.NOID, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 5.0E-4F), new FT_Rocket(1200, 700000L));
        Fluids.metaOrder.add(GAS_WATZ);
        
        NITROGEN = new FluidType("NITROGEN", 11781842, 1, 0, 0, EnumSymbol.CROYGENIC).setTemp(-90).addTraits(Fluids.LIQUID, Fluids.EVAP);
        Fluids.metaOrder.add(NITROGEN);
        
        EARTHAIR = new FluidType("EARTHAIR", 13749998, 0, 0, 0, EnumSymbol.NONE).addContainers(new Fluids.CD_Gastank(12828392, 16777215)).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(EARTHAIR);
        
        MINSOL = new FluidType("MINSOL", 16441194, 3, 0, 3, EnumSymbol.ACID).addTraits(new FT_Corrosive(10), Fluids.LIQUID);
        Fluids.metaOrder.add(MINSOL);
        
        AMMONIA = new FluidType("AMMONIA", 41207, 2, 0, 1, EnumSymbol.ASPHYXIANT).addTraits(new FT_Poison(true, 4), Fluids.GASEOUS);
        Fluids.metaOrder.add(AMMONIA);
        
        HYDRAZINE = new FluidType("HYDRAZINE", 3232125, 2, 3, 2, EnumSymbol.NONE)
                 .addContainers(new Fluids.CD_Canister(3232125))
                 .addTraits(
                    new FT_Flammable(500000L), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 1250000L), new FT_Corrosive(30), Fluids.LIQUID, new FT_Rocket(210, 600000L)
                 );
        Fluids.metaOrder.add(HYDRAZINE);
        
        BLOODGAS = new FluidType("BLOODGAS", 5836800, 3, 1, 1, EnumSymbol.NONE)
                 .addContainers(new Fluids.CD_Canister(5836800))
                 .addTraits(new FT_Flammable(1000000L), new FT_Combustible(FT_Combustible.FuelGrade.AERO, 2500000L))
                 .addTraits(Fluids.LIQUID);
        Fluids.metaOrder.add(BLOODGAS);
        
        HCL = new FluidType("HCL", 54354, 3, 0, 3, EnumSymbol.ACID).addTraits(new FT_Corrosive(30), Fluids.LIQUID);
        Fluids.metaOrder.add(HCL);
        
        EVEAIR = new FluidType("EVEAIR", 14461944, 4, 0, 0, EnumSymbol.OXIDIZER)
                 .addContainers(new Fluids.CD_Gastank(9183743, 16777215))
                 .addTraits(Fluids.GASEOUS, new FT_Corrosive(25), new FT_Poison(true, 1));
        Fluids.metaOrder.add(EVEAIR);
        
        KMnO4 = new FluidType("KMnO4", 5636166, 4, 0, 0, EnumSymbol.ACID).addTraits(Fluids.LIQUID, new FT_Corrosive(15), new FT_Poison(true, 1));
        Fluids.metaOrder.add(KMnO4);
        
        METHANOL = new FluidType("METHANOL", 8942495, 3, 4, 0, EnumSymbol.NONE)
                 .addTraits(Fluids.GASEOUS)
                 .addTraits(new FT_Flammable(400000L))
                 .addTraits(new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 600000L), Fluids.LIQUID);
        Fluids.metaOrder.add(METHANOL);
        
        CHLOROMETHANE = new FluidType("CHLOROMETHANE", 13881246, 2, 4, 0, EnumSymbol.NONE)
                 .addTraits(Fluids.GASEOUS, new FT_Corrosive(15))
                 .addTraits(new FT_Flammable(50000L));
        Fluids.metaOrder.add(CHLOROMETHANE);
        
        BROMINE = new FluidType("BROMINE", 11477524, 2, 0, 1, EnumSymbol.NONE).addTraits(Fluids.LIQUID, Fluids.VISCOUS, new FT_Corrosive(10));
        Fluids.metaOrder.add(BROMINE);
        
        CHLOROETHANE = new FluidType("CHLOROETHANE", 12298656, 2, 0, 0, EnumSymbol.NONE).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(CHLOROETHANE);
        
        POLYTHYLENE = new FluidType("POLYTHYLENE", 3485742, 1, 2, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID).addTraits(new FT_Flammable(50000L));
        Fluids.metaOrder.add(POLYTHYLENE);
        
        NEON = new FluidType("NEON", 15857152, 0, 0, 0, EnumSymbol.CROYGENIC).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(NEON);
        
        ARGON = new FluidType("ARGON", 16609488, 0, 0, 0, EnumSymbol.CROYGENIC).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(ARGON);
        
        KRYPTON = new FluidType("KRYPTON", 10143462, 0, 0, 0, EnumSymbol.CROYGENIC).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(KRYPTON);
        
        COFFEE = new FluidType("COFFEE", 5720381, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(COFFEE);
        
        TEA = new FluidType("TEA", 7754300, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(TEA);
        
        HONEY = new FluidType("HONEY", 14260738, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(HONEY);
        
        CCL = new FluidType("CCL", 801583, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID, new FT_Corrosive(10));
        Fluids.metaOrder.add(CCL);
        
        FLUORINE = new FluidType("FLUORINE", 12961081, 4, 4, 4, EnumSymbol.OXIDIZER)
                 .addTraits(Fluids.GASEOUS, new FT_Corrosive(40), new FT_Poison(true, 1))
                 .addTraits(new FT_Flammable(10000L));
        Fluids.metaOrder.add(FLUORINE);
        
        DUNAAIR = new FluidType("DUNAAIR", 13922382, 3, 0, 0, EnumSymbol.ASPHYXIANT)
                 .addContainers(new Fluids.CD_Gastank(13589300, 16777215))
                 .addTraits(Fluids.GASEOUS, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, 2.0000001E-5F));
        Fluids.metaOrder.add(DUNAAIR);
        
        TEKTOAIR = new FluidType("TEKTOAIR", 2383686, 4, 2, 0, EnumSymbol.OXIDIZER)
                 .addContainers(new Fluids.CD_Gastank(3705961, 3158064))
                 .addTraits(Fluids.GASEOUS, new FT_Poison(true, 1))
                 .addTraits(new FT_Flammable(30000L));
        Fluids.metaOrder.add(TEKTOAIR);
        
        JOOLGAS = new FluidType("JOOLGAS", 8560514, 0, 0, 0, EnumSymbol.ASPHYXIANT).addContainers(new Fluids.CD_Gastank(6857576, 16745472)).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(JOOLGAS);
        
        SARNUSGAS = new FluidType("SARNUSGAS", 14974300, 0, 0, 0, EnumSymbol.ASPHYXIANT)
                 .addContainers(new Fluids.CD_Gastank(11888711, 16745472))
                 .addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(SARNUSGAS);
        
        UGAS = new FluidType("UGAS", 7441562, 0, 0, 0, EnumSymbol.ASPHYXIANT).addContainers(new Fluids.CD_Gastank(5282239, 16745472)).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(UGAS);
        
        NGAS = new FluidType("NGAS", 9070218, 0, 0, 0, EnumSymbol.ASPHYXIANT).addContainers(new Fluids.CD_Gastank(11305681, 16745472)).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(NGAS);
        
        MILK = new FluidType("MILK", 13619151, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(MILK);
        
        SMILK = new FluidType("SMILK", 16113380, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(SMILK);
        
        ELBOWGREASE = new FluidType("ELBOWGREASE", 13354035, 1, 3, 0, EnumSymbol.NONE)
                 .addContainers(new Fluids.CD_Canister(13354035))
                 .addTraits(new FT_Flammable(600000L), Fluids.LIQUID);
        Fluids.metaOrder.add(ELBOWGREASE);
        
        NMASSTETRANOL = new FluidType("NMASSTETRANOL", 15850255, 1, 3, 0, EnumSymbol.NONE)
                 .addContainers(new Fluids.CD_Canister(15850255))
                 .addTraits(new FT_Flammable(1000000L), Fluids.LIQUID, new FT_Corrosive(70), new FT_Poison(true, 0), new FT_VentRadiation(0.01F));
        Fluids.metaOrder.add(NMASSTETRANOL);
        
        NMASS = new FluidType("NMASS", 5482996, 1, 2, 0, EnumSymbol.NONE)
                 .addTraits(Fluids.LIQUID, new FT_Corrosive(10), new FT_Poison(true, 0), new FT_VentRadiation(0.04F));
        Fluids.metaOrder.add(NMASS);
        
        SCUTTERBLOOD = new FluidType("SCUTTERBLOOD", 7083628, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID, Fluids.VISCOUS, Fluids.DELICIOUS);
        Fluids.metaOrder.add(SCUTTERBLOOD);
        
        HTCO4 = new FluidType("HTCO4", 6771796, 1, 3, 0, EnumSymbol.RADIATION).addTraits(Fluids.LIQUID, new FT_Corrosive(10), new FT_VentRadiation(0.5F));
        Fluids.metaOrder.add(HTCO4);
        
        EMILK = new FluidType("EMILK", 13619151, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(EMILK);
        
        CMILK = new FluidType("CMILK", 13619151, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(CMILK);
        
        CREAM = new FluidType("CREAM", 13619151, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.DELICIOUS, Fluids.LIQUID);
        Fluids.metaOrder.add(CREAM);
        
        DICYANOACETYLENE = new FluidType("DICYANOACETYLENE", 6773407, 1, 2, 1, EnumSymbol.NONE).addTraits(new FT_Flammable(4000000L), Fluids.GASEOUS);
        Fluids.metaOrder.add(DICYANOACETYLENE);
        
        MAGMA = new FluidType("MAGMA", 16724736, 3, 3, 3, EnumSymbol.NONE).addTraits(Fluids.LIQUID, Fluids.VISCOUS);
        Fluids.metaOrder.add(MAGMA);
        
        BRINE = new FluidType("BRINE", 13739838, 3, 3, 3, EnumSymbol.NONE).addTraits(Fluids.LIQUID, Fluids.VISCOUS);
        Fluids.metaOrder.add(BRINE);
        
        CONGLOMERA = new FluidType("CONGLOMERA", 3558727, 0, 0, 2, EnumSymbol.NONE).addTraits(Fluids.LIQUID, Fluids.VISCOUS);
        Fluids.metaOrder.add(CONGLOMERA);
        
        AQUEOUS_NICKEL = new FluidType("AQUEOUS_NICKEL", 14339770, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID);
        Fluids.metaOrder.add(AQUEOUS_NICKEL);
        
        HGAS = new FluidType("HGAS", 10064744, 0, 0, 0, EnumSymbol.ACID).addTraits(Fluids.GASEOUS, new FT_Corrosive(120));
        Fluids.metaOrder.add(HGAS);
        
        VINYL = new FluidType("VINYL", 10658466, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID);
        Fluids.metaOrder.add(VINYL);
        
        TCRUDE = new FluidType("TCRUDE", 334100, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID);
        Fluids.metaOrder.add(TCRUDE);
        
        CBENZ = new FluidType("CBENZ", 9553595, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID);
        Fluids.metaOrder.add(CBENZ);
        
        HALOLIGHT = new FluidType("HALOLIGHT", 11991503, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.LIQUID);
        Fluids.metaOrder.add(HALOLIGHT);
        
        LITHYDRO = new FluidType("LITHYDRO", 13749950, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(LITHYDRO);
        
        LITHCARBONATE = new FluidType("LITHCARBONATE", 13749950, 0, 0, 0, EnumSymbol.NONE).addTraits(Fluids.GASEOUS);
        Fluids.metaOrder.add(LITHCARBONATE);
    }

    /**
     * Space 新增的流体特性类（如 FT_Rocket）不在 HBM 本体 FluidTrait 的静态表里。
     * Fluids.writeDefaultTraits 会用 traitNameMap.inverse() 反查名字，缺了会 NPE；
     * 本体的 registerTrait 是 private，所以直接往两个 public 静态表里塞。
     */
    private static void registerSpaceTraits() {
        if (!com.hbm.inventory.fluid.trait.FluidTrait.traitNameMap.containsValue(FT_Rocket.class)) {
            com.hbm.inventory.fluid.trait.FluidTrait.traitNameMap.put("rocket", FT_Rocket.class);
            com.hbm.inventory.fluid.trait.FluidTrait.traitList.add(FT_Rocket.class);
        }
    }
}
