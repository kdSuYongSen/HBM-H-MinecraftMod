package com.hbm.blocks.network;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.i18n.I18nUtil;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class FluidDuctGauge extends FluidDuctBase implements IBlockMultiPass, INBTBlockTransformable, ILookOverlay, ITooltipProvider {
   @SideOnly(Side.CLIENT)
   protected IIcon overlay;
   @SideOnly(Side.CLIENT)
   protected IIcon overlayGauge;

   public FluidDuctGauge() {
      super(Material.iron);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int meta) {
      return new FluidDuctGauge.TileEntityPipeGauge();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("hbm:deco_steel");
      this.overlay = reg.registerIcon("hbm:fluid_duct_paintable_overlay");
      this.overlayGauge = reg.registerIcon("hbm:pipe_gauge");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      if (RenderBlockMultipass.currentPass == 0) {
         return this.blockIcon;
      } else {
         return side == world.getBlockMetadata(x, y, z) ? this.overlayGauge : this.overlay;
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
   }

   @Override
   public int getPasses() {
      return 2;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityPipeBaseNT) {
         FluidDuctGauge.TileEntityPipeGauge duct = (FluidDuctGauge.TileEntityPipeGauge)te;
         List<String> text = new ArrayList<>();
         text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
         text.add(String.format(Locale.US, "%,d", duct.deltaTick) + " mB/t");
         text.add(String.format(Locale.US, "%,d", duct.deltaLastSecond) + " mB/s");
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      return INBTBlockTransformable.transformMetaDeco(meta, coordBaseMode);
   }

   @InterfaceList({@Interface(
         iface = "li.cil.oc.api.network.SimpleComponent",
         modid = "OpenComputers"
      )})
   public static class TileEntityPipeGauge extends TileEntityPipeBaseNT implements SimpleComponent, CompatHandler.OCComponent, IRORValueProvider {
      private long deltaTick = 0L;
      private long deltaSecond = 0L;
      private long deltaLastSecond = 0L;

      @Override
      public void updateEntity() {
         super.updateEntity();
         if (!this.worldObj.isRemote) {
            if (this.node != null && this.node.net != null && this.getType() != Fluids.NONE) {
               this.deltaTick = this.node.net.fluidTracker;
               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  this.deltaLastSecond = this.deltaSecond;
                  this.deltaSecond = 0L;
               }

               this.deltaSecond = this.deltaSecond + this.deltaTick;
            }

            this.networkPackNT(25);
         }
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeLong(this.deltaTick);
         buf.writeLong(this.deltaLastSecond);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.deltaTick = Math.max(buf.readLong(), 0L);
         this.deltaLastSecond = Math.max(buf.readLong(), 0L);
      }

      @Method(
         modid = "OpenComputers"
      )
      @Override
      public String getComponentName() {
         return "ntm_fluid_gauge";
      }

      @Callback(
         direct = true
      )
      @Method(
         modid = "OpenComputers"
      )
      public Object[] getTransfer(Context context, Arguments args) {
         return new Object[]{this.deltaTick, this.deltaLastSecond};
      }

      @Callback(
         direct = true
      )
      @Method(
         modid = "OpenComputers"
      )
      public Object[] getFluid(Context context, Arguments args) {
         return new Object[]{this.getType().getName()};
      }

      @Callback(
         direct = true
      )
      @Method(
         modid = "OpenComputers"
      )
      public Object[] getInfo(Context context, Arguments args) {
         return new Object[]{this.deltaTick, this.deltaLastSecond, this.getType().getName(), this.xCoord, this.yCoord, this.zCoord};
      }

      @Override
      public String[] getFunctionInfo() {
         return new String[]{"VAL:deltatick", "VAL:deltasecond"};
      }

      @Override
      public String provideRORValue(String name) {
         if ("VAL:deltatick".equals(name)) {
            return "" + this.deltaTick;
         } else {
            return "VAL:deltasecond".equals(name) ? "" + this.deltaLastSecond : null;
         }
      }
   }
}
