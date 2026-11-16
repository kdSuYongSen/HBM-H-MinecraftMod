package com.hbm.blocks.generic;

import com.hbm.blocks.BlockMulti;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockForgottenBrick extends BlockMulti {
   private IIcon iconTop;
   private IIcon iconAlt;
   private IIcon iconAltTop;
   private IIcon iconStone;
   private IIcon iconHole;
   private IIcon iconEmpty;
   private IIcon iconPlanks;
   private IIcon iconBricks;
   public static final int META_DEFAULT = 0;
   public static final int META_BW = 1;
   public static final int META_NULLSTONE = 2;
   public static final int META_HOLE = 3;
   public static final int META_HOLE_EMPTY = 4;
   public static final int META_NULLROOM_WOOD = 5;
   public static final int META_NULLROOM_STONE = 6;

   public BlockForgottenBrick() {
      super(Material.rock);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.iconTop = reg.registerIcon("hbm:brick_forgotten_top");
      this.iconAlt = reg.registerIcon("hbm:brick_forgotten_bw");
      this.iconAltTop = reg.registerIcon("hbm:brick_forgotten_bw_top");
      this.iconStone = reg.registerIcon("hbm:playground/nullstone_demo_1_wip");
      this.iconHole = reg.registerIcon("hbm:brick_forgotten_hole");
      this.iconEmpty = reg.registerIcon("hbm:brick_forgotten_hole_empty");
      this.iconPlanks = reg.registerIcon("hbm:nr_planks");
      this.iconBricks = reg.registerIcon("hbm:nr_stone");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      if (meta == 1) {
         return side != 0 && side != 1 ? this.iconAlt : this.iconAltTop;
      } else if (meta == 2) {
         return this.iconStone;
      } else if (meta == 3) {
         return side != 0 && side != 1 ? this.iconHole : this.iconTop;
      } else if (meta == 4) {
         return side != 0 && side != 1 ? this.iconEmpty : this.iconTop;
      } else if (meta == 5) {
         return this.iconPlanks;
      } else if (meta == 6) {
         return this.iconBricks;
      } else {
         return side != 0 && side != 1 ? this.blockIcon : this.iconTop;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      int meta = world.getBlockMetadata(x, y, z);
      if (meta == 3) {
         if (player.getHeldItem() == null) {
            player.inventory.mainInventory[player.inventory.currentItem] = new ItemStack(ModItems.coal_eternal);
            world.setBlockMetadataWithNotify(x, y, z, 4, 3);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public int getSubCount() {
      return 7;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < this.getSubCount(); i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
