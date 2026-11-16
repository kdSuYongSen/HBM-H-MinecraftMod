package com.hbm.util;

import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.LongAdder;

public class ConcurrentBitSet {
   private final AtomicLongArray words;
   private final int size;
   private final LongAdder bitCount = new LongAdder();

   public ConcurrentBitSet(int size) {
      this.size = size;
      int wordCount = size + 63 >>> 6;
      this.words = new AtomicLongArray(wordCount);
   }

   public void set(int bit) {
      if (bit >= 0 && bit < this.size) {
         int wordIndex = bit >>> 6;
         long mask = 1L << (bit & 63);

         long oldWord;
         long newWord;
         do {
            oldWord = this.words.get(wordIndex);
            newWord = oldWord | mask;
            if (oldWord == newWord) {
               return;
            }
         } while (!this.words.compareAndSet(wordIndex, oldWord, newWord));

         this.bitCount.increment();
      }
   }

   public void clear(int bit) {
      if (bit >= 0 && bit < this.size) {
         int wordIndex = bit >>> 6;
         long mask = ~(1L << (bit & 63));

         long oldWord;
         long newWord;
         do {
            oldWord = this.words.get(wordIndex);
            newWord = oldWord & mask;
            if (oldWord == newWord) {
               return;
            }
         } while (!this.words.compareAndSet(wordIndex, oldWord, newWord));

         this.bitCount.decrement();
      }
   }

   public int nextSetBit(int from) {
      if (from < 0) {
         from = 0;
      }

      int wordIndex = from >>> 6;
      if (wordIndex >= this.words.length()) {
         return -1;
      } else {
         long word;
         for (word = this.words.get(wordIndex) & -1L << (from & 63); word == 0L; word = this.words.get(wordIndex)) {
            if (++wordIndex >= this.words.length()) {
               return -1;
            }
         }

         int idx = (wordIndex << 6) + Long.numberOfTrailingZeros(word);
         return idx < this.size ? idx : -1;
      }
   }

   public boolean isEmpty() {
      return this.bitCount.sum() == 0L;
   }

   public long cardinality() {
      return this.bitCount.sum();
   }
}
