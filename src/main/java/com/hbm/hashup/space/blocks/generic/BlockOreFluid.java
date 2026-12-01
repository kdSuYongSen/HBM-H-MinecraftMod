// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockOreFluid.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import java.util.HashMap;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class BlockOreFluid extends SpaceBlockOre {
   private final Block empty;
   private final BlockOreFluid.ReserveType type;
   Random rand = new Random();
   private static HashMap<Block, Block> emptyToFull = new HashMap<>();

   public BlockOreFluid(Material mat, Block empty, BlockOreFluid.ReserveType type) {
      super(mat);
      this.empty = empty;
      this.type = type;
      emptyToFull.put(empty, this);
   }

   public String getUnlocalizedReserveType() {
      switch (this.type) {
         case GAS:
            return "_gas";
         case BRINE:
            return "_brine";
         default:
            return "";
      }
   }

   public FluidType getPrimaryFluid(int meta) {
      switch (this.type) {
         case GAS:
            return Fluids.GAS;
         case BRINE:
            return SpaceFluids.BRINE;
         case OIL:
            if (meta == SolarSystem.Body.LAYTHE.ordinal()) {
               return Fluids.OIL_DS;
            } else {
               if (meta == SolarSystem.Body.TEKTO.ordinal()) {
                  return SpaceFluids.TCRUDE;
               }

               return Fluids.OIL;
            }
         default:
            return Fluids.NONE;
      }
   }

   public FluidType getSecondaryFluid(int meta) {
      switch (this.type) {
         case GAS:
            return Fluids.PETROLEUM;
         case OIL:
            if (meta == SolarSystem.Body.TEKTO.ordinal()) {
               return SpaceFluids.HGAS;
            }

            return Fluids.GAS;
         default:
            return Fluids.NONE;
      }
   }

   public int getBlockFluidAmount(int meta) {
      switch (this.type) {
         case GAS:
            return 100;
         case OIL:
            return 250;
         default:
            return 0;
      }
   }

   public int getPrimaryFluidAmount(int meta) {
      if (this.empty == null) {
         return meta == SolarSystem.Body.TEKTO.ordinal() ? SpaceWorldOptions.tektoBedrockOilPerDeposit : SpaceWorldOptions.bedrockOilPerDeposit;
      } else if (meta == SolarSystem.Body.DUNA.ordinal()) {
         return SpaceWorldOptions.dunaOilPerDeposit;
      } else if (meta == SolarSystem.Body.LAYTHE.ordinal()) {
         return SpaceWorldOptions.laytheOilPerDeposit;
      } else if (meta == SolarSystem.Body.EVE.ordinal()) {
         return SpaceWorldOptions.eveGasPerDeposit;
      } else if (meta == SolarSystem.Body.MUN.ordinal()) {
         return SpaceWorldOptions.munBrinePerDeposit;
      } else if (meta == SolarSystem.Body.MINMUS.ordinal()) {
         return SpaceWorldOptions.minmusBrinePerDeposit;
      } else if (meta == SolarSystem.Body.IKE.ordinal()) {
         return SpaceWorldOptions.ikeBrinePerDeposit;
      } else {
         return meta == SolarSystem.Body.TEKTO.ordinal() ? SpaceWorldOptions.tektoOilPerDeposit : SpaceWorldOptions.earthOilPerDeposit;
      }
   }

   public int getSecondaryFluidAmount(int meta) {
      if (this.empty == null) {
         return meta == SolarSystem.Body.TEKTO.ordinal()
            ? SpaceWorldOptions.tektoBedrockGasPerDepositMin + this.rand.nextInt(SpaceWorldOptions.tektoBedrockGasPerDepositMax - SpaceWorldOptions.tektoBedrockGasPerDepositMin)
            : SpaceWorldOptions.bedrockGasPerDepositMin + this.rand.nextInt(SpaceWorldOptions.bedrockGasPerDepositMax - SpaceWorldOptions.bedrockGasPerDepositMin);
      } else if (meta == SolarSystem.Body.DUNA.ordinal()) {
         return SpaceWorldOptions.dunaGasPerDepositMin + this.rand.nextInt(SpaceWorldOptions.dunaGasPerDepositMax - SpaceWorldOptions.dunaGasPerDepositMin);
      } else if (meta == SolarSystem.Body.LAYTHE.ordinal()) {
         return SpaceWorldOptions.laytheGasPerDepositMin + this.rand.nextInt(SpaceWorldOptions.laytheGasPerDepositMax - SpaceWorldOptions.laytheGasPerDepositMin);
      } else if (meta == SolarSystem.Body.EVE.ordinal()) {
         return SpaceWorldOptions.evePetPerDepositMin + this.rand.nextInt(SpaceWorldOptions.evePetPerDepositMax - SpaceWorldOptions.evePetPerDepositMin);
      } else {
         return meta == SolarSystem.Body.TEKTO.ordinal()
            ? SpaceWorldOptions.tektoGasPerDepositMin + this.rand.nextInt(SpaceWorldOptions.tektoGasPerDepositMax - SpaceWorldOptions.tektoGasPerDepositMin)
            : SpaceWorldOptions.earthGasPerDepositMin + this.rand.nextInt(SpaceWorldOptions.earthGasPerDepositMax - SpaceWorldOptions.earthGasPerDepositMin);
      }
   }

   private double getDrainChance(int meta) {
      if (this.empty == null) {
         return 0.0;
      } else if (meta == SolarSystem.Body.DUNA.ordinal()) {
         return SpaceWorldOptions.dunaOilDrainChance;
      } else if (meta == SolarSystem.Body.LAYTHE.ordinal()) {
         return SpaceWorldOptions.laytheOilDrainChance;
      } else if (meta == SolarSystem.Body.EVE.ordinal()) {
         return SpaceWorldOptions.eveGasDrainChance;
      } else if (meta == SolarSystem.Body.MUN.ordinal()) {
         return SpaceWorldOptions.munBrineDrainChance;
      } else if (meta == SolarSystem.Body.MINMUS.ordinal()) {
         return SpaceWorldOptions.minmusBrineDrainChance;
      } else if (meta == SolarSystem.Body.IKE.ordinal()) {
         return SpaceWorldOptions.ikeBrineDrainChance;
      } else {
         return meta == SolarSystem.Body.TEKTO.ordinal() ? SpaceWorldOptions.tektoOilDrainChance : SpaceWorldOptions.earthOilDrainChance;
      }
   }

   public void drain(World world, int x, int y, int z, int meta, double chanceMultiplier) {
      if (this.empty != null) {
         if (world.rand.nextDouble() < this.getDrainChance(meta) * chanceMultiplier) {
            world.setBlock(x, y, z, this.empty, meta, 3);
         }
      }
   }

   public boolean requiresFracking() {
      return this.empty == null;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (this.empty != null) {
         int meta = world.getBlockMetadata(x, y, z);
         if (world.getBlock(x, y - 1, z) == this.empty) {
            world.setBlock(x, y, z, this.empty, meta, 3);
            world.setBlock(x, y - 1, z, this, meta, 3);
         }
      }
   }

   public static Block getFullBlock(Block block) {
      return emptyToFull.get(block);
   }

   public static enum ReserveType {
      OIL,
      GAS,
      BRINE;
   }
}
