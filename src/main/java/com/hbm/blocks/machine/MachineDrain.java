package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.TileEntityMachineDrain;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class MachineDrain extends BlockDummyable implements ILookOverlay {
   public MachineDrain(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 12 ? new TileEntityMachineDrain() : null;
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 2, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote || player.isSneaking()) {
         return true;
      } else if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityMachineDrain)) {
               return false;
            } else {
               TileEntityMachineDrain drain = (TileEntityMachineDrain)te;
               FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, pos[0], pos[1], pos[2], player.getHeldItem());
               drain.tank.setTankType(type);
               drain.markDirty();
               player.addChatComponentMessage(
                  new ChatComponentText("Changed type to ")
                     .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                     .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                     .appendSibling(new ChatComponentText("!"))
               );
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
         if (te instanceof TileEntityMachineDrain) {
            TileEntityMachineDrain drain = (TileEntityMachineDrain)te;
            List<String> text = new ArrayList<>();
            text.add(
               EnumChatFormatting.GREEN
                  + "-> "
                  + EnumChatFormatting.RESET
                  + drain.tank.getTankType().getLocalizedName()
                  + ": "
                  + drain.tank.getFill()
                  + "/"
                  + drain.tank.getMaxFill()
                  + "mB"
            );
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }
}
