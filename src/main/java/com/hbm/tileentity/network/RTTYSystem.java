package com.hbm.tileentity.network;

import com.hbm.interfaces.NotableComments;
import com.hbm.util.NoteBuilder;
import com.hbm.util.Tuple;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import org.apache.commons.lang3.math.NumberUtils;

public class RTTYSystem {
   public static ConcurrentHashMap<Tuple.Pair<World, String>, RTTYSystem.RTTYChannel> broadcast = new ConcurrentHashMap<>();
   public static ConcurrentHashMap<Tuple.Pair<World, String>, Object> newMessages = new ConcurrentHashMap<>();

   public static void broadcast(World world, String channelName, Object signal) {
      Tuple.Pair identifier = new Tuple.Pair<>(world, channelName);
      if (NumberUtils.isNumber("" + signal) && newMessages.containsKey(identifier)) {
         Object existing = newMessages.get(identifier);
         if (NumberUtils.isNumber("" + existing)) {
            try {
               long first = Long.parseLong("" + signal);
               long second = Long.parseLong("" + existing);
               newMessages.put(identifier, "" + (first + second));
               return;
            } catch (Exception var9) {
            }
         }
      }

      newMessages.put(identifier, signal);
   }

   public static RTTYSystem.RTTYChannel listen(World world, String channelName) {
      return broadcast.get(new Tuple.Pair<>(world, channelName));
   }

   public static void updateBroadcastQueue() {
      for (Entry<Tuple.Pair<World, String>, Object> worldEntry : newMessages.entrySet()) {
         Tuple.Pair<World, String> identifier = worldEntry.getKey();
         Object lastSignal = worldEntry.getValue();
         RTTYSystem.RTTYChannel channel = new RTTYSystem.RTTYChannel();
         channel.timeStamp = identifier.getKey().getTotalWorldTime();
         channel.signal = lastSignal;
         broadcast.put(identifier, channel);
      }

      HashMap<Tuple.Pair<World, String>, RTTYSystem.RTTYChannel> toAdd = new HashMap<>();

      for (World world : MinecraftServer.getServer().worldServers) {
         RTTYSystem.RTTYChannel chan = new RTTYSystem.RTTYChannel();
         chan.timeStamp = world.getTotalWorldTime();
         chan.signal = getTestSender(chan.timeStamp);
         toAdd.put(new Tuple.Pair<>(world, "2012-08-06"), chan);
      }

      broadcast.putAll(toAdd);
      newMessages.clear();
   }

   public static Object getTestSender(long timeStamp) {
      int tempo = 4;
      int time = (int)(timeStamp % (tempo * 160));
      NoteBuilder.Instrument flute = NoteBuilder.Instrument.PIANO;
      NoteBuilder.Instrument accordion = NoteBuilder.Instrument.BASSGUITAR;
      if (time == tempo * 0) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 2) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 4) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 6) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 8) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 12) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 14) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 16) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 18) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 20) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 24) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 26) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 28) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 30) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 32) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 36) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 38) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 40) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 42) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 44) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 48) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 50) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 52) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 54) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 56) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 58) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 60) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.LOW)
            .add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 64) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.E, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 66) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 67) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 68) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.E, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 69) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 70) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.E, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 71) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.B, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 72) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.LOW)
            .add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 76) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 78) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 80) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 81) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.G, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 82) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 84) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 88) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 90) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 92) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 93) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID).add(flute, NoteBuilder.Note.G, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 94) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.E, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 96) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 100) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 101) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 102) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 104) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 106) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 107) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 108) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 112) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.E, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 114) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 115) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 116) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.E, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 117) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 118) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.E, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 119) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.C, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 120) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.B, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID)
            .end();
      } else if (time == tempo * 124) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 126) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 128) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.MID)
            .add(flute, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 129) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.G, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 130) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 132) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.E, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.MID)
            .add(accordion, NoteBuilder.Note.G, NoteBuilder.Octave.LOW)
            .end();
      } else if (time == tempo * 134) {
         return NoteBuilder.start().add(flute, NoteBuilder.Note.A, NoteBuilder.Octave.MID).end();
      } else if (time == tempo * 136) {
         return NoteBuilder.start().add(accordion, NoteBuilder.Note.C, NoteBuilder.Octave.LOW).add(flute, NoteBuilder.Note.D, NoteBuilder.Octave.LOW).end();
      } else if (time == tempo * 138) {
         return NoteBuilder.start()
            .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
            .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.MID)
            .end();
      } else {
         return time == tempo * 140
            ? NoteBuilder.start()
               .add(accordion, NoteBuilder.Note.D, NoteBuilder.Octave.LOW)
               .add(accordion, NoteBuilder.Note.F, NoteBuilder.Octave.LOW)
               .add(accordion, NoteBuilder.Note.A, NoteBuilder.Octave.MID)
               .end()
            : "";
      }
   }

   @NotableComments
   public static class RTTYChannel {
      public long timeStamp = -1L;
      public Object signal;
   }

   public static enum RTTYSpecialSignal {
      BEGIN_TTY,
      STOP_TTY,
      PRINT_BUFFER;
   }
}
