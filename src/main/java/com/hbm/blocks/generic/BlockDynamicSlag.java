package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.machine.ItemScraps;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import com.hbm.util.Compat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockDynamicSlag extends BlockContainer {
   private HashMap<NTMMaterial, IIcon> iconMap = new HashMap<>();

   public BlockDynamicSlag() {
      super(Material.iron);
      this.useNeighborBrightness = true;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockDynamicSlag.TileEntitySlag();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      if (reg instanceof TextureMap) {
         TextureMap map = (TextureMap)reg;

         for (NTMMaterial mat : Mats.orderedList) {
            if (mat.solidColorLight != mat.solidColorDark) {
               String placeholderName = this.getTextureName() + "-" + mat.names[0];
               TextureAtlasSpriteMutatable mutableIcon = new TextureAtlasSpriteMutatable(
                     placeholderName, new RGBMutatorInterpolatedComponentRemap(16777215, 5263440, mat.solidColorLight, mat.solidColorDark)
                  )
                  .setBlockAtlas();
               map.setTextureEntry(placeholderName, mutableIcon);
               this.iconMap.put(mat, mutableIcon);
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)world.getTileEntity(x, y, z);
      if (tile != null && tile.mat != null) {
         IIcon override = this.iconMap.get(tile.mat);
         if (override != null) {
            return override;
         }
      }

      return this.blockIcon;
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)world.getTileEntity(x, y, z);
      return tile != null && tile.mat != null && !this.iconMap.containsKey(tile.mat) ? tile.mat.moltenColor : 16777215;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)world.getTileEntity(x, y, z);
      if (tile != null) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, (float)tile.amount / BlockDynamicSlag.TileEntitySlag.maxAmount, 1.0F);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)world.getTileEntity(x, y, z);
      if (tile != null) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, (float)tile.amount / BlockDynamicSlag.TileEntitySlag.maxAmount, 1.0F);
      }

      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      TileEntity s = Compat.getTileStandard(world, x, y, z);
      TileEntity b = Compat.getTileStandard(world, x, y - 1, z);
      if (s != null && s instanceof BlockDynamicSlag.TileEntitySlag) {
         BlockDynamicSlag.TileEntitySlag self = (BlockDynamicSlag.TileEntitySlag)s;
         if (world.getBlock(x, y - 1, z).isReplaceable(world, x, y - 1, z) && y > 0) {
            world.setBlock(x, y - 1, z, ModBlocks.slag);
            BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)Compat.getTileStandard(world, x, y - 1, z);
            tile.mat = self.mat;
            tile.amount = self.amount;
            world.markBlockForUpdate(x, y - 1, z);
            world.setBlockToAir(x, y, z);
         } else {
            if (b instanceof BlockDynamicSlag.TileEntitySlag) {
               BlockDynamicSlag.TileEntitySlag below = (BlockDynamicSlag.TileEntitySlag)b;
               if (below.mat == self.mat && below.amount < BlockDynamicSlag.TileEntitySlag.maxAmount) {
                  int transfer = Math.min(BlockDynamicSlag.TileEntitySlag.maxAmount - below.amount, self.amount);
                  below.amount += transfer;
                  self.amount -= transfer;
                  if (self.amount <= 0) {
                     world.setBlockToAir(x, y, z);
                  } else {
                     world.markBlockForUpdate(x, y, z);
                  }

                  world.markBlockForUpdate(x, y - 1, z);
                  world.scheduleBlockUpdate(x, y - 1, z, ModBlocks.slag, 1);
                  return;
               }
            }

            ForgeDirection[] sides = new ForgeDirection[]{ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.EAST, ForgeDirection.WEST};
            int count = 0;

            for (ForgeDirection dir : sides) {
               int iX = x + dir.offsetX;
               int iZ = z + dir.offsetZ;
               if (world.getBlock(iX, y, iZ).isReplaceable(world, iX, y, iZ)) {
                  count++;
               }
            }

            if (self.amount >= BlockDynamicSlag.TileEntitySlag.maxAmount / 5 && count > 0) {
               int toSpread = Math.max(self.amount / (count * 2), 1);

               for (ForgeDirection dirx : sides) {
                  int iX = x + dirx.offsetX;
                  int iZ = z + dirx.offsetZ;
                  if (world.getBlock(iX, y, iZ).isReplaceable(world, iX, y, iZ)) {
                     world.setBlock(iX, y, iZ, ModBlocks.slag);
                     BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)Compat.getTileStandard(world, iX, y, iZ);
                     world.markBlockForUpdate(iX, y, iZ);
                     world.scheduleBlockUpdate(iX, y, iZ, ModBlocks.slag, 1);
                     tile.mat = self.mat;
                     tile.amount = toSpread;
                     self.amount -= toSpread;
                     world.markBlockForUpdate(x, y, z);
                  }
               }
            }
         }
      } else {
         world.setBlockToAir(x, y, z);
      }
   }

   public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         this.harvesters.set(player);
         this.dropBlockAsItem(world, x, y, z, meta, 0);
         this.harvesters.set(null);
      }
   }

   public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
      player.addStat(StatList.mineBlockStatArray[getIdFromBlock(this)], 1);
      player.addExhaustion(0.025F);
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)world.getTileEntity(x, y, z);
      if (tile != null && tile.mat != null && tile.amount > 0) {
         ret.add(ItemScraps.create(new Mats.MaterialStack(tile.mat, tile.amount)));
      }

      return ret;
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      BlockDynamicSlag.TileEntitySlag tile = (BlockDynamicSlag.TileEntitySlag)world.getTileEntity(x, y, z);
      return tile != null ? ItemScraps.create(new Mats.MaterialStack(tile.mat, tile.amount)) : super.getPickBlock(target, world, x, y, z, player);
   }

   public static class TileEntitySlag extends TileEntity {
      public NTMMaterial mat;
      public int amount;
      public static int maxAmount = MaterialShapes.BLOCK.q(16);

      public boolean canUpdate() {
         return false;
      }

      public Packet getDescriptionPacket() {
         NBTTagCompound nbt = new NBTTagCompound();
         this.writeToNBT(nbt);
         return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
      }

      public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
         this.readFromNBT(pkt.func_148857_g());
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.mat = Mats.matById.get(nbt.getInteger("mat"));
         this.amount = nbt.getInteger("amount");
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         if (this.mat != null) {
            nbt.setInteger("mat", this.mat.id);
         }

         nbt.setInteger("amount", this.amount);
      }
   }
}
