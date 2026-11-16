package com.hbm.blocks.network;

import api.hbm.block.IToolable;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.interfaces.ICopiable;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.tileentity.network.TileEntityPipeExhaust;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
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
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class FluidDuctPaintableBlockExhaust extends FluidDuctBase implements IToolable, IBlockMultiPass, ILookOverlay, ITooltipProvider {
   @SideOnly(Side.CLIENT)
   protected IIcon overlay;

   public FluidDuctPaintableBlockExhaust() {
      super(Material.iron);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int meta) {
      return new FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("hbm:fluid_duct_paintable_block_exhaust");
      this.overlay = reg.registerIcon("hbm:fluid_duct_paintable_overlay");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable) {
         FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable pipe = (FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable)tile;
         if (pipe.block != null) {
            if (RenderBlockMultipass.currentPass == 1 && pipe.getBlockMetadata() == 0) {
               return this.overlay;
            }

            return pipe.block.getIcon(side, pipe.meta);
         }
      }

      return this.blockIcon;
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.SCREWDRIVER) {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (tile instanceof FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable) {
            FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable pipe = (FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable)tile;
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
   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float fX, float fY, float fZ) {
      ItemStack stack = player.getHeldItem();
      if (stack != null && stack.getItem() instanceof ItemBlock) {
         ItemBlock ib = (ItemBlock)stack.getItem();
         Block block = ib.field_150939_a;
         if (BlockCablePaintable.allowedPaint(block, this)) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable) {
               FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable pipe = (FluidDuctPaintableBlockExhaust.TileEntityPipeExhaustPaintable)tile;
               if (pipe.block == null) {
                  pipe.block = block;
                  pipe.meta = stack.getItemDamage() & 15;
                  world.markBlockForUpdate(x, y, z);
                  pipe.markDirty();
                  return true;
               }
            }
         }
      }

      return super.onBlockActivated(world, x, y, z, player, side, fX, fY, fZ);
   }

   @Override
   public int getPasses() {
      return 2;
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      List<String> text = new ArrayList<>();
      text.add(Fluids.SMOKE.getLocalizedName());
      text.add(Fluids.SMOKE_LEADED.getLocalizedName());
      text.add(Fluids.SMOKE_POISON.getLocalizedName());
      ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   public static class TileEntityPipeExhaustPaintable extends TileEntityPipeExhaust implements ICopiable {
      private Block block;
      private int meta;
      private Block lastBlock;
      private int lastMeta;

      @Override
      public void updateEntity() {
         super.updateEntity();
         if (this.worldObj.isRemote && (this.lastBlock != this.block || this.lastMeta != this.meta)) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.lastBlock = this.block;
            this.lastMeta = this.meta;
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
         int id = nbt.getInteger("block");
         this.block = id == 0 ? null : Block.getBlockById(id);
         this.meta = nbt.getInteger("meta");
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         if (this.block != null) {
            nbt.setInteger("block", Block.getIdFromBlock(this.block));
         }

         nbt.setInteger("meta", this.meta);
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
