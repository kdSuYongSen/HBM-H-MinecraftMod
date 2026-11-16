package com.hbm.blocks.machine.pile;

import api.hbm.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockFlammable;
import com.hbm.blocks.machine.MachinePWRController;
import com.hbm.tileentity.machine.pile.TileEntityPileBaseMK2;
import com.hbm.tileentity.machine.pile.TileEntityPileCore;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPileBrick extends BlockFlammable implements IToolable {
   @SideOnly(Side.CLIENT)
   protected IIcon iconTop;
   @SideOnly(Side.CLIENT)
   protected IIcon iconSide;
   public static final int MIN_V_SIZE = 5;
   public static final int MIN_H_SIZE = 5;
   public static final int MAX_V_SIZE = 15;
   public static final int MAX_H_SIZE = 15;

   public BlockPileBrick() {
      super(Material.rock, 30, 5);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.iconTop = reg.registerIcon("hbm:pile_brick_top");
      this.iconSide = reg.registerIcon("hbm:pile_brick_side");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      if (side == 0 || side == 1) {
         return this.iconTop;
      } else {
         return side != 4 && side != 5 ? this.blockIcon : this.iconSide;
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.HAND_DRILL) {
         return false;
      } else if (side == 0 || side == 1) {
         return false;
      } else if (world.isRemote) {
         return true;
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(side).getOpposite();
         ForgeDirection dirLeft = dir.getRotation(ForgeDirection.DOWN);
         int negHeight = 0;
         int posHeight = 0;
         int left = 0;
         int right = 0;
         int depth = 0;
         int i = 1;

         while (i <= 14 && world.getBlock(x, y + i, z) == this) {
            posHeight = i++;
         }

         i = 1;

         while (i <= 15 - posHeight - 1 && world.getBlock(x, y - i, z) == this) {
            negHeight = i++;
         }

         i = 1;

         while (i <= 14 && world.getBlock(x + dirLeft.offsetX * i, y, z + dirLeft.offsetZ * i) == this) {
            left = i++;
         }

         i = 1;

         while (i <= 15 - left - 1 && world.getBlock(x - dirLeft.offsetX * i, y, z - dirLeft.offsetZ * i) == this) {
            right = i++;
         }

         i = 1;

         while (i <= 15 && world.getBlock(x + dir.offsetX * i, y, z + dir.offsetZ * i) == this) {
            depth = i++;
         }

         if (posHeight + negHeight + 1 < 5) {
            MachinePWRController.sendError(world, x, y + posHeight, z, "Height too low (<5)", player);
            MachinePWRController.sendError(world, x, y - negHeight, z, "Height too low (<5)", player);
            return true;
         } else if (left + right + 1 < 5) {
            MachinePWRController.sendError(world, x + dirLeft.offsetX * left, y, z + dirLeft.offsetZ * right, "Width too low (<5)", player);
            MachinePWRController.sendError(world, x - dirLeft.offsetX * right, y, z - dirLeft.offsetZ * right, "Width too low (<5)", player);
            return true;
         } else if (depth + 1 < 5) {
            MachinePWRController.sendError(world, x + dir.offsetX * depth, y, z + dir.offsetZ * depth, "Depth too low (<5)", player);
            return true;
         } else if (posHeight != 0 && negHeight != 0 && left != 0 && right != 0) {
            for (int h = -negHeight; h <= posHeight; h++) {
               for (int v = -left; v <= right; v++) {
                  for (int d = 0; d <= depth; d++) {
                     int iX = x - dirLeft.offsetX * v + dir.offsetX * d;
                     int iY = y + h;
                     int iZ = z - dirLeft.offsetZ * v + dir.offsetZ * d;
                     if (world.getBlock(iX, iY, iZ) != this) {
                        MachinePWRController.sendError(world, iX, iY, iZ, "Graphite block missing", player);
                        return true;
                     }
                  }
               }
            }

            for (int h = -negHeight; h <= posHeight; h++) {
               for (int v = -left; v <= right; v++) {
                  for (int dx = 0; dx <= depth; dx++) {
                     int iX = x - dirLeft.offsetX * v + dir.offsetX * dx;
                     int iY = y + h;
                     int iZ = z - dirLeft.offsetZ * v + dir.offsetZ * dx;
                     if (x == iX && y == iY && z == iZ) {
                        world.setBlock(iX, iY, iZ, ModBlocks.pile_block, 1, 3);
                        TileEntityPileCore core = (TileEntityPileCore)world.getTileEntity(iX, iY, iZ);
                        core.orientation = TileEntityPileCore.PileOrientation.getOrientation(dir);
                        core.setupSize(posHeight, negHeight, left, right, depth + 1);
                     } else {
                        int edgeCount = 0;
                        if (h == -negHeight || h == posHeight) {
                           edgeCount++;
                        }

                        if (v == -left || v == right) {
                           edgeCount++;
                        }

                        if (dx == 0 || dx == depth) {
                           edgeCount++;
                        }

                        boolean isEdge = edgeCount > 1;
                        world.setBlock(iX, iY, iZ, ModBlocks.pile_block, isEdge ? 8 : 0, 3);
                        TileEntityPileBaseMK2 pile = (TileEntityPileBaseMK2)world.getTileEntity(iX, iY, iZ);
                        pile.setCore(x, y, z);
                     }
                  }
               }
            }

            return true;
         } else {
            MachinePWRController.sendError(world, x, y, z, "Core cannot be on an edge", player);
            return true;
         }
      }
   }
}
