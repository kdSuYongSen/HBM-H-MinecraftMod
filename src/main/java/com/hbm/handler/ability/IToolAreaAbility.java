package com.hbm.handler.ability;

import com.hbm.config.ToolConfig;
import com.hbm.explosion.ExplosionNT;
import com.hbm.handler.ThreeInts;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.tool.ItemToolAbility;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public interface IToolAreaAbility extends IBaseAbility {
   int SORT_ORDER_BASE = 0;
   IToolAreaAbility NONE = new IToolAreaAbility() {
      @Override
      public String getName() {
         return "";
      }

      @Override
      public int sortOrder() {
         return 0;
      }

      @Override
      public boolean onDig(int level, World world, int x, int y, int z, EntityPlayer player, ItemToolAbility tool) {
         return false;
      }
   };
   IToolAreaAbility RECURSION = new IToolAreaAbility() {
      public final int[] radiusAtLevel = new int[]{3, 4, 5, 6, 7, 9, 10};
      private Set<ThreeInts> pos = new HashSet<>();
      private final List<ThreeInts> offsets = new ArrayList<ThreeInts>(26) {
         {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dy = -1; dy <= 1; dy++) {
                  for (int dz = -1; dz <= 1; dz++) {
                     if (dx != 0 || dy != 0 || dz != 0) {
                        this.add(new ThreeInts(dx, dy, dz));
                     }
                  }
               }
            }
         }
      };

      @Override
      public String getName() {
         return "tool.ability.recursion";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityVein;
      }

      @Override
      public int levels() {
         return this.radiusAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.radiusAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 1;
      }

      @Override
      public boolean onDig(int level, World world, int x, int y, int z, EntityPlayer player, ItemToolAbility tool) {
         Block b = world.getBlock(x, y, z);
         if (b == Blocks.stone && !ToolConfig.recursiveStone) {
            return false;
         } else if (b == Blocks.netherrack && !ToolConfig.recursiveNetherrack) {
            return false;
         } else {
            this.pos.clear();
            this.recurse(world, x, y, z, x, y, z, player, tool, 0, this.radiusAtLevel[level]);
            return false;
         }
      }

      private void recurse(World world, int x, int y, int z, int refX, int refY, int refZ, EntityPlayer player, ItemToolAbility tool, int depth, int radius) {
         List<ThreeInts> shuffledOffsets = new ArrayList<>(this.offsets);
         Collections.shuffle(shuffledOffsets);

         for (ThreeInts offset : shuffledOffsets) {
            this.breakExtra(world, x + offset.x, y + offset.y, z + offset.z, refX, refY, refZ, player, tool, depth, radius);
         }
      }

      private void breakExtra(World world, int x, int y, int z, int refX, int refY, int refZ, EntityPlayer player, ItemToolAbility tool, int depth, int radius) {
         if (!this.pos.contains(new ThreeInts(x, y, z))) {
            if (++depth <= ToolConfig.recursionDepth) {
               this.pos.add(new ThreeInts(x, y, z));
               if (x != refX || y != refY || z != refZ) {
                  if (!(Vec3.createVectorHelper(x - refX, y - refY, z - refZ).lengthVector() > radius)) {
                     Block b = world.getBlock(x, y, z);
                     Block ref = world.getBlock(refX, refY, refZ);
                     int meta = world.getBlockMetadata(x, y, z);
                     int refMeta = world.getBlockMetadata(refX, refY, refZ);
                     TileEntity te1 = world.getTileEntity(refX, refY, refZ);
                     TileEntity te2 = world.getTileEntity(x, y, z);
                     if (this.isSameBlock(b, ref, te1, te2)) {
                        if (meta == refMeta) {
                           if (player.getHeldItem() != null) {
                              tool.breakExtraBlock(world, x, y, z, player, refX, refY, refZ);
                              this.recurse(world, x, y, z, refX, refY, refZ, player, tool, depth, radius);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      private boolean isSameBlock(Block b1, Block b2, TileEntity te1, TileEntity te2) {
         if (te1 instanceof TileEntityPipeBaseNT && te2 instanceof TileEntityPipeBaseNT) {
            FluidType type1 = ((TileEntityPipeBaseNT)te1).getType();
            FluidType type2 = ((TileEntityPipeBaseNT)te2).getType();
            if (b1 == b2) {
               return type1 == type2;
            }
         }

         return b1 == b2 ? true : b1 == Blocks.redstone_ore && b2 == Blocks.lit_redstone_ore || b1 == Blocks.lit_redstone_ore && b2 == Blocks.redstone_ore;
      }
   };
   IToolAreaAbility HAMMER = new IToolAreaAbility() {
      public final int[] rangeAtLevel = new int[]{1, 2, 3, 4};

      @Override
      public String getName() {
         return "tool.ability.hammer";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityHammer;
      }

      @Override
      public int levels() {
         return this.rangeAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.rangeAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 2;
      }

      @Override
      public boolean onDig(int level, World world, int x, int y, int z, EntityPlayer player, ItemToolAbility tool) {
         int range = this.rangeAtLevel[level];

         for (int a = x - range; a <= x + range; a++) {
            for (int b = y - range; b <= y + range; b++) {
               for (int c = z - range; c <= z + range; c++) {
                  if (a != x || b != y || c != z) {
                     tool.breakExtraBlock(world, a, b, c, player, x, y, z);
                  }
               }
            }
         }

         return false;
      }
   };
   IToolAreaAbility HAMMER_FLAT = new IToolAreaAbility() {
      public final int[] rangeAtLevel = new int[]{1, 2, 3, 4};

      @Override
      public String getName() {
         return "tool.ability.hammer_flat";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityHammer;
      }

      @Override
      public int levels() {
         return this.rangeAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.rangeAtLevel[level] + ")";
      }

      @Override
      public int sortOrder() {
         return 3;
      }

      @Override
      public boolean onDig(int level, World world, int x, int y, int z, EntityPlayer player, ItemToolAbility tool) {
         int range = this.rangeAtLevel[level];
         MovingObjectPosition hit = this.raytraceFromEntity(world, player, false, 4.5);
         if (hit == null) {
            return true;
         } else {
            int sideHit = hit.sideHit;
            int xRange = range;
            int yRange = range;
            int zRange = 0;
            switch (sideHit) {
               case 0:
               case 1:
                  yRange = 0;
                  zRange = range;
                  break;
               case 2:
               case 3:
                  xRange = range;
                  zRange = 0;
                  break;
               case 4:
               case 5:
                  xRange = 0;
                  zRange = range;
            }

            for (int a = x - xRange; a <= x + xRange; a++) {
               for (int b = y - yRange; b <= y + yRange; b++) {
                  for (int c = z - zRange; c <= z + zRange; c++) {
                     if (a != x || b != y || c != z) {
                        tool.breakExtraBlock(world, a, b, c, player, x, y, z);
                     }
                  }
               }
            }

            return false;
         }
      }

      private MovingObjectPosition raytraceFromEntity(World world, EntityPlayer player, boolean par3, double range) {
         float f = 1.0F;
         float f1 = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * f;
         float f2 = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * f;
         double d0 = player.prevPosX + (player.posX - player.prevPosX) * f;
         double d1 = player.prevPosY + (player.posY - player.prevPosY) * f + 1.62;
         double d2 = player.prevPosZ + (player.posZ - player.prevPosZ) * f;
         Vec3 vec3 = Vec3.createVectorHelper(d0, d1, d2);
         float f3 = MathHelper.cos(-f2 * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f4 = MathHelper.sin(-f2 * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f5 = -MathHelper.cos(-f1 * (float) (Math.PI / 180.0));
         float f6 = MathHelper.sin(-f1 * (float) (Math.PI / 180.0));
         float f7 = f4 * f5;
         float f8 = f3 * f5;
         double d3 = range;
         if (player instanceof EntityPlayerMP) {
            d3 = ((EntityPlayerMP)player).theItemInWorldManager.getBlockReachDistance();
         }

         Vec3 vec31 = vec3.addVector(f7 * d3, f6 * d3, f8 * d3);
         return world.func_147447_a(vec3, vec31, par3, !par3, par3);
      }
   };
   IToolAreaAbility EXPLOSION = new IToolAreaAbility() {
      public final float[] strengthAtLevel = new float[]{2.5F, 5.0F, 10.0F, 15.0F};

      @Override
      public String getName() {
         return "tool.ability.explosion";
      }

      @Override
      public boolean isAllowed() {
         return ToolConfig.abilityExplosion;
      }

      @Override
      public int levels() {
         return this.strengthAtLevel.length;
      }

      @Override
      public String getExtension(int level) {
         return " (" + this.strengthAtLevel[level] + ")";
      }

      @Override
      public boolean allowsHarvest(int level) {
         return false;
      }

      @Override
      public int sortOrder() {
         return 4;
      }

      @Override
      public boolean onDig(int level, World world, int x, int y, int z, EntityPlayer player, ItemToolAbility tool) {
         float strength = this.strengthAtLevel[level];
         ExplosionNT ex = new ExplosionNT(player.worldObj, player, x + 0.5, y + 0.5, z + 0.5, strength);
         ex.addAttrib(ExplosionNT.ExAttrib.ALLDROP);
         ex.addAttrib(ExplosionNT.ExAttrib.NOHURT);
         ex.addAttrib(ExplosionNT.ExAttrib.NOPARTICLE);
         ex.doExplosionA();
         ex.doExplosionB(false);
         player.worldObj.createExplosion(player, x + 0.5, y + 0.5, z + 0.5, 0.1F, false);
         return true;
      }
   };
   IToolAreaAbility[] abilities = new IToolAreaAbility[]{NONE, RECURSION, HAMMER, HAMMER_FLAT, EXPLOSION};

   boolean onDig(int var1, World var2, int var3, int var4, int var5, EntityPlayer var6, ItemToolAbility var7);

   default boolean allowsHarvest(int level) {
      return true;
   }

   static IToolAreaAbility getByName(String name) {
      for (IToolAreaAbility ability : abilities) {
         if (ability.getName().equals(name)) {
            return ability;
         }
      }

      return NONE;
   }
}
