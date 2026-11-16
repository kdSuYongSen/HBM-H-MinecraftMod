package com.hbm.blocks.machine.pile;

import api.hbm.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.pile.TileEntityPileNeutronDetector;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public class BlockGraphiteNeutronDetector extends BlockGraphiteDrilledTE {
   @SideOnly(Side.CLIENT)
   protected IIcon outIcon;
   @SideOnly(Side.CLIENT)
   protected IIcon outIconAluminum;

   public TileEntity createNewTileEntity(World world, int p_149915_2_) {
      return new TileEntityPileNeutronDetector();
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.blockIconAluminum = iconRegister.registerIcon("hbm:block_graphite_detector_aluminum");
      this.outIconAluminum = iconRegister.registerIcon("hbm:block_graphite_detector_out_aluminum");
      this.outIcon = iconRegister.registerIcon("hbm:block_graphite_detector_out");
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int metadata) {
      int cfg = metadata & 3;
      if (side != cfg * 2 && side != cfg * 2 + 1) {
         return this.sideIcon;
      } else if ((metadata & 4) == 4) {
         return (metadata & 8) > 0 ? this.outIconAluminum : this.blockIconAluminum;
      } else {
         return (metadata & 8) > 0 ? this.outIcon : this.blockIcon;
      }
   }

   public void triggerRods(World world, int x, int y, int z) {
      int oldMeta = world.getBlockMetadata(x, y, z);
      int newMeta = oldMeta ^ 8;
      int pureMeta = oldMeta & 3;
      world.setBlockMetadataWithNotify(x, y, z, newMeta, 3);
      world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:item.techBleep", 0.02F, 1.0F);
      ForgeDirection dir = ForgeDirection.getOrientation(pureMeta * 2);
      if (dir != ForgeDirection.UNKNOWN) {
         for (int i = -1; i <= 1; i++) {
            int ix = x + dir.offsetX * i;
            int iy = y + dir.offsetY * i;

            for (int iz = z + dir.offsetZ * i;
               world.getBlock(ix, iy, iz) == ModBlocks.block_graphite_rod && world.getBlockMetadata(ix, iy, iz) == oldMeta;
               iz += dir.offsetZ * i
            ) {
               world.setBlockMetadataWithNotify(ix, iy, iz, newMeta, 3);
               ix += dir.offsetX * i;
               iy += dir.offsetY * i;
            }
         }
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (!world.isRemote) {
         if (tool == IToolable.ToolType.SCREWDRIVER) {
            int meta = world.getBlockMetadata(x, y, z);
            int cfg = meta & 3;
            if (!player.isSneaking()) {
               if (side == cfg * 2 || side == cfg * 2 + 1) {
                  world.setBlock(x, y, z, ModBlocks.block_graphite_drilled, meta & 7, 3);
                  ejectItem(world, x, y, z, ForgeDirection.getOrientation(side), new ItemStack(this.getInsertedItem()));
               }
            } else {
               TileEntityPileNeutronDetector pile = (TileEntityPileNeutronDetector)world.getTileEntity(x, y, z);
               player.addChatComponentMessage(
                  new ChatComponentText("CP1 FUEL ASSEMBLY " + x + " " + y + " " + z).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD))
               );
               player.addChatComponentMessage(
                  new ChatComponentText("FLUX: " + pile.lastNeutrons + "/" + pile.maxNeutrons)
                     .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
               );
            }
         }

         if (tool == IToolable.ToolType.DEFUSER) {
            TileEntityPileNeutronDetector pile = (TileEntityPileNeutronDetector)world.getTileEntity(x, y, z);
            if (player.isSneaking()) {
               if (pile.maxNeutrons > 1) {
                  pile.maxNeutrons--;
               }
            } else {
               pile.maxNeutrons++;
            }
         }
      }

      return true;
   }

   @Override
   protected Item getInsertedItem() {
      return ModItems.pile_rod_detector;
   }
}
