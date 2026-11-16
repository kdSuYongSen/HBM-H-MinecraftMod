package com.hbm.blocks.machine;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ISpotlight;
import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class Spotlight extends Block implements ISpotlight, INBTBlockTransformable {
   public static final int META_YELLOW = 0;
   public static final int META_GREEN = 1;
   public static final int META_BLUE = 2;
   public static boolean disableOnGeneration = true;
   public boolean isOn;
   public int beamLength;
   public BlockEnums.LightType type;
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public Spotlight(Material mat, int beamLength, BlockEnums.LightType type, boolean isOn) {
      super(mat);
      this.beamLength = beamLength;
      this.type = type;
      this.isOn = isOn;
      this.setHardness(0.5F);
      if (isOn) {
         this.setLightLevel(1.0F);
      }
   }

   public int getRenderType() {
      return renderID;
   }

   public HFRWavefrontObject getModel() {
      switch (this.type) {
         case FLUORESCENT:
            return (HFRWavefrontObject)ResourceManager.fluorescent_lamp;
         case HALOGEN:
            return (HFRWavefrontObject)ResourceManager.flood_lamp;
         default:
            return (HFRWavefrontObject)ResourceManager.cage_lamp;
      }
   }

   public String getPartName(int connectionCount) {
      switch (this.type) {
         case HALOGEN:
            return "FloodLamp";
         default:
            return "CageLamp";
      }
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
      return true;
   }

   public MapColor getMapColor(int meta) {
      return MapColor.airColor;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World p_149668_1_, int p_149668_2_, int p_149668_3_, int p_149668_4_) {
      return null;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      ForgeDirection dir = this.getDirection(world, x, y, z);
      float[] bounds = this.swizzleBounds(dir);
      float[] offset = new float[]{0.5F - dir.offsetX * (0.5F - bounds[0]), 0.5F - dir.offsetY * (0.5F - bounds[1]), 0.5F - dir.offsetZ * (0.5F - bounds[2])};
      this.setBlockBounds(
         offset[0] - bounds[0], offset[1] - bounds[1], offset[2] - bounds[2], offset[0] + bounds[0], offset[1] + bounds[1], offset[2] + bounds[2]
      );
   }

   private float[] swizzleBounds(ForgeDirection dir) {
      float[] bounds = this.getBounds();
      switch (dir) {
         case EAST:
         case WEST:
            return new float[]{bounds[2], bounds[1], bounds[0]};
         case UP:
         case DOWN:
            return new float[]{bounds[1], bounds[2], bounds[0]};
         default:
            return bounds;
      }
   }

   private float[] getBounds() {
      switch (this.type) {
         case FLUORESCENT:
            return new float[]{0.5F, 0.5F, 0.1F};
         case HALOGEN:
            return new float[]{0.35F, 0.25F, 0.2F};
         default:
            return new float[]{0.25F, 0.2F, 0.15F};
      }
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float hx, float hy, float hz, int initData) {
      return side << 1;
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      if (!world.isRemote) {
         if (!this.updatePower(world, x, y, z)) {
            this.updateBeam(world, x, y, z);
         }
      }
   }

   private boolean updatePower(World world, int x, int y, int z) {
      if (this.isBroken(world.getBlockMetadata(x, y, z))) {
         return false;
      } else {
         boolean isPowered = world.isBlockIndirectlyGettingPowered(x, y, z);
         if (this.isOn && isPowered) {
            world.scheduleBlockUpdate(x, y, z, this, 4);
            return true;
         } else if (!this.isOn && !isPowered) {
            world.setBlock(x, y, z, this.getOn(), world.getBlockMetadata(x, y, z), 2);
            return true;
         } else {
            return false;
         }
      }
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
      ForgeDirection dir = this.getDirection(metadata);
      super.breakBlock(world, x, y, z, block, metadata);
      if (!world.isRemote) {
         unpropagateBeam(world, x, y, z, dir);
      }
   }

   public void updateTick(World world, int x, int y, int z, Random p_149674_5_) {
      if (!world.isRemote) {
         if (this.isOn && world.isBlockIndirectlyGettingPowered(x, y, z)) {
            world.setBlock(x, y, z, this.getOff(), world.getBlockMetadata(x, y, z), 2);
         }
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
      if (!world.isRemote) {
         if (!(neighborBlock instanceof SpotlightBeam)) {
            if (neighborBlock != Blocks.air) {
               ForgeDirection dir = this.getDirection(world, x, y, z);
               if (!this.canPlace(world, x, y, z, dir)) {
                  this.dropBlockAsItem(world, x, y, z, 0, 0);
                  world.setBlockToAir(x, y, z);
               } else if (!this.updatePower(world, x, y, z)) {
                  this.updateBeam(world, x, y, z);
               }
            }
         }
      }
   }

   public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
      if (!super.canPlaceBlockOnSide(world, x, y, z, side)) {
         return false;
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         return this.canPlace(world, x, y, z, dir);
      }
   }

   private boolean canPlace(World world, int x, int y, int z, ForgeDirection dir) {
      x -= dir.offsetX;
      y -= dir.offsetY;
      z -= dir.offsetZ;
      Block block = world.getBlock(x, y, z);
      if (block instanceof BlockSlab) {
         int meta = world.getBlockMetadata(x, y, z);
         return dir == ((meta & 8) == 8 ? ForgeDirection.UP : ForgeDirection.DOWN) || block.func_149730_j();
      } else {
         return block.isSideSolid(world, x, y, z, dir);
      }
   }

   private void updateBeam(World world, int x, int y, int z) {
      if (this.isOn) {
         ForgeDirection dir = this.getDirection(world, x, y, z);
         propagateBeam(world, x, y, z, dir, this.beamLength, 0);
      }
   }

   public ForgeDirection getDirection(IBlockAccess world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      return this.getDirection(metadata);
   }

   public ForgeDirection getDirection(int metadata) {
      return ForgeDirection.getOrientation(metadata >> 1);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      int meta = world.getBlockMetadata(x, y, z);
      if (!this.isBroken(meta)) {
         return false;
      } else {
         this.repair(world, x, y, z);
         return true;
      }
   }

   private void repair(World world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      if (this.isBroken(meta)) {
         world.setBlock(x, y, z, this.getOn(), meta - 1, 2);

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            int ox = x + dir.offsetX;
            int oy = y + dir.offsetY;
            int oz = z + dir.offsetZ;
            Block block = world.getBlock(ox, oy, oz);
            if (block == this) {
               this.repair(world, ox, oy, oz);
            }
         }
      }
   }

   public boolean isBroken(int metadata) {
      return (metadata & 1) == 1;
   }

   public Item getItemDropped(int i, Random r, int j) {
      return Item.getItemFromBlock(this.getOn());
   }

   @SideOnly(Side.CLIENT)
   public Item getItem(World world, int x, int y, int z) {
      return Item.getItemFromBlock(this.getOn());
   }

   protected ItemStack createStackedBlock(int e) {
      return new ItemStack(this.getOn());
   }

   public static void propagateBeam(World world, int x, int y, int z, ForgeDirection dir, int distance, int meta) {
      if (--distance > 0) {
         x += dir.offsetX;
         y += dir.offsetY;
         z += dir.offsetZ;
         Block block = world.getBlock(x, y, z);
         if (block.isAir(world, x, y, z)) {
            if (!(block instanceof SpotlightBeam)) {
               world.setBlock(x, y, z, ModBlocks.spotlight_beam, meta, 3);
            }

            if (SpotlightBeam.setDirection(world, x, y, z, dir, true) != 0) {
               propagateBeam(world, x, y, z, dir, distance, meta);
            }
         }
      }
   }

   public static void unpropagateBeam(World world, int x, int y, int z, ForgeDirection dir) {
      x += dir.offsetX;
      y += dir.offsetY;
      z += dir.offsetZ;
      Block block = world.getBlock(x, y, z);
      if (block instanceof SpotlightBeam) {
         if (SpotlightBeam.setDirection(world, x, y, z, dir, false) == 0) {
            world.setBlockToAir(x, y, z);
         }

         unpropagateBeam(world, x, y, z, dir);
      }
   }

   public static void backPropagate(World world, int x, int y, int z, ForgeDirection dir, int meta) {
      x -= dir.offsetX;
      y -= dir.offsetY;
      z -= dir.offsetZ;
      Block block = world.getBlock(x, y, z);
      if (block instanceof ISpotlight) {
         ISpotlight spot = (ISpotlight)block;
         propagateBeam(world, x, y, z, dir, spot.getBeamLength(), meta);
      } else if (!(block instanceof SpotlightBeam)) {
         return;
      }

      backPropagate(world, x, y, z, dir, meta);
   }

   protected Block getOff() {
      if (this == ModBlocks.spotlight_incandescent) {
         return ModBlocks.spotlight_incandescent_off;
      } else if (this == ModBlocks.spotlight_fluoro) {
         return ModBlocks.spotlight_fluoro_off;
      } else {
         return (Block)(this == ModBlocks.spotlight_halogen ? ModBlocks.spotlight_halogen_off : this);
      }
   }

   protected Block getOn() {
      if (this == ModBlocks.spotlight_incandescent_off) {
         return ModBlocks.spotlight_incandescent;
      } else if (this == ModBlocks.spotlight_fluoro_off) {
         return ModBlocks.spotlight_fluoro;
      } else {
         return (Block)(this == ModBlocks.spotlight_halogen_off ? ModBlocks.spotlight_halogen : this);
      }
   }

   @Override
   public int getBeamLength() {
      return this.beamLength;
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      int disabled = disableOnGeneration ? 1 : 0;
      return (INBTBlockTransformable.transformMetaDeco(meta >> 1, coordBaseMode) << 1) + disabled;
   }

   @Override
   public Block transformBlock(Block block) {
      if (!disableOnGeneration) {
         return block;
      } else if (block == ModBlocks.spotlight_incandescent) {
         return ModBlocks.spotlight_incandescent_off;
      } else if (block == ModBlocks.spotlight_fluoro) {
         return ModBlocks.spotlight_fluoro_off;
      } else {
         return block == ModBlocks.spotlight_halogen ? ModBlocks.spotlight_halogen_off : block;
      }
   }
}
