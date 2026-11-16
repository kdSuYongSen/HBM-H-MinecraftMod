package com.hbm.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.render.block.ISBRHUniversal;
import com.hbm.render.util.RenderBlocksNT;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class BlockWoodStructure extends BlockEnumMulti implements ISBRHUniversal {
   public BlockWoodStructure(Material mat) {
      super(mat, BlockWoodStructure.EnumWoodStructure.class, true, false);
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

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      BlockWoodStructure.EnumWoodStructure type = EnumUtil.grabEnumSafely(BlockWoodStructure.EnumWoodStructure.class, world.getBlockMetadata(x, y, z));
      return type == BlockWoodStructure.EnumWoodStructure.SCAFFOLD && side == ForgeDirection.UP;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      BlockWoodStructure.EnumWoodStructure type = EnumUtil.grabEnumSafely(BlockWoodStructure.EnumWoodStructure.class, world.getBlockMetadata(x, y, z));
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      if (type == BlockWoodStructure.EnumWoodStructure.ROOF) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);
      }

      if (type == BlockWoodStructure.EnumWoodStructure.SCAFFOLD) {
         this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
      }

      if (type == BlockWoodStructure.EnumWoodStructure.CEILING) {
         this.setBlockBounds(0.0F, 0.875F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity collider) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      super.addCollisionBoxesToList(world, x, y, z, aabb, list, collider);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getCollisionBoundingBoxFromPool(world, x, y, z);
   }

   public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int i, int j, int k) {
      int meta = world.getBlockMetadata(i, j, k);
      BlockWoodStructure.EnumWoodStructure type = EnumUtil.grabEnumSafely(BlockWoodStructure.EnumWoodStructure.class, meta);
      return type == BlockWoodStructure.EnumWoodStructure.SCAFFOLD
         ? AxisAlignedBB.getBoundingBox(i, j, k, i + 1, j + 1, k + 1)
         : super.getSelectedBoundingBoxFromPool(world, i, j, k);
   }

   @Override
   public void renderInventoryBlock(Block block, int meta, int modelId, Object renderBlocks) {
      GL11.glPushMatrix();
      RenderBlocks renderer = (RenderBlocks)renderBlocks;
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      BlockWoodStructure.EnumWoodStructure type = EnumUtil.grabEnumSafely(BlockWoodStructure.EnumWoodStructure.class, meta);
      if (type == BlockWoodStructure.EnumWoodStructure.ROOF) {
         GL11.glTranslatef(0.0F, 0.125F, 0.0F);
         renderer.setRenderBounds(0.0, 0.0, 0.0, 0.125, 0.125, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.875, 0.0, 0.0, 1.0, 0.125, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.125, 0.0625, 1.0, 0.1875, 0.4375);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.125, 0.5625, 1.0, 0.1875, 0.9375);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      }

      if (type == BlockWoodStructure.EnumWoodStructure.SCAFFOLD) {
         renderer.setRenderBounds(0.0625, 0.0, 0.0625, 0.1875, 0.875, 0.1875);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.8125, 0.0, 0.0625, 0.9375, 0.875, 0.1875);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0625, 0.0, 0.8125, 0.1875, 0.875, 0.9375);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.8125, 0.0, 0.8125, 0.9375, 0.875, 0.9375);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.125, 0.0, 0.0625, 0.375, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.9375, 0.125, 0.0, 1.0, 0.375, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.5, 0.0, 1.0, 0.75, 0.0625);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.5, 0.9375, 1.0, 0.75, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.875, 0.0, 1.0, 1.0, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      }

      if (type == BlockWoodStructure.EnumWoodStructure.CEILING) {
         GL11.glTranslatef(0.0F, 0.625F, 0.0F);
         renderer.setRenderBounds(0.0, 0.0625, 0.0, 0.125, 0.125, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.875, 0.0625, 0.0, 1.0, 0.125, 1.0);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.125, 0.0625, 1.0, 0.1875, 0.4375);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
         renderer.setRenderBounds(0.0, 0.125, 0.5625, 1.0, 0.1875, 0.9375);
         RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      }

      GL11.glPopMatrix();
   }

   @Override
   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, Object renderBlocks) {
      RenderBlocksNT renderer = RenderBlocksNT.INSTANCE.setWorld(world);
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      int meta = world.getBlockMetadata(x, y, z);
      BlockWoodStructure.EnumWoodStructure type = EnumUtil.grabEnumSafely(BlockWoodStructure.EnumWoodStructure.class, meta);
      if (type == BlockWoodStructure.EnumWoodStructure.ROOF) {
         boolean nx = world.getBlock(x - 1, y, z) == this && world.getBlockMetadata(x - 1, y, z) == meta;
         boolean px = world.getBlock(x + 1, y, z) == this && world.getBlockMetadata(x + 1, y, z) == meta;
         renderer.setRenderBounds(0.0, 0.0, 0.0, 0.125, 0.125, 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.875, 0.0, 0.0, 1.0, 0.125, 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(nx ? 0.0 : 0.0625, 0.125, 0.0625, px ? 1.0 : 0.9375, 0.1875, 0.4375);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(nx ? 0.0 : 0.0625, 0.125, 0.5625, px ? 1.0 : 0.9375, 0.1875, 0.9375);
         renderer.renderStandardBlock(block, x, y, z);
      }

      if (type == BlockWoodStructure.EnumWoodStructure.SCAFFOLD) {
         boolean py = world.getBlock(x, y + 1, z) == this && world.getBlockMetadata(x, y + 1, z) == meta;
         boolean nx = world.getBlock(x - 1, y, z) == this && world.getBlockMetadata(x - 1, y, z) == meta;
         boolean nz = world.getBlock(x, y, z - 1) == this && world.getBlockMetadata(x, y, z - 1) == meta;
         boolean px = world.getBlock(x + 1, y, z) == this && world.getBlockMetadata(x + 1, y, z) == meta;
         boolean pz = world.getBlock(x, y, z + 1) == this && world.getBlockMetadata(x, y, z + 1) == meta;
         renderer.setRenderBounds(0.0625, 0.0, 0.0625, 0.1875, py ? 1.0 : 0.875, 0.1875);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.8125, 0.0, 0.0625, 0.9375, py ? 1.0 : 0.875, 0.1875);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.0625, 0.0, 0.8125, 0.1875, py ? 1.0 : 0.875, 0.9375);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.8125, 0.0, 0.8125, 0.9375, py ? 1.0 : 0.875, 0.9375);
         renderer.renderStandardBlock(block, x, y, z);
         if (!nx) {
            renderer.setRenderBounds(0.0, 0.125, 0.0, 0.0625, 0.375, 1.0);
         }

         renderer.renderStandardBlock(block, x, y, z);
         if (!px) {
            renderer.setRenderBounds(0.9375, 0.125, 0.0, 1.0, 0.375, 1.0);
         }

         renderer.renderStandardBlock(block, x, y, z);
         if (!nz) {
            renderer.setRenderBounds(0.0, 0.5, 0.0, 1.0, 0.75, 0.0625);
         }

         renderer.renderStandardBlock(block, x, y, z);
         if (!pz) {
            renderer.setRenderBounds(0.0, 0.5, 0.9375, 1.0, 0.75, 1.0);
         }

         renderer.renderStandardBlock(block, x, y, z);
         if (!py) {
            renderer.setRenderBounds(0.0, 0.875, 0.0, 1.0, 1.0, 1.0);
         }

         renderer.renderStandardBlock(block, x, y, z);
      }

      if (type == BlockWoodStructure.EnumWoodStructure.CEILING) {
         renderer.setRenderBounds(0.0, 0.875, 0.0, 0.125, 0.9375, 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.875, 0.875, 0.0, 1.0, 0.9375, 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.0, 0.9375, 0.0625, 1.0, 1.0, 0.4375);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.0, 0.9375, 0.5625, 1.0, 1.0, 0.9375);
         renderer.renderStandardBlock(block, x, y, z);
      }

      return true;
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         int meta = world.getBlockMetadata(x, y, z);
         BlockWoodStructure.EnumWoodStructure type = EnumUtil.grabEnumSafely(BlockWoodStructure.EnumWoodStructure.class, meta);
         if (type != BlockWoodStructure.EnumWoodStructure.SCAFFOLD) {
            return;
         }

         HbmPlayerProps props = HbmPlayerProps.getData(player);
         props.isOnLadder = true;
      }
   }

   public static enum EnumWoodStructure {
      ROOF,
      SCAFFOLD,
      CEILING;
   }
}
