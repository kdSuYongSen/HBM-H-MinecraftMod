package com.hbm.items.tool;

import com.hbm.blocks.ModBlocks;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.util.ChatBuilder;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemOilDetector extends Item {
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(I18nUtil.format(this.getUnlocalizedName() + ".desc1"));
      list.add(I18nUtil.format(this.getUnlocalizedName() + ".desc2"));
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      boolean oil = false;
      boolean direct = false;
      int x = (int)player.posX;
      int y = (int)player.posY;
      int z = (int)player.posZ;

      for (int i = y + 15; i > 5; i--) {
         if (world.getBlock(x, i, z) == ModBlocks.ore_oil) {
            direct = true;
         }
      }

      for (int ix = y + 15; ix > 5; ix--) {
         if (world.getBlock(x + 5, ix, z) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixx = y + 15; ixx > 5; ixx--) {
         if (world.getBlock(x - 5, ixx, z) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxx = y + 15; ixxx > 5; ixxx--) {
         if (world.getBlock(x, ixxx, z + 5) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxx = y + 15; ixxxx > 5; ixxxx--) {
         if (world.getBlock(x, ixxxx, z - 5) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxx = y + 15; ixxxxx > 10; ixxxxx--) {
         if (world.getBlock(x + 10, ixxxxx, z) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxxx = y + 15; ixxxxxx > 10; ixxxxxx--) {
         if (world.getBlock(x - 10, ixxxxxx, z) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxxxx = y + 15; ixxxxxxx > 10; ixxxxxxx--) {
         if (world.getBlock(x, ixxxxxxx, z + 10) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxxxxx = y + 15; ixxxxxxxx > 10; ixxxxxxxx--) {
         if (world.getBlock(x, ixxxxxxxx, z - 10) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxxxxxx = y + 15; ixxxxxxxxx > 5; ixxxxxxxxx--) {
         if (world.getBlock(x + 5, ixxxxxxxxx, z + 5) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxxxxxxx = y + 15; ixxxxxxxxxx > 5; ixxxxxxxxxx--) {
         if (world.getBlock(x - 5, ixxxxxxxxxx, z + 5) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxxxxxxxx = y + 15; ixxxxxxxxxxx > 5; ixxxxxxxxxxx--) {
         if (world.getBlock(x + 5, ixxxxxxxxxxx, z - 5) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      for (int ixxxxxxxxxxxx = y + 15; ixxxxxxxxxxxx > 5; ixxxxxxxxxxxx--) {
         if (world.getBlock(x - 5, ixxxxxxxxxxxx, z - 5) == ModBlocks.ore_oil) {
            oil = true;
         }
      }

      if (direct) {
         oil = true;
      }

      if (!world.isRemote) {
         if (direct) {
            PacketDispatcher.wrapper
               .sendTo(
                  new PlayerInformPacket(
                     ChatBuilder.start("").nextTranslation(this.getUnlocalizedName() + ".bullseye").color(EnumChatFormatting.DARK_GREEN).flush(), 8
                  ),
                  (EntityPlayerMP)player
               );
         } else if (oil) {
            PacketDispatcher.wrapper
               .sendTo(
                  new PlayerInformPacket(
                     ChatBuilder.start("").nextTranslation(this.getUnlocalizedName() + ".detected").color(EnumChatFormatting.GOLD).flush(), 8
                  ),
                  (EntityPlayerMP)player
               );
         } else {
            PacketDispatcher.wrapper
               .sendTo(
                  new PlayerInformPacket(ChatBuilder.start("").nextTranslation(this.getUnlocalizedName() + ".noOil").color(EnumChatFormatting.RED).flush(), 8),
                  (EntityPlayerMP)player
               );
         }
      }

      world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
      player.swingItem();
      return stack;
   }
}
