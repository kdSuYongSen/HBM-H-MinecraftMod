// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineMagma.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.inventory.material.Mats;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineMagma;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineMagma extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public MachineMagma() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineMagma();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().power().fluid() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 3, 3, 3, 3, 3};
   }

   @Override
   public int getOffset() {
      return 3;
   }

   @Override
   public int getHeightOffset() {
      return 3;
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      x += dir.offsetX * o;
      y += dir.offsetY * o;
      z += dir.offsetZ * o;
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      this.makeExtra(world, x - dir.offsetX * 3, y - 1, z - dir.offsetZ * 3);
      this.makeExtra(world, x - dir.offsetX * 3, y - 2, z - dir.offsetZ * 3);
      this.makeExtra(world, x - dir.offsetX * 3 + rot.offsetX, y - 1, z - dir.offsetZ * 3 + rot.offsetZ);
      this.makeExtra(world, x - dir.offsetX * 3 - rot.offsetX, y - 1, z - dir.offsetZ * 3 - rot.offsetZ);
      this.makeExtra(world, x - dir.offsetX * 3 + rot.offsetX, y - 2, z - dir.offsetZ * 3 + rot.offsetZ);
      this.makeExtra(world, x - dir.offsetX * 3 - rot.offsetX, y - 2, z - dir.offsetZ * 3 - rot.offsetZ);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityMachineMagma) {
            TileEntityMachineMagma drill = (TileEntityMachineMagma)te;
            List<String> text = new ArrayList<>();
            CelestialBody body = CelestialBody.getBody(world);
            if (body.name != "moho") {
               text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! MUST BE ON MOHO ! ! !");
            } else if (!drill.validPosition) {
               text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! INSUFFICIENT LAVA FOUND ! ! !");
            } else {
               text.add(
                  (drill.power < drill.consumption ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                     + "Power: "
                     + SpaceMath.getShortNumber(drill.power)
                     + "HE"
               );

               for (int i = 0; i < drill.tanks.length; i++) {
                  text.add(
                     (i == 0 ? EnumChatFormatting.GREEN + "-> " : EnumChatFormatting.RED + "<- ")
                        + EnumChatFormatting.RESET
                        + drill.tanks[i].getTankType().getLocalizedName()
                        + ": "
                        + drill.tanks[i].getFill()
                        + "/"
                        + drill.tanks[i].getMaxFill()
                        + "mB"
                  );
               }

               for (Mats.MaterialStack sta : drill.liquids) {
                  text.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey(sta.material.getUnlocalizedName()) + ": " + Mats.formatAmount(sta.amount, false));
               }
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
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
