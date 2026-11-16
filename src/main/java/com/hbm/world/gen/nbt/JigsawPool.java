package com.hbm.world.gen.nbt;

import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class JigsawPool {
   List<Tuple.Pair<JigsawPiece, Integer>> pieces = new ArrayList<>();
   int totalWeight = 0;
   public String fallback;
   private boolean isClone;

   public void add(JigsawPiece piece, int weight) {
      if (weight <= 0) {
         throw new IllegalStateException("JigsawPool spawn weight must be positive!");
      } else {
         this.pieces.add(new Tuple.Pair<>(piece, weight));
         this.totalWeight += weight;
      }
   }

   public int getAverageWeight() {
      return this.pieces.size() == 0 ? 1 : this.totalWeight / this.pieces.size();
   }

   protected JigsawPool clone() {
      JigsawPool clone = new JigsawPool();
      clone.pieces = new ArrayList<>(this.pieces);
      clone.fallback = this.fallback;
      clone.totalWeight = this.totalWeight;
      clone.isClone = true;
      return clone;
   }

   public JigsawPiece get(Random rand) {
      if (this.totalWeight <= 0) {
         return null;
      } else {
         int weight = rand.nextInt(this.totalWeight);

         for (int i = 0; i < this.pieces.size(); i++) {
            Tuple.Pair<JigsawPiece, Integer> pair = this.pieces.get(i);
            weight -= pair.getValue();
            if (weight < 0) {
               if (this.isClone) {
                  this.pieces.remove(i);
                  this.totalWeight = this.totalWeight - pair.getValue();
               }

               return pair.getKey();
            }
         }

         return null;
      }
   }
}
