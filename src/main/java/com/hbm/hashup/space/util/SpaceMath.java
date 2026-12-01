// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/util/BobMathUtil.java（1:1，仅重写包名）
package com.hbm.hashup.space.util;

import cpw.mods.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.ToIntFunction;
import javax.annotation.Nonnegative;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class SpaceMath {
   public static int min(int... nums) {
      int smallest = Integer.MAX_VALUE;

      for (int num : nums) {
         if (num < smallest) {
            smallest = num;
         }
      }

      return smallest;
   }

   public static int max(int... nums) {
      int largest = Integer.MIN_VALUE;

      for (int num : nums) {
         if (num > largest) {
            largest = num;
         }
      }

      return largest;
   }

   public static long min(long... nums) {
      long smallest = Long.MAX_VALUE;

      for (long num : nums) {
         if (num < smallest) {
            smallest = num;
         }
      }

      return smallest;
   }

   public static long max(long... nums) {
      long largest = Long.MIN_VALUE;

      for (long num : nums) {
         if (num > largest) {
            largest = num;
         }
      }

      return largest;
   }

   public static float min(float... nums) {
      float smallest = Float.MAX_VALUE;

      for (float num : nums) {
         if (num < smallest) {
            smallest = num;
         }
      }

      return smallest;
   }

   public static float max(float... nums) {
      float largest = Float.MIN_VALUE;

      for (float num : nums) {
         if (num > largest) {
            largest = num;
         }
      }

      return largest;
   }

   public static double min(double... nums) {
      double smallest = Double.MAX_VALUE;

      for (double num : nums) {
         if (num < smallest) {
            smallest = num;
         }
      }

      return smallest;
   }

   public static double max(double... nums) {
      double largest = Double.MIN_VALUE;

      for (double num : nums) {
         if (num > largest) {
            largest = num;
         }
      }

      return largest;
   }

   public static double safeClamp(double val, double min, double max) {
      val = MathHelper.clamp_double(val, min, max);
      if (val == Double.NaN) {
         val = (min + max) / 2.0;
      }

      return val;
   }

   public static Vec3 interpVec(Vec3 vec1, Vec3 vec2, float interp) {
      return Vec3.createVectorHelper(
         interp(vec1.xCoord, vec2.xCoord, interp), interp(vec1.yCoord, vec2.yCoord, interp), interp(vec1.zCoord, vec2.zCoord, interp)
      );
   }

   public static double interp(double x, double y, float interp) {
      return x + (y - x) * interp;
   }

   public static double interp(double x, double y, double interp) {
      return x + (y - x) * interp;
   }

   public static double getAngleFrom2DVecs(double x1, double z1, double x2, double z2) {
      double upper = x1 * x2 + z1 * z2;
      double lower = Math.sqrt(x1 * x1 + z1 * z1) * Math.sqrt(x2 * x2 + z2 * z2);
      double result = Math.toDegrees(Math.cos(upper / lower));
      if (result >= 180.0) {
         result -= 180.0;
      }

      return result;
   }

   public static double getCrossAngle(Vec3 vel, Vec3 rel) {
      vel.normalize();
      rel.normalize();
      double vecProd = rel.xCoord * vel.xCoord + rel.yCoord * vel.yCoord + rel.zCoord * vel.zCoord;
      double bot = rel.lengthVector() * vel.lengthVector();
      double angle = Math.acos(vecProd / bot) * 180.0 / Math.PI;
      if (angle >= 180.0) {
         angle -= 180.0;
      }

      return angle;
   }

   public static Vec3 getDirectionFromAxisAngle(float pitch, float yaw, double length) {
      double ox = -MathHelper.sin(yaw / 180.0F * (float) Math.PI) * MathHelper.cos(pitch / 180.0F * (float) Math.PI) * length;
      double oz = MathHelper.cos(yaw / 180.0F * (float) Math.PI) * MathHelper.cos(pitch / 180.0F * (float) Math.PI) * length;
      double oy = -MathHelper.sin(pitch / 180.0F * (float) Math.PI) * length;
      return Vec3.createVectorHelper(ox, oy, oz);
   }

   public static float remap(float num, float min1, float max1, float min2, float max2) {
      return (num - min1) / (max1 - min1) * (max2 - min2) + min2;
   }

   public static float remap01(float num, float min1, float max1) {
      return (num - min1) / (max1 - min1);
   }

   public static float remap01_clamp(float num, float min1, float max1) {
      return MathHelper.clamp_float((num - min1) / (max1 - min1), 0.0F, 1.0F);
   }

   public static ForgeDirection[] getShuffledDirs() {
      ForgeDirection[] dirs = new ForgeDirection[6];
      List<Integer> indices = new ArrayList<Integer>() {
         {
            this.add(0);
            this.add(1);
            this.add(2);
            this.add(3);
            this.add(4);
            this.add(5);
         }
      };
      Collections.shuffle(indices);

      for (int i = 0; i < 6; i++) {
         dirs[i] = ForgeDirection.getOrientation(indices.get(i));
      }

      return dirs;
   }

   public static String toPercentage(float amount, float total) {
      return NumberFormat.getPercentInstance().format((double)(amount / total));
   }

   public static String[] ticksToDate(long ticks) {
      int tickDay = 48000;
      int tickYear = tickDay * 100;
      String[] dateOut = new String[3];
      long year = Math.floorDiv(ticks, (long)tickYear);
      byte day = (byte)Math.floorDiv(ticks - tickYear * year, (long)tickDay);
      float time = (float)(ticks - (tickYear * year + tickDay * day));
      time = (float)convertScale(time, 0.0, tickDay, 0.0, 10.0);
      dateOut[0] = String.valueOf(year);
      dateOut[1] = String.valueOf((int)day);
      dateOut[2] = String.valueOf(time);
      return dateOut;
   }

   public static double convertScale(double toScale, double oldMin, double oldMax, double newMin, double newMax) {
      double prevRange = oldMax - oldMin;
      double newRange = newMax - newMin;
      return (toScale - oldMin) * newRange / prevRange + newMin;
   }

   public static double roundDecimal(double num, @Nonnegative int digits) {
      if (digits < 0) {
         throw new IllegalArgumentException("Attempted negative number in non-negative field! Attempted value: " + digits);
      } else {
         return new BigDecimal(num).setScale(digits, RoundingMode.HALF_UP).doubleValue();
      }
   }

   public static String format(Number amount) {
      return String.format(Locale.US, "%,d", amount);
   }

   public static boolean getBlink() {
      return System.currentTimeMillis() % 1000L < 500L;
   }

   public static String getShortNumber(long l) {
      if (l >= Math.pow(10.0, 18.0)) {
         double res = l / Math.pow(10.0, 18.0);
         res = Math.round(res * 100.0) / 100.0;
         return res + "E";
      } else if (l >= Math.pow(10.0, 15.0)) {
         double res = l / Math.pow(10.0, 15.0);
         res = Math.round(res * 100.0) / 100.0;
         return res + "P";
      } else if (l >= Math.pow(10.0, 12.0)) {
         double res = l / Math.pow(10.0, 12.0);
         res = Math.round(res * 100.0) / 100.0;
         return res + "T";
      } else if (l >= Math.pow(10.0, 9.0)) {
         double res = l / Math.pow(10.0, 9.0);
         res = Math.round(res * 100.0) / 100.0;
         return res + "G";
      } else if (l >= Math.pow(10.0, 6.0)) {
         double res = l / Math.pow(10.0, 6.0);
         res = Math.round(res * 100.0) / 100.0;
         return res + "M";
      } else if (l >= Math.pow(10.0, 3.0)) {
         double res = l / Math.pow(10.0, 3.0);
         res = Math.round(res * 100.0) / 100.0;
         return res + "k";
      } else {
         return Long.toString(l);
      }
   }

   public static double squirt(double x) {
      return Math.sqrt(x + 1.0 / ((x + 2.0) * (x + 2.0))) - 1.0 / (x + 2.0);
   }

   public static void setPi(double pi) {
      Field field = ReflectionHelper.findField(Math.class, new String[]{"PI"});

      try {
         field.setDouble(null, pi);
      } catch (Exception var4) {
      }
   }

   public static double angularDifference(double alpha, double beta) {
      double delta = (beta - alpha + 180.0) % 360.0 - 180.0;
      return delta < -180.0 ? delta + 360.0 : delta;
   }

   public static int[] intCollectionToArray(Collection<Integer> in) {
      return intCollectionToArray(in, i -> (Integer)i);
   }

   public static int[] intCollectionToArray(Collection<Integer> in, ToIntFunction<? super Object> mapper) {
      return Arrays.stream(in.toArray()).mapToInt(mapper).toArray();
   }

   public static int[] collectionToIntArray(Collection<? extends Object> in, ToIntFunction<? super Object> mapper) {
      return Arrays.stream(in.toArray()).mapToInt(mapper).toArray();
   }

   public static int floor(double value) {
      int i = (int)value;
      return value < i ? i - 1 : i;
   }

   public static long lfloor(double value) {
      long l = (long)value;
      return value < l ? l - 1L : l;
   }

   public static double perlinFade(double value) {
      return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
   }

   public static double perlinFadeDerivative(double value) {
      return 30.0 * value * value * (value - 1.0) * (value - 1.0);
   }

   public static double lerp(double delta, double start, double end) {
      return start + delta * (end - start);
   }

   public static double clerp(double delta, double start, double end) {
      double angle = ((end - start) % 360.0 + 540.0) % 360.0 - 180.0;
      return start + angle * delta;
   }

   public static double lerp2(double deltaX, double deltaY, double x0y0, double x1y0, double x0y1, double x1y1) {
      return lerp(deltaY, lerp(deltaX, x0y0, x1y0), lerp(deltaX, x0y1, x1y1));
   }

   public static double lerp3(
      double deltaX,
      double deltaY,
      double deltaZ,
      double x0y0z0,
      double x1y0z0,
      double x0y1z0,
      double x1y1z0,
      double x0y0z1,
      double x1y0z1,
      double x0y1z1,
      double x1y1z1
   ) {
      return lerp(deltaZ, lerp2(deltaX, deltaY, x0y0z0, x1y0z0, x0y1z0, x1y1z0), lerp2(deltaX, deltaY, x0y0z1, x1y0z1, x0y1z1, x1y1z1));
   }

   public static double clamp(double value, double min, double max) {
      if (value < min) {
         return min;
      } else {
         return value > max ? max : value;
      }
   }

   public static double getLerpProgress(double value, double start, double end) {
      return (value - start) / (end - start);
   }

   public static double lerpFromProgress(double lerpValue, double lerpStart, double lerpEnd, double start, double end) {
      return lerp(getLerpProgress(lerpValue, lerpStart, lerpEnd), start, end);
   }

   public static double clampedLerp(double start, double end, double delta) {
      if (delta < 0.0) {
         return start;
      } else {
         return delta > 1.0 ? end : lerp(delta, start, end);
      }
   }

   public static void shuffleIntArray(int[] array) {
      Random rand = new Random();

      for (int i = array.length - 1; i > 0; i--) {
         int r = rand.nextInt(i + 1);
         int temp = array[r];
         array[r] = array[i];
         array[i] = temp;
      }
   }

   public static void reverseIntArray(int[] array) {
      int len = array.length;

      for (int i = 0; i < len / 2; i++) {
         int temp = array[i];
         array[i] = array[len - 1 - i];
         array[len - 1 - i] = temp;
      }
   }

   public static double sps(double x) {
      return Math.sin((Math.PI / 2) * Math.cos(x));
   }

   public static double sws(double x, double squarination) {
      double s = Math.sin(x);
      return Math.pow(Math.abs(s), 2.0 - squarination) / s;
   }
}
