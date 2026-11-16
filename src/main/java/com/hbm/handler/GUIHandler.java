package com.hbm.handler;

import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class GUIHandler implements IGuiHandler {
   public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
      IGUIProvider provider = this.getGUIProvider(player, world, x, y, z);
      return provider != null ? provider.provideContainer(ID, player, world, x, y, z) : null;
   }

   public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
      IGUIProvider provider = this.getGUIProvider(player, world, x, y, z);
      return provider != null ? provider.provideGUI(ID, player, world, x, y, z) : null;
   }

   public IGUIProvider getGUIProvider(EntityPlayer player, World world, int x, int y, int z) {
      TileEntity tileEntity = world.getTileEntity(x, y, z);
      if (tileEntity instanceof IGUIProvider) {
         return (IGUIProvider)tileEntity;
      } else {
         Block block = world.getBlock(x, y, z);
         if (block instanceof IGUIProvider) {
            return (IGUIProvider)block;
         } else {
            ItemStack item = player.getHeldItem();
            if (item != null && item.getItem() instanceof IGUIProvider) {
               return (IGUIProvider)item.getItem();
            } else {
               Entity entity = player.worldObj.getEntityByID(x);
               return entity != null && entity instanceof IGUIProvider ? (IGUIProvider)entity : null;
            }
         }
      }
   }
}
