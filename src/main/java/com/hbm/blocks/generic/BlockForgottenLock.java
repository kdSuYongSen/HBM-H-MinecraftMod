package com.hbm.blocks.generic;

import com.hbm.blocks.BlockMulti;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockForgottenLock extends BlockMulti {
   private IIcon iconTop;
   private IIcon iconAlt;
   private IIcon iconAltTop;
   private IIcon iconStone;
   private IIcon iconStoneTop;
   public static final int META_DEFAULT = 0;
   public static final int META_BW = 1;
   public static final int META_NULLSTONE = 2;
   public static final int META_THE_BLOCK_THAT_FUCKING_KILLS_YOU = 3;

   public BlockForgottenLock() {
      super(Material.rock);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.iconTop = reg.registerIcon("hbm:brick_forgotten_top");
      this.iconAlt = reg.registerIcon("hbm:brick_forgotten_bw_lock");
      this.iconStone = reg.registerIcon("hbm:playground/nullstone_demo_2_wip");
      this.iconStoneTop = reg.registerIcon("hbm:playground/nullstone_demo_1_wip");
      this.iconAltTop = reg.registerIcon("hbm:brick_forgotten_bw_top");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      if (meta == 1) {
         return side != 0 && side != 1 ? this.iconAlt : this.iconAltTop;
      } else if (meta == 2) {
         return side != 0 && side != 1 ? this.iconStone : this.iconStoneTop;
      } else {
         return side != 0 && side != 1 ? this.blockIcon : this.iconTop;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.getHeldItem() != null) {
         boolean cracked = player.getHeldItem().getItem() == ModItems.key_red_cracked;
         if ((player.getHeldItem().getItem() == ModItems.key_red || cracked) && side != 0 && side != 1) {
            if (cracked) {
               player.getHeldItem().stackSize--;
            }

            if (world.isRemote) {
               return true;
            }

            int meta = world.getBlockMetadata(x, y, z);
            ForgeDirection dir = ForgeDirection.getOrientation(side);
            generate(world, x, y, z, meta, dir);
            world.playSoundAtEntity(player, "hbm:block.lockOpen", 1.0F, 1.0F);
            return true;
         }
      }

      return false;
   }

   public static void generate(World world, int x, int y, int z, int meta, ForgeDirection dir) {
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      int len = 15;

      for (int w = -2; w <= 2; w++) {
         for (int h = -2; h <= 2; h++) {
            for (int d = 0; d < len; d++) {
               Block b = w != -2 && w != 2 && h != -2 && h != 2 && d != len - 1 ? Blocks.air : ModBlocks.brick_forgotten;
               world.setBlock(x - dir.offsetX * d + rot.offsetX * w, y + h, z - dir.offsetZ * d + rot.offsetZ * w, b);
            }
         }
      }
   }

   @Override
   public int getSubCount() {
      return 3;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < this.getSubCount(); i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
