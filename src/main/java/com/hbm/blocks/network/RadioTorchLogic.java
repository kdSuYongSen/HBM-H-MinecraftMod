package com.hbm.blocks.network;

import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.gui.GUIScreenRadioTorchLogic;
import com.hbm.tileentity.network.TileEntityRadioTorchLogic;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class RadioTorchLogic extends RadioTorchRWBase {
   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm:rtty_logic_off");
      this.iconOn = iconRegister.registerIcon("hbm:rtty_logic_on");
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      TileEntityRadioTorchLogic tile = new TileEntityRadioTorchLogic();
      tile.lastUpdate = world.getTotalWorldTime();
      return tile;
   }

   public boolean canProvidePower() {
      return true;
   }

   public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity tile = world.getTileEntity(x, y, z);
      return tile instanceof TileEntityRadioTorchLogic ? ((TileEntityRadioTorchLogic)tile).lastState : 0;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityRadioTorchLogic) {
         TileEntityRadioTorchLogic radio = (TileEntityRadioTorchLogic)te;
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
      return te instanceof TileEntityRadioTorchLogic ? new GUIScreenRadioTorchLogic((TileEntityRadioTorchLogic)te) : null;
   }
}
