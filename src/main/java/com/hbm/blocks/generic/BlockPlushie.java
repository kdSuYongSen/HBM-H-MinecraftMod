package com.hbm.blocks.generic;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import com.hbm.world.gen.nbt.INBTTileEntityTransformable;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class BlockPlushie extends BlockContainer implements IBlockMulti, ITooltipProvider, INBTBlockTransformable {
   public BlockPlushie() {
      super(Material.cloth);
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
      BlockPlushie.TileEntityPlushie entity = (BlockPlushie.TileEntityPlushie)world.getTileEntity(x, y, z);
      return entity != null ? new ItemStack(this, 1, entity.type.ordinal()) : super.getPickBlock(target, world, x, y, z, player);
   }

   public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         this.harvesters.set(player);
         if (!world.isRemote) {
            BlockPlushie.TileEntityPlushie entity = (BlockPlushie.TileEntityPlushie)world.getTileEntity(x, y, z);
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

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 1; i < BlockPlushie.PlushieType.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int meta = MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
      world.setBlockMetadataWithNotify(x, y, z, meta, 2);
      BlockPlushie.TileEntityPlushie plushie = (BlockPlushie.TileEntityPlushie)world.getTileEntity(x, y, z);
      plushie.type = BlockPlushie.PlushieType.values()[Math.abs(stack.getItemDamage()) % BlockPlushie.PlushieType.values().length];
      plushie.markDirty();
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockPlushie.TileEntityPlushie();
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      BlockPlushie.TileEntityPlushie plushie = (BlockPlushie.TileEntityPlushie)world.getTileEntity(x, y, z);
      if (world.isRemote) {
         plushie.squishTimer = 11;
         return true;
      } else {
         if (plushie.type == BlockPlushie.PlushieType.HUNDUN) {
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:block.hunduns_magnificent_howl", 100.0F, 1.0F);
         } else {
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:block.squeakyToy", 0.25F, 1.0F);
         }

         return true;
      }
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      return (meta + coordBaseMode * 4) % 16;
   }

   @Override
   public int getSubCount() {
      return BlockPlushie.PlushieType.values().length;
   }

   @Override
   public String getOverrideDisplayName(ItemStack stack) {
      BlockPlushie.PlushieType type = BlockPlushie.PlushieType.values()[Math.abs(stack.getItemDamage()) % BlockPlushie.PlushieType.values().length];
      return StatCollector.translateToLocalFormatted(this.getUnlocalizedName() + ".name", new Object[]{type == BlockPlushie.PlushieType.NONE ? "" : type.label})
         .trim();
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      BlockPlushie.PlushieType type = BlockPlushie.PlushieType.values()[Math.abs(stack.getItemDamage()) % BlockPlushie.PlushieType.values().length];
      if (type.inscription != null) {
         list.add(type.inscription);
      }
   }

   public static enum PlushieType {
      NONE("NONE", null),
      YOMI("Yomi", "Hi! Can I be your rabbit friend?"),
      NUMBERNINE("Number Nine", "None of y'all deserve coal."),
      HUNDUN("Hundun", "\u6df7\u6c8c"),
      DERG("Dragon", "Squeeze him.");

      public String label;
      public String inscription;

      private PlushieType(String label, String inscription) {
         this.label = label;
         this.inscription = inscription;
      }
   }

   public static class TileEntityPlushie extends TileEntity implements INBTTileEntityTransformable {
      public BlockPlushie.PlushieType type = BlockPlushie.PlushieType.NONE;
      public int squishTimer;

      public void updateEntity() {
         if (this.squishTimer > 0) {
            this.squishTimer--;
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
         this.type = BlockPlushie.PlushieType.values()[Math.abs(nbt.getByte("type")) % BlockPlushie.PlushieType.values().length];
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setByte("type", (byte)this.type.ordinal());
      }

      @Override
      public void transformTE(World world, int coordBaseMode) {
         this.type = BlockPlushie.PlushieType.values()[world.rand.nextInt(BlockPlushie.PlushieType.values().length - 1) + 1];
      }
   }
}
