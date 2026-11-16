package com.hbm.items.tool;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.inventory.gui.GUIScreenPager;
import com.hbm.items.IItemControlReceiver;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.network.RTTYSystem;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemRTTYPager extends Item implements IItemControlReceiver, IGUIProvider {
   public static final String KEY_CHANNEL = "chan";

   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
      if (stack.hasTagCompound() && stack.stackTagCompound.hasKey("chan")) {
         if (entity instanceof EntityPlayerMP && !world.isRemote) {
            String channelFreq = stack.stackTagCompound.getString("chan");
            RTTYSystem.RTTYChannel chan = RTTYSystem.listen(world, channelFreq);
            if (chan != null && chan.timeStamp >= world.getTotalWorldTime() - 1L) {
               int alive = entity.ticksExisted % 1000;
               String message = EnumChatFormatting.GOLD + "[ " + channelFreq + " (" + alive + ") ] " + EnumChatFormatting.YELLOW + chan.signal;
               if ("selfdestruct".equals(chan.signal + "")) {
                  ExplosionVNT vnt = new ExplosionVNT(world, entity.posX, entity.posY + entity.height / 2.0F, entity.posZ, 5.0F, null);
                  vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 50.0F).setupPiercing(5.0F, 0.5F));
                  vnt.setPlayerProcessor(new PlayerProcessorStandard());
                  vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
                  vnt.explode();
                  stack.stackSize--;
                  return;
               }

               PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(message, 1000 + slot, 5000), (EntityPlayerMP)entity);
            }
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (world.isRemote) {
         player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
      }

      return stack;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (stack.hasTagCompound() && stack.stackTagCompound.hasKey("chan") && !stack.stackTagCompound.getString("chan").isEmpty()) {
         list.add(EnumChatFormatting.YELLOW + "Channel: " + stack.stackTagCompound.getString("chan"));
      } else {
         list.add(EnumChatFormatting.RED + "No channel set!");
      }
   }

   @Override
   public void receiveControl(EntityPlayer player, ItemStack stack, NBTTagCompound data) {
      if (data.hasKey("chan")) {
         if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
         }

         stack.stackTagCompound.setString("chan", data.getString("chan"));
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenPager(player.getHeldItem());
   }
}
