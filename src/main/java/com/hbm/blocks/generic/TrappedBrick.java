package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.lib.ModDamageSource;
import com.hbm.tileentity.deco.TileEntityTrappedBrick;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TrappedBrick extends BlockContainer {
   public TrappedBrick(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return TrappedBrick.Trap.get(meta).type == TrappedBrick.TrapType.DETECTOR ? new TileEntityTrappedBrick() : null;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < TrappedBrick.Trap.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
      int meta = world.getBlockMetadata(x, y, z);
      if (!world.isRemote && TrappedBrick.Trap.get(meta).type == TrappedBrick.TrapType.ON_STEP && entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         switch (TrappedBrick.Trap.get(meta)) {
            case FIRE:
               if (world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
                  world.setBlock(x, y + 1, z, Blocks.fire);
               }
               break;
            case SPIKES:
               if (world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
                  world.setBlock(x, y + 1, z, ModBlocks.spikes);
               }

               for (Entity e : world.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 2, z + 1))) {
                  e.attackEntityFrom(ModDamageSource.spikes, 10.0F);
               }

               world.playSoundEffect(x + 0.5, y + 1.5, z + 0.5, "hbm:entity.slicer", 1.0F, 1.0F);
               break;
            case MINE:
               world.createExplosion(null, x + 0.5, y + 1.5, z + 0.5, 1.0F, false);
               break;
            case WEB:
               if (world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
                  world.setBlock(x, y + 1, z, Blocks.web);
               }
               break;
            case RAD_CONVERSION:
               for (int a = -3; a <= 3; a++) {
                  for (int b = -3; b <= 3; b++) {
                     for (int cx = -3; cx <= 3; cx++) {
                        if (!world.rand.nextBoolean()) {
                           Block bl = world.getBlock(x + a, y + b, z + cx);
                           if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                              world.setBlock(x + a, y + b, z + cx, ModBlocks.brick_jungle_ooze);
                           }
                        }
                     }
                  }
               }
               break;
            case MAGIC_CONVERSTION:
               for (int a = -3; a <= 3; a++) {
                  for (int b = -3; b <= 3; b++) {
                     for (int c = -3; c <= 3; c++) {
                        if (!world.rand.nextBoolean()) {
                           Block bl = world.getBlock(x + a, y + b, z + c);
                           if (bl == ModBlocks.brick_jungle || bl == ModBlocks.brick_jungle_cracked || bl == ModBlocks.brick_jungle_lava) {
                              world.setBlock(x + a, y + b, z + c, ModBlocks.brick_jungle_mystic);
                           }
                        }
                     }
                  }
               }
               break;
            case SLOWNESS:
               player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 300, 2));
               break;
            case WEAKNESS:
               player.addPotionEffect(new PotionEffect(Potion.weakness.id, 300, 2));
         }

         world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.click", 0.3F, 0.6F);
         world.setBlock(x, y, z, ModBlocks.brick_jungle);
      }
   }

   public static enum Trap {
      FALLING_ROCKS(TrappedBrick.TrapType.DETECTOR),
      FIRE(TrappedBrick.TrapType.ON_STEP),
      ARROW(TrappedBrick.TrapType.DETECTOR),
      SPIKES(TrappedBrick.TrapType.ON_STEP),
      MINE(TrappedBrick.TrapType.ON_STEP),
      WEB(TrappedBrick.TrapType.ON_STEP),
      FLAMING_ARROW(TrappedBrick.TrapType.DETECTOR),
      PILLAR(TrappedBrick.TrapType.DETECTOR),
      RAD_CONVERSION(TrappedBrick.TrapType.ON_STEP),
      MAGIC_CONVERSTION(TrappedBrick.TrapType.ON_STEP),
      SLOWNESS(TrappedBrick.TrapType.ON_STEP),
      WEAKNESS(TrappedBrick.TrapType.ON_STEP),
      POISON_DART(TrappedBrick.TrapType.DETECTOR),
      ZOMBIE(TrappedBrick.TrapType.DETECTOR),
      SPIDERS(TrappedBrick.TrapType.DETECTOR);

      public TrappedBrick.TrapType type;

      private Trap(TrappedBrick.TrapType type) {
         this.type = type;
      }

      public static TrappedBrick.Trap get(int i) {
         return i >= 0 && i < values().length ? values()[i] : FIRE;
      }
   }

   public static enum TrapType {
      ON_STEP,
      DETECTOR;
   }
}
