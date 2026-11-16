package com.hbm.packet;

import com.hbm.main.NetworkHandler;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.packet.toclient.BiomeSyncPacket;
import com.hbm.packet.toclient.BufPacket;
import com.hbm.packet.toclient.ContainerNBTCommsPacket;
import com.hbm.packet.toclient.ExplosionKnockbackPacket;
import com.hbm.packet.toclient.ExplosionVanillaNewTechnologyCompressedAffectedBlockPositionDataForClientEffectsAndParticleHandlingPacket;
import com.hbm.packet.toclient.ExtPropPacket;
import com.hbm.packet.toclient.HbmAnimationPacket;
import com.hbm.packet.toclient.HeldItemNBTPacket;
import com.hbm.packet.toclient.MuzzleFlashPacket;
import com.hbm.packet.toclient.ParticleBurstPacket;
import com.hbm.packet.toclient.PermaSyncPacket;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.packet.toclient.SerializableRecipePacket;
import com.hbm.packet.toclient.TEFFPacket;
import com.hbm.packet.toclient.TEMissileMultipartPacket;
import com.hbm.packet.toclient.TESirenPacket;
import com.hbm.packet.toclient.TEVaultPacket;
import com.hbm.packet.toserver.AnvilCraftPacket;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.packet.toserver.ItemBobmazonPacket;
import com.hbm.packet.toserver.ItemDesignatorPacket;
import com.hbm.packet.toserver.KeybindPacket;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.packet.toserver.NBTItemControlPacket;
import cpw.mods.fml.relauncher.Side;

public class PacketDispatcher {
   public static final NetworkHandler wrapper = new NetworkHandler("hbm");

   public static void registerPackets() {
      int i = 0;
      wrapper.registerMessage(TESirenPacket.Handler.class, TESirenPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(ItemDesignatorPacket.Handler.class, ItemDesignatorPacket.class, i++, Side.SERVER);
      wrapper.registerMessage(AuxButtonPacket.Handler.class, AuxButtonPacket.class, i++, Side.SERVER);
      wrapper.registerMessage(TEVaultPacket.Handler.class, TEVaultPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(ParticleBurstPacket.Handler.class, ParticleBurstPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(ExtPropPacket.Handler.class, ExtPropPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(TEFFPacket.Handler.class, TEFFPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(ItemBobmazonPacket.Handler.class, ItemBobmazonPacket.class, i++, Side.SERVER);
      wrapper.registerMessage(TEMissileMultipartPacket.Handler.class, TEMissileMultipartPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(AuxParticlePacketNT.Handler.class, AuxParticlePacketNT.class, i++, Side.CLIENT);
      wrapper.registerMessage(HbmAnimationPacket.Handler.class, HbmAnimationPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(PlayerInformPacket.Handler.class, PlayerInformPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(KeybindPacket.Handler.class, KeybindPacket.class, i++, Side.SERVER);
      wrapper.registerMessage(NBTControlPacket.Handler.class, NBTControlPacket.class, i++, Side.SERVER);
      wrapper.registerMessage(AnvilCraftPacket.Handler.class, AnvilCraftPacket.class, i++, Side.SERVER);
      wrapper.registerMessage(ExplosionKnockbackPacket.Handler.class, ExplosionKnockbackPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(
         ExplosionVanillaNewTechnologyCompressedAffectedBlockPositionDataForClientEffectsAndParticleHandlingPacket.Handler.class,
         ExplosionVanillaNewTechnologyCompressedAffectedBlockPositionDataForClientEffectsAndParticleHandlingPacket.class,
         i++,
         Side.CLIENT
      );
      wrapper.registerMessage(NBTItemControlPacket.Handler.class, NBTItemControlPacket.class, i++, Side.SERVER);
      wrapper.registerMessage(PermaSyncPacket.Handler.class, PermaSyncPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(BiomeSyncPacket.Handler.class, BiomeSyncPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(BufPacket.Handler.class, BufPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(SerializableRecipePacket.Handler.class, SerializableRecipePacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(HeldItemNBTPacket.Handler.class, HeldItemNBTPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(MuzzleFlashPacket.Handler.class, MuzzleFlashPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(ContainerNBTCommsPacket.Handler.class, ContainerNBTCommsPacket.class, i++, Side.CLIENT);
      wrapper.registerMessage(ContainerNBTCommsPacket.Handler.class, ContainerNBTCommsPacket.class, i++, Side.SERVER);
   }
}
