package com.hbm.packet.toclient;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.render.item.weapon.sedna.ItemRenderWeaponBase;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class MuzzleFlashPacket implements IMessage {
   private int entityID;

   public MuzzleFlashPacket() {
   }

   public MuzzleFlashPacket(EntityLivingBase entity) {
      this.entityID = entity.getEntityId();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.entityID);
   }

   public void fromBytes(ByteBuf buf) {
      this.entityID = buf.readInt();
   }

   public static class Handler implements IMessageHandler<MuzzleFlashPacket, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(MuzzleFlashPacket m, MessageContext ctx) {
         EntityLivingBase entity = (EntityLivingBase)Minecraft.getMinecraft().theWorld.getEntityByID(m.entityID);
         if (entity != null && entity != Minecraft.getMinecraft().thePlayer) {
            ItemStack stack = entity.getHeldItem();
            if (stack == null) {
               return null;
            } else {
               if (stack.getItem() instanceof ItemGunBaseNT) {
                  ItemRenderWeaponBase.flashMap.put(entity, System.currentTimeMillis());
               }

               return null;
            }
         } else {
            return null;
         }
      }
   }
}
