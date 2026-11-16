package com.hbm.items.special;

import com.hbm.inventory.container.ContainerBook;
import com.hbm.inventory.gui.GUIBook;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemBook extends Item implements IGUIProvider {
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add("Edition 4, gold lined pages");
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
      }

      return stack;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerBook(player.inventory);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIBook(player.inventory);
   }
}
