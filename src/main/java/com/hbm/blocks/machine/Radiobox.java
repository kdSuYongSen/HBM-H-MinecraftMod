package com.hbm.blocks.machine;

import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityRadiobox;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class Radiobox extends BlockContainer {
   public Radiobox(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int i) {
      return new TileEntityRadiobox();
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

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (i == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }

      if (i == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (i == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (i == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         TileEntityRadiobox box = (TileEntityRadiobox)world.getTileEntity(x, y, z);
         if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.battery_spark && !box.infinite) {
            player.getHeldItem().stackSize--;
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:item.upgradePlug", 1.5F, 1.0F);
            box.infinite = true;
            box.markDirty();
            return true;
         } else {
            int meta = world.getBlockMetadata(x, y, z);
            if (meta <= 5) {
               world.setBlockMetadataWithNotify(x, y, z, meta + 4, 2);
               world.playSoundEffect(x, y, z, "hbm:block.reactorStart", 1.0F, 1.0F);
            } else {
               world.setBlockMetadataWithNotify(x, y, z, meta - 4, 2);
               world.playSoundEffect(x, y, z, "hbm:block.reactorStart", 1.0F, 0.85F);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public void setBlockBoundsBasedOnState(IBlockAccess p_149719_1_, int p_149719_2_, int p_149719_3_, int p_149719_4_) {
      int te = p_149719_1_.getBlockMetadata(p_149719_2_, p_149719_3_, p_149719_4_);
      float f = 0.0625F;
      this.setBlockBounds(0.0F, 0.0F, 2.0F * f, 1.0F, 1.0F, 14.0F * f);
      switch (te) {
         case 2:
         case 6:
            this.setBlockBounds(4.0F * f, 1.0F * f, 11.0F * f, 12.0F * f, 15.0F * f, 16.0F * f);
            break;
         case 3:
         case 7:
            this.setBlockBounds(4.0F * f, 1.0F * f, 0.0F * f, 12.0F * f, 15.0F * f, 5.0F * f);
            break;
         case 4:
         case 8:
            this.setBlockBounds(11.0F * f, 1.0F * f, 4.0F * f, 16.0F * f, 15.0F * f, 12.0F * f);
            break;
         case 5:
         case 9:
            this.setBlockBounds(0.0F * f, 1.0F * f, 4.0F * f, 5.0F * f, 15.0F * f, 12.0F * f);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      int te = world.getBlockMetadata(x, y, z);
      float f = 0.0625F;
      this.setBlockBounds(0.0F, 0.0F, 2.0F * f, 1.0F, 1.0F, 14.0F * f);
      switch (te) {
         case 2:
         case 6:
            this.setBlockBounds(4.0F * f, 1.0F * f, 11.0F * f, 12.0F * f, 15.0F * f, 16.0F * f);
            break;
         case 3:
         case 7:
            this.setBlockBounds(4.0F * f, 1.0F * f, 0.0F * f, 12.0F * f, 15.0F * f, 5.0F * f);
            break;
         case 4:
         case 8:
            this.setBlockBounds(11.0F * f, 1.0F * f, 4.0F * f, 16.0F * f, 15.0F * f, 12.0F * f);
            break;
         case 5:
         case 9:
            this.setBlockBounds(0.0F * f, 1.0F * f, 4.0F * f, 5.0F * f, 15.0F * f, 12.0F * f);
      }

      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public void breakBlock(World world, int x, int y, int z, Block b, int m) {
      TileEntityRadiobox box = (TileEntityRadiobox)world.getTileEntity(x, y, z);
      if (box.infinite) {
         world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, new ItemStack(ModItems.battery_spark)));
      }

      super.breakBlock(world, x, y, z, b, m);
   }
}
