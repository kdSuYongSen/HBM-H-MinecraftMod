package com.hbm.blocks.network.pneumatic;

import api.hbm.block.IToolable;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.network.BlockCablePaintable;
import com.hbm.interfaces.ICopiable;
import com.hbm.main.MainRegistry;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoTube;
import com.hbm.util.Compat;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

public class PneumoTubePaintableBlock extends BlockContainer implements IToolable, IBlockMultiPass, ITooltipProvider {
   @SideOnly(Side.CLIENT)
   public IIcon overlay;
   @SideOnly(Side.CLIENT)
   public IIcon overlayIn;
   @SideOnly(Side.CLIENT)
   public IIcon overlayOut;

   public PneumoTubePaintableBlock() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new PneumoTubePaintableBlock.TileEntityPneumoTubePaintable();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("hbm:pneumatic_tube_paintable");
      this.overlay = reg.registerIcon("hbm:pneumatic_tube_paintable_overlay");
      this.overlayIn = reg.registerIcon("hbm:pneumatic_tube_paintable_overlay_in");
      this.overlayOut = reg.registerIcon("hbm:pneumatic_tube_paintable_overlay_out");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof PneumoTubePaintableBlock.TileEntityPneumoTubePaintable) {
         PneumoTubePaintableBlock.TileEntityPneumoTubePaintable tube = (PneumoTubePaintableBlock.TileEntityPneumoTubePaintable)tile;
         if (RenderBlockMultipass.currentPass != 0 && tube.getBlockMetadata() == 0) {
            if (tube.ejectionDir.ordinal() == side) {
               return this.overlayIn;
            } else {
               return tube.insertionDir.ordinal() == side ? this.overlayOut : this.overlay;
            }
         } else {
            return tube.block != null ? tube.block.getIcon(side, tube.meta) : this.blockIcon;
         }
      } else {
         return this.blockIcon;
      }
   }

   @Override
   public int getPasses() {
      return 2;
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.HAND_DRILL) {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof PneumoTubePaintableBlock.TileEntityPneumoTubePaintable) {
            PneumoTubePaintableBlock.TileEntityPneumoTubePaintable tube = (PneumoTubePaintableBlock.TileEntityPneumoTubePaintable)tile;
            if (tube.block != null) {
               tube.block = null;
               world.markBlockForUpdate(x, y, z);
               tube.markDirty();
            }
         }
      } else {
         if (tool == IToolable.ToolType.SCREWDRIVER) {
            if (world.isRemote) {
               return true;
            }

            TileEntityPneumoTube tube = (TileEntityPneumoTube)world.getTileEntity(x, y, z);
            ForgeDirection rot = player.isSneaking() ? tube.ejectionDir : tube.insertionDir;
            ForgeDirection oth = player.isSneaking() ? tube.insertionDir : tube.ejectionDir;

            for (int i = 0; i < 7; i++) {
               rot = ForgeDirection.getOrientation((rot.ordinal() + 1) % 7);
               if (rot == ForgeDirection.UNKNOWN) {
                  break;
               }

               if (rot != oth) {
                  TileEntity tile = Compat.getTileStandard(world, x + rot.offsetX, y + rot.offsetY, z + rot.offsetZ);
                  if (!(tile instanceof TileEntityPneumoTube) && tile instanceof IInventory) {
                     break;
                  }
               }
            }

            if (player.isSneaking()) {
               tube.ejectionDir = rot;
            } else {
               tube.insertionDir = rot;
            }

            tube.markDirty();
            if (world instanceof WorldServer) {
               ((WorldServer)world).getPlayerManager().markBlockForUpdate(x, y, z);
            }

            return true;
         }

         if (tool == IToolable.ToolType.DEFUSER) {
            int meta = world.getBlockMetadata(x, y, z);
            if (meta == 0) {
               world.setBlockMetadataWithNotify(x, y, z, 1, 3);
            } else {
               world.setBlockMetadataWithNotify(x, y, z, 0, 3);
            }

            return true;
         }
      }

      return false;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float fX, float fY, float fZ) {
      ItemStack stack = player.getHeldItem();
      if (stack != null && stack.getItem() instanceof ItemBlock) {
         ItemBlock ib = (ItemBlock)stack.getItem();
         Block block = ib.field_150939_a;
         if (BlockCablePaintable.allowedPaint(block, this)) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof PneumoTubePaintableBlock.TileEntityPneumoTubePaintable) {
               PneumoTubePaintableBlock.TileEntityPneumoTubePaintable tube = (PneumoTubePaintableBlock.TileEntityPneumoTubePaintable)tile;
               if (tube.block == null) {
                  tube.block = block;
                  tube.meta = stack.getItemDamage() & 15;
                  world.markBlockForUpdate(x, y, z);
                  tube.markDirty();
                  return true;
               }
            }
         }
      } else if (IToolable.ToolType.getType(stack) == IToolable.ToolType.SCREWDRIVER
         || IToolable.ToolType.getType(stack) == IToolable.ToolType.HAND_DRILL
         || IToolable.ToolType.getType(stack) == IToolable.ToolType.DEFUSER) {
         return false;
      }

      if (!player.isSneaking()) {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof TileEntityPneumoTube) {
            TileEntityPneumoTube tube = (TileEntityPneumoTube)tile;
            if (tube.isCompressor()) {
               FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
               return true;
            }

            if (tube.isEndpoint()) {
               FMLNetworkHandler.openGui(player, MainRegistry.instance, 1, world, x, y, z);
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   public static class TileEntityPneumoTubePaintable extends TileEntityPneumoTube implements ICopiable {
      private Block block;
      private int meta;
      private Block lastBlock;
      private int lastMeta;

      @Override
      public void updateEntity() {
         super.updateEntity();
         if (this.worldObj.isRemote && (this.lastMeta != this.meta || this.lastBlock != this.block)) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.lastBlock = this.block;
            this.lastMeta = this.meta;
         }
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         int id = nbt.getInteger("block");
         this.block = id == 0 ? null : Block.getBlockById(id);
         this.meta = nbt.getInteger("meta");
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         if (this.block != null) {
            nbt.setInteger("block", Block.getIdFromBlock(this.block));
         }

         nbt.setInteger("meta", this.meta);
      }

      @Override
      public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
         NBTTagCompound nbt = pkt.func_148857_g();
         int id = nbt.getInteger("block");
         this.block = id == 0 ? null : Block.getBlockById(id);
         this.meta = nbt.getInteger("meta");
         super.onDataPacket(net, pkt);
      }

      @Override
      public Packet getDescriptionPacket() {
         NBTTagCompound nbt = new NBTTagCompound();
         if (this.block != null) {
            nbt.setInteger("block", Block.getIdFromBlock(this.block));
         }

         nbt.setInteger("meta", this.meta);
         nbt.setByte("insertionDir", (byte)this.insertionDir.ordinal());
         nbt.setByte("ejectionDir", (byte)this.ejectionDir.ordinal());
         return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
      }

      @Override
      public NBTTagCompound getSettings(World world, int x, int y, int z) {
         NBTTagCompound nbt = new NBTTagCompound();
         if (this.block != null) {
            nbt.setInteger("paintblock", Block.getIdFromBlock(this.block));
            nbt.setInteger("paintmeta", this.meta);
         }

         return nbt;
      }

      @Override
      public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
         if (nbt.hasKey("paintblock")) {
            this.block = Block.getBlockById(nbt.getInteger("paintblock"));
            this.meta = nbt.getInteger("paintmeta");
         }
      }
   }
}
