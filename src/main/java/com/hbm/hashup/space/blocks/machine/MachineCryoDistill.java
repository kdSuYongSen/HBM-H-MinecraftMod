// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineCryoDistill.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineCryoDistill;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineCryoDistill extends BlockDummyable implements ILookOverlay {
   public MachineCryoDistill(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineCryoDistill();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().fluid().power() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 2, 3, 3, 2, 2};
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public int getOffset() {
      return 3;
   }

   @Override
   public int getHeightOffset() {
      return 2;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{0, 0, 3, 3, 2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{0, 2, 3, 0, 2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{0, 2, -2, 3, 2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{2, 0, 3, -1, 2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{3, 0, -2, 3, 2, 2}, this, dir);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      safeRem = true;
      this.makeExtra(world, x + dir.offsetX * 0 - rot.offsetX * 2, y - 2, z + dir.offsetZ * 0 - rot.offsetZ * 2);
      this.makeExtra(world, x + dir.offsetX * 0 - rot.offsetX * 1, y - 2, z + dir.offsetZ * 0 - rot.offsetZ * 1);
      this.makeExtra(world, x + dir.offsetX * 0 + rot.offsetX * 1, y - 2, z + dir.offsetZ * 0 + rot.offsetZ * 1);
      this.makeExtra(world, x + dir.offsetX * 0 + rot.offsetX * 2, y - 2, z + dir.offsetZ * 0 + rot.offsetZ * 2);
      this.makeExtra(world, x - dir.offsetX * 4 - rot.offsetX * 2, y - 2, z - dir.offsetZ * 4 - rot.offsetZ * 2);
      this.makeExtra(world, x - dir.offsetX * 5 - rot.offsetX * 2, y - 2, z - dir.offsetZ * 5 - rot.offsetZ * 2);
      safeRem = false;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         int cx = pos[0];
         int cy = pos[1];
         int cz = pos[2];
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityMachineCryoDistill) {
            TileEntityMachineCryoDistill distill = (TileEntityMachineCryoDistill)te;
            ForgeDirection dir = ForgeDirection.getOrientation(distill.getBlockMetadata() - 10);
            List<String> text = new ArrayList<>();
            if (this.hitCheck(dir, cx, cy, cz, -1, -2, -2, x, y, z)) {
               text.add(
                  EnumChatFormatting.GREEN
                     + "-> "
                     + EnumChatFormatting.RESET
                     + I18nUtil.resolveKey("hbmfluid." + distill.tanks[0].getTankType().getName().toLowerCase())
               );
            }

            if (this.hitCheck(dir, cx, cy, cz, -2, -2, -2, x, y, z)) {
               text.add(EnumChatFormatting.GREEN + "-> " + EnumChatFormatting.RESET + "Power");
            }

            if (this.hitCheck(dir, cx, cy, cz, 3, -2, -2, x, y, z)
               || this.hitCheck(dir, cx, cy, cz, 3, -1, -2, x, y, z)
               || this.hitCheck(dir, cx, cy, cz, 3, 1, -2, x, y, z)
               || this.hitCheck(dir, cx, cy, cz, 3, 2, -2, x, y, z)) {
               text.add(
                  EnumChatFormatting.RED
                     + "<- "
                     + EnumChatFormatting.RESET
                     + I18nUtil.resolveKey("hbmfluid." + distill.tanks[1].getTankType().getName().toLowerCase())
               );
               text.add(
                  EnumChatFormatting.RED
                     + "<- "
                     + EnumChatFormatting.RESET
                     + I18nUtil.resolveKey("hbmfluid." + distill.tanks[2].getTankType().getName().toLowerCase())
               );
               text.add(
                  EnumChatFormatting.RED
                     + "<- "
                     + EnumChatFormatting.RESET
                     + I18nUtil.resolveKey("hbmfluid." + distill.tanks[3].getTankType().getName().toLowerCase())
               );
               text.add(
                  EnumChatFormatting.RED
                     + "<- "
                     + EnumChatFormatting.RESET
                     + I18nUtil.resolveKey("hbmfluid." + distill.tanks[4].getTankType().getName().toLowerCase())
               );
            }

            if (!text.isEmpty()) {
               ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
            }
         }
      }
   }

   protected boolean hitCheck(ForgeDirection dir, int coreX, int coreY, int coreZ, int exDir, int exRot, int exY, int hitX, int hitY, int hitZ) {
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      int iX = coreX + dir.offsetX * exDir + rot.offsetX * exRot;
      int iY = coreY + exY;
      int iZ = coreZ + dir.offsetZ * exDir + rot.offsetZ * exRot;
      return iX == hitX && iZ == hitZ && iY == hitY;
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
