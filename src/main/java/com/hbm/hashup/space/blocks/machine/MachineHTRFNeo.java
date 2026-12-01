// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineHTRFNeo.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTRNeo;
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

public class MachineHTRFNeo extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public MachineHTRFNeo() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineHTRNeo();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, true, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 2, 2, 2, 11, 9};
   }

   @Override
   public int getOffset() {
      return 11;
   }

   @Override
   public int getHeightOffset() {
      return 2;
   }

   @Override
   public ForgeDirection getDirModified(ForgeDirection dir) {
      return dir.getRotation(ForgeDirection.DOWN);
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      this.makeExtra(world, x - rot.offsetX * 9, y, z - rot.offsetZ * 9);
      this.makeExtra(world, x - rot.offsetX * 5 - dir.offsetX * 3, y - 2, z - rot.offsetZ * 5 - dir.offsetZ * 2);
      this.makeExtra(world, x + rot.offsetX * 1 - dir.offsetX * 3, y - 2, z + rot.offsetZ * 1 - dir.offsetZ * 2);
      this.makeExtra(world, x - rot.offsetX * 5 - dir.offsetX * 3, y - 2, z - rot.offsetZ * 5 + dir.offsetZ * 2);
      this.makeExtra(world, x + rot.offsetX * 1 - dir.offsetX * 3, y - 2, z + rot.offsetZ * 1 + dir.offsetZ * 2);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (CelestialBody.inOrbit(world)) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos != null) {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (te instanceof TileEntityMachineHTRNeo) {
               TileEntityMachineHTRNeo thruster = (TileEntityMachineHTRNeo)te;
               List<String> text = new ArrayList<>();
               if (!thruster.isFacingPrograde()) {
                  text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.engineFacing") + " ! ! !");
               } else {
                  text.add(
                     "Plasma Energy: "
                        + (thruster.plasmaEnergy == 0L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                        + SpaceMath.getShortNumber(thruster.plasmaEnergy)
                        + "TU"
                  );
                  text.add(
                     "Power: "
                        + (thruster.power < thruster.getMaxPower() ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                        + SpaceMath.getShortNumber(thruster.power)
                        + "HE"
                  );
                  int heat = (int)Math.ceil(thruster.temperature);
                  String label = (heat > 123 ? EnumChatFormatting.RED : EnumChatFormatting.AQUA) + "" + heat + "K";
                  text.add("Temperature: " + label);
                  text.add(
                     EnumChatFormatting.GREEN
                        + "-> "
                        + EnumChatFormatting.RESET
                        + thruster.coolantTanks[0].getTankType().getLocalizedName()
                        + ": "
                        + thruster.coolantTanks[0].getFill()
                        + "/"
                        + thruster.coolantTanks[0].getMaxFill()
                        + "mB"
                  );
                  text.add(
                     EnumChatFormatting.RED
                        + "<- "
                        + EnumChatFormatting.RESET
                        + thruster.coolantTanks[1].getTankType().getLocalizedName()
                        + ": "
                        + thruster.coolantTanks[1].getFill()
                        + "/"
                        + thruster.coolantTanks[1].getMaxFill()
                        + "mB"
                  );
                  if (!thruster.isCool()) {
                     text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! INSUFFICIENT COOLING ! ! !");
                  }

                  if (world.getTileEntity(x, y, z) instanceof TileEntityProxyCombo && (pos[0] == x || pos[2] == z)) {
                     text.add("Connect to Fusion Reactor from here");
                  }
               }

               ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
            }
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
