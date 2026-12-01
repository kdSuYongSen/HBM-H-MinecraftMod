// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineRocketAssembly.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineRocketAssembly;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineRocketAssembly extends BlockDummyable implements ITooltipProvider, ILookOverlay {
   public MachineRocketAssembly(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new TileEntityMachineRocketAssembly() : new TileEntityProxyCombo());
   }

   @Override
   public int getRenderType() {
      return -1;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityMachineRocketAssembly) {
         ((TileEntityMachineRocketAssembly)te).isBreaking = true;
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return CelestialBody.inOrbit(world) ? false : this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 2, 4, 4, 4, 4};
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      x += dir.offsetX * o;
      y += dir.offsetY * o;
      z += dir.offsetZ * o;
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 0, 4, 4, 4, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, 4, -3, 4, -4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, 4, -4, 4, -3}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, 4, -3, -4, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, 4, -4, -3, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, -3, 4, -4, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, -4, 4, -3, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, -3, 4, 4, -4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 2, -4, 4, 4, -3}, this, dir);
   }

   @Override
   public int getOffset() {
      return 4;
   }

   @Override
   public int getHeightOffset() {
      return 2;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (CelestialBody.inOrbit(world)) {
         List<String> text = new ArrayList<>();
         text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.yesOrbit") + " ! ! !");
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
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
