package com.hbm.render.anim;

import com.hbm.interfaces.NotableComments;
import com.hbm.util.Clock;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@NotableComments
public class HbmAnimations {
   public static final HbmAnimations.Animation[][] hotbar = new HbmAnimations.Animation[9][8];

   public static HbmAnimations.Animation getRelevantAnim() {
      return getRelevantAnim(0);
   }

   public static HbmAnimations.Animation getRelevantAnim(int index) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      int slot = player.inventory.currentItem;
      ItemStack stack = player.getHeldItem();
      if (stack == null) {
         return null;
      } else {
         if (slot < 0 || slot > 8) {
            slot = Math.abs(slot) % 9;
         }

         if (hotbar[slot][index] == null) {
            return null;
         } else {
            return hotbar[slot][index].key.equals(stack.getItem().getUnlocalizedName()) ? hotbar[slot][index] : null;
         }
      }
   }

   public static double[] getRelevantTransformation(String bus) {
      return getRelevantTransformation(bus, 0);
   }

   public static double[] getRelevantTransformation(String bus, int index) {
      HbmAnimations.Animation anim = getRelevantAnim(index);
      if (anim != null) {
         BusAnimation buses = anim.animation;
         int millis = (int)(Clock.get_ms() - anim.startMillis);
         BusAnimationSequence seq = buses.getBus(bus);
         if (seq != null) {
            double[] trans = seq.getTransformation(millis);
            if (trans != null) {
               return trans;
            }
         }
      }

      return new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 2.0};
   }

   public static void applyRelevantTransformation(String bus) {
      applyRelevantTransformation(bus, 0);
   }

   public static void applyRelevantTransformation(String bus, int index) {
      double[] transform = getRelevantTransformation(bus, index);
      int[] rot = new int[]{(int)transform[12], (int)transform[13], (int)transform[14]};
      GL11.glTranslated(transform[0], transform[1], transform[2]);
      GL11.glRotated(transform[3 + rot[0]], rot[0] == 0 ? 1.0 : 0.0, rot[0] == 1 ? 1.0 : 0.0, rot[0] == 2 ? 1.0 : 0.0);
      GL11.glRotated(transform[3 + rot[1]], rot[1] == 0 ? 1.0 : 0.0, rot[1] == 1 ? 1.0 : 0.0, rot[1] == 2 ? 1.0 : 0.0);
      GL11.glRotated(transform[3 + rot[2]], rot[2] == 0 ? 1.0 : 0.0, rot[2] == 1 ? 1.0 : 0.0, rot[2] == 2 ? 1.0 : 0.0);
      GL11.glTranslated(-transform[9], -transform[10], -transform[11]);
      GL11.glScaled(transform[6], transform[7], transform[8]);
   }

   public static class Animation {
      public String key;
      public long startMillis;
      public BusAnimation animation;
      public boolean holdLastFrame = false;

      public Animation(String key, long startMillis, BusAnimation animation) {
         this.key = key;
         this.startMillis = startMillis;
         this.animation = animation;
      }

      public Animation(String key, long startMillis, BusAnimation animation, boolean holdLastFrame) {
         this(key, startMillis, animation);
         this.holdLastFrame = holdLastFrame;
      }
   }
}
