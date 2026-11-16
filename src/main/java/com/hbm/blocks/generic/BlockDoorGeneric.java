package com.hbm.blocks.generic;

import api.hbm.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.config.ServerConfig;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.interfaces.IBomb;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.Rotation;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockDoorGeneric extends BlockDummyable implements IBomb, IToolable {
   public DoorDecl type;

   public BlockDoorGeneric(Material materialIn, DoorDecl type) {
      super(materialIn);
      this.type = type;
   }

   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return meta >= 12 ? new TileEntityDoorGeneric() : null;
   }

   @Override
   public int[] getDimensions() {
      return this.type.getDimensions();
   }

   @Override
   public int getOffset() {
      return this.type.getBlockOffset();
   }

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      int[] pos1 = this.findCore(world, x, y, z);
      if (pos1 == null) {
         return IBomb.BombReturnCode.ERROR_INCOMPATIBLE;
      } else {
         TileEntityDoorGeneric door = (TileEntityDoorGeneric)world.getTileEntity(pos1[0], pos1[1], pos1[2]);
         if (door != null) {
            DoorDecl decl = door.getDoorType();
            if (!decl.remoteControllable()) {
               return IBomb.BombReturnCode.ERROR_INCOMPATIBLE;
            }

            if (door.tryToggle(null)) {
               return IBomb.BombReturnCode.TRIGGERED;
            }
         }

         return IBomb.BombReturnCode.ERROR_INCOMPATIBLE;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer playerIn, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote && !playerIn.isSneaking()) {
         int[] pos1 = this.findCore(world, x, y, z);
         if (pos1 == null) {
            return false;
         }

         TileEntityDoorGeneric door = (TileEntityDoorGeneric)world.getTileEntity(pos1[0], pos1[1], pos1[2]);
         if (door != null && door.getDoorType() != null && (!ServerConfig.ULTRA_LARP_MODE.get() || door.getDoorType().neverDemandRedstone())) {
            return door.tryToggle(playerIn);
         }
      }

      return !playerIn.isSneaking();
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.SCREWDRIVER && player.isSneaking()) {
         int[] pos1 = this.findCore(world, x, y, z);
         if (pos1 == null) {
            return false;
         } else {
            TileEntityDoorGeneric door = (TileEntityDoorGeneric)world.getTileEntity(pos1[0], pos1[1], pos1[2]);
            if (door == null || !door.getDoorType().hasSkins()) {
               return false;
            } else if (world.isRemote) {
               return true;
            } else {
               door.cycleSkinIndex();
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
      TileEntity te = world.getTileEntity(x, y, z);
      int meta = world.getBlockMetadata(x, y, z);
      boolean open = this.hasExtra(meta) || te instanceof TileEntityDoorGeneric && ((TileEntityDoorGeneric)te).shouldUseBB;
      return this.type.isLadder(open);
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB entityBox, List collidingBoxes, Entity entityIn) {
      AxisAlignedBB box = this.getBoundingBox(worldIn, x, y, z, true);
      box = AxisAlignedBB.getBoundingBox(
         Math.min(box.minX, box.maxX),
         Math.min(box.minY, box.maxY),
         Math.min(box.minZ, box.maxZ),
         Math.max(box.minX, box.maxX),
         Math.max(box.minY, box.maxY),
         Math.max(box.minZ, box.maxZ)
      );
      if (box.minY != y || box.maxY != y) {
         if (box.minX != box.maxX || box.minY != box.maxY || box.minZ != box.maxZ) {
            if (box != null && box.intersectsWith(entityBox)) {
               collidingBoxes.add(box);
            }
         }
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      AxisAlignedBB aabb = this.getBoundingBox(world, x, y, z, true);
      return aabb.minX == aabb.maxX && aabb.minY == aabb.maxY && aabb.minZ == aabb.maxZ ? null : aabb;
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 startVec, Vec3 endVec) {
      AxisAlignedBB box = this.getBoundingBox(world, x, y, z, false);
      box = AxisAlignedBB.getBoundingBox(
         Math.min(box.minX, box.maxX),
         Math.min(box.minY, box.maxY),
         Math.min(box.minZ, box.maxZ),
         Math.max(box.minX, box.maxX),
         Math.max(box.minY, box.maxY),
         Math.max(box.minZ, box.maxZ)
      );
      MovingObjectPosition intercept = box.calculateIntercept(startVec, endVec);
      return intercept != null ? new MovingObjectPosition(x, y, z, intercept.sideHit, intercept.hitVec) : null;
   }

   public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
      return this.hasExtra(world.getBlockMetadata(x, y, z));
   }

   @Override
   public void onNeighborBlockChange(World world, int x, int y, int z, Block blockIn) {
      if (!world.isRemote) {
         int[] corePos = this.findCore(world, x, y, z);
         if (corePos != null) {
            TileEntity core = world.getTileEntity(corePos[0], corePos[1], corePos[2]);
            if (core instanceof TileEntityDoorGeneric) {
               TileEntityDoorGeneric door = (TileEntityDoorGeneric)core;
               door.updateRedstonePower(x, y, z);
            }
         }
      }

      super.onNeighborBlockChange(world, x, y, z, blockIn);
   }

   public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
      return this.getBoundingBox(world, x, y, z, false);
   }

   public AxisAlignedBB getBoundingBox(World world, int x, int y, int z, boolean forCollision) {
      int meta = world.getBlockMetadata(x, y, z);
      TileEntity te = world.getTileEntity(x, y, z);
      int[] core = this.findCore(world, x, y, z);
      boolean open = this.hasExtra(meta) || te instanceof TileEntityDoorGeneric && ((TileEntityDoorGeneric)te).state != 0;
      if (core == null) {
         return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
      } else {
         TileEntity te2 = world.getTileEntity(core[0], core[1], core[2]);
         ForgeDirection dir = ForgeDirection.getOrientation(te2.getBlockMetadata() - 10);
         BlockPos pos = new BlockPos(x - core[0], y - core[1], z - core[2]).rotate(Rotation.getBlockRotation(dir).add(Rotation.COUNTERCLOCKWISE_90));
         AxisAlignedBB box = this.type.getBlockBound(pos.getX(), pos.getY(), pos.getZ(), open, forCollision);
         switch (te2.getBlockMetadata() - 10) {
            case 2:
               return AxisAlignedBB.getBoundingBox(x + 1 - box.minX, y + box.minY, z + 1 - box.minZ, x + 1 - box.maxX, y + box.maxY, z + 1 - box.maxZ);
            case 3:
               return AxisAlignedBB.getBoundingBox(x + box.minX, y + box.minY, z + box.minZ, x + box.maxX, y + box.maxY, z + box.maxZ);
            case 4:
               return AxisAlignedBB.getBoundingBox(x + 1 - box.minZ, y + box.minY, z + box.minX, x + 1 - box.maxZ, y + box.maxY, z + box.maxX);
            case 5:
               return AxisAlignedBB.getBoundingBox(x + box.minZ, y + box.minY, z + 1 - box.maxX, x + box.maxZ, y + box.maxY, z + 1 - box.minX);
            default:
               return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
         }
      }
   }

   @Override
   public boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      if (!MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, this.getDimensions(), x, y, z, dir)) {
         return false;
      } else {
         if (this.type.getExtraDimensions() != null) {
            for (int[] dims : this.type.getExtraDimensions()) {
               if (!MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, dims, x, y, z, dir)) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, this.getDimensions(), this, dir);
      if (this.type.getExtraDimensions() != null) {
         for (int[] dims : this.type.getExtraDimensions()) {
            MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, dims, this, dir);
         }
      }
   }
}
