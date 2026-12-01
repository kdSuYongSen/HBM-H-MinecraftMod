// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineDysonConverterAnatmogenesis.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import api.hbm.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Gaseous;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterAnatmogenesis;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class MachineDysonConverterAnatmogenesis extends BlockDummyable implements ILookOverlay, IToolable {
   public MachineDysonConverterAnatmogenesis(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityDysonConverterAnatmogenesis();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, false, false) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 5, 5, 1, 1};
   }

   @Override
   public int getOffset() {
      return 5;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityDysonConverterAnatmogenesis) {
            TileEntityDysonConverterAnatmogenesis converter = (TileEntityDysonConverterAnatmogenesis)te;
            CBT_Atmosphere atmosphere = CelestialBody.getTrait(world, CBT_Atmosphere.class);
            double pressure = atmosphere != null ? atmosphere.getPressure(converter.fluid) : 0.0;
            if (pressure < 1.0E-4) {
               pressure = 0.0;
            }

            pressure = Math.round(pressure * 1000.0) / 1000.0;
            List<String> text = new ArrayList<>();
            text.add("Current rate: " + converter.gasProduced * 20.0 * 60.0 * 60.0 / 1.0E12 + "atm per hour");
            text.add("Current gas: " + converter.fluid.getLocalizedName() + " - " + pressure);
            text.add("Current mode: " + (converter.isEmitting ? "EMITTING" : "CAPTURING"));
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else if (world.isRemote) {
         return true;
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityDysonConverterAnatmogenesis)) {
               return false;
            } else {
               TileEntityDysonConverterAnatmogenesis converter = (TileEntityDysonConverterAnatmogenesis)te;
               converter.isEmitting = !converter.isEmitting;
               converter.markDirty();
               return true;
            }
         }
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityDysonConverterAnatmogenesis)) {
               return false;
            } else {
               TileEntityDysonConverterAnatmogenesis converter = (TileEntityDysonConverterAnatmogenesis)te;
               FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, x, y, z, player.getHeldItem());
               if (type.hasTrait(FT_Gaseous.class) || type.hasTrait(FluidTraitSimple.FT_Gaseous_ART.class)) {
                  converter.fluid = type;
                  converter.markDirty();
                  player.addChatComponentMessage(
                     new ChatComponentText("Changed type to ")
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                        .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                        .appendSibling(new ChatComponentText("!"))
                  );
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

    /**
     * 中键拾取与掉落统一成 0 号变体：这类方块把朝向/状态写在元数据里，
     * 按元数据掉落会让同一个方块变成互不相堆的几堆（中键也只会拿到 1 个）。
     */
    @Override
    public int getDamageValue(net.minecraft.world.World world, int x, int y, int z) {
        return 0;
    }

    @Override
    public net.minecraft.item.ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target,
        net.minecraft.world.World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player) {
        net.minecraft.item.Item item = net.minecraft.item.Item.getItemFromBlock(this);
        return item == null ? null : new net.minecraft.item.ItemStack(item, item.getItemStackLimit(), 0);
    }
}
