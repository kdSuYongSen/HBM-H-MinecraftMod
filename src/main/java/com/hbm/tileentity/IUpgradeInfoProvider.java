package com.hbm.tileentity;

import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.util.i18n.I18nUtil;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.util.EnumChatFormatting;

public interface IUpgradeInfoProvider {
   String KEY_ACID = "upgrade.acid";
   String KEY_BURN = "upgrade.burn";
   String KEY_CONSUMPTION = "upgrade.consumption";
   String KEY_COOLANT_CONSUMPTION = "upgrade.coolantConsumption";
   String KEY_DELAY = "upgrade.delay";
   String KEY_SPEED = "upgrade.speed";
   String KEY_EFFICIENCY = "upgrade.efficiency";
   String KEY_PRODUCTIVITY = "upgrade.productivity";
   String KEY_FORTUNE = "upgrade.fortune";
   String KEY_RANGE = "upgrade.range";

   boolean canProvideInfo(ItemMachineUpgrade.UpgradeType var1, int var2, boolean var3);

   void provideInfo(ItemMachineUpgrade.UpgradeType var1, int var2, List<String> var3, boolean var4);

   HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades();

   static String getStandardLabel(Block block) {
      return EnumChatFormatting.YELLOW + ">>> " + I18nUtil.resolveKey(block.getUnlocalizedName() + ".name") + " <<<";
   }
}
