package com.hbm.saveddata.satellites;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import com.hbm.tileentity.network.RTTYSystem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

public class SatelliteRelay extends SatelliteBase {
   public static final String CMD_RELAY = "relay";

   @Override
   public String getType() {
      return "DIMENSIONAL_RELAY";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.RELAY.ordinal())) + ".name", new Object[0]
         )
      };
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("relay") && cmd.length > 3) {
            int dim = IRORInteractive.parseInt(cmd[1]);
            String chan = cmd[2];
            World targetWorld = DimensionManager.getWorld(dim);
            if (targetWorld != null) {
               StringBuilder signal = new StringBuilder();

               for (int i = 3; i < cmd.length; i++) {
                  if (i > 3) {
                     signal.append(" ");
                  }

                  signal.append(cmd[i]);
               }

               RTTYSystem.broadcast(targetWorld, chan, signal.toString());
            }
         }
      }
   }
}
