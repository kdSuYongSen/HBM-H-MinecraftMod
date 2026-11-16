package com.hbm.blocks.network;

import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.gui.GUIScreenRadioTorch;
import com.hbm.tileentity.network.TileEntityRadioTorchBase;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public abstract class RadioTorchRWBase extends RadioTorchBase {
   @SideOnly(Side.CLIENT)
   protected IIcon iconOn;

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 0 ? this.blockIcon : this.iconOn;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityRadioTorchBase) {
         TileEntityRadioTorchBase radio = (TileEntityRadioTorchBase)te;
         List<String> text = new ArrayList<>();
         if (radio.channel != null && !radio.channel.isEmpty()) {
            text.add(EnumChatFormatting.AQUA + "Freq: " + radio.channel);
         }

         text.add(EnumChatFormatting.RED + "Signal: " + radio.lastState);
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      return te instanceof TileEntityRadioTorchBase ? new GUIScreenRadioTorch((TileEntityRadioTorchBase)te) : null;
   }
}
