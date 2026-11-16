package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.itempool.ItemPool;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemModDoor;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.logging.log4j.Level;

public class BlockRedBrickKeyhole extends Block {
   protected IIcon iconFront;
   protected IIcon iconTop;

   public BlockRedBrickKeyhole(Material material) {
      super(material);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.iconFront = iconRegister.registerIcon("hbm:stone_keyhole_meta");
      this.iconTop = iconRegister.registerIcon("hbm:brick_red_top");
      this.blockIcon = iconRegister.registerIcon("hbm:brick_base");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return side == meta ? (side != 0 && side != 1 ? this.iconFront : this.iconTop) : this.blockIcon;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      return new ItemStack(ModBlocks.brick_red);
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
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

            ForgeDirection dir = ForgeDirection.getOrientation(side);
            generateRoom(world, x - dir.offsetX * 4, y - 2, z - dir.offsetZ * 4, dir);
            int b = 0;
            if (side == 2) {
               b = 1;
            }

            if (side == 5) {
               b = 2;
            }

            if (side == 3) {
               b = 3;
            }

            if (side == 4) {
               b = 0;
            }

            ItemModDoor.placeDoorBlock(world, x, y - 1, z, b, ModBlocks.door_red);
            world.playSoundAtEntity(player, "hbm:block.lockOpen", 1.0F, 1.0F);
            player.triggerAchievement(MainRegistry.achRedRoom);
            if (GeneralConfig.enableExtendedLogging) {
               MainRegistry.logger.log(Level.INFO, "[BLACK ROOM] Opened black room at " + x + " / " + y + " / " + z + " by " + player.getDisplayName() + "!");
            }

            return true;
         }
      }

      return false;
   }

   protected static void generateRoom(World world, int x, int y, int z, ForgeDirection dir) {
      int size = 9;
      int height = 5;
      int width = size / 2;

      for (int i = -width; i <= width; i++) {
         world.setBlock(x + i, y, z + width, ModBlocks.brick_red, 6, 3);
         world.setBlock(x + i, y, z - width, ModBlocks.brick_red, 6, 3);
         world.setBlock(x + width, y, z + i, ModBlocks.brick_red, 6, 3);
         world.setBlock(x - width, y, z + i, ModBlocks.brick_red, 6, 3);
         world.setBlock(x + i, y + height - 1, z + width, ModBlocks.brick_red, 6, 3);
         world.setBlock(x + i, y + height - 1, z - width, ModBlocks.brick_red, 6, 3);
         world.setBlock(x + width, y + height - 1, z + i, ModBlocks.brick_red, 6, 3);
         world.setBlock(x - width, y + height - 1, z + i, ModBlocks.brick_red, 6, 3);
      }

      for (int i = 1; i <= height - 2; i++) {
         world.setBlock(x + width, y + i, z + width, ModBlocks.brick_red, 6, 3);
         world.setBlock(x + width, y + i, z - width, ModBlocks.brick_red, 6, 3);
         world.setBlock(x - width, y + i, z + width, ModBlocks.brick_red, 6, 3);
         world.setBlock(x - width, y + i, z - width, ModBlocks.brick_red, 6, 3);

         for (int j = -width + 1; j <= width - 1; j++) {
            if (dir != Library.POS_X) {
               world.setBlock(x + width, y + i, z + j, ModBlocks.brick_red, 6, 3);
            }

            if (dir != Library.NEG_X) {
               world.setBlock(x - width, y + i, z + j, ModBlocks.brick_red, 6, 3);
            }

            if (dir != Library.POS_Z) {
               world.setBlock(x + j, y + i, z + width, ModBlocks.brick_red, 6, 3);
            }

            if (dir != Library.NEG_Z) {
               world.setBlock(x + j, y + i, z - width, ModBlocks.brick_red, 6, 3);
            }
         }
      }

      for (int i = -width + 1; i <= width - 1; i++) {
         for (int j = -width + 1; j <= width - 1; j++) {
            world.setBlock(x + i, y, z + j, ModBlocks.brick_red, 6, 3);
            world.setBlock(x + i, y + height - 1, z + j, ModBlocks.brick_red, 6, 3);

            for (int k = 1; k <= height - 2; k++) {
               world.setBlock(x + i, y + k, z + j, Blocks.air);
            }
         }
      }

      spawnPedestalItem(world, x, y + 1, z, ItemPool.getPool("POOL_BLACK_SLAB"));
      if (world.rand.nextBoolean()) {
         spawnPedestalItem(world, x + 2, y + 1, z, ItemPool.getPool("POOL_BLACK_PART"));
      }

      if (world.rand.nextBoolean()) {
         spawnPedestalItem(world, x - 2, y + 1, z, ItemPool.getPool("POOL_BLACK_PART"));
      }

      if (world.rand.nextBoolean()) {
         spawnPedestalItem(world, x, y + 1, z + 2, ItemPool.getPool("POOL_BLACK_PART"));
      }

      if (world.rand.nextBoolean()) {
         spawnPedestalItem(world, x, y + 1, z - 2, ItemPool.getPool("POOL_BLACK_PART"));
      }

      for (EntityItem item : world.getEntitiesWithinAABB(
         EntityItem.class, AxisAlignedBB.getBoundingBox(x + 0.5, y, z + 0.5, x + 0.5, y + height, z + 0.5).expand(size / 2.0, 0.0, size / 2.0)
      )) {
         item.setDead();
      }
   }

   public static void spawnPedestalItem(World world, int x, int y, int z, WeightedRandomChestContent[] pool) {
      world.setBlock(x, y, z, ModBlocks.pedestal);
      BlockPedestal.TileEntityPedestal pedestal = (BlockPedestal.TileEntityPedestal)world.getTileEntity(x, y, z);
      pedestal.item = ItemPool.getStack(pool, world.rand).copy();
   }
}
