package com.hbm.blocks.network;

import api.hbm.block.IToolable;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.ICopiable;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.tileentity.TileEntityLoadedBase;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import li.cil.oc.api.Network;
import li.cil.oc.api.internal.Colored;
import li.cil.oc.api.network.Environment;
import li.cil.oc.api.network.Message;
import li.cil.oc.api.network.Node;
import li.cil.oc.api.network.SidedEnvironment;
import li.cil.oc.api.network.Visibility;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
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
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;

public class BlockOpenComputersCablePaintable extends BlockContainer implements IToolable, IBlockMultiPass, ITooltipProvider {
   @SideOnly(Side.CLIENT)
   protected IIcon overlay;
   @SideOnly(Side.CLIENT)
   protected IIcon overlayColor;

   public BlockOpenComputersCablePaintable() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("hbm:oc_cable_base");
      this.overlay = reg.registerIcon("hbm:oc_cable_overlay");
      this.overlayColor = reg.registerIcon("hbm:oc_cable_color");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable) {
         BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable pipe = (BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable)tile;
         if (pipe.block != null) {
            if (pipe.getBlockMetadata() != 0) {
               pipe.block.getIcon(side, pipe.meta);
            }

            if (RenderBlockMultipass.currentPass == 1) {
               return this.overlay;
            }

            if (RenderBlockMultipass.currentPass == 2) {
               return this.overlayColor;
            }

            return pipe.block.getIcon(side, pipe.meta);
         }
      }

      return RenderBlockMultipass.currentPass == 1 ? this.overlay : (RenderBlockMultipass.currentPass == 2 ? this.overlayColor : this.blockIcon);
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      if (RenderBlockMultipass.currentPass == 2) {
         BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable tile = (BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable)world.getTileEntity(
            x, y, z
         );
         return tile == null ? 16777215 : tile.getColor();
      } else {
         return 16777215;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float fX, float fY, float fZ) {
      ItemStack stack = player.getHeldItem();
      if (stack == null) {
         return super.onBlockActivated(world, x, y, z, player, side, fX, fY, fZ);
      } else {
         if (stack.getItem() instanceof ItemBlock) {
            ItemBlock ib = (ItemBlock)stack.getItem();
            Block block = ib.field_150939_a;
            if (block.renderAsNormalBlock() && block != this) {
               TileEntity tile = world.getTileEntity(x, y, z);
               if (tile instanceof BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable) {
                  BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable pipe = (BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable)tile;
                  if (pipe.block == null) {
                     pipe.block = block;
                     pipe.meta = stack.getItemDamage() & 15;
                     world.markBlockForUpdate(x, y, z);
                     pipe.markDirty();
                     return true;
                  }
               }
            }
         } else {
            boolean isDye = false;
            int[] dicts = OreDictionary.getOreIDs(stack);

            for (int dict : dicts) {
               String dictName = OreDictionary.getOreName(dict);
               if (dictName.equals("dye")) {
                  isDye = true;
               }
            }

            if (isDye) {
               BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable tile = (BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable)world.getTileEntity(
                  x, y, z
               );
               tile.setColor(CompatHandler.OCColors.fromDye(stack).getColor());
               world.markBlockForUpdate(x, y, z);
               tile.markDirty();
            }
         }

         return super.onBlockActivated(world, x, y, z, player, side, fX, fY, fZ);
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.SCREWDRIVER) {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable) {
            BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable pipe = (BlockOpenComputersCablePaintable.TileEntityOpenComputersCablePaintable)tile;
            if (pipe.block != null) {
               pipe.block = null;
               world.markBlockForUpdate(x, y, z);
               pipe.markDirty();
               return true;
            }
         }
      }

      if (tool == IToolable.ToolType.DEFUSER) {
         int meta = world.getBlockMetadata(x, y, z);
         if (meta == 0) {
            world.setBlockMetadataWithNotify(x, y, z, 1, 3);
         } else {
            world.setBlockMetadataWithNotify(x, y, z, 0, 3);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public int getPasses() {
      return 3;
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   @InterfaceList({@Interface(
         iface = "li.cil.oc.api.network.Environment",
         modid = "OpenComputers"
      ), @Interface(
         iface = "li.cil.oc.api.network.SidedEnvironment",
         modid = "OpenComputers"
      ), @Interface(
         iface = "li.cil.oc.api.network.Colored",
         modid = "OpenComputers"
      )})
   public static class TileEntityOpenComputersCablePaintable extends TileEntityLoadedBase implements Environment, SidedEnvironment, Colored, ICopiable {
      protected Node node;
      protected boolean addedToNetwork = false;
      private Block block;
      private int meta;
      private Block lastBlock;
      private int lastMeta;
      private CompatHandler.OCColors color = CompatHandler.OCColors.LIGHTGRAY;

      public TileEntityOpenComputersCablePaintable() {
         this.node = Network.newNode(this, Visibility.None).create();
      }

      public void updateEntity() {
         super.updateEntity();
         if (this.worldObj.isRemote && (this.lastBlock != this.block || this.lastMeta != this.meta)) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.lastBlock = this.block;
            this.lastMeta = this.meta;
         }

         if (!this.getWorldObj().isRemote && !this.addedToNetwork) {
            this.addedToNetwork = true;
            Network.joinOrCreateNetwork(this);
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

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         int id = nbt.getInteger("block");
         this.block = id == 0 ? null : Block.getBlockById(id);
         this.meta = nbt.getInteger("meta");
         this.color = CompatHandler.OCColors.fromInt(nbt.getInteger("dyeColor"));
         if (this.node != null && this.node.host() == this) {
            this.node.load(nbt.getCompoundTag("oc:node"));
         }
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         if (this.block != null) {
            nbt.setInteger("block", Block.getIdFromBlock(this.block));
         }

         nbt.setInteger("meta", this.meta);
         nbt.setInteger("dyeColor", this.color.getColor());
         if (this.node != null && this.node.host() == this) {
            NBTTagCompound nodeNbt = new NBTTagCompound();
            this.node.save(nodeNbt);
            nbt.setTag("oc:node", nodeNbt);
         }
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
            this.color = CompatHandler.OCColors.fromInt(nbt.getInteger("dyeColor"));
         }
      }

      public Node node() {
         return this.node;
      }

      public Node sidedNode(ForgeDirection side) {
         if (side == ForgeDirection.UNKNOWN) {
            return null;
         } else {
            int neighborX = super.xCoord + side.offsetX;
            int neighborY = super.yCoord + side.offsetY;
            int neighborZ = super.zCoord + side.offsetZ;
            TileEntity neighbor = this.worldObj.getTileEntity(neighborX, neighborY, neighborZ);
            if (!(neighbor instanceof Colored)) {
               return neighbor instanceof Environment ? this.node : null;
            } else {
               Colored cable = (Colored)neighbor;
               return cable.getColor() == this.color.getColor() ? this.node : null;
            }
         }
      }

      public void onConnect(Node node) {
      }

      public void onDisconnect(Node node) {
      }

      public void onMessage(Message message) {
      }

      @Override
      public void onChunkUnload() {
         super.onChunkUnload();
         if (this.node != null) {
            this.node.remove();
         }
      }

      @Override
      public void invalidate() {
         super.invalidate();
         if (this.node != null) {
            this.node.remove();
         }
      }

      public boolean canConnect(ForgeDirection side) {
         if (side == ForgeDirection.UNKNOWN) {
            return false;
         } else {
            int neighborX = super.xCoord + side.offsetX;
            int neighborY = super.yCoord + side.offsetY;
            int neighborZ = super.zCoord + side.offsetZ;
            TileEntity neighbor = this.worldObj.getTileEntity(neighborX, neighborY, neighborZ);
            if (!(neighbor instanceof Colored)) {
               return neighbor instanceof Environment;
            } else {
               Colored cable = (Colored)neighbor;
               return cable.getColor() == this.color.getColor();
            }
         }
      }

      public void setColor(int newColor) {
         this.color = CompatHandler.OCColors.fromInt(newColor);
      }

      public int getColor() {
         return this.color.getColor();
      }
   }
}
