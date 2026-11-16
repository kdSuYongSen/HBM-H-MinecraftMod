package com.hbm.saveddata.satellites;

import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class SatelliteLunarMiner extends SatelliteMiner {
   @Override
   public String getType() {
      return "LUNAR_MINER";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      int progress = (int)Math.round(this.progress * 100.0);
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.MINER_LUNAR.ordinal())) + ".name",
            new Object[0]
         ),
         new ChatComponentTranslation("satellite.minerprogress", new Object[]{progress + "%"})
      };
   }

   static {
      SatelliteMiner.registerCargo(SatelliteLunarMiner.class, "POOL_SAT_LUNAR");
   }
}
