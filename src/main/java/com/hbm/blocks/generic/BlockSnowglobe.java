package com.hbm.blocks.generic;

import com.hbm.inventory.gui.GUIScreenSnowglobe;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSnowglobe extends BlockContainer implements IGUIProvider {
   public BlockSnowglobe() {
      super(Material.glass);
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      BlockSnowglobe.TileEntitySnowglobe entity = (BlockSnowglobe.TileEntitySnowglobe)world.getTileEntity(x, y, z);
      return entity != null ? new ItemStack(this, 1, entity.type.ordinal()) : super.getPickBlock(target, world, x, y, z, player);
   }

   public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         this.harvesters.set(player);
         if (!world.isRemote) {
            BlockSnowglobe.TileEntitySnowglobe entity = (BlockSnowglobe.TileEntitySnowglobe)world.getTileEntity(x, y, z);
            if (entity != null) {
               EntityItem item = new EntityItem(world, x + 0.5, y, z + 0.5, new ItemStack(this, 1, entity.type.ordinal()));
               item.motionX = 0.0;
               item.motionY = 0.0;
               item.motionZ = 0.0;
               world.spawnEntityInWorld(item);
            }
         }

         this.harvesters.set(null);
      }
   }

   public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
      player.addStat(StatList.mineBlockStatArray[getIdFromBlock(this)], 1);
      player.addExhaustion(0.025F);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
         return true;
      } else {
         return true;
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 1; i < BlockSnowglobe.SnowglobeType.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int meta = MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
      world.setBlockMetadataWithNotify(x, y, z, meta, 2);
      BlockSnowglobe.TileEntitySnowglobe bobble = (BlockSnowglobe.TileEntitySnowglobe)world.getTileEntity(x, y, z);
      bobble.type = BlockSnowglobe.SnowglobeType.values()[Math.abs(stack.getItemDamage()) % BlockSnowglobe.SnowglobeType.values().length];
      bobble.markDirty();
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      float f = 0.0625F;
      this.setBlockBounds(4.0F * f, 0.0F, 4.0F * f, 1.0F - 4.0F * f, 0.3125F, 1.0F - 4.0F * f);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockSnowglobe.TileEntitySnowglobe();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenSnowglobe((BlockSnowglobe.TileEntitySnowglobe)world.getTileEntity(x, y, z));
   }

   public static enum SnowglobeType {
      NONE("NONE", null),
      RIVETCITY("Rivet City", "Welcome to Rivet City. Please wait while the bridge extends."),
      TENPENNYTOWER(
         "Tenpenny Tower", "Tenpenny Tower is the brainchild of Allistair Tenpenny, a British refugee who came to the Capital Wasteland seeking his fortune."
      ),
      LUCKY38("Lucky 38", "My guess? Leads to a big cashout at some casino - and if the \"38\" on it is any indication... well... Lucky 38 it is."),
      SIERRAMADRE(
         "Sierra Madre", "It's the moment you've been waiting for, the reason we're all here - the Gala Event, the Grand Opening of the Sierra Madre Casino."
      ),
      PRYDWEN("The Prydwen", "People of the Commonwealth. Do not interfere. Our intentions are peaceful. We are the Brotherhood of Steel.");

      public String label;
      public String inscription;

      private SnowglobeType(String label, String inscription) {
         this.label = label;
         this.inscription = inscription;
      }
   }

   public static class TileEntitySnowglobe extends TileEntity {
      public BlockSnowglobe.SnowglobeType type = BlockSnowglobe.SnowglobeType.NONE;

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
         this.type = BlockSnowglobe.SnowglobeType.values()[Math.abs(nbt.getByte("type")) % BlockSnowglobe.SnowglobeType.values().length];
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setByte("type", (byte)this.type.ordinal());
      }
   }
}
