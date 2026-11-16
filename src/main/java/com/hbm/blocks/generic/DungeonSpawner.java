package com.hbm.blocks.generic;

import com.hbm.entity.mob.EntityUndeadSoldier;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.util.EnumUtil;
import com.hbm.util.Vec3NT;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class DungeonSpawner extends BlockContainer {
   public static Function<DungeonSpawner.TileEntityDungeonSpawner, Boolean> CON_ABERRATOR = tile -> {
      World world = tile.getWorldObj();
      if (world.difficultySetting.ordinal() == 0) {
         return false;
      } else {
         int x = tile.xCoord;
         int y = tile.yCoord;
         int z = tile.zCoord;
         if (tile.phase == 0) {
            return world.getTotalWorldTime() % 20L != 0L
               ? false
               : !world.getEntitiesWithinAABB(EntityPlayer.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y - 2, z + 1).expand(20.0, 10.0, 20.0))
                  .isEmpty();
         } else if (tile.phase < 3) {
            return world.getTotalWorldTime() % 20L == 0L && tile.timer >= 60
               ? world.getEntitiesWithinAABB(EntityUndeadSoldier.class, AxisAlignedBB.getBoundingBox(x, y, z, x - 2, y + 1, z + 1).expand(50.0, 20.0, 50.0))
                  .isEmpty()
               : false;
         } else {
            return false;
         }
      }
   };
   public static Consumer<DungeonSpawner.TileEntityDungeonSpawner> PHASE_ABERRATOR = tile -> {
      World world = tile.getWorldObj();
      int x = tile.xCoord;
      int y = tile.yCoord;
      int z = tile.zCoord;
      if ((tile.phase == 1 || tile.phase == 2) && tile.timer == 0) {
         Vec3NT vec = new Vec3NT(10.0, 0.0, 0.0);

         for (int i = 0; i < 10; i++) {
            EntityUndeadSoldier mob = new EntityUndeadSoldier(world);

            for (int j = 0; j < 7; j++) {
               mob.setPositionAndRotation(x + 0.5 + vec.xCoord, y - 5, z + 0.5 + vec.zCoord, i * 36.0F, 0.0F);
               if (mob.getCanSpawnHere()) {
                  mob.onSpawnWithEgg(null);
                  world.spawnEntityInWorld(mob);
                  break;
               }
            }

            vec.rotateAroundYDeg(36.0);
         }
      }

      if (tile.phase > 2) {
         TileEntity te = world.getTileEntity(x, y + 18, z);
         if (te instanceof BlockSkeletonHolder.TileEntitySkeletonHolder) {
            BlockSkeletonHolder.TileEntitySkeletonHolder skeleton = (BlockSkeletonHolder.TileEntitySkeletonHolder)te;
            if (world.rand.nextInt(5) == 0) {
               skeleton.item = new ItemStack(ModItems.item_secret, 1, ItemEnums.EnumSecretType.ABERRATOR.ordinal());
            } else {
               skeleton.item = new ItemStack(ModItems.clay_tablet, 1, 1);
            }

            skeleton.markDirty();
            world.markBlockForUpdate(x, y + 18, z);
         }

         world.setBlock(x, y, z, Blocks.obsidian);
      }
   };

   public DungeonSpawner() {
      super(Material.rock);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new DungeonSpawner.TileEntityDungeonSpawner();
   }

   public static enum EnumSpawnerType {
      ABERRATOR(DungeonSpawner.CON_ABERRATOR, DungeonSpawner.PHASE_ABERRATOR);

      public Function<DungeonSpawner.TileEntityDungeonSpawner, Boolean> phaseCondition;
      public Consumer<DungeonSpawner.TileEntityDungeonSpawner> phase;

      private EnumSpawnerType(Function<DungeonSpawner.TileEntityDungeonSpawner, Boolean> con, Consumer<DungeonSpawner.TileEntityDungeonSpawner> ph) {
         this.phaseCondition = con;
         this.phase = ph;
      }
   }

   public static class TileEntityDungeonSpawner extends TileEntity {
      public int phase = 0;
      public int timer = 0;
      public DungeonSpawner.EnumSpawnerType type = DungeonSpawner.EnumSpawnerType.ABERRATOR;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.type.phase.accept(this);
            if (this.type.phaseCondition.apply(this)) {
               this.phase++;
               this.timer = 0;
            } else {
               this.timer++;
            }
         }
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("phase", this.phase);
         nbt.setByte("type", (byte)this.type.ordinal());
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.phase = nbt.getInteger("phase");
         this.type = EnumUtil.grabEnumSafely(DungeonSpawner.EnumSpawnerType.class, nbt.getByte("type"));
      }
   }
}
