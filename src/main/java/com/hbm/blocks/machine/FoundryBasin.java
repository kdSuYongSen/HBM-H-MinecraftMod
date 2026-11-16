package com.hbm.blocks.machine;

import com.hbm.inventory.material.Mats;
import com.hbm.tileentity.machine.TileEntityFoundryBasin;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class FoundryBasin extends FoundryCastingBase {
   @SideOnly(Side.CLIENT)
   public IIcon iconTop;
   @SideOnly(Side.CLIENT)
   public IIcon iconSide;
   @SideOnly(Side.CLIENT)
   public IIcon iconBottom;
   @SideOnly(Side.CLIENT)
   public IIcon iconInner;
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.iconTop = iconRegister.registerIcon("hbm:foundry_basin_top");
      this.iconSide = iconRegister.registerIcon("hbm:foundry_basin_side");
      this.iconBottom = iconRegister.registerIcon("hbm:foundry_basin_bottom");
      this.iconInner = iconRegister.registerIcon("hbm:foundry_basin_inner");
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityFoundryBasin();
   }

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBounding, List list, Entity entity) {
      AxisAlignedBB[] bbs = new AxisAlignedBB[]{
         AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0, y + 0.125, z + 1.0),
         AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0, y + 1.0, z + 0.125),
         AxisAlignedBB.getBoundingBox(x, y, z, x + 0.125, y + 1.0, z + 1.0),
         AxisAlignedBB.getBoundingBox(x + 0.875, y, z, x + 1.0, y + 1.0, z + 1.0),
         AxisAlignedBB.getBoundingBox(x, y, z + 0.875, x + 1.0, y + 1.0, z + 1.0)
      };

      for (AxisAlignedBB bb : bbs) {
         if (entityBounding.intersectsWith(bb)) {
            list.add(bb);
         }
      }
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.999F, 1.0F);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   @Override
   public boolean canAcceptPartialFlow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return false;
   }

   @Override
   public Mats.MaterialStack flow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return stack;
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      return side != ForgeDirection.UP;
   }
}
