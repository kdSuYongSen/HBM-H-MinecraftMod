package com.hbm.blocks.network;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.gui.GUIScreenRadioTorchReader;
import com.hbm.tileentity.network.TileEntityRadioTorchReader;
import com.hbm.util.Compat;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class RadioTorchReader extends RadioTorchBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityRadioTorchReader();
   }

   @Override
   public boolean canBlockStay(World world, int x, int y, int z, ForgeDirection dir, Block b) {
      TileEntity tile = Compat.getTileStandard(world, x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ);
      return tile instanceof IRORValueProvider;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityRadioTorchReader) {
         TileEntityRadioTorchReader radio = (TileEntityRadioTorchReader)te;
         List<String> text = new ArrayList<>();

         for (int i = 0; i < 8; i++) {
            if (radio.channels[i] != null && !radio.channels[i].isEmpty() && radio.names[i] != null && !radio.names[i].isEmpty()) {
               text.add(EnumChatFormatting.AQUA + radio.channels[i] + ": " + radio.names[i]);
            }
         }

         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      return te instanceof TileEntityRadioTorchReader ? new GUIScreenRadioTorchReader((TileEntityRadioTorchReader)te) : null;
   }
}
