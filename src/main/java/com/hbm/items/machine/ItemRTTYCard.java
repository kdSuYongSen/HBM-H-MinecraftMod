package com.hbm.items.machine;

import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import li.cil.oc.api.Network;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.EnvironmentHost;
import li.cil.oc.api.network.Node;
import li.cil.oc.api.network.Visibility;
import li.cil.oc.api.prefab.AbstractValue;
import li.cil.oc.api.prefab.DriverItem;
import li.cil.oc.api.prefab.ManagedEnvironment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemRTTYCard extends Item {
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add(I18nUtil.resolveKey(this.getUnlocalizedName() + ".desc"));
      if (stack.hasTagCompound()) {
         NBTTagCompound nbt = stack.getTagCompound();
         if (nbt.hasKey("oc:data")) {
            NBTTagCompound data = nbt.getCompoundTag("oc:data");
            if (data.hasKey("node")) {
               NBTTagCompound node = data.getCompoundTag("node");
               if (node.hasKey("address")) {
                  String address = node.getString("address");
                  list.add(EnumChatFormatting.DARK_GRAY + address);
               }
            }
         }
      }

      list.add(EnumChatFormatting.DARK_GRAY + "Tier 2");
   }

   public static class Driver extends DriverItem {
      private static final int TIER_2 = 1;

      public Driver(Item item) {
         super(new ItemStack[]{new ItemStack(item)});
      }

      public String slot(ItemStack stack) {
         return "card";
      }

      public int tier(ItemStack stack) {
         return 1;
      }

      public ManagedEnvironment createEnvironment(ItemStack stack, EnvironmentHost host) {
         return new ItemRTTYCard.Environment(host);
      }
   }

   public static class Environment extends ManagedEnvironment {
      private final String NBT_EVENTS = "boundEvents";
      private final ConcurrentHashMap<String, Long> boundEvents = new ConcurrentHashMap<>();
      private final AtomicInteger eventCount = new AtomicInteger(0);
      private final EnvironmentHost host;

      public Environment(EnvironmentHost host) {
         this.host = host;
         this.setNode(Network.newNode(this, Visibility.Neighbors).withComponent("rtty").create());
      }

      public World world() {
         return this.host.world();
      }

      @Callback(
         direct = true,
         doc = "function(channel:string):handle -- Opens a handle to the given RTTY channel"
      )
      public Object[] open(Context context, Arguments args) {
         String channel = parseChannel(args);
         String cardAddress = this.node().address();
         ItemRTTYCard.RTTYChanHandle handle = new ItemRTTYCard.RTTYChanHandle(cardAddress, channel);
         return new Object[]{handle};
      }

      @Callback(
         direct = true,
         doc = "function(channel:string):boolean -- Binds an OS event to the given RTTY channel"
      )
      public Object[] bindEvent(Context context, Arguments args) {
         String channel = parseChannel(args);
         if (this.boundEvents.put(channel, -1L) == null) {
            this.eventCount.incrementAndGet();
         }

         return new Object[0];
      }

      @Callback(
         direct = true,
         doc = "function(channel:string) -- Uninds an OS event from the given RTTY channel"
      )
      public Object[] unbindEvent(Context context, Arguments args) {
         String channel = parseChannel(args);
         if (this.boundEvents.remove(channel) != null) {
            this.eventCount.decrementAndGet();
         }

         return new Object[0];
      }

      public void update() {
         if (this.eventCount.get() != 0) {
            World world = this.world();

            for (Entry<String, Long> event : this.boundEvents.entrySet()) {
               RTTYSystem.RTTYChannel chan = RTTYSystem.listen(world, event.getKey());
               if (chan != null && chan.timeStamp > event.getValue()) {
                  this.boundEvents.replace(event.getKey(), chan.timeStamp);
                  this.node().sendToReachable("computer.signal", new Object[]{event.getKey(), chan.signal});
               }
            }
         }
      }

      public boolean canUpdate() {
         return true;
      }

      public void save(NBTTagCompound nbt) {
         super.save(nbt);
         if (this.eventCount.get() != 0) {
            NBTTagList eventsTag = new NBTTagList();

            for (String event : this.boundEvents.keySet()) {
               eventsTag.appendTag(new NBTTagString(event));
            }

            nbt.setTag("boundEvents", eventsTag);
         }
      }

      public void load(NBTTagCompound nbt) {
         super.load(nbt);
         if (nbt.hasKey("boundEvents")) {
            NBTTagList eventsTag = nbt.getTagList("boundEvents", 8);

            for (int i = 0; i < eventsTag.tagCount(); i++) {
               String event = eventsTag.getStringTagAt(i);
               this.boundEvents.put(event, -1L);
               this.eventCount.incrementAndGet();
            }
         }
      }

      private static String parseChannel(Arguments args) {
         String channel = args.checkString(0);
         if (channel.isEmpty()) {
            throw new IllegalArgumentException("bad argument #1 (channel name expected, got no value)");
         } else {
            return channel;
         }
      }
   }

   public static class RTTYChanHandle extends AbstractValue {
      private static final String NBT_ADDRESS = "cardAddress";
      private static final String NBT_CHANNEL = "channel";
      private String cardAddress;
      private String channel;
      private long lastRead = -1L;

      public RTTYChanHandle() {
      }

      public RTTYChanHandle(String cardAddress, String channel) {
         this.cardAddress = cardAddress;
         this.channel = channel;
      }

      @Callback(
         direct = true,
         doc = "function():string -- Returns the channel name this handle is bound to"
      )
      public Object[] channel(Context context, Arguments args) {
         return new Object[]{this.channel};
      }

      @Callback(
         direct = false,
         doc = "function():any, boolean -- Reads the current signal from this handle's channel. Takes one minecraft tick to execute"
      )
      public Object[] readSync(Context context, Arguments args) {
         return this.read(context, args);
      }

      @Callback(
         direct = false,
         doc = "function(signal:any) -- Writes the given signal to this handle's channel. Takes one minecraft tick to execute"
      )
      public Object[] writeSync(Context context, Arguments args) {
         return this.write(context, args);
      }

      @Callback(
         direct = true,
         doc = "function():any, boolean -- Reads the current signal from this handle's channel"
      )
      public Object[] read(Context context, Arguments args) {
         World world = this.getWorld(context);
         RTTYSystem.RTTYChannel chan = RTTYSystem.listen(world, this.channel);
         if (chan == null) {
            return new Object[]{null, false};
         } else {
            boolean isNew = chan.timeStamp > this.lastRead;
            this.lastRead = chan.timeStamp;
            return new Object[]{chan.signal, isNew};
         }
      }

      @Callback(
         direct = true,
         doc = "function(signal:any) -- Writes the given signal to this handle's channel"
      )
      public Object[] write(Context context, Arguments args) {
         Object signal = args.isString(0) ? args.checkString(0) : args.checkAny(0);
         World world = this.getWorld(context);
         RTTYSystem.broadcast(world, this.channel, signal);
         return new Object[0];
      }

      public void save(NBTTagCompound nbt) {
         nbt.setString("cardAddress", this.cardAddress);
         nbt.setString("channel", this.channel);
      }

      public void load(NBTTagCompound nbt) {
         this.cardAddress = nbt.getString("cardAddress");
         this.channel = nbt.getString("channel");
      }

      private World getWorld(Context context) {
         Node node = context.node().network().node(this.cardAddress);
         if (node == null) {
            throw new IllegalArgumentException("no such component");
         } else {
            return ((ItemRTTYCard.Environment)node.host()).world();
         }
      }
   }
}
