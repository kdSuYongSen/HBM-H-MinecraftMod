package com.hbm.items.special;

import com.hbm.items.ISatChip;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemSatellite extends ItemEnumMulti implements ISatChip {
   public ItemSatellite() {
      super(ItemSatellite.EnumSatType.class, true, true);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.AQUA + I18nUtil.resolveKey("satchip.frequency") + ": " + this.getFreq(stack));
   }

   public static enum EnumSatType {
      SPY,
      SCANNER,
      RADAR,
      MINER_ASTRO,
      MINER_LUNAR,
      PRECISION_LASER,
      DEATH_RAY,
      XENIUM_RESONATOR,
      RELAY,
      DETECTOR,
      RAY_SCAN,
      SCIENCE,
      SCIENCE_ASSEMBLER,
      SCIENCE_SENSOR;
   }
}
