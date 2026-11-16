package com.hbm.blocks.network;

import api.hbm.conveyor.IConveyorBelt;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.entity.item.EntityMovingItem;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class BlockConveyorBase extends Block implements IConveyorBelt, ITooltipProvider {
   @SideOnly(Side.CLIENT)
   protected IIcon sideIcon;
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public BlockConveyorBase() {
      super(Material.iron);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.sideIcon = iconRegister.registerIcon("hbm:conveyor_side");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      if (metadata != 2 && metadata != 3 || side != 4 && side != 5) {
         return metadata != 4 && metadata != 5 || side != 2 && side != 3 ? super.getIcon(side, metadata) : this.sideIcon;
      } else {
         return this.sideIcon;
      }
   }

   @Override
   public boolean canItemStay(World world, int x, int y, int z, Vec3 itemPos) {
      return true;
   }

   @Override
   public Vec3 getTravelLocation(World world, int x, int y, int z, Vec3 itemPos, double speed) {
      ForgeDirection dir = this.getTravelDirection(world, x, y, z, itemPos);
      Vec3 snap = this.getClosestSnappingPosition(world, x, y, z, itemPos);
      Vec3 dest = Vec3.createVectorHelper(snap.xCoord - dir.offsetX * speed, snap.yCoord - dir.offsetY * speed, snap.zCoord - dir.offsetZ * speed);
      Vec3 motion = Vec3.createVectorHelper(dest.xCoord - itemPos.xCoord, dest.yCoord - itemPos.yCoord, dest.zCoord - itemPos.zCoord);
      double len = motion.lengthVector();
      return Vec3.createVectorHelper(
         itemPos.xCoord + motion.xCoord / len * speed, itemPos.yCoord + motion.yCoord / len * speed, itemPos.zCoord + motion.zCoord / len * speed
      );
   }

   public ForgeDirection getInputDirection(World world, int x, int y, int z) {
      return ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
   }

   public ForgeDirection getOutputDirection(World world, int x, int y, int z) {
      return ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z)).getOpposite();
   }

   public ForgeDirection getTravelDirection(World world, int x, int y, int z, Vec3 itemPos) {
      return ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
   }

   @Override
   public Vec3 getClosestSnappingPosition(World world, int x, int y, int z, Vec3 itemPos) {
      ForgeDirection dir = this.getTravelDirection(world, x, y, z, itemPos);
      itemPos.xCoord = MathHelper.clamp_double(itemPos.xCoord, x, x + 1);
      itemPos.zCoord = MathHelper.clamp_double(itemPos.zCoord, z, z + 1);
      double posX = x + 0.5;
      double posZ = z + 0.5;
      if (dir.offsetX != 0) {
         posX = itemPos.xCoord;
      }

      if (dir.offsetZ != 0) {
         posZ = itemPos.zCoord;
      }

      return Vec3.createVectorHelper(posX, y + 0.25, posZ);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      if (!world.isRemote && entity instanceof EntityItem && entity.ticksExisted > 10 && !entity.isDead) {
         EntityMovingItem item = new EntityMovingItem(world);
         item.setItemStack(((EntityItem)entity).getEntityItem().copy());
         Vec3 pos = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
         Vec3 snap = this.getClosestSnappingPosition(world, x, y, z, pos);
         item.setPositionAndRotation(snap.xCoord, snap.yCoord, snap.zCoord, 0.0F, 0.0F);
         world.spawnEntityInWorld(item);
         entity.setDead();
      }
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

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 0.25, z + 1);
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (i == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }

      if (i == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (i == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (i == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
