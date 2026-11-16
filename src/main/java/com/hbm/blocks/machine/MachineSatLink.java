package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.items.ISatChip;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineSatLink;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineSatLink extends BlockDummyable implements ILookOverlay {
   public MachineSatLink() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineSatLink();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{6, 0, 1, 0, 1, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, 0, 0, ForgeDirection.EAST.ordinal()},
            {1, 0, -1, ForgeDirection.EAST.ordinal()},
            {0, 0, 0, ForgeDirection.WEST.ordinal()},
            {0, 0, -1, ForgeDirection.WEST.ordinal()},
            {0, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {1, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {1, 0, -1, ForgeDirection.NORTH.ordinal()},
            {0, 0, -1, ForgeDirection.NORTH.ordinal()}
         },
         dir
      );
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote || player.isSneaking()) {
         return true;
      } else if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ISatChip) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityMachineSatLink)) {
               return false;
            } else {
               TileEntityMachineSatLink link = (TileEntityMachineSatLink)te;
               link.freq = ISatChip.getFreqS(player.getHeldItem());
               player.addChatComponentMessage(
                  new ChatComponentText("Set frequency to " + link.freq).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
               );
               world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityMachineSatLink) {
            TileEntityMachineSatLink link = (TileEntityMachineSatLink)te;
            List<String> text = new ArrayList<>();
            text.add(I18nUtil.resolveKey("tile.machine_satlink.freq") + ": " + link.freq);
            text.add(
               I18nUtil.resolveKey("tile.machine_satlink.connected")
                  + ": "
                  + (
                     link.connected
                        ? EnumChatFormatting.GREEN + I18nUtil.resolveKey("tile.machine_satlink.yes")
                        : EnumChatFormatting.RED + I18nUtil.resolveKey("tile.machine_satlink.no")
                  )
            );

            for (IChatComponent comp : link.info) {
               if (comp != null) {
                  text.add(comp.getFormattedText());
               }
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }
}
