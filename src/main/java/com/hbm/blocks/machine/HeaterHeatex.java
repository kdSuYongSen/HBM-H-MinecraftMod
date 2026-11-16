package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityHeaterHeatex;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class HeaterHeatex extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public HeaterHeatex() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityHeaterHeatex();
      } else {
         return this.hasExtra(meta) ? new TileEntityProxyCombo().fluid() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 1, 1, 1, 1};
   }

   @Override
   public int getOffset() {
      return 1;
   }

   @Override
   public double[][] getAABBExtras() {
      return new double[][]{{1.0, 1.0, 0.5, -0.3, 0.4, -0.4, 1.0}};
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, 0, 1, ForgeDirection.SOUTH.ordinal()},
            {-1, 0, 1, ForgeDirection.SOUTH.ordinal()},
            {1, 0, -1, ForgeDirection.NORTH.ordinal()},
            {-1, 0, -1, ForgeDirection.NORTH.ordinal()}
         },
         dir
      );
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            if (player.isSneaking()) {
               TileEntityHeaterHeatex trialEntity = (TileEntityHeaterHeatex)world.getTileEntity(pos[0], pos[1], pos[2]);
               if (trialEntity != null && player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
                  FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, pos[0], pos[1], pos[2], player.getHeldItem());
                  trialEntity.tanks[0].setTankType(type);
                  trialEntity.markDirty();
                  player.addChatComponentMessage(
                     new ChatComponentText("Changed type to ")
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                        .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                        .appendSibling(new ChatComponentText("!"))
                  );
                  return true;
               }
            } else {
               FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, pos[0], pos[1], pos[2]);
            }

            return true;
         }
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityHeaterHeatex) {
            TileEntityHeaterHeatex heater = (TileEntityHeaterHeatex)te;
            List<String> text = new ArrayList<>();
            text.add(String.format(Locale.US, "%,d", heater.heatEnergy) + " TU");
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
