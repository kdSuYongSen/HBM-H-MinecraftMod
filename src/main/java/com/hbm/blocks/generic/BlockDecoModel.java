package com.hbm.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDecoModel extends BlockEnumMulti implements INBTBlockTransformable {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();
   private float mnX = 0.0F;
   private float mnY = 0.0F;
   private float mnZ = 0.0F;
   private float mxX = 1.0F;
   private float mxY = 1.0F;
   private float mxZ = 1.0F;

   public BlockDecoModel(Material mat, Class<? extends Enum> theEnum, boolean multiName, boolean multiTexture) {
      super(mat, theEnum, multiName, multiTexture);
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

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      int meta;
      if ((i & 1) != 1) {
         meta = i >> 1;
      } else if (i == 3) {
         meta = 2;
      } else {
         meta = 3;
      }

      world.setBlockMetadataWithNotify(x, y, z, meta << 2 | stack.getItemDamage(), 2);
   }

   @Override
   public int damageDropped(int meta) {
      return meta & 3;
   }

   public BlockDecoModel setBlockBoundsTo(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
      this.mnX = minX;
      this.mnY = minY;
      this.mnZ = minZ;
      this.mxX = maxX;
      this.mxY = maxY;
      this.mxZ = maxZ;
      return this;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      switch (world.getBlockMetadata(x, y, z) >> 2) {
         case 0:
            this.setBlockBounds(1.0F - this.mxX, this.mnY, 1.0F - this.mxZ, 1.0F - this.mnX, this.mxY, 1.0F - this.mnZ);
            break;
         case 1:
            this.setBlockBounds(this.mnX, this.mnY, this.mnZ, this.mxX, this.mxY, this.mxZ);
            break;
         case 2:
            this.setBlockBounds(1.0F - this.mxZ, this.mnY, this.mnX, 1.0F - this.mnZ, this.mxY, this.mxX);
            break;
         case 3:
            this.setBlockBounds(this.mnZ, this.mnY, 1.0F - this.mxX, this.mxZ, this.mxY, 1.0F - this.mnX);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         int rot = meta >> 2;
         int type = meta & 3;
         switch (coordBaseMode) {
            case 1:
               if ((rot & 3) < 2) {
                  rot ^= 3;
               } else {
                  rot ^= 2;
               }
               break;
            case 2:
               rot ^= 1;
               break;
            case 3:
               if ((rot & 3) < 2) {
                  rot ^= 2;
               } else {
                  rot ^= 3;
               }
         }

         return rot << 2 | type;
      }
   }
}
