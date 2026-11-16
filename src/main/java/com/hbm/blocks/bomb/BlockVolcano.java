package com.hbm.blocks.bomb;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityShrapnel;
import com.hbm.explosion.ExplosionNT;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class BlockVolcano extends BlockContainer implements ITooltipProvider, IBlockMulti {
   public static final int META_STATIC_ACTIVE = 0;
   public static final int META_STATIC_EXTINGUISHING = 1;
   public static final int META_GROWING_ACTIVE = 2;
   public static final int META_GROWING_EXTINGUISHING = 3;
   public static final int META_SMOLDERING = 4;

   public BlockVolcano() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockVolcano.TileEntityVolcanoCore();
   }

   @Override
   public int getSubCount() {
      return 5;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < 5; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      int meta = stack.getItemDamage();
      if (meta == 4) {
         list.add(EnumChatFormatting.GOLD + "SHIELD VOLCANO");
      } else {
         list.add(isGrowing(meta) ? EnumChatFormatting.RED + "DOES GROW" : EnumChatFormatting.DARK_GRAY + "DOES NOT GROW");
         list.add(isExtinguishing(meta) ? EnumChatFormatting.RED + "DOES EXTINGUISH" : EnumChatFormatting.DARK_GRAY + "DOES NOT EXTINGUISH");
      }
   }

   public static boolean isGrowing(int meta) {
      return meta == 2 || meta == 3;
   }

   public static boolean isExtinguishing(int meta) {
      return meta == 1 || meta == 3;
   }

   public static class TileEntityVolcanoCore extends TileEntity {
      private static List<ExplosionNT.ExAttrib> volcanoExplosion = Arrays.asList(
         ExplosionNT.ExAttrib.NODROP, ExplosionNT.ExAttrib.LAVA_V, ExplosionNT.ExAttrib.NOSOUND, ExplosionNT.ExAttrib.ALLMOD, ExplosionNT.ExAttrib.NOHURT
      );
      private static List<ExplosionNT.ExAttrib> volcanoRadExplosion = Arrays.asList(
         ExplosionNT.ExAttrib.NODROP, ExplosionNT.ExAttrib.LAVA_R, ExplosionNT.ExAttrib.NOSOUND, ExplosionNT.ExAttrib.ALLMOD, ExplosionNT.ExAttrib.NOHURT
      );
      public int volcanoTimer;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.volcanoTimer++;
            if (this.volcanoTimer % 10 == 0) {
               if (this.hasVerticalChannel()) {
                  this.blastMagmaChannel();
                  this.raiseMagma();
               }

               double magmaChamber = this.magmaChamberSize();
               if (magmaChamber > 0.0) {
                  this.blastMagmaChamber(magmaChamber);
               }

               Object[] melting = this.surfaceMeltingParams();
               if (melting != null) {
                  this.meltSurface((Integer)melting[0], (Double)melting[1], (Double)melting[2]);
               }

               if (this.isSpewing()) {
                  this.spawnBlobs();
               }

               if (this.isSmoking()) {
                  this.spawnSmoke();
               }

               this.surroundLava();
            }

            if (this.volcanoTimer >= this.getUpdateRate()) {
               this.volcanoTimer = 0;
               if (this.shouldGrow()) {
                  this.worldObj.setBlock(this.xCoord, this.yCoord + 1, this.zCoord, this.getBlockType(), this.getBlockMetadata(), 3);
                  this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, this.getLava());
                  return;
               }

               if (this.isExtinguishing()) {
                  this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, this.getLava());
                  return;
               }
            }
         }
      }

      public boolean isRadioacitve() {
         return this.getBlockType() == ModBlocks.volcano_rad_core;
      }

      protected Block getLava() {
         return this.isRadioacitve() ? ModBlocks.rad_lava_block : ModBlocks.volcanic_lava_block;
      }

      protected List<ExplosionNT.ExAttrib> getExpAttrb() {
         return this.isRadioacitve() ? volcanoRadExplosion : volcanoExplosion;
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.volcanoTimer = nbt.getInteger("timer");
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("timer", this.volcanoTimer);
      }

      private boolean shouldGrow() {
         return this.isGrowing() && this.yCoord < 200;
      }

      private boolean isGrowing() {
         int meta = this.getBlockMetadata();
         return meta == 2 || meta == 3;
      }

      private boolean isExtinguishing() {
         int meta = this.getBlockMetadata();
         return meta == 1 || meta == 3;
      }

      private boolean isSmoking() {
         return this.getBlockMetadata() != 4;
      }

      private boolean isSpewing() {
         return this.getBlockMetadata() != 4;
      }

      private boolean hasVerticalChannel() {
         return this.getBlockMetadata() != 4;
      }

      private double magmaChamberSize() {
         return this.getBlockMetadata() == 4 ? 15.0 : 0.0;
      }

      private Object[] surfaceMeltingParams() {
         return this.getBlockMetadata() == 4 ? new Object[]{50, 50.0, 10.0} : null;
      }

      private int getUpdateRate() {
         switch (this.getBlockMetadata()) {
            case 1:
               return 72000;
            case 2:
            case 3:
               return 288;
            default:
               return 10;
         }
      }

      private void blastMagmaChannel() {
         ExplosionNT explosion = new ExplosionNT(
            this.worldObj, null, this.xCoord + 0.5, this.yCoord + this.worldObj.rand.nextInt(15) + 1.5, this.zCoord + 0.5, 7.0F
         );
         explosion.addAllAttrib(this.getExpAttrb()).explode();
         ExplosionNT explosion2 = new ExplosionNT(
            this.worldObj,
            null,
            this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 3.0,
            this.worldObj.rand.nextInt(this.yCoord + 1),
            this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 3.0,
            10.0F
         );
         explosion2.addAllAttrib(this.getExpAttrb()).explode();
      }

      private void blastMagmaChamber(double size) {
         for (int i = 0; i < 2; i++) {
            double dist = size / (i + 1);
            ExplosionNT explosion = new ExplosionNT(
               this.worldObj,
               null,
               this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * dist,
               this.yCoord + 0.5 + this.worldObj.rand.nextGaussian() * dist,
               this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * dist,
               7.0F
            );
            explosion.addAllAttrib(this.getExpAttrb()).explode();
         }
      }

      private void meltSurface(int count, double radius, double depth) {
         for (int i = 0; i < count; i++) {
            int x = (int)Math.floor(this.xCoord + this.worldObj.rand.nextGaussian() * radius);
            int z = (int)Math.floor(this.zCoord + this.worldObj.rand.nextGaussian() * radius);
            int y = this.worldObj.getHeightValue(x, z) + 1 - (int)Math.floor(Math.abs(this.worldObj.rand.nextGaussian() * depth));
            Block b = this.worldObj.getBlock(x, y, z);
            if (!b.isAir(this.worldObj, x, y, z) && b.getExplosionResistance(null) < Blocks.obsidian.getExplosionResistance(null)) {
               this.worldObj.setBlock(x, y, z, b.isNormalCube() ? this.getLava() : Blocks.air);
            }
         }
      }

      private void raiseMagma() {
         int rX = this.xCoord - 10 + this.worldObj.rand.nextInt(21);
         int rY = this.yCoord + this.worldObj.rand.nextInt(11);
         int rZ = this.zCoord - 10 + this.worldObj.rand.nextInt(21);
         if (this.worldObj.getBlock(rX, rY, rZ) == Blocks.air && this.worldObj.getBlock(rX, rY - 1, rZ) == this.getLava()) {
            this.worldObj.setBlock(rX, rY, rZ, this.getLava());
         }
      }

      private void surroundLava() {
         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               for (int k = -1; k <= 1; k++) {
                  if (i != 0 || j != 0 || k != 0) {
                     this.worldObj.setBlock(this.xCoord + i, this.yCoord + j, this.zCoord + k, this.getLava());
                  }
               }
            }
         }
      }

      private void spawnBlobs() {
         for (int i = 0; i < 3; i++) {
            EntityShrapnel frag = new EntityShrapnel(this.worldObj);
            frag.setLocationAndAngles(this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, 0.0F, 0.0F);
            frag.motionY = 1.0 + this.worldObj.rand.nextDouble();
            frag.motionX = this.worldObj.rand.nextGaussian() * 0.2;
            frag.motionZ = this.worldObj.rand.nextGaussian() * 0.2;
            if (this.isRadioacitve()) {
               frag.setRadVolcano(true);
            } else {
               frag.setVolcano(true);
            }

            this.worldObj.spawnEntityInWorld(frag);
         }
      }

      private void spawnSmoke() {
         NBTTagCompound dPart = new NBTTagCompound();
         dPart.setString("type", "vanillaExt");
         dPart.setString("mode", "volcano");
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(dPart, this.xCoord + 0.5, this.yCoord + 10, this.zCoord + 0.5),
            new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 10, this.zCoord + 0.5, 250.0)
         );
      }
   }
}
