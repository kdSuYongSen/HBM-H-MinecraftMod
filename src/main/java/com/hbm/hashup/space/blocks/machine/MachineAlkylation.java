// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineAlkylation.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.oil.TileEntityMachineAlkylation;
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

public class MachineAlkylation extends BlockDummyable implements ILookOverlay {
   public MachineAlkylation(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineAlkylation();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, true, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 0, 2, 2, 1, 1};
   }

   @Override
   public int getOffset() {
      return 2;
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      this.makeExtra(world, x + rot.offsetX, y, z + rot.offsetZ);
      this.makeExtra(world, x + rot.offsetX + dir.offsetX * 2, y, z + rot.offsetZ + dir.offsetZ * 2);
      this.makeExtra(world, x + rot.offsetX - dir.offsetX * 2, y, z + rot.offsetZ - dir.offsetZ * 2);
      this.makeExtra(world, x - rot.offsetX, y, z - rot.offsetZ);
      this.makeExtra(world, x - rot.offsetX + dir.offsetX * 2, y, z - rot.offsetZ + dir.offsetZ * 2);
      this.makeExtra(world, x - rot.offsetX - dir.offsetX * 2, y, z - rot.offsetZ - dir.offsetZ * 2);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityMachineAlkylation) {
            TileEntityMachineAlkylation alkylation = (TileEntityMachineAlkylation)te;
            List<String> text = new ArrayList<>();
            text.add(
               (alkylation.power < alkylation.getMaxPower() / 20L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                  + "Power: "
                  + SpaceMath.getShortNumber(alkylation.power)
                  + "HE"
            );

            for (int i = 0; i < alkylation.tanks.length; i++) {
               if (alkylation.tanks[i].getTankType() != Fluids.NONE) {
                  text.add(
                     (i < 2 ? EnumChatFormatting.GREEN + "-> " : EnumChatFormatting.RED + "<- ")
                        + EnumChatFormatting.RESET
                        + alkylation.tanks[i].getTankType().getLocalizedName()
                        + ": "
                        + alkylation.tanks[i].getFill()
                        + "/"
                        + alkylation.tanks[i].getMaxFill()
                        + "mB"
                  );
               }
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote || player.isSneaking()) {
         return true;
      } else if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityMachineAlkylation)) {
               return false;
            } else {
               TileEntityMachineAlkylation alkylation = (TileEntityMachineAlkylation)te;
               FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, pos[0], pos[1], pos[2], player.getHeldItem());
               alkylation.tanks[0].setTankType(type);
               alkylation.markDirty();
               player.addChatComponentMessage(
                  new ChatComponentText("Changed type to ")
                     .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                     .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                     .appendSibling(new ChatComponentText("!"))
               );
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
