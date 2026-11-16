package com.hbm.blocks.generic;

import com.hbm.blocks.IBlockMulti;
import com.hbm.config.MobConfig;
import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.entity.mob.glyphid.EntityGlyphidBehemoth;
import com.hbm.entity.mob.glyphid.EntityGlyphidBlaster;
import com.hbm.entity.mob.glyphid.EntityGlyphidBombardier;
import com.hbm.entity.mob.glyphid.EntityGlyphidBrawler;
import com.hbm.entity.mob.glyphid.EntityGlyphidBrenda;
import com.hbm.entity.mob.glyphid.EntityGlyphidDigger;
import com.hbm.entity.mob.glyphid.EntityGlyphidNuclear;
import com.hbm.entity.mob.glyphid.EntityGlyphidScout;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class BlockGlyphidSpawner extends BlockContainer implements IBlockMulti {
   public IIcon[] icons = new IIcon[3];
   private static final ArrayList<Tuple.Pair<Function<World, EntityGlyphid>, int[]>> spawnMap = new ArrayList<>();

   public BlockGlyphidSpawner(Material mat) {
      super(mat);
      this.setCreativeTab(MainRegistry.blockTab);
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return ModItems.egg_glyphid;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return this.icons[meta % this.icons.length];
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.icons[0] = reg.registerIcon("hbm:glyphid_eggs_alt");
      this.icons[1] = reg.registerIcon("hbm:glyphid_eggs_infested");
      this.icons[2] = reg.registerIcon("hbm:glyphid_eggs_rad");
   }

   @Override
   public int getSubCount() {
      return 3;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < this.getSubCount(); i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public int quantityDropped(int meta, int fortune, Random rand) {
      return 1 + rand.nextInt(3) + fortune;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockGlyphidSpawner.TileEntityGlpyhidSpawner();
   }

   static {
      spawnMap.add(new Tuple.Pair<>(EntityGlyphid::new, MobConfig.glyphidChance));
      spawnMap.add(new Tuple.Pair<>(EntityGlyphidBombardier::new, MobConfig.bombardierChance));
      spawnMap.add(new Tuple.Pair<>(EntityGlyphidBrawler::new, MobConfig.brawlerChance));
      spawnMap.add(new Tuple.Pair<>(EntityGlyphidDigger::new, MobConfig.diggerChance));
      spawnMap.add(new Tuple.Pair<>(EntityGlyphidBlaster::new, MobConfig.blasterChance));
      spawnMap.add(new Tuple.Pair<>(EntityGlyphidBehemoth::new, MobConfig.behemothChance));
      spawnMap.add(new Tuple.Pair<>(EntityGlyphidBrenda::new, MobConfig.brendaChance));
      spawnMap.add(new Tuple.Pair<>(EntityGlyphidNuclear::new, MobConfig.johnsonChance));
   }

   public static class TileEntityGlpyhidSpawner extends TileEntity {
      boolean initialSpawn = true;

      public void updateEntity() {
         if (!this.worldObj.isRemote
            && this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && (this.initialSpawn || this.worldObj.getTotalWorldTime() % MobConfig.swarmCooldown == 0L)) {
            this.initialSpawn = false;
            int count = 0;

            for (Object e : this.worldObj.loadedEntityList) {
               if (e instanceof EntityGlyphid) {
                  if (++count >= MobConfig.spawnMax) {
                     return;
                  }
               }
            }

            List<EntityGlyphid> list = this.worldObj
               .getEntitiesWithinAABB(
                  EntityGlyphid.class,
                  AxisAlignedBB.getBoundingBox(this.xCoord - 5, this.yCoord + 1, this.zCoord - 5, this.xCoord + 6, this.yCoord + 7, this.zCoord + 6)
               );
            float soot = PollutionHandler.getPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT);
            int subtype = this.getBlockMetadata();
            if (list.size() <= 3 || subtype == 2) {
               for (EntityGlyphid glyphid : this.createSwarm(soot, subtype)) {
                  this.trySpawnEntity(glyphid);
               }

               if (!this.initialSpawn
                  && this.worldObj.rand.nextInt(MobConfig.scoutSwarmSpawnChance + 1) == 0
                  && soot >= MobConfig.scoutThreshold
                  && subtype != 2) {
                  EntityGlyphidScout scout = new EntityGlyphidScout(this.worldObj);
                  if (this.getBlockMetadata() == 1) {
                     scout.getDataWatcher().updateObject(18, (byte)1);
                  }

                  this.trySpawnEntity(scout);
               }
            }
         }
      }

      public void trySpawnEntity(EntityGlyphid glyphid) {
         double offsetX = glyphid.getRNG().nextGaussian() * 3.0;
         double offsetZ = glyphid.getRNG().nextGaussian() * 3.0;

         for (int i = 0; i < 7; i++) {
            glyphid.setLocationAndAngles(
               this.xCoord + 0.5 + offsetX, this.yCoord - 2 + i, this.zCoord + 0.5 + offsetZ, this.worldObj.rand.nextFloat() * 360.0F, 0.0F
            );
            if (glyphid.getCanSpawnHere()) {
               this.worldObj.spawnEntityInWorld(glyphid);
               return;
            }
         }
      }

      public ArrayList<EntityGlyphid> createSwarm(float soot, int meta) {
         Random rand = new Random();
         ArrayList<EntityGlyphid> currentSpawns = new ArrayList<>();
         int swarmAmount = (int)Math.min(MobConfig.baseSwarmSize * Math.max(MobConfig.swarmScalingMult * (soot / MobConfig.sootStep), 1.0), 10.0);

         for (int cap = 100; currentSpawns.size() <= swarmAmount && cap >= 0; cap--) {
            for (Tuple.Pair<Function<World, EntityGlyphid>, int[]> glyphid : BlockGlyphidSpawner.spawnMap) {
               int[] chance = glyphid.getValue();
               int adjustedChance = (int)(chance[0] + (chance[1] - chance[1] / Math.max((soot + 1.0F) / 3.0F, 1.0F)));
               if (soot >= chance[2] && rand.nextInt(100) <= adjustedChance) {
                  EntityGlyphid entity = glyphid.getKey().apply(this.worldObj);
                  if (meta == 1) {
                     entity.getDataWatcher().updateObject(18, (byte)1);
                  }

                  if (meta == 2) {
                     entity.getDataWatcher().updateObject(18, (byte)2);
                  }

                  currentSpawns.add(entity);
               }
            }
         }

         return currentSpawns;
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setBoolean("initialSpawn", this.initialSpawn);
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.initialSpawn = nbt.getBoolean("initialSpawn");
      }
   }
}
