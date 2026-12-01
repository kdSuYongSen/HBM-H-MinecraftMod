// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineHydroponic.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityHydroponic;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineHydroponic extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public MachineHydroponic(Material mat) {
      super(mat);
      this.bounding.add(AxisAlignedBB.getBoundingBox(-0.5, 0.0, -1.5, 0.5, 3.0, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.125, 1.0, -2.5, 1.125, 3.0, -1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.125, 1.0, 1.5, 1.125, 3.0, 2.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-0.75, 0.0, -2.5, 0.75, 1.0, -1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-0.75, 0.0, 1.5, 0.75, 1.0, 2.5));
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityHydroponic();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(true, true, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 0, 0, 2, 2};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      return !super.checkRequirement(world, x, y, z, dir, o)
         ? false
         : MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{2, -1, 1, 1, 2, 2}, x, y, z, dir);
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      MultiblockHandlerXR.fillSpace(world, x + rot.offsetX * 2 + dir.offsetX, y + 2, z + rot.offsetZ * 2 + dir.offsetZ, new int[]{0, 1, 0, 0, 0, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + rot.offsetX * 2 - dir.offsetX, y + 2, z + rot.offsetZ * 2 - dir.offsetZ, new int[]{0, 1, 0, 0, 0, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + rot.offsetX * 2, y + 2, z + rot.offsetZ * 2, new int[]{0, 0, 0, 0, 0, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + rot.offsetX * 2, y + 1, z + rot.offsetZ * 2, new int[]{1, 0, 1, 1, 0, 0}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - rot.offsetX * 2, y + 1, z - rot.offsetZ * 2, new int[]{1, 0, 1, 1, 0, 0}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{2, 0, 0, 0, -2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{2, 0, 0, 0, 2, -2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX, y + 2, z + dir.offsetZ, new int[]{0, 0, 1, 0, 0, 0}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 0, 0, 0, 2, 2}, this, dir);
      this.makeExtra(world, x + rot.offsetX * 2, y, z + rot.offsetZ * 2);
      this.makeExtra(world, x - rot.offsetX * 2, y, z - rot.offsetZ * 2);
      this.makeExtra(world, x, y + 2, z);
   }

   public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plantable) {
      return world.getBlockMetadata(x, y, z) >= 12
         || world.getBlockMetadata(x + 1, y, z) >= 12
         || world.getBlockMetadata(x - 1, y, z) >= 12
         || world.getBlockMetadata(x, y, z + 1) >= 12
         || world.getBlockMetadata(x, y, z - 1) >= 12;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityHydroponic) {
            TileEntityHydroponic hydro = (TileEntityHydroponic)te;
            List<String> text = new ArrayList<>();
            text.add(
               (hydro.getPower() <= 200L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN) + "Power: " + SpaceMath.getShortNumber(hydro.getPower()) + "HE"
            );
            text.add(
               EnumChatFormatting.GREEN
                  + "-> "
                  + EnumChatFormatting.RESET
                  + hydro.tanks[0].getTankType().getLocalizedName()
                  + ": "
                  + hydro.tanks[0].getFill()
                  + "/"
                  + hydro.tanks[0].getMaxFill()
                  + "mB"
            );
            text.add(
               EnumChatFormatting.RED
                  + "<- "
                  + EnumChatFormatting.RESET
                  + hydro.tanks[1].getTankType().getLocalizedName()
                  + ": "
                  + hydro.tanks[1].getFill()
                  + "/"
                  + hydro.tanks[1].getMaxFill()
                  + "mB"
            );
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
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
