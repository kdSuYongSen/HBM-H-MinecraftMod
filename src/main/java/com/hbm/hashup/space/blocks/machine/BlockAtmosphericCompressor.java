// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/BlockAtmosphericCompressor.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import api.hbm.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityAtmosphericCompressor;
import com.hbm.hashup.space.util.SpaceMath;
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
import net.minecraftforge.common.util.ForgeDirection;

public class BlockAtmosphericCompressor extends BlockDummyable implements ILookOverlay, IToolable {
   public BlockAtmosphericCompressor(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int meta) {
      if (meta >= 12) {
         return new TileEntityAtmosphericCompressor();
      } else {
         return meta >= 8 ? new TileEntityProxyCombo(false, true, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 0, 1, 0, 0, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      ForgeDirection dr2 = dir.getRotation(ForgeDirection.UP);
      this.makeExtra(world, x - dir.offsetX - dr2.offsetX, y, z - dir.offsetZ - dr2.offsetZ);
      this.makeExtra(world, x, y, z - dir.offsetZ - dr2.offsetZ);
      this.makeExtra(world, x - dir.offsetX - dr2.offsetX, y, z);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityAtmosphericCompressor) {
            TileEntityAtmosphericCompressor tower = (TileEntityAtmosphericCompressor)te;
            List<String> text = new ArrayList<>();
            if (!CelestialBody.hasTrait(world, CBT_Atmosphere.class)) {
               text.add(EnumChatFormatting.RED + "ERROR: " + EnumChatFormatting.RESET + I18nUtil.resolveKey("CANNOT COLLECT IN VACUUM"));
            } else {
               text.add(
                  (tower.power < tower.getMaxPower() / 20L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                     + "Power: "
                     + SpaceMath.getShortNumber(tower.power)
                     + "HE"
               );
               text.add(
                  EnumChatFormatting.RED
                     + "<- "
                     + EnumChatFormatting.RESET
                     + I18nUtil.resolveKey("hbmfluid." + tower.tank.getTankType().getName().toLowerCase())
                     + ": "
                     + tower.tank.getFill()
                     + "/"
                     + tower.tank.getMaxFill()
                     + "mB"
               );
            }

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
            if (!(te instanceof TileEntityAtmosphericCompressor)) {
               return false;
            } else {
               TileEntityAtmosphericCompressor tile = (TileEntityAtmosphericCompressor)te;
               tile.cycleGas();
               tile.markDirty();
               return true;
            }
         }
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.isSneaking()) {
         return false;
      } else if (player.getHeldItem() == null || !(player.getHeldItem().getItem() instanceof IItemFluidIdentifier)) {
         return false;
      } else if (world.isRemote) {
         return true;
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return true;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityAtmosphericCompressor)) {
               return true;
            } else {
               TileEntityAtmosphericCompressor compressor = (TileEntityAtmosphericCompressor)te;
               FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, x, y, z, player.getHeldItem());
               if (compressor.switchGas(type)) {
                  compressor.markDirty();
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
