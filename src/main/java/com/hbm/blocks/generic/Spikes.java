package com.hbm.blocks.generic;

import com.hbm.lib.ModDamageSource;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class Spikes extends Block {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public Spikes(Material mat) {
      super(mat);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity ent) {
      if (ent instanceof EntityLivingBase && ent.motionY < -0.1 && ent.attackEntityFrom(ModDamageSource.spikes, 100.0F)) {
         world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:entity.slicer", 1.0F, 1.0F);
      }
   }
}
