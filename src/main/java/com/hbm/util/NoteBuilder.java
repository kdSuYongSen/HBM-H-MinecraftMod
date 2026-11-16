package com.hbm.util;

public class NoteBuilder {
   private String beat = "";

   public static NoteBuilder start() {
      return new NoteBuilder();
   }

   public NoteBuilder add(NoteBuilder.Instrument instrument, NoteBuilder.Note note, NoteBuilder.Octave octave) {
      if (!this.beat.isEmpty()) {
         this.beat = this.beat + "-";
      }

      String result = instrument.ordinal() + ":" + note.ordinal() + ":" + octave.ordinal();
      this.beat = this.beat + result;
      return this;
   }

   public String end() {
      return this.beat;
   }

   public static Tuple.Triplet<NoteBuilder.Instrument, NoteBuilder.Note, NoteBuilder.Octave>[] translate(String beat) {
      String[] hits = beat.split("-");
      Tuple.Triplet<NoteBuilder.Instrument, NoteBuilder.Note, NoteBuilder.Octave>[] notes = new Tuple.Triplet[hits.length];

      try {
         for (int i = 0; i < hits.length; i++) {
            String[] components = hits[i].split(":");
            NoteBuilder.Instrument instrument = NoteBuilder.Instrument.values()[Integer.parseInt(components[0])];
            NoteBuilder.Note note = NoteBuilder.Note.values()[Integer.parseInt(components[1])];
            NoteBuilder.Octave octave = NoteBuilder.Octave.values()[Integer.parseInt(components[2])];
            notes[i] = new Tuple.Triplet<>(instrument, note, octave);
         }

         return notes;
      } catch (Exception var8) {
         return new Tuple.Triplet[0];
      }
   }

   public static enum Instrument {
      PIANO,
      BASSDRUM,
      SNARE,
      CLICKS,
      BASSGUITAR;
   }

   public static enum Note {
      F_SHARP,
      G,
      G_SHARP,
      A,
      A_SHARP,
      B,
      C,
      C_SHARP,
      D,
      D_SHARP,
      E,
      F;
   }

   public static enum Octave {
      LOW,
      MID,
      HIGH;
   }
}
