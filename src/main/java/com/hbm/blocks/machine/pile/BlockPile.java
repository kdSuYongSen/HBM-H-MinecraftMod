package com.hbm.blocks.machine.pile;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachinePWRController;
import com.hbm.render.block.ct.CT;
import com.hbm.render.block.ct.CTStitchReceiver;
import com.hbm.render.block.ct.IBlockCT;
import com.hbm.tileentity.machine.pile.TileEntityPileBaseMK2;
import com.hbm.tileentity.machine.pile.TileEntityPileCore;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPile extends BlockContainer implements IBlockCT, IToolable, ILookOverlay {
   public static final int META_DUMMY = 0;
   public static final int META_CORE = 1;
   public static final int META_CHANNEL = 2;
   public static final int META_FUEL_IN = 3;
   public static final int META_FUEL_OUT = 4;
   public static final int META_AIR_IN = 5;
   public static final int META_AIR_OUT = 6;
   public static final int META_CONTROL = 7;
   public static final int META_EDGE = 8;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver rec;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver recTop;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver recChanIn;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver recChanOut;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver recCon;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver recCore;
   @SideOnly(Side.CLIENT)
   protected IIcon iconTop;

   public BlockPile() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta == 1 ? new TileEntityPileCore() : new TileEntityPileBaseMK2());
   }

   public int getRenderType() {
      return CT.renderID;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.iconTop = reg.registerIcon("hbm:pile_block_top");
      this.rec = IBlockCT.primeReceiver(reg, this.blockIcon.getIconName(), this.blockIcon);
      this.recTop = IBlockCT.primeReceiver(reg, this.iconTop.getIconName(), this.iconTop);
      this.recChanIn = IBlockCT.primeReceiver(reg, "hbm:pile_block_input", this.blockIcon);
      this.recChanOut = IBlockCT.primeReceiver(reg, "hbm:pile_block_output", this.blockIcon);
      this.recCon = IBlockCT.primeReceiver(reg, "hbm:pile_block_control_top", this.iconTop);
      this.recCore = IBlockCT.primeReceiver(reg, "hbm:pile_block_core", this.iconTop);
   }

   @Override
   public IIcon[] getFragments(IBlockAccess world, int x, int y, int z, int side) {
      int meta = world.getBlockMetadata(x, y, z);
      if (side != 0 && side != 1) {
         if (meta == 3 || meta == 5) {
            return this.recChanIn.fragCache;
         } else if (meta == 4 || meta == 6) {
            return this.recChanOut.fragCache;
         } else {
            return meta == 1 ? this.recCore.fragCache : this.rec.fragCache;
         }
      } else {
         return meta == 7 ? this.recCon.fragCache : this.recTop.fragCache;
      }
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      if (!TileEntityPileCore.meltingDown) {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof TileEntityPileBaseMK2) {
            TileEntityPileBaseMK2 pile = (TileEntityPileBaseMK2)tile;
            world.removeTileEntity(x, y, z);
            if (pile.coreY >= 0) {
               world.setBlock(x, y, z, ModBlocks.pile_brick);
            }

            TileEntityPileCore core = pile.getCore();
            if (core != null && !core.isInvalid()) {
               core.destroy();
            }
         } else {
            world.removeTileEntity(x, y, z);
            world.setBlock(x, y, z, ModBlocks.pile_brick);
         }
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.HAND_DRILL) {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof TileEntityPileCore || world.getBlockMetadata(x, y, z) == 1) {
            MachinePWRController.sendError(world, x, y, z, "Cannot intersect core", player);
            return false;
         }

         if (tile instanceof TileEntityPileBaseMK2) {
            if (world.isRemote) {
               return true;
            }

            TileEntityPileCore core = ((TileEntityPileBaseMK2)tile).getCore();
            if (core != null) {
               ForgeDirection dir = ForgeDirection.getOrientation(side).getOpposite();
               return core.drillChannel(x, y, z, dir, player);
            }
         }

         MachinePWRController.sendError(world, x, y, z, "No core found", player);
      }

      return false;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      List<String> text = new ArrayList<>();
      if (meta == 3) {
         text.add("Fuel Loading Port");
      }

      if (meta == 4) {
         text.add("Fuel Ejection Port");
      }

      if (meta == 5) {
         text.add("Air Inlet");
      }

      if (meta == 6) {
         text.add("Air Outlet");
      }

      if (meta == 7) {
         text.add("Control Rod Channel");
      }

      if (meta == 1) {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof TileEntityPileCore) {
            TileEntityPileCore core = (TileEntityPileCore)tile;
            text.add("Max Temp: " + (int)Math.round(core.highestHeat) + " / " + 800 + "\u00b0C");
         }
      }

      if (!text.isEmpty()) {
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }
}
