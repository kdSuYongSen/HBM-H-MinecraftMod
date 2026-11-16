package com.hbm.util;

import com.hbm.tileentity.machine.rbmk.RBMKDials;
import net.minecraft.util.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public class GameRuleHelper {
   public static double getClampedDouble(World world, RBMKDials.RBMKKeys rule, double min, double max) {
      return MathHelper.clamp_double(parseDouble(world, world.getGameRules().getGameRuleStringValue(rule.keyString), (Double)rule.defValue), min, max);
   }

   public static int getClampedInt(World world, RBMKDials.RBMKKeys rule, int min, int max) {
      return MathHelper.clamp_int(parseInt(world, world.getGameRules().getGameRuleStringValue(rule.keyString), (Integer)rule.defValue), min, max);
   }

   public static double getDoubleMinimum(World world, RBMKDials.RBMKKeys rule, double min) {
      return Math.max(parseDouble(world, world.getGameRules().getGameRuleStringValue(rule.keyString), (Double)rule.defValue), min);
   }

   public static int getIntegerMinimum(World world, RBMKDials.RBMKKeys rule, int min) {
      return Math.max(parseInt(world, world.getGameRules().getGameRuleStringValue(rule.keyString), (Integer)rule.defValue), min);
   }

   public static double parseDouble(World world, String s, double def) {
      GameRules rules = world.getGameRules();
      if (s.isEmpty() && !rules.hasRule(s)) {
         rules.addGameRule(s, String.valueOf(def));
         return def;
      } else {
         try {
            return Double.parseDouble(s);
         } catch (Exception var6) {
            return def;
         }
      }
   }

   public static int parseInt(World world, String s, int def) {
      GameRules rules = world.getGameRules();
      if (s.isEmpty() && !rules.hasRule(s)) {
         rules.addGameRule(s, String.valueOf(def));
      }

      try {
         return Integer.parseInt(s);
      } catch (Exception var5) {
         return def;
      }
   }
}
