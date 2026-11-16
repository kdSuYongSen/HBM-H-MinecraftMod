package com.hbm.blocks.generic;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.recipes.PedestalRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ItemModDefuser;
import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.ExplosionSmallCreator;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPedestal extends BlockContainer {
   protected IIcon iconSide;
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();
   public static HashMap<Integer, List<BlockPedestal.PedestalEntry>> pedestalEntries = new HashMap<>();
   public static final int timeout = 60;

   public BlockPedestal() {
      super(Material.rock);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockPedestal.TileEntityPedestal();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.iconSide = iconRegister.registerIcon("hbm:pedestal_side");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return side != 0 && side != 1 ? this.iconSide : this.blockIcon;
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

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.isSneaking()) {
         return false;
      } else {
         BlockPedestal.TileEntityPedestal pedestal = (BlockPedestal.TileEntityPedestal)world.getTileEntity(x, y, z);
         if (pedestal.item == null && player.getHeldItem() != null) {
            if (world.isRemote) {
               return true;
            } else {
               pedestal.item = player.getHeldItem().copy();
               player.inventory.mainInventory[player.inventory.currentItem] = null;
               pedestal.markDirty();
               world.markBlockForUpdate(x, y, z);
               return true;
            }
         } else if (pedestal.item == null || player.getHeldItem() != null) {
            return false;
         } else if (world.isRemote) {
            return true;
         } else {
            player.inventory.mainInventory[player.inventory.currentItem] = pedestal.item.copy();
            pedestal.item = null;
            pedestal.markDirty();
            world.markBlockForUpdate(x, y, z);
            return true;
         }
      }
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      if (!world.isRemote) {
         BlockPedestal.TileEntityPedestal entity = (BlockPedestal.TileEntityPedestal)world.getTileEntity(x, y, z);
         if (entity != null && entity.item != null) {
            EntityItem item = new EntityItem(world, x + 0.5, y, z + 0.5, entity.item.copy());
            world.spawnEntityInWorld(item);
         }
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block b) {
      if (!world.isRemote && world.isBlockIndirectlyGettingPowered(x, y, z)) {
         BlockPedestal.TileEntityPedestal nw = castOrNull(
            Compat.getTileStandard(
               world,
               x + ForgeDirection.NORTH.offsetX * 2 + ForgeDirection.WEST.offsetX * 2,
               y,
               z + ForgeDirection.NORTH.offsetZ * 2 + ForgeDirection.WEST.offsetZ * 2
            )
         );
         BlockPedestal.TileEntityPedestal n = castOrNull(
            Compat.getTileStandard(world, x + ForgeDirection.NORTH.offsetX * 3, y, z + ForgeDirection.NORTH.offsetZ * 3)
         );
         BlockPedestal.TileEntityPedestal ne = castOrNull(
            Compat.getTileStandard(
               world,
               x + ForgeDirection.NORTH.offsetX * 2 + ForgeDirection.EAST.offsetX * 2,
               y,
               z + ForgeDirection.NORTH.offsetZ * 2 + ForgeDirection.EAST.offsetZ * 2
            )
         );
         BlockPedestal.TileEntityPedestal w = castOrNull(
            Compat.getTileStandard(world, x + ForgeDirection.WEST.offsetX * 3, y, z + ForgeDirection.WEST.offsetZ * 3)
         );
         BlockPedestal.TileEntityPedestal center = (BlockPedestal.TileEntityPedestal)world.getTileEntity(x, y, z);
         BlockPedestal.TileEntityPedestal e = castOrNull(
            Compat.getTileStandard(world, x + ForgeDirection.EAST.offsetX * 3, y, z + ForgeDirection.EAST.offsetZ * 3)
         );
         BlockPedestal.TileEntityPedestal sw = castOrNull(
            Compat.getTileStandard(
               world,
               x + ForgeDirection.SOUTH.offsetX * 2 + ForgeDirection.WEST.offsetX * 2,
               y,
               z + ForgeDirection.SOUTH.offsetZ * 2 + ForgeDirection.WEST.offsetZ * 2
            )
         );
         BlockPedestal.TileEntityPedestal s = castOrNull(
            Compat.getTileStandard(world, x + ForgeDirection.SOUTH.offsetX * 3, y, z + ForgeDirection.SOUTH.offsetZ * 3)
         );
         BlockPedestal.TileEntityPedestal se = castOrNull(
            Compat.getTileStandard(
               world,
               x + ForgeDirection.SOUTH.offsetX * 2 + ForgeDirection.EAST.offsetX * 2,
               y,
               z + ForgeDirection.SOUTH.offsetZ * 2 + ForgeDirection.EAST.offsetZ * 2
            )
         );
         BlockPedestal.TileEntityPedestal[] tileArray = new BlockPedestal.TileEntityPedestal[]{nw, n, ne, w, center, e, sw, s, se};
         List<EntityPlayer> nearbyPlayers = world.getEntitiesWithinAABB(
            EntityPlayer.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1).expand(20.0, 20.0, 20.0)
         );
         Iterator var17 = PedestalRecipes.recipes.iterator();

         label179:
         while (true) {
            PedestalRecipes.PedestalRecipe recipe;
            boolean matches;
            do {
               while (true) {
                  if (!var17.hasNext()) {
                     return;
                  }

                  recipe = (PedestalRecipes.PedestalRecipe)var17.next();
                  if ((
                        recipe.extra != PedestalRecipes.PedestalExtraCondition.FULL_MOON
                           || !(world.getCelestialAngle(0.0F) < 0.35)
                              && !(world.getCelestialAngle(0.0F) > 0.65)
                              && world.provider.getMoonPhase(world.getWorldInfo().getWorldTime()) == 0
                     )
                     && (
                        recipe.extra != PedestalRecipes.PedestalExtraCondition.NEW_MOON
                           || !(world.getCelestialAngle(0.0F) < 0.35)
                              && !(world.getCelestialAngle(0.0F) > 0.65)
                              && world.provider.getMoonPhase(world.getWorldInfo().getWorldTime()) == 4
                     )
                     && (
                        recipe.extra != PedestalRecipes.PedestalExtraCondition.SUN
                           || !(world.getCelestialAngle(0.0F) > 0.15)
                           || !(world.getCelestialAngle(0.0F) < 0.85)
                     )) {
                     if (recipe.extra != PedestalRecipes.PedestalExtraCondition.BAD_KARMA) {
                        break;
                     }

                     matches = false;

                     for (EntityPlayer player : nearbyPlayers) {
                        if (HbmPlayerProps.getData(player).reputation <= -10) {
                           matches = true;
                           break;
                        }
                     }

                     if (matches) {
                        break;
                     }
                  }
               }

               if (recipe.extra != PedestalRecipes.PedestalExtraCondition.GOOD_KARMA) {
                  break;
               }

               matches = false;

               for (EntityPlayer playerx : nearbyPlayers) {
                  if (HbmPlayerProps.getData(playerx).reputation >= 10) {
                     matches = true;
                     break;
                  }
               }
            } while (!matches);

            for (int i = 0; i < 9; i++) {
               ItemStack pedestal = tileArray[i] != null ? tileArray[i].item : null;
               if (pedestal == null && recipe.input[i] != null
                  || pedestal != null && recipe.input[i] == null
                  || (pedestal != null || recipe.input[i] != null)
                     && (!recipe.input[i].matchesRecipe(pedestal, true) || recipe.input[i].stacksize != pedestal.stackSize)) {
                  continue label179;
               }
            }

            for (int ix = 0; ix < 9; ix++) {
               if (ix != 4) {
                  ItemStack pedestal = tileArray[ix] != null ? tileArray[ix].item : null;
                  if (pedestal != null || recipe.input[ix] != null) {
                     tileArray[ix].item = null;
                     tileArray[ix].markDirty();
                     world.markBlockForUpdate(tileArray[ix].xCoord, tileArray[ix].yCoord, tileArray[ix].zCoord);
                  }
               }
            }

            center.item = recipe.output.copy();
            center.markDirty();
            world.markBlockForUpdate(x, y, z);
            ExplosionSmallCreator.composeEffect(world, x + 0.5, y + 1.5, z + 0.5, 10, 2.5F, 1.0F);

            for (EntityPlayer playerxx : world.getEntitiesWithinAABB(
               EntityPlayer.class, AxisAlignedBB.getBoundingBox(x + 0.5, y, z + 0.5, x + 0.5, y, z + 0.5).expand(50.0, 50.0, 50.0)
            )) {
               playerxx.addStat(MainRegistry.statLegendary, 1);
            }

            return;
         }
      }
   }

   public static BlockPedestal.TileEntityPedestal castOrNull(TileEntity tile) {
      return tile instanceof BlockPedestal.TileEntityPedestal ? (BlockPedestal.TileEntityPedestal)tile : null;
   }

   public static void pushPedestalEntry(World world, BlockPedestal.PedestalEntryType type, int x, int y, int z) {
      BlockPedestal.PedestalEntry entry = new BlockPedestal.PedestalEntry(type, x, y, z, world.getTotalWorldTime());
      int dim = world.provider.dimensionId;
      List<BlockPedestal.PedestalEntry> entries = pedestalEntries.get(dim);
      if (entries == null) {
         entries = new ArrayList<>();
         pedestalEntries.put(dim, entries);
      }

      entries.add(entry);
   }

   public static void checkPedestalEntries(int dim, long currentTime) {
      List<BlockPedestal.PedestalEntry> entries = getEntriesForDimension(dim);
      if (entries != null) {
         entries.removeIf(x -> x.timestamp < currentTime - 60L);
      }
   }

   public static List<BlockPedestal.PedestalEntry> getEntriesForDimension(int dim) {
      return pedestalEntries.get(dim);
   }

   public static class PedestalEntry {
      public BlockPedestal.PedestalEntryType type;
      public BlockPos pos;
      public long timestamp;

      public PedestalEntry(BlockPedestal.PedestalEntryType type, int x, int y, int z, long timestamp) {
         this.type = type;
         this.pos = new BlockPos(x, y, z);
         this.timestamp = timestamp;
      }
   }

   public static enum PedestalEntryType {
      CHARM_OF_PROTECTION,
      METEORITE_CHARM;
   }

   public static class TileEntityPedestal extends TileEntity {
      public ItemStack item;

      public void updateEntity() {
         if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 20L == 0L && this.item != null) {
            if (this.item.getItem() == ModItems.protection_charm) {
               BlockPedestal.pushPedestalEntry(this.worldObj, BlockPedestal.PedestalEntryType.CHARM_OF_PROTECTION, this.xCoord, this.yCoord, this.zCoord);
            }

            if (this.item.getItem() == ModItems.meteor_charm) {
               BlockPedestal.pushPedestalEntry(this.worldObj, BlockPedestal.PedestalEntryType.METEORITE_CHARM, this.xCoord, this.yCoord, this.zCoord);
            }

            if (this.worldObj.getTotalWorldTime() % 60L == 0L && this.item.getItem() == ModItems.defuser_gold) {
               this.castrateCreepers();
            }
         }
      }

      public void castrateCreepers() {
         for (EntityCreeper creeper : this.worldObj
            .getEntitiesWithinAABB(
               EntityCreeper.class,
               AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1).expand(25.0, 25.0, 25.0)
            )) {
            ItemModDefuser.castrateCreeper(creeper, null, false);
         }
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
         this.item = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("item"));
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         if (this.item != null) {
            NBTTagCompound stack = new NBTTagCompound();
            this.item.writeToNBT(stack);
            nbt.setTag("item", stack);
         }
      }
   }
}
