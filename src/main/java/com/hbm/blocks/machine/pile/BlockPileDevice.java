package com.hbm.blocks.machine.pile;

import api.hbm.block.IToolable;
import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.machine.pile.TileEntityPileControl;
import com.hbm.tileentity.machine.pile.TileEntityPileLoader;
import com.hbm.tileentity.machine.pile.TileEntityPileVent;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPileDevice extends BlockContainer implements IBlockMulti, ILookOverlay, ITooltipProvider, IToolable {
   public static final int ITEM_META_LOADER = 0;
   public static final int ITEM_META_VENT = 1;
   public static final int ITEM_META_CONTROL = 2;
   public static final int BLOCK_META_LOADER = 0;
   public static final int BLOCK_META_VENT = 4;
   public static final int BLOCK_META_CONTROL = 8;

   public BlockPileDevice() {
      super(Material.iron);
   }

   @Override
   public int getSubCount() {
      return 3;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < this.getSubCount(); i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      meta -= meta % 4;
      if (meta == 0) {
         return new TileEntityPileLoader();
      } else if (meta == 4) {
         return new TileEntityPileVent();
      } else {
         return meta == 8 ? new TileEntityPileControl() : null;
      }
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float fx, float fy, float fz, int meta) {
      int metaOffset = itemMetaToBlockMeta(meta);
      side = MathHelper.clamp_int(side - 2, 0, 3);
      return metaOffset + side;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.isSneaking()) {
         return false;
      } else {
         int meta = world.getBlockMetadata(x, y, z);
         meta -= meta % 4;
         if (meta == 0) {
            if (world.isRemote) {
               return true;
            } else {
               TileEntityPileLoader tile = (TileEntityPileLoader)world.getTileEntity(x, y, z);
               if (tile.level <= 0.0 && !tile.loading) {
                  if (player.getHeldItem() != null && tile.stack == null && TileEntityPileLoader.isItemLoadable(player.getHeldItem())) {
                     tile.stack = player.getHeldItem().copy();
                     tile.stack.stackSize = 1;
                     player.getHeldItem().stackSize--;
                     world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
                     return true;
                  }

                  tile.loading = true;
               }

               return true;
            }
         } else {
            return false;
         }
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      if (world.getBlockMetadata(x, y, z) == 8) {
         int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
         if (i == 0) {
            world.setBlockMetadataWithNotify(x, y, z, 8, 2);
         }

         if (i == 1) {
            world.setBlockMetadataWithNotify(x, y, z, 11, 2);
         }

         if (i == 2) {
            world.setBlockMetadataWithNotify(x, y, z, 9, 2);
         }

         if (i == 3) {
            world.setBlockMetadataWithNotify(x, y, z, 10, 2);
         }
      }
   }

   public static int itemMetaToBlockMeta(int meta) {
      if (meta >= 2) {
         return 8;
      } else {
         return meta == 1 ? 4 : 0;
      }
   }

   public int damageDropped(int meta) {
      if (meta >= 8) {
         return 2;
      } else {
         return meta >= 4 ? 1 : 0;
      }
   }

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      int meta = world.getBlockMetadata(x, y, z);
      if (meta >= 8) {
         return side.ordinal() == meta % 4 + 2;
      } else if (meta >= 4) {
         return false;
      } else {
         return meta >= 0 ? side.ordinal() == meta % 4 + 2 : false;
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, this.getUnlocalizedName(stack) + ".desc", player, list, ext);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      List<String> text = new ArrayList<>();
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityPileLoader) {
         TileEntityPileLoader device = (TileEntityPileLoader)tile;
         text.add("Temp: " + (int)Math.round(device.channelTemp) + " / " + 800 + "\u00b0C");
         if (device.syncStack != null) {
            text.add("Loading: " + device.syncStack.getDisplayName());
         }

         if (device.channelStack != null) {
            text.add("Last rod: " + device.channelStack.getDisplayName());
            if (device.channelDepletion > 0.0) {
               text.add("Depletion: " + (int)Math.round(device.channelDepletion) + "%");
            }
         }
      }

      if (tile instanceof TileEntityPileControl) {
         TileEntityPileControl devicex = (TileEntityPileControl)tile;
         text.add("Extraction level: " + (int)(devicex.level * 100.0) + "%");
      }

      if (!text.isEmpty()) {
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedNameFromItemMeta(this.damageDropped(meta)) + ".name"), 16776960, 4210688, text);
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      return this.getUnlocalizedNameFromItemMeta(stack.getItemDamage());
   }

   public String getUnlocalizedNameFromItemMeta(int meta) {
      meta = Math.abs(meta % 3);
      if (meta == 0) {
         return this.getUnlocalizedName() + ".loader";
      } else if (meta == 1) {
         return this.getUnlocalizedName() + ".vent";
      } else {
         return meta == 2 ? this.getUnlocalizedName() + ".control" : this.getUnlocalizedName();
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      int meta = world.getBlockMetadata(x, y, z);
      if (meta >= 8) {
         y--;
         side = 1;
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(meta % 4 + 2);
         x -= dir.offsetX;
         z -= dir.offsetZ;
         side = dir.ordinal();
      }

      Block b = world.getBlock(x, y, z);
      return b == ModBlocks.pile_block ? ((BlockPile)b).onScrew(world, player, x, y, z, side, fX, fY, fZ, tool) : false;
   }
}
