package com.hbm.packet;

import com.hbm.handler.ImpactWorldHandler;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.potion.HbmPotion;
import com.hbm.saveddata.TomSaveData;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

public class PermaSyncHandler {
   public static HashSet<Integer> boykissers = new HashSet<>();
   public static float[] pollution = new float[PollutionHandler.PollutionType.values().length];

   public static void writePacket(ByteBuf buf, World world, EntityPlayerMP player) {
      TomSaveData data = TomSaveData.forWorld(world);
      buf.writeFloat(data.fire);
      buf.writeFloat(data.dust);
      buf.writeBoolean(data.impact);
      List<Integer> ids = new ArrayList<>();

      for (Object o : world.playerEntities) {
         EntityPlayer p = (EntityPlayer)o;
         if (p.isPotionActive(HbmPotion.death.id)) {
            ids.add(p.getEntityId());
         }
      }

      buf.writeShort((short)ids.size());

      for (Integer i : ids) {
         buf.writeInt(i);
      }

      PollutionHandler.PollutionData pollution = PollutionHandler.getPollutionData(
         world, (int)Math.floor(player.posX), (int)Math.floor(player.posY), (int)Math.floor(player.posZ)
      );
      if (pollution == null) {
         pollution = new PollutionHandler.PollutionData();
      }

      for (int i = 0; i < PollutionHandler.PollutionType.values().length; i++) {
         buf.writeFloat(pollution.pollution[i]);
      }
   }

   public static void readPacket(ByteBuf buf, World world, EntityPlayer player) {
      ImpactWorldHandler.lastSyncWorld = player.worldObj;
      ImpactWorldHandler.fire = buf.readFloat();
      ImpactWorldHandler.dust = buf.readFloat();
      ImpactWorldHandler.impact = buf.readBoolean();
      boykissers.clear();
      int ids = buf.readShort();

      for (int i = 0; i < ids; i++) {
         boykissers.add(buf.readInt());
      }

      for (int i = 0; i < PollutionHandler.PollutionType.values().length; i++) {
         pollution[i] = buf.readFloat();
      }
   }
}
