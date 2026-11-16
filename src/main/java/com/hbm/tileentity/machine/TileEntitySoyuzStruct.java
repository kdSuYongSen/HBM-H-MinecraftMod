package com.hbm.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.SoyuzLauncher;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public class TileEntitySoyuzStruct extends TileEntity {
   int age;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.age++;
         if (this.age >= 20) {
            this.age = 0;

            for (int i = -6; i <= 6; i++) {
               for (int j = 3; j <= 4; j++) {
                  for (int k = -6; k <= 6; k++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + k) != ModBlocks.struct_launcher) {
                        return;
                     }
                  }
               }
            }

            for (int i = -1; i <= 1; i++) {
               for (int j = 3; j <= 4; j++) {
                  for (int kx = -8; kx <= -7; kx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kx) != ModBlocks.struct_launcher) {
                        return;
                     }
                  }
               }
            }

            for (int i = -2; i <= 2; i++) {
               for (int j = 3; j <= 4; j++) {
                  for (int kxx = 7; kxx <= 9; kxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxx) != ModBlocks.struct_launcher) {
                        return;
                     }
                  }
               }
            }

            for (int i = -2; i <= 2; i++) {
               for (int kxxx = 5; kxxx <= 9; kxxx++) {
                  if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + 51, this.zCoord + kxxx) != ModBlocks.struct_launcher) {
                     return;
                  }
               }
            }

            for (int i = -1; i <= 1; i++) {
               for (int kxxxx = -8; kxxxx <= -6; kxxxx++) {
                  if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + 38, this.zCoord + kxxxx) != ModBlocks.struct_launcher) {
                     return;
                  }
               }
            }

            for (int i = 3; i <= 6; i++) {
               for (int j = 0; j <= 2; j++) {
                  for (int kxxxxx = 3; kxxxxx <= 6; kxxxxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxx) != ModBlocks.concrete
                        && this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxx) != ModBlocks.concrete_smooth) {
                        return;
                     }
                  }
               }
            }

            for (int i = -6; i <= -3; i++) {
               for (int j = 0; j <= 2; j++) {
                  for (int kxxxxxx = 3; kxxxxxx <= 6; kxxxxxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxx) != ModBlocks.concrete
                        && this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxx) != ModBlocks.concrete_smooth) {
                        return;
                     }
                  }
               }
            }

            for (int i = -6; i <= -3; i++) {
               for (int j = 0; j <= 2; j++) {
                  for (int kxxxxxxx = -6; kxxxxxxx <= -3; kxxxxxxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxx) != ModBlocks.concrete
                        && this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxx) != ModBlocks.concrete_smooth) {
                        return;
                     }
                  }
               }
            }

            for (int i = 3; i <= 6; i++) {
               for (int j = 0; j <= 2; j++) {
                  for (int kxxxxxxxx = -6; kxxxxxxxx <= -3; kxxxxxxxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxxx) != ModBlocks.concrete
                        && this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxxx) != ModBlocks.concrete_smooth) {
                        return;
                     }
                  }
               }
            }

            for (int i = -1; i <= 1; i++) {
               for (int j = 0; j <= 2; j++) {
                  for (int kxxxxxxxxx = -8; kxxxxxxxxx <= -6; kxxxxxxxxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxxxx) != ModBlocks.concrete
                        && this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxxxx) != ModBlocks.concrete_smooth) {
                        return;
                     }
                  }
               }
            }

            for (int i = -2; i <= 2; i++) {
               for (int j = 0; j <= 2; j++) {
                  for (int kxxxxxxxxxx = 5; kxxxxxxxxxx <= 9; kxxxxxxxxxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxxxxx) != ModBlocks.concrete
                        && this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxxxxx) != ModBlocks.concrete_smooth) {
                        return;
                     }
                  }
               }
            }

            for (int i = -1; i <= 1; i++) {
               for (int j = 5; j <= 50; j++) {
                  for (int kxxxxxxxxxxx = 6; kxxxxxxxxxxx <= 8; kxxxxxxxxxxx++) {
                     if (this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + kxxxxxxxxxxx) != ModBlocks.struct_scaffold) {
                        return;
                     }
                  }
               }
            }

            for (int j = 5; j <= 37; j++) {
               if (this.worldObj.getBlock(this.xCoord, this.yCoord + j, this.zCoord - 7) != ModBlocks.struct_scaffold) {
                  return;
               }
            }

            for (int i = -2; i <= 2; i++) {
               for (int kxxxxxxxxxxxx = 5; kxxxxxxxxxxxx <= 9; kxxxxxxxxxxxx++) {
                  this.worldObj.setBlock(this.xCoord + i, this.yCoord + 51, this.zCoord + kxxxxxxxxxxxx, Blocks.air);
               }
            }

            for (int i = -1; i <= 1; i++) {
               for (int kxxxxxxxxxxxx = -8; kxxxxxxxxxxxx <= -6; kxxxxxxxxxxxx++) {
                  this.worldObj.setBlock(this.xCoord + i, this.yCoord + 38, this.zCoord + kxxxxxxxxxxxx, Blocks.air);
               }
            }

            for (int i = -2; i <= 2; i++) {
               for (int jx = 0; jx <= 2; jx++) {
                  for (int kxxxxxxxxxxxx = 5; kxxxxxxxxxxxx <= 9; kxxxxxxxxxxxx++) {
                     this.worldObj.setBlock(this.xCoord + i, this.yCoord + jx, this.zCoord + kxxxxxxxxxxxx, Blocks.air);
                  }
               }
            }

            for (int i = -1; i <= 1; i++) {
               for (int jx = 5; jx <= 50; jx++) {
                  for (int kxxxxxxxxxxxx = 6; kxxxxxxxxxxxx <= 8; kxxxxxxxxxxxx++) {
                     this.worldObj.setBlock(this.xCoord + i, this.yCoord + jx, this.zCoord + kxxxxxxxxxxxx, Blocks.air);
                  }
               }
            }

            for (int jx = 5; jx <= 37; jx++) {
               this.worldObj.setBlock(this.xCoord, this.yCoord + jx, this.zCoord - 7, Blocks.air);
            }

            ForgeDirection dir = ForgeDirection.EAST;
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, Blocks.air);
            this.worldObj.setBlock(this.xCoord, this.yCoord + 4, this.zCoord, ModBlocks.soyuz_launcher, dir.ordinal() + 10, 3);
            ((SoyuzLauncher)ModBlocks.soyuz_launcher).fillSpace(this.worldObj, this.xCoord, this.yCoord, this.zCoord, dir, 0);
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
