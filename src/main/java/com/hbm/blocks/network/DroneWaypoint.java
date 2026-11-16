package com.hbm.blocks.network;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.items.ModItems;
import com.hbm.tileentity.network.TileEntityDroneWaypoint;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class DroneWaypoint extends BlockContainer implements ILookOverlay, ITooltipProvider {
   public DroneWaypoint() {
      super(Material.circuits);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityDroneWaypoint();
   }

   public int getRenderType() {
      return RadioTorchBase.renderID;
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
      if (!b.isSideSolid(world, x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ, dir) && (!b.renderAsNormalBlock() || b.isAir(world, x, y, z))) {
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
         return b.isSideSolid(world, x - dir.offsetX, y - dir.offsetY, z - dir.offsetZ, dir) || b.renderAsNormalBlock() && !b.isAir(world, x, y, z);
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.drone_linker) {
         return false;
      } else if (world.isRemote) {
         return true;
      } else {
         TileEntityDroneWaypoint tile = (TileEntityDroneWaypoint)world.getTileEntity(x, y, z);
         tile.addHeight(player.isSneaking() ? -1 : 1);
         return true;
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntityDroneWaypoint tile = (TileEntityDroneWaypoint)world.getTileEntity(x, y, z);
      List<String> text = new ArrayList<>();
      text.add("Waypoint distance: " + tile.height);
      if (tile.nextY != -1) {
         text.add("Next waypoint: " + tile.nextX + " / " + tile.nextY + " / " + tile.nextZ);
      }

      ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
   }
}
