package com.hbm.blocks.machine.pile;

import api.hbm.block.IToolable;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public class BlockGraphiteRod extends BlockGraphiteDrilledBase implements IToolable {
   @SideOnly(Side.CLIENT)
   protected IIcon outIcon;
   @SideOnly(Side.CLIENT)
   protected IIcon outIconAluminum;

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.blockIconAluminum = iconRegister.registerIcon("hbm:block_graphite_rod_in_aluminum");
      this.outIconAluminum = iconRegister.registerIcon("hbm:block_graphite_rod_out_aluminum");
      this.outIcon = iconRegister.registerIcon("hbm:block_graphite_rod_out");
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

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.isSneaking()) {
         return false;
      } else {
         int oldMeta = world.getBlockMetadata(x, y, z);
         int newMeta = oldMeta ^ 8;
         int pureMeta = oldMeta & 3;
         if (side != pureMeta * 2 && side != pureMeta * 2 + 1) {
            return false;
         } else if (world.isRemote) {
            return true;
         } else {
            world.setBlockMetadataWithNotify(x, y, z, newMeta, 3);
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.click", 0.3F, pureMeta == (oldMeta & 11) ? 0.75F : 0.65F);
            ForgeDirection dir = ForgeDirection.getOrientation(side);
            if (dir == ForgeDirection.UNKNOWN) {
               return true;
            } else {
               for (int i = -1; i <= 1; i++) {
                  int ix = x + dir.offsetX * i;
                  int iy = y + dir.offsetY * i;

                  for (int iz = z + dir.offsetZ * i; world.getBlock(ix, iy, iz) == this && world.getBlockMetadata(ix, iy, iz) == oldMeta; iz += dir.offsetZ * i) {
                     world.setBlockMetadataWithNotify(ix, iy, iz, newMeta, 3);
                     ix += dir.offsetX * i;
                     iy += dir.offsetY * i;
                  }
               }

               return true;
            }
         }
      }
   }

   @Override
   protected Item getInsertedItem() {
      return ModItems.pile_rod_boron;
   }
}
