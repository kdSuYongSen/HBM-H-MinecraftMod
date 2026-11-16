package com.hbm.blocks.network;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class RadioTorchBase extends BlockContainer implements IGUIProvider, ILookOverlay, ITooltipProvider {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public RadioTorchBase() {
      super(Material.circuits);
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
      return true;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 vec0, Vec3 vec1) {
      int meta = world.getBlockMetadata(x, y, z) & 7;
      ForgeDirection dir = ForgeDirection.getOrientation(meta);
      this.setBlockBounds(
         dir.offsetX == 1 ? 0.0F : 0.375F,
         dir.offsetY == 1 ? 0.0F : 0.375F,
         dir.offsetZ == 1 ? 0.0F : 0.375F,
         dir.offsetX == -1 ? 1.0F : 0.625F,
         dir.offsetY == -1 ? 1.0F : 0.625F,
         dir.offsetZ == -1 ? 1.0F : 0.625F
      );
      return super.collisionRayTrace(world, x, y, z, vec0, vec1);
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float fX, float fY, float fZ, int meta) {
      return side;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      int meta = world.getBlockMetadata(x, y, z);
      ForgeDirection dir = ForgeDirection.getOrientation(meta);
      Block b = world.getBlock(x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ);
      if (!this.canBlockStay(world, x, y, z, dir, b)) {
         this.dropBlockAsItem(world, x, y, z, meta, 0);
         world.setBlockToAir(x, y, z);
      }
   }

   public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
      if (!super.canPlaceBlockOnSide(world, x, y, z, side)) {
         return false;
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         Block b = world.getBlock(x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ);
         return this.canBlockStay(world, x, y, z, dir, b);
      }
   }

   public boolean canBlockStay(World world, int x, int y, int z, ForgeDirection dir, Block b) {
      return b.isSideSolid(world, x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ, dir)
         || b.hasComparatorInputOverride()
         || b.canProvidePower()
         || b.renderAsNormalBlock() && !b.isAir(world, x, y, z);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote && !player.isSneaking()) {
         FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
         return true;
      } else {
         return !player.isSneaking();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
