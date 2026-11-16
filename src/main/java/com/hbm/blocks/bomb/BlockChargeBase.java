package com.hbm.blocks.bomb;

import api.hbm.block.IFuckingExplode;
import api.hbm.block.IToolable;
import com.hbm.blocks.BlockContainerBase;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.entity.item.EntityTNTPrimedBase;
import com.hbm.interfaces.IBomb;
import com.hbm.tileentity.bomb.TileEntityCharge;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class BlockChargeBase extends BlockContainerBase implements IBomb, IToolable, ITooltipProvider, IFuckingExplode {
   public static boolean safe = false;

   public BlockChargeBase() {
      super(Material.tnt);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
      return new TileEntityCharge();
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float fX, float fY, float fZ, int meta) {
      return side;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
      ForgeDirection dir = ForgeDirection.getOrientation(side);
      return dir == ForgeDirection.DOWN && world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN)
         || dir == ForgeDirection.UP && world.isSideSolid(x, y - 1, z, ForgeDirection.UP)
         || dir == ForgeDirection.NORTH && world.isSideSolid(x, y, z + 1, ForgeDirection.NORTH)
         || dir == ForgeDirection.SOUTH && world.isSideSolid(x, y, z - 1, ForgeDirection.SOUTH)
         || dir == ForgeDirection.WEST && world.isSideSolid(x + 1, y, z, ForgeDirection.WEST)
         || dir == ForgeDirection.EAST && world.isSideSolid(x - 1, y, z, ForgeDirection.EAST);
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      ForgeDirection dir = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
      if (!world.isSideSolid(x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ, dir)) {
         world.setBlockToAir(x, y, z);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      float f = 0.0625F;
      switch (world.getBlockMetadata(x, y, z)) {
         case 0:
            this.setBlockBounds(0.0F, 10.0F * f, 0.0F, 1.0F, 1.0F, 1.0F);
            break;
         case 1:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 6.0F * f, 1.0F);
            break;
         case 2:
            this.setBlockBounds(0.0F, 0.0F, 10.0F * f, 1.0F, 1.0F, 1.0F);
            break;
         case 3:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 6.0F * f);
            break;
         case 4:
            this.setBlockBounds(10.0F * f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            break;
         case 5:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 6.0F * f, 1.0F, 1.0F);
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.DEFUSER) {
         return false;
      } else {
         TileEntityCharge charge = (TileEntityCharge)world.getTileEntity(x, y, z);
         if (charge.started) {
            charge.started = !charge.started;
            world.playSoundEffect(x, y, z, "hbm:weapon.fstbmbStart", 1.0F, 1.0F);
            charge.markDirty();
         } else {
            safe = true;
            this.dismantle(world, x, y, z);
            safe = false;
         }

         return true;
      }
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block block, int i) {
      super.breakBlock(world, x, y, z, block, i);
      if (!safe) {
         this.explode(world, x, y, z);
      }
   }

   public void onBlockDestroyedByExplosion(World world, int x, int y, int z, Explosion explosion) {
      if (!world.isRemote) {
         EntityTNTPrimedBase tntPrimed = new EntityTNTPrimedBase(
            world, x + 0.5, y + 0.5, z + 0.5, explosion != null ? explosion.getExplosivePlacedBy() : null, this
         );
         tntPrimed.fuse = 0;
         tntPrimed.detonateOnCollision = false;
         world.spawnEntityInWorld(tntPrimed);
      }
   }

   @Override
   public void explodeEntity(World world, double x, double y, double z, EntityTNTPrimedBase entity) {
      this.explode(world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(EnumChatFormatting.YELLOW + "Right-click to change timer.");
      list.add(EnumChatFormatting.YELLOW + "Sneak-click to arm.");
      list.add(EnumChatFormatting.RED + "Can only be disarmed and removed with defuser.");
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else {
         TileEntityCharge charge = (TileEntityCharge)world.getTileEntity(x, y, z);
         if (!charge.started) {
            if (player.isSneaking()) {
               if (charge.timer > 0) {
                  charge.started = true;
                  world.playSoundEffect(x, y, z, "hbm:weapon.fstbmbStart", 1.0F, 1.0F);
               }
            } else {
               if (charge.timer == 0) {
                  charge.timer = 100;
               } else if (charge.timer == 100) {
                  charge.timer = 200;
               } else if (charge.timer == 200) {
                  charge.timer = 300;
               } else if (charge.timer == 300) {
                  charge.timer = 600;
               } else if (charge.timer == 600) {
                  charge.timer = 1200;
               } else if (charge.timer == 1200) {
                  charge.timer = 3600;
               } else if (charge.timer == 3600) {
                  charge.timer = 6000;
               } else {
                  charge.timer = 0;
               }

               world.playSoundEffect(x, y, z, "hbm:item.techBoop", 1.0F, 1.0F);
            }

            charge.markDirty();
         }

         return false;
      }
   }
}
