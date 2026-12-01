// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockAirPump.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.ILookOverlay;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.handler.atmosphere.IBlockSealable;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Gaseous;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.hashup.space.tileentity.machine.TileEntityAirPump;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class BlockAirPump extends BlockContainer implements ILookOverlay, IBlockSealable {
   @SideOnly(Side.CLIENT)
   private IIcon iconTop;

   public BlockAirPump(Material p_i45386_1_) {
      super(p_i45386_1_);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.iconTop = iconRegister.registerIcon("hbm:vent_chlorine_seal_top");
      this.blockIcon = iconRegister.registerIcon("hbm:vent_chlorine_seal_side");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 1 ? this.iconTop : this.blockIcon;
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
      return new TileEntityAirPump();
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityAirPump) {
         TileEntityAirPump pump = (TileEntityAirPump)tile;
         CBT_Atmosphere atmosphere = pump.currentAtmosphere;
         List<String> text = new ArrayList<>();
         text.add(
            I18nUtil.resolveKey("hbmfluid." + pump.tank.getTankType().getName().toLowerCase())
               + ": "
               + pump.tank.getFill()
               + "/"
               + pump.tank.getMaxFill()
               + "mB"
         );
         if (pump.tank.getFill() <= 10) {
            text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.noTank") + " ! ! !");
         } else if (!pump.hasSeal()) {
            text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.noSeal") + " ! ! !");
         }

         text.add(I18nUtil.resolveKey("atmosphere.name") + ": ");
         boolean hasPressure = false;
         if (atmosphere != null) {
            for (CBT_Atmosphere.FluidEntry entry : atmosphere.fluids) {
               if (entry.pressure > 0.01) {
                  double pressure = SpaceMath.roundDecimal(entry.pressure, 3);
                  text.add(EnumChatFormatting.AQUA + " - " + I18nUtil.resolveKey("hbmfluid." + entry.fluid.getName().toLowerCase()) + " - " + pressure + "atm");
                  hasPressure = true;
               }
            }
         }

         if (!hasPressure) {
            text.add(EnumChatFormatting.AQUA + " - " + I18nUtil.resolveKey("atmosphere.vacuum"));
         }

         if (pump.isRecycling()) {
            text.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("atmosphere.recycling"));
         }

         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else {
         TileEntity tile = world.getTileEntity(x, y, z);
         if (!(tile instanceof TileEntityAirPump)) {
            return false;
         } else {
            TileEntityAirPump pump = (TileEntityAirPump)tile;
            if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
               FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, x, y, z, player.getHeldItem());
               if (type.hasTrait(FT_Gaseous.class)) {
                  pump.tank.setTankType(type);
                  pump.markDirty();
                  player.addChatComponentMessage(
                     new ChatComponentText("Changed type to ")
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                        .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                        .appendSibling(new ChatComponentText("!"))
                  );
               }
            }

            return true;
         }
      }
   }

   @Override
   public boolean isSealed(World world, int x, int y, int z) {
      return false;
   }
}
