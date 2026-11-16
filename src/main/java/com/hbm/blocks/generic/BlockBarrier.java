package com.hbm.blocks.generic;

import com.hbm.lib.Library;
import com.hbm.render.block.ISBRHUniversal;
import com.hbm.render.util.RenderBlocksNT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class BlockBarrier extends Block implements ISBRHUniversal {
   public BlockBarrier(Material mat) {
      super(mat);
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

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      if (world.getBlockMetadata(x, y, z) == 0) {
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
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float fX, float fY, float fZ, int meta) {
      return side >= 2 && side <= 5 ? side : meta;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      if (meta == Library.POS_X.ordinal()) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.125F, 1.0F, 1.0F);
      }

      if (meta == Library.POS_Z.ordinal()) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.125F);
      }

      if (meta == Library.NEG_X.ordinal()) {
         this.setBlockBounds(0.875F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }

      if (meta == Library.NEG_Z.ordinal()) {
         this.setBlockBounds(0.0F, 0.0F, 0.875F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity collider) {
      int meta = world.getBlockMetadata(x, y, z);
      List<AxisAlignedBB> bbs = new ArrayList<>();
      Block nx = world.getBlock(x - 1, y, z);
      Block px = world.getBlock(x + 1, y, z);
      Block nz = world.getBlock(x, y, z - 1);
      Block pz = world.getBlock(x, y, z + 1);
      if (nx.isOpaqueCube() || nx.isNormalCube() || meta == Library.POS_X.ordinal()) {
         bbs.add(AxisAlignedBB.getBoundingBox(x, y, z, x + 0.125, y + 1, z + 1));
      }

      if (nz.isOpaqueCube() || nz.isNormalCube() || meta == Library.POS_Z.ordinal()) {
         bbs.add(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 0.125));
      }

      if (px.isOpaqueCube() || px.isNormalCube() || meta == Library.NEG_X.ordinal()) {
         bbs.add(AxisAlignedBB.getBoundingBox(x + 0.875, y, z, x + 1, y + 1, z + 1));
      }

      if (pz.isOpaqueCube() || pz.isNormalCube() || meta == Library.NEG_Z.ordinal()) {
         bbs.add(AxisAlignedBB.getBoundingBox(x, y, z + 0.875, x + 1, y + 1, z + 1));
      }

      for (AxisAlignedBB bb : bbs) {
         if (aabb.intersectsWith(bb)) {
            list.add(bb);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
      return true;
   }

   @Override
   public void renderInventoryBlock(Block block, int meta, int modelId, Object renderBlocks) {
      GL11.glPushMatrix();
      RenderBlocks renderer = (RenderBlocks)renderBlocks;
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      renderer.setRenderBounds(0.4375, 0.0, 0.4375, 0.5625, 1.0, 0.5625);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.5, 0.0625, 0.0, 0.5625, 0.4725, 1.0);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.5, 0.5625, 0.0, 0.5625, 0.9375, 1.0);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      GL11.glPopMatrix();
   }

   @Override
   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, Object renderBlocks) {
      RenderBlocksNT renderer = RenderBlocksNT.INSTANCE.setWorld(world);
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      int meta = world.getBlockMetadata(x, y, z);
      Block nx = world.getBlock(x - 1, y, z);
      Block px = world.getBlock(x + 1, y, z);
      Block nz = world.getBlock(x, y, z - 1);
      Block pz = world.getBlock(x, y, z + 1);
      Block py = world.getBlock(x, y + 1, z);
      boolean negX = nx.isOpaqueCube() || nx.isNormalCube() || meta == Library.POS_X.ordinal();
      boolean negZ = nz.isOpaqueCube() || nz.isNormalCube() || meta == Library.POS_Z.ordinal();
      boolean posX = px.isOpaqueCube() || px.isNormalCube() || meta == Library.NEG_X.ordinal();
      boolean posZ = pz.isOpaqueCube() || pz.isNormalCube() || meta == Library.NEG_Z.ordinal();
      boolean posY = py.isOpaqueCube() || py.isNormalCube();
      if (negX) {
         renderer.setRenderBounds(0.0, 0.0, 0.4375, 0.125, 1.0, 0.5625);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.0, 0.0625, negZ ? 0.125 : 0.0, 0.0625, 0.4375, posZ ? 0.875 : 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.0, 0.5625, negZ ? 0.125 : 0.0, 0.0625, 0.9375, posZ ? 0.875 : 1.0);
         renderer.renderStandardBlock(block, x, y, z);
      }

      if (negZ) {
         renderer.setRenderBounds(0.4375, 0.0, 0.0, 0.5625, 1.0, 0.125);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(negX ? 0.125 : 0.0, 0.0625, 0.0, posX ? 0.875 : 1.0, 0.4375, 0.0625);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(negX ? 0.125 : 0.0, 0.5625, 0.0, posX ? 0.875 : 1.0, 0.9375, 0.0625);
         renderer.renderStandardBlock(block, x, y, z);
      }

      if (posX) {
         renderer.setRenderBounds(0.875, 0.0, 0.4375, 1.0, 1.0, 0.5625);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.9375, 0.0625, negZ ? 0.125 : 0.0, 1.0, 0.4375, posZ ? 0.875 : 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.9375, 0.5625, negZ ? 0.125 : 0.0, 1.0, 0.9375, posZ ? 0.875 : 1.0);
         renderer.renderStandardBlock(block, x, y, z);
      }

      if (posZ) {
         renderer.setRenderBounds(0.4375, 0.0, 0.875, 0.5625, 1.0, 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(negX ? 0.125 : 0.0, 0.0625, 0.9375, posX ? 0.875 : 1.0, 0.4375, 1.0);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(negX ? 0.125 : 0.0, 0.5625, 0.9375, posX ? 0.875 : 1.0, 0.9375, 1.0);
         renderer.renderStandardBlock(block, x, y, z);
      }

      if (posY) {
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
}
