package com.hbm.blocks.network;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.gui.GUIScreenRadioTorchController;
import com.hbm.tileentity.network.TileEntityRadioTorchController;
import com.hbm.util.Compat;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class RadioTorchController extends RadioTorchBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityRadioTorchController();
   }

   @Override
   public boolean canBlockStay(World world, int x, int y, int z, ForgeDirection dir, Block b) {
      TileEntity tile = Compat.getTileStandard(world, x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ);
      return tile instanceof IRORInteractive;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityRadioTorchController) {
         TileEntityRadioTorchController radio = (TileEntityRadioTorchController)te;
         List<String> text = new ArrayList<>();
         text.add(EnumChatFormatting.AQUA + "Freq: " + radio.channel);
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      return te instanceof TileEntityRadioTorchController ? new GUIScreenRadioTorchController((TileEntityRadioTorchController)te) : null;
   }
}
