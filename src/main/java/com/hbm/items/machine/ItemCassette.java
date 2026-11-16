package com.hbm.items.machine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

public class ItemCassette extends Item {
   IIcon overlayIcon;

   public ItemCassette() {
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tabs, List list) {
      for (int i = 1; i < ItemCassette.TrackType.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (stack.getItem() instanceof ItemCassette) {
         list.add("Siren sound cassette:");
         list.add("   Name: " + ItemCassette.TrackType.getEnum(stack.getItemDamage()).getTrackTitle());
         list.add("   Type: " + ItemCassette.TrackType.getEnum(stack.getItemDamage()).getType().name());
         list.add("   Volume: " + ItemCassette.TrackType.getEnum(stack.getItemDamage()).getVolume());
      }
   }

   public static ItemCassette.TrackType getType(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemCassette ? ItemCassette.TrackType.getEnum(stack.getItemDamage()) : ItemCassette.TrackType.NULL;
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister p_94581_1_) {
      super.registerIcons(p_94581_1_);
      this.overlayIcon = p_94581_1_.registerIcon("hbm:cassette_overlay");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
      return pass == 1 ? this.overlayIcon : super.getIconFromDamageForRenderPass(meta, pass);
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      if (pass == 0) {
         return 16777215;
      } else {
         int j = ItemCassette.TrackType.getEnum(stack.getItemDamage()).getColor();
         if (j < 0) {
            j = 16777215;
         }

         return j;
      }
   }

   public static enum SoundType {
      LOOP,
      PASS,
      SOUND;
   }

   public static enum TrackType {
      NULL(" ", null, ItemCassette.SoundType.SOUND, 0, 0),
      HATCH("Hatch Siren", new ResourceLocation("hbm:alarm.hatch"), ItemCassette.SoundType.LOOP, 3358839, 250),
      ATUOPILOT("Autopilot Disconnected", new ResourceLocation("hbm:alarm.autopilot"), ItemCassette.SoundType.LOOP, 11908533, 50),
      AMS_SIREN("AMS Siren", new ResourceLocation("hbm:alarm.amsSiren"), ItemCassette.SoundType.LOOP, 15055698, 50),
      BLAST_DOOR("Blast Door Alarm", new ResourceLocation("hbm:alarm.blastDoorAlarm"), ItemCassette.SoundType.LOOP, 11665408, 50),
      APC_LOOP("APC Siren", new ResourceLocation("hbm:alarm.apcLoop"), ItemCassette.SoundType.LOOP, 3565216, 50),
      KLAXON("Klaxon", new ResourceLocation("hbm:alarm.klaxon"), ItemCassette.SoundType.LOOP, 8421504, 50),
      KLAXON_A("Vault Door Alarm", new ResourceLocation("hbm:alarm.foKlaxonA"), ItemCassette.SoundType.LOOP, 9208075, 50),
      KLAXON_B("Security Alert", new ResourceLocation("hbm:alarm.foKlaxonB"), ItemCassette.SoundType.LOOP, 7766414, 50),
      SIREN("Standard Siren", new ResourceLocation("hbm:alarm.regularSiren"), ItemCassette.SoundType.LOOP, 6684672, 100),
      CLASSIC("Classic Siren", new ResourceLocation("hbm:alarm.classic"), ItemCassette.SoundType.LOOP, 12636136, 100),
      BANK_ALARM("Bank Alarm", new ResourceLocation("hbm:alarm.bankAlarm"), ItemCassette.SoundType.LOOP, 3572962, 100),
      BEEP_SIREN("Beep Siren", new ResourceLocation("hbm:alarm.beepSiren"), ItemCassette.SoundType.LOOP, 13882323, 100),
      CONTAINER_ALARM("Container Alarm", new ResourceLocation("hbm:alarm.containerAlarm"), ItemCassette.SoundType.LOOP, 14727839, 100),
      SWEEP_SIREN("Sweep Siren", new ResourceLocation("hbm:alarm.sweepSiren"), ItemCassette.SoundType.LOOP, 15592026, 500),
      STRIDER_SIREN("Missile Silo Siren", new ResourceLocation("hbm:alarm.striderSiren"), ItemCassette.SoundType.LOOP, 11250586, 500),
      AIR_RAID("Air Raid Siren", new ResourceLocation("hbm:alarm.airRaid"), ItemCassette.SoundType.LOOP, 14628757, 500),
      NOSTROMO_SIREN("Nostromo Self Destruct", new ResourceLocation("hbm:alarm.nostromoSiren"), ItemCassette.SoundType.LOOP, 6150144, 100),
      EAS_ALARM("EAS Alarm Screech", new ResourceLocation("hbm:alarm.easAlarm"), ItemCassette.SoundType.LOOP, 11774145, 50),
      APC_PASS("APC Pass", new ResourceLocation("hbm:alarm.apcPass"), ItemCassette.SoundType.PASS, 3422163, 50),
      RAZORTRAIN("Razortrain Horn", new ResourceLocation("hbm:alarm.razortrainHorn"), ItemCassette.SoundType.SOUND, 7819501, 250);

      private String title;
      private ResourceLocation location;
      private ItemCassette.SoundType type;
      private int color;
      private int volume;

      private TrackType(String name, ResourceLocation loc, ItemCassette.SoundType sound, int msa, int intensity) {
         this.title = name;
         this.location = loc;
         this.type = sound;
         this.color = msa;
         this.volume = intensity;
      }

      public String getTrackTitle() {
         return this.title;
      }

      public ResourceLocation getSoundLocation() {
         return this.location;
      }

      public ItemCassette.SoundType getType() {
         return this.type;
      }

      public int getColor() {
         return this.color;
      }

      public int getVolume() {
         return this.volume;
      }

      public static ItemCassette.TrackType getEnum(int i) {
         return i < values().length ? values()[i] : NULL;
      }
   }
}
