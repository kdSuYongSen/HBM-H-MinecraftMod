package com.hbm.hashup.invtweaks;

import java.awt.Point;
import org.apache.logging.log4j.Logger;

public class InvTweaksConfigSortingRule implements Comparable<InvTweaksConfigSortingRule> {
   private static final Logger log = InvTweaks.log;
   private String constraint;
   private int[] preferredPositions;
   private String keyword;
   private InvTweaksConfigSortingRuleType type;
   private int priority;
   private int containerSize;
   private int containerRowSize;

   public InvTweaksConfigSortingRule(InvTweaksItemTree tree, String constraint, String keyword, int containerSize, int containerRowSize) {
      super();
      this.keyword = keyword;
      this.constraint = constraint;
      this.containerSize = containerSize;
      this.containerRowSize = containerRowSize;
      this.type = getRuleType(constraint, containerRowSize);
      this.preferredPositions = this.getRulePreferredPositions(constraint);
      this.priority = this.type.getLowestPriority() + 100000 + tree.getKeywordDepth(keyword) * 1000 - tree.getKeywordOrder(keyword);
   }

   public InvTweaksConfigSortingRuleType getType() {
      return this.type;
   }

   public int[] getPreferredSlots() {
      return this.preferredPositions;
   }

   public String getKeyword() {
      return this.keyword;
   }

   public String getRawConstraint() {
      return this.constraint;
   }

   public int getPriority() {
      return this.priority;
   }

   public int compareTo(InvTweaksConfigSortingRule o) {
      return this.getPriority() - o.getPriority();
   }

   public int[] getRulePreferredPositions(String constraint) {
      return getRulePreferredPositions(constraint, this.containerSize, this.containerRowSize);
   }

   public static int[] getRulePreferredPositions(String constraint, int containerSize, int containerRowSize) {
      int[] result = null;
      int containerColumnSize = containerSize / containerRowSize;
      if (constraint.length() >= 5) {
         boolean vertical = false;
         if (constraint.contains("v")) {
            vertical = true;
            constraint = constraint.replaceAll("v", "");
         }

         String[] elements = constraint.split("-");
         if (elements.length == 2) {
            int[] slots1 = getRulePreferredPositions(elements[0], containerSize, containerRowSize);
            int[] slots2 = getRulePreferredPositions(elements[1], containerSize, containerRowSize);
            if (slots1.length == 1 && slots2.length == 1) {
               int slot1 = slots1[0];
               int slot2 = slots2[0];
               Point point1 = new Point(slot1 % containerRowSize, slot1 / containerRowSize);
               Point point2 = new Point(slot2 % containerRowSize, slot2 / containerRowSize);
               result = new int[(Math.abs(point2.y - point1.y) + 1) * (Math.abs(point2.x - point1.x) + 1)];
               int resultIndex = 0;
               if (vertical) {
                  for (Point p : new Point[]{point1, point2}) {
                     int buffer = p.x;
                     p.x = p.y;
                     p.y = buffer;
                  }
               }

               for (int y = point1.y; point1.y < point2.y ? y <= point2.y : y >= point2.y; y += point1.y < point2.y ? 1 : -1) {
                  for (int x = point1.x; point1.x < point2.x ? x <= point2.x : x >= point2.x; x += point1.x < point2.x ? 1 : -1) {
                     result[resultIndex++] = vertical ? index(containerRowSize, x, y) : index(containerRowSize, y, x);
                  }
               }

               if (constraint.contains("r")) {
                  reverseArray(result);
               }
            }
         }
      } else {
         int column = -1;
         int row = -1;
         boolean reverse = false;

         for (int i = 0; i < constraint.length(); i++) {
            char c = constraint.charAt(i);
            if (c >= '1' && c - '1' <= containerRowSize) {
               column = c - '1';
            } else if (c >= 'a' && c - 'a' <= containerColumnSize) {
               row = c - 'a';
            } else if (c == 'r') {
               reverse = true;
            }
         }

         if (column != -1 && row != -1) {
            result = new int[]{index(containerRowSize, row, column)};
         } else if (row != -1) {
            result = new int[containerRowSize];

            for (int ix = 0; ix < containerRowSize; ix++) {
               result[ix] = index(containerRowSize, row, reverse ? containerRowSize - 1 - ix : ix);
            }
         } else {
            result = new int[containerColumnSize];

            for (int ix = 0; ix < containerColumnSize; ix++) {
               result[ix] = index(containerRowSize, reverse ? ix : containerColumnSize - 1 - ix, column);
            }
         }
      }

      return result;
   }

   public static InvTweaksConfigSortingRuleType getRuleType(String constraint, int rowSize) {
      InvTweaksConfigSortingRuleType result = InvTweaksConfigSortingRuleType.SLOT;
      if (constraint.length() == 1 || constraint.length() == 2 && constraint.contains("r")) {
         constraint = constraint.replace("r", "");
         if (constraint.charAt(0) - '1' <= rowSize && constraint.charAt(0) >= '1') {
            result = InvTweaksConfigSortingRuleType.COLUMN;
         } else {
            result = InvTweaksConfigSortingRuleType.ROW;
         }
      } else if (constraint.length() > 4) {
         if (constraint.charAt(1) == constraint.charAt(4)) {
            result = InvTweaksConfigSortingRuleType.COLUMN;
         } else if (constraint.charAt(0) == constraint.charAt(3)) {
            result = InvTweaksConfigSortingRuleType.ROW;
         } else {
            result = InvTweaksConfigSortingRuleType.RECTANGLE;
         }
      }

      return result;
   }

   @Override
   public String toString() {
      return this.constraint + " " + this.keyword;
   }

   private static int index(int rowSize, int row, int column) {
      return row * rowSize + column;
   }

   private static void reverseArray(int[] data) {
      int left = 0;

      for (int right = data.length - 1; left < right; right--) {
         int temp = data[left];
         data[left] = data[right];
         data[right] = temp;
         left++;
      }
   }
}
