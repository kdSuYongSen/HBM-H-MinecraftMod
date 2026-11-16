package com.hbm.blocks.network;

import com.hbm.blocks.IBlockMulti;
import com.hbm.lib.Library;
import com.hbm.tileentity.network.TileEntityCableBaseNT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class PowerCableBox extends BlockContainer implements IBlockMulti {
   @SideOnly(Side.CLIENT)
   public IIcon iconStraight;
   @SideOnly(Side.CLIENT)
   public IIcon[] iconEnd;
   @SideOnly(Side.CLIENT)
   public IIcon iconCurveTL;
   @SideOnly(Side.CLIENT)
   public IIcon iconCurveTR;
   @SideOnly(Side.CLIENT)
   public IIcon iconCurveBL;
   @SideOnly(Side.CLIENT)
   public IIcon iconCurveBR;
   @SideOnly(Side.CLIENT)
   public IIcon iconJunction;

   public PowerCableBox(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityCableBaseNT();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.iconEnd = new IIcon[5];
      this.iconStraight = iconRegister.registerIcon("hbm:boxduct_cable_straight");

      for (int i = 0; i < 5; i++) {
         this.iconEnd[i] = iconRegister.registerIcon("hbm:boxduct_cable_end_" + i);
      }

      this.iconCurveTL = iconRegister.registerIcon("hbm:boxduct_cable_curve_tl");
      this.iconCurveTR = iconRegister.registerIcon("hbm:boxduct_cable_curve_tr");
      this.iconCurveBL = iconRegister.registerIcon("hbm:boxduct_cable_curve_bl");
      this.iconCurveBR = iconRegister.registerIcon("hbm:boxduct_cable_curve_br");
      this.iconJunction = iconRegister.registerIcon("hbm:boxduct_cable_junction");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity te = world.getTileEntity(x, y, z);
      boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, te);
      boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, te);
      boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, te);
      boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, te);
      boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, te);
      boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, te);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      int count = 0 + (pX ? 1 : 0) + (nX ? 1 : 0) + (pY ? 1 : 0) + (nY ? 1 : 0) + (pZ ? 1 : 0) + (nZ ? 1 : 0);
      int meta = world.getBlockMetadata(x, y, z);
      if ((mask & 15) == 0 && mask > 0) {
         return side != 4 && side != 5 ? this.iconStraight : this.iconEnd[meta];
      } else if ((mask & 60) == 0 && mask > 0) {
         return side != 2 && side != 3 ? this.iconStraight : this.iconEnd[meta];
      } else if ((mask & 51) == 0 && mask > 0) {
         return side != 0 && side != 1 ? this.iconStraight : this.iconEnd[meta];
      } else if ((side != 0 || !nY) && (side != 1 || !pY) && (side != 2 || !nZ) && (side != 3 || !pZ) && (side != 4 || !nX) && (side != 5 || !pX)) {
         if (count == 2) {
            if (side == 1 && nY || side == 0 && pY || side == 3 && nZ || side == 2 && pZ || side == 5 && nX || side == 4 && pX) {
               return this.iconStraight;
            }

            if (nY && pZ) {
               return side == 4 ? this.iconCurveBR : this.iconCurveBL;
            }

            if (nY && nZ) {
               return side == 5 ? this.iconCurveBR : this.iconCurveBL;
            }

            if (nY && pX) {
               return side == 3 ? this.iconCurveBR : this.iconCurveBL;
            }

            if (nY && nX) {
               return side == 2 ? this.iconCurveBR : this.iconCurveBL;
            }

            if (pY && pZ) {
               return side == 4 ? this.iconCurveTR : this.iconCurveTL;
            }

            if (pY && nZ) {
               return side == 5 ? this.iconCurveTR : this.iconCurveTL;
            }

            if (pY && pX) {
               return side == 3 ? this.iconCurveTR : this.iconCurveTL;
            }

            if (pY && nX) {
               return side == 2 ? this.iconCurveTR : this.iconCurveTL;
            }

            if (pX && nZ) {
               return side == 0 ? this.iconCurveTR : this.iconCurveTR;
            }

            if (pX && pZ) {
               return side == 0 ? this.iconCurveBR : this.iconCurveBR;
            }

            if (nX && nZ) {
               return side == 0 ? this.iconCurveTL : this.iconCurveTL;
            }

            if (nX && pZ) {
               return side == 0 ? this.iconCurveBL : this.iconCurveBL;
            }
         }

         return this.iconJunction;
      } else {
         return this.iconEnd[meta];
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < 5; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public int damageDropped(int meta) {
      return meta % 5;
   }

   public int getRenderType() {
      return FluidDuctBox.renderID;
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

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBounding, List list, Entity entity) {
      List<AxisAlignedBB> bbs = new ArrayList<>();
      TileEntity te = world.getTileEntity(x, y, z);
      double lower = 0.125;
      double upper = 0.875;
      int meta = world.getBlockMetadata(x, y, z);

      for (int i = 0; i < 5; i++) {
         if (meta > i) {
            lower += 0.0625;
            upper -= 0.0625;
         }
      }

      boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, te);
      boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, te);
      boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, te);
      boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, te);
      boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, te);
      boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, te);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      if (mask == 0) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + lower, x + upper, y + upper, z + upper));
      } else if (mask == 32 || mask == 16 || mask == 48) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0, y + lower, z + lower, x + 1.0, y + upper, z + upper));
      } else if (mask == 8 || mask == 4 || mask == 12) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + 0.0, z + lower, x + upper, y + 1.0, z + upper));
      } else if (mask != 2 && mask != 1 && mask != 3) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + lower, x + upper, y + upper, z + upper));
         if (pX) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + upper, y + lower, z + lower, x + 1.0, y + upper, z + upper));
         }

         if (nX) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0, y + lower, z + lower, x + lower, y + upper, z + upper));
         }

         if (pY) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + upper, z + lower, x + upper, y + 1.0, z + upper));
         }

         if (nY) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + 0.0, z + lower, x + upper, y + lower, z + upper));
         }

         if (pZ) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + upper, x + upper, y + upper, z + 1.0));
         }

         if (nZ) {
            bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + 0.0, x + upper, y + upper, z + lower));
         }
      } else {
         bbs.add(AxisAlignedBB.getBoundingBox(x + lower, y + lower, z + 0.0, x + upper, y + upper, z + 1.0));
      }

      for (AxisAlignedBB bb : bbs) {
         if (entityBounding.intersectsWith(bb)) {
            list.add(bb);
         }
      }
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

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      float lower = 0.125F;
      float upper = 0.875F;
      int meta = world.getBlockMetadata(x, y, z);

      for (int i = 0; i < 5; i++) {
         if (meta > i) {
            lower += 0.0625F;
            upper -= 0.0625F;
         }
      }

      boolean nX = this.canConnectTo(world, x, y, z, Library.NEG_X, te);
      boolean pX = this.canConnectTo(world, x, y, z, Library.POS_X, te);
      boolean nY = this.canConnectTo(world, x, y, z, Library.NEG_Y, te);
      boolean pY = this.canConnectTo(world, x, y, z, Library.POS_Y, te);
      boolean nZ = this.canConnectTo(world, x, y, z, Library.NEG_Z, te);
      boolean pZ = this.canConnectTo(world, x, y, z, Library.POS_Z, te);
      int mask = 0 + (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);
      if (mask == 0) {
         this.setBlockBounds(lower, lower, lower, upper, upper, upper);
      } else if (mask == 32 || mask == 16 || mask == 48) {
         this.setBlockBounds(0.0F, lower, lower, 1.0F, upper, upper);
      } else if (mask == 8 || mask == 4 || mask == 12) {
         this.setBlockBounds(lower, 0.0F, lower, upper, 1.0F, upper);
      } else if (mask != 2 && mask != 1 && mask != 3) {
         this.setBlockBounds(nX ? 0.0F : lower, nY ? 0.0F : lower, nZ ? 0.0F : lower, pX ? 1.0F : upper, pY ? 1.0F : upper, pZ ? 1.0F : upper);
      } else {
         this.setBlockBounds(lower, lower, 0.0F, upper, upper, 1.0F);
      }
   }

   public boolean canConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir, TileEntity tile) {
      return tile instanceof TileEntityCableBaseNT ? Library.canConnect(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir) : false;
   }

   @Override
   public int getSubCount() {
      return 1;
   }
}
